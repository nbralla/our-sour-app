package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.Usuario
import cl.nbsm.oursour.repository.ProductoRepository
import cl.nbsm.oursour.repository.Sesion
import cl.nbsm.oursour.repository.UsuarioRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// AndroidViewModel (en vez de ViewModel) porque necesita el "application" para abrir la base de datos.
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val productoRepository: ProductoRepository

    // Estado de la pantalla: cuando cambia, Compose vuelve a dibujar la vista
    var correo by mutableStateOf("")
    var contrasena by mutableStateOf("")
    var error by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        productoRepository = ProductoRepository(db.productoDao())
    }

    // Primera vez que se abre la app: carga cuentas de prueba y catálogo en Room.
    // Se guarda el Job para que el login espere a que termine (si no, el primer login podría fallar).
    private val inicializacion: Job = viewModelScope.launch {
        usuarioRepository.asegurarUsuariosIniciales()
        productoRepository.asegurarCatalogo()
    }

    fun cambiarCorreo(nuevoCorreo: String) {
        correo = nuevoCorreo
        error = null
    }

    fun cambiarContrasena(nuevaContrasena: String) {
        contrasena = nuevaContrasena
        error = null
    }

    // Valida el formulario y, si el login es correcto, llama a onExito con el usuario
    fun iniciarSesion(onExito: (Usuario) -> Unit) {
        if (correo.isBlank() || contrasena.isBlank()) {
            error = "Ingresa tu correo y contraseña"
            return
        }
        viewModelScope.launch {
            cargando = true
            inicializacion.join() // espera a que existan las cuentas de prueba
            val usuario = usuarioRepository.login(correo, contrasena)
            cargando = false
            if (usuario == null) {
                error = "Correo o contraseña incorrectos"
            } else {
                Sesion.usuario = usuario
                contrasena = ""
                onExito(usuario)
            }
        }
    }
}
