package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.Ingrediente
import cl.nbsm.oursour.model.Producto
import cl.nbsm.oursour.model.RecetaCompatible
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
    var declarados by mutableStateOf(setOf<Int>())
    var mensaje by mutableStateOf<String?>(null)
    var cantidadEnCarro by mutableStateOf(0) // unidades del producto asociado que ya están en el carro

    init {
        val db = AppDatabase.getDatabase(application)
        recetaRepository = RecetaRepository(db.ingredienteDao(), db.metricaDao())
        productoRepository = ProductoRepository(db.productoDao())
        carritoRepository = CarritoRepository(db.carritoDao(), db.productoDao())
    }

    fun cargar(recetaId: Int) {
        val receta = recetaRepository.obtenerReceta(recetaId) ?: return
        viewModelScope.launch {
            declarados = recetaRepository.obtenerDeclarados(Sesion.usuarioId)
            detalle = recetaRepository.evaluar(receta, declarados)
            producto = productoRepository.obtenerPorId(receta.productoId)
            cantidadEnCarro = carritoRepository.cantidadDe(Sesion.usuarioId, receta.productoId)
            recetaRepository.registrarConsulta(recetaId) // para las métricas (UC-08)
        }
    }

    fun ingrediente(id: Int): Ingrediente? = recetaRepository.obtenerIngrediente(id)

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
            carritoRepository.quitarUno(Sesion.usuarioId, actual.id)
            cantidadEnCarro = carritoRepository.cantidadDe(Sesion.usuarioId, actual.id)
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}
