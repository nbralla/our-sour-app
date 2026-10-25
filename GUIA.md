# Guía de estudio — App Our Sour (Prueba 2)

Esta guía explica **qué hace cada parte del código, por qué está así y cómo modificarla**. Está pensada para preparar la presentación, las preguntas individuales y la programación en vivo, donde no se permiten apuntes ni IA.

> Regla de oro: si no sabes explicar una línea, ábrela en Android Studio, ponle el cursor encima y lee lo que hace. **Ctrl + clic** sobre una función te lleva a donde está definida.

---

## 1. Qué pide la prueba y dónde está

| Requisito de la Prueba 2 | Dónde está en el código |
|---|---|
| Interfaz 100 % con todas las pantallas | `view/` (14 pantallas `*Screen.kt`) |
| Navegación funcional entre pantallas | Paquete `navigation`: `AppNavigation.kt` + `Rutas.kt` |
| Diseño coherente | `ui/theme/` (identidad del sitio de Our Sour) y Material 3 en todas las pantallas |
| Base de datos local | Room: `model/` (tablas), `dao/` (consultas), `database/AppDatabase.kt` |
| Lectura de códigos QR con la cámara | `view/EscanerQrScreen.kt` + `view/QrAnalyzer.kt` + `viewmodel/QrViewModel.kt` |
| La app **no** se conecta al backend | Correcto: los datos vienen de `database/DatosIniciales.kt` y Room |

### Casos de uso del MVP (documento de análisis)

| UC | Caso de uso | Pantalla | ViewModel |
|---|---|---|---|
| UC-01 | Declarar ingredientes | `IngredientesScreen` | `IngredientesViewModel` |
| UC-02 | Buscar recetas compatibles | `RecetasScreen` | `RecetasViewModel` |
| UC-03 | Ver detalle de receta | `DetalleRecetaScreen` | `DetalleRecetaViewModel` |
| UC-04 | Agregar producto al carro | botón en `DetalleRecetaScreen` / `ProductoScreen` | `DetalleRecetaViewModel` / `ProductoViewModel` |
| UC-05 | Gestionar carrito | `CarritoScreen` | `CarritoViewModel` |
| UC-06 | Simular pedido | diálogo en `CarritoScreen` → `PedidoConfirmadoScreen` → `PedidosScreen` | `CarritoViewModel`, `PedidosViewModel` |
| UC-07 | Gestionar catálogo (admin) | `AdminCatalogoScreen`, `AdminProductoScreen` | `AdminCatalogoViewModel` |
| UC-08 | Métricas de búsqueda (admin) | `MetricasScreen` | `MetricasViewModel` |

---

## 2. Cómo abrir y ejecutar

1. Android Studio → **File › Open** → carpeta `our-sour-app`. Espera a que termine el *Gradle sync* (barra inferior).
2. **Device Manager** → emulador **Pixel 10 Pro, API 36**.
3. Botón ▶ **Run 'app'**.
4. Cuentas de prueba (se crean solas la primera vez):
   - Administrador: `admin@admin.cl` / `admin1234`
   - Consumidores: `nicolas@duocuc.cl` / `demo1234` y `sergio@duocuc.cl` / `demo1234`

**Instalar sin Android Studio:** el archivo `OurSour-v1.0.apk` (junto a esta carpeta) se puede arrastrar sobre el emulador o copiar al celular y abrir.

**Borrar los datos de la app** (para partir de cero antes de grabar el video): mantén presionado el ícono de la app → *Información de la app* → *Almacenamiento* → *Borrar datos*.

### Probar el QR en el emulador

Los códigos están en `docs/qr/` (`OURSOUR-P-1.png` = producto 1, `OURSOUR-R-6.png` = receta 6, etc.).

- **Opción A (la más fácil para el video): teléfono real.** Activa la *Depuración USB* en el celular, conéctalo y ejecuta la app ahí. Muestra el QR en la pantalla del computador y apúntalo con el celular.
- **Opción B: emulador con la cámara del computador.** En Device Manager › editar el emulador › *Show Advanced Settings* › **Back camera: Webcam0**. Luego muestra el QR (en el celular o impreso) frente a la webcam.
- **Opción C: escena virtual.** En el emulador abre **⋯ (Extended controls) › Camera › Virtual scene images** y carga el PNG del QR como *Wall* o *Table*. En la pantalla de escaneo mantén **Alt** y usa **W A S D** y el mouse para caminar por la sala hasta enfocar el afiche.
- **Sin cámara:** la pantalla tiene un campo para escribir el código (`OURSOUR-P-1`) y el botón **Ir**.

