package com.dawid.frontend.scanner.controller

import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.dawid.frontend.scanner.view.DetectedBarcode
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage


class MlKitBarcodeAnalyzer(
    private val onDetected: (DetectedBarcode, Int, Int) -> Unit
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient()

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        Log.d("SCANNER", "Analyzer działa każdą klatkę")
        val mediaImage = imageProxy.image ?: return imageProxy.close()

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        val imageWidth = mediaImage.width
        val imageHeight = mediaImage.height

        scanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                Log.d("SCANNER", "Wykryto: ${barcodes.size} kodów")
                for (barcode in barcodes) {
                    val value = barcode.rawValue
                    val box = barcode.boundingBox

                    if (value != null && box != null) {
                        onDetected(
                            DetectedBarcode(value, box),
                            imageWidth,
                            imageHeight
                        )
                    }
                }
            }
            .addOnCompleteListener { imageProxy.close() }
    }
}

