package cl.nbsm.oursour.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// Interpreta el texto leído desde un código QR.
// Formato de los QR de Our Sour:
//   OURSOUR-P-<id>  -> producto (por ejemplo, el QR impreso en una botella)
//   OURSOUR-R-<id>  -> receta   (por ejemplo, el QR de un afiche o carta de tragos)
class QrViewModel : ViewModel() {

    var codigoManual by mutableStateOf("")
    var error by mutableStateOf<String?>(null)

    // Evita navegar dos veces si la cámara lee el mismo QR varias veces seguidas
    private var procesado = false

    fun cambiarCodigoManual(valor: String) {
        codigoManual = valor
        error = null
    }

    // Devuelve la ruta de navegación del QR, o null si no es un código Our Sour
    fun interpretar(texto: String): String? {
        val partes = texto.trim().uppercase().split("-")
        val id = partes.getOrNull(2)?.toIntOrNull()
        val ruta = when {
            partes.size != 3 || partes[0] != "OURSOUR" || id == null -> null
            partes[1] == "P" -> "producto/$id"
            partes[1] == "R" -> "detalle_receta/$id"
            else -> null
        }
        error = if (ruta == null) "El código \"$texto\" no es un QR de Our Sour" else null
        return ruta
    }

    // La llama la cámara: solo devuelve la ruta la primera vez
    fun procesarLectura(texto: String): String? {
        if (procesado) return null
        val ruta = interpretar(texto)
        if (ruta != null) procesado = true
        return ruta
    }

    fun reiniciar() {
        procesado = false
    }
}
