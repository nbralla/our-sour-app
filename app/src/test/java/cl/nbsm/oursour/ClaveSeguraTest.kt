package cl.nbsm.oursour

import cl.nbsm.oursour.repository.ClaveSegura
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClaveSeguraTest {

    @Test
    fun laContrasenaCorrectaSeVerifica() {
        val guardada = ClaveSegura.cifrar("demo1234")
        assertTrue(ClaveSegura.verificar("demo1234", guardada))
    }

    @Test
    fun unaContrasenaIncorrectaNoSeVerifica() {
        val guardada = ClaveSegura.cifrar("demo1234")
        assertFalse(ClaveSegura.verificar("demo9999", guardada))
    }

    @Test
    fun nuncaSeGuardaEnTextoPlanoYCadaCifradoEsDistinto() {
        val a = ClaveSegura.cifrar("demo1234")
        val b = ClaveSegura.cifrar("demo1234")
        assertFalse(a.contains("demo1234"))
        assertNotEquals(a, b) // sal aleatoria
    }
}
