package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.CarritoDao
import cl.nbsm.oursour.dao.ProductoDao
import cl.nbsm.oursour.model.ItemCarro
import cl.nbsm.oursour.model.ItemCarroDetalle
import kotlinx.coroutines.flow.Flow

class CarritoRepository(
    private val carritoDao: CarritoDao,
    private val productoDao: ProductoDao
) {

    suspend fun obtenerItems(usuarioId: Int): List<ItemCarroDetalle> = carritoDao.obtenerDetalle(usuarioId)

    suspend fun contarUnidades(usuarioId: Int): Int = carritoDao.contarUnidades(usuarioId)

    fun observarUnidades(usuarioId: Int): Flow<Int> = carritoDao.observarUnidades(usuarioId)

    // Cuántas unidades de un producto hay en el carro (0 si no está)
    suspend fun cantidadDe(usuarioId: Int, productoId: Int): Int =
        carritoDao.buscarItem(usuarioId, productoId)?.cantidad ?: 0

    // Resta una unidad; si queda en 0 el producto sale del carro
    suspend fun quitarUno(usuarioId: Int, productoId: Int) {
        val item = carritoDao.buscarItem(usuarioId, productoId) ?: return
        if (item.cantidad <= 1) carritoDao.eliminar(item.id) else carritoDao.actualizar(item.copy(cantidad = item.cantidad - 1))
    }

    // UC-04: agrega el producto validando el stock simulado.
    // Devuelve null si salió bien, o un mensaje de error para mostrar en pantalla.
    suspend fun agregar(usuarioId: Int, productoId: Int, cantidad: Int = 1): String? {
        val producto = productoDao.obtenerPorId(productoId)
        if (producto == null || !producto.activo) return "El producto no está disponible"

        val existente = carritoDao.buscarItem(usuarioId, productoId)
        val nuevaCantidad = (existente?.cantidad ?: 0) + cantidad
        if (nuevaCantidad > producto.stock) return "Stock insuficiente (disponible: ${producto.stock})"

        if (existente == null) {
            carritoDao.insertar(ItemCarro(usuarioId = usuarioId, productoId = productoId, cantidad = cantidad))
        } else {
            carritoDao.actualizar(existente.copy(cantidad = nuevaCantidad))
        }
        return null
    }

    // UC-05: cambia la cantidad; si llega a 0 elimina el producto del carro
    suspend fun cambiarCantidad(usuarioId: Int, item: ItemCarroDetalle, nuevaCantidad: Int): String? {
        if (nuevaCantidad <= 0) {
            carritoDao.eliminar(item.itemId)
            return null
        }
        if (nuevaCantidad > item.stock) return "Stock insuficiente (disponible: ${item.stock})"
        carritoDao.actualizar(ItemCarro(item.itemId, usuarioId, item.productoId, nuevaCantidad))
        return null
    }

    suspend fun eliminar(itemId: Int) = carritoDao.eliminar(itemId)

    suspend fun vaciar(usuarioId: Int) = carritoDao.vaciar(usuarioId)
}
