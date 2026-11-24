package cl.nbsm.oursour.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.model.Usuario
import cl.nbsm.oursour.viewmodel.CuentaViewModel

// Mi cuenta: datos del usuario, cerrar sesión y eliminar la cuenta (Ley 19.628 y Ley 21.719)
@Composable
fun CuentaScreen(
    onCerrarSesion: () -> Unit,
    cuentaViewModel: CuentaViewModel = viewModel()
) {
    val usuario = cuentaViewModel.usuario ?: return
    val esConsumidor = usuario.rol == Usuario.ROL_CONSUMIDOR

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(usuario.nombre, style = MaterialTheme.typography.headlineMedium)
        Text(usuario.correo, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tus datos", fontWeight = FontWeight.SemiBold)
                Text(
                    "Solo pedimos tu nombre, tu correo y una contraseña, que el servidor guarda cifrada. " +
                        "Las métricas de búsqueda son anónimas: no registran quién buscó.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Puedes eliminar tu cuenta cuando quieras (Ley 19.628 y Ley 21.719).",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Button(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Cerrar sesión")
        }

        // El administrador de prueba no se puede eliminar
        if (esConsumidor) {
            TextButton(
                onClick = { cuentaViewModel.pedirConfirmacion(true) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Eliminar mi cuenta y mis datos", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (cuentaViewModel.confirmarEliminacion) {
        AlertDialog(
            onDismissRequest = { cuentaViewModel.pedirConfirmacion(false) },
            title = { Text("¿Eliminar tu cuenta?") },
            text = {
                Column {
                    Text("Se borrarán tu cuenta, tus direcciones, tu carro y tus ingredientes guardados. " +
                        "Tus pedidos quedan sin tu dirección ni tus datos. No se puede deshacer.")
                    cuentaViewModel.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                }
            },
            confirmButton = {
                Button(
                    onClick = { cuentaViewModel.eliminarCuenta(onCerrarSesion) },
                    enabled = !cuentaViewModel.eliminando,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { cuentaViewModel.pedirConfirmacion(false) }) { Text("Cancelar") }
            }
        )
    }
}
