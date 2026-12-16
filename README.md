<div align="center">

# Klarity

**Registrá tus compras del supermercado, mirá en qué gastás y encontrá dónde conviene comprar.**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-8.0%20o%20superior-34A853?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?style=flat-square&logo=typescript&logoColor=white)](https://www.typescriptlang.org)
[![Express](https://img.shields.io/badge/Node.js-Express%204-339933?style=flat-square&logo=node.js&logoColor=white)](https://expressjs.com)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Railway-4169E1?style=flat-square&logo=postgresql&logoColor=white)](https://www.postgresql.org)

[![Descargar APK](https://img.shields.io/badge/Descargar-APK%20v2.0-2563EB?style=for-the-badge&logo=android&logoColor=white)](https://github.com/TiziTur/Proyecto_TecnoMoviles/releases/latest)

<a href="docs/demo.mp4"><img src="docs/assets/demo.gif" alt="Demo de Klarity: de la foto del ticket a la compra guardada" width="280"></a>

[Ver el video completo](docs/demo.mp4)

</div>

## Sobre el proyecto

El mismo producto puede costar más del doble según el supermercado, pero el ticket suele terminar en la basura y con él se pierde la información de qué se compró y a qué precio.

Klarity guarda cada compra con todos sus productos. Para no cargarlos a mano alcanza con una foto del ticket. Con esos datos, la aplicación muestra en qué se va la plata y cuánto habría costado la misma compra en otras cadenas.

## Funcionalidades

### Lectura del ticket

![Fotos del ticket, lectura y revisión de los productos](docs/assets/lectura-ticket.webp)

Se sacan una o varias fotos, según el largo del ticket, y la aplicación arma la lista de productos con cantidades, descuentos y precios finales. Antes de guardar compara la suma con el total impreso, avisa si no coinciden y permite corregir cualquier dato.

### Comparativa de precios

![Comparativa de un producto y de una compra completa](docs/assets/comparativa-precios.webp)

Los precios salen de [Precios Claros](https://datos.produccion.gob.ar/dataset/sepa-precios), la base oficial donde cada cadena informa los suyos. Se puede buscar un producto y ver cuánto cuesta en cada supermercado, o tomar una compra ya hecha y ver cuánto habría salido en los demás. Además, una notificación diaria avisa la mayor diferencia de precio encontrada.

### Estadísticas

![Estadísticas por mes, por supermercado y por producto](docs/assets/estadisticas.webp)

Gasto por mes, por supermercado y por producto, presupuesto mensual con una proyección de cómo va a terminar el mes, y los productos que más aumentaron entre una compra y otra.

### Historial y asistente

![Inicio, historial y asistente](docs/assets/inicio-historial-asistente.webp)

El historial se puede filtrar y exportar a CSV. El asistente responde preguntas sobre las compras propias, por ejemplo cuánto se gastó en el mes o en qué producto se gasta más.

### Modo oscuro

![Inicio, historial y estadísticas en modo oscuro](docs/assets/modo-oscuro.webp)

Se activa desde la configuración, junto con el idioma (español o inglés) y el presupuesto mensual.

### También incluye

- Registro e inicio de sesión, con acceso opcional por huella.
- Lector de código de barras para cargar productos.
- Consulta de las compras sin conexión.
- Edición manual de compras y productos.

<sub>Las capturas corresponden a una cuenta de demostración.</sub>

## Arquitectura

La aplicación usa **MVVM** y cada capa habla solo con la siguiente. La pantalla no conoce la red ni la base de datos: muestra un estado y avisa lo que hace el usuario.

```mermaid
flowchart LR
    subgraph App Android
        UI[Pantalla<br/>Compose] -->|acción| VM[ViewModel]
        VM --> R[Repository]
        R --> DB[(Room)]
        DB -. Flow .-> VM
        VM -. StateFlow .-> UI
    end
    subgraph Servidor
        API[API REST<br/>Express] --> PG[(PostgreSQL)]
        API --> IA[Gemini]
    end
    R -->|Retrofit| API
```

| Capa | Qué hace |
|---|---|
| **Pantalla** | Dibuja el estado que recibe y le avisa al ViewModel cada acción. |
| **ViewModel** | Guarda el estado de la pantalla y ejecuta las acciones en corrutinas. |
| **Repository** | Pide los datos al servidor y los guarda en la base local. |
| **Room** | Guarda los datos en el celular. Cuando cambia, la interfaz se actualiza sola. |
| **Servidor** | Guarda los datos de cada usuario, procesa los tickets y compara precios. |

### Ejemplo: guardar una compra

1. El usuario toca **Guardar** y la pantalla le avisa al ViewModel.
2. El ViewModel inicia una corrutina y le pasa los datos al Repository.
3. El Repository envía la compra al servidor, que la guarda en PostgreSQL y la devuelve con su id.
4. El Repository guarda esa respuesta en Room.
5. Room emite la lista actualizada y las pantallas que la observan se redibujan.

### Decisiones de diseño

- **Las compras se leen siempre de Room y no de la red.** Aparecen al instante y siguen disponibles sin conexión.
- **La IA transcribe y el servidor calcula.** El modelo copia lo que está impreso en el ticket. Los descuentos y el precio por unidad los resuelve código propio, cubierto por tests.
- **Las claves quedan en el servidor.** La aplicación nunca se comunica directamente con la base de datos ni con el servicio de IA.

## Tecnologías

| Aplicación | | Servidor | |
|---|---|---|---|
| Interfaz | Jetpack Compose, Material 3 | Lenguaje | TypeScript |
| Navegación | Navigation Compose | API | Node.js, Express |
| Inyección de dependencias | Hilt | Base de datos | PostgreSQL |
| Base de datos local | Room | Autenticación | JWT, bcrypt |
| Preferencias | DataStore | Lectura de tickets y asistente | Gemini |
| Red | Retrofit, OkHttp | Precios de referencia | SEPA (Precios Claros) |
| Tareas en segundo plano | WorkManager | Alojamiento | Railway |
| Escaneo | ML Kit | | |
| Huella | Biometric, Android Keystore | | |

## Instalación

Para usar la aplicación alcanza con descargar el APK de la [última versión](https://github.com/TiziTur/Proyecto_TecnoMoviles/releases/latest) y abrirlo en un celular con Android 8.0 o superior.

### Compilar la aplicación

Requiere Android Studio y JDK 21.

```bash
git clone https://github.com/TiziTur/Proyecto_TecnoMoviles.git
cd Proyecto_TecnoMoviles
./gradlew installDebug
```

La aplicación se conecta al servidor publicado en Railway. Para usar uno propio hay que cambiar `BASE_URL` en `NetworkModule.kt`.

### Ejecutar el servidor

Requiere Node.js 20 o superior, PostgreSQL y una [clave de Gemini](https://aistudio.google.com/apikey).

```bash
cd backend
npm install
cp .env.example .env      # completar con los datos propios
psql "postgresql://usuario:password@host:port/dbname" -f schema.sql
npm run dev
```

Al iniciar, el servidor descarga los precios de referencia si no los tiene o si pasaron más de 7 días.

### Tests

```bash
./gradlew test                # aplicación
cd backend && npm test        # servidor
```

## Autor

**Tiziano Turina**

Trabajo final de Tecnologías Móviles, Instituto Universitario Aeronáutico (IUA).
