// Pruebas de categorías y nombres de productos.
import test from 'node:test';
import assert from 'node:assert';
import { detectCategory } from '../src/lib/categories';
import { cleanProductName, cleanSupermarketName } from '../src/lib/productNames';
import { findSupermarket } from '../src/lib/supermarkets';

test('detecta la categoría aunque el nombre tenga tildes o eñes', () => {
  assert.strictEqual(detectCategory('PAÑUELOS DESCARTABLES'), 'Papel');
  assert.strictEqual(detectCategory('Cerveza Quilmes 473ml'), 'Bebida');
  assert.strictEqual(detectCategory('Tornillo'), 'Alimento');
});

test('no confunde palabras que contienen a otra', () => {
  assert.strictEqual(detectCategory('Barra Flow Almendras Con Chocolate 30g'), 'Golosinas'); // no es "cola"
  assert.strictEqual(detectCategory('Bife bovino'), 'Carne y Fiambre'); // no es "vino"
  assert.strictEqual(detectCategory('Coca-Cola 1.5L'), 'Bebida');
  assert.strictEqual(detectCategory('7UP Free Pet'), 'Bebida');
  assert.strictEqual(detectCategory('Cafe'), 'Almacén');
});

test('saca la parte legal del nombre del supermercado', () => {
  assert.strictEqual(cleanSupermarketName('ESTACION LIMA S.A.'), 'ESTACION LIMA');
  assert.strictEqual(cleanSupermarketName('Deheza S.A.I.C.F. e I.'), 'Deheza');
  assert.strictEqual(cleanSupermarketName('Cooperativa Obrera Limitada de Consumo y Vivienda'), 'Cooperativa Obrera');
  assert.strictEqual(cleanSupermarketName('Super Mami'), 'Super Mami');
});

test('deja prolijo el nombre y la medida', () => {
  assert.strictEqual(cleanProductName('GASEOSA COLA X1.5LT'), 'Gaseosa Cola 1.5L');
  assert.strictEqual(cleanProductName('CERVEZA X6 X 473ML'), 'Cerveza 6x473ml');
});

test('reconoce el supermercado aunque el ticket lo escriba distinto', () => {
  assert.strictEqual(findSupermarket('Hiper ChangoMás'), 'Changomas');
  assert.strictEqual(findSupermarket('DISCO CARLOS PAZ-CENTRO'), 'Disco');
  assert.strictEqual(findSupermarket('Farmacia Eden'), null);
});
