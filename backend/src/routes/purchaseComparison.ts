// purchaseComparison.ts — Calcula cuánto habría costado una compra en otros supermercados.
import { Router, Response } from 'express';
import pool from '../db';
import { cleanSupermarketName } from '../lib/productNames';
import { authMiddleware, AuthRequest } from '../middleware/auth';
import { matchWithCatalog, CatalogRow } from '../lib/catalogSearch';

const router = Router({ mergeParams: true });
router.use(authMiddleware);

// Un producto de la compra con su precio en cada supermercado del catálogo.
interface ComparedProduct {
  name: string;
  price: number;
  quantity: number;
  category: string;
  pricesBySupermarket: Map<string, CatalogRow>;
}

// Busca los precios de un producto en el catálogo: usa el producto que vinculó el usuario
// o, si no hay vínculo, el que coincide por código de barras o por nombre.
async function findPrices(product: any): Promise<Map<string, CatalogRow>> {
  let rows = await findRows(product.seed_product_name);
  if (rows.length === 0) {
    const match = await matchWithCatalog(product.name, product.code);
    rows = await findRows(match.seedMatch);
  }
  return new Map(rows.map(row => [row.supermarket, row]));
}

// Precio de un producto del catálogo en cada supermercado.
async function findRows(catalogName: string | null): Promise<CatalogRow[]> {
  const result = await pool.query(
    'SELECT product_name, supermarket, price FROM reference_prices WHERE product_name = $1',
    [catalogName]
  );
  return result.rows.map(row => ({ ...row, price: parseFloat(row.price) }));
}

// Suma la compra completa a precios de un supermercado.
// Si no tiene un producto, se usa el precio que pagó el usuario.
function compareWith(supermarket: string, products: ComparedProduct[], userTotal: number) {
  let total = 0;
  let matchedCount = 0;

  const details = products.map(product => {
    const match = product.pricesBySupermarket.get(supermarket);
    if (match) matchedCount++;
    const price = match?.price ?? product.price;
    total += price * product.quantity;

    return {
      ticketName: product.name,
      matchedName: match?.product_name ?? '',
      sepaPrice: price,
      ticketPrice: product.price,
      category: product.category
    };
  });

  const savings = userTotal - total;
  return {
    supermarket: cleanSupermarketName(supermarket),
    total,
    matchedCount,
    savings,
    savingsPct: userTotal > 0 ? Math.round((savings / userTotal) * 100) : 0,
    products: details
  };
}

// GET /purchases/:purchaseId/compare
router.get('/', async (req: AuthRequest, res: Response): Promise<void> => {
  const { purchaseId } = req.params;
  try {
    const purchase = await pool.query(
      'SELECT supermarket FROM purchases WHERE id = $1 AND user_id = $2',
      [purchaseId, req.userId]
    );
    if (purchase.rows.length === 0) {
      res.status(404).json({ error: 'Compra no encontrada' });
      return;
    }

    const rows = await pool.query('SELECT * FROM products WHERE purchase_id = $1 ORDER BY id', [purchaseId]);
    const products: ComparedProduct[] = await Promise.all(
      rows.rows.map(async row => ({
        name: row.name,
        price: parseFloat(row.price),
        quantity: row.quantity,
        category: row.category ?? '',
        pricesBySupermarket: await findPrices(row)
      }))
    );

    const userTotal = products.reduce((sum, p) => sum + p.price * p.quantity, 0);
    const supermarkets = new Set(products.flatMap(p => [...p.pricesBySupermarket.keys()]));

    res.json({
      purchaseId: Number(purchaseId),
      userTotal,
      supermarket: purchase.rows[0].supermarket,
      comparisons: [...supermarkets]
        .map(supermarket => compareWith(supermarket, products, userTotal))
        .sort((a, b) => a.total - b.total), // primero el más barato
      unmatchedProducts: products.filter(p => p.pricesBySupermarket.size === 0).map(p => p.name)
    });
  } catch (err) {
    console.error('Error al comparar la compra:', err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

export default router;
