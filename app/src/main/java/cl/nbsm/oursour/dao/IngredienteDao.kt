package cl.nbsm.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import cl.nbsm.oursour.model.IngredienteDeclarado

@Dao
interface IngredienteDao {

    @Query("SELECT ingredienteId FROM ingrediente_declarado WHERE usuarioId = :usuarioId")
    suspend fun obtenerIds(usuarioId: Int): List<Int>

    @Insert
    suspend fun insertarTodos(ingredientes: List<IngredienteDeclarado>)

    @Query("DELETE FROM ingrediente_declarado WHERE usuarioId = :usuarioId")
    suspend fun borrarDeUsuario(usuarioId: Int)
}
