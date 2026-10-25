package cl.nbsm.oursour.model

// Ingrediente del catálogo maestro (no es tabla de Room: hoy viene de DatosIniciales
// y en la Unidad 3 vendrá del backend con Retrofit).
data class Ingrediente(
    val id: Int,
    val nombre: String,
    val categoria: String
)
