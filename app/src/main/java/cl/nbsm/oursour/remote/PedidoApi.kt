package cl.nbsm.oursour.remote

import cl.nbsm.oursour.remote.dto.CheckoutRequest
import cl.nbsm.oursour.remote.dto.Pagina
import cl.nbsm.oursour.remote.dto.PedidoDto
import cl.nbsm.oursour.remote.dto.PedidoResumenDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// order-service (UC-06): pedido simulado y seguimiento
interface PedidoApi {

    @POST("orders/checkout")
    suspend fun confirmar(@Body request: CheckoutRequest): PedidoDto

    @GET("orders")
    suspend fun misPedidos(): Pagina<PedidoResumenDto>

    @GET("orders/{id}")
    suspend fun detalle(@Path("id") id: Int): PedidoDto
}
