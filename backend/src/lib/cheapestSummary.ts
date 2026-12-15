// cheapestSummary.ts — Calcula qué supermercado tiene los precios más bajos en general.
// Solo cuenta los productos que se venden en dos o más supermercados.
import pool from '../db';
import { cleanSupermarketName } from './productNames';

export interface CheapestSummary {
  cheapestSupermarket: string;
  productsCompared: number; // productos que se pudieron comparar
  productsWon: number;      // en cuántos fue el más barato
  totalSavings: number;     // ahorro contra el supermercado más caro
  avgSavingsPct: number;
}

export async function computeCheapestSummary(): Promise<CheapestSummary | null> {
  // Por cada producto: precio más bajo, precio más alto y quién tiene el más bajo.
  const result = await pool.query(`
    SELECT MIN(price) AS lowest,
           MAX(price) AS highest,
           (ARRAY_AGG(supermarket ORDER BY price))[1] AS winner
    FROM reference_prices
    GROUP BY product_name
    HAVING COUNT(DISTINCT supermarket) > 1
  `);
  if (result.rows.length === 0) return null;

  // Agrupa los productos según qué supermercado ganó.
  const wonBy = new Map<string, any[]>();
  for (const row of result.rows) {
    wonBy.set(row.winner, [...(wonBy.get(row.winner) ?? []), row]);
  }

  // El mejor supermercado es el que ganó más productos.
  const [cheapestSupermarket, won] = [...wonBy.entries()].sort((a, b) => b[1].length - a[1].length)[0];

  let totalSavings = 0;
  let totalPct = 0;
  for (const row of won) {
    const savings = row.highest - row.lowest;
    totalSavings += savings;
    totalPct += (savings / row.highest) * 100;
  }

  return {
    cheapestSupermarket: cleanSupermarketName(cheapestSupermarket),
    productsCompared: result.rows.length,
    productsWon: won.length,
    totalSavings: Math.round(totalSavings * 100) / 100,
    avgSavingsPct: Math.round(totalPct / won.length)
  };
}
