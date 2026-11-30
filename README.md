# 🍹 Our Sour — App Android

App móvil (Kotlin + Jetpack Compose) del MVP **Our Sour**: el usuario declara los ingredientes que tiene en casa, descubre cócteles y mocktails compatibles y compra los productos Our Sour que le faltan, con un carro y un pedido simulado. El administrador gestiona el catálogo y revisa las métricas de búsqueda.

> **Prueba 3:** app conectada al backend Spring Boot (repositorio `nbralla/our-sour`) con Retrofit. El backend es la fuente de verdad; Room guarda una copia (catálogo, carro, pedidos, perfil) para mostrar datos sin conexión, y los ingredientes que el usuario marcó.

## Tecnologías

Kotlin · Jetpack Compose · Material 3 · MVVM · Navigation Compose · Retrofit + Gson · Room (KSP) · CameraX · ML Kit Barcode Scanning

Diseño con la identidad del sitio de Our Sour (logo oficial, verde lima, limón pálido y tipografía Jost) y **modo día / noche** que se guarda en el teléfono.

- `minSdk 36` (Android 16), `targetSdk 37`
- Package: `cl.nbsm.oursour`

## Estructura

```
app/src/main/java/cl/nbsm/oursour/
├── MainActivity.kt      Activity única: tema + navegación
├── navigation/          AppNavigation (NavHost y barras) y Rutas
├── view/                Pantallas @Composable, componentes y lector QR
├── viewmodel/           Estado de cada pantalla (mutableStateOf) y lógica de vista
├── repository/          Decide de dónde salen los datos: backend + copia en Room
├── remote/              Retrofit: RetrofitClient (URL y token JWT), interfaces *Api y DTOs
├── dao/                 Consultas Room (@Insert, @Update, @Query)
├── database/            AppDatabase (Room)
├── model/               Entidades Room (@Entity) y clases de datos
└── ui/theme/            Colores, tipografía y tema
```

Flujo: **View → ViewModel → Repository → (remote → backend) + (DAO → AppDatabase) → Model**.

## Ejecutar

1. Levantar el backend: en la carpeta `our-sour`, `docker compose up -d` (todos los servicios `healthy`).
2. Abrir esta carpeta en Android Studio y esperar el *Gradle sync*.
3. Emulador **Pixel 10 Pro (API 36)** o un teléfono con Android 16.
4. **Run ▶**.

La app llama a `http://10.0.2.2:8080/api/v1/` (el PC visto desde el emulador). Para otro puerto o un teléfono físico, agregar en `local.properties` (no se versiona) la línea `api.url=http://IP-DEL-PC:PUERTO/api/v1/`.

Cuentas de prueba (las crea el backend): `admin@admin.cl` / `admin1234` (administrador), `nicolas@duocuc.cl` / `demo1234` y `sergio@duocuc.cl` / `demo1234` (consumidores).

Códigos QR de prueba en [`docs/qr/`](docs/qr): `OURSOUR-P-<id>` abre un producto y `OURSOUR-R-<id>` abre una receta.

Pruebas unitarias: `./gradlew test`.

### APK release firmado (v1.0.0)

1. Crear `keystore.properties` en la raíz (no se sube a GitHub) con `storeFile`, `storePassword`, `keyAlias` y `keyPassword` de la llave `.jks`.
2. `./gradlew assembleRelease -Papi.url=http://10.0.2.2:8080/api/v1/`
3. El APK firmado queda en `app/build/outputs/apk/release/app-release.apk` (firma APK Signature Scheme v2).

## Casos de uso cubiertos

UC-01 Declarar ingredientes · UC-02 Buscar recetas compatibles · UC-03 Ver detalle · UC-04 Agregar al carro · UC-05 Gestionar carrito · UC-06 Simular pedido · UC-07 Gestionar catálogo · UC-08 Métricas de búsqueda.

Explicación detallada del código, conexión con el backend, preguntas frecuentes y ejercicios: [GUIA.md](GUIA.md).

## Equipo

Nicolas Bralla · Sergio Melillán — Duoc UC, DSY1105, SEC007V.
