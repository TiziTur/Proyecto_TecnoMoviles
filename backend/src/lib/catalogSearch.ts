// catalogSearch.ts — Busca en el catálogo de precios (SEPA) el producto que más se parece
// al nombre que figura en un ticket.
import pool from '../db';
import { removeAccents } from './categories';

// Una fila del catálogo: un producto con su precio en un supermercado.
export interface CatalogRow {
  product_name: string;
  supermarket: string;
  price: number;
}

// "Leche La Serenísima 1L" -> ["leche", "serenisima"] (descarta palabras de menos de 3 letras)
export function getWords(name: string): string[] {
  return removeAccents(name)
    .replace(/[^a-z0-9\s]/g, ' ')
    .split(/\s+/)
    .filter(word => word.length >= 3);
}

// Cuántas palabras del ticket aparecen en el nombre del catálogo.
function countMatches(words: string[], catalogName: string): number {
  const name = removeAccents(catalogName);
  return words.filter(word => name.includes(word)).length;
}

// Devuelve las filas del catálogo más parecidas, ordenadas de mejor a peor.
export async function searchCatalog(ticketName: string): Promise<CatalogRow[]> {
  const words = getWords(ticketName);
  if (words.length === 0) return [];

  // Primero se piden las 3 primeras palabras juntas. Si no hay nada, solo la primera.
  let rows = await findRowsWithWords(words.slice(0, 3));
  if (rows.length === 0) rows = await findRowsWithWords(words.slice(0, 1));

  return rows
    .filter(row => countMatches(words, row.product_name) > 0)
    .sort((a, b) => countMatches(words, b.product_name) - countMatches(words, a.product_name));
}

async function findRowsWithWords(words: string[]): Promise<CatalogRow[]> {
  const result = await pool.query(
    `SELECT product_name, supermarket, price
     FROM reference_prices
     WHERE LOWER(product_name) LIKE ALL($1)
     LIMIT 100`,
    [words.map(word => `%${word}%`)]
  );
  return result.rows.map(row => ({ ...row, price: parseFloat(row.price) }));
}

// Nombre del producto del catálogo que tiene ese código de barras, o null.
async function findByCode(code: string): Promise<string | null> {
  const digits = code.replace(/\D/g, '');
  if (digits.length < 8) return null; // los códigos cortos son internos de cada supermercado
  const result = await pool.query(
    'SELECT product_name FROM reference_prices WHERE code = $1 LIMIT 1',
    [digits.padStart(13, '0')] // el SEPA los completa con ceros hasta 13 números
  );
  return result.rows[0]?.product_name ?? null;
}

// Busca a qué producto del catálogo corresponde un producto del ticket.
// Primero por código de barras, que es exacto. Si no está, por el nombre: se vincula solo
// cuando coincide el 70% de las palabras, y si no devuelve opciones para elegir.
export async function matchWithCatalog(ticketName: string, code = '') {
  const exactName = await findByCode(code);
  if (exactName) return { seedMatch: exactName, candidates: [exactName] };

  const words = getWords(ticketName);
  const rows = await searchCatalog(ticketName);
  const names = [...new Set(rows.map(row => row.product_name))]; // sin repetidos
  if (names.length === 0) return { seedMatch: null, candidates: [] };

  const matches = countMatches(words, names[0]);
  const isSafeMatch = matches >= 2 && matches / words.length >= 0.7;

  return {
    seedMatch: isSafeMatch ? names[0] : null,
    candidates: names.slice(0, 5)
  };
}
