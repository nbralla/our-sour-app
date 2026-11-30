package cl.nbsm.oursour.repository

import cl.nbsm.oursour.model.Usuario

// Usuario que inició sesión y su token JWT. Es un "object" (una sola instancia en toda la app),
// así cualquier repositorio sabe de quién es el carro, y RetrofitClient sabe qué token enviar.
object Sesion {
    var usuario: Usuario? = null
    var token: String? = null

    val usuarioId: Int get() = usuario?.id ?: 0

    fun iniciar(usuario: Usuario, token: String) {
        this.usuario = usuario
        this.token = token
    }

    fun cerrar() {
        usuario = null
        token = null
    }
}
