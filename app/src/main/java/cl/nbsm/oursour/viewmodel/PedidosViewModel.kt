package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.DetallePedido
import cl.nbsm.oursour.model.Pedido
import cl.nbsm.oursour.remote.mensajeDeError
import cl.nbsm.oursour.repository.PedidoRepository
import cl.nbsm.oursour.repository.Sesion
import kotlinx.coroutines.launch

// UC-06 (seguimiento): historial de pedidos del usuario con su estado
class PedidosViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PedidoRepository

    var pedidos by mutableStateOf(listOf<Pedido>())
    var detalles by mutableStateOf(mapOf<Int, List<DetallePedido>>()) // pedidoId -> productos
    var error by mutableStateOf<String?>(null)

    init {
        val db = AppDatabase.getDatabase(application)
        repository = PedidoRepository(db.pedidoDao(), db.carritoDao())
    }

    fun cargar() {
        viewModelScope.launch {
            error = null
            try {
                val lista = repository.obtenerPedidos(Sesion.usuarioId)
                detalles = lista.associate { it.id to repository.obtenerDetalles(it.id) }
                pedidos = lista
            } catch (e: Exception) {
                error = mensajeDeError(e)
            }
        }
    }
}
