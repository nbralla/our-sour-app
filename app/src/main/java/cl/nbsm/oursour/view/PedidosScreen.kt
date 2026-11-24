package cl.nbsm.oursour.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.viewmodel.PedidosViewModel

// UC-06 (seguimiento): historial de pedidos con su estado
@Composable
fun PedidosScreen(pedidosViewModel: PedidosViewModel = viewModel()) {
    LaunchedEffect(Unit) {
        pedidosViewModel.cargar()
    }

    pedidosViewModel.error?.let {
        MensajeVacio("No pudimos cargar tus pedidos", it, "Reintentar") { pedidosViewModel.cargar() }
        return
    }
    if (pedidosViewModel.pedidos.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Todavía no tienes pedidos")
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text(" ") }
        items(pedidosViewModel.pedidos) { pedido ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Pedido #${pedido.id}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        AssistChip(onClick = {}, label = { Text(pedido.estado) })
                    }
                    Text(formatearFecha(pedido.fecha), style = MaterialTheme.typography.bodySmall)
                    Text("Dirección: ${pedido.direccion}", style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    pedidosViewModel.detalles[pedido.id].orEmpty().forEach { detalle ->
                        Row {
                            Text("${detalle.cantidad} x ${detalle.nombreProducto}", modifier = Modifier.weight(1f))
                            Text(formatearPrecio(detalle.precioUnitario * detalle.cantidad))
                        }
                    }
                    Row(modifier = Modifier.padding(top = 4.dp)) {
                        Text("Despacho", modifier = Modifier.weight(1f))
                        Text(if (pedido.costoDespacho == 0) "Gratis" else formatearPrecio(pedido.costoDespacho))
                    }
                    Row(modifier = Modifier.padding(top = 8.dp)) {
                        Text("Total", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(formatearPrecio(pedido.total), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
