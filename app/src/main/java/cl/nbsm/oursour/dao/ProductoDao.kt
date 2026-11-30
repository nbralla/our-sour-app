package cl.nbsm.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import cl.nbsm.oursour.model.Producto

// Copia local del catálogo que entrega product-service
@Dao
interface ProductoDao {

    // REPLACE: si el producto ya existe (mismo id) se reemplaza con la versión del backend
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(producto: Producto)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(productos: List<Producto>)

    @Query("UPDATE producto SET activo = 0")
    suspend fun desactivarTodos()

    // Catálogo del consumidor: lo que no vino del backend ya no está a la venta.
    // @Transaction: las dos operaciones se aplican juntas o ninguna.
    @Transaction
    suspend fun reemplazarActivos(activos: List<Producto>) {
        desactivarTodos()
        guardarTodos(activos)
    }

    // Catálogo para el consumidor: solo productos activos
    @Query("SELECT * FROM producto WHERE activo = 1 ORDER BY nombre")
    suspend fun obtenerActivos(): List<Producto>

    // Catálogo para el admin: incluye los dados de baja
    @Query("SELECT * FROM producto ORDER BY nombre")
    suspend fun obtenerTodos(): List<Producto>

    @Query("SELECT * FROM producto WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Producto?
}
