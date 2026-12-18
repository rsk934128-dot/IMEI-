package com.example.data

import android.content.Context
import android.net.Uri
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * Scans a gallery photo (box sticker, invoice, or screenshot) using both
 * offline ML Kit Barcode Scanning and on-device Text Recognition (OCR)
 * to extract all 15-digit IMEI candidates.
 */
object GalleryImeiScanner {

    suspend fun scanImageForImeis(context: Context, imageUri: Uri): Result<List<String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val inputImage = InputImage.fromFilePath(context, imageUri)
                val rawPayloads = mutableListOf<String>()

                // 1. Barcode scan pass
                val barcodeOptions = BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(
                        Barcode.FORMAT_CODE_128,
                        Barcode.FORMAT_CODE_39,
                        Barcode.FORMAT_CODE_93,
                        Barcode.FORMAT_EAN_13,
                        Barcode.FORMAT_UPC_A,
                        Barcode.FORMAT_QR_CODE,
                        Barcode.FORMAT_DATA_MATRIX
                    )
                    .build()
                val barcodeScanner = BarcodeScanning.getClient(barcodeOptions)
                try {
                    val barcodes = barcodeScanner.process(inputImage).awaitTask()
                    barcodes.mapNotNullTo(rawPayloads) { it.rawValue }
                } finally {
                    barcodeScanner.close()
                }

                // 2. OCR text recognition pass (reads printed IMEI text on boxes/receipts/screenshots)
                val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                try {
                    val visionText = textRecognizer.process(inputImage).awaitTask()
                    if (visionText.text.isNotBlank()) {
                        rawPayloads.add(visionText.text)
                    }
                    visionText.textBlocks.forEach { block ->
                        block.lines.forEach { line ->
                            if (line.text.isNotBlank()) {
                                rawPayloads.add(line.text)
                            }
                        }
                    }
                } finally {
                    textRecognizer.close()
                }

                ImeiBarcodeParser.extractAllImeis(rawPayloads)
            }
        }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { ex ->
            if (cont.isActive) cont.resumeWithException(ex)
        }
        addOnCanceledListener {
            cont.cancel()
        }
    }
}
