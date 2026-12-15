// categories.ts — Deduce la categoría de un producto a partir de su nombre.
//
// Cada categoría tiene una lista de palabras clave. Se respeta el orden: gana la primera que coincide.
// En las palabras, el punto reemplaza una letra con tilde o una ñ ("pa.al" = "pañal"),
// y ".*" significa "cualquier cosa en el medio".

const CATEGORIES: Array<{ name: string; keywords: string }> = [
  { name: 'Bebida', keywords: 'gaseosa|jugo|agua min|agua soda|\\bvino\\b|cerveza|sidra|bebida|sprite|fanta|\\bcola\\b|coca|7.?up|pepsi|manaos|soda|isoton|tonica|energiz|te helado|agua saboriz|tang |clight ' },
  { name: 'Golosinas', keywords: 'chocolate|alfajor|caramelo|chicle|golosina|oblea|wafer|turron|nutella|dulce.*choco|chupete|bombon|mashmellow|marshmellow|gomita' },
  { name: 'Lácteo', keywords: 'leche|yogur|queso|manteca|crema de leche|ricota|mozzarella|cheddar|untable|burrat|flan|brie|gouda' },
  { name: 'Mascotas', keywords: 'pedigree|purina|whiskas|wiskas|gatarina|canigou|royal canin|dog chow|cat chow|croqueta.*perro|croqueta.*gato|alimento.*perro|alimento.*gato|arena.*gato|hueso.*perro' },
  { name: 'Bebé', keywords: 'pampers|huggies|pa.al|maternizada|papilla|comida.*bebe|crema.*bebe|johnsons.*bebe|toallita.*bebe|toalla.*humeda' },
  { name: 'Papel', keywords: 'papel.*higien|papel.*toilet|rollo.*papel|servilleta|papel.*cocina|toalla.*papel|tissue|pa.uelo.*descart|protector.*diario' },
  { name: 'Limpieza', keywords: 'detergente|lavandina|limpiador|desengrasante|suavizante|desinfectante|ariel|skip|cif|\\bala\\b|lysoform|pinesol|bolsa.*basura|cloro|esponja|trapo.*cocina|quitamanchas|limpiapisos|ajax|vim |lustramuebles' },
  { name: 'Perfumería', keywords: 'shampoo|acondicionador|jabon.*tocador|desodorante|crema facial|gel.*ducha|pasta.*dental|dentifric|cepillo.*dental|toalla.*femen|afeitad|perfume|colonia|protector solar|enjuague.*bucal|hilo.*dental|gel.*cabello|tinte.*cabello' },
  { name: 'Carne y Fiambre', keywords: 'pollo|\\bcarne\\b|novillit?o|peceto|milanesa|chorizo|salchicha|jamon|fiambre|mortadela|paleta|nalga|cuadril|costilla|bife|lomo vac|asado|hamburguesa|picada|cerdo|pescado.*fresc|salmon|merluza|atun.*fresc' },
  { name: 'Panadería', keywords: '\\bpan\\b|facturas|medialuna|bizcocho|budin|tostada|lactal|mignon|galletita.*salada|preparado.*torta' },
  { name: 'Snack', keywords: 'papa.*frita|chizito|doritos|pringles|oreo|galletita|mani |pochoclo|tortita|palito|cheetos|ruffles|\\blays\\b|crackers' },
  { name: 'Aceite', keywords: '\\baceite\\b' },
  { name: 'Condimento', keywords: 'sal fina|sal entrefina|azucar|pimienta|vinagre|mayonesa|ketchup|mostaza|salsa.*tomate|aderezo|oregano|curry|especias|caldo.*cubo|caldito|sopa.*sobre|sazonador|sopas' },
  { name: 'Enlatado', keywords: 'atun|sardina|tomate.*triturado|pure.*tomate|conserva|choclo.*lata|arveja|lenteja.*lata|poroto.*lata|champi.on.*lata|palmito|aceitunas|alcaparra' },
  { name: 'Congelado', keywords: 'helado|pizza.*congel|empanada.*congel|nugget|bastones.*papa|vegetal.*congel|espinaca.*congel|papa.*pre.*frita|croqueta.*congel' },
  { name: 'Cereales', keywords: 'granola|muesli|corn flakes|zucaritas|froot loop|coco pop|kellogg|nesquik|trix |copos.*maiz|copos.*trigo|copos.*arroz|cereal|avena|arroz.*inflado|musli' },
  { name: 'Almacén', keywords: 'arroz|fideos|tallarines|.oquis|polenta|harina|legumbre|lenteja|garbanzo|poroto|soja.*grano|maiz.*seco|fecula|almid.n|yerba|cafe|\\bte\\b|\\bmate\\b' }
];

// Las expresiones se arman una sola vez, porque se usan con miles de productos.
const PATTERNS = CATEGORIES.map(c => ({ name: c.name, pattern: new RegExp(c.keywords) }));

// Pasa a minúsculas y saca las tildes: "Lácteo" -> "lacteo".
export function removeAccents(text: string): string {
  return text.toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '');
}

// Devuelve la categoría de un producto. Si ninguna coincide, es "Alimento".
export function detectCategory(productName: string): string {
  const name = removeAccents(productName);
  const category = PATTERNS.find(c => c.pattern.test(name));
  return category?.name ?? 'Alimento';
}

// Palabras clave de una categoría para buscar en PostgreSQL.
// El "principio/fin de palabra" se escribe \b en JavaScript y \y en PostgreSQL.
export function categoryKeywordsForSql(categoryName: string): string {
  const category = CATEGORIES.find(c => c.name === categoryName);
  return category?.keywords.replace(/\\b/g, '\\y') ?? '';
}
