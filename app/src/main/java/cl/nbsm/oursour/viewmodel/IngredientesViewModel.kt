package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.Ingrediente
import cl.nbsm.oursour.remote.mensajeDeError
import cl.nbsm.oursour.repository.RecetaRepository
import cl.nbsm.oursour.repository.Sesion
import kotlinx.coroutines.launch

// UC-01: Declarar ingredientes disponibles
class IngredientesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecetaRepository(AppDatabase.getDatabase(application).ingredienteDao())

    var ingredientes by mutableStateOf(listOf<Ingrediente>())
    var seleccionados by mutableStateOf(setOf<Int>())
    var busqueda by mutableStateOf("")
    var error by mutableStateOf<String?>(null)

    // Categorías en el orden en que vienen los ingredientes
    val categorias: List<String> get() = ingredientes.map { it.categoria }.distinct()

    init {
        cargar()
    }

    // Trae el catálogo de ingredientes del backend y precarga lo que el usuario ya había
    // declarado en su teléfono (flujo alternativo de UC-01)
    fun cargar() {
        viewModelScope.launch {
            error = null
            try {
                ingredientes = repository.obtenerIngredientes()
                seleccionados = repository.obtenerDeclarados(Sesion.usuarioId)
            } catch (e: Exception) {
                error = mensajeDeError(e)
            }
        }
    }

    // Ingredientes de una categoría que calzan con el texto buscado
    fun ingredientesDe(categoria: String): List<Ingrediente> =
        ingredientes.filter { it.categoria == categoria && it.nombre.contains(busqueda.trim(), ignoreCase = true) }

    fun cambiarBusqueda(texto: String) {
        busqueda = texto
    }

    // Marca o desmarca un ingrediente
    fun alternar(id: Int) {
        seleccionados = if (id in seleccionados) seleccionados - id else seleccionados + id
    }

    fun limpiar() {
        seleccionados = emptySet()
    }

    // Guarda la selección en Room y avisa a la vista para que navegue a las recetas (UC-02)
    fun guardarYBuscar(onGuardado: () -> Unit) {
        viewModelScope.launch {
            repository.guardarDeclarados(Sesion.usuarioId, seleccionados)
            onGuardado()
        }
    }
}