---

## 3. Arquitectura MVVM + Room

```
View (Compose)  →  ViewModel  →  Repository  →  DAO  →  AppDatabase (Room)  →  Model (@Entity)
     ▲                                                                                  │
     └──────────────── los resultados vuelven y la pantalla se redibuja ────────────────┘
```

| Paquete | Responsabilidad | Ejemplo |
|---|---|---|
| `view` | Pantallas `@Composable`. Muestran el estado y avisan al ViewModel cuando el usuario hace algo. **No** tocan la base de datos. | `CarritoScreen` llama a `carritoViewModel.sumar(item)` |
| `navigation` | El mapa de pantallas: rutas, `NavHost`, barra superior y barra inferior. Decide qué pantalla se muestra y cómo se pasa de una a otra. | `AppNavigation` y `Rutas` |
| `viewmodel` | Guarda el **estado** de la pantalla (`mutableStateOf`) y la lógica de la vista. Llama al repositorio dentro de `viewModelScope.launch { }`. | `CarritoViewModel.items`, `total` |
| `repository` | Capa intermedia: reglas de negocio y acceso a datos. Decide **de dónde** salen los datos (Room hoy; Retrofit en la Unidad 3). | `CarritoRepository.agregar()` valida el stock |
| `dao` | Interfaces con `@Insert`, `@Update`, `@Query`. Room genera el código SQL. | `CarritoDao.obtenerDetalle()` hace un JOIN |
| `database` | `AppDatabase` (la base Room, singleton) y `DatosIniciales` (datos ficticios). | `AppDatabase.getDatabase(context)` |
| `model` | Clases de datos. Las que tienen `@Entity` son **tablas**. | `Producto`, `Pedido`, `ItemCarro` |
| `ui.theme` | Colores, tipografía y tema Material 3 con la identidad de la marca. | `Lima`, `Limon`, `Jost`, `OurSourTheme` |

### Ejemplo completo: "Agregar al carro" (UC-04)

1. **View** — `DetalleRecetaScreen.kt`: el `Button` llama a `detalleViewModel.agregarAlCarro()`.
2. **ViewModel** — `DetalleRecetaViewModel.agregarAlCarro()`: lanza una corrutina y llama a `carritoRepository.agregar(Sesion.usuarioId, producto.id)`.
3. **Repository** — `CarritoRepository.agregar()`: busca el producto (`productoDao.obtenerPorId`), valida stock y decide si inserta una fila nueva o suma cantidad.
4. **DAO** — `CarritoDao.insertar()` o `CarritoDao.actualizar()`.
5. **Room** — guarda la fila en la tabla `item_carro` del archivo `oursour.db`.
6. Vuelve un mensaje (`null` o un error) → el ViewModel cambia `mensaje` → `LaunchedEffect(detalleViewModel.mensaje)` muestra un **Toast**.

---

## 4. Diseño (identidad de la marca)

El estilo copia el sitio web de Our Sour:

- **Colores** (`ui/theme/Color.kt`): sacados del logo oficial: verde **Lima** `#B5CB16` (cáscara), **Limón** `#F2EB7B` (pulpa), negro del encabezado y fondo blanco. En `Theme.kt` se asignan al esquema de Material 3 (`primary`, `secondaryContainer`, etc.).
- **Tipografía** (`ui/theme/Type.kt`): **Jost**, la fuente geométrica del sitio, en `res/font/jost.ttf`. Es una fuente *variable*: un solo archivo trae todos los grosores. Los títulos grandes usan el grosor Light, como "Recetas" en la web.
- **Logo oficial** (descargado del sitio): `res/drawable-nodpi/logo_our_sour.png` (limón + "OUR SOUR" en blanco, por eso va sobre negro) y `logo_limon.png` (solo la rodaja). `nodpi` significa que Android no las reescala por densidad. En `view/Logo.kt`, `Image(painterResource(R.drawable.logo_our_sour))` las muestra; `EncabezadoMarca` es la franja negra del login.
- **Ícono de la app**: `res/drawable/ic_launcher_foreground.xml` es un `layer-list` que centra `logo_limon.png` sobre el fondo negro (`ic_launcher_background.xml`).
- **Barras**: superior negra con el logo y los íconos en lima; inferior negra con la pestaña activa en lima (`AppNavigation.kt`). Son negras en ambos modos, como el encabezado del sitio.
- **Íconos que se entienden solos** (`material-icons-extended`): refrigerador = "Tengo" (ingredientes), copa = Recetas, código QR, tienda, carro, recibo = Mis pedidos, luna/sol = modo, salida = cerrar sesión.

