package cl.nbsm.oursour.model

// Un elemento de un ranking de métricas (UC-08), por ejemplo "Pisco" buscado 5 veces.
data class Metrica(
    val nombre: String,
    val cantidad: Int
)
