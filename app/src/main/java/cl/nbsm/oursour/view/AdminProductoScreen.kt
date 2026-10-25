package cl.nbsm.oursour.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.viewmodel.AdminCatalogoViewModel

// UC-07: formulario para crear (productoId = 0) o editar un producto
@Composable
fun AdminProductoScreen(
    productoId: Int,
    onGuardado: () -> Unit,
    adminViewModel: AdminCatalogoViewModel = viewModel()
) {
    LaunchedEffect(productoId) {
        adminViewModel.cargarParaEditar(productoId)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (productoId == 0) "Nuevo producto" else "Editar producto",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = adminViewModel.nombre,
            onValueChange = { adminViewModel.cambiarNombre(it) },
            label = { Text("Nombre comercial") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = adminViewModel.descripcion,
            onValueChange = { adminViewModel.cambiarDescripcion(it) },
            label = { Text("Descripción") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = adminViewModel.precio,
            onValueChange = { adminViewModel.cambiarPrecio(it) },
            label = { Text("Precio (CLP)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = adminViewModel.stock,
            onValueChange = { adminViewModel.cambiarStock(it) },
            label = { Text("Stock simulado") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Producto activo", modifier = Modifier.weight(1f))
            Switch(checked = adminViewModel.activo, onCheckedChange = { adminViewModel.cambiarActivo(it) })
        }

        adminViewModel.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = { adminViewModel.guardar(onGuardado) },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp)
        ) {
            Text("Guardar")
        }
    }
}
