package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.repository.CarritoRepository
import kotlinx.coroutines.flow.Flow

// Total de unidades en el carro para el contador del ícono (barra inferior).
// Devuelve un Flow: la vista lo "escucha" con collectAsState y se redibuja sola.
class ContadorCarroViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CarritoRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = CarritoRepository(db.carritoDao(), db.productoDao())
    }

    fun unidades(usuarioId: Int): Flow<Int> = repository.observarUnidades(usuarioId)
}
