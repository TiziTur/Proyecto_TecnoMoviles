<div align="center">

# Klarity

### Registrá, analizá y ahorrá en tus compras de supermercado

Conocé a dónde va tu dinero — escaneá tickets con IA, compará precios entre supermercados y llevá el control de tu presupuesto, todo desde el celular.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Node.js](https://img.shields.io/badge/Node.js-Express-339933?logo=node.js&logoColor=white)](https://nodejs.org)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Railway-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org)
[![Download APK](https://img.shields.io/badge/Download-APK%20v2.0-brightgreen?logo=android&logoColor=white)](https://github.com/TiziTur/Proyecto_TecnoMoviles/raw/main/apk/klarity-v2.0.apk)

<br/>

<a href="docs/demo.mp4"><img src="docs/assets/demo.gif" alt="Demo de Klarity: del ticket a la compra guardada" width="270"/></a>

[▶ Ver el video completo](docs/demo.mp4)

</div>

---

## ✨ Funcionalidades

- 🔐 **Cuenta y sesión** — registro, login y biometría (huella/PIN) con el token cifrado en Android Keystore, nunca en texto plano.
- 🧾 **Compras y productos** — alta, edición y borrado de compras con sus productos, lector de código de barras, y compartir o exportar a CSV.
- 🤖 **Escaneo de ticket con IA** — el escáner de documentos recorta la foto, Gemini 4 lee los productos y la app compara la suma con el total impreso para avisar si algo no cierra. Antes de guardar se puede corregir todo.
- 💬 **Asistente de chat IA** — preguntás en lenguaje natural sobre tu historial de compras y consumos.
- 📊 **Comparativa de precios** — compara tu ticket contra precios de referencia (SEPA) y entre supermercados, mostrando dónde te convenía comprar.
- 📈 **Estadísticas** — gasto por mes, por supermercado, productos más comprados y evolución del presupuesto.
- 🔔 **Alertas de ahorro** — una notificación por día (WorkManager) si hay un producto más barato en otro supermercado.
- 🌓 **Tema e idioma** — modo oscuro y soporte español / inglés.

## 🏗️ Arquitectura

**MVVM** de punta a punta, con **Room como fuente de verdad** para todo lo que se puede cachear: el `Repository` consulta Room primero, refresca contra la API cuando corresponde, y la UI siempre observa el `Flow` de Room — nunca lee una respuesta de red directamente.

```
ViewModel → Repository → ① Room (caché, Flow que observa la UI)
                       → ② Retrofit (red, escribe el resultado en Room)
```

| Capa | Tecnología |
|------|-----------|
| UI | Jetpack Compose + Material 3 |
| Arquitectura | MVVM (`ViewModel` + `StateFlow`) |
| Inyección de dependencias | Hilt |
| Navegación | Navigation Compose |
| Persistencia de sesión/preferencias | Jetpack DataStore |
| Base de datos local | Room (compras, productos, supermercados, comparativa de precios) |
| Networking | Retrofit + OkHttp + Gson |
| Biometría | AndroidX Biometric + Android Keystore (AES-GCM) |
| Imágenes | Coil |
| Gráficos | Dibujados con Compose (`ui/components/Charts.kt`) |
| Escáner de tickets y código de barras | ML Kit (Google Play Services) |
| Background work | WorkManager + Hilt Work |

### Backend (`/backend`)

| Capa | Tecnología |
|------|-----------|
| Runtime | Node.js + TypeScript |
| Framework | Express |
| Base de datos | PostgreSQL (Railway) |
| Auth | JWT + bcrypt |
| IA | Gemini 4 Hydrogen (ticket) y Gemini 3.5 (chat), con modelos de respaldo si se acaba el cupo gratis |

## 🗂️ ¿Dónde está cada cosa?

Cada archivo empieza con un comentario que dice qué contiene. Las pantallas tienen siempre el mismo par:
`XxxScreen.kt` (lo que se ve) y `XxxViewModel.kt` (la lógica).

| Quiero ver... | Está en... |
|---|---|
| Login, registro y huella | `ui/screens/auth/` y `data/local/BiometricCryptoManager.kt` |
| A qué pantalla se va desde cada lugar | `ui/navigation/NavGraph.kt` |
| Compras y productos | `ui/screens/purchase/` y `ui/screens/product/` |
| **Lectura del ticket** (app) | `ui/screens/ticket/` y `data/repository/TicketRepository.kt` |
| **Lectura del ticket** (servidor) | `backend/src/lib/ticketReader.ts` y `backend/src/lib/gemini.ts` |
| Cuentas de las estadísticas | `ui/screens/stats/StatsCalculations.kt` |
| Comparativa de precios | `ui/screens/prices/` y `backend/src/routes/prices.ts` |
| Tablas y consultas de Room | `data/local/db/` |
| Pedidos al servidor | `data/network/ApiService.kt` |
| Notificación diaria | `workers/PriceAlertWorker.kt` |
| Colores, botones, tarjetas y gráficos | `ui/theme/` y `ui/components/` |

<details>
<summary><strong>📁 Estructura del proyecto</strong></summary>

```
app/src/main/java/com/undef/superahorroturina/
├── data/
│   ├── local/          # DataStore, huella, fotos de tickets y Room (db/)
│   ├── network/        # ApiService (Retrofit) y DTOs
│   ├── repository/     # Juntan Room y Retrofit; es lo que usan los ViewModel
│   └── Mappers.kt      # Conversión entre DTO, tabla de Room y modelo
├── di/                 # Módulos Hilt (Database, Network)
├── model/              # Modelos de la app
├── ui/
│   ├── components/     # Piezas reutilizables (botones, tarjetas, campos, gráficos)
│   ├── navigation/     # Rutas y mapa de navegación
│   ├── screens/        # Una carpeta por pantalla
│   ├── state/          # Datos que muestra cada pantalla (UiState)
│   └── theme/          # Colores y tipografía
├── util/               # Formato de montos y fechas, CSV
└── workers/            # Tarea diaria en segundo plano

backend/src/
├── routes/             # Un archivo por grupo de rutas de la API
├── lib/                # Lógica: lectura del ticket, Gemini, búsqueda de productos
├── middleware/         # Control del token JWT
├── scripts/            # Importar precios del SEPA y probar la lectura de un ticket
└── db.ts               # Conexión a PostgreSQL

apk/                    # App compilada, lista para instalar
docs/                   # Consigna, video de la demo y resumen de la segunda entrega
```

</details>

## 📥 Descargar

[![Download APK](https://img.shields.io/badge/Download-APK%20v2.0-brightgreen?logo=android&logoColor=white)](https://github.com/TiziTur/Proyecto_TecnoMoviles/raw/main/apk/klarity-v2.0.apk)

Requiere Android 8.0 (API 26) o superior.

## 🚀 Compilar desde el código

### App Android

```bash
git clone https://github.com/TiziTur/Proyecto_TecnoMoviles.git
cd Proyecto_TecnoMoviles
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`. También se puede abrir directamente en Android Studio y correr en un emulador o dispositivo (API 26+).

### Backend

```bash
cd backend
cp .env.example .env   # completar DATABASE_URL, JWT_SECRET y GEMINI_API_KEY
npm install
npm run dev
```

La clave de Gemini es gratis y se saca en [Google AI Studio](https://aistudio.google.com/apikey).

Para probar la lectura de un ticket sin abrir la app (varias fotos = un solo ticket largo):

```bash
npm run probar-ticket -- ruta/foto1.jpg ruta/foto2.jpg
```

Los precios de la comparativa se actualizan solos: al iniciar, el servidor revisa si tienen más de 7 días y baja los nuevos del SEPA. Para forzarlo a mano: `npm run seed:sepa`.

### Tests

```bash
./gradlew test              # cuentas, filtros, formato y archivos de la app
cd backend && npm test      # lectura del ticket y nombres de productos
```

## 🌐 Internacionalización

Español (por defecto) e inglés — `res/values/strings.xml` y `res/values-en/strings.xml`.

---

<div align="center">

Proyecto académico — Trabajo Práctico Integrador de **Tecnologías Móviles**, Instituto Universitario Aeronautico (IUA).

</div>
