package cl.nbsm.oursour.model

// Fila del carro unida con los datos del producto (resultado de un JOIN en CarritoDao).
// Room llena cada propiedad con la columna del mismo nombre de la consulta.
data class ItemCarroDetalle(
    val itemId: Int,
    val productoId: Int,
    val nombre: String,
    val precio: Int,
    val stock: Int,
    val activo: Boolean,
    val cantidad: Int
) {
    val subtotal: Int get() = precio * cantidad

    // Se puede comprar si el admin no lo dio de baja y alcanza el stock
    val disponible: Boolean get() = activo && cantidad <= stock
}
