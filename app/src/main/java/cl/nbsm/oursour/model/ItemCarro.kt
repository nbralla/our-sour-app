package cl.nbsm.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "item_carro": cada fila es un producto dentro del carro de un usuario (UC-04, UC-05).
@Entity(tableName = "item_carro")
data class ItemCarro(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,
    val productoId: Int,
    val cantidad: Int
)
