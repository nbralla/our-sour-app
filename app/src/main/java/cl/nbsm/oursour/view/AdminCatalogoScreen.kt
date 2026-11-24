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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.viewmodel.AdminCatalogoViewModel

// UC-07: Gestionar catálogo de productos (lista)
@Composable
fun AdminCatalogoScreen(
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit,
    adminViewModel: AdminCatalogoViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        adminViewModel.cargar()
    }

    adminViewModel.errorLista?.let {
        MensajeVacio("No pudimos cargar el catálogo", it, "Reintentar") { adminViewModel.cargar() }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "${adminViewModel.productos.size} productos",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            items(adminViewModel.productos) { producto ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(producto.nombre, fontWeight = FontWeight.Bold)
                            Text("${formatearPrecio(producto.precio)}  ·  Stock: ${producto.stock}")
                            Text(
                                text = if (producto.activo) "Activo" else "Dado de baja",
                                color = if (producto.activo) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        // Switch = baja lógica / reactivar
                        Switch(checked = producto.activo, onCheckedChange = { adminViewModel.alternarActivo(producto) })
                        IconButton(onClick = { onEditar(producto.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar")
                        }
                    }
                }
            }
            item { Text(" ", modifier = Modifier.padding(bottom = 64.dp)) } // espacio para el botón flotante
        }

        ExtendedFloatingActionButton(
            onClick = onNuevo,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Nuevo producto") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }
}
