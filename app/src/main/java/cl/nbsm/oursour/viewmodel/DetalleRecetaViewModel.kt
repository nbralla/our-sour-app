package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.Producto
import cl.nbsm.oursour.model.RecetaCompatible
import cl.nbsm.oursour.remote.mensajeDeError
import cl.nbsm.oursour.repository.CarritoRepository
import cl.nbsm.oursour.repository.ProductoRepository
import cl.nbsm.oursour.repository.RecetaRepository
import cl.nbsm.oursour.repository.Sesion
import kotlinx.coroutines.launch

// UC-03: Ver detalle de receta  +  UC-04: Agregar producto al carro («extend» de UC-03)
class DetalleRecetaViewModel(application: Application) : AndroidViewModel(application) {

    private val recetaRepository: RecetaRepository
    private val productoRepository: ProductoRepository
    private val carritoRepository: CarritoRepository

    var detalle by mutableStateOf<RecetaCompatible?>(null)
    var producto by mutableStateOf<Producto?>(null)
    var mensaje by mutableStateOf<String?>(null)
    var error by mutableStateOf<String?>(null)
    var cantidadEnCarro by mutableStateOf(0) // unidades del producto asociado que ya están en el carro

    init {
        val db = AppDatabase.getDatabase(application)
        recetaRepository = RecetaRepository(db.ingredienteDao())
        productoRepository = ProductoRepository(db.productoDao())
        carritoRepository = CarritoRepository(db.carritoDao())
    }

    fun cargar(recetaId: Int) {
        viewModelScope.launch {
            error = null
            try {
                val declarados = recetaRepository.obtenerDeclarados(Sesion.usuarioId)
                val resultado = recetaRepository.obtenerDetalle(recetaId, declarados)
                producto = productoRepository.obtenerPorId(resultado.receta.productoId)
                cantidadEnCarro = carritoRepository.cantidadDe(Sesion.usuarioId, resultado.receta.productoId)
                detalle = resultado
            } catch (e: Exception) {
                error = mensajeDeError(e)
            }
        }
    }

    // UC-04: agrega una unidad del producto Our Sour asociado a la receta
    fun agregarAlCarro() {
        val actual = producto ?: return
        viewModelScope.launch {
            mensaje = carritoRepository.agregar(Sesion.usuarioId, actual.id) // null si salió bien
            cantidadEnCarro = carritoRepository.cantidadDe(Sesion.usuarioId, actual.id)
        }
    }

    // Botón "−" del contador: quita una unidad
    fun quitarDelCarro() {
        val actual = producto ?: return
        viewModelScope.launch {
            mensaje = carritoRepository.quitarUno(Sesion.usuarioId, actual.id)
            cantidadEnCarro = carritoRepository.cantidadDe(Sesion.usuarioId, actual.id)
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}
