// Pruebas de la comparación de productos que se venden por peso.
import test from 'node:test';
import assert from 'node:assert';
import { getKilos, pricesForKilos } from '../src/routes/purchaseComparison';

test('saca los kilos de la descripción del producto', () => {
  assert.strictEqual(getKilos('1.27 kg'), 1.27);
  assert.strictEqual(getKilos('Sin sal, 1 kg'), 0);
  assert.strictEqual(getKilos(null), 0);
});

test('el precio por kilo se multiplica por el peso', () => {
  const rows = [{ product_name: 'Asado de Tira x Kg', supermarket: 'Vea', price: 10000 }];
  assert.strictEqual(pricesForKilos(rows, 1.27)[0].price, 12700);
});

test('un producto por peso no se compara con un paquete cerrado', () => {
  const rows = [{ product_name: 'Papas Noisette Mc Cain 600 Gr', supermarket: 'Dia', price: 10654 }];
  assert.deepStrictEqual(pricesForKilos(rows, 0.12), []);
});
