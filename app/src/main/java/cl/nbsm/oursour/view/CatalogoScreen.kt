package cl.nbsm.oursour.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.viewmodel.ProductoViewModel

// Tienda: catálogo de productos activos para el consumidor
@Composable
fun CatalogoScreen(
    onVerProducto: (Int) -> Unit,
    productoViewModel: ProductoViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        productoViewModel.cargarCatalogo()
    }

    productoViewModel.error?.let {
        MensajeVacio("No pudimos cargar la tienda", it, "Reintentar") { productoViewModel.cargarCatalogo() }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Productos Our Sour",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        items(productoViewModel.productos) { producto ->
            Card(modifier = Modifier.fillMaxWidth().clickable { onVerProducto(producto.id) }) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(producto.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(producto.descripcion, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = formatearPrecio(producto.precio),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    if (producto.stock == 0) {
                        Text("Sin stock", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
