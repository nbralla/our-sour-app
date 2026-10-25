package cl.nbsm.oursour.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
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
import cl.nbsm.oursour.ui.theme.Negro

// Un botón de la barra inferior
private data class ItemBarra(val ruta: String, val titulo: String, val icono: ImageVector)

private val barraConsumidor = listOf(
    ItemBarra(Rutas.INGREDIENTES, "Inicio", Icons.Filled.Home),
    ItemBarra(Rutas.RECETAS, "Recetas", Icons.AutoMirrored.Filled.List),
    ItemBarra(Rutas.ESCANER, "Escanear", Icons.Filled.Search),
    ItemBarra(Rutas.CATALOGO, "Tienda", Icons.Filled.Star),
    ItemBarra(Rutas.CARRITO, "Carro", Icons.Filled.ShoppingCart)
)

private val barraAdmin = listOf(
    ItemBarra(Rutas.ADMIN_CATALOGO, "Catálogo", Icons.AutoMirrored.Filled.List),
    ItemBarra(Rutas.ADMIN_METRICAS, "Métricas", Icons.Filled.Info)
)

// Título de la barra superior según la pantalla actual
private fun tituloDe(ruta: String?): String = when (ruta) {
    Rutas.INGREDIENTES -> "Mis ingredientes"
    Rutas.RECETAS -> "Recetas para ti"
    Rutas.DETALLE_RECETA -> "Receta"
    Rutas.CATALOGO -> "Tienda Our Sour"
    Rutas.PRODUCTO -> "Producto"
    Rutas.ESCANER -> "Escanear QR"
    Rutas.CARRITO -> "Mi carro"
    Rutas.PEDIDO_CONFIRMADO -> "Pedido generado"
    Rutas.PEDIDOS -> "Mis pedidos"
    Rutas.ADMIN_CATALOGO -> "Catálogo de productos"
    Rutas.ADMIN_PRODUCTO -> "Producto"
    Rutas.ADMIN_METRICAS -> "Métricas de búsqueda"
    else -> "Our Sour"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    val enLogin = rutaActual == Rutas.LOGIN || rutaActual == Rutas.REGISTRO || rutaActual == null
    val esAdmin = Sesion.usuario?.rol == Usuario.ROL_ADMIN
    val itemsBarra = if (esAdmin) barraAdmin else barraConsumidor
    val esPantallaPrincipal = itemsBarra.any { it.ruta == rutaActual }

    Scaffold(
        // En login y registro el encabezado negro llega hasta arriba (detrás de la barra de estado)
        contentWindowInsets = if (enLogin) WindowInsets(0, 0, 0, 0) else ScaffoldDefaults.contentWindowInsets,
        topBar = {
            if (!enLogin) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LogoLimon(modifier = Modifier.width(34.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(tituloDe(rutaActual))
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
                                Icon(Icons.Filled.DateRange, contentDescription = "Mis pedidos")
                            }
                        }
                        IconButton(onClick = { cerrarSesion(navController) }) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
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
                            icon = { Icon(item.icono, contentDescription = item.titulo) },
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
                        onLoginExitoso = { usuario -> irAInicio(navController, usuario) },
                        onIrARegistro = { navController.navigate(Rutas.REGISTRO) }
                    )
                }
                composable(Rutas.REGISTRO) {
                    RegistroScreen(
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
