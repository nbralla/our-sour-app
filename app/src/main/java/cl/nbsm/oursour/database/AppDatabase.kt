package cl.nbsm.oursour.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cl.nbsm.oursour.dao.CarritoDao
import cl.nbsm.oursour.dao.IngredienteDao
import cl.nbsm.oursour.dao.MetricaDao
import cl.nbsm.oursour.dao.PedidoDao
import cl.nbsm.oursour.dao.ProductoDao
import cl.nbsm.oursour.dao.UsuarioDao
import cl.nbsm.oursour.model.Busqueda
import cl.nbsm.oursour.model.ConsultaReceta
import cl.nbsm.oursour.model.DetallePedido
import cl.nbsm.oursour.model.IngredienteDeclarado
import cl.nbsm.oursour.model.ItemCarro
import cl.nbsm.oursour.model.Pedido
import cl.nbsm.oursour.model.Producto
import cl.nbsm.oursour.model.Usuario

// Base de datos local de la app (archivo "oursour.db" dentro del teléfono).
// "entities" son las tablas; cada función abstracta entrega un DAO.
@Database(
    entities = [
        Usuario::class, Producto::class, ItemCarro::class, Pedido::class, DetallePedido::class,
        IngredienteDeclarado::class, Busqueda::class, ConsultaReceta::class
    ],
    version = 2, // v2: pedido.costoDespacho y contraseñas cifradas
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun productoDao(): ProductoDao
    abstract fun carritoDao(): CarritoDao
    abstract fun pedidoDao(): PedidoDao
    abstract fun ingredienteDao(): IngredienteDao
    abstract fun metricaDao(): MetricaDao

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
                    // Si cambia la versión, se borra y se vuelve a crear la base (suficiente para un MVP;
                    // en producción se escribiría una Migration para no perder datos)
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instancia
                instancia
            }
        }
    }
}
