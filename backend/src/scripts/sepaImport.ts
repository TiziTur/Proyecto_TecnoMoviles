// sepaImport.ts — Actualiza los precios de referencia con el archivo diario del SEPA (Precios Claros).
// Lo ejecuta el servidor cuando los precios quedan viejos. A mano: npm run seed:sepa
//
// El archivo es un ZIP que adentro tiene un ZIP por cadena, y cada uno trae:
//   comercio.csv  -> nombres de los supermercados de la cadena
//   productos.csv -> precio de cada producto en cada sucursal
//
// Pasos: descargar -> leer las cadenas conocidas -> quedarse con lo comparable -> guardar.
import * as fs from 'fs';
import * as os from 'os';
import * as path from 'path';
import * as readline from 'readline';
import { Readable } from 'stream';
import { pipeline } from 'stream/promises';
import unzipper from 'unzipper';
import pool from '../db';

const DATASET_URL = process.env.SEPA_URL ?? 'https://datos.produccion.gob.ar/api/3/action/package_show?id=sepa-precios';
const MAX_PRODUCTS = 20_000;  // los que más cadenas venden; más haría lentas las búsquedas
const MAX_PRICE = 100_000;    // por encima suelen ser electrodomésticos

// Supermercados que se comparan, y cómo reconocerlos en el archivo.
const CHAINS = [
  { name: 'Carrefour', pattern: /carrefour/i },
  { name: 'Coto', pattern: /\bcoto\b/i },
  { name: 'Jumbo', pattern: /jumbo/i },
  { name: 'Disco', pattern: /\bdisco\b/i },
  { name: 'Vea', pattern: /\bvea\b/i },
  { name: 'Dia', pattern: /\bd[ií]a\b/i },
  { name: 'Changomas', pattern: /chango/i },
  { name: 'La Anónima', pattern: /an[oó]nima/i },
  { name: 'Cooperativa Obrera', pattern: /cooperativa obrera/i },
  { name: 'Libertad', pattern: /libertad/i },
  { name: 'Super Mami', pattern: /mami|dinosaurio/i },
  { name: 'Cordiez', pattern: /cordiez/i }
];

// Un producto, identificado por su código de barras, con sus precios en cada cadena.
export interface SepaProduct {
  code: string;
  name: string;
  brand: string;
  prices: Map<string, { sum: number; count: number }>; // para promediar las sucursales
}

// ── Paso 1: descargar ─────────────────────────────────────

async function downloadLatestFile(destination: string): Promise<void> {
  const dataset = await (await fetch(DATASET_URL)).json() as any;
  const newest = dataset.result.resources
    .filter((file: any) => file.format === 'ZIP')
    .sort((a: any, b: any) => b.last_modified.localeCompare(a.last_modified))[0];

  console.log(`[sepa] Descargando "${newest.description}"...`);
  const response = await fetch(newest.url);
  if (!response.ok) throw new Error(`Error ${response.status} al descargar el archivo`);
  await pipeline(Readable.fromWeb(response.body as any), fs.createWriteStream(destination));
}

// ── Paso 2: leer las cadenas ──────────────────────────────

// Abre el ZIP principal y lee, de a uno, el ZIP de cada cadena.
async function readAllChains(zipPath: string, tempFolder: string): Promise<Map<string, SepaProduct>> {
  const products = new Map<string, SepaProduct>();
  const mainZip = await unzipper.Open.file(zipPath);
  const chainPath = path.join(tempFolder, 'cadena.zip');

  for (const file of mainZip.files.filter(f => f.path.endsWith('.zip'))) {
    try {
      await pipeline(file.stream(), fs.createWriteStream(chainPath));
      await readChain(chainPath, products);
    } catch (err: any) {
      console.error(`[sepa] Se saltea ${file.path}: ${err.message}`); // una cadena mal cargada no frena al resto
    }
  }
  return products;
}

async function readChain(zipPath: string, products: Map<string, SepaProduct>): Promise<void> {
  const zip = await unzipper.Open.file(zipPath);
  const storesFile = zip.files.find(f => f.path === 'comercio.csv');
  const productsFile = zip.files.find(f => f.path === 'productos.csv');
  if (!storesFile || !productsFile) return;

  // Una empresa puede tener varios supermercados (ej. Cencosud: Jumbo, Disco y Vea).
  const chainById = new Map<string, string>();
  const stores = (await storesFile.buffer()).toString('utf8').split('\n').map(line => line.split('|'));
  const idColumn = stores[0].indexOf('id_bandera');
  const nameColumn = stores[0].indexOf('comercio_bandera_nombre');
  for (const row of stores.slice(1)) {
    const chain = CHAINS.find(c => c.pattern.test(row[nameColumn] ?? ''));
    if (chain) chainById.set(row[idColumn], chain.name);
  }
  if (chainById.size === 0) return; // no es una cadena conocida

  // El archivo de productos es muy grande: se lee línea por línea para no llenar la memoria.
  let columns: string[] | null = null;
  for await (const line of readline.createInterface({ input: productsFile.stream() })) {
    const values = line.split('|');
    if (!columns) {
      columns = values;
      continue;
    }
    const get = (column: string) => values[columns!.indexOf(column)]?.trim() ?? '';
    const chain = chainById.get(get('id_bandera'));
    const price = parseFloat(get('productos_precio_lista'));
    if (chain && price > 0 && get('productos_ean') === '1') {
      addPrice(products, get('id_producto'), get('productos_descripcion'), get('productos_marca'), chain, price);
    }
  }
  console.log(`[sepa] Leído: ${[...new Set(chainById.values())].join(', ')}`);
}

