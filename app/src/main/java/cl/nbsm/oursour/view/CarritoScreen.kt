package cl.nbsm.oursour.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.model.ItemCarroDetalle
import cl.nbsm.oursour.repository.CalculoDespacho
import cl.nbsm.oursour.viewmodel.CarritoViewModel

// UC-05: Gestionar carrito de compras  +  UC-06: Simular pedido de compra
@Composable
fun CarritoScreen(
    onPedidoConfirmado: (Int) -> Unit,
    onBuscarRecetas: () -> Unit,
    onVerPedidos: () -> Unit,
    carritoViewModel: CarritoViewModel = viewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        carritoViewModel.cargar()
    }
    LaunchedEffect(carritoViewModel.mensaje) {
        carritoViewModel.mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            carritoViewModel.limpiarMensaje()
        }
    }

    if (carritoViewModel.cargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    carritoViewModel.error?.let {
        MensajeVacio("No pudimos cargar tu carro", it, "Reintentar") { carritoViewModel.cargar() }
        return
    }

    // Flujo alternativo de UC-05: carro vacío
    if (carritoViewModel.items.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.weight(1f)) {
                MensajeVacio(
                    titulo = "Tu carro está vacío",
                    texto = "Busca una receta y agrega el producto Our Sour que necesitas.",
                    boton = "Buscar recetas",
                    onClick = onBuscarRecetas
                )
            }
            TextButton(onClick = onVerPedidos, modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp)) {
                Text("Ver mis pedidos")
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text(" ", modifier = Modifier.height(4.dp)) }
            items(carritoViewModel.items) { item ->
                FilaCarro(
                    item = item,
                    onSumar = { carritoViewModel.sumar(item) },
                    onRestar = { carritoViewModel.restar(item) },
                    onEliminar = { carritoViewModel.eliminar(item) }
                )
            }
        }

        // Resumen y botón de confirmar (fijos abajo)
        Surface(tonalElevation = 3.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row {
                    Text("Productos", modifier = Modifier.weight(1f))
                    Text(formatearPrecio(carritoViewModel.subtotal))
                }
                Row {
                    Text("Despacho", modifier = Modifier.weight(1f))
                    Text(if (carritoViewModel.despacho == 0) "Gratis" else formatearPrecio(carritoViewModel.despacho))
                }
                if (carritoViewModel.despacho > 0) {
                    Text(
                        "Despacho gratis desde ${formatearPrecio(CalculoDespacho.GRATIS_DESDE)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(modifier = Modifier.padding(top = 4.dp)) {
                    Text("Total", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    Text(
                        text = formatearPrecio(carritoViewModel.total),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                // No se puede confirmar si hay productos dados de baja o sin stock suficiente
                Button(
                    onClick = { carritoViewModel.abrirConfirmacion() },
                    enabled = !carritoViewModel.hayNoDisponibles,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp)
                ) {
                    Text(if (carritoViewModel.hayNoDisponibles) "Revisa los productos marcados" else "Confirmar pedido")
                }
            }
        }
    }

    // Diálogo para confirmar el pedido simulado (UC-06)
    if (carritoViewModel.mostrarConfirmacion) {
        AlertDialog(
            onDismissRequest = { carritoViewModel.cerrarConfirmacion() },
            title = { Text("Confirmar pedido") },
            text = {
                Column {
                    Text("Total a pagar: ${formatearPrecio(carritoViewModel.total)}")
                    Text(
                        "Incluye despacho: " + if (carritoViewModel.despacho == 0) "gratis" else formatearPrecio(carritoViewModel.despacho),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Pago simulado: no se cobra nada.", style = MaterialTheme.typography.bodySmall)
                    // Dirección de despacho: se precarga la última usada (user-service)
                    CampoDireccion("Calle", carritoViewModel.calle) { carritoViewModel.cambiarCalle(it) }
                    CampoDireccion("Número", carritoViewModel.numero) { carritoViewModel.cambiarNumero(it) }
                    CampoDireccion("Comuna", carritoViewModel.comuna) { carritoViewModel.cambiarComuna(it) }
                    CampoDireccion("Región", carritoViewModel.region) { carritoViewModel.cambiarRegion(it) }
                }
            },
            confirmButton = {
                Button(
                    onClick = { carritoViewModel.confirmarPedido(onPedidoConfirmado) },
                    enabled = !carritoViewModel.enviando // evita confirmar dos veces mientras responde el backend
                ) { Text(if (carritoViewModel.enviando) "Enviando..." else "Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { carritoViewModel.cerrarConfirmacion() }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun CampoDireccion(etiqueta: String, valor: String, onCambio: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
    )
}

@Composable
private fun FilaCarro(item: ItemCarroDetalle, onSumar: () -> Unit, onRestar: () -> Unit, onEliminar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.nombre, fontWeight = FontWeight.Bold)
                Text("${formatearPrecio(item.precio)} c/u", style = MaterialTheme.typography.bodySmall)
                Text("Subtotal: ${formatearPrecio(item.subtotal)}", style = MaterialTheme.typography.bodyMedium)
                // Avisos si el admin dio de baja el producto o bajó el stock
                if (!item.activo) {
                    Text("Ya no está disponible: elimínalo", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                } else if (item.cantidad > item.stock) {
                    Text("Solo quedan ${item.stock}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
            // Botones para cambiar la cantidad (UC-05)
            IconButton(onClick = onRestar) { Text("−", style = MaterialTheme.typography.titleLarge) }
            Text("${item.cantidad}", style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onSumar) { Icon(Icons.Filled.Add, contentDescription = "Sumar uno") }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
