// productNames.ts — Deja prolijos los nombres de productos que vienen del SEPA.
// Ejemplo: "GASEOSA COLA X1.5LT" -> "Gaseosa Cola 1.5L"

// Cómo se escribe cada unidad en el SEPA y cómo la mostramos nosotros.
const UNITS: Array<{ written: string; shown: string }> = [
  { written: 'LITROS?|LT', shown: 'L' },
  { written: 'ML|CC', shown: 'ml' },
  { written: 'KG', shown: 'kg' },
  { written: 'GRS?|G', shown: 'g' }
];

export function cleanProductName(rawName: string): string {
  const name = rawName
    .replace(/\s+[A-Z](\.[A-Z])+\.?/g, ' ') // saca "S.A.", "S.R.L.", etc.
    .replace(/\s{2,}/g, ' ')
    .trim();
  if (!name) return rawName;
  return cleanUnits(toTitleCase(name));
}

// Saca la parte legal: "ESTACION LIMA S.A." -> "ESTACION LIMA"
export function cleanSupermarketName(name: string): string {
  return name.replace(/\s+(S\.|S\.?A\.?$|SRL$|LIMITADA\b).*$/i, '').trim();
}

// "GASEOSA COLA" -> "Gaseosa Cola"
export function toTitleCase(text: string): string {
  return text.toLowerCase().replace(/(^|[\s\-/])(\S)/g, (_, before, letter) => before + letter.toUpperCase());
}

// "X1.5lt." -> "1.5L"
function cleanUnits(name: string): string {
  let result = name
    .replace(/\bX(\d+)\s*X\s*(\d)/gi, '$1x$2')   // "X6x500ml" -> "6x500ml"
    .replace(/\bX(\d+)\s*UN\b\.?/gi, 'x$1');     // "X12un" -> "x12"

  for (const unit of UNITS) {
    // número (con una X adelante o no) + unidad + punto final opcional
    const pattern = new RegExp(`\\bX?(\\d+(?:x\\d+)?(?:[.,]\\d+)?)\\s*(?:${unit.written})(?:\\.(?=\\s|$)|\\b)`, 'gi');
    result = result.replace(pattern, `$1${unit.shown}`);
  }
  return result.replace(/\s{2,}/g, ' ').trim();
}
