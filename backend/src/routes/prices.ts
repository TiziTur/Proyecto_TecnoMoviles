// prices.ts — Comparativa de precios entre supermercados (datos del SEPA).
import { Router, Response } from 'express';
import pool from '../db';
import { authMiddleware, AuthRequest } from '../middleware/auth';
import { computeCheapestSummary } from '../lib/cheapestSummary';
import { categoryKeywordsForSql, detectCategory, removeAccents } from '../lib/categories';
import { cleanProductName, cleanSupermarketName } from '../lib/productNames';
import { askGemini, MODELS_FOR_TEXT } from '../lib/gemini';

const router = Router();
router.use(authMiddleware);

const PAGE_SIZE = 50;

// Un producto con todos sus precios, antes de compararlos.
interface ProductPrices {
  name: string;
  brand: string;
  entries: PriceEntry[];
}

// Filtros que elige el usuario en la pantalla de comparativa.
interface Filters {
  query: string;
  category: string;
  brand: string;
  minPrice: number;
  maxPrice: number;
  sort: string;
  offset: number;
}

// Precio de un producto en un supermercado.
// isUserData = true si el precio sale de una compra del usuario.
interface PriceEntry {
  supermarket: string;
  price: number;
  isUserData: boolean;
}

function readFilters(params: any): Filters {
  return {
    query: (params.query ?? '').trim(),
    category: (params.category ?? '').trim(),
    brand: (params.brand ?? '').trim(),
    minPrice: Number(params.minPrice) || 0,
    maxPrice: Number(params.maxPrice) || 0,
    sort: params.sort ?? '',
    offset: Number(params.offset) || 0
  };
}

// "Coca-Cola 1.5" -> "cocacola15". Así se encuentra el producto aunque se escriba distinto.
function withoutSymbols(text: string): string {
  return text.toLowerCase().replace(/[-\s.]/g, '');
}

// Condiciones de búsqueda que comparten todas las consultas al SEPA.
// Los valores del usuario van siempre como parámetros ($1, $2...), nunca pegados al SQL.
const SEARCH_CONDITIONS = `
  ($1 = '' OR REPLACE(REPLACE(REPLACE(LOWER(product_name), '-', ''), ' ', ''), '.', '') LIKE '%' || $1 || '%')
  AND ($2 = '' OR brand ILIKE '%' || $2 || '%')
  AND ($3 = '' OR LOWER(product_name) ~ $3)`;

function searchParams(filters: Filters): string[] {
  return [withoutSymbols(filters.query), filters.brand, categoryKeywordsForSql(filters.category)];
}

// Nombres de los productos de la página pedida, y cuántos hay en total.
async function findProductNames(filters: Filters): Promise<{ names: string[]; total: number }> {
  let order = 'MAX(price) - MIN(price) DESC, product_name'; // primero donde más se ahorra
  if (filters.sort === 'price_asc') order = 'MIN(price) ASC';
  if (filters.sort === 'price_desc') order = 'MIN(price) DESC';

  const result = await pool.query(
    `SELECT product_name, COUNT(*) OVER() AS total
     FROM reference_prices
     WHERE ${SEARCH_CONDITIONS}
     GROUP BY product_name
     HAVING ($4 = 0 OR MIN(price) >= $4) AND ($5 = 0 OR MIN(price) <= $5)
     ORDER BY ${order}
     LIMIT ${PAGE_SIZE} OFFSET $6`,
    [...searchParams(filters), filters.minPrice, filters.maxPrice, filters.offset]
  );
  return {
    names: result.rows.map(row => row.product_name),
    total: Number(result.rows[0]?.total ?? 0)
  };
}

// Último precio que pagó el usuario por cada producto en cada supermercado.
async function findUserPrices(userId: number, filters: Filters) {
  const result = await pool.query(
    `SELECT DISTINCT ON (pr.name, p.supermarket) pr.name AS product_name, p.supermarket, pr.price
     FROM products pr
     JOIN purchases p ON p.id = pr.purchase_id
     WHERE p.user_id = $1
       AND ($2 = '' OR REPLACE(REPLACE(REPLACE(LOWER(pr.name), '-', ''), ' ', ''), '.', '') LIKE '%' || $2 || '%')
     ORDER BY pr.name, p.supermarket, p.purchase_date DESC`,
    [userId, withoutSymbols(filters.query)]
  );
  return result.rows;
}

// Los productos del usuario no pasan por los filtros del SQL, así que se revisan acá.
function matchesFilters(product: ReturnType<typeof buildComparison>, filters: Filters): boolean {
  return (!filters.category || product.category === filters.category)
    && (!filters.brand || product.brand.toLowerCase().includes(filters.brand.toLowerCase()))
    && (!filters.minPrice || product.cheapestPrice >= filters.minPrice)
    && (!filters.maxPrice || product.cheapestPrice <= filters.maxPrice);
}

// Las 20 marcas con más productos, para sugerirlas en los filtros.
async function findTopBrands(filters: Filters): Promise<string[]> {
  const result = await pool.query(
    `SELECT brand FROM reference_prices
     WHERE ${SEARCH_CONDITIONS} AND brand <> ''
     GROUP BY brand
     ORDER BY COUNT(DISTINCT product_name) DESC
     LIMIT 20`,
    searchParams(filters)
  );
  return result.rows.map(row => row.brand);
}

