package cl.nbsm.oursour

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cl.nbsm.oursour.ui.theme.OurSourTheme
import cl.nbsm.oursour.view.AppNavigation

// Única Activity de la app: carga el tema y la navegación. Todas las pantallas son @Composable.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OurSourTheme {
                AppNavigation()
            }
        }
    }
}
