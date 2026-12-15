// catalog.ts — Vincula los productos de un ticket con el catálogo de precios (SEPA).
import { Router, Response } from 'express';
import pool from '../db';
import { authMiddleware, AuthRequest } from '../middleware/auth';
import { matchWithCatalog } from '../lib/catalogSearch';

const router = Router();
router.use(authMiddleware);

// POST /products/match-seed — busca automáticamente el vínculo de cada producto
// Recibe: { products: [{ name, code }] }   Devuelve: { matches } en el mismo orden
router.post('/match-seed', async (req: AuthRequest, res: Response): Promise<void> => {
  const { products } = req.body;
  if (!Array.isArray(products)) {
    res.status(400).json({ error: 'Falta la lista de productos' });
    return;
  }
  try {
    const matches = await Promise.all(products.map(product => matchWithCatalog(product.name, product.code)));
    res.json({ matches });
  } catch (err) {
    console.error('Error en match-seed:', err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// GET /products/seed-search?query= — búsqueda manual en el catálogo
router.get('/seed-search', async (req: AuthRequest, res: Response): Promise<void> => {
  const query = String(req.query.query ?? '').trim();
  if (query.length < 2) {
    res.json([]);
    return;
  }
  try {
    const result = await pool.query(
      `SELECT DISTINCT product_name, brand
       FROM reference_prices
       WHERE product_name ILIKE '%' || $1 || '%'
       ORDER BY product_name
       LIMIT 20`,
      [query]
    );
    res.json(result.rows.map(row => ({ productName: row.product_name, brand: row.brand ?? '' })));
  } catch (err) {
    console.error('Error en seed-search:', err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

export default router;
