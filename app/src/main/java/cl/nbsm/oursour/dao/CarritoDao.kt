package cl.nbsm.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import cl.nbsm.oursour.model.ItemCarro
import kotlinx.coroutines.flow.Flow

// Copia local del carro que guarda cart-service. Se reemplaza entera cada vez que el backend
// responde, así el contador del ícono del carro siempre coincide con el servidor.
@Dao
interface CarritoDao {

    @Insert
    suspend fun insertarTodos(items: List<ItemCarro>)

    @Query("DELETE FROM item_carro WHERE usuarioId = :usuarioId")
    suspend fun vaciar(usuarioId: Int)

    @Transaction
    suspend fun reemplazar(usuarioId: Int, items: List<ItemCarro>) {
        vaciar(usuarioId)
        insertarTodos(items)
    }

    @Query("SELECT * FROM item_carro WHERE usuarioId = :usuarioId AND productoId = :productoId LIMIT 1")
    suspend fun buscarItem(usuarioId: Int, productoId: Int): ItemCarro?

    // Flow: Room vuelve a emitir el total cada vez que cambia la tabla item_carro.
    // Así el contador del ícono del carro se actualiza solo.
    @Query("SELECT COALESCE(SUM(cantidad), 0) FROM item_carro WHERE usuarioId = :usuarioId")
    fun observarUnidades(usuarioId: Int): Flow<Int>
}
