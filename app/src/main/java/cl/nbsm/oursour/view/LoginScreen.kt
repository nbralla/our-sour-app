package cl.nbsm.oursour.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.model.Usuario
import cl.nbsm.oursour.viewmodel.LoginViewModel

@Composable // indica que la función dibuja una parte de la pantalla
fun LoginScreen(
    accionTema: @Composable () -> Unit,
    onLoginExitoso: (Usuario) -> Unit,
    onIrARegistro: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .imePadding()            // sube el contenido cuando aparece el teclado
            .verticalScroll(rememberScrollState())
    ) {
        // Franja negra con el logo (como el encabezado del sitio web)
        EncabezadoMarca(accion = accionTema)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp).navigationBarsPadding()
        ) {
            Text(
                text = "Iniciar sesión",
                style = MaterialTheme.typography.displaySmall // fina, como "Recetas" en el sitio
            )
            Text(
                text = "Descubre qué cóctel puedes preparar con lo que tienes en casa.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
            OutlinedTextField(
                value = loginViewModel.correo,
                onValueChange = { loginViewModel.cambiarCorreo(it) },
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            ) // cajita de texto correo
            OutlinedTextField(
                value = loginViewModel.contrasena,
                onValueChange = { loginViewModel.cambiarContrasena(it) },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(), // muestra ••••
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) // cajita de texto contraseña

            // Mensaje de error (solo se dibuja si hay error)
            loginViewModel.error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }

            Button(
                onClick = { loginViewModel.iniciarSesion(onLoginExitoso) },
                enabled = !loginViewModel.cargando,
                modifier = Modifier.padding(top = 16.dp).fillMaxWidth().height(52.dp)
            ) {
                if (loginViewModel.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(text = "Ingresar")
                }
            }
            TextButton(onClick = onIrARegistro) {
                Text("¿No tienes cuenta? Regístrate", color = MaterialTheme.colorScheme.secondary)
            }

            // Cuentas ficticias de prueba (se crean solas la primera vez)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cuentas de prueba", fontWeight = FontWeight.SemiBold)
                    Text("Administrador: admin@admin.cl / admin1234", style = MaterialTheme.typography.bodyMedium)
                    Text("Consumidor: nicolas@duocuc.cl / demo1234", style = MaterialTheme.typography.bodyMedium)
                    Text("Consumidor: sergio@duocuc.cl / demo1234", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
