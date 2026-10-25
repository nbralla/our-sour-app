package cl.nbsm.oursour.view

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.nbsm.oursour.viewmodel.QrViewModel

// Lector de códigos QR con la cámara del dispositivo
@Composable
fun EscanerQrScreen(
    onCodigoValido: (String) -> Unit,
    qrViewModel: QrViewModel = viewModel()
) {
    val context = LocalContext.current

    // ¿Ya tenemos permiso de cámara?
    var tienePermiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    // Lanzador que muestra el diálogo del sistema para pedir el permiso
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        tienePermiso = concedido
    }
    LaunchedEffect(Unit) {
        qrViewModel.reiniciar()
        if (!tienePermiso) pedirPermiso.launch(Manifest.permission.CAMERA)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Apunta al código QR de una botella o receta Our Sour",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        if (tienePermiso) {
            VistaCamara(
                onCodigoLeido = { texto ->
                    qrViewModel.procesarLectura(texto)?.let { ruta -> onCodigoValido(ruta) }
                },
                modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp))
            )
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Necesitamos permiso para usar la cámara.")
                    Button(
                        onClick = { pedirPermiso.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.padding(top = 8.dp)
                    ) { Text("Dar permiso") }
                }
            }
        }

        qrViewModel.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        // Alternativa sin cámara: escribir el código que viene bajo el QR
        Text("¿No puedes escanear? Escribe el código:", modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = qrViewModel.codigoManual,
                onValueChange = { qrViewModel.cambiarCodigoManual(it) },
                label = { Text("Ej: OURSOUR-P-1") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                qrViewModel.interpretar(qrViewModel.codigoManual)?.let { ruta -> onCodigoValido(ruta) }
            }) { Text("Ir") }
        }
    }
}

// Muestra la vista previa de la cámara y analiza cada imagen con QrAnalyzer.
// AndroidView permite usar una vista clásica de Android (PreviewView) dentro de Compose.
@Composable
private fun VistaCamara(onCodigoLeido: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val proveedorFuturo = remember { ProcessCameraProvider.getInstance(context) }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                proveedorFuturo.addListener({
                    val proveedor = proveedorFuturo.get()
                    // 1) Vista previa: lo que ve la cámara se dibuja en previewView
                    val preview = Preview.Builder().build()
                    preview.setSurfaceProvider(previewView.surfaceProvider)
                    // 2) Análisis: cada imagen pasa por ML Kit para buscar un QR
                    val analisis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    analisis.setAnalyzer(ContextCompat.getMainExecutor(ctx), QrAnalyzer(onCodigoLeido))
                    // 3) Se conectan a la cámara trasera, ligadas al ciclo de vida de la pantalla
                    try {
                        proveedor.unbindAll()
                        proveedor.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analisis)
                    } catch (e: Exception) {
                        // Si no hay cámara trasera (algunos emuladores), se usa la frontal
                        proveedor.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analisis)
                    }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            }
        )
    }

    // Al salir de la pantalla se libera la cámara
    DisposableEffect(Unit) {
        onDispose {
            if (proveedorFuturo.isDone) proveedorFuturo.get().unbindAll()
        }
    }
}