// Cuántos productos hay de cada categoría, para los botones de la pantalla.
async function countByCategory(filters: Filters): Promise<Record<string, number>> {
  const result = await pool.query(
    `SELECT DISTINCT product_name FROM reference_prices WHERE ${SEARCH_CONDITIONS} LIMIT 4000`,
    searchParams(filters)
  );
  const counts: Record<string, number> = {};
  for (const row of result.rows) {
    const category = detectCategory(row.product_name);
    counts[category] = (counts[category] ?? 0) + 1;
  }
  return counts;
}

// Arma la comparación de un producto: del precio más barato al más caro.
function buildComparison(name: string, brand: string, entries: PriceEntry[]) {
  const prices = [...entries].sort((a, b) => a.price - b.price);
  const cheapest = prices[0];
  const mostExpensive = prices[prices.length - 1];
  const savings = mostExpensive.price - cheapest.price;

  return {
    productName: cleanProductName(name),
    brand,
    category: detectCategory(name),
    prices,
    cheapestAt: cheapest.supermarket,
    cheapestPrice: cheapest.price,
    maxSavings: savings,
    savingsPct: Math.round((savings / mostExpensive.price) * 100)
  };
}

// GET /prices/compare?query=&category=&brand=&minPrice=&maxPrice=&sort=&offset=
router.get('/compare', async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const filters = readFilters(req.query);
    const isFirstPage = filters.offset === 0;

    const { names, total } = await findProductNames(filters);
    const reference = await pool.query(
      'SELECT product_name, supermarket, price, brand FROM reference_prices WHERE product_name = ANY($1)',
      [names]
    );
    // Los precios propios se muestran solo en la primera página.
    const userPrices = isFirstPage ? await findUserPrices(req.userId!, filters) : [];

    // Junta los precios por producto. Van primero los del usuario: si para un supermercado
    // hay precio propio, no se agrega el de referencia.
    const products = new Map<string, ProductPrices>();
    const addPrice = (row: any, isUserData: boolean) => {
      const key = removeAccents(row.product_name);
      const product: ProductPrices = products.get(key) ?? { name: row.product_name, brand: '', entries: [] };
      const supermarket = cleanSupermarketName(row.supermarket).toLowerCase();
      if (!product.entries.some(entry => entry.supermarket === supermarket)) {
        product.entries.push({ supermarket, price: parseFloat(row.price), isUserData });
      }
      product.brand = product.brand || row.brand || '';
      products.set(key, product);
    };
    userPrices.forEach(row => addPrice(row, true));
    reference.rows.forEach(row => addPrice(row, false));

    const comparisons = [...products.values()]
      .map(p => buildComparison(p.name, p.brand, p.entries))
      .filter(c => matchesFilters(c, filters));

    if (filters.sort === 'price_asc') {
      comparisons.sort((a, b) => a.cheapestPrice - b.cheapestPrice);
    } else if (filters.sort === 'price_desc') {
      comparisons.sort((a, b) => b.cheapestPrice - a.cheapestPrice);
    } else {
      comparisons.sort((a, b) => b.maxSavings - a.maxSavings);
    }

    const updated = await pool.query('SELECT MAX(updated_at) AS last FROM reference_prices');

    res.json({
      comparisons,
      total,
      hasMore: filters.offset + PAGE_SIZE < total,
      offset: filters.offset,
      brands: isFirstPage ? await findTopBrands(filters) : [],
      categoryCounts: isFirstPage && !filters.category ? await countByCategory(filters) : {},
      source: 'SEPA - preciosclaros.gob.ar',
      lastUpdated: updated.rows[0].last,
      isEmpty: comparisons.length === 0
    });
  } catch (err) {
    console.error('Error en /prices/compare:', err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// GET /prices/cheapest-summary — qué supermercado conviene en general.
// Los números los calcula nuestro código; la IA solo redacta la frase.
router.get('/cheapest-summary', async (_req: AuthRequest, res: Response): Promise<void> => {
  try {
    const summary = await computeCheapestSummary();
    if (!summary) {
      res.json({ isEmpty: true });
      return;
    }

    // Frase de respaldo, por si la IA no responde.
    let headline = `${summary.cheapestSupermarket} tiene el precio más bajo en ${summary.productsWon} de ${summary.productsCompared} productos. Ahorro promedio: ${summary.avgSavingsPct}%.`;
    try {
      const prompt = `Reescribí esta frase en español, corta y clara, en tercera persona, sin cambiar los números, sin asteriscos y sin comillas: ${headline}`;
      headline = await askGemini(MODELS_FOR_TEXT, [{ role: 'user', parts: [{ text: prompt }] }]);
    } catch {
      console.log('La IA no respondió: se usa la frase de respaldo');
    }

    res.json({ ...summary, isEmpty: false, headline: headline.trim() });
  } catch (err) {
    console.error('Error en /prices/cheapest-summary:', err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

export default router;
