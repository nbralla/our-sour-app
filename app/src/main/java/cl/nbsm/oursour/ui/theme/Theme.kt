package cl.nbsm.oursour.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Modo día: botones negros (como el encabezado del sitio) y verde lima para destacar
private val ColoresDia = lightColorScheme(
    primary = Negro,
    onPrimary = Blanco,
    primaryContainer = Limon,          // botón flotante "Nuevo producto"
    onPrimaryContainer = Negro,
    secondary = LimaOscuro,            // textos destacados en verde
    onSecondary = Blanco,
    secondaryContainer = Limon,        // chips marcados y tarjetas destacadas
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

// Modo noche: fondo casi negro y botones verde lima con texto negro
private val ColoresNoche = darkColorScheme(
    primary = Lima,
    onPrimary = Negro,
    primaryContainer = Limon,
    onPrimaryContainer = Negro,
    secondary = Lima,
    onSecondary = Negro,
    secondaryContainer = LimonNoche,
    onSecondaryContainer = Limon,
    tertiary = CoralClaro,
    onTertiary = Negro,
    background = FondoNoche,
    onBackground = TextoNoche,
    surface = FondoNoche,
    onSurface = TextoNoche,
    surfaceVariant = LineaNoche,
    onSurfaceVariant = TextoSuaveNoche,
    surfaceContainerLowest = FondoNoche,
    surfaceContainerLow = FondoNoche,
    surfaceContainer = TarjetaNoche,
    surfaceContainerHigh = TarjetaNoche,
    surfaceContainerHighest = TarjetaNoche,
    outline = LineaNoche,
    outlineVariant = LineaNoche
)

// "oscuro" viene de TemaViewModel: el usuario lo cambia con el botón ☀/☾
@Composable
fun OurSourTheme(oscuro: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (oscuro) ColoresNoche else ColoresDia,
        typography = Typography,
        content = content
    )
}
