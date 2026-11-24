package cl.nbsm.oursour.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cl.nbsm.oursour.dao.CarritoDao
import cl.nbsm.oursour.dao.IngredienteDao
import cl.nbsm.oursour.dao.PedidoDao
import cl.nbsm.oursour.dao.ProductoDao
import cl.nbsm.oursour.dao.UsuarioDao
import cl.nbsm.oursour.model.DetallePedido
import cl.nbsm.oursour.model.IngredienteDeclarado
import cl.nbsm.oursour.model.ItemCarro
import cl.nbsm.oursour.model.Pedido
import cl.nbsm.oursour.model.Producto
import cl.nbsm.oursour.model.Usuario

// Base de datos local de la app (archivo "oursour.db" dentro del teléfono).
// El backend es la fuente de verdad; Room guarda una copia (catálogo, carro, pedidos, perfil)
// para mostrar datos sin conexión, y los ingredientes que el usuario marcó en su teléfono.
// "entities" son las tablas; cada función abstracta entrega un DAO.
@Database(
    entities = [
        Usuario::class, Producto::class, ItemCarro::class, Pedido::class, DetallePedido::class,
        IngredienteDeclarado::class
    ],
    version = 3, // v3: datos sincronizados con el backend (sin contraseñas ni métricas locales)
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun productoDao(): ProductoDao
    abstract fun carritoDao(): CarritoDao
    abstract fun pedidoDao(): PedidoDao
    abstract fun ingredienteDao(): IngredienteDao

    companion object {
        // Singleton: una sola instancia de la base de datos para toda la app
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "oursour.db"
                )
                    // Si cambia la versión, se borra y se vuelve a crear la base. No se pierde nada
                    // importante: es una copia de lo que está en el backend.
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instancia
                instancia
            }
        }
    }
}
