package cl.nbsm.oursour.model

// Resultado de la búsqueda (UC-02): una receta y cuánto calza con lo que el usuario tiene.
// El cálculo lo hace el backend (recipe-service); aquí se guardan los números para mostrarlos.
data class RecetaCompatible(
    val receta: Receta,
    val total: Int,          // ingredientes de la receta
    val disponibles: Int,    // cuántos tiene el usuario
    val faltantes: List<Ingrediente>
) {
    // Porcentaje de ingredientes que el usuario ya tiene (0 a 100)
    val porcentaje: Int get() = if (total == 0) 0 else disponibles * 100 / total
    val completa: Boolean get() = faltantes.isEmpty()
}
