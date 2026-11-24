package cl.nbsm.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "usuario": perfil de quien inició sesión, guardado en el teléfono.
// El id es el mismo del backend. La contraseña NO se guarda en la app: la valida auth-service
// (cifrada con BCrypt) y la app solo recibe un token JWT.
@Entity(tableName = "usuario")
data class Usuario(
    @PrimaryKey val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String = ROL_CONSUMIDOR
) {
    companion object {
        const val ROL_CONSUMIDOR = "CONSUMIDOR"
        const val ROL_ADMIN = "ADMIN"
    }
}
