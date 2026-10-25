package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.ProductoDao
import cl.nbsm.oursour.database.DatosIniciales
import cl.nbsm.oursour.model.Producto

class ProductoRepository(private val productoDao: ProductoDao) {

    // Inserta el catálogo inicial la primera vez que se abre la app
    suspend fun asegurarCatalogo() {
        if (productoDao.contar() == 0) {
            productoDao.insertarTodos(DatosIniciales.productos)
        }
    }

    suspend fun obtenerActivos(): List<Producto> = productoDao.obtenerActivos()

    suspend fun obtenerTodos(): List<Producto> = productoDao.obtenerTodos()

    suspend fun obtenerPorId(id: Int): Producto? = productoDao.obtenerPorId(id)

    // UC-07: si el producto tiene id 0 es nuevo (insert); si no, se edita (update)
    suspend fun guardar(producto: Producto) {
        if (producto.id == 0) productoDao.insertar(producto) else productoDao.actualizar(producto)
    }

    // UC-07: baja lógica (o reactivar)
    suspend fun cambiarActivo(producto: Producto, activo: Boolean) {
        productoDao.actualizar(producto.copy(activo = activo))
    }
}
