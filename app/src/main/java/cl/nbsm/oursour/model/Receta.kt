package cl.nbsm.oursour.model

// Receta del catálogo maestro (igual que Ingrediente, vendrá del backend en la Unidad 3).
data class Receta(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val tipo: String,                         // "Cóctel" o "Mocktail"
    val productoId: Int,                      // producto Our Sour asociado (UC-03)
    val ingredientes: List<IngredienteReceta>,
    val pasos: List<String>
)

// Un ingrediente dentro de una receta, con su cantidad ("60 ml", "1 unidad").
data class IngredienteReceta(
    val ingredienteId: Int,
    val cantidad: String
)
