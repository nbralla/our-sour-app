package cl.nbsm.oursour.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.model.Usuario
import cl.nbsm.oursour.viewmodel.RegistroViewModel

@Composable
fun RegistroScreen(
    accionTema: @Composable () -> Unit,
    onRegistroExitoso: (Usuario) -> Unit,
    onVolver: () -> Unit,
    registroViewModel: RegistroViewModel = viewModel()
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoMarca(accion = accionTema)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp).navigationBarsPadding()
        ) {
            Text(
                text = "Crear cuenta",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            OutlinedTextField(
                value = registroViewModel.nombre,
                onValueChange = { registroViewModel.cambiarNombre(it) },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = registroViewModel.correo,
                onValueChange = { registroViewModel.cambiarCorreo(it) },
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            OutlinedTextField(
                value = registroViewModel.contrasena,
                onValueChange = { registroViewModel.cambiarContrasena(it) },
                label = { Text("Contraseña (mínimo 8 caracteres)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            OutlinedTextField(
                value = registroViewModel.confirmacion,
                onValueChange = { registroViewModel.cambiarConfirmacion(it) },
                label = { Text("Repetir contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )

            // Consentimiento para usar los datos personales (Ley 21.719 y Ley 19.628)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Checkbox(
                    checked = registroViewModel.aceptaPrivacidad,
                    onCheckedChange = { registroViewModel.cambiarAceptaPrivacidad(it) }
                )
                Text("Acepto la ", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "política de privacidad",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { registroViewModel.verPolitica(true) }
                )
            }

            registroViewModel.error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }

            Button(
                onClick = { registroViewModel.registrar(onRegistroExitoso) },
                enabled = !registroViewModel.cargando,
                modifier = Modifier.padding(top = 16.dp).fillMaxWidth().height(52.dp)
            ) {
                Text("Registrarme")
            }
            TextButton(onClick = onVolver) {
                Text("Ya tengo cuenta", color = MaterialTheme.colorScheme.secondary)
            }
        }
    }

    if (registroViewModel.mostrarPolitica) {
        AlertDialog(
            onDismissRequest = { registroViewModel.verPolitica(false) },
            title = { Text("Política de privacidad") },
            text = { Text(POLITICA_PRIVACIDAD) },
            confirmButton = { TextButton(onClick = { registroViewModel.verPolitica(false) }) { Text("Entendido") } }
        )
    }
}

// Texto breve basado en la Ley 19.628 (vida privada) y la Ley 21.719 (protección de datos personales)
private const val POLITICA_PRIVACIDAD =
    "• Usamos tu nombre y correo solo para tu cuenta en esta app.\n" +
        "• Tu contraseña se guarda cifrada.\n" +
        "• Las métricas de búsqueda son anónimas: no registran quién buscó.\n" +
        "• No compartimos tus datos con terceros.\n" +
        "• Puedes eliminar tu cuenta y tus datos desde \"Mi cuenta\".\n" +
        "Este es un MVP académico (Duoc UC) con datos ficticios."
