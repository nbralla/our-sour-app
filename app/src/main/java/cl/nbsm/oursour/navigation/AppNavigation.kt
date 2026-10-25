package cl.nbsm.oursour.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.nbsm.oursour.model.Usuario
import cl.nbsm.oursour.repository.Sesion
import cl.nbsm.oursour.ui.theme.Blanco
import cl.nbsm.oursour.ui.theme.Lima
import cl.nbsm.oursour.ui.theme.Limon
import cl.nbsm.oursour.ui.theme.Negro
import cl.nbsm.oursour.view.AdminCatalogoScreen
import cl.nbsm.oursour.view.AdminProductoScreen
import cl.nbsm.oursour.view.CarritoScreen
import cl.nbsm.oursour.view.CatalogoScreen
import cl.nbsm.oursour.view.CuentaScreen
import cl.nbsm.oursour.view.DetalleRecetaScreen
import cl.nbsm.oursour.view.EscanerQrScreen
import cl.nbsm.oursour.view.IngredientesScreen
import cl.nbsm.oursour.view.LoginScreen
import cl.nbsm.oursour.view.LogoLimon
import cl.nbsm.oursour.view.MetricasScreen
import cl.nbsm.oursour.view.PedidoConfirmadoScreen
import cl.nbsm.oursour.view.PedidosScreen
import cl.nbsm.oursour.view.ProductoScreen
import cl.nbsm.oursour.view.RecetasScreen
import cl.nbsm.oursour.view.RegistroScreen
import cl.nbsm.oursour.viewmodel.ContadorCarroViewModel

// Un botón de la barra inferior
private data class ItemBarra(val ruta: String, val titulo: String, val icono: ImageVector)

// Cada ícono representa lo que hace la pestaña: refrigerador = lo que tengo, copa = recetas, etc.
private val barraConsumidor = listOf(
    ItemBarra(Rutas.INGREDIENTES, "Tengo", Icons.Filled.Kitchen),
    ItemBarra(Rutas.RECETAS, "Recetas", Icons.Filled.LocalBar),
    ItemBarra(Rutas.ESCANER, "QR", Icons.Filled.QrCodeScanner),
    ItemBarra(Rutas.CATALOGO, "Tienda", Icons.Filled.Storefront),
    ItemBarra(Rutas.CARRITO, "Carro", Icons.Filled.ShoppingCart)
)

private val barraAdmin = listOf(
    ItemBarra(Rutas.ADMIN_CATALOGO, "Catálogo", Icons.Filled.Inventory2),
    ItemBarra(Rutas.ADMIN_METRICAS, "Métricas", Icons.Filled.BarChart)
)

