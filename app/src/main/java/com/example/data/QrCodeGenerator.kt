package com.example.data

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates crisp, scannable QR code bitmaps and compact text payloads
 * for verification PNG report cards and printable GD PDF documents.
 */
object QrCodeGenerator {

    fun generateQrBitmap(content: String, sizePx: Int = 260): Bitmap? {
        if (content.isBlank() || sizePx <= 0) return null
        return runCatching {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 1
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val width = matrix.width
            val height = matrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (matrix.get(x, y)) Color.parseColor("#0B3B3C") else Color.WHITE
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        }.getOrNull()
    }

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun buildSingleImeiPayload(result: ImeiAnalysisResult): String = buildString {
        appendLine("IMEI CHECKER REPORT")
        appendLine("IMEI: ${result.cleanedDigits}")
        appendLine("LUHN: ${if (result.isLuhnValid) "VALID" else "INVALID"}")
        appendLine("TAC: ${result.tac} | SNR: ${result.snr} | CD: ${result.actualCheckDigit ?: ""}")
        appendLine("RBI: ${result.rbiCode}")
        append("DATE: ${todayIso()}")
    }

    fun buildBoxMatchPayload(report: BoxMatchReport): String = buildString {
        appendLine("IMEI CHECKER BOX MATCH")
        appendLine("VERDICT: ${report.verdict.name}")
        appendLine("P1: ${report.phoneImei1} | B1: ${report.boxImei1}")
        if (report.phoneImei2.isNotBlank() || report.boxImei2.isNotBlank()) {
            appendLine("P2: ${report.phoneImei2.ifBlank { "-" }} | B2: ${report.boxImei2.ifBlank { "-" }}")
        }
        append("DATE: ${todayIso()}")
    }

    fun buildPhoneRecordPayload(record: PhoneRecord): String = buildString {
        appendLine("IMEI CHECKER GD RECORD")
        appendLine("DEVICE: ${record.deviceLabel}")
        if (record.brandModel.isNotBlank()) appendLine("MODEL: ${record.brandModel}")
        appendLine("IMEI1: ${record.imei1} (${if (record.imei1Valid) "VALID" else "CHECK"})")
        if (record.imei2.isNotBlank()) {
            appendLine("IMEI2: ${record.imei2} (${if (record.imei2Valid) "VALID" else "CHECK"})")
        }
        if (record.invoiceNumber.isNotBlank()) appendLine("INV: ${record.invoiceNumber}")
        appendLine("STATUS: ${record.recordStatus}")
        append("DATE: ${todayIso()}")
    }
}
