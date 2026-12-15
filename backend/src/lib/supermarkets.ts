// supermarkets.ts — Los supermercados que conoce la app y cómo reconocerlos.
// Se usa al leer un ticket y al importar los precios del SEPA, para que cada uno tenga siempre el mismo nombre.

const SUPERMARKETS = [
  { name: 'Carrefour', pattern: /carrefour/i },
  { name: 'Changomas', pattern: /chango/i },
  { name: 'Cooperativa Obrera', pattern: /cooperativa obrera/i },
  { name: 'Cordiez', pattern: /cordiez/i },
  { name: 'Coto', pattern: /\bcoto\b/i },
  { name: 'Dia', pattern: /\bd[ií]a\b/i },
  { name: 'Disco', pattern: /\bdisco\b/i },
  { name: 'Jumbo', pattern: /jumbo/i },
  { name: 'La Anónima', pattern: /an[oó]nima/i },
  { name: 'Libertad', pattern: /libertad/i },
  { name: 'Super Mami', pattern: /mami|dinosaurio/i },
  { name: 'Vea', pattern: /\bvea\b/i }
];

export const SUPERMARKET_NAMES = SUPERMARKETS.map(s => s.name);

// "Hiper ChangoMás" -> "Changomas". Devuelve null si no es un supermercado conocido.
export function findSupermarket(text: string): string | null {
  return SUPERMARKETS.find(s => s.pattern.test(text))?.name ?? null;
}