### Modo día / noche

El botón ☾/☀ (arriba a la derecha, también en el login) cambia toda la app entre claro y oscuro, y la elección queda guardada.

| Capa | Archivo | Qué hace |
|---|---|---|
| repository | `PreferenciasRepository` | Guarda `modo_oscuro` en **SharedPreferences** (un archivo clave-valor del teléfono). Para un solo dato es más simple que una tabla Room. |
| viewmodel | `TemaViewModel` | `var modoOscuro by mutableStateOf(...)`: `null` = sigue al sistema; `cambiarModo()` actualiza el estado y lo guarda. |
| MainActivity | `setContent { ... }` | `val oscuro = temaViewModel.modoOscuro ?: isSystemInDarkTheme()` y `OurSourTheme(oscuro = oscuro) { AppNavigation(...) }`. |
| ui.theme | `Theme.kt` | Dos esquemas: `ColoresDia` (botones negros) y `ColoresNoche` (fondo `#111111`, botones lima). |
| navigation | `BotonModo` en `AppNavigation.kt` | `IconButton` con `Icons.Filled.DarkMode` o `LightMode`. |

Como todas las pantallas usan `MaterialTheme.colorScheme...` en vez de colores fijos, al cambiar el esquema se redibuja todo solo.

### Contador del carro

- **Selector − cantidad +** (`view/BotonCarro.kt`): si el producto no está en el carro muestra "Agregar al carro"; si ya está, muestra `−  2 en tu carro  +`. Lo usan `DetalleRecetaScreen` y `ProductoScreen`. El "+" se desactiva al llegar al stock.
  - ViewModel: `cantidadEnCarro` (estado), `agregarAlCarro()` y `quitarDelCarro()`.
  - Repository: `CarritoRepository.cantidadDe()` y `quitarUno()` (si queda en 0, el producto sale del carro).
- **Numerito sobre el ícono del carro** (`BadgedBox` + `Badge` en `AppNavigation.kt`):
  - `CarritoDao.observarUnidades()` devuelve un **`Flow<Int>`**: Room vuelve a emitir el total cada vez que cambia la tabla `item_carro`.
  - `ContadorCarroViewModel.unidades()` lo pasa a la vista, y `collectAsState(initial = 0)` lo convierte en estado de Compose. Por eso el número se actualiza solo, desde cualquier pantalla.

### Protección de datos (Ley 19.628 y Ley 21.719)

El anexo del socio formador exige datos ficticios y respetar estas dos leyes. Así lo cumple la app:

| Principio | Cómo se cumple | Dónde |
|---|---|---|
| Datos ficticios | Cuentas, recetas y productos sintéticos | `DatosIniciales.kt` |
| Seguridad | Contraseñas **cifradas** (sal aleatoria + SHA-256), nunca en texto plano | `repository/ClaveSegura.kt` |
| Consentimiento | Casilla obligatoria "Acepto la política de privacidad" al registrarse, con el texto de la política | `RegistroScreen` / `RegistroViewModel` |
| Minimización | Solo nombre, correo y contraseña. Las métricas no guardan quién buscó (tablas `busqueda` y `consulta_receta` sin usuario) | `model/Busqueda.kt` |
| Derecho a eliminar | "Mi cuenta" → "Eliminar mi cuenta y mis datos": borra cuenta, carro, pedidos e ingredientes en una sola transacción | `CuentaScreen`, `CuentaRepository` (`withTransaction`) |
| Transparencia | "Mi cuenta" explica qué datos se guardan y dónde | `CuentaScreen` |

### Alineado con el backend

