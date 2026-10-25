package cl.nbsm.oursour.repository

import android.content.Context

// Guarda preferencias simples del usuario en el teléfono (SharedPreferences).
// Para un solo dato (modo día/noche) es más simple que crear una tabla de Room.
class PreferenciasRepository(context: Context) {

    private val prefs = context.getSharedPreferences("preferencias_oursour", Context.MODE_PRIVATE)

    // null = el usuario todavía no eligió: se usa el modo del sistema
    fun leerModoOscuro(): Boolean? =
        if (prefs.contains(CLAVE_MODO_OSCURO)) prefs.getBoolean(CLAVE_MODO_OSCURO, false) else null

    fun guardarModoOscuro(oscuro: Boolean) {
        prefs.edit().putBoolean(CLAVE_MODO_OSCURO, oscuro).apply()
    }

    companion object {
        private const val CLAVE_MODO_OSCURO = "modo_oscuro"
    }
}
