// users.ts — Datos del usuario que inició sesión.
import { Router, Response } from 'express';
import pool from '../db';
import { authMiddleware, AuthRequest } from '../middleware/auth';
import { toUserJson } from '../lib/json';

const router = Router();
router.use(authMiddleware);

// GET /users/me — ver perfil
router.get('/me', async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const result = await pool.query('SELECT * FROM users WHERE id = $1', [req.userId]);
    if (result.rows.length === 0) {
      res.status(404).json({ error: 'Usuario no encontrado' });
      return;
    }
    res.json(toUserJson(result.rows[0]));
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

// PUT /users/me — modificar perfil. Lo que no se manda queda como estaba.
router.put('/me', async (req: AuthRequest, res: Response): Promise<void> => {
  const { firstName, lastName, email, phone } = req.body;
  try {
    const result = await pool.query(
      `UPDATE users
       SET first_name = COALESCE($1, first_name),
           last_name  = COALESCE($2, last_name),
           email      = COALESCE($3, email),
           phone      = COALESCE($4, phone)
       WHERE id = $5
       RETURNING *`,
      [firstName, lastName, email, phone, req.userId]
    );
    res.json(toUserJson(result.rows[0]));
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Error interno del servidor' });
  }
});

export default router;
