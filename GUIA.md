# Guía de estudio — App Our Sour (Prueba 3)

Esta guía explica **qué hace cada parte del código, por qué está así y cómo modificarla**. Está pensada para preparar la presentación, las preguntas individuales y la programación en vivo, donde no se permiten apuntes ni IA.

> Regla de oro: si no sabes explicar una línea, ábrela en Android Studio, ponle el cursor encima y lee lo que hace. **Ctrl + clic** sobre una función te lleva a donde está definida.

---

## 1. Qué pide la prueba y dónde está

| Requisito de la Prueba 3 | Dónde está en el código |
|---|---|
| Interfaz 100 % con todas las pantallas | `view/` (14 pantallas `*Screen.kt`) |
| Navegación funcional entre pantallas | Paquete `navigation`: `AppNavigation.kt` + `Rutas.kt` |
| Diseño coherente | `ui/theme/` (identidad del sitio de Our Sour) y Material 3 en todas las pantallas |
| Base de datos local | Room: `model/` (tablas), `dao/` (consultas), `database/AppDatabase.kt` |
| Lectura de códigos QR con la cámara | `view/EscanerQrScreen.kt` + `view/QrAnalyzer.kt` + `viewmodel/QrViewModel.kt` |
| Conectada al backend | Paquete `remote/`: `RetrofitClient` + una interfaz `*Api` por microservicio. Los repositorios llaman al backend y guardan una copia en Room |
| Base de datos local **y** backend | El backend es la fuente de verdad; Room guarda catálogo, carro, pedidos, perfil e ingredientes marcados (sección 5) |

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
4. **Antes de abrir la app, levanta el backend**: en la carpeta `our-sour` ejecuta `docker compose up -d` y espera a que todos los servicios estén `healthy` (`docker compose ps`).
   - El emulador llega al PC en `http://10.0.2.2:8080/api/v1/` (`BuildConfig.API_URL`).
   - Si el gateway usa otro puerto o pruebas en un celular físico, agrega en `local.properties` la línea `api.url=http://IP-DEL-PC:PUERTO/api/v1/` y vuelve a ejecutar.
5. Cuentas de prueba (las crea el backend al arrancar, `auth-service`):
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
View (Compose)  →  ViewModel  →  Repository ─┬─→  remote (Retrofit)  →  backend (api-gateway)
     ▲                                       └─→  DAO  →  AppDatabase (Room)  →  Model (@Entity)
     └──────────────── los resultados vuelven y la pantalla se redibuja ────────────────┘
