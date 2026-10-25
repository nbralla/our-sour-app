package cl.nbsm.oursour.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.nbsm.oursour.ui.theme.Blanco
import cl.nbsm.oursour.ui.theme.Lima
import cl.nbsm.oursour.ui.theme.Limon
import cl.nbsm.oursour.ui.theme.Negro

// Rodaja de limón (media luna) dibujada con Canvas: cáscara verde lima y tres gajos.
// "fondo" es el color que separa la cáscara de los gajos (negro sobre el encabezado).
@Composable
fun LogoLimon(modifier: Modifier = Modifier, fondo: Color = Negro) {
    Canvas(modifier = modifier.aspectRatio(2f)) {
        val radio = size.width / 2f
        val centro = Offset(size.width / 2f, 0f)

        // Dibuja un sector circular (como un trozo de pizza) desde el centro
        fun sector(color: Color, r: Float, inicio: Float, barrido: Float) = drawArc(
            color = color,
            startAngle = inicio,
            sweepAngle = barrido,
            useCenter = true,
            topLeft = Offset(centro.x - r, centro.y - r),
            size = Size(r * 2, r * 2)
        )

        // En Compose el ángulo 0 es "las 3 en punto" y crece en sentido horario:
        // de 0° a 180° es la mitad de abajo del círculo.
        sector(Lima, radio, 0f, 180f)          // cáscara
        sector(fondo, radio * 0.86f, 0f, 180f) // línea entre cáscara y pulpa
        val separacion = 9f
        val gajo = (180f - separacion * 4) / 3
        for (i in 0 until 3) {
            sector(Limon, radio * 0.80f, separacion + i * (gajo + separacion), gajo)
        }
    }
}

// Franja negra con el logo, igual que el encabezado del sitio web (login y registro).
// statusBarsPadding() deja espacio para la barra de estado, que queda sobre el negro.
@Composable
fun EncabezadoMarca() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Negro)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        contentAlignment = Alignment.Center
    ) {
        MarcaOurSour()
    }
}

// Logo completo: rodaja + "OUR SOUR" + "by Alma de Asís", como en el encabezado del sitio
@Composable
fun MarcaOurSour(anchoLimon: Dp = 96.dp, tamanoTexto: Int = 30) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        LogoLimon(modifier = Modifier.width(anchoLimon))
        Spacer(Modifier.width(12.dp))
        Column {
            // Un solo texto en dos líneas con interlineado ajustado, como el logo del sitio
            Text(
                text = "OUR\nSOUR",
                color = Blanco,
                fontSize = tamanoTexto.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (tamanoTexto * 0.95).sp,
                style = TextStyle(lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both))
            )
            Text("by Alma de Asís", color = Blanco, fontSize = (tamanoTexto / 2.4).sp)
        }
    }
}
