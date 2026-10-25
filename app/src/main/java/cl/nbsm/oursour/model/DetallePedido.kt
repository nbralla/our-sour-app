package cl.nbsm.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "detalle_pedido": los productos de un pedido. Se guarda el nombre y el precio
// del momento de la compra, para que el historial no cambie si el admin edita el producto.
@Entity(tableName = "detalle_pedido")
data class DetallePedido(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pedidoId: Int,
    val productoId: Int,
    val nombreProducto: String,
    val cantidad: Int,
    val precioUnitario: Int
)
