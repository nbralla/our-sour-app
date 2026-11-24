package cl.nbsm.oursour.remote

import cl.nbsm.oursour.remote.dto.DireccionDto
import cl.nbsm.oursour.remote.dto.DireccionRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST

// user-service: direcciones de despacho y eliminación de la cuenta
interface UsuarioApi {

    @GET("users/me/addresses")
    suspend fun direcciones(): List<DireccionDto>

    @POST("users/me/addresses")
    suspend fun crearDireccion(@Body request: DireccionRequest): DireccionDto

    // Responde 204 sin cuerpo: Response<Unit> evita que Gson intente leer un JSON vacío
    @DELETE("users/me")
    suspend fun eliminarCuenta(): Response<Unit>
}
