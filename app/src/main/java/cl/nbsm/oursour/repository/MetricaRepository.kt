package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.MetricaDao
import cl.nbsm.oursour.dao.PedidoDao
import cl.nbsm.oursour.database.DatosIniciales
import cl.nbsm.oursour.model.Metrica

// UC-08: datos agregados para el administrador. No guarda ni muestra quién buscó.
class MetricaRepository(
    private val metricaDao: MetricaDao,
    private val pedidoDao: PedidoDao
) {

    suspend fun totalBusquedas(): Int = metricaDao.obtenerBusquedas().size

    suspend fun busquedasSinResultados(): Int = metricaDao.contarSinResultados()

    suspend fun totalPedidos(): Int = pedidoDao.contarPedidos()

    suspend fun totalVentas(): Int = pedidoDao.sumarVentas()

    // Cuenta cuántas veces aparece cada ingrediente en las búsquedas y devuelve los más buscados
    suspend fun ingredientesMasBuscados(top: Int = 5): List<Metrica> {
        val conteo = mutableMapOf<Int, Int>()
        metricaDao.obtenerBusquedas().forEach { busqueda ->
            busqueda.ingredientes.split(",")
                .mapNotNull { it.toIntOrNull() }
                .forEach { id -> conteo[id] = (conteo[id] ?: 0) + 1 }
        }
        return conteo.entries
            .sortedByDescending { it.value }
            .take(top)
            .map { entrada ->
                val nombre = DatosIniciales.ingredientes.find { it.id == entrada.key }?.nombre ?: "Ingrediente ${entrada.key}"
                Metrica(nombre, entrada.value)
            }
    }

    // Cuenta las consultas por receta y devuelve las más vistas
    suspend fun recetasMasConsultadas(top: Int = 5): List<Metrica> {
        return metricaDao.obtenerRecetasConsultadas()
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(top)
            .map { entrada ->
                val titulo = DatosIniciales.recetas.find { it.id == entrada.key }?.titulo ?: "Receta ${entrada.key}"
                Metrica(titulo, entrada.value)
            }
    }
}
