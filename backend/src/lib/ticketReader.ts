// ticketReader.ts — Lee las fotos de un ticket y devuelve sus productos.
//
// Son dos pasos:
//   1. La IA copia lo que está impreso en el ticket (no hace cuentas).
//   2. Nuestro código calcula el precio final de cada producto.
import { askGemini, GeminiMessage, MODELS_FOR_IMAGES } from './gemini';
import { toTitleCase } from './productNames';
import { findSupermarket } from './supermarkets';

export interface TicketImage {
  imageBase64: string;
  mimeType?: string;
}

// Un renglón del ticket, tal como lo copia la IA.
export interface TicketLine {
  name: string;
  code: string;
  quantity: number;   // unidades (2) o kilos (1.270)
  lineTotal: number;  // importe impreso a la derecha
  discount: number;   // descuentos de ese producto, en positivo
  category: string;
}

// Todo lo que la IA copia del ticket.
interface RawTicket {
  supermarket: string;
  date: string;
  time: string;
  total: number;
  products: TicketLine[];
}

// Un producto listo para guardar en la compra.
export interface TicketProduct {
  name: string;
  code: string;
  description: string;
  category: string;
  quantity: number;
  price: number;
}

const CATEGORIES = [
  'Alimento', 'Bebida', 'Lácteo', 'Carne', 'Limpieza',
  'Perfumería', 'Snack', 'Congelado', 'Panadería', 'Otro'
];

const PROMPT = `Sos un lector de tickets de supermercados argentinos. Copiá los datos impresos, sin hacer cuentas.

FOTOS: si hay varias, son partes seguidas de UN MISMO ticket y se pueden superponer. Un renglón que se ve en dos fotos va una sola vez (usá la foto donde se lee mejor).

PRODUCTOS: cada producto ocupa varias líneas y el orden cambia según el supermercado. Ejemplos:
  2,0000 x 2099,0000                 <- cantidad x precio (puede no estar, o estar debajo)
  CHECK LECHE UAT DESC               <- name
  7799120000993 (0.00%)    4198.00   <- code, IVA (ignorar) y lineTotal
  $1299 CHECK LEC $-1600.00          <- descuento: discount = 1600

  cerveza BRAHMA LAT 473 ml. (21,00)             <- name, IVA (ignorar)
  4x2.613,00 / 7792798005888     10.452,00       <- cantidad x precio / code, y lineTotal
  50% LIQUIDA DV CBA             -5.226,00       <- descuento: discount = 5226
- quantity: el número antes de la "x". Si no aparece, es 1. Si se vende por peso, poné los kilos (ejemplo 1.270).
- lineTotal: el importe de la derecha, antes del descuento.
- discount: el importe negativo que está debajo del producto, en positivo. Si hay varios, sumalos. Si no hay, 0.
- El número entre paréntesis al lado del nombre o del código es IVA, nunca un descuento. No lo copies en el nombre.
- Si el mismo producto aparece en dos renglones distintos (por ejemplo dos bandejas de carne), son dos productos.
- Si el nombre no se lee pero sí el código y el importe, usá como nombre "Producto" y el código. No inventes nombres.

TICKET:
- total: el TOTAL final que se pagó. Si no se ve, 0.
- date en formato AAAA-MM-DD y time en formato HH:MM. Si no se ven, dejalos vacíos.
- supermarket: el nombre comercial (ejemplo "Changomas").
- Si al final hay un resumen de DESCUENTOS, ignoralo: ya están debajo de cada producto.
- No incluyas como productos: subtotal, total, impuestos, medios de pago ni vuelto.

NÚMEROS: en el ticket "14.400,00" y "14400.00" significan lo mismo: 14400.`;

// Forma exacta del JSON que tiene que devolver la IA.
const SCHEMA = {
  type: 'object',
  properties: {
    supermarket: { type: 'string' },
    date: { type: 'string' },
    time: { type: 'string' },
    total: { type: 'number' },
    products: {
      type: 'array',
      items: {
        type: 'object',
        properties: {
          name: { type: 'string' },
          code: { type: 'string' },
          quantity: { type: 'number' },
          lineTotal: { type: 'number' },
          discount: { type: 'number' },
          category: { type: 'string', enum: CATEGORIES }
        },
        required: ['name', 'code', 'quantity', 'lineTotal', 'discount', 'category']
      }
    }
  },
  required: ['supermarket', 'date', 'time', 'total', 'products']
};

// Lee todas las fotos juntas y devuelve los datos del ticket.
export async function readTicket(images: TicketImage[]) {
  const message: GeminiMessage = {
    role: 'user',
    parts: [
      { text: PROMPT },
      ...images.map(image => ({
        inlineData: { mimeType: image.mimeType ?? 'image/jpeg', data: image.imageBase64 }
      }))
    ]
  };

  const answer = await askGemini(MODELS_FOR_IMAGES, [message], SCHEMA);
  const ticket = JSON.parse(answer) as RawTicket;

  return {
    supermarket: findSupermarket(ticket.supermarket) ?? (toTitleCase(ticket.supermarket) || null),
    date: ticket.date || null,
    time: ticket.time || null,
    total: ticket.total,
    products: ticket.products.map(toProduct).filter(product => product.price > 0)
  };
}

// Calcula el precio final por unidad de un renglón.
// Lo que se vende por peso se guarda como 1 unidad con el importe pagado.
export function toProduct(line: TicketLine): TicketProduct {
  const isSoldByWeight = !Number.isInteger(line.quantity);
  const units = isSoldByWeight || line.quantity < 1 ? 1 : line.quantity;
  const paid = line.lineTotal - Math.abs(line.discount);

  return {
    name: line.name,
    code: line.code,
    description: isSoldByWeight ? `${line.quantity} kg` : '',
    category: line.category,
    quantity: units,
    price: Math.round((paid / units) * 100) / 100
  };
}
