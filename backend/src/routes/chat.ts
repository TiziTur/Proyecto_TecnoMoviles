// chat.ts — Asistente que responde preguntas sobre las compras del usuario.
import { Router, Response } from 'express';
import pool from '../db';
import { authMiddleware, AuthRequest } from '../middleware/auth';
import { computeCheapestSummary } from '../lib/cheapestSummary';
import { askGemini, GeminiMessage, MODELS_FOR_TEXT } from '../lib/gemini';

const router = Router();
router.use(authMiddleware);

// Trae las últimas 100 compras del usuario, cada una con su lista de productos.
async function loadPurchases(userId: number): Promise<any[]> {
  const result = await pool.query(
    `SELECT p.supermarket, p.total,
            TO_CHAR(p.purchase_date, 'DD/MM/YYYY') AS date,
            STRING_AGG(pr.name || ' x' || pr.quantity || ' a $' || pr.price, ', ') AS products
     FROM purchases p
     LEFT JOIN products pr ON pr.purchase_id = p.id
     WHERE p.user_id = $1
     GROUP BY p.id
     ORDER BY p.purchase_date DESC
     LIMIT 100`,
    [userId]
  );
  return result.rows;
}

// Arma las instrucciones para la IA con los datos reales del usuario.
async function buildInstructions(userId: number): Promise<string> {
  const purchases = await loadPurchases(userId);
  const total = purchases.reduce((sum, p) => sum + parseFloat(p.total), 0);
  const history = purchases
    .map(p => `- ${p.date}, ${p.supermarket}, $${p.total}: ${p.products ?? 'sin productos cargados'}`)
    .join('\n');

  const prices = await computeCheapestSummary();
  const pricesText = prices
    ? `${prices.cheapestSupermarket} es el más barato en ${prices.productsWon} de ${prices.productsCompared} productos comparados.`
    : 'Sin datos.';

  return `Sos el asistente de Klarity, una app para controlar gastos de supermercado.
Hoy es ${new Date().toLocaleDateString('es-AR')}.

COMPRAS DEL USUARIO (${purchases.length} en total, $${total.toFixed(2)} gastados):
${history || 'Todavía no tiene compras.'}

PRECIOS EN GENERAL: ${pricesText}

Respondé en español, de forma amigable y en menos de 200 palabras.
Usá solo estos datos. Si la respuesta no está acá, decilo: no inventes.`;
}

// POST /chat
// Recibe: { message, history: [{ role: "user" | "model", text }] }   Devuelve: { reply }
router.post('/', async (req: AuthRequest, res: Response): Promise<void> => {
  const { message, history = [] } = req.body;
  if (!message?.trim()) {
    res.status(400).json({ error: 'Se requiere un mensaje' });
    return;
  }

  try {
    const messages: GeminiMessage[] = [
      { role: 'user', parts: [{ text: await buildInstructions(req.userId!) }] },
      { role: 'model', parts: [{ text: '¡Listo! ¿Qué querés saber de tus compras?' }] },
      ...history.map((h: any) => ({ role: h.role, parts: [{ text: h.text }] })),
      { role: 'user', parts: [{ text: message }] }
    ];
    res.json({ reply: await askGemini(MODELS_FOR_TEXT, messages) });
  } catch (err) {
    console.error('Error en el chat:', err);
    res.status(502).json({ error: 'El asistente no está disponible' });
  }
});

export default router;
