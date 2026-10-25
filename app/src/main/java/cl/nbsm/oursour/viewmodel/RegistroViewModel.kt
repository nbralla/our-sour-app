package cl.nbsm.oursour.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.Usuario
import cl.nbsm.oursour.repository.Sesion
import cl.nbsm.oursour.repository.UsuarioRepository
import kotlinx.coroutines.launch

class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UsuarioRepository(AppDatabase.getDatabase(application).usuarioDao())

    var nombre by mutableStateOf("")
    var correo by mutableStateOf("")
    var contrasena by mutableStateOf("")
    var confirmacion by mutableStateOf("")
    var error by mutableStateOf<String?>(null)

    fun cambiarNombre(valor: String) { nombre = valor; error = null }
    fun cambiarCorreo(valor: String) { correo = valor; error = null }
    fun cambiarContrasena(valor: String) { contrasena = valor; error = null }
    fun cambiarConfirmacion(valor: String) { confirmacion = valor; error = null }

    // Devuelve el primer error del formulario, o null si todo está bien
    private fun validar(): String? = when {
        nombre.isBlank() -> "El nombre es obligatorio"
        !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() -> "Correo inválido"
        contrasena.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
        contrasena != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }

    fun registrar(onExito: (Usuario) -> Unit) {
        val mensaje = validar()
        if (mensaje != null) {
            error = mensaje
            return
        }
        viewModelScope.launch {
            if (repository.existeCorreo(correo)) {
                error = "Ya existe una cuenta con ese correo"
                return@launch
            }
            val usuario = repository.registrar(nombre, correo, contrasena)
            Sesion.usuario = usuario
            onExito(usuario)
        }
    }
}
