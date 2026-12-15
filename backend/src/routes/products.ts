// products.ts — Productos de una compra: listar, agregar, editar y eliminar.
import { Router, Response, NextFunction } from 'express';
import pool from '../db';
import { detectCategory } from '../lib/categories';
import { authMiddleware, AuthRequest } from '../middleware/auth';
import { toProductJson } from '../lib/json';

const router = Router({ mergeParams: true }); // mergeParams permite leer :purchaseId
router.use(authMiddleware);

// Controla que la compra sea del usuario antes de tocar sus productos.
router.use(async (req: AuthRequest, res: Response, next: NextFunction): Promise<void> => {
  try {
    const result = await pool.query(
      'SELECT id FROM purchases WHERE id = $1 AND user_id = $2',
      [req.params.purchaseId, req.userId]
    );
    if (result.rows.length === 0) {
      res.status(404).json({ error: 'Compra no encontrada' });
      return;
    }
    next();
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// Vuelve a calcular el total de la compra sumando sus productos.
async function updatePurchaseTotal(purchaseId: string): Promise<void> {
  await pool.query(
    `UPDATE purchases
     SET total = (SELECT COALESCE(SUM(price * quantity), 0) FROM products WHERE purchase_id = $1)
     WHERE id = $1`,
    [purchaseId]
  );
}

// GET /purchases/:purchaseId/products
router.get('/', async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const result = await pool.query(
      'SELECT * FROM products WHERE purchase_id = $1 ORDER BY id',
      [req.params.purchaseId]
    );
    res.json(result.rows.map(toProductJson));
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// POST /purchases/:purchaseId/products
router.post('/', async (req: AuthRequest, res: Response): Promise<void> => {
  const { purchaseId } = req.params;
  const { code, name, description, price, quantity, category, seed_product_name } = req.body;

  if (!name || price === undefined) {
    res.status(400).json({ error: 'Nombre y precio son obligatorios' });
    return;
  }

  try {
    const result = await pool.query(
      `INSERT INTO products (purchase_id, code, name, description, price, quantity, category, seed_product_name)
       VALUES ($1, $2, $3, $4, $5, $6, $7, $8)
       RETURNING *`,
      [purchaseId, code ?? '', name, description ?? '', price, quantity ?? 1, category || detectCategory(name), seed_product_name ?? null]
    );
    await updatePurchaseTotal(purchaseId);
    res.status(201).json(toProductJson(result.rows[0]));
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// PUT /purchases/:purchaseId/products/:productId — lo que no se manda queda como estaba
router.put('/:productId', async (req: AuthRequest, res: Response): Promise<void> => {
  const { purchaseId, productId } = req.params;
  const { code, name, description, price, quantity, category, seed_product_name } = req.body;

  try {
    const result = await pool.query(
      `UPDATE products
       SET code              = COALESCE($1, code),
           name              = COALESCE($2, name),
           description       = COALESCE($3, description),
           price             = COALESCE($4, price),
           quantity          = COALESCE($5, quantity),
           category          = COALESCE($6, category),
           seed_product_name = COALESCE($7, seed_product_name)
       WHERE id = $8 AND purchase_id = $9
       RETURNING *`,
      [code, name, description, price, quantity, category, seed_product_name, productId, purchaseId]
    );
    if (result.rows.length === 0) {
      res.status(404).json({ error: 'Producto no encontrado' });
      return;
    }
    await updatePurchaseTotal(purchaseId);
    res.json(toProductJson(result.rows[0]));
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// DELETE /purchases/:purchaseId/products/:productId
router.delete('/:productId', async (req: AuthRequest, res: Response): Promise<void> => {
  const { purchaseId, productId } = req.params;
  try {
    const result = await pool.query(
      'DELETE FROM products WHERE id = $1 AND purchase_id = $2 RETURNING id',
      [productId, purchaseId]
    );
    if (result.rows.length === 0) {
      res.status(404).json({ error: 'Producto no encontrado' });
      return;
    }
    await updatePurchaseTotal(purchaseId);
    res.status(204).send();
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

export default router;
