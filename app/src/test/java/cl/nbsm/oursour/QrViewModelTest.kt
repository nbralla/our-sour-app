package cl.nbsm.oursour

import cl.nbsm.oursour.viewmodel.QrViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas unitarias: se ejecutan en el computador (sin emulador) con el botón ▶ junto a cada @Test
class QrViewModelTest {

    @Test
    fun qrDeProductoLlevaAlDetalleDelProducto() {
        val viewModel = QrViewModel()
        assertEquals("producto/1", viewModel.interpretar("OURSOUR-P-1"))
    }

    @Test
    fun qrDeRecetaLlevaAlDetalleDeLaReceta() {
        val viewModel = QrViewModel()
        assertEquals("detalle_receta/6", viewModel.interpretar("oursour-r-6")) // acepta minúsculas
    }

    @Test
    fun codigoQueNoEsDeOurSourMuestraError() {
        val viewModel = QrViewModel()
        assertNull(viewModel.interpretar("https://ejemplo.cl"))
        assertNotNull(viewModel.error)
    }

    @Test
    fun laCamaraSoloNavegaUnaVezPorElMismoQr() {
        val viewModel = QrViewModel()
        assertEquals("producto/2", viewModel.procesarLectura("OURSOUR-P-2"))
        assertNull(viewModel.procesarLectura("OURSOUR-P-2"))
    }
}
