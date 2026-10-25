package cl.nbsm.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "busqueda": registro de cada búsqueda de recetas (UC-02) para las métricas del admin (UC-08).
// "ingredientes" guarda los ids separados por coma, por ejemplo "6,1,21".
@Entity(tableName = "busqueda")
data class Busqueda(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ingredientes: String,
    val resultados: Int,
    val fecha: Long
)