// Título de la barra superior según la pantalla actual
private fun tituloDe(ruta: String?): String = when (ruta) {
    Rutas.INGREDIENTES -> "Lo que tengo"
    Rutas.RECETAS -> "Recetas"
    Rutas.DETALLE_RECETA -> "Receta"
    Rutas.CATALOGO -> "Tienda"
    Rutas.PRODUCTO -> "Producto"
    Rutas.ESCANER -> "Escanear QR"
    Rutas.CARRITO -> "Mi carro"
    Rutas.PEDIDO_CONFIRMADO -> "Pedido generado"
    Rutas.PEDIDOS -> "Mis pedidos"
    Rutas.CUENTA -> "Mi cuenta"
    Rutas.ADMIN_CATALOGO -> "Catálogo"
    Rutas.ADMIN_PRODUCTO -> "Producto"
    Rutas.ADMIN_METRICAS -> "Métricas"
    else -> "Our Sour"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(modoOscuro: Boolean, onCambiarModo: () -> Unit) {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    val enLogin = rutaActual == Rutas.LOGIN || rutaActual == Rutas.REGISTRO || rutaActual == null
    val esAdmin = Sesion.usuario?.rol == Usuario.ROL_ADMIN
    val itemsBarra = if (esAdmin) barraAdmin else barraConsumidor
    val esPantallaPrincipal = itemsBarra.any { it.ruta == rutaActual }

    // Si Android cerró la app en segundo plano, al volver se pierde la sesión (Sesion vive en memoria).
    // En ese caso se vuelve al login en vez de mostrar pantallas vacías.
    LaunchedEffect(rutaActual) {
        if (!enLogin && Sesion.usuario == null) cerrarSesion(navController)
    }

    // Contador del ícono del carro: se escucha el Flow de Room del usuario que inició sesión
    val contadorViewModel: ContadorCarroViewModel = viewModel()
    val usuarioId = Sesion.usuarioId
    val unidadesCarro by remember(usuarioId) { contadorViewModel.unidades(usuarioId) }.collectAsState(initial = 0)

    Scaffold(
        // En login y registro el encabezado negro llega hasta arriba (detrás de la barra de estado)
        contentWindowInsets = if (enLogin) WindowInsets(0, 0, 0, 0) else ScaffoldDefaults.contentWindowInsets,
        topBar = {
            if (!enLogin) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LogoLimon(modifier = Modifier.width(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(tituloDe(rutaActual), style = MaterialTheme.typography.titleLarge)
                        }
                    },
                    // Encabezado negro con íconos verde lima, igual que el sitio web
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Negro,
                        titleContentColor = Blanco,
                        navigationIconContentColor = Blanco,
                        actionIconContentColor = Lima
                    ),
                    navigationIcon = {
                        // Flecha atrás solo en pantallas secundarias (detalle, formulario, etc.)
                        if (!esPantallaPrincipal) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        }
                    },
                    actions = {
                        if (!esAdmin) {
                            IconButton(onClick = { navController.navigate(Rutas.PEDIDOS) }) {
                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Mis pedidos")
                            }
                        }
                        BotonModo(modoOscuro, onCambiarModo)
                        // "Mi cuenta": ahí están cerrar sesión y eliminar la cuenta
                        IconButton(onClick = { navController.navigate(Rutas.CUENTA) { launchSingleTop = true } }) {
                            Icon(Icons.Filled.AccountCircle, contentDescription = "Mi cuenta")
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!enLogin) {
                NavigationBar(containerColor = Negro) {
                    itemsBarra.forEach { item ->
                        NavigationBarItem(
                            selected = rutaActual == item.ruta,
                            onClick = { irAPestana(navController, item.ruta) },
                            icon = {
                                // BadgedBox pone el numerito sobre el ícono del carro
                                BadgedBox(badge = {
                                    if (item.ruta == Rutas.CARRITO && unidadesCarro > 0) {
                                        Badge(containerColor = Limon, contentColor = Negro) { Text("$unidadesCarro") }
                                    }
                                }) {
                                    Icon(item.icono, contentDescription = item.titulo)
                                }
                            },
                            label = { Text(item.titulo) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Negro,
                                selectedTextColor = Lima,
                                indicatorColor = Lima,
                                unselectedIconColor = Blanco.copy(alpha = 0.75f),
                                unselectedTextColor = Blanco.copy(alpha = 0.75f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        // En pantallas grandes (tablet) el contenido se limita a 840 dp de ancho y se centra
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            NavHost(
                navController = navController,
                startDestination = Rutas.LOGIN,
                modifier = Modifier.widthIn(max = 840.dp)
            ) {
                composable(Rutas.LOGIN) {
                    LoginScreen(
                        accionTema = { BotonModo(modoOscuro, onCambiarModo) },
                        onLoginExitoso = { usuario -> irAInicio(navController, usuario) },
                        onIrARegistro = { navController.navigate(Rutas.REGISTRO) }
                    )
                }
                composable(Rutas.REGISTRO) {
                    RegistroScreen(
                        accionTema = { BotonModo(modoOscuro, onCambiarModo) },
                        onRegistroExitoso = { usuario -> irAInicio(navController, usuario) },
                        onVolver = { navController.popBackStack() }
                    )
                }

                // ---------- Consumidor ----------
                composable(Rutas.INGREDIENTES) {
                    IngredientesScreen(onBuscarRecetas = { irAPestana(navController, Rutas.RECETAS) })
                }
                composable(Rutas.RECETAS) {
                    RecetasScreen(
                        onVerReceta = { id -> navController.navigate(Rutas.detalleReceta(id)) },
                        onDeclararIngredientes = { irAPestana(navController, Rutas.INGREDIENTES) },
                        onVerTienda = { irAPestana(navController, Rutas.CATALOGO) }
                    )
                }
                composable(
                    Rutas.DETALLE_RECETA,
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { entrada ->
                    DetalleRecetaScreen(
                        recetaId = entrada.arguments?.getInt("id") ?: 0,
                        onVerCarro = { irAPestana(navController, Rutas.CARRITO) },
                        onVerTienda = { irAPestana(navController, Rutas.CATALOGO) }
                    )
                }
                composable(Rutas.CATALOGO) {
                    CatalogoScreen(onVerProducto = { id -> navController.navigate(Rutas.producto(id)) })
                }
                composable(
                    Rutas.PRODUCTO,
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { entrada ->
                    ProductoScreen(
                        productoId = entrada.arguments?.getInt("id") ?: 0,
                        onVerReceta = { id -> navController.navigate(Rutas.detalleReceta(id)) },
                        onVerCarro = { irAPestana(navController, Rutas.CARRITO) }
                    )
                }
                composable(Rutas.ESCANER) {
                    EscanerQrScreen(onCodigoValido = { ruta -> navController.navigate(ruta) })
                }
                composable(Rutas.CARRITO) {
                    CarritoScreen(
                        onPedidoConfirmado = { id -> navController.navigate(Rutas.pedidoConfirmado(id)) },
                        onBuscarRecetas = { irAPestana(navController, Rutas.RECETAS) },
                        onVerPedidos = { navController.navigate(Rutas.PEDIDOS) }
                    )
                }
                composable(
                    Rutas.PEDIDO_CONFIRMADO,
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { entrada ->
                    PedidoConfirmadoScreen(
                        pedidoId = entrada.arguments?.getInt("id") ?: 0,
                        onVerPedidos = { navController.navigate(Rutas.PEDIDOS) },
                        onSeguirExplorando = { irAPestana(navController, Rutas.INGREDIENTES) }
                    )
                }
                composable(Rutas.PEDIDOS) {
                    PedidosScreen()
                }
                composable(Rutas.CUENTA) {
                    CuentaScreen(onCerrarSesion = { cerrarSesion(navController) })
                }

                // ---------- Administrador ----------
                composable(Rutas.ADMIN_CATALOGO) {
                    AdminCatalogoScreen(
                        onNuevo = { navController.navigate(Rutas.adminProducto(0)) },
                        onEditar = { id -> navController.navigate(Rutas.adminProducto(id)) }
                    )
                }
                composable(
                    Rutas.ADMIN_PRODUCTO,
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { entrada ->
                    AdminProductoScreen(
                        productoId = entrada.arguments?.getInt("id") ?: 0,
                        onGuardado = { navController.popBackStack() }
                    )
                }
                composable(Rutas.ADMIN_METRICAS) {
                    MetricasScreen()
                }
            }
        }
    }
}

// Pantalla de inicio según el rol: el admin parte en su catálogo y el consumidor en sus ingredientes
private fun rutaInicio(): String =
    if (Sesion.usuario?.rol == Usuario.ROL_ADMIN) Rutas.ADMIN_CATALOGO else Rutas.INGREDIENTES

// Después del login. popUpTo(LOGIN) inclusive borra el login del historial: "Atrás" no vuelve al login.
private fun irAInicio(navController: NavHostController, usuario: Usuario) {
    Sesion.usuario = usuario
    navController.navigate(rutaInicio()) {
        popUpTo(Rutas.LOGIN) { inclusive = true }
    }
}

// Cambia de pestaña (barra inferior) sin apilar pantallas repetidas:
// deja en el historial solo la pantalla de inicio y la pestaña elegida.
private fun irAPestana(navController: NavHostController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(rutaInicio())
        launchSingleTop = true
    }
}

private fun cerrarSesion(navController: NavHostController) {
    Sesion.cerrar()
    navController.navigate(Rutas.LOGIN) {
        popUpTo(0) { inclusive = true }
    }
}

// Botón ☀/☾ para cambiar entre modo día y modo noche
@Composable
fun BotonModo(modoOscuro: Boolean, onCambiarModo: () -> Unit) {
    IconButton(onClick = onCambiarModo) {
        Icon(
            imageVector = if (modoOscuro) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = if (modoOscuro) "Cambiar a modo día" else "Cambiar a modo noche",
            tint = Lima
        )
    }
}
