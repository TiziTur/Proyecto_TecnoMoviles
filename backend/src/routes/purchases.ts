// purchases.ts — Compras del usuario: listar, ver, crear, editar y eliminar.
import { Router, Response } from 'express';
import pool from '../db';
import { authMiddleware, AuthRequest } from '../middleware/auth';
import { toPurchaseJson } from '../lib/json';

const router = Router();
router.use(authMiddleware);

// GET /purchases — todas las compras con sus productos, de la más nueva a la más vieja
router.get('/', async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const purchases = await pool.query(
      'SELECT * FROM purchases WHERE user_id = $1 ORDER BY purchase_date DESC, purchase_time DESC',
      [req.userId]
    );
    const products = await pool.query(
      `SELECT pr.* FROM products pr
       JOIN purchases p ON p.id = pr.purchase_id
       WHERE p.user_id = $1
       ORDER BY pr.id`,
      [req.userId]
    );
    res.json(purchases.rows.map(purchase =>
      toPurchaseJson(purchase, products.rows.filter(product => product.purchase_id === purchase.id))
    ));
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// GET /purchases/:id — una compra con sus productos
router.get('/:id', async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const purchase = await pool.query(
      'SELECT * FROM purchases WHERE id = $1 AND user_id = $2',
      [req.params.id, req.userId]
    );
    if (purchase.rows.length === 0) {
      res.status(404).json({ error: 'Compra no encontrada' });
      return;
    }
    const products = await pool.query(
      'SELECT * FROM products WHERE purchase_id = $1 ORDER BY id',
      [req.params.id]
    );
    res.json(toPurchaseJson(purchase.rows[0], products.rows));
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// POST /purchases — crear compra. Empieza en $0 y suma a medida que se cargan productos.
router.post('/', async (req: AuthRequest, res: Response): Promise<void> => {
  const { purchase_date, purchase_time, supermarket } = req.body;

  if (!purchase_date || !supermarket) {
    res.status(400).json({ error: 'Fecha y supermercado son obligatorios' });
    return;
  }

  try {
    const result = await pool.query(
      `INSERT INTO purchases (user_id, purchase_date, purchase_time, supermarket)
       VALUES ($1, $2, $3, $4)
       RETURNING *`,
      [req.userId, purchase_date, purchase_time ?? '00:00', supermarket]
    );
    res.status(201).json(toPurchaseJson(result.rows[0]));
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// PUT /purchases/:id — editar compra. Lo que no se manda queda como estaba.
router.put('/:id', async (req: AuthRequest, res: Response): Promise<void> => {
  const { purchase_date, purchase_time, supermarket } = req.body;
  try {
    const result = await pool.query(
      `UPDATE purchases
       SET purchase_date = COALESCE($1, purchase_date),
           purchase_time = COALESCE($2, purchase_time),
           supermarket   = COALESCE($3, supermarket)
       WHERE id = $4 AND user_id = $5
       RETURNING *`,
      [purchase_date, purchase_time, supermarket, req.params.id, req.userId]
    );
    if (result.rows.length === 0) {
      res.status(404).json({ error: 'Compra no encontrada' });
      return;
    }
    const products = await pool.query('SELECT * FROM products WHERE purchase_id = $1 ORDER BY id', [req.params.id]);
    res.json(toPurchaseJson(result.rows[0], products.rows));
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// DELETE /purchases/:id — elimina la compra. Sus productos se borran solos (ON DELETE CASCADE).
router.delete('/:id', async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const result = await pool.query(
      'DELETE FROM purchases WHERE id = $1 AND user_id = $2 RETURNING id',
      [req.params.id, req.userId]
    );
    if (result.rows.length === 0) {
      res.status(404).json({ error: 'Compra no encontrada' });
      return;
    }
    res.status(204).send();
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

export default router;
