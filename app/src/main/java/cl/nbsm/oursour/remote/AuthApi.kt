package cl.nbsm.oursour.remote

import cl.nbsm.oursour.remote.dto.LoginRequest
import cl.nbsm.oursour.remote.dto.RegistroRequest
import cl.nbsm.oursour.remote.dto.TokenResponse
import cl.nbsm.oursour.remote.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.POST

// auth-service: los únicos endpoints que no piden token
interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): TokenResponse

    @POST("auth/register")
    suspend fun registrar(@Body request: RegistroRequest): UsuarioDto
}
