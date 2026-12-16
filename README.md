# Klarity

Aplicación Android para registrar las compras del supermercado, saber en qué se gasta y comparar precios entre cadenas. Los productos se pueden cargar a mano o con una foto del ticket.

<p>
  <img src="docs/assets/demo.gif" height="440" alt="Carga de una compra a partir de la foto del ticket">
  <img src="docs/assets/revisar-ticket.jpg" height="440" alt="Revisión de los productos leídos del ticket">
  <img src="docs/assets/comparativa.jpg" height="440" alt="Comparativa de precios entre supermercados">
  <img src="docs/assets/asistente.jpg" height="440" alt="Consulta al asistente sobre el gasto del mes">
</p>

[Descargar la última versión](https://github.com/TiziTur/Proyecto_TecnoMoviles/releases/latest) (Android 8.0 o superior) · [Ver la demo en video](docs/demo.mp4)

## Funcionalidades

- Registro de compras con sus productos, historial con filtros y exportación a CSV.
- Lectura del ticket a partir de una o varias fotos. Antes de guardar, la app controla que la suma coincida con el total impreso y permite corregir los datos.
- Comparativa de precios por producto o por compra completa, con datos oficiales de [Precios Claros](https://datos.produccion.gob.ar/dataset/sepa-precios).
- Estadísticas de gasto por mes, por supermercado y por producto, con límite mensual.
- Asistente para hacer preguntas sobre las compras propias.
- Aviso diario con la mayor diferencia de precio encontrada entre supermercados.
- Acceso con huella, modo oscuro, y textos en español e inglés.

## Tecnologías

**Aplicación:** Kotlin, Jetpack Compose, Material 3, Hilt, Room, DataStore, Retrofit, WorkManager, ML Kit y Coil.

**Servidor:** Node.js, TypeScript, Express y PostgreSQL, desplegado en Railway. La lectura de tickets y el asistente usan la API de Gemini.

## Arquitectura

La aplicación sigue el patrón MVVM. Los repositorios piden los datos al servidor y los guardan en Room, y las pantallas observan la base local. Por eso las compras ya sincronizadas se pueden consultar sin conexión.

```mermaid
flowchart LR
    UI[Pantalla] --> VM[ViewModel]
    VM --> R[Repository]
    R --> API[API REST]
    API --> PG[(PostgreSQL)]
    R --> DB[(Room)]
    DB -. Flow .-> VM
    VM -. StateFlow .-> UI
```

## Instalación para desarrollo

### Aplicación

Requiere Android Studio y JDK 21.

```bash
git clone https://github.com/TiziTur/Proyecto_TecnoMoviles.git
cd Proyecto_TecnoMoviles
./gradlew installDebug
```

La aplicación se conecta al servidor publicado en Railway. Para usar uno propio hay que cambiar `BASE_URL` en `NetworkModule.kt`.

### Servidor

Requiere Node.js 20 o superior, PostgreSQL y una [clave de Gemini](https://aistudio.google.com/apikey).

```bash
cd backend
npm install
cp .env.example .env
```

Completar `.env` con los datos propios, crear las tablas con `schema.sql` e iniciar el servidor:

```bash
psql "postgresql://usuario:password@host:port/dbname" -f schema.sql
npm run dev
```

Al iniciar, el servidor descarga los precios de referencia si no los tiene o si pasaron más de 7 días.

## Tests

```bash
./gradlew test
cd backend && npm test
```

## Autor

Tiziano Turina. Proyecto final de Tecnologías Móviles, Instituto Universitario Aeronáutico (IUA).
