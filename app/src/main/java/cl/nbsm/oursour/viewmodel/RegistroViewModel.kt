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
import cl.nbsm.oursour.remote.mensajeDeError
import cl.nbsm.oursour.repository.UsuarioRepository
import kotlinx.coroutines.launch

class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UsuarioRepository(AppDatabase.getDatabase(application).usuarioDao())

    var nombre by mutableStateOf("")
    var correo by mutableStateOf("")
    var contrasena by mutableStateOf("")
    var confirmacion by mutableStateOf("")
    var aceptaPrivacidad by mutableStateOf(false)
    var mostrarPolitica by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)

    fun cambiarNombre(valor: String) { nombre = valor; error = null }
    fun cambiarCorreo(valor: String) { correo = valor; error = null }
    fun cambiarContrasena(valor: String) { contrasena = valor; error = null }
    fun cambiarConfirmacion(valor: String) { confirmacion = valor; error = null }
    fun cambiarAceptaPrivacidad(valor: Boolean) { aceptaPrivacidad = valor; error = null }
    fun verPolitica(ver: Boolean) { mostrarPolitica = ver }

    // Devuelve el primer error del formulario, o null si todo está bien.
    // Se valida aquí para avisar al tiro, y el backend vuelve a validar lo mismo.
    private fun validar(): String? = when {
        nombre.isBlank() -> "El nombre es obligatorio"
        !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() -> "Correo inválido"
        contrasena.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
        // Misma regla que el backend (auth-service): letras y números
        !contrasena.any { it.isLetter() } || !contrasena.any { it.isDigit() } -> "La contraseña debe contener letras y números"
        contrasena != confirmacion -> "Las contraseñas no coinciden"
        // Consentimiento informado para usar sus datos (Ley 21.719)
        !aceptaPrivacidad -> "Debes aceptar la política de privacidad"
        else -> null
    }

    fun registrar(onExito: (Usuario) -> Unit) {
        val mensaje = validar()
        if (mensaje != null) {
            error = mensaje
            return
        }
        viewModelScope.launch {
            cargando = true
            try {
                onExito(repository.registrar(nombre, correo, contrasena))
            } catch (e: Exception) {
                // Por ejemplo 409: "Ya existe una cuenta con ese correo"
                error = mensajeDeError(e)
            } finally {
                cargando = false
            }
        }
    }
}