- **Despacho:** $3.990 si la compra es menor a $50.000, gratis desde $50.000 (`repository/CalculoDespacho.kt`, igual que `OrderPricing` del backend). El carro y los pedidos muestran productos, despacho y total.
- **Contraseña:** mínimo 8 caracteres con letras y números (igual que `auth-service`).
- **Productos dados de baja:** no se pueden comprar; el carro los marca y desactiva "Confirmar pedido".
- **Cuentas de prueba:** las mismas en la app y en el backend.

### Fallas corregidas

- **Primer login en una instalación nueva:** `LoginViewModel` guarda el `Job` que crea las cuentas de prueba y el login espera (`join()`) a que termine.
- **Sesión perdida:** si Android cierra la app en segundo plano, `Sesion` (que vive en memoria) queda vacía; `AppNavigation` lo detecta y vuelve al login.
- **Stock cambiado por el admin:** el carro avisa "Solo quedan X" si la cantidad supera el stock.

La base subió a `version = 2` (columna `costoDespacho` y contraseñas cifradas). Con `fallbackToDestructiveMigration(true)` la base se vuelve a crear al actualizar la app, lo que basta para un MVP.

## 5. Base de datos local (Room)

**¿Qué guardamos y por qué?** (propuesta del equipo)

| Tabla | Para qué |
|---|---|
| `usuario` | Login y registro local (simulado; en la Unidad 3 se valida contra el backend con JWT). La contraseña se guarda cifrada |
| `producto` | Catálogo Our Sour; el admin lo edita (UC-07) y el stock baja con cada pedido |
| `item_carro` | Carro de compras de cada usuario (UC-04, UC-05) |
| `pedido` + `detalle_pedido` | Pedidos simulados con estado "En preparación" (UC-06) |
| `ingrediente_declarado` | Ingredientes que el usuario tiene en casa; se **precargan** al volver (UC-01, lo pide el anexo de la empresa) |
| `busqueda` + `consulta_receta` | Registro de búsquedas y recetas vistas para las métricas del admin (UC-08) |

Las **recetas e ingredientes** no son tablas: son el "catálogo maestro" y vienen de `DatosIniciales.kt`. En la Unidad 3 vendrán del backend con Retrofit, usando los mismos ids.

Piezas de Room:
- `@Entity(tableName = "producto")` → la clase es una tabla. `@PrimaryKey(autoGenerate = true)` → id automático.
- `@Dao interface ProductoDao` → métodos `suspend` con `@Insert`, `@Update`, `@Query("SELECT ...")`.
- `@Database(entities = [...], version = 1)` → lista de tablas. `getDatabase()` usa **singleton** (`@Volatile` + `synchronized`) para tener una sola conexión.
- **KSP** (`ksp(libs.androidx.room.compiler)`) genera en tiempo de compilación las clases que implementan los DAO.

**Si agregas una columna a una entidad**, sube `version = 2` en `AppDatabase`. Si no, la app se cae al abrir. Para un MVP basta con borrar los datos de la app o desinstalarla.

---

## 6. Navegación (paquete `navigation`)

La navegación tiene su propio paquete para que `view` contenga solo pantallas: cada pantalla no sabe a qué otra pantalla va, solo avisa con una función (`onVerReceta`, `onVerCarro`) y `AppNavigation` decide.

- `Rutas.kt`: constantes con los nombres de las rutas (`"carrito"`, `"detalle_receta/{id}"`).
- `AppNavigation.kt`:
  - `rememberNavController()` crea el controlador que recuerda el historial.
  - `NavHost(startDestination = Rutas.LOGIN)` declara cada pantalla con `composable(ruta) { ... }`.
  - Rutas con parámetro: `navArgument("id") { type = NavType.IntType }` y se lee con `entrada.arguments?.getInt("id")`.
  - `Scaffold` con `TopAppBar` (título según la ruta, flecha atrás y botón de cerrar sesión) y `NavigationBar` (barra inferior, distinta para consumidor y admin).
  - `popUpTo(Rutas.LOGIN) { inclusive = true }`: después del login se borra el login del historial, así "Atrás" no vuelve a esa pantalla.
- Las pantallas **no reciben el `navController`**. Reciben funciones (`onVerReceta: (Int) -> Unit`), y así quedan desacopladas de la navegación.

---

## 7. Lectura de QR

