// Pruebas de la selección de precios del SEPA.
import test from 'node:test';
import assert from 'node:assert';
import { chooseComparable, SepaProduct } from '../src/scripts/sepaImport';

// Crea un producto de prueba con un precio por supermercado.
function product(code: string, prices: Record<string, number>): SepaProduct {
  const entries = Object.entries(prices).map(([chain, price]) => [chain, { sum: price, count: 1 }] as const);
  return { code, name: `Producto ${code}`, brand: '', prices: new Map(entries) };
}

test('guarda solo los productos que se venden en dos o más cadenas', () => {
  const rows = chooseComparable([product('1', { Coto: 1000 }), product('2', { Coto: 1000, Vea: 1100 })]);
  assert.deepStrictEqual(rows.map(r => r.code), ['2', '2']);
});

test('descarta los precios mal cargados', () => {
  const rows = chooseComparable([product('1', { Coto: 1000, Vea: 1100, Dia: 1 })]);
  assert.deepStrictEqual(rows.map(r => r.supermarket), ['Coto', 'Vea']);
});

test('promedia las sucursales de una cadena', () => {
  const item = product('1', { Vea: 1000 });
  item.prices.set('Coto', { sum: 3000, count: 3 }); // tres sucursales
  const coto = chooseComparable([item]).find(r => r.supermarket === 'Coto');
  assert.strictEqual(coto?.price, 1000);
});
