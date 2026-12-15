// json.ts — Convierte las filas de PostgreSQL al JSON que espera la app.

export function toUserJson(row: any) {
  return {
    id: row.id,
    firstName: row.first_name,
    lastName: row.last_name,
    email: row.email,
    phone: row.phone
  };
}

export function toProductJson(row: any) {
  return {
    id: row.id,
    purchase_id: row.purchase_id,
    code: row.code ?? '',
    name: row.name,
    description: row.description ?? '',
    price: parseFloat(row.price),
    quantity: row.quantity,
    category: row.category ?? '',
    seed_product_name: row.seed_product_name ?? null
  };
}

export function toPurchaseJson(row: any, products: any[] = []) {
  return {
    id: row.id,
    purchase_date: row.purchase_date.toISOString().split('T')[0], // "2026-12-18"
    purchase_time: row.purchase_time.substring(0, 5),             // "14:25"
    supermarket: row.supermarket,
    total: parseFloat(row.total),
    product_count: products.length,
    products: products.map(toProductJson)
  };
}