1. **Permiso**: `AndroidManifest.xml` declara `<uses-permission android:name="android.permission.CAMERA" />`. En `EscanerQrScreen`, `rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission())` muestra el diálogo del sistema.
2. **Cámara (CameraX)**: `ProcessCameraProvider` conecta dos casos de uso a la cámara trasera:
   - `Preview`: dibuja lo que ve la cámara en un `PreviewView` (vista clásica de Android, puesta en Compose con `AndroidView`).
   - `ImageAnalysis`: entrega cada imagen al `QrAnalyzer`.
3. **ML Kit** (`QrAnalyzer`): `BarcodeScanning.getClient(...)` busca códigos `FORMAT_QR_CODE` en la imagen y devuelve el texto (`rawValue`).
4. **QrViewModel.interpretar()**: `OURSOUR-P-3` → ruta `producto/3`; `OURSOUR-R-1` → ruta `detalle_receta/1`. Si el código no es de Our Sour, muestra un error.
5. `DisposableEffect { onDispose { unbindAll() } }` libera la cámara al salir de la pantalla.

---

## 8. Dependencias agregadas (`app/build.gradle.kts`)

Las versiones están en `gradle/libs.versions.toml` (catálogo de versiones).

| Dependencia | Para qué |
|---|---|
| `lifecycle-viewmodel-compose` | Usar `viewModel()` dentro de un `@Composable` |
| `material-icons-extended` | Íconos (`QrCodeScanner`, `Storefront`, `LocalBar`, `DarkMode`, etc.) |
| `navigation-compose` | `NavHost`, `NavController`, rutas |
| `room-runtime`, `room-ktx` | Base de datos local SQLite con funciones `suspend` |
| `room-compiler` (con `ksp`) | Genera el código de los DAO |
| `camera-camera2`, `camera-lifecycle`, `camera-view` | CameraX: cámara, ligarla al ciclo de vida y `PreviewView` |
| `mlkit barcode-scanning` | Reconocer el código QR en la imagen |
| Plugin `com.google.devtools.ksp` | Procesador de anotaciones que usa Room |

---

## 9. Conceptos que pueden preguntar (respuestas cortas)

- **¿Qué es `@Composable`?** Una función que describe un pedazo de interfaz. Compose la vuelve a ejecutar (**recomposición**) cuando cambia el estado que lee.
- **¿Qué es `mutableStateOf`?** Un valor observable. Al cambiarlo, las pantallas que lo leen se redibujan. Con `by` se usa como variable normal (delegado).
- **¿`remember` vs ViewModel?** `remember` guarda un valor mientras el composable está en pantalla (se pierde al rotar). El ViewModel sobrevive a la rotación y separa la lógica de la vista.
- **¿Por qué `AndroidViewModel`?** Porque necesita el `Application` (un `Context`) para abrir la base de datos Room.
- **¿Qué es `viewModelScope.launch`?** Inicia una **corrutina** ligada al ViewModel. Las funciones `suspend` de Room no bloquean la interfaz, y si se cierra la pantalla la corrutina se cancela.
- **¿Qué es `LaunchedEffect(clave)`?** Ejecuta código cuando el composable entra en pantalla o cuando cambia la clave. Lo usamos para cargar datos y mostrar Toasts.
- **¿`LazyColumn` vs `Column`?** `LazyColumn` solo dibuja los elementos visibles (listas largas). `Column` dibuja todo; con `verticalScroll` se le agrega scroll.
- **¿Qué es `Modifier`?** La cadena de ajustes de un componente: tamaño, padding, clic, fondo. El orden importa.
- **¿Qué es el `Scaffold`?** La estructura Material de una pantalla: barra superior, contenido, barra inferior y botón flotante.
- **¿Qué hace el `AndroidManifest.xml`?** Es el "carnet de identidad" de la app: nombre, ícono, tema, la Activity de inicio y los permisos (cámara).
- **¿Qué es `MainActivity`?** La única Activity. Hereda de `ComponentActivity` y en `setContent { }` carga el tema y la navegación.
- **¿Qué es un `data class`?** Una clase para guardar datos. Kotlin genera `equals`, `toString` y `copy()` (lo usamos en `existente.copy(cantidad = nuevaCantidad)`).
- **¿Qué es un `object`?** Un singleton: una sola instancia en toda la app (`Sesion`, `Rutas`, `DatosIniciales`).
- **¿Qué es un `Flow`?** Un flujo de valores en el tiempo. Un DAO que devuelve `Flow` emite de nuevo cuando cambian los datos; en Compose se lee con `collectAsState()`. Lo usamos para el contador del carro.
- **¿Por qué no guardar la contraseña tal cual?** Si alguien copia la base de datos, vería todas las contraseñas. Con un hash con sal solo se puede verificar si una contraseña es correcta, no recuperarla (Ley 21.719: medidas de seguridad).
- **¿Qué hace `withTransaction`?** Ejecuta varias operaciones como una sola: si una falla, se deshacen todas. Lo usamos al eliminar la cuenta.
- **¿SharedPreferences vs Room?** SharedPreferences guarda pares clave-valor simples (el modo noche). Room es una base de datos con tablas y consultas (productos, carro, pedidos).
- **¿`val` vs `var`?** `val` no se puede reasignar; `var` sí.
- **¿Qué es `?.` y `?:`?** Llamada segura cuando el valor puede ser `null`, y el valor por defecto si es `null` (`usuario?.id ?: 0`).

