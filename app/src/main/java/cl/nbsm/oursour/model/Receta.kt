package cl.nbsm.oursour.model

// Receta que entrega el backend (recipe-service). No es tabla de Room.
data class Receta(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val tipo: String,                                    // "Cóctel" o "Mocktail"
    val productoId: Int,                                 // producto Our Sour asociado (UC-03)
    val ingredientes: List<IngredienteReceta> = emptyList(),
    val pasos: List<String> = emptyList()
)

// Un ingrediente dentro de una receta, con su cantidad ("60 ml") y si el usuario lo tiene
data class IngredienteReceta(
    val ingredienteId: Int,
    val nombre: String,
    val cantidad: String,
    val disponible: Boolean
)
