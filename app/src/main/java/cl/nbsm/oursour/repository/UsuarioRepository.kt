package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.UsuarioDao
import cl.nbsm.oursour.database.DatosIniciales
import cl.nbsm.oursour.model.Usuario

class UsuarioRepository(private val usuarioDao: UsuarioDao) {

    // Crea las cuentas de prueba la primera vez que se abre la app
    suspend fun asegurarUsuariosIniciales() {
        if (usuarioDao.contar() == 0) {
            DatosIniciales.usuarios.forEach { usuarioDao.insertar(it.copy(contrasena = ClaveSegura.cifrar(it.contrasena))) }
        }
    }

    // Devuelve el usuario si el correo y la contraseña coinciden; si no, null.
    // Es un login local simulado: en la Unidad 3 se valida contra el backend (JWT).
    suspend fun login(correo: String, contrasena: String): Usuario? {
        val usuario = usuarioDao.buscarPorCorreo(correo.trim().lowercase())
        return if (usuario != null && ClaveSegura.verificar(contrasena, usuario.contrasena)) usuario else null
    }

    suspend fun existeCorreo(correo: String): Boolean =
        usuarioDao.buscarPorCorreo(correo.trim().lowercase()) != null

    suspend fun registrar(nombre: String, correo: String, contrasena: String): Usuario {
        val nuevo = Usuario(nombre = nombre.trim(), correo = correo.trim().lowercase(), contrasena = ClaveSegura.cifrar(contrasena))
        val id = usuarioDao.insertar(nuevo)
        return nuevo.copy(id = id.toInt())
    }
}
