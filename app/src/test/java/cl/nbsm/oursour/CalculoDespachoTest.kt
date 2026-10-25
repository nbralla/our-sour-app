package cl.nbsm.oursour

import cl.nbsm.oursour.repository.CalculoDespacho
import org.junit.Assert.assertEquals
import org.junit.Test

// Debe coincidir con el backend (order-service): $3.990 bajo $50.000 y gratis desde $50.000
class CalculoDespachoTest {

    @Test
    fun bajoCincuentaMilSeCobraDespacho() {
        assertEquals(3990, CalculoDespacho.costo(26970))
    }

    @Test
    fun desdeCincuentaMilElDespachoEsGratis() {
        assertEquals(0, CalculoDespacho.costo(50000))
        assertEquals(0, CalculoDespacho.costo(80000))
    }
}
