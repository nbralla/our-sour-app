package cl.nbsm.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import cl.nbsm.oursour.model.DetallePedido
import cl.nbsm.oursour.model.Pedido

// Copia local de los pedidos que entrega order-service
@Dao
interface PedidoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarPedido(pedido: Pedido)

    @Insert
    suspend fun insertarDetalles(detalles: List<DetallePedido>)

    @Query("DELETE FROM detalle_pedido WHERE pedidoId = :pedidoId")
    suspend fun borrarDetalles(pedidoId: Int)

    // Guarda (o actualiza) un pedido con sus productos en una sola transacción
    @Transaction
    suspend fun guardarConDetalles(pedido: Pedido, detalles: List<DetallePedido>) {
        guardarPedido(pedido)
        borrarDetalles(pedido.id)
        insertarDetalles(detalles)
    }

    @Query("SELECT * FROM pedido WHERE usuarioId = :usuarioId ORDER BY fecha DESC")
    suspend fun obtenerPorUsuario(usuarioId: Int): List<Pedido>

    @Query("SELECT * FROM detalle_pedido WHERE pedidoId = :pedidoId")
    suspend fun obtenerDetalles(pedidoId: Int): List<DetallePedido>

    // Para "Eliminar mi cuenta": primero los detalles y luego los pedidos del usuario
    @Query("DELETE FROM detalle_pedido WHERE pedidoId IN (SELECT id FROM pedido WHERE usuarioId = :usuarioId)")
    suspend fun borrarDetallesDeUsuario(usuarioId: Int)

    @Query("DELETE FROM pedido WHERE usuarioId = :usuarioId")
    suspend fun borrarDeUsuario(usuarioId: Int)
}
