package cl.nbsm.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.nbsm.oursour.model.ItemCarro
import cl.nbsm.oursour.model.ItemCarroDetalle
import kotlinx.coroutines.flow.Flow

@Dao
interface CarritoDao {

    @Insert
    suspend fun insertar(item: ItemCarro)

    @Update
    suspend fun actualizar(item: ItemCarro)

    @Query("SELECT * FROM item_carro WHERE usuarioId = :usuarioId AND productoId = :productoId LIMIT 1")
    suspend fun buscarItem(usuarioId: Int, productoId: Int): ItemCarro?

    // JOIN entre el carro y el producto para mostrar nombre, precio y stock
    @Query(
        """
        SELECT i.id AS itemId, p.id AS productoId, p.nombre AS nombre, p.precio AS precio,
               p.stock AS stock, p.activo AS activo, i.cantidad AS cantidad
        FROM item_carro i INNER JOIN producto p ON p.id = i.productoId
        WHERE i.usuarioId = :usuarioId
        ORDER BY p.nombre
        """
    )
    suspend fun obtenerDetalle(usuarioId: Int): List<ItemCarroDetalle>

    @Query("SELECT COALESCE(SUM(cantidad), 0) FROM item_carro WHERE usuarioId = :usuarioId")
    suspend fun contarUnidades(usuarioId: Int): Int

    // Flow: Room vuelve a emitir el total cada vez que cambia la tabla item_carro.
    // Así el contador del ícono del carro se actualiza solo.
    @Query("SELECT COALESCE(SUM(cantidad), 0) FROM item_carro WHERE usuarioId = :usuarioId")
    fun observarUnidades(usuarioId: Int): Flow<Int>

    @Query("DELETE FROM item_carro WHERE id = :itemId")
    suspend fun eliminar(itemId: Int)

    @Query("DELETE FROM item_carro WHERE usuarioId = :usuarioId")
    suspend fun vaciar(usuarioId: Int)
}
