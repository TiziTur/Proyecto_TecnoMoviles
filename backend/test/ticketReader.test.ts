// Pruebas del lector de tickets.
// Los datos salen de un ticket real de Changomas (total impreso: $206135.25).
import test from 'node:test';
import assert from 'node:assert';
import { toProduct, TicketLine } from '../src/lib/ticketReader';

// Arma un renglón: nombre, cantidad, importe y descuento.
function line(name: string, quantity: number, lineTotal: number, discount = 0): TicketLine {
  return { name, code: '', quantity, lineTotal, discount, category: 'Otro' };
}

const changomas: TicketLine[] = [
  line('CHECK LECHE UAT DESC', 2, 4198, 1600),
  line('MINICLST GRN M 1', 12, 9108),
  line('DONAS MIN', 12, 7188),
  line('TA NE CA 80G', 2, 5998, 2999),
  line('PALMERITA', 1, 5499, 824.85),
  line('CLIGHT POM HIBI 8G', 4, 2116, 529),
  line('ASADO DE TIRA BANDEJ', 1.270, 20572.70),
  line('ASADO DE TIRA BANDEJ', 1.488, 24104.10),
  line('PAPAS NOISET', 0.120, 1559.90),
  line('MILA PESCAD', 0.218, 4359.80),
  line('ADES 1LT', 2, 5898, 1474.50),
  line('JYJ COTONETE', 1, 3459, 518.85),
  line('RAPIDITA WRAP CLASIC', 1, 7376, 1106.40),
  line('PATA VTA MOS', 1.344, 9998),
  line('LEGITI ACE GIR 900ML', 1, 3779, 944.75),
  line('JGO CUBRE ALFOM 4PCS', 1, 50099, 22544.55),
  line('CCSA 2500CC', 1, 5489, 1789),
  line('FERNE BRANCA', 1, 18399, 5800),
  line('CUNN COLA CLAS 1500', 1, 2189, 547.25),
  line('HG CAMPERA', 1, 41199, 20599.50),
  line('HG BUZO HOODIE', 1, 41199, 20599.50),
  line('POLLO ROSTIZADO', 1.082, 14064.90),
  line('BSA 45X55 17', 2, 160)
];

// Ticket real de Disco con descuentos y productos por peso (total impreso: $149957.42).
const disco: TicketLine[] = [
  line('cerveza BRAHMA LAT 473 ml.', 4, 10452, 5226),
  line('BOCADO ANCHO NOVILLITO', 0.625, 8124.38),
  line('BOCADO ANCHO NOVILLITO', 0.607, 7890.39),
  line('MATAMBRE NOVILLITO', 1.617, 30721.38),
  line('Langost Pel crud', 0.368, 13980.32),
  line('Filet de Merluza', 0.674, 7407.26),
  line('Chorizo Bombon', 1, 8999, 3149.65),
  line('Salchicha parrillera', 1, 9049, 3167.15),
  line('PICADA ESPECIAL', 0.435, 5654.57),
  line('PICADA ESPECIAL', 0.436, 5667.56),
  line('Chocolate KIT KAT', 4, 11200, 5600),
  line('Barra FLOW almendras', 8, 8400, 4200),
  line('Palta Hass', 2, 1798),
  line('Chorizo Colorado', 0.272, 6772.80, 1693.20),
  line('Morcilla Bombon', 1, 7349, 2572.15),
  line('Salame LARIO', 0.161, 3814.09, 1334.93),
  line('Burratina Capresse', 1, 7850, 2747.50),
  line('Cuarto trasero de pollo', 1.924, 6347.28),
  line('Cuarto trasero de pollo', 1.546, 5100.25),
  line('Flautita', 4, 1996),
  line('PASEO CRACKER', 1, 1800),
  line('Manteca primer premio', 1, 3450),
  line('Salame FAMILIA GRION', 0.370, 7766.30, 1941.58)
];

function sum(ticket: TicketLine[]): string {
  return ticket.map(toProduct).reduce((total, p) => total + p.price * p.quantity, 0).toFixed(2);
}

test('la suma de los productos da el total impreso en el ticket', () => {
  assert.strictEqual(sum(changomas), '206135.25');
  assert.strictEqual(sum(disco), '149957.42');
});

test('el descuento se reparte entre las unidades', () => {
  const product = toProduct(line('CHECK LECHE', 2, 4198, 1600));
  assert.strictEqual(product.quantity, 2);
  assert.strictEqual(product.price, 1299);
});

test('lo que se vende por peso se guarda como una unidad', () => {
  const product = toProduct(line('ASADO DE TIRA', 1.27, 20572.7));
  assert.strictEqual(product.quantity, 1);
  assert.strictEqual(product.price, 20572.7);
  assert.strictEqual(product.description, '1.27 kg');
});

test('el descuento funciona aunque la IA lo copie en negativo', () => {
  assert.strictEqual(toProduct(line('PALMERITA', 1, 5499, -824.85)).price, 4674.15);
});
