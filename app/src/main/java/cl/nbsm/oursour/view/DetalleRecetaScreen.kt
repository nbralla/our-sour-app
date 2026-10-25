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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import cl.nbsm.oursour.viewmodel.DetalleRecetaViewModel

// UC-03: Ver detalle de receta  +  UC-04: Agregar producto al carro
@Composable
fun DetalleRecetaScreen(
    recetaId: Int,
    onVerCarro: () -> Unit,
    onVerTienda: () -> Unit,
    detalleViewModel: DetalleRecetaViewModel = viewModel()
) {
    val context = LocalContext.current

    // Carga la receta cuando se abre la pantalla (o si cambia el id)
    LaunchedEffect(recetaId) {
        detalleViewModel.cargar(recetaId)
    }
    // Muestra un Toast cada vez que el ViewModel deja un mensaje
    LaunchedEffect(detalleViewModel.mensaje) {
        detalleViewModel.mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            detalleViewModel.limpiarMensaje()
        }
    }

    val detalle = detalleViewModel.detalle
    if (detalle == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val receta = detalle.receta

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = receta.titulo,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            AssistChip(onClick = {}, label = { Text(receta.tipo) })
        }
        Text(receta.descripcion)
        Text(
            text = "Tienes ${detalle.disponibles} de ${detalle.total} ingredientes (${detalle.porcentaje}%)",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        // Ingredientes: ✓ si el usuario lo tiene, ✗ si le falta
        Text("Ingredientes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        receta.ingredientes.forEach { linea ->
            val tengo = linea.ingredienteId in detalleViewModel.declarados
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (tengo) Icons.Filled.CheckCircle else Icons.Filled.Close,
                    contentDescription = if (tengo) "Lo tienes" else "Te falta",
                    tint = if (tengo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "  ${detalleViewModel.ingrediente(linea.ingredienteId)?.nombre ?: "?"}",
                    modifier = Modifier.weight(1f)
                )
                Text(linea.cantidad, style = MaterialTheme.typography.bodySmall)
            }
        }

        HorizontalDivider()

        Text("Preparación", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        receta.pasos.forEachIndexed { indice, paso ->
            Text("${indice + 1}. $paso")
        }

        HorizontalDivider()

        // Producto Our Sour asociado a la receta
        val producto = detalleViewModel.producto
        if (producto != null) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Text("Producto Our Sour de esta receta", style = MaterialTheme.typography.labelLarge)
                    Text(producto.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(producto.descripcion, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "${formatearPrecio(producto.precio)}  ·  Stock: ${producto.stock}",
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    if (producto.activo && producto.stock > 0) {
                        // UC-04: paso opcional («extend»)
                        Button(
                            onClick = { detalleViewModel.agregarAlCarro() },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp)
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                            Text("  Agregar al carro")
                        }
                        BotonSecundario("Ir al carro", onVerCarro, Modifier.fillMaxWidth())
                    } else {
                        // Flujo alternativo de UC-04: sin stock, se sugieren otros productos
                        Text("Sin stock por ahora", color = MaterialTheme.colorScheme.error)
                        BotonSecundario("Ver otros productos", onVerTienda, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
