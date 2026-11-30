package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.CarritoDao
import cl.nbsm.oursour.dao.PedidoDao
import cl.nbsm.oursour.model.DetallePedido
import cl.nbsm.oursour.model.Direccion
import cl.nbsm.oursour.model.Pedido
import cl.nbsm.oursour.remote.PedidoApi
import cl.nbsm.oursour.remote.ProductoApi
import cl.nbsm.oursour.remote.RetrofitClient
import cl.nbsm.oursour.remote.UsuarioApi
import cl.nbsm.oursour.remote.dto.CheckoutRequest
import cl.nbsm.oursour.remote.dto.DireccionRequest
import cl.nbsm.oursour.remote.dto.PedidoDto
import java.io.IOException
import java.time.LocalDateTime
import java.time.ZoneOffset

class PedidoRepository(
    private val pedidoDao: PedidoDao,
    private val carritoDao: CarritoDao,
    private val pedidoApi: PedidoApi = RetrofitClient.pedidoApi,
    private val usuarioApi: UsuarioApi = RetrofitClient.usuarioApi,
    private val productoApi: ProductoApi = RetrofitClient.productoApi
) {

    // Última dirección guardada del usuario, para precargar el formulario (null si no tiene)
    suspend fun ultimaDireccion(): Direccion? =
        usuarioApi.direcciones().lastOrNull()?.let { Direccion(it.id, it.calle, it.numero, it.comuna, it.region) }

    // UC-06: el backend valida stock y productos activos, cobra el despacho, simula el pago
    // y vacía el carro. Si algo no cumple responde con error y Retrofit lanza la excepción.
    // Devuelve el número del pedido creado.
    suspend fun confirmarPedido(usuarioId: Int, direccion: Direccion, nombres: Map<Int, String>, clave: String): Int {
        // El pedido se despacha a una dirección guardada; si es nueva, primero se registra
        val idDireccion = if (direccion.id != 0) direccion.id else usuarioApi.crearDireccion(
            DireccionRequest(direccion.calle.trim(), direccion.numero.trim(), direccion.comuna.trim(), direccion.region.trim())
        ).id
        val pedido = pedidoApi.confirmar(clave, CheckoutRequest(idDireccion))
        guardarCopia(usuarioId, pedido, nombres)
        carritoDao.vaciar(usuarioId)
        return pedido.id
    }

    // UC-06 (seguimiento): trae los pedidos del backend y los copia en Room.
    // La pantalla siempre lee de Room: con conexión muestra lo último, sin conexión la copia guardada.
    suspend fun obtenerPedidos(usuarioId: Int): List<Pedido> {
        try {
            val nombres = productoApi.listar().content.associate { it.id to it.nombreComercial }
            pedidoApi.misPedidos().content.forEach { resumen ->
                guardarCopia(usuarioId, pedidoApi.detalle(resumen.id), nombres)
            }
        } catch (e: IOException) {
            // sin conexión: se muestra lo que ya estaba guardado
        }
        return pedidoDao.obtenerPorUsuario(usuarioId)
    }

    suspend fun obtenerDetalles(pedidoId: Int): List<DetallePedido> = pedidoDao.obtenerDetalles(pedidoId)

    private suspend fun guardarCopia(usuarioId: Int, dto: PedidoDto, nombres: Map<Int, String>) {
        val pedido = Pedido(
            id = dto.id,
            usuarioId = usuarioId,
            // El backend guarda la hora en UTC (contenedores Docker) y la envía sin zona horaria
            fecha = LocalDateTime.parse(dto.fechaPedido).toInstant(ZoneOffset.UTC).toEpochMilli(),
            direccion = dto.direccion,
            costoDespacho = dto.costoDespacho,
            total = dto.total,
            estado = Pedido.etiquetaEstado(dto.estado)
        )
        val detalles = dto.items.map {
            DetallePedido(
                pedidoId = dto.id, productoId = it.idProducto,
                nombreProducto = nombres[it.idProducto] ?: "Producto #${it.idProducto}",
                cantidad = it.cantidad, precioUnitario = it.precioUnitario
            )
        }
        pedidoDao.guardarConDetalles(pedido, detalles)
    }
}
