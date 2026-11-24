package cl.nbsm.oursour.remote

import cl.nbsm.oursour.remote.dto.AgregarItemRequest
import cl.nbsm.oursour.remote.dto.CambiarCantidadRequest
import cl.nbsm.oursour.remote.dto.CarroDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// cart-service (UC-04, UC-05). Cada llamada devuelve el carro completo ya actualizado.
interface CarritoApi {

    @GET("cart")
    suspend fun obtener(): CarroDto

    @POST("cart/items")
    suspend fun agregar(@Body request: AgregarItemRequest): CarroDto

    @PUT("cart/items/{idProducto}")
    suspend fun cambiarCantidad(@Path("idProducto") idProducto: Int, @Body request: CambiarCantidadRequest): CarroDto

    @DELETE("cart/items/{idProducto}")
    suspend fun eliminar(@Path("idProducto") idProducto: Int): CarroDto
}
