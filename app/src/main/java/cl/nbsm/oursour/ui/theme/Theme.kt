package cl.nbsm.oursour.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VerdeClaro,
    onPrimary = VerdeOscuro,
    primaryContainer = VerdeOurSour,
    secondary = AmarilloCitrico,
    onSecondary = CafeOscuro,
    secondaryContainer = Mostaza,
    onSecondaryContainer = AmarilloSuave,
    tertiary = CoralClaro
)

private val LightColorScheme = lightColorScheme(
    primary = VerdeOurSour,
    onPrimary = Color.White,
    primaryContainer = VerdeSuave,          // botón flotante "Nuevo producto"
    onPrimaryContainer = VerdeOscuro,
    secondary = Mostaza,                    // texto de la pestaña seleccionada
    onSecondary = Color.White,
    secondaryContainer = AmarilloSuave,     // chips marcados, pestaña activa, tarjetas destacadas
    onSecondaryContainer = CafeOscuro,
    tertiary = Coral,                       // ingredientes que faltan
    background = Crema,
    surface = Crema,
    surfaceVariant = CremaMaxima,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CremaBaja,
    surfaceContainer = CremaMedia,          // barra inferior
    surfaceContainerHigh = CremaAlta,
    surfaceContainerHighest = CremaMaxima   // tarjetas (Card)
)

// Sin colores dinámicos: así la app siempre muestra los colores de la marca
@Composable
fun OurSourTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
