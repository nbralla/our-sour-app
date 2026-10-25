# 🍹 Our Sour — App Android

App móvil (Kotlin + Jetpack Compose) del MVP **Our Sour**: el usuario declara los ingredientes que tiene en casa, descubre cócteles y mocktails compatibles y compra los productos Our Sour que le faltan, con un carro y un pedido simulado. El administrador gestiona el catálogo y revisa las métricas de búsqueda.

> **Prueba 2:** interfaz completa, navegación, base de datos local (Room) y lectura de QR. La app **no** se conecta al backend todavía (Unidad 3).

## Tecnologías

Kotlin · Jetpack Compose · Material 3 · MVVM · Navigation Compose · Room (KSP) · CameraX · ML Kit Barcode Scanning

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
├── repository/          Reglas de negocio y acceso a datos
├── dao/                 Consultas Room (@Insert, @Update, @Query)
├── database/            AppDatabase (Room) y DatosIniciales (datos ficticios)
├── model/               Entidades Room (@Entity) y clases de datos
└── ui/theme/            Colores, tipografía y tema
```

Flujo: **View → ViewModel → Repository → DAO → AppDatabase → Model**.

## Ejecutar

1. Abrir la carpeta en Android Studio y esperar el *Gradle sync*.
2. Emulador **Pixel 10 Pro (API 36)** o un teléfono con Android 16.
3. **Run ▶**.

Cuentas de prueba: `admin@admin.cl` / `admin1234` (administrador), `nicolas@duocuc.cl` / `demo1234` y `sergio@duocuc.cl` / `demo1234` (consumidores).

Códigos QR de prueba en [`docs/qr/`](docs/qr): `OURSOUR-P-<id>` abre un producto y `OURSOUR-R-<id>` abre una receta.

Pruebas unitarias: `./gradlew test`.

## Casos de uso cubiertos

UC-01 Declarar ingredientes · UC-02 Buscar recetas compatibles · UC-03 Ver detalle · UC-04 Agregar al carro · UC-05 Gestionar carrito · UC-06 Simular pedido · UC-07 Gestionar catálogo · UC-08 Métricas de búsqueda.

Explicación detallada del código, preguntas frecuentes y guion del video: [GUIA.md](GUIA.md).

## Equipo

Nicolas Bralla · Sergio Melillán — Duoc UC, DSY1105, SEC007V.
