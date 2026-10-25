package cl.nbsm.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "consulta_receta": cada vez que un consumidor abre el detalle de una receta (UC-03).
// Alimenta el ranking de "recetas más consultadas" (UC-08).
@Entity(tableName = "consulta_receta")
data class ConsultaReceta(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val recetaId: Int,
    val fecha: Long
)