function addPrice(
  products: Map<string, SepaProduct>, code: string, name: string, brand: string, chain: string, price: number
): void {
  let product = products.get(code);
  if (!product) {
    product = { code, name, brand, prices: new Map() };
    products.set(code, product);
  }
  if (name.length > product.name.length) product.name = name; // se queda con el nombre más completo

  const current = product.prices.get(chain) ?? { sum: 0, count: 0 };
  product.prices.set(chain, { sum: current.sum + price, count: current.count + 1 });
}

// ── Paso 3: quedarse con lo que se puede comparar ─────────

export interface PriceRow {
  code: string;
  name: string;
  brand: string;
  supermarket: string;
  price: number;
}

export function chooseComparable(products: SepaProduct[]): PriceRow[] {
  const usedNames = new Set<string>(); // el nombre no se puede repetir entre dos productos
  const rows: PriceRow[] = [];
  let count = 0;

  // Primero los productos que se venden en más cadenas.
  for (const product of [...products].sort((a, b) => b.prices.size - a.prices.size)) {
    const prices = removeWrongPrices(averagePrices(product));
    if (prices.length < 2 || prices.some(p => p.price > MAX_PRICE) || usedNames.has(product.name)) continue;

    usedNames.add(product.name);
    for (const { supermarket, price } of prices) {
      rows.push({ code: product.code, name: product.name, brand: product.brand, supermarket, price });
    }
    count++;
    if (count === MAX_PRODUCTS) break;
  }
  return rows;
}

// Precio promedio entre las sucursales de cada cadena.
function averagePrices(product: SepaProduct) {
  return [...product.prices].map(([supermarket, { sum, count }]) => ({
    supermarket,
    price: Math.round((sum / count) * 100) / 100
  }));
}

// Descarta precios mal cargados: menos de la mitad o más del doble que el precio del medio.
function removeWrongPrices(prices: Array<{ supermarket: string; price: number }>) {
  const sorted = prices.map(p => p.price).sort((a, b) => a - b);
  const middle = sorted[Math.floor(sorted.length / 2)];
  return prices.filter(p => p.price >= middle / 2 && p.price <= middle * 2);
}

// ── Paso 4: guardar ───────────────────────────────────────

// Reemplaza todos los precios. Si algo falla, el ROLLBACK deja los que estaban.
async function savePrices(rows: PriceRow[]): Promise<void> {
  const client = await pool.connect();
  try {
    await client.query('BEGIN');
    await client.query('DELETE FROM reference_prices');
    for (let i = 0; i < rows.length; i += 5000) {
      const batch = rows.slice(i, i + 5000);
      await client.query(
        `INSERT INTO reference_prices (code, product_name, brand, supermarket, price)
         SELECT * FROM UNNEST($1::text[], $2::text[], $3::text[], $4::text[], $5::numeric[])`,
        [batch.map(r => r.code), batch.map(r => r.name), batch.map(r => r.brand),
         batch.map(r => r.supermarket), batch.map(r => r.price)]
      );
    }
    await client.query('COMMIT');
  } catch (err) {
    await client.query('ROLLBACK');
    throw err;
  } finally {
    client.release();
  }
}

async function main() {
  const tempFolder = fs.mkdtempSync(path.join(os.tmpdir(), 'sepa-'));
  try {
    const zipPath = path.join(tempFolder, 'sepa.zip');
    await downloadLatestFile(zipPath);
    const products = await readAllChains(zipPath, tempFolder);
    const rows = chooseComparable([...products.values()]);
    if (rows.length === 0) throw new Error('El archivo no trajo precios para comparar');
    await savePrices(rows);
    console.log(`[sepa] Listo: ${rows.length} precios actualizados`);
  } catch (err) {
    console.error('[sepa] No se pudieron actualizar los precios:', err);
    process.exitCode = 1;
  } finally {
    fs.rmSync(tempFolder, { recursive: true, force: true });
    await pool.end();
  }
}

// Se ejecuta solo cuando se lo llama como programa, no cuando lo importan los tests.
if (require.main === module) main();
