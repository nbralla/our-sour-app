package cl.nbsm.oursour.repository

// Misma regla que el backend (order-service, OrderPricing): $3.990 de despacho, gratis desde $50.000
object CalculoDespacho {
    const val COSTO = 3990
    const val GRATIS_DESDE = 50000

    fun costo(subtotal: Int): Int = if (subtotal == 0 || subtotal >= GRATIS_DESDE) 0 else COSTO
}
