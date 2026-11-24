package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.Usuario
import cl.nbsm.oursour.remote.mensajeDeError
import cl.nbsm.oursour.repository.CarritoRepository
import cl.nbsm.oursour.repository.UsuarioRepository
import kotlinx.coroutines.launch

// AndroidViewModel (en vez de ViewModel) porque necesita el "application" para abrir la base de datos.
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val carritoRepository: CarritoRepository

    // Estado de la pantalla: cuando cambia, Compose vuelve a dibujar la vista
    var correo by mutableStateOf("")
    var contrasena by mutableStateOf("")
    var error by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        carritoRepository = CarritoRepository(db.carritoDao())
    }

    fun cambiarCorreo(nuevoCorreo: String) {
        correo = nuevoCorreo
        error = null
    }

    fun cambiarContrasena(nuevaContrasena: String) {
        contrasena = nuevaContrasena
        error = null
    }

    // Valida el formulario y, si el backend acepta el login, llama a onExito con el usuario
    fun iniciarSesion(onExito: (Usuario) -> Unit) {
        if (correo.isBlank() || contrasena.isBlank()) {
            error = "Ingresa tu correo y contraseña"
            return
        }
        viewModelScope.launch {
            cargando = true
            try {
                val usuario = usuarioRepository.login(correo, contrasena)
                // Trae el carro guardado en el backend para que el contador del ícono parta al día
                if (usuario.rol == Usuario.ROL_CONSUMIDOR) runCatching { carritoRepository.sincronizar(usuario.id) }
                contrasena = ""
                onExito(usuario)
            } catch (e: Exception) {
                // 401 -> "Credenciales inválidas"; sin backend -> "No se pudo conectar..."
                error = mensajeDeError(e)
            } finally {
                cargando = false
            }
        }
    }
}
