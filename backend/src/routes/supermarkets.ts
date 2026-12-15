// supermarkets.ts — Lista de supermercados que la app muestra al crear una compra.
import { Router, Request, Response } from 'express';

const router = Router();

const SUPERMARKETS = [
  { id: 1, name: 'Carrefour' },
  { id: 2, name: 'Dia' },
  { id: 3, name: 'Coto' },
  { id: 4, name: 'Jumbo' },
  { id: 5, name: 'Vea' },
  { id: 6, name: 'La Anónima' },
  { id: 7, name: 'Walmart' },
  { id: 8, name: 'Changomas' },
  { id: 9, name: 'Makro' },
  { id: 10, name: 'Disco' },
  { id: 11, name: 'Super Mayorista' },
  { id: 12, name: 'Otro' }
];

// GET /supermarkets
router.get('/', (_req: Request, res: Response) => {
  res.json(SUPERMARKETS);
});

export default router;
