package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.CarritoDao
import cl.nbsm.oursour.dao.PedidoDao
import cl.nbsm.oursour.dao.ProductoDao
import cl.nbsm.oursour.model.DetallePedido
import cl.nbsm.oursour.model.Pedido

class PedidoRepository(
    private val pedidoDao: PedidoDao,
    private val carritoDao: CarritoDao,
    private val productoDao: ProductoDao
) {

    // UC-06: genera el pedido simulado con el contenido del carro.
    // Valida stock, guarda pedido + detalles, descuenta stock y vacía el carro.
    // Devuelve el id del pedido creado. Si algo no cumple, lanza una excepción con el motivo.
    suspend fun confirmarPedido(usuarioId: Int, direccion: String): Int {
        val items = carritoDao.obtenerDetalle(usuarioId)
        require(items.isNotEmpty()) { "El carro está vacío" }
        items.forEach { item ->
            require(item.activo) { "${item.nombre} ya no está disponible; quítalo del carro" }
            require(item.cantidad <= item.stock) { "Stock insuficiente de ${item.nombre}" }
        }

        val subtotal = items.sumOf { it.subtotal }
        val despacho = CalculoDespacho.costo(subtotal)
        val pedidoId = pedidoDao.insertarPedido(
            Pedido(
                usuarioId = usuarioId, fecha = System.currentTimeMillis(), direccion = direccion.trim(),
                costoDespacho = despacho, total = subtotal + despacho
            )
        ).toInt()

        pedidoDao.insertarDetalles(items.map {
            DetallePedido(
                pedidoId = pedidoId, productoId = it.productoId, nombreProducto = it.nombre,
                cantidad = it.cantidad, precioUnitario = it.precio
            )
        })
        items.forEach { productoDao.descontarStock(it.productoId, it.cantidad) }
        carritoDao.vaciar(usuarioId)
        return pedidoId
    }

    suspend fun obtenerPedidos(usuarioId: Int): List<Pedido> = pedidoDao.obtenerPorUsuario(usuarioId)

    suspend fun obtenerDetalles(pedidoId: Int): List<DetallePedido> = pedidoDao.obtenerDetalles(pedidoId)
}
