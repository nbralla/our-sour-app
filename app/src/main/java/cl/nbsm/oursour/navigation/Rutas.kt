package cl.nbsm.oursour.navigation

// Nombres de las rutas de navegación. Las que tienen {id} reciben un parámetro.
object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"

    // Consumidor
    const val INGREDIENTES = "ingredientes"             // UC-01
    const val RECETAS = "recetas"                       // UC-02
    const val DETALLE_RECETA = "detalle_receta/{id}"    // UC-03 y UC-04
    const val CATALOGO = "catalogo"
    const val PRODUCTO = "producto/{id}"
    const val ESCANER = "escaner"                       // lector QR
    const val CARRITO = "carrito"                       // UC-05
    const val PEDIDO_CONFIRMADO = "pedido_confirmado/{id}" // UC-06
    const val PEDIDOS = "pedidos"                       // UC-06 (seguimiento)
    const val CUENTA = "cuenta"                         // Mi cuenta (datos personales)

    // Administrador
    const val ADMIN_CATALOGO = "admin_catalogo"         // UC-07
    const val ADMIN_PRODUCTO = "admin_producto/{id}"    // UC-07 (0 = nuevo)
    const val ADMIN_METRICAS = "admin_metricas"         // UC-08

    // Funciones para armar la ruta con el id real, por ejemplo detalleReceta(1) = "detalle_receta/1"
    fun detalleReceta(id: Int) = "detalle_receta/$id"
    fun producto(id: Int) = "producto/$id"
    fun pedidoConfirmado(id: Int) = "pedido_confirmado/$id"
    fun adminProducto(id: Int) = "admin_producto/$id"
}
