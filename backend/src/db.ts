// db.ts — Conexión a la base de datos PostgreSQL.
import { Pool } from 'pg';
import dotenv from 'dotenv';

dotenv.config();

// Railway completa DATABASE_URL automáticamente.
const pool = new Pool({
  connectionString: process.env.DATABASE_URL,
  ssl: process.env.NODE_ENV === 'production' ? { rejectUnauthorized: false } : false
});

export default pool;
