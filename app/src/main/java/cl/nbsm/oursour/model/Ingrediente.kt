package cl.nbsm.oursour.model

// Ingrediente del catálogo maestro. Viene del backend (recipe-service, GET /ingredients).
data class Ingrediente(
    val id: Int,
    val nombre: String,
    val categoria: String
)
