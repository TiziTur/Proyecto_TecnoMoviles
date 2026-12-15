// supermarkets.ts — Lista de supermercados que la app muestra al crear una compra.
import { Router, Request, Response } from 'express';
import { SUPERMARKET_NAMES } from '../lib/supermarkets';

const router = Router();

// GET /supermarkets
router.get('/', (_req: Request, res: Response) => {
  const names = [...SUPERMARKET_NAMES, 'Otro'];
  res.json(names.map((name, index) => ({ id: index + 1, name })));
});

export default router;
