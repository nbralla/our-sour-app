package cl.nbsm.oursour.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Esquema de colores de la marca. Los botones principales son negros (como el encabezado
// del sitio) y el verde lima se usa para destacar (barras de progreso, íconos, selección).
private val OurSourColors = lightColorScheme(
    primary = Negro,
    onPrimary = Blanco,
    primaryContainer = Limon,          // botón flotante "Nuevo producto"
    onPrimaryContainer = Negro,
    secondary = LimaOscuro,            // textos y elementos destacados en verde
    onSecondary = Blanco,
    secondaryContainer = Limon,        // chips marcados, pestaña activa, tarjetas destacadas
    onSecondaryContainer = Negro,
    tertiary = Coral,
    onTertiary = Blanco,
    background = Blanco,
    onBackground = Grafito,
    surface = Blanco,
    onSurface = Grafito,
    surfaceVariant = GrisLinea,        // distinto de las tarjetas para que su texto sea negro
    onSurfaceVariant = GrisTexto,
    surfaceContainerLowest = Blanco,
    surfaceContainerLow = Blanco,
    surfaceContainer = GrisFondo,
    surfaceContainerHigh = GrisFondo,
    surfaceContainerHighest = GrisFondo, // fondo de las tarjetas (Card)
    outline = GrisLinea,
    outlineVariant = GrisLinea
)

// La app usa siempre los colores claros de la marca (igual que el sitio web)
@Composable
fun OurSourTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OurSourColors,
        typography = Typography,
        content = content
    )
}
