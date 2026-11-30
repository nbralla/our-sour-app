package cl.nbsm.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "pedido": copia local de los pedidos del usuario (UC-06). El pedido se crea en el
// backend (order-service); la app lo guarda en Room para mostrar "Mis pedidos" sin conexión.
@Entity(tableName = "pedido")
data class Pedido(
    @PrimaryKey val id: Int,      // mismo número de pedido que en el backend
    val usuarioId: Int,
    val fecha: Long,              // milisegundos
    val direccion: String,
    val costoDespacho: Int = 0,   // $3.990 bajo $50.000 (lo calcula el backend)
    val total: Int,               // productos + despacho
    val estado: String = ESTADO_EN_PREPARACION
) {
    companion object {
        const val ESTADO_EN_PREPARACION = "En preparación"

        // El backend manda el estado como código ("EN_PREPARACION"); aquí se convierte a texto
        fun etiquetaEstado(codigo: String): String = when (codigo) {
            "PENDIENTE_PAGO" -> "Pendiente de pago"
            "PAGADO" -> "Pagado"
            "EN_PREPARACION" -> ESTADO_EN_PREPARACION
            "DESPACHADO" -> "Despachado"
            "ENTREGADO" -> "Entregado"
            "CANCELADO" -> "Cancelado"
            else -> codigo
        }
    }
}
