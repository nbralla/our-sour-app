package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.ProductoDao
import cl.nbsm.oursour.model.Producto
import cl.nbsm.oursour.remote.ProductoApi
import cl.nbsm.oursour.remote.RetrofitClient
import cl.nbsm.oursour.remote.dto.ProductoDto
import cl.nbsm.oursour.remote.dto.ProductoRequest
import java.io.IOException
import retrofit2.HttpException

// Patrón de toda la app: se pide el dato al backend y se guarda una copia en Room.
// Si no hay conexión (IOException), se muestra la última copia guardada en el teléfono.
class ProductoRepository(
    private val productoDao: ProductoDao,
    private val api: ProductoApi = RetrofitClient.productoApi
) {

    // Catálogo del consumidor (solo activos)
    suspend fun obtenerActivos(): List<Producto> = try {
        val activos = api.listar().content.map { it.aModelo() }
        productoDao.reemplazarActivos(activos)
        activos
    } catch (e: IOException) {
        productoDao.obtenerActivos()
    }

    // Catálogo del admin (incluye los dados de baja)
    suspend fun obtenerTodos(): List<Producto> = try {
        val todos = api.listar(incluirInactivos = true).content.map { it.aModelo() }
        productoDao.guardarTodos(todos)
        todos.sortedBy { it.nombre }
    } catch (e: IOException) {
        productoDao.obtenerTodos()
    }

    // null si el producto no existe (por ejemplo, un QR con un id que no está en el catálogo)
    suspend fun obtenerPorId(id: Int): Producto? = try {
        api.obtener(id).aModelo().also { productoDao.guardar(it) }
    } catch (e: IOException) {
        productoDao.obtenerPorId(id)
    } catch (e: HttpException) {
        if (e.code() == 404) null else throw e
    }

    // UC-07: si el producto tiene id 0 es nuevo (POST); si no, se edita (PUT)
    suspend fun guardar(producto: Producto) {
        val guardado = if (producto.id == 0) api.crear(producto.aRequest())
        else api.actualizar(producto.id, producto.aRequest())
        productoDao.guardar(guardado.aModelo())
    }

    // UC-07: baja lógica (activo = false) o reactivar
    suspend fun cambiarActivo(producto: Producto, activo: Boolean) {
        guardar(producto.copy(activo = activo))
    }

    private fun ProductoDto.aModelo() =
        Producto(id, nombreComercial, descripcion, precioUnitario, stockSimulado, activo)

    private fun Producto.aRequest() = ProductoRequest(nombre, descripcion, precio, stock, activo)
}
