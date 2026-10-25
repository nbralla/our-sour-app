package cl.nbsm.oursour.repository

import androidx.room.withTransaction
import cl.nbsm.oursour.database.AppDatabase

// "Eliminar mi cuenta": borra todos los datos personales del usuario guardados en el teléfono
// (derecho de cancelación / supresión, Ley 19.628 y Ley 21.719).
// Las métricas no se borran porque son anónimas: no guardan quién buscó.
class CuentaRepository(private val db: AppDatabase) {

    // withTransaction: o se borra todo, o no se borra nada (si algo falla, se deshace)
    suspend fun eliminarCuenta(usuarioId: Int) {
        db.withTransaction {
            db.carritoDao().vaciar(usuarioId)
            db.pedidoDao().borrarDetallesDeUsuario(usuarioId)
            db.pedidoDao().borrarDeUsuario(usuarioId)
            db.ingredienteDao().borrarDeUsuario(usuarioId)
            db.usuarioDao().eliminar(usuarioId)
        }
    }
}
