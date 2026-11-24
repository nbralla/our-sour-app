package cl.nbsm.oursour.remote

import cl.nbsm.oursour.remote.dto.ResumenBusquedasDto
import cl.nbsm.oursour.remote.dto.ResumenVentasDto
import retrofit2.http.GET

// Métricas del admin (UC-08): búsquedas en analytics-service y ventas en order-service
interface MetricaApi {

    @GET("analytics/summary")
    suspend fun resumenBusquedas(): ResumenBusquedasDto

    @GET("orders/admin/summary")
    suspend fun resumenVentas(): ResumenVentasDto
}
