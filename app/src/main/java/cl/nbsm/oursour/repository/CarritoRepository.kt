package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.CarritoDao
import cl.nbsm.oursour.model.ItemCarro
import cl.nbsm.oursour.model.ItemCarroDetalle
import cl.nbsm.oursour.remote.CarritoApi
import cl.nbsm.oursour.remote.RetrofitClient
import cl.nbsm.oursour.remote.dto.AgregarItemRequest
import cl.nbsm.oursour.remote.dto.CambiarCantidadRequest
import cl.nbsm.oursour.remote.dto.CarroDto
import cl.nbsm.oursour.remote.mensajeDeError
import kotlinx.coroutines.flow.Flow

// El carro vive en el backend (cart-service), que valida stock y productos activos.
// Después de cada llamada se copia en Room: de ahí sale el contador del ícono del carro.
class CarritoRepository(
    private val carritoDao: CarritoDao,
    private val api: CarritoApi = RetrofitClient.carritoApi
) {

    suspend fun obtenerItems(usuarioId: Int): List<ItemCarroDetalle> {
        val carro = api.obtener()
        guardarCopia(usuarioId, carro)
        return carro.items.map {
            ItemCarroDetalle(it.idProducto, it.nombre, it.precioUnitario, it.stockDisponible, it.disponible, it.cantidad)
        }
    }

    fun observarUnidades(usuarioId: Int): Flow<Int> = carritoDao.observarUnidades(usuarioId)

    // Cuántas unidades de un producto hay en el carro (0 si no está), según la copia local
    suspend fun cantidadDe(usuarioId: Int, productoId: Int): Int =
        carritoDao.buscarItem(usuarioId, productoId)?.cantidad ?: 0

    // Las operaciones devuelven null si salieron bien, o el mensaje de error para la pantalla
    // (por ejemplo "Stock insuficiente", que valida el backend).

    // UC-04: agrega unidades del producto
    suspend fun agregar(usuarioId: Int, productoId: Int, cantidad: Int = 1): String? =
        ejecutar(usuarioId) { api.agregar(AgregarItemRequest(productoId, cantidad)) }

    // Resta una unidad; si queda en 0 el producto sale del carro
    suspend fun quitarUno(usuarioId: Int, productoId: Int): String? =
        cambiarCantidad(usuarioId, productoId, cantidadDe(usuarioId, productoId) - 1)

    // UC-05: cambia la cantidad; si llega a 0 elimina el producto del carro
    suspend fun cambiarCantidad(usuarioId: Int, productoId: Int, nuevaCantidad: Int): String? =
        ejecutar(usuarioId) {
            if (nuevaCantidad <= 0) api.eliminar(productoId)
            else api.cambiarCantidad(productoId, CambiarCantidadRequest(nuevaCantidad))
        }

    suspend fun eliminar(usuarioId: Int, productoId: Int): String? =
        ejecutar(usuarioId) { api.eliminar(productoId) }

    // Trae el carro del backend y lo copia en Room (al iniciar sesión, para el contador)
    suspend fun sincronizar(usuarioId: Int) {
        guardarCopia(usuarioId, api.obtener())
    }

    suspend fun vaciarCopia(usuarioId: Int) = carritoDao.vaciar(usuarioId)

    private suspend fun ejecutar(usuarioId: Int, llamada: suspend () -> CarroDto): String? = try {
        guardarCopia(usuarioId, llamada())
        null
    } catch (e: Exception) {
        mensajeDeError(e)
    }

    private suspend fun guardarCopia(usuarioId: Int, carro: CarroDto) {
        carritoDao.reemplazar(usuarioId, carro.items.map { ItemCarro(usuarioId = usuarioId, productoId = it.idProducto, cantidad = it.cantidad) })
    }
}
