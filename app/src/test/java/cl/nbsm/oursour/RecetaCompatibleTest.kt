package cl.nbsm.oursour

import cl.nbsm.oursour.database.DatosIniciales
import cl.nbsm.oursour.model.RecetaCompatible
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecetaCompatibleTest {

    private val piscoSour = DatosIniciales.recetas.first { it.id == 1 } // 4 ingredientes

    @Test
    fun conTodosLosIngredientesLaRecetaEstaCompleta() {
        val resultado = RecetaCompatible(piscoSour, disponibles = 4, faltantes = emptyList())
        assertEquals(100, resultado.porcentaje)
        assertTrue(resultado.completa)
    }

    @Test
    fun conTresDeCuatroIngredientesEsSetentaYCincoPorCiento() {
        val clara = DatosIniciales.ingredientes.first { it.id == 22 }
        val resultado = RecetaCompatible(piscoSour, disponibles = 3, faltantes = listOf(clara))
        assertEquals(75, resultado.porcentaje)
        assertFalse(resultado.completa)
    }
}
