// probarTicket.ts — Prueba el lector de tickets desde la terminal, sin usar la app.
// Uso: npm run probar-ticket -- ../local/Tickets/foto1.jpg ../local/Tickets/foto2.jpg
import * as fs from 'fs';
import dotenv from 'dotenv';
import { readTicket } from '../lib/ticketReader';

dotenv.config();

async function main() {
  const files = process.argv.slice(2);
  if (files.length === 0) {
    console.log('Indicá al menos una foto. Ejemplo: npm run probar-ticket -- ../local/Tickets/foto.jpg');
    return;
  }

  console.log(`Leyendo ${files.length} foto(s)...`);
  const images = files.map(file => ({
    imageBase64: fs.readFileSync(file).toString('base64'),
    mimeType: file.toLowerCase().endsWith('.png') ? 'image/png' : 'image/jpeg'
  }));
  const ticket = await readTicket(images);

  console.log(`\n${ticket.supermarket} — ${ticket.date} ${ticket.time}`);
  console.table(ticket.products.map(p => ({ nombre: p.name, cantidad: p.quantity, precio: p.price })));

  const sum = ticket.products.reduce((total, p) => total + p.price * p.quantity, 0);
  console.log(`Suma de productos: $${sum.toFixed(2)}`);
  console.log(`Total del ticket:  $${ticket.total.toFixed(2)}`);
  console.log(Math.abs(sum - ticket.total) < 1 ? '✓ Coinciden' : '✗ No coinciden');
}

main().catch(err => console.error('Error:', err.message));
