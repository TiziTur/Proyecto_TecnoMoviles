// priceUpdater.ts — Mantiene al día los precios de la comparativa.
import { fork } from 'child_process';
import pool from '../db';

const MAX_AGE = '7 days';

// Se llama al iniciar el servidor. Si los precios están viejos, lanza la actualización en otro
// proceso: tarda unos minutos y así el servidor sigue respondiendo mientras tanto.
export async function updatePricesIfOld(): Promise<void> {
  try {
    // Agrega la columna del código de barras si la base es de una versión anterior.
    await pool.query(`
      ALTER TABLE reference_prices ADD COLUMN IF NOT EXISTS code TEXT DEFAULT '';
      CREATE INDEX IF NOT EXISTS idx_ref_prices_code ON reference_prices (code);
      CREATE INDEX IF NOT EXISTS idx_ref_prices_product ON reference_prices (product_name);
    `);

    const result = await pool.query(
      `SELECT COALESCE(MAX(updated_at) < NOW() - INTERVAL '${MAX_AGE}', TRUE) AS is_old FROM reference_prices`
    );
    if (!result.rows[0].is_old) return;

    console.log('Los precios están viejos: se actualizan en segundo plano');
    fork(require.resolve('../scripts/sepaImport'));
  } catch (err) {
    console.error('No se pudo revisar la fecha de los precios:', err);
  }
}
