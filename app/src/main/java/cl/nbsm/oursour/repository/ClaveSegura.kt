package cl.nbsm.oursour.repository

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

// Cifrado de contraseñas (Ley 21.719 / 19.628: proteger los datos personales).
// Se guarda "sal:hash", donde hash = SHA-256(sal + contraseña). La sal es aleatoria para cada usuario,
// así dos personas con la misma contraseña quedan con hashes distintos. Nunca se guarda la contraseña real.
object ClaveSegura {

    fun cifrar(clave: String): String {
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return codificar(sal) + ":" + codificar(hash(sal, clave))
    }

    fun verificar(clave: String, guardada: String): Boolean {
        val partes = guardada.split(":")
        if (partes.size != 2) return false
        val sal = Base64.getDecoder().decode(partes[0])
        val esperado = Base64.getDecoder().decode(partes[1])
        return MessageDigest.isEqual(hash(sal, clave), esperado) // compara sin filtrar tiempos
    }

    private fun hash(sal: ByteArray, clave: String): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(sal)
        return digest.digest(clave.toByteArray(Charsets.UTF_8))
    }

    private fun codificar(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)
}
