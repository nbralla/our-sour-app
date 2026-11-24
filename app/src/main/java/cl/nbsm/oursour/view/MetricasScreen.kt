package cl.nbsm.oursour.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.model.Metrica
import cl.nbsm.oursour.ui.theme.Lima
import cl.nbsm.oursour.viewmodel.MetricasViewModel

// UC-08: Visualizar métricas de búsqueda
@Composable
fun MetricasScreen(metricasViewModel: MetricasViewModel = viewModel()) {
    LaunchedEffect(Unit) {
        metricasViewModel.cargar()
    }

    metricasViewModel.error?.let {
        MensajeVacio("No pudimos cargar las métricas", it, "Reintentar") { metricasViewModel.cargar() }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Resumen", style = MaterialTheme.typography.headlineMedium)

        // Indicadores simples en tarjetas, de a dos por fila
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Indicador("Búsquedas", "${metricasViewModel.totalBusquedas}", Modifier.weight(1f))
            Indicador("Sin resultados", "${metricasViewModel.porcentajeSinResultados}%", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Indicador("Pedidos", "${metricasViewModel.totalPedidos}", Modifier.weight(1f))
            Indicador("Ventas simuladas", formatearPrecio(metricasViewModel.totalVentas), Modifier.weight(1f))
        }

        Ranking("Ingredientes más buscados", metricasViewModel.ingredientes, "búsquedas")
        Ranking("Recetas más consultadas", metricasViewModel.recetas, "vistas")

        Text(
            text = "Datos agregados y anónimos: no se muestra qué usuario buscó.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun Indicador(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge)
            Text(valor, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

// Lista con barras: la barra más larga es el primer lugar
@Composable
private fun Ranking(titulo: String, datos: List<Metrica>, unidad: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (datos.isEmpty()) {
                Text("Sin datos todavía", style = MaterialTheme.typography.bodySmall)
            }
            val maximo = datos.maxOfOrNull { it.cantidad } ?: 1
            datos.forEachIndexed { indice, metrica ->
                Column {
                    Row {
                        Text("${indice + 1}. ${metrica.nombre}", modifier = Modifier.weight(1f))
                        Text("${metrica.cantidad} $unidad", style = MaterialTheme.typography.bodySmall)
                    }
                    LinearProgressIndicator(
                        progress = { metrica.cantidad.toFloat() / maximo },
                        color = Lima,
                        trackColor = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
