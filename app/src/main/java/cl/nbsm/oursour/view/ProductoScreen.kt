package cl.nbsm.oursour.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.viewmodel.ProductoViewModel

// Detalle de un producto: se abre desde la tienda o al escanear el QR de una botella
@Composable
fun ProductoScreen(
    productoId: Int,
    onVerReceta: (Int) -> Unit,
    onVerCarro: () -> Unit,
    productoViewModel: ProductoViewModel = viewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(productoId) {
        productoViewModel.cargarProducto(productoId)
    }
    LaunchedEffect(productoViewModel.mensaje) {
        productoViewModel.mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            productoViewModel.limpiarMensaje()
        }
    }

    productoViewModel.error?.let {
        MensajeVacio("No pudimos cargar el producto", it, "Reintentar") { productoViewModel.cargarProducto(productoId) }
        return
    }
    val producto = productoViewModel.producto
    if (producto == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(producto.nombre, style = MaterialTheme.typography.headlineMedium)
        Text(producto.descripcion)
        Text(
            text = formatearPrecio(producto.precio),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text("Stock disponible: ${producto.stock}")

        if (producto.activo && producto.stock > 0) {
            BotonCarro(
                cantidad = productoViewModel.cantidadEnCarro,
                stock = producto.stock,
                onAgregar = { productoViewModel.agregarAlCarro(producto.id) },
                onQuitar = { productoViewModel.quitarDelCarro(producto.id) }
            )
            BotonSecundario("Ir al carro", onVerCarro, Modifier.fillMaxWidth())
        } else {
            Text("Producto sin stock o no disponible", color = MaterialTheme.colorScheme.error)
        }

        val recetas = productoViewModel.recetas
        if (recetas.isNotEmpty()) {
            Text("Recetas con este producto", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            recetas.forEach { receta ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onVerReceta(receta.id) }) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(receta.titulo, fontWeight = FontWeight.Bold)
                        Text(receta.descripcion, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
