package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.UsuarioDao
import cl.nbsm.oursour.model.Usuario
import cl.nbsm.oursour.remote.AuthApi
import cl.nbsm.oursour.remote.RetrofitClient
import cl.nbsm.oursour.remote.dto.LoginRequest
import cl.nbsm.oursour.remote.dto.RegistroRequest

class UsuarioRepository(
    private val usuarioDao: UsuarioDao,
    private val api: AuthApi = RetrofitClient.authApi
) {

    // Login contra auth-service. Si la clave no coincide, el backend responde 401 y Retrofit
    // lanza HttpException (el ViewModel la convierte en mensaje). Si sale bien, guarda el token
    // en la Sesion y el perfil en Room.
    suspend fun login(correo: String, contrasena: String): Usuario {
        val respuesta = api.login(LoginRequest(correo.trim().lowercase(), contrasena))
        val usuario = Usuario(
            id = respuesta.usuario.id,
            nombre = respuesta.usuario.nombre,
            correo = respuesta.usuario.correo,
            rol = respuesta.usuario.rol
        )
        usuarioDao.guardar(usuario)
        Sesion.iniciar(usuario, respuesta.token)
        return usuario
    }

    // Crea la cuenta en auth-service (ahí se cifra la contraseña con BCrypt) y luego inicia sesión.
    // Si el correo ya existe, el backend responde 409 con el mensaje para el usuario.
    suspend fun registrar(nombre: String, correo: String, contrasena: String): Usuario {
        api.registrar(RegistroRequest(nombre.trim(), correo.trim().lowercase(), contrasena, contrasena))
        return login(correo, contrasena)
    }
}
