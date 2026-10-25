package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.ItemCarroDetalle
import cl.nbsm.oursour.repository.CalculoDespacho
import cl.nbsm.oursour.repository.CarritoRepository
import cl.nbsm.oursour.repository.PedidoRepository
import cl.nbsm.oursour.repository.Sesion
import kotlinx.coroutines.launch

// UC-05: Gestionar carrito de compras  +  UC-06: Simular pedido de compra
class CarritoViewModel(application: Application) : AndroidViewModel(application) {

    private val carritoRepository: CarritoRepository
    private val pedidoRepository: PedidoRepository

    var items by mutableStateOf(listOf<ItemCarroDetalle>())
    var direccion by mutableStateOf("")
    var mostrarConfirmacion by mutableStateOf(false)
    var mensaje by mutableStateOf<String?>(null)

    // Se recalculan solos cada vez que cambia "items" (UC-05, paso 4)
    val subtotal: Int get() = items.sumOf { it.subtotal }
    val despacho: Int get() = CalculoDespacho.costo(subtotal)
    val total: Int get() = subtotal + despacho
    val hayNoDisponibles: Boolean get() = items.any { !it.disponible }

    init {
        val db = AppDatabase.getDatabase(application)
        carritoRepository = CarritoRepository(db.carritoDao(), db.productoDao())
        pedidoRepository = PedidoRepository(db.pedidoDao(), db.carritoDao(), db.productoDao())
    }

    fun cargar() {
        viewModelScope.launch {
            items = carritoRepository.obtenerItems(Sesion.usuarioId)
        }
    }

    fun sumar(item: ItemCarroDetalle) = cambiarCantidad(item, item.cantidad + 1)

    fun restar(item: ItemCarroDetalle) = cambiarCantidad(item, item.cantidad - 1)

    private fun cambiarCantidad(item: ItemCarroDetalle, nuevaCantidad: Int) {
        viewModelScope.launch {
            mensaje = carritoRepository.cambiarCantidad(Sesion.usuarioId, item, nuevaCantidad)
            items = carritoRepository.obtenerItems(Sesion.usuarioId)
        }
    }

    fun eliminar(item: ItemCarroDetalle) {
        viewModelScope.launch {
            carritoRepository.eliminar(item.itemId)
            items = carritoRepository.obtenerItems(Sesion.usuarioId)
        }
    }

    fun cambiarDireccion(valor: String) {
        direccion = valor
    }

    fun abrirConfirmacion() {
        mostrarConfirmacion = true
    }

    fun cerrarConfirmacion() {
        mostrarConfirmacion = false
    }

    // UC-06: confirma el pedido. Si sale bien, llama a onExito con el número de pedido.
    fun confirmarPedido(onExito: (Int) -> Unit) {
        if (direccion.isBlank()) {
            mensaje = "Ingresa una dirección de despacho"
            return
        }
        viewModelScope.launch {
            try {
                val pedidoId = pedidoRepository.confirmarPedido(Sesion.usuarioId, direccion)
                mostrarConfirmacion = false
                direccion = ""
                items = emptyList()
                onExito(pedidoId)
            } catch (e: IllegalArgumentException) {
                // Flujo alternativo: se informa el error y el carro se conserva
                mensaje = e.message
            }
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}
