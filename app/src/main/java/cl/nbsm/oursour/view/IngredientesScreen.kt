package cl.nbsm.oursour.view

import androidx.compose.ui.Alignment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.viewmodel.IngredientesViewModel

// UC-01: Declarar ingredientes disponibles
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IngredientesScreen(
    onBuscarRecetas: () -> Unit,
    ingredientesViewModel: IngredientesViewModel = viewModel()
) {
    // Sin conexión con el backend: se explica y se ofrece reintentar
    ingredientesViewModel.error?.let {
        MensajeVacio("No pudimos cargar los ingredientes", it, "Reintentar") { ingredientesViewModel.cargar() }
        return
    }
    // Mientras llega el catálogo de ingredientes del backend
    if (ingredientesViewModel.ingredientes.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
        // Lista con scroll: buscador + una sección por categoría
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "¿Qué tienes en casa?",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    text = "Marca tus ingredientes y te mostramos qué puedes preparar.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = ingredientesViewModel.busqueda,
                    onValueChange = { ingredientesViewModel.cambiarBusqueda(it) },
                    label = { Text("Buscar ingrediente") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
            items(ingredientesViewModel.categorias) { categoria ->
                val lista = ingredientesViewModel.ingredientesDe(categoria)
                if (lista.isNotEmpty()) {
                    Column {
                        Text(text = categoria, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        // FlowRow acomoda los chips en varias filas según el ancho de la pantalla
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            lista.forEach { ingrediente ->
                                val marcado = ingrediente.id in ingredientesViewModel.seleccionados
                                FilterChip(
                                    selected = marcado,
                                    onClick = { ingredientesViewModel.alternar(ingrediente.id) },
                                    label = { Text(ingrediente.nombre) },
                                    leadingIcon = if (marcado) {
                                        { Icon(Icons.Filled.Check, contentDescription = null) }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }
        }

        // Barra fija abajo con el contador y los botones
        Surface(tonalElevation = 3.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { ingredientesViewModel.limpiar() },
                    enabled = ingredientesViewModel.seleccionados.isNotEmpty(),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Limpiar")
                }
                // Precondición de UC-02: necesita al menos un ingrediente
                Button(
                    onClick = { ingredientesViewModel.guardarYBuscar(onBuscarRecetas) },
                    enabled = ingredientesViewModel.seleccionados.isNotEmpty(),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Ver recetas (${ingredientesViewModel.seleccionados.size})")
                }
            }
        }
    }
}
