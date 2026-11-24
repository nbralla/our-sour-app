package cl.nbsm.oursour

import cl.nbsm.oursour.model.Ingrediente
import cl.nbsm.oursour.model.Receta
import cl.nbsm.oursour.model.RecetaCompatible
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecetaCompatibleTest {

    private val piscoSour = Receta(1, "Pisco Sour Our Sour", "El clásico chileno", "Cóctel", 1)

    @Test
    fun conTodosLosIngredientesLaRecetaEstaCompleta() {
        val resultado = RecetaCompatible(piscoSour, total = 4, disponibles = 4, faltantes = emptyList())
        assertEquals(100, resultado.porcentaje)
        assertTrue(resultado.completa)
    }

    @Test
    fun conTresDeCuatroIngredientesEsSetentaYCincoPorCiento() {
        val clara = Ingrediente(22, "Clara de huevo", "Otro")
        val resultado = RecetaCompatible(piscoSour, total = 4, disponibles = 3, faltantes = listOf(clara))
        assertEquals(75, resultado.porcentaje)
        assertFalse(resultado.completa)
    }

    @Test
    fun recetaSinIngredientesNoDividePorCero() {
        assertEquals(0, RecetaCompatible(piscoSour, total = 0, disponibles = 0, faltantes = emptyList()).porcentaje)
    }
}
