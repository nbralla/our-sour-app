package cl.nbsm.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import cl.nbsm.oursour.model.DetallePedido
import cl.nbsm.oursour.model.Pedido

@Dao
interface PedidoDao {

    // Devuelve el id generado para usarlo en los detalles
    @Insert
    suspend fun insertarPedido(pedido: Pedido): Long

    @Insert
    suspend fun insertarDetalles(detalles: List<DetallePedido>)

    @Query("SELECT * FROM pedido WHERE usuarioId = :usuarioId ORDER BY fecha DESC")
    suspend fun obtenerPorUsuario(usuarioId: Int): List<Pedido>

    @Query("SELECT * FROM detalle_pedido WHERE pedidoId = :pedidoId")
    suspend fun obtenerDetalles(pedidoId: Int): List<DetallePedido>

    // Para "Eliminar mi cuenta": primero los detalles y luego los pedidos del usuario
    @Query("DELETE FROM detalle_pedido WHERE pedidoId IN (SELECT id FROM pedido WHERE usuarioId = :usuarioId)")
    suspend fun borrarDetallesDeUsuario(usuarioId: Int)

    @Query("DELETE FROM pedido WHERE usuarioId = :usuarioId")
    suspend fun borrarDeUsuario(usuarioId: Int)

    @Query("SELECT COUNT(*) FROM pedido")
    suspend fun contarPedidos(): Int

    @Query("SELECT COALESCE(SUM(total), 0) FROM pedido")
    suspend fun sumarVentas(): Int
}