---

## 10. Ejercicios para practicar programación en vivo

Hazlos sin mirar esta guía. Cada uno toca pocas líneas.

1. **Cambiar un texto o color**: el título "¿Qué tienes en casa?" (`IngredientesScreen`) o el verde de la marca (`ui/theme/Color.kt`, `Lima`).
2. **Nueva validación**: en `RegistroViewModel.validar()`, exige que el nombre tenga al menos 3 letras.
3. **Mostrar un dato nuevo**: en `CatalogoScreen`, muestra el stock bajo el precio (`producto.stock`).
4. **Nuevo ingrediente**: agrega `Ingrediente(24, "Ron dorado", DESTILADO)` en `DatosIniciales.ingredientes`. Aparece solo en la pantalla.
5. **Nueva consulta Room**: en `ProductoDao` agrega `@Query("SELECT * FROM producto WHERE stock < 10") suspend fun obtenerStockBajo(): List<Producto>`, pásala por `ProductoRepository` y muéstrala en `MetricasScreen`.
6. **Botón "Vaciar carro"**: `CarritoRepository.vaciar()` ya existe. Agrega una función en `CarritoViewModel` y un `TextButton` en `CarritoScreen`.
7. **Nueva pantalla**: crea `PerfilScreen` (muestra `Sesion.usuario?.nombre`), agrega `const val PERFIL = "perfil"` en `Rutas`, un `composable(Rutas.PERFIL)` en `AppNavigation` y un ícono en la `TopAppBar`.
8. **Modo noche**: cambia el fondo del modo noche (`FondoNoche` en `Color.kt`) o haz que la app parta siempre en modo día (en `MainActivity`, reemplaza `?: isSystemInDarkTheme()` por `?: false`).
9. **Cambiar el orden de las recetas**: en `RecetaRepository.buscarCompatibles()`, ordénalas por título (`sortedBy { it.receta.titulo }`).

---

## 11. Guion del video (5:58, sin audio)

Archivo: `OurSour-video-prueba2.mp4`. Mientras se reproduce, ustedes explican en vivo (etapa 1 de la evaluación). La columna **Qué explicar** dice qué archivo o concepto nombrar en cada escena. Quién habla es una sugerencia, según el reparto de la sección 12.

