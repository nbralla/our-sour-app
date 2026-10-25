package cl.nbsm.oursour.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import cl.nbsm.oursour.R

// Jost: la tipografía geométrica del sitio web de Our Sour (archivo res/font/jost.ttf).
// Es una fuente "variable": un solo archivo trae todos los grosores.
@OptIn(ExperimentalTextApi::class)
val Jost = FontFamily(
    Font(R.font.jost, FontWeight.Light, variationSettings = FontVariation.Settings(FontVariation.weight(300))),
    Font(R.font.jost, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.jost, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.jost, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.jost, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

private val base = Typography()

// Todos los estilos de Material 3 con la fuente Jost. Los títulos grandes van en Light,
// como el título "Recetas" del sitio.
val Typography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = Jost, fontWeight = FontWeight.Light),
    displayMedium = base.displayMedium.copy(fontFamily = Jost, fontWeight = FontWeight.Light),
    displaySmall = base.displaySmall.copy(fontFamily = Jost, fontWeight = FontWeight.Light),
    headlineLarge = base.headlineLarge.copy(fontFamily = Jost, fontWeight = FontWeight.Light),
    headlineMedium = base.headlineMedium.copy(fontFamily = Jost, fontWeight = FontWeight.Light),
    headlineSmall = base.headlineSmall.copy(fontFamily = Jost, fontWeight = FontWeight.Normal),
    titleLarge = base.titleLarge.copy(fontFamily = Jost, fontWeight = FontWeight.Medium),
    titleMedium = base.titleMedium.copy(fontFamily = Jost, fontWeight = FontWeight.Medium),
    titleSmall = base.titleSmall.copy(fontFamily = Jost),
    bodyLarge = base.bodyLarge.copy(fontFamily = Jost),
    bodyMedium = base.bodyMedium.copy(fontFamily = Jost),
    bodySmall = base.bodySmall.copy(fontFamily = Jost),
    labelLarge = base.labelLarge.copy(fontFamily = Jost, fontWeight = FontWeight.SemiBold),
    labelMedium = base.labelMedium.copy(fontFamily = Jost),
    labelSmall = base.labelSmall.copy(fontFamily = Jost)
)
