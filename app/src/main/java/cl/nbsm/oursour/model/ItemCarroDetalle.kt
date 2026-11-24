package cl.nbsm.oursour.model

// Una línea del carro tal como la devuelve el backend (cart-service), con nombre, precio y stock.
data class ItemCarroDetalle(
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