| Tiempo | Qué se ve | Qué explicar | Habla |
|---|---|---|---|
| 0:00–0:05 | Portada con el logo | Presentarse: app Android del MVP Our Sour (Kotlin, Jetpack Compose, MVVM). | Nicolas |
| 0:05–0:36 | **Login**: se abre la app desde el ícono, clave incorrecta ("Correo o contraseña incorrectos"), cambio a modo noche ☾ y vuelta a día, y entra Nicolas | `MainActivity` (única Activity) carga `OurSourTheme` y `AppNavigation`. `LoginScreen` lee el estado de `LoginViewModel` (`mutableStateOf`). El modo noche: `TemaViewModel` + `PreferenciasRepository` (SharedPreferences). | Nicolas |
| 0:36–1:14 | **UC-01 y UC-02**: busca "pis", marca Pisco, Mix Limón, Hielo y Clara; "Ver recetas (4)"; lista ordenada por %; switch "Solo las que puedo preparar ya" | Paquetes `view` → `viewmodel` → `repository` → `dao`. Los ingredientes marcados se guardan en Room (`IngredienteDeclarado`). El cálculo de coincidencia está en `RecetaRepository.buscarCompatibles()`. `FilterChip` + `FlowRow`, `LazyColumn`. | Sergio |
| 1:14–1:39 | **UC-03 y UC-04**: detalle con ✓, pasos y producto Our Sour; "Agregar al carro" y selector − 2 + ; número en el ícono del carro | Ruta con parámetro `detalle_receta/{id}` (`navArgument`). `BotonCarro` (componente reutilizable). El número del ícono viene de un `Flow` de Room (`CarritoDao.observarUnidades`) con `collectAsState`. | Sergio |
| 1:39–2:19 | **QR**: permiso de cámara, vista de la cámara, código "HOLA-123" rechazado y `OURSOUR-P-7` que abre el Shaker | Permiso `CAMERA` en el `AndroidManifest` y `rememberLauncherForActivityResult`. CameraX (`Preview` + `ImageAnalysis`) y ML Kit en `QrAnalyzer`. `QrViewModel.interpretar()` convierte el texto en una ruta. | Nicolas |
| 2:19–2:39 | **UC-05**: cambia cantidades; con 3 Shaker el despacho pasa a "Gratis" y vuelve a $3.990 al bajar | El total se recalcula solo (propiedades `subtotal`, `despacho`, `total` del `CarritoViewModel`). `CalculoDespacho`: misma regla que el backend. | Sergio |
| 2:39–3:01 | **UC-06**: confirmar sin dirección ("Ingresa una dirección…"), con dirección → "¡Pedido #1 generado!" → "Mis pedidos" | `AlertDialog` para confirmar. `PedidoRepository.confirmarPedido()` valida stock y productos activos, guarda `Pedido` + `DetallePedido`, descuenta stock y vacía el carro. Estado "En preparación". | Sergio |
| 3:01–3:41 | **Room**: se cierra la app, se vuelve a abrir y entrar; los ingredientes y el pedido siguen ahí | Base local `AppDatabase` (singleton), entidades `@Entity`, DAO con `@Query`. Los datos quedan en el archivo `oursour.db` del teléfono. | Nicolas |
| 3:41–4:28 | **UC-07 (admin)**: cierra sesión desde "Mi cuenta", entra `admin@admin.cl`, stock rebajado (48 y 23), "Nuevo producto" vacío ("El nombre es obligatorio") y creación del Pomelo | Barra inferior distinta según el rol. `AdminCatalogoViewModel.guardar()` valida el formulario. Insert o update según el id. | Nicolas |
| 4:28–4:40 | **UC-07 y UC-08**: Pomelo "Dado de baja" con el switch y métricas | Baja lógica (`activo = false`). `MetricaRepository` cuenta búsquedas y vistas; datos agregados y anónimos. | Nicolas |
| 4:40–5:54 | **Protección de datos**: registro con clave sin números (error), sin aceptar la política (error), lectura de la política, registro de Camila; "Mi cuenta" → eliminar cuenta → el login ya no funciona | Ley 19.628 y Ley 21.719: consentimiento (`Checkbox`), contraseñas cifradas (`ClaveSegura`), derecho a eliminar (`CuentaRepository` con `withTransaction`). | Sergio |
| 5:54–5:58 | Cierre con el logo y las tecnologías | Cerrar: Kotlin, Compose, Material 3, MVVM, Navigation, Room, CameraX, ML Kit. | Ambos |

Consejo: ensayen la explicación con el video corriendo. Cada escena dura entre 10 y 70 segundos, así que digan dos o tres ideas por escena, no más.

---

## 12. Reparto sugerido para la exposición

| Nicolas | Sergio |
|---|---|
| Arquitectura MVVM y paquetes | Navegación (`AppNavigation`, `Rutas`) |
| Room: entidades, DAO, `AppDatabase`, repositorios | Pantallas del consumidor y componentes Material 3 |
| Lector QR (CameraX + ML Kit + permisos) | Carro y pedido simulado (UC-05, UC-06) |
| Pantallas del admin (UC-07, UC-08) | Ingredientes y recetas (UC-01 a UC-04) |

Cada uno debe poder explicar **también** la parte del otro. En la etapa 4 el profesor elige.
