package cl.nbsm.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "pedido": orden simulada que se genera al confirmar el carro (UC-06).
@Entity(tableName = "pedido")
data class Pedido(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,
    val fecha: Long,          // milisegundos (System.currentTimeMillis())
    val direccion: String,
    val costoDespacho: Int = 0, // mismo cobro que el backend: $3.990 bajo $50.000
    val total: Int,             // productos + despacho
    val estado: String = ESTADO_EN_PREPARACION
) {
    companion object {
        const val ESTADO_EN_PREPARACION = "En preparación"
        const val ESTADO_SOLICITADO = "Solicitado"
    }
}
