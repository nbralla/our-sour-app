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
import cl.nbsm.oursour.repository.CuentaRepository
import cl.nbsm.oursour.repository.Sesion
import kotlinx.coroutines.launch

// Pantalla "Mi cuenta": muestra los datos del usuario y permite eliminarlos (Ley 19.628 / 21.719)
class CuentaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CuentaRepository(AppDatabase.getDatabase(application))

    val usuario: Usuario? get() = Sesion.usuario
    var confirmarEliminacion by mutableStateOf(false)
    var eliminando by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    fun pedirConfirmacion(mostrar: Boolean) {
        confirmarEliminacion = mostrar
        error = null
    }

    fun eliminarCuenta(onEliminada: () -> Unit) {
        val id = Sesion.usuarioId
        viewModelScope.launch {
            eliminando = true
            try {
                repository.eliminarCuenta(id)
                Sesion.cerrar()
                confirmarEliminacion = false
                onEliminada()
            } catch (e: Exception) {
                // Si el backend no pudo borrar, no se borra nada en el teléfono
                error = mensajeDeError(e)
            } finally {
                eliminando = false
            }
        }
    }
}
