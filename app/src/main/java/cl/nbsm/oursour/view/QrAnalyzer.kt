package cl.nbsm.oursour.view

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

// Recibe cada imagen de la cámara (CameraX) y le pregunta a ML Kit si hay un código QR.
// Cuando encuentra uno, llama a onCodigoLeido con el texto del QR.
class QrAnalyzer(private val onCodigoLeido: (String) -> Unit) : ImageAnalysis.Analyzer {

    // Escáner de ML Kit configurado para leer solo códigos QR
    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    )

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }
        val imagen = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        scanner.process(imagen)
            .addOnSuccessListener { codigos ->
                codigos.firstOrNull()?.rawValue?.let { onCodigoLeido(it) }
            }
            .addOnCompleteListener {
                imageProxy.close() // libera la imagen para que llegue la siguiente
            }
    }
}
