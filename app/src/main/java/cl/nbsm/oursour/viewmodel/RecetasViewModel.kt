package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.RecetaCompatible
import cl.nbsm.oursour.remote.mensajeDeError
import cl.nbsm.oursour.repository.RecetaRepository
import cl.nbsm.oursour.repository.Sesion
import kotlinx.coroutines.launch

// UC-02: Buscar recetas compatibles (incluye UC-01: usa los ingredientes declarados)
class RecetasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecetaRepository(AppDatabase.getDatabase(application).ingredienteDao())

    var resultados by mutableStateOf(listOf<RecetaCompatible>())
    var cantidadDeclarados by mutableStateOf(0)
    var cargando by mutableStateOf(true)
    var soloCompletas by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    fun buscar() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                val declarados = repository.obtenerDeclarados(Sesion.usuarioId)
                cantidadDeclarados = declarados.size
                // Precondición de UC-02: al menos un ingrediente declarado
                resultados = if (declarados.isEmpty()) emptyList() else repository.buscarCompatibles(declarados)
            } catch (e: Exception) {
                error = mensajeDeError(e)
            } finally {
                cargando = false
            }
        }
    }

    fun cambiarSoloCompletas(valor: Boolean) {
        soloCompletas = valor
    }

    // Lista que se muestra según el filtro
    val visibles: List<RecetaCompatible>
        get() = if (soloCompletas) resultados.filter { it.completa } else resultados
}
