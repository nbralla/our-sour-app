package cl.nbsm.oursour.remote

import cl.nbsm.oursour.remote.dto.Pagina
import cl.nbsm.oursour.remote.dto.ProductoDto
import cl.nbsm.oursour.remote.dto.ProductoRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// product-service: catálogo (UC-04) y gestión del admin (UC-07)
interface ProductoApi {

    // incluirInactivos solo tiene efecto para el ADMIN (el backend lo ignora para un consumidor)
    @GET("products")
    suspend fun listar(
        @Query("incluirInactivos") incluirInactivos: Boolean = false,
        @Query("size") size: Int = 100
    ): Pagina<ProductoDto>

    @GET("products/{id}")
    suspend fun obtener(@Path("id") id: Int): ProductoDto

    @POST("products")
    suspend fun crear(@Body request: ProductoRequest): ProductoDto

    @PUT("products/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body request: ProductoRequest): ProductoDto
}
