package cl.nbsm.oursour.view

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.dp

// Botón de compra con contador (UC-04):
//  - si el producto no está en el carro: botón "Agregar al carro"
//  - si ya está: selector  −  2 en tu carro  +
@Composable
fun BotonCarro(
    cantidad: Int,
    stock: Int,
    onAgregar: () -> Unit,
    onQuitar: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (cantidad == 0) {
        Button(onClick = onAgregar, modifier = modifier.fillMaxWidth().height(52.dp)) {
            Icon(Icons.Filled.ShoppingCart, contentDescription = null)
            Text("  Agregar al carro")
        }
    } else {
        // Surface = fondo redondeado con el color de los botones
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = modifier.fillMaxWidth().height(52.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onQuitar) {
                    Icon(Icons.Filled.Remove, contentDescription = "Quitar uno")
                }
                Text(
                    text = "$cantidad en tu carro",
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                // No deja pasar del stock simulado
                IconButton(onClick = onAgregar, enabled = cantidad < stock) {
                    Icon(Icons.Filled.Add, contentDescription = "Agregar uno")
                }
            }
        }
    }
}
