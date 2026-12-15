// ticket.ts — Escaneo de tickets con IA.
import { Router, Response } from 'express';
import { authMiddleware, AuthRequest } from '../middleware/auth';
import { readTicket } from '../lib/ticketReader';

const router = Router({ mergeParams: true });
router.use(authMiddleware);

// POST /purchases/:purchaseId/scan-ticket
// Recibe: { images: [{ imageBase64, mimeType }] }
// Devuelve: { supermarket, date, time, total, products }
router.post('/', async (req: AuthRequest, res: Response): Promise<void> => {
  const { images } = req.body;

  if (!Array.isArray(images) || images.length === 0) {
    res.status(400).json({ error: 'Falta la foto del ticket' });
    return;
  }

  try {
    res.json(await readTicket(images));
  } catch (err) {
    console.error('Error al leer el ticket:', err);
    res.status(502).json({ error: 'No se pudo leer el ticket' });
  }
});

export default router;
