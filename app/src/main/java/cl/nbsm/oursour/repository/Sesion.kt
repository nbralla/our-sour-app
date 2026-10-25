package cl.nbsm.oursour.repository

import cl.nbsm.oursour.model.Usuario

// Usuario que inició sesión. Es un "object" (una sola instancia en toda la app),
// así cualquier repositorio o ViewModel sabe de quién es el carro o los pedidos.
object Sesion {
    var usuario: Usuario? = null

    val usuarioId: Int get() = usuario?.id ?: 0

    fun cerrar() {
        usuario = null
    }
}
