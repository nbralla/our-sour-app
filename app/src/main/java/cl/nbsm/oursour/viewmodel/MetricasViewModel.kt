package cl.nbsm.oursour.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.model.Metrica
import cl.nbsm.oursour.remote.mensajeDeError
import cl.nbsm.oursour.repository.MetricaRepository
import kotlinx.coroutines.launch

// UC-08: Visualizar métricas de búsqueda (solo ADMIN).
// ViewModel simple (no AndroidViewModel): todo viene del backend, no usa la base local.
class MetricasViewModel : ViewModel() {

    private val repository = MetricaRepository()

    var totalBusquedas by mutableStateOf(0)
    var sinResultados by mutableStateOf(0)
    var totalPedidos by mutableStateOf(0)
    var totalVentas by mutableStateOf(0)
    var ingredientes by mutableStateOf(listOf<Metrica>())
    var recetas by mutableStateOf(listOf<Metrica>())
    var error by mutableStateOf<String?>(null)

    fun cargar() {
        viewModelScope.launch {
            error = null
            try {
                val resumen = repository.obtenerResumen()
                totalBusquedas = resumen.totalBusquedas
                sinResultados = resumen.sinResultados
                totalPedidos = resumen.totalPedidos
                totalVentas = resumen.totalVentas
                ingredientes = resumen.ingredientes
                recetas = resumen.recetas
            } catch (e: Exception) {
                error = mensajeDeError(e)
            }
        }
    }

    // Porcentaje de búsquedas que no encontraron ninguna receta
    val porcentajeSinResultados: Int
        get() = if (totalBusquedas == 0) 0 else sinResultados * 100 / totalBusquedas
}
