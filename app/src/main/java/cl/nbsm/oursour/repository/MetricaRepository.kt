package cl.nbsm.oursour.repository

import cl.nbsm.oursour.model.Metrica
import cl.nbsm.oursour.model.ResumenMetricas
import cl.nbsm.oursour.remote.MetricaApi
import cl.nbsm.oursour.remote.RecetaApi
import cl.nbsm.oursour.remote.RetrofitClient

// UC-08: datos agregados para el administrador. El backend no guarda quién buscó (datos anónimos).
class MetricaRepository(
    private val api: MetricaApi = RetrofitClient.metricaApi,
    private val recetaApi: RecetaApi = RetrofitClient.recetaApi
) {

    // Junta las búsquedas (analytics-service) y las ventas (order-service). Las métricas traen
    // solo ids, así que se piden los nombres de ingredientes y recetas para mostrarlos.
    suspend fun obtenerResumen(top: Int = 5): ResumenMetricas {
        val busquedas = api.resumenBusquedas()
        val ventas = api.resumenVentas()
        val ingredientes = recetaApi.ingredientes().associate { it.id to it.nombre }
        val recetas = recetaApi.recetas().content.associate { it.id to it.titulo }
        return ResumenMetricas(
            totalBusquedas = busquedas.totalBusquedas,
            sinResultados = busquedas.busquedasSinResultados,
            totalPedidos = ventas.totalPedidos,
            totalVentas = ventas.totalVentas,
            ingredientes = busquedas.ingredientesMasBuscados.take(top).map {
                Metrica(ingredientes[it.idIngrediente] ?: "Ingrediente ${it.idIngrediente}", it.busquedas)
            },
            recetas = busquedas.recetasMasConsultadas.take(top).map {
                Metrica(recetas[it.idReceta] ?: "Receta ${it.idReceta}", it.consultas)
            }
        )
    }
}
