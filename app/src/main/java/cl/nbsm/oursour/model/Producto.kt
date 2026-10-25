package cl.nbsm.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "producto": catálogo Our Sour que administra el ADMIN (UC-07).
// "activo = false" es una baja lógica: el producto deja de mostrarse pero no se borra.
@Entity(tableName = "producto")
data class Producto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val precio: Int,
    val stock: Int,
    val activo: Boolean = true
)
