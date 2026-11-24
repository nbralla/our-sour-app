package cl.nbsm.oursour.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.model.RecetaCompatible
import cl.nbsm.oursour.ui.theme.Lima
import cl.nbsm.oursour.viewmodel.RecetasViewModel

// UC-02: Buscar recetas compatibles
@Composable
fun RecetasScreen(
    onVerReceta: (Int) -> Unit,
    onDeclararIngredientes: () -> Unit,
    onVerTienda: () -> Unit,
    recetasViewModel: RecetasViewModel = viewModel()
) {
    // Se ejecuta cada vez que se entra a la pantalla: busca con los ingredientes guardados
    LaunchedEffect(Unit) {
        recetasViewModel.buscar()
    }

    when {
        recetasViewModel.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        recetasViewModel.error != null -> MensajeVacio(
            titulo = "No pudimos buscar recetas",
            texto = recetasViewModel.error ?: "",
            boton = "Reintentar",
            onClick = { recetasViewModel.buscar() }
        )

        // Sin ingredientes declarados no se puede buscar («include» de UC-01)
        recetasViewModel.cantidadDeclarados == 0 -> MensajeVacio(
            titulo = "Aún no declaras ingredientes",
            texto = "Cuéntanos qué tienes en casa para mostrarte recetas.",
            boton = "Declarar ingredientes",
            onClick = onDeclararIngredientes
        )

        // Flujo alternativo de UC-02: sin coincidencias, se sugieren productos Our Sour
        recetasViewModel.resultados.isEmpty() -> MensajeVacio(
            titulo = "No encontramos recetas",
            texto = "Con esos ingredientes no hay coincidencias. Prueba sumando un mix Our Sour.",
            boton = "Ver productos Our Sour",
            onClick = onVerTienda
        )

        else -> LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "${recetasViewModel.resultados.size} recetas con tus ${recetasViewModel.cantidadDeclarados} ingredientes",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Solo las que puedo preparar ya", modifier = Modifier.weight(1f))
                    Switch(
                        checked = recetasViewModel.soloCompletas,
                        onCheckedChange = { recetasViewModel.cambiarSoloCompletas(it) }
                    )
                }
            }
            items(recetasViewModel.visibles) { resultado ->
                TarjetaReceta(resultado = resultado, onClick = { onVerReceta(resultado.receta.id) })
            }
            item { Spacer(Modifier.width(8.dp)) }
        }
    }
}

@Composable
private fun TarjetaReceta(resultado: RecetaCompatible, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Tipo en letra pequeña arriba del título (más limpio que un chip)
            Text(
                text = resultado.receta.tipo.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = resultado.receta.titulo, style = MaterialTheme.typography.titleLarge)
            LinearProgressIndicator(
                progress = { resultado.porcentaje / 100f },
                color = Lima,
                trackColor = MaterialTheme.colorScheme.outline,
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
            )
            if (resultado.completa) {
                Text("✓ Tienes todo para prepararla", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
            } else {
                Text(
                    text = "Te falta: " + resultado.faltantes.joinToString { it.nombre },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

// Mensaje centrado con un botón (estados vacíos)
@Composable
fun MensajeVacio(titulo: String, texto: String, boton: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(texto, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 12.dp))
        Button(onClick = onClick) { Text(boton) }
    }
}

// Variante con botón secundario, usada en otras pantallas
@Composable
fun BotonSecundario(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // Texto y borde con el color del contenido, para que se lean bien en modo día y noche
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
    ) { Text(texto) }
}
