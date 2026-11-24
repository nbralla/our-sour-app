package cl.nbsm.oursour.remote

import cl.nbsm.oursour.remote.dto.CheckoutRequest
import cl.nbsm.oursour.remote.dto.Pagina
import cl.nbsm.oursour.remote.dto.PedidoDto
import cl.nbsm.oursour.remote.dto.PedidoResumenDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

// order-service (UC-06): pedido simulado y seguimiento
interface PedidoApi {

    // Idempotency-Key: si la app repite la misma confirmación (doble toque, reintento por red),
    // el backend devuelve el pedido ya creado en vez de crear otro.
    // Responde 202 con el pedido "Pendiente de pago": el pago se procesa por eventos (Saga).
    @POST("orders/checkout")
    suspend fun confirmar(@Header("Idempotency-Key") clave: String, @Body request: CheckoutRequest): PedidoDto

    @GET("orders")
    suspend fun misPedidos(): Pagina<PedidoResumenDto>

    @GET("orders/{id}")
    suspend fun detalle(@Path("id") id: Int): PedidoDto
}
