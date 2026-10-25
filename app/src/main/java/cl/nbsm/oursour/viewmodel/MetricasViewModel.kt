package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.Metrica
import cl.nbsm.oursour.repository.MetricaRepository
import kotlinx.coroutines.launch

// UC-08: Visualizar métricas de búsqueda (solo ADMIN)
class MetricasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MetricaRepository

    var totalBusquedas by mutableStateOf(0)
    var sinResultados by mutableStateOf(0)
    var totalPedidos by mutableStateOf(0)
    var totalVentas by mutableStateOf(0)
    var ingredientes by mutableStateOf(listOf<Metrica>())
    var recetas by mutableStateOf(listOf<Metrica>())

    init {
        val db = AppDatabase.getDatabase(application)
        repository = MetricaRepository(db.metricaDao(), db.pedidoDao())
    }

    fun cargar() {
        viewModelScope.launch {
            totalBusquedas = repository.totalBusquedas()
            sinResultados = repository.busquedasSinResultados()
            totalPedidos = repository.totalPedidos()
            totalVentas = repository.totalVentas()
            ingredientes = repository.ingredientesMasBuscados()
            recetas = repository.recetasMasConsultadas()
        }
    }

    // Porcentaje de búsquedas que no encontraron ninguna receta
    val porcentajeSinResultados: Int
        get() = if (totalBusquedas == 0) 0 else sinResultados * 100 / totalBusquedas
}
