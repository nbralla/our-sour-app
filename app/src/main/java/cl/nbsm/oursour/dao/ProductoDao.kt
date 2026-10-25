package cl.nbsm.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.nbsm.oursour.model.Producto

@Dao
interface ProductoDao {

    @Insert
    suspend fun insertar(producto: Producto): Long

    @Insert
    suspend fun insertarTodos(productos: List<Producto>)

    @Update
    suspend fun actualizar(producto: Producto)

    // Catálogo para el consumidor: solo productos activos
    @Query("SELECT * FROM producto WHERE activo = 1 ORDER BY nombre")
    suspend fun obtenerActivos(): List<Producto>

    // Catálogo para el admin: incluye los dados de baja
    @Query("SELECT * FROM producto ORDER BY nombre")
    suspend fun obtenerTodos(): List<Producto>

    @Query("SELECT * FROM producto WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Producto?

    @Query("SELECT COUNT(*) FROM producto")
    suspend fun contar(): Int

    // Descuenta stock simulado al confirmar un pedido
    @Query("UPDATE producto SET stock = stock - :cantidad WHERE id = :id")
    suspend fun descontarStock(id: Int, cantidad: Int)
}
