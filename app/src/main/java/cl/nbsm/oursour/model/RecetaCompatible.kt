package cl.nbsm.oursour.model

// Resultado de la búsqueda (UC-02): una receta y cuánto calza con lo que el usuario tiene.
data class RecetaCompatible(
    val receta: Receta,
    val disponibles: Int,
    val faltantes: List<Ingrediente>
) {
    val total: Int get() = receta.ingredientes.size

    // Porcentaje de ingredientes que el usuario ya tiene (0 a 100)
    val porcentaje: Int get() = if (total == 0) 0 else disponibles * 100 / total

    val completa: Boolean get() = faltantes.isEmpty()
}
