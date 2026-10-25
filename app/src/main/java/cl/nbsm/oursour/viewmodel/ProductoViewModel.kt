package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.database.DatosIniciales
import cl.nbsm.oursour.model.Producto
import cl.nbsm.oursour.model.Receta
import cl.nbsm.oursour.repository.CarritoRepository
import cl.nbsm.oursour.repository.ProductoRepository
import cl.nbsm.oursour.repository.Sesion
import kotlinx.coroutines.launch

// Catálogo para el consumidor y detalle de un producto (se llega desde el catálogo o al escanear un QR)
class ProductoViewModel(application: Application) : AndroidViewModel(application) {

    private val productoRepository: ProductoRepository
    private val carritoRepository: CarritoRepository

    var productos by mutableStateOf(listOf<Producto>())
    var producto by mutableStateOf<Producto?>(null)
    var mensaje by mutableStateOf<String?>(null)
    var cantidadEnCarro by mutableStateOf(0)

    init {
        val db = AppDatabase.getDatabase(application)
        productoRepository = ProductoRepository(db.productoDao())
        carritoRepository = CarritoRepository(db.carritoDao(), db.productoDao())
    }

    fun cargarCatalogo() {
        viewModelScope.launch {
            productos = productoRepository.obtenerActivos()
        }
    }

    fun cargarProducto(id: Int) {
        viewModelScope.launch {
            producto = productoRepository.obtenerPorId(id)
            cantidadEnCarro = carritoRepository.cantidadDe(Sesion.usuarioId, id)
        }
    }

    // Recetas que usan este producto (para inspirar al usuario)
    fun recetasCon(productoId: Int): List<Receta> = DatosIniciales.recetas.filter { it.productoId == productoId }

    fun agregarAlCarro(productoId: Int) {
        viewModelScope.launch {
            mensaje = carritoRepository.agregar(Sesion.usuarioId, productoId) // null si salió bien
            cantidadEnCarro = carritoRepository.cantidadDe(Sesion.usuarioId, productoId)
        }
    }

    fun quitarDelCarro(productoId: Int) {
        viewModelScope.launch {
            carritoRepository.quitarUno(Sesion.usuarioId, productoId)
            cantidadEnCarro = carritoRepository.cantidadDe(Sesion.usuarioId, productoId)
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}
