package cl.nbsm.oursour.model

// Un elemento de un ranking de métricas (UC-08), por ejemplo "Pisco" buscado 5 veces.
data class Metrica(
    val nombre: String,
    val cantidad: Int
)

// Todo lo que muestra la pantalla de métricas del administrador (UC-08)
data class ResumenMetricas(
    val totalBusquedas: Int,
    val sinResultados: Int,
    val totalPedidos: Int,
    val totalVentas: Int,
    val ingredientes: List<Metrica>,
    val recetas: List<Metrica>
)
