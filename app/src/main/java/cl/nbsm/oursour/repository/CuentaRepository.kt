package cl.nbsm.oursour.repository

import androidx.room.withTransaction
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.remote.RetrofitClient
import cl.nbsm.oursour.remote.UsuarioApi
import retrofit2.HttpException

// "Eliminar mi cuenta" (derecho de supresión, Ley 19.628 y Ley 21.719).
// 1) El backend borra la cuenta, sus direcciones y su carro, y quita la dirección de sus pedidos.
// 2) La app borra la copia de sus datos guardada en el teléfono.
// Las métricas no se borran porque son anónimas: no guardan quién buscó.
class CuentaRepository(
    private val db: AppDatabase,
    private val api: UsuarioApi = RetrofitClient.usuarioApi
) {

    suspend fun eliminarCuenta(usuarioId: Int) {
        val respuesta = api.eliminarCuenta()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)

        // withTransaction: o se borra todo, o no se borra nada (si algo falla, se deshace)
        db.withTransaction {
            db.carritoDao().vaciar(usuarioId)
            db.pedidoDao().borrarDetallesDeUsuario(usuarioId)
            db.pedidoDao().borrarDeUsuario(usuarioId)
            db.ingredienteDao().borrarDeUsuario(usuarioId)
            db.usuarioDao().eliminar(usuarioId)
        }
    }
}
