package cl.nbsm.oursour.model

// Dirección de despacho (user-service). id = 0 significa "nueva, todavía no guardada".
data class Direccion(
    val id: Int = 0,
    val calle: String,
    val numero: String,
    val comuna: String,
    val region: String
)
