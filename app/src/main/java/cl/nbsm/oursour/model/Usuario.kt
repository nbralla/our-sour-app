package cl.nbsm.oursour.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Tabla "usuario". El correo es único: no se pueden registrar dos cuentas con el mismo correo.
@Entity(tableName = "usuario", indices = [Index(value = ["correo"], unique = true)])
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val contrasena: String,   // guardada CIFRADA (sal + SHA-256, ver ClaveSegura), nunca en texto plano
    val rol: String = ROL_CONSUMIDOR
) {
    companion object {
        const val ROL_CONSUMIDOR = "CONSUMIDOR"
        const val ROL_ADMIN = "ADMIN"
    }
}
