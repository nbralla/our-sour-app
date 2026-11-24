package cl.nbsm.oursour.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// UC-06, paso 4: confirmación de que el pedido simulado se generó
@Composable
fun PedidoConfirmadoScreen(
    pedidoId: Int,
    onVerPedidos: () -> Unit,
    onSeguirExplorando: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(96.dp)
        )
        Text("¡Pedido #$pedidoId generado!", style = MaterialTheme.typography.headlineMedium)
        Text(
            // El pago se procesa por eventos en el backend (Saga): en segundos el pedido pasa a "En preparación"
            text = "Estamos confirmando tu pago. Sigue el estado del pedido en \"Mis pedidos\".",
            textAlign = TextAlign.Center
        )
        Button(onClick = onVerPedidos, modifier = Modifier.fillMaxWidth()) { Text("Ver mis pedidos") }
        BotonSecundario("Seguir explorando recetas", onSeguirExplorando, Modifier.fillMaxWidth())
    }
}
