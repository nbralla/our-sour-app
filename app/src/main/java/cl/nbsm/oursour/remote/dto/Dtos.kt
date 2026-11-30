package cl.nbsm.oursour.remote.dto

// DTO = "objeto de transferencia": la forma exacta del JSON que viaja entre la app y el backend.
// Gson llena cada propiedad con el campo del mismo nombre. Los repositorios los convierten
// a las clases de "model", así las pantallas no dependen de cómo responde el servidor.

// Respuestas paginadas del backend (catálogo, pedidos, recetas)
data class Pagina<T>(val content: List<T>, val totalElements: Long)

// ---- auth-service ----
data class LoginRequest(val correo: String, val contrasena: String)

data class RegistroRequest(val nombre: String, val correo: String, val contrasena: String, val confirmacion: String)

data class UsuarioDto(val id: Int, val nombre: String, val correo: String, val rol: String)

data class TokenResponse(val token: String, val usuario: UsuarioDto)

// ---- user-service ----
data class DireccionRequest(val calle: String, val numero: String, val comuna: String, val region: String)

data class DireccionDto(val id: Int, val calle: String, val numero: String, val comuna: String, val region: String, val resumen: String)

// ---- recipe-service ----
data class IngredienteDto(val id: Int, val nombre: String, val idCategoria: Int, val categoria: String)

data class MatchRequest(val ingredientIds: Set<Int>)

data class FaltanteDto(val idIngrediente: Int, val nombre: String, val idProducto: Int?)

data class RecetaCompatibleDto(
    val idReceta: Int,
    val titulo: String,
    val descripcion: String,
    val tipo: String,          // "COCTEL" o "MOCKTAIL"
    val idProducto: Int,
    val totalIngredientes: Int,
    val ingredientesDisponibles: Int,
    val faltantes: List<FaltanteDto>
)

data class RecetaResumenDto(val id: Int, val titulo: String, val descripcion: String, val tipo: String, val idProducto: Int)

data class IngredienteDetalleDto(
    val idIngrediente: Int,
    val nombre: String,
    val cantidad: Double,
    val unidadMedida: String,
    val disponible: Boolean
)

data class PasoDto(val numero: Int, val descripcion: String)

data class RecetaDetalleDto(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val tipo: String,
    val idProducto: Int,
    val ingredientes: List<IngredienteDetalleDto>,
    val pasos: List<PasoDto>,
    val faltantes: List<FaltanteDto>
)

// ---- product-service ----
data class ProductoDto(
    val id: Int,
    val nombreComercial: String,
    val descripcion: String,
    val precioUnitario: Int,
    val stockSimulado: Int,
    val activo: Boolean
)

data class ProductoRequest(
    val nombreComercial: String,
    val descripcion: String,
    val precioUnitario: Int,
    val stockSimulado: Int,
    val activo: Boolean
)

// ---- cart-service ----
data class AgregarItemRequest(val idProducto: Int, val cantidad: Int)

data class CambiarCantidadRequest(val cantidad: Int)

data class ItemCarroDto(
    val idProducto: Int,
    val nombre: String,
    val precioUnitario: Int,
    val cantidad: Int,
    val disponible: Boolean,
    val stockDisponible: Int
)

data class CarroDto(val items: List<ItemCarroDto>, val totalUnidades: Int)

// ---- order-service ----
data class CheckoutRequest(val idDireccion: Int)

data class LineaPedidoDto(val idProducto: Int, val cantidad: Int, val precioUnitario: Int)

data class PedidoDto(
    val id: Int,
    val direccion: String,
    val fechaPedido: String,   // texto ISO-8601, por ejemplo "2026-11-24T18:30:05.123"
    val costoDespacho: Int,
    val total: Int,
    val estado: String,        // "EN_PREPARACION", "DESPACHADO"...
    val items: List<LineaPedidoDto>
)

data class PedidoResumenDto(val id: Int)

// ---- métricas (UC-08) ----
data class IngredienteBuscadoDto(val idIngrediente: Int, val busquedas: Int)

data class RecetaConsultadaDto(val idReceta: Int, val consultas: Int)

data class ResumenBusquedasDto(
    val totalBusquedas: Int,
    val busquedasSinResultados: Int,
    val ingredientesMasBuscados: List<IngredienteBuscadoDto>,
    val recetasMasConsultadas: List<RecetaConsultadaDto>
)

data class ResumenVentasDto(val totalPedidos: Int, val totalVentas: Int)
