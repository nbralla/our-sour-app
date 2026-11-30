package cl.nbsm.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cl.nbsm.oursour.model.Usuario

@Dao
interface UsuarioDao {

    // REPLACE: si el usuario ya estaba guardado (mismo id), se actualiza
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(usuario: Usuario)

    @Query("DELETE FROM usuario WHERE id = :id")
    suspend fun eliminar(id: Int)
}