```

| Paquete | Responsabilidad | Ejemplo |
|---|---|---|
| `view` | Pantallas `@Composable`. Muestran el estado y avisan al ViewModel cuando el usuario hace algo. **No** tocan la base de datos. | `CarritoScreen` llama a `carritoViewModel.sumar(item)` |
| `navigation` | El mapa de pantallas: rutas, `NavHost`, barra superior y barra inferior. Decide qué pantalla se muestra y cómo se pasa de una a otra. | `AppNavigation` y `Rutas` |
| `viewmodel` | Guarda el **estado** de la pantalla (`mutableStateOf`) y la lógica de la vista. Llama al repositorio dentro de `viewModelScope.launch { }`. | `CarritoViewModel.items`, `total` |
| `repository` | Capa intermedia. Decide **de dónde** salen los datos: pide al backend (`remote`) y guarda una copia en Room (`dao`); si no hay conexión, usa la copia. | `ProductoRepository.obtenerActivos()` |
| `remote` | Conexión con el backend: `RetrofitClient` (URL, token JWT), interfaces `*Api` con `@GET`/`@POST`, y `dto/` (la forma del JSON). | `CarritoApi.agregar()` → `POST /cart/items` |
| `dao` | Interfaces con `@Insert`, `@Update`, `@Query`. Room genera el código SQL. | `CarritoDao.observarUnidades()` devuelve un `Flow` |
| `database` | `AppDatabase` (la base Room, singleton). | `AppDatabase.getDatabase(context)` |
| `model` | Clases de datos. Las que tienen `@Entity` son **tablas**. | `Producto`, `Pedido`, `ItemCarro` |
| `ui.theme` | Colores, tipografía y tema Material 3 con la identidad de la marca. | `Lima`, `Limon`, `Jost`, `OurSourTheme` |

### Ejemplo completo: "Agregar al carro" (UC-04)

1. **View** — `DetalleRecetaScreen.kt`: el botón de `BotonCarro` llama a `detalleViewModel.agregarAlCarro()`.
2. **ViewModel** — `DetalleRecetaViewModel.agregarAlCarro()`: lanza una corrutina y llama a `carritoRepository.agregar(Sesion.usuarioId, producto.id)`.
3. **Repository** — `CarritoRepository.agregar()`: llama a `api.agregar(AgregarItemRequest(...))`.
4. **Remote** — `CarritoApi.agregar()` es `@POST("cart/items")`. Retrofit arma la petición HTTP, el interceptor de `RetrofitClient` le pone el token y Gson convierte la respuesta JSON en `CarroDto`.
5. **Backend** — `cart-service` valida que el producto exista, esté activo y tenga stock, y responde el carro completo.
6. **Room** — el repositorio copia el carro en la tabla `item_carro` (`CarritoDao.reemplazar`). Como `observarUnidades()` es un `Flow`, el numerito del ícono del carro se actualiza solo.
7. Vuelve `null` (todo bien) o el mensaje de error del backend ("Stock insuficiente...") → el ViewModel cambia `mensaje` → `LaunchedEffect(detalleViewModel.mensaje)` muestra un **Toast**.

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
| Datos ficticios | Cuentas, recetas y productos sintéticos | migraciones `V2__datos_iniciales.sql` del backend |
| Seguridad | La contraseña **no se guarda en el teléfono**: la valida `auth-service`, que la guarda cifrada con BCrypt. La app solo guarda el token JWT en memoria (`Sesion.token`) | `UsuarioRepository.login()` |
| Consentimiento | Casilla obligatoria "Acepto la política de privacidad" al registrarse, con el texto de la política | `RegistroScreen` / `RegistroViewModel` |
| Minimización | Solo nombre, correo y contraseña. Las métricas de `analytics-service` no guardan quién buscó | `MetricaRepository` |
| Derecho a eliminar | "Mi cuenta" → "Eliminar mi cuenta y mis datos": `DELETE /users/me` en el backend (cuenta, direcciones, carro; los pedidos quedan sin dirección) y luego se borra la copia del teléfono en una sola transacción | `CuentaRepository` (`withTransaction`) |
| Transparencia | "Mi cuenta" explica qué datos se guardan y dónde | `CuentaScreen` |

### Reglas que valida el backend (y la app avisa antes)

- **Despacho:** $3.990 si la compra es menor a $50.000, gratis desde $50.000. Lo cobra `order-service` (`OrderPricing`); el carro lo muestra antes con `repository/CalculoDespacho.kt`, la misma regla.
- **Contraseña:** mínimo 8 caracteres con letras y números (igual que `auth-service`).
- **Productos dados de baja:** no se pueden comprar; el carro los marca y desactiva "Confirmar pedido".
- **Cuentas de prueba:** las mismas en la app y en el backend.

### Fallas corregidas

- **Sin conexión:** cada ViewModel atrapa el error (`try/catch`) y la pantalla muestra el motivo con un botón "Reintentar". La tienda y "Mis pedidos" muestran la última copia guardada en Room.
- **Pago lento:** el botón "Confirmar" se desactiva mientras responde el backend (`enviando`), así no se crean dos pedidos.
- **Sesión perdida:** si Android cierra la app en segundo plano, `Sesion` (que vive en memoria) queda vacía; `AppNavigation` lo detecta y vuelve al login.
- **Stock cambiado por el admin:** el carro avisa "Solo quedan X" si la cantidad supera el stock.

La base está en `version = 3` (ahora guarda copias de lo que viene del backend). Con `fallbackToDestructiveMigration(true)` se vuelve a crear al actualizar la app; no se pierde nada importante porque los datos están en el servidor.

## 5. Base de datos local (Room) y backend (Retrofit)

**Idea central:** el **backend es la fuente de verdad** (ahí se valida stock, se cobra el despacho y se guardan pedidos y métricas). **Room guarda una copia** en el teléfono para que la app muestre datos sin conexión.

| Tabla Room | Qué guarda | De dónde sale |
|---|---|---|
| `usuario` | Perfil de quien inició sesión (id, nombre, correo, rol). **Sin contraseña** | `POST /auth/login` |
| `producto` | Copia del catálogo; se muestra si no hay conexión | `GET /products` |
| `item_carro` | Copia del carro; de aquí sale el numerito del ícono (`Flow`) | respuesta de cada llamada a `/cart` |
| `pedido` + `detalle_pedido` | Copia de "Mis pedidos" para verlos sin conexión | `GET /orders` y `GET /orders/{id}` |
| `ingrediente_declarado` | Ingredientes que el usuario marcó; se **precargan** al volver (UC-01). Solo existe en el teléfono | la propia app |

Las **recetas e ingredientes** no son tablas: se piden al backend (`recipe-service`). El cálculo de coincidencia (UC-02) y las métricas (UC-08) los hace el backend.

### Cómo se conecta con el backend

- `remote/RetrofitClient.kt` (un `object`): crea Retrofit con la URL `BuildConfig.API_URL` y Gson. Tiene un **interceptor** de OkHttp que agrega `Authorization: Bearer <token>` a cada llamada si hay sesión.
- `remote/*Api.kt`: una interfaz por microservicio. Cada función es `suspend` y lleva la anotación del método HTTP: `@GET("products")`, `@POST("cart/items")`, `@PUT`, `@DELETE`. `@Path` va dentro de la URL, `@Query` después del `?` y `@Body` es el JSON que se envía.
- `remote/dto/Dtos.kt`: clases con la forma exacta del JSON (`ProductoDto` tiene `nombreComercial` porque así lo manda el backend). El repositorio las convierte a las clases de `model`, así las pantallas no dependen del formato del servidor.
- `remote/ErrorApi.kt` → `mensajeDeError(e)`: si el backend respondió con error (`HttpException`) muestra su `message` ("Credenciales inválidas", "Stock insuficiente"); si no hubo respuesta (`IOException`), "No se pudo conectar con el servidor".
- **Permisos**: `AndroidManifest.xml` declara `INTERNET`, y `res/xml/network_security_config.xml` permite HTTP sin cifrar solo hacia `10.0.2.2` y `localhost` (el backend local no usa HTTPS).
- **Patrón de los repositorios**: `try { dato = api.algo(); dao.guardar(dato) } catch (e: IOException) { dato = dao.leer() }`.

Piezas de Room:
- `@Entity(tableName = "producto")` → la clase es una tabla. `@PrimaryKey(autoGenerate = true)` → id automático.
- `@Dao interface ProductoDao` → métodos `suspend` con `@Insert`, `@Update`, `@Query("SELECT ...")`.
- `@Database(entities = [...], version = 3)` → lista de tablas. `getDatabase()` usa **singleton** (`@Volatile` + `synchronized`) para tener una sola conexión.
- **KSP** (`ksp(libs.androidx.room.compiler)`) genera en tiempo de compilación las clases que implementan los DAO.

**Si agregas una columna a una entidad**, sube `version` en `AppDatabase` (por ejemplo a 4). Si no, la app se cae al abrir. Para un MVP basta con borrar los datos de la app o desinstalarla.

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
| `retrofit` | Llamadas HTTP al backend declaradas como interfaces |
| `converter-gson` | Convierte el JSON en `data class` y viceversa |
| `okhttp` | Cliente HTTP de Retrofit; lo usamos para el interceptor que agrega el token |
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
- **¿Qué es un `object`?** Un singleton: una sola instancia en toda la app (`Sesion`, `Rutas`, `RetrofitClient`).
- **¿Qué es un `Flow`?** Un flujo de valores en el tiempo. Un DAO que devuelve `Flow` emite de nuevo cuando cambian los datos; en Compose se lee con `collectAsState()`. Lo usamos para el contador del carro.
- **¿Dónde se guarda la contraseña?** En el backend, cifrada con BCrypt (un hash con sal: solo se puede verificar, no recuperar). La app no la guarda: después del login solo tiene el token JWT (Ley 21.719: medidas de seguridad).
- **¿Qué es Retrofit?** Una librería que convierte una interfaz de Kotlin en llamadas HTTP. Escribimos `@GET("products") suspend fun listar()` y Retrofit genera el código que llama a la URL y convierte el JSON.
- **¿Qué es un token JWT?** Un texto firmado que entrega `auth-service` al iniciar sesión. Se manda en cada llamada (`Authorization: Bearer ...`) y el api-gateway comprueba quién es el usuario sin pedir la contraseña de nuevo.
- **¿Qué es un interceptor?** Código que se ejecuta antes de cada petición HTTP. El nuestro agrega el token, así ningún repositorio tiene que hacerlo.
- **¿Por qué `10.0.2.2` y no `localhost`?** Dentro del emulador, `localhost` es el propio emulador. `10.0.2.2` es la dirección especial que apunta al PC donde corre Docker.
- **¿`HttpException` vs `IOException`?** `HttpException`: el servidor respondió, pero con error (401, 404, 422). `IOException`: no hubo respuesta (backend apagado, sin internet).
- **¿Qué es un DTO?** Una clase con la forma exacta del JSON que viaja por la red. Se separa del `model` para que un cambio en el backend no obligue a cambiar las pantallas.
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
4. **Nuevo endpoint en la app**: en `CarritoApi` agrega `@DELETE("cart") suspend fun vaciar(): Response<Unit>` (el backend ya lo tiene), úsalo en `CarritoRepository` y agrega un botón "Vaciar carro" en `CarritoScreen`.
5. **Nueva consulta Room**: en `ProductoDao` agrega `@Query("SELECT * FROM producto WHERE stock < 10") suspend fun obtenerStockBajo(): List<Producto>`, pásala por `ProductoRepository` y muéstrala en `MetricasScreen`.
6. **Mensaje de error propio**: en `remote/ErrorApi.kt`, si el código es 401 muestra "Tu sesión expiró, vuelve a ingresar".
7. **Nueva pantalla**: crea `PerfilScreen` (muestra `Sesion.usuario?.nombre`), agrega `const val PERFIL = "perfil"` en `Rutas`, un `composable(Rutas.PERFIL)` en `AppNavigation` y un ícono en la `TopAppBar`.
8. **Modo noche**: cambia el fondo del modo noche (`FondoNoche` en `Color.kt`) o haz que la app parta siempre en modo día (en `MainActivity`, reemplaza `?: isSystemInDarkTheme()` por `?: false`).
9. **Cambiar el orden de las recetas**: en `RecetaRepository.buscarCompatibles()`, agrega `.sortedBy { it.receta.titulo }` al final del `map`.
10. **Cambiar la URL del backend**: agrega `api.url=http://10.0.2.2:9090/api/v1/` en `local.properties` y explica por qué no hay que tocar el código (`BuildConfig.API_URL`).

---

## 11. Guion del video de la Prueba 3 (máximo 7 minutos)

El profesor **no** verá el video en clases: lo revisa después de la defensa. Por eso el video tiene que explicarse solo. Graben con **voz** (o, si prefieren sin audio, usen el texto de "Qué decir" como subtítulos). Duración objetivo: **6:30**, para tener margen bajo los 7:00.

### Antes de grabar (checklist)

1. **Liberar memoria**: detener lo que no se usa (`docker stop liga-app liga-mysql`) y cerrar programas pesados. El PC ya se apagó una vez por falta de memoria.
2. **Backend limpio y arriba**: en `our-sour`, `docker compose down -v` (borra los datos de prueba) y `docker compose up -d --build`. Esperar `docker compose ps` con todo `healthy` (17 contenedores).
3. **App limpia**: en el emulador, mantener el ícono → *Información de la app* → *Almacenamiento* → *Borrar datos*.
4. **Pestañas abiertas en el navegador**: Swagger (`http://localhost:8080/swagger-ui.html`), consola de RabbitMQ (`http://localhost:15672`, pestaña *Queues*) y el repositorio en GitHub (vista de ramas o de commits).
5. **Una ventana de terminal** lista con `docker compose ps`.
6. Tener a mano: un QR impreso o en el celular (`docs/qr/OURSOUR-P-7.png`), los datos del producto nuevo (*Our Sour Mix Pomelo*, $6.990, stock 25) y del usuario nuevo (*Camila*, `camila@duocuc.cl`, `camila123`).
7. Ensayar una vez completo con cronómetro antes de grabar en serio.

### Escenas

| Tiempo | Qué se ve | Qué decir | Dónde está en el código | Habla |
|---|---|---|---|---|
| 0:00–0:20 | Portada con el logo, el nombre del ramo y los integrantes | "Somos Nicolas Bralla y Sergio Melillán. Presentamos Our Sour: la app recomienda cócteles según los ingredientes que el usuario tiene en casa y le permite comprar los productos Our Sour que le faltan. Esta es la entrega final: app Android conectada a un backend de microservicios." | — | Nicolas |
| 0:20–1:00 | Diagrama de arquitectura del README del backend y luego la terminal con `docker compose ps`, todo `healthy` | "El backend son ocho microservicios Spring Boot detrás de un api-gateway que valida el token JWT. Cada servicio tiene su propia base PostgreSQL. Los servicios se comunican por HTTP y por eventos en RabbitMQ. Todo se levanta con un solo comando de Docker Compose." | README del backend (Arquitectura), `docker-compose.yml` | Nicolas |
| 1:00–1:30 | Swagger: login con `nicolas@duocuc.cl`, copiar el token, *Authorize*, ejecutar `GET /products` | "La API está documentada con Swagger. Primero se obtiene el token en login, se autoriza y ya se pueden probar los endpoints. Esta es la misma API que consume la app." | `OpenApiAutoConfiguration` (common), gateway `application.yml` | Nicolas |
| 1:30–2:00 | App: login con clave incorrecta → "Credenciales inválidas"; login correcto; botón luna para modo noche y vuelta a día | "La app valida el login contra auth-service. Si la clave es incorrecta, muestra el mensaje que devuelve el backend. Al entrar recibe un token JWT, que se envía solo en cada llamada gracias a un interceptor de Retrofit." | `UsuarioRepository.login()`, `RetrofitClient` (interceptor), `mensajeDeError()` | Sergio |
| 2:00–2:40 | **UC-01 y UC-02**: buscar "pis", marcar Pisco, Mix Limón, Hielo y Clara de huevo → "Ver recetas" → lista ordenada por porcentaje | "Los ingredientes vienen del backend. Lo que el usuario marca se guarda en Room para la próxima vez. El backend calcula qué recetas puede preparar y las ordena por porcentaje de coincidencia." | `RecetaRepository.buscarCompatibles()` → `POST /recipes/match`; `IngredienteDao` | Sergio |
| 2:40–3:10 | **UC-03 y UC-04**: detalle del Pisco Sour (✓ en los 4 ingredientes, pasos), "Agregar al carro", selector − 2 +, número en el ícono del carro | "En el detalle, el backend marca qué ingredientes tengo. Al agregar el producto, cart-service valida el stock. El número del carro sale de una copia en Room que se actualiza sola con un Flow." | `CarritoRepository.agregar()`, `CarritoDao.observarUnidades()` | Sergio |
| 3:10–3:30 | **QR**: pestaña QR, cámara apuntando al QR del Shaker (o escribir `OURSOUR-P-7`) → se abre el producto | "Con CameraX y ML Kit la app lee el código QR de una botella y abre ese producto, que se pide al backend." | `QrAnalyzer`, `QrViewModel.interpretar()` | Nicolas |
| 3:30–4:20 | **UC-05 y UC-06**: carro con despacho $3.990 → "Confirmar pedido" → dirección precargada → "Confirmar" → "Estamos confirmando tu pago" → cambiar al navegador: consola de RabbitMQ (colas `payment-service.payment-requests` y `order-service.payment-results`) → volver a "Mis pedidos": **En preparación** | "Al confirmar, order-service crea el pedido y responde de inmediato. El pago se procesa por eventos: order-service publica una solicitud en RabbitMQ, payment-service la cobra y publica el resultado. Es una Saga: si el pago se rechaza, el pedido se cancela y el stock se devuelve. La app envía una clave de idempotencia, así que confirmar dos veces no crea dos pedidos." | `PedidoRepository.confirmarPedido()`, `PedidoApi` (`Idempotency-Key`); backend: `SagaCheckoutService`, `SagaOrchestrator` | Nicolas |
| 4:20–5:05 | **UC-07**: cerrar sesión, entrar como admin, catálogo con stock rebajado, "Nuevo producto" vacío → error, crear el Pomelo, darlo de baja con el switch | "El administrador ve otra barra. Al crear un producto, la app valida el formulario y el backend vuelve a validar. Dar de baja es un borrado lógico: el producto deja de venderse pero los pedidos antiguos lo conservan." | `AdminCatalogoViewModel.guardar()`, `ProductoRepository` → `POST/PUT /products` | Sergio |
| 5:05–5:25 | **UC-08**: Métricas: búsquedas, pedidos, ventas, ranking de ingredientes y recetas | "Las métricas son anónimas. Cada búsqueda que hizo la app viajó como evento por RabbitMQ hasta analytics-service, que no guarda quién buscó." | `MetricaRepository`; backend: `TelemetryPublisher`, `AnalyticsEventListener` | Sergio |
| 5:25–5:50 | **Sin conexión**: en la terminal `docker stop oursour-api-gateway` → en la app, la Tienda sigue mostrando productos; Recetas muestra "Reintentar" → `docker start oursour-api-gateway` → Reintentar funciona | "La app combina backend y base local. Si se cae la conexión, muestra la copia guardada en Room y avisa con un botón para reintentar." | `ProductoRepository.obtenerActivos()` (catch `IOException`) | Nicolas |
| 5:50–6:25 | **Protección de datos**: registrar a Camila (sin aceptar la política → error; aceptando → entra), "Mi cuenta" → "Eliminar mi cuenta" → vuelve al login y ya no puede entrar | "Cumplimos la Ley 19.628 y la Ley 21.719: pedimos consentimiento, la contraseña se guarda cifrada en el servidor y el usuario puede eliminar su cuenta. El backend borra sus datos y quita la dirección de sus pedidos." | `RegistroViewModel.validar()`, `CuentaRepository` → `DELETE /users/me` | Sergio |
| 6:25–6:45 | GitHub: ramas `feature/*`, `release/1.0.0` y el tag `v1.0.0` | "Trabajamos con Git Flow: cada funcionalidad en su rama, integrada a develop y publicada como versión 1.0.0." | Pestaña *Branches* / *Tags* del repositorio | Nicolas |
| 6:45–7:00 | Cierre con el logo y las tecnologías | "Kotlin, Jetpack Compose, MVVM, Retrofit y Room en la app; Spring Boot, PostgreSQL, RabbitMQ y Docker en el backend. Gracias." | — | Ambos |

### Consejos de grabación

- Graben por escenas y únanlas después; así una equivocación no obliga a repetir todo.
- La primera compra después de levantar el backend puede demorar unos segundos más (servicios "en frío"). Hagan una compra de prueba antes de grabar.
- En la escena del pago, dejen la consola de RabbitMQ abierta en *Queues* antes de confirmar: los mensajes pasan en menos de un segundo, así que lo que se ve es el gráfico de mensajes por segundo.
- Muestren la app en tamaño grande: el profesor revisa el video después, sin ustedes al lado para explicar.

---

## 12. Reparto sugerido para la exposición

| Nicolas | Sergio |
|---|---|
| Arquitectura MVVM y paquetes | Navegación (`AppNavigation`, `Rutas`) |
| Room: entidades, DAO, `AppDatabase`, repositorios | Pantallas del consumidor y componentes Material 3 |
| Lector QR (CameraX + ML Kit + permisos) | Carro y pedido simulado (UC-05, UC-06) |
| Pantallas del admin (UC-07, UC-08) | Ingredientes y recetas (UC-01 a UC-04) |
| Backend: arquitectura, gateway y JWT, Docker Compose, Swagger | Backend: Saga del checkout con RabbitMQ, idempotencia, telemetría por eventos |
| Conexión con Retrofit (`remote/`, interceptor, DTOs) | Room como copia local y modo sin conexión |

Cada uno debe poder explicar **también** la parte del otro. En la etapa 4 el profesor elige.
