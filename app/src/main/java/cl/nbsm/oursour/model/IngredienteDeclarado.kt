package cl.nbsm.oursour.model

import androidx.room.Entity

// Tabla "ingrediente_declarado": ingredientes que el usuario dijo tener en casa (UC-01).
// Se guardan en el teléfono para precargarlos la próxima vez que abra la app.
@Entity(tableName = "ingrediente_declarado", primaryKeys = ["usuarioId", "ingredienteId"])
data class IngredienteDeclarado(
    val usuarioId: Int,
    val ingredienteId: Int
)
