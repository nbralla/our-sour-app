package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import cl.nbsm.oursour.repository.PreferenciasRepository

// Modo día / noche de toda la app. Se crea en MainActivity, así el tema envuelve todas las pantallas.
class TemaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PreferenciasRepository(application)

    // null = sigue el modo del sistema hasta que el usuario elija
    var modoOscuro by mutableStateOf(repository.leerModoOscuro())
        private set

    fun cambiarModo(oscuro: Boolean) {
        modoOscuro = oscuro
        repository.guardarModoOscuro(oscuro) // queda guardado aunque se cierre la app
    }
}
