package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.Direccion
import cl.nbsm.oursour.model.ItemCarroDetalle
import cl.nbsm.oursour.remote.mensajeDeError
import cl.nbsm.oursour.repository.CalculoDespacho
import cl.nbsm.oursour.repository.CarritoRepository
import cl.nbsm.oursour.repository.PedidoRepository
import cl.nbsm.oursour.repository.Sesion
import java.util.UUID
import kotlinx.coroutines.launch

// UC-05: Gestionar carrito de compras  +  UC-06: Simular pedido de compra
class CarritoViewModel(application: Application) : AndroidViewModel(application) {

    private val carritoRepository: CarritoRepository
    private val pedidoRepository: PedidoRepository

    var items by mutableStateOf(listOf<ItemCarroDetalle>())
    var cargando by mutableStateOf(true)
    var mostrarConfirmacion by mutableStateOf(false)
    var enviando by mutableStateOf(false)
    var mensaje by mutableStateOf<String?>(null)
    var error by mutableStateOf<String?>(null)

    // Formulario de la dirección de despacho (UC-06)
    var calle by mutableStateOf("")
    var numero by mutableStateOf("")
    var comuna by mutableStateOf("")
    var region by mutableStateOf("Metropolitana")
    private var direccionGuardada: Direccion? = null

    // Se recalculan solos cada vez que cambia "items" (UC-05, paso 4).
    // El despacho usa la misma regla que el backend, que es quien lo cobra al confirmar.
    val subtotal: Int get() = items.sumOf { it.subtotal }
    val despacho: Int get() = CalculoDespacho.costo(subtotal)
    val total: Int get() = subtotal + despacho
    val hayNoDisponibles: Boolean get() = items.any { !it.disponible }

    init {
        val db = AppDatabase.getDatabase(application)
        carritoRepository = CarritoRepository(db.carritoDao())
        pedidoRepository = PedidoRepository(db.pedidoDao(), db.carritoDao())
    }

    fun cargar() {
        viewModelScope.launch {
            error = null
            try {
                items = carritoRepository.obtenerItems(Sesion.usuarioId)
            } catch (e: Exception) {
                error = mensajeDeError(e)
            } finally {
                cargando = false
            }
        }
    }

    fun sumar(item: ItemCarroDetalle) = cambiarCantidad(item, item.cantidad + 1)

    fun restar(item: ItemCarroDetalle) = cambiarCantidad(item, item.cantidad - 1)

    private fun cambiarCantidad(item: ItemCarroDetalle, nuevaCantidad: Int) {
        viewModelScope.launch {
            mensaje = carritoRepository.cambiarCantidad(Sesion.usuarioId, item.productoId, nuevaCantidad)
            cargar()
        }
    }

    fun eliminar(item: ItemCarroDetalle) {
        viewModelScope.launch {
            mensaje = carritoRepository.eliminar(Sesion.usuarioId, item.productoId)
            cargar()
        }
    }

    fun cambiarCalle(valor: String) { calle = valor }
    fun cambiarNumero(valor: String) { numero = valor }
    fun cambiarComuna(valor: String) { comuna = valor }
    fun cambiarRegion(valor: String) { region = valor }

    // Identificador de este intento de compra (Idempotency-Key). Se crea al abrir el diálogo y se
    // repite en cada reintento: si el backend ya creó el pedido, devuelve ese mismo y no uno nuevo.
    private var claveCompra = UUID.randomUUID().toString()

    // Abre el diálogo y precarga la última dirección que el usuario usó
    fun abrirConfirmacion() {
        mostrarConfirmacion = true
        claveCompra = UUID.randomUUID().toString()
        viewModelScope.launch {
            val guardada = runCatching { pedidoRepository.ultimaDireccion() }.getOrNull() ?: return@launch
            direccionGuardada = guardada
            calle = guardada.calle
            numero = guardada.numero
            comuna = guardada.comuna
            region = guardada.region
        }
    }

    fun cerrarConfirmacion() {
        mostrarConfirmacion = false
    }

    // UC-06: confirma el pedido. Si sale bien, llama a onExito con el número de pedido.
    fun confirmarPedido(onExito: (Int) -> Unit) {
        if (calle.isBlank() || numero.isBlank() || comuna.isBlank() || region.isBlank()) {
            mensaje = "Ingresa una dirección de despacho completa"
            return
        }
        // Si no cambió la dirección guardada se reutiliza; si cambió, se registra una nueva (id 0)
        val escrita = Direccion(0, calle.trim(), numero.trim(), comuna.trim(), region.trim())
        val direccion = direccionGuardada?.takeIf { it.copy(id = 0) == escrita } ?: escrita
        viewModelScope.launch {
            enviando = true
            try {
                val pedidoId = pedidoRepository.confirmarPedido(
                    Sesion.usuarioId, direccion, items.associate { it.productoId to it.nombre }, claveCompra
                )
                mostrarConfirmacion = false
                items = emptyList()
                onExito(pedidoId)
            } catch (e: Exception) {
                // Flujo alternativo: el backend rechaza (sin stock, producto dado de baja, pago
                // rechazado...); se informa el motivo y el carro se conserva
                mensaje = mensajeDeError(e)
            } finally {
                enviando = false
            }
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}
