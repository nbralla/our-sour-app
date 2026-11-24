package cl.nbsm.oursour.remote

import com.google.gson.Gson
import java.io.IOException
import retrofit2.HttpException

// Cuerpo de error que devuelven todos los microservicios (ApiError del backend)
data class ErrorApi(val status: Int = 0, val message: String? = null)

// Convierte cualquier error de una llamada en un texto para mostrar al usuario.
// - HttpException: el backend respondió con error (400, 401, 404, 422...): se usa su "message".
// - IOException: no hubo respuesta (backend apagado, sin internet, tiempo de espera agotado).
fun mensajeDeError(e: Throwable): String = when (e) {
    is HttpException -> {
        val cuerpo = e.response()?.errorBody()?.string()
        val mensaje = runCatching { Gson().fromJson(cuerpo, ErrorApi::class.java)?.message }.getOrNull()
        mensaje ?: "Error del servidor (${e.code()})"
    }
    is IOException -> "No se pudo conectar con el servidor. Revisa tu conexión."
    else -> e.message ?: "Ocurrió un error inesperado"
}
