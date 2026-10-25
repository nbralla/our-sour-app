package cl.nbsm.oursour

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.navigation.AppNavigation
import cl.nbsm.oursour.ui.theme.OurSourTheme
import cl.nbsm.oursour.viewmodel.TemaViewModel

// Única Activity de la app: carga el tema (día/noche) y la navegación. Todas las pantallas son @Composable.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Íconos claros en la barra de estado: el encabezado de la app es negro en ambos modos
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val temaViewModel: TemaViewModel = viewModel()
            // Si el usuario no ha elegido, se usa el modo del sistema
            val oscuro = temaViewModel.modoOscuro ?: isSystemInDarkTheme()

            OurSourTheme(oscuro = oscuro) {
                AppNavigation(
                    modoOscuro = oscuro,
                    onCambiarModo = { temaViewModel.cambiarModo(!oscuro) }
                )
            }
        }
    }
}
