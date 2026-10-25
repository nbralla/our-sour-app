package cl.nbsm.oursour.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import cl.nbsm.oursour.R
import cl.nbsm.oursour.ui.theme.Negro

// Logos oficiales descargados del sitio de Our Sour (res/drawable-nodpi):
//   logo_limon.png    -> solo la rodaja de limón
//   logo_our_sour.png -> limón + "OUR SOUR by Alma de Asís" en blanco (va sobre fondo negro)

@Composable
fun LogoLimon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.logo_limon),
        contentDescription = "Logo Our Sour",
        modifier = modifier
    )
}

@Composable
fun MarcaOurSour(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.logo_our_sour),
        contentDescription = "Our Sour by Alma de Asís",
        modifier = modifier
    )
}

// Franja negra con el logo, igual que el encabezado del sitio web (login y registro).
// "accion" permite poner un botón arriba a la derecha (el de modo día/noche).
@Composable
fun EncabezadoMarca(accion: @Composable () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Negro)
            .statusBarsPadding() // deja espacio para la barra de estado, que queda sobre el negro
    ) {
        MarcaOurSour(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 40.dp)
                .width(260.dp)
        )
        Box(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
            accion()
        }
    }
}
