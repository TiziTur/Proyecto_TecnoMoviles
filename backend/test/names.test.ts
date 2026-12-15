// Pruebas de categorías y nombres de productos.
import test from 'node:test';
import assert from 'node:assert';
import { detectCategory } from '../src/lib/categories';
import { cleanProductName } from '../src/lib/productNames';

test('detecta la categoría aunque el nombre tenga tildes o eñes', () => {
  assert.strictEqual(detectCategory('PAÑUELOS DESCARTABLES'), 'Papel');
  assert.strictEqual(detectCategory('Cerveza Quilmes 473ml'), 'Bebida');
  assert.strictEqual(detectCategory('Tornillo'), 'Alimento');
});

test('deja prolijo el nombre y la medida', () => {
  assert.strictEqual(cleanProductName('GASEOSA COLA X1.5LT'), 'Gaseosa Cola 1.5L');
  assert.strictEqual(cleanProductName('CERVEZA X6 X 473ML'), 'Cerveza 6x473ml');
});
