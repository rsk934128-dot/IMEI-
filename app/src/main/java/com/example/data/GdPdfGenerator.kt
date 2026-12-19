package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Generates an A4 printable PDF packet for lost/stolen phone GD filing,
 * including IMEI 1/2, Luhn check status, purchase details, scannable QR code,
 * official emergency contacts, and attached box/receipt photos on page 2.
 */
object GdPdfGenerator {

    private const val PAGE_WIDTH = 595 // A4 width in pt (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 height in pt (72 dpi)
    private const val MARGIN = 36f
    private const val SHARE_DIR = "shared_reports"

    private val TEAL_DARK = Color.parseColor("#0B3B3C")
    private val TEAL_MID = Color.parseColor("#0B6E68")
    private val BG_TINT = Color.parseColor("#F4FAF8")
    private val TEXT_DARK = Color.parseColor("#112624")
    private val TEXT_MUTED = Color.parseColor("#546E6B")
    private val DIVIDER = Color.parseColor("#D4E4E0")
    private val VALID_BG = Color.parseColor("#E6F7F0")
    private val VALID_FG = Color.parseColor("#065F46")
    private val FAIL_BG = Color.parseColor("#FEE2E2")
    private val FAIL_FG = Color.parseColor("#991B1B")

    private fun bodyFont(context: Context): Typeface =
        ResourcesCompat.getFont(context, R.font.hind_siliguri) ?: Typeface.DEFAULT

    private fun monoFont(context: Context): Typeface =
        ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE

    suspend fun generateGdPdf(
        context: Context,
        userId: String,
        record: PhoneRecord
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val bodyType = bodyFont(context)
            val monoType = monoFont(context)

            val boxBitmap = RecordPhotoStore.loadPreviewBitmap(context, userId, record.id, RecordPhotoKind.BOX, 1280)
            val receiptBitmap = RecordPhotoStore.loadPreviewBitmap(context, userId, record.id, RecordPhotoKind.RECEIPT, 1280)
            val hasPhotos = boxBitmap != null || receiptBitmap != null
            val totalPages = if (hasPhotos) 2 else 1

            val document = PdfDocument()
            try {
                // Page 1: Core GD Information Sheet
                val page1Info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
                val page1 = document.startPage(page1Info)
                drawPage1(page1.canvas, record, bodyType, monoType, totalPages, hasPhotos)
                document.finishPage(page1)

                // Page 2: Attached Box & Receipt Evidence Photos
                if (hasPhotos) {
                    val page2Info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 2).create()
                    val page2 = document.startPage(page2Info)
                    drawPage2Photos(page2.canvas, record, boxBitmap, receiptBitmap, bodyType, totalPages)
                    document.finishPage(page2)
                }

                val dir = File(context.cacheDir, SHARE_DIR)
                if (!dir.exists()) dir.mkdirs()
                dir.listFiles()?.forEach { old ->
                    if (System.currentTimeMillis() - old.lastModified() > 24 * 60 * 60 * 1000L) {
                        old.delete()
                    }
                }

                val safeId = record.id.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24).ifBlank { "phone" }
                val outFile = File(dir, "gd_report_${safeId}_${System.currentTimeMillis()}.pdf")
                FileOutputStream(outFile).use { stream ->
                    document.writeTo(stream)
                    stream.flush()
                }
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile
                )
            } finally {
                document.close()
                boxBitmap?.recycle()
                receiptBitmap?.recycle()
            }
        }
    }

    private fun drawPage1(
        canvas: Canvas,
        record: PhoneRecord,
        bodyType: Typeface,
        monoType: Typeface,
        totalPages: Int,
        hasPhotos: Boolean
    ) {
        canvas.drawColor(Color.WHITE)
        val contentLeft = MARGIN
        val contentRight = PAGE_WIDTH - MARGIN
        val contentWidth = (contentRight - contentLeft).toInt()

        // Top Header Band
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, PAGE_WIDTH.toFloat(), 110f, TEAL_DARK, TEAL_MID, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 112f, headerPaint)
        drawText(canvas, "IMEI চেকার • হারানো/চুরি ফোনের GD সারাংশ", MARGIN, 24f, contentWidth, Color.parseColor("#A7F3D0"), 11f, bodyType, bold = true)
        drawText(canvas, "প্রিন্টযোগ্য GD তথ্যপত্র", MARGIN, 44f, contentWidth, Color.WHITE, 23f, bodyType, bold = true)
        val stamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        drawText(canvas, "তৈরির তারিখ: $stamp", MARGIN, 78f, contentWidth, Color.parseColor("#D1FAE5"), 10f, bodyType)

        var y = 132f

        // Status Pill + Device Name
        val isLost = record.parsedStatus == RecordStatus.LOST
        val statusBg = if (isLost) FAIL_BG else VALID_BG
        val statusFg = if (isLost) FAIL_FG else VALID_FG

        val titleCard = RectF(contentLeft, y, contentRight, y + 66f)
        canvas.drawRoundRect(titleCard, 10f, 10f, paintFill(BG_TINT))
        canvas.drawRoundRect(titleCard, 10f, 10f, paintStroke(DIVIDER, 1f))

        drawText(
            canvas,
            record.deviceLabel.ifBlank { "অজ্ঞাত ডিভাইস" },
            contentLeft + 14f, y + 12f, contentWidth - 150, TEXT_DARK, 16f, bodyType, bold = true
        )
        drawText(
            canvas,
            record.brandModel.ifBlank { "মডেল উল্লেখ নেই" },
            contentLeft + 14f, y + 36f, contentWidth - 150, TEXT_MUTED, 11f, bodyType
        )

        val pillRect = RectF(contentRight - 134f, y + 18f, contentRight - 14f, y + 48f)
        canvas.drawRoundRect(pillRect, 15f, 15f, paintFill(statusBg))
        drawText(
            canvas, record.parsedStatus.labelBn,
            pillRect.left, pillRect.top + 8f, pillRect.width().toInt(),
            statusFg, 10.5f, bodyType, bold = true, align = Layout.Alignment.ALIGN_CENTER
        )
        y += 84f

        // IMEI Section
        drawText(canvas, "ডিভাইসের IMEI নম্বরসমূহ", contentLeft, y, contentWidth, TEAL_DARK, 13f, bodyType, bold = true)
        y += 22f
        y = drawImeiBox(canvas, contentLeft, contentRight, y, "IMEI 1", record.imei1, record.imei1Valid, bodyType, monoType)
        if (record.imei2.isNotBlank()) {
            y = drawImeiBox(canvas, contentLeft, contentRight, y, "IMEI 2", record.imei2, record.imei2Valid, bodyType, monoType)
        }
        y += 10f

        // Purchase Details + QR Code side by side
        val detailsRight = contentRight - 138f
        val detailsRect = RectF(contentLeft, y, detailsRight, y + 148f)
        canvas.drawRoundRect(detailsRect, 10f, 10f, paintFill(Color.WHITE))
        canvas.drawRoundRect(detailsRect, 10f, 10f, paintStroke(DIVIDER, 1f))

        var dy = y + 12f
        val dw = (detailsRight - contentLeft - 24f).toInt()
        drawText(canvas, "ক্রয় ও মালিকানার তথ্য", contentLeft + 12f, dy, dw, TEAL_DARK, 11.5f, bodyType, bold = true)
        dy += 20f
        dy += drawKvRow(canvas, contentLeft + 12f, dw, dy, "ক্রয়ের তারিখ:", record.purchaseDate.ifBlank { "উল্লেখ নেই" }, bodyType) + 4f
        dy += drawKvRow(canvas, contentLeft + 12f, dw, dy, "ইনভয়েস নম্বর:", record.invoiceNumber.ifBlank { "উল্লেখ নেই" }, bodyType) + 4f
        dy += drawKvRow(
            canvas, contentLeft + 12f, dw, dy, "সংযুক্ত ছবি:",
            if (hasPhotos) "পৃষ্ঠা ২-এ সংযুক্ত আছে" else "সংযুক্ত করা হয়নি",
            bodyType
        ) + 4f
        drawText(
            canvas,
            "নোট: ${record.notes.ifBlank { "কোনো অতিরিক্ত নোট নেই" }}",
            contentLeft + 12f, dy + 2f, dw, TEXT_MUTED, 9.5f, bodyType
        )

        // QR Code card on right
        val qrRect = RectF(detailsRight + 12f, y, contentRight, y + 148f)
        canvas.drawRoundRect(qrRect, 10f, 10f, paintFill(BG_TINT))
        canvas.drawRoundRect(qrRect, 10f, 10f, paintStroke(DIVIDER, 1f))
        val qrBmp = QrCodeGenerator.generateQrBitmap(QrCodeGenerator.buildPhoneRecordPayload(record), 104)
        if (qrBmp != null) {
            val qx = qrRect.left + (qrRect.width() - 104f) / 2f
            canvas.drawBitmap(qrBmp, qx, y + 10f, null)
            qrBmp.recycle()
        }
        drawText(
            canvas, "স্ক্যান করে IMEI পড়ুন",
            qrRect.left + 4f, y + 119f, (qrRect.width() - 8f).toInt(),
            TEXT_MUTED, 8.5f, bodyType, bold = true, align = Layout.Alignment.ALIGN_CENTER
        )
        y += 168f

        // Official GD & Emergency Guidance Box
        val guideRect = RectF(contentLeft, y, contentRight, y + 178f)
        canvas.drawRoundRect(guideRect, 10f, 10f, paintFill(BG_TINT))
        canvas.drawRoundRect(guideRect, 10f, 10f, paintStroke(TEAL_MID, 1f))

        var gy = y + 14f
        drawText(canvas, "জরুরি পদক্ষেপ ও সরকারি সহায়তা (বাংলাদেশ)", contentLeft + 14f, gy, contentWidth - 28, TEAL_DARK, 12f, bodyType, bold = true)
        gy += 22f
        val steps = listOf(
            "১. নিকটস্থ থানায় বা অনলাইন GD পোর্টালে (gd.police.gov.bd) সাধারণ ডায়েরি করুন।",
            "২. জরুরি প্রয়োজনে জাতীয় জরুরি সেবা ৯৯৯ নম্বরে কল করুন।",
            "৩. সংশ্লিষ্ট মোবাইল অপারেটরে কল করে হারিয়ে যাওয়া সিম কার্ডটি দ্রুত ব্লক করুন।",
            "৪. Google Find My Device ব্যবহার করে দূর থেকে ফোন লক/ডেটা মুছে ফেলার চেষ্টা করুন।",
            "৫. BTRC / NEIR নিবন্ধন যাচাই করতে 16002 নম্বরে KYD <space> IMEI লিখে SMS পাঠান।"
        )
        steps.forEach { line ->
            gy += drawText(canvas, line, contentLeft + 14f, gy, contentWidth - 28, TEXT_DARK, 10f, bodyType) + 6f
        }
        y += 196f

        // Signature / Officer Reference Line
        val sigTop = PAGE_HEIGHT - 110f
        canvas.drawLine(contentLeft, sigTop, contentLeft + 180f, sigTop, paintStroke(DIVIDER, 1f))
        drawText(canvas, "মালিকের স্বাক্ষর ও তারিখ", contentLeft, sigTop + 6f, 180, TEXT_MUTED, 9.5f, bodyType)
        canvas.drawLine(contentRight - 180f, sigTop, contentRight, sigTop, paintStroke(DIVIDER, 1f))
        drawText(canvas, "GD নম্বর / থানার রেফারেন্স", contentRight - 180f, sigTop + 6f, 180, TEXT_MUTED, 9.5f, bodyType, align = Layout.Alignment.ALIGN_OPPOSITE)

        drawFooter(canvas, bodyType, 1, totalPages)
    }

    private fun drawPage2Photos(
        canvas: Canvas,
        record: PhoneRecord,
        boxBitmap: Bitmap?,
        receiptBitmap: Bitmap?,
        bodyType: Typeface,
        totalPages: Int
    ) {
        canvas.drawColor(Color.WHITE)
        val contentLeft = MARGIN
        val contentRight = PAGE_WIDTH - MARGIN
        val contentWidth = (contentRight - contentLeft).toInt()

        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 76f, paintFill(TEAL_DARK))
        drawText(canvas, "সংযুক্ত প্রমাণপত্র — বক্স ও ক্রয় রসিদের ছবি", MARGIN, 18f, contentWidth, Color.WHITE, 18f, bodyType, bold = true)
        drawText(canvas, "${record.deviceLabel}  •  IMEI 1: ${record.imei1}", MARGIN, 46f, contentWidth, Color.parseColor("#A7F3D0"), 10.5f, bodyType)

        var y = 98f
        val availablePhotos = listOfNotNull(
            boxBitmap?.let { "বক্সের স্টিকার ও বারকোডের ছবি" to it },
            receiptBitmap?.let { "ক্রয় রসিদ / ক্যাশমেমোর ছবি" to it }
        )
        val slotHeight = if (availablePhotos.size == 1) 580f else 310f

        availablePhotos.forEach { (label, bmp) ->
            val cardRect = RectF(contentLeft, y, contentRight, y + slotHeight)
            canvas.drawRoundRect(cardRect, 10f, 10f, paintFill(BG_TINT))
            canvas.drawRoundRect(cardRect, 10f, 10f, paintStroke(DIVIDER, 1f))

            drawText(canvas, label, contentLeft + 14f, y + 10f, contentWidth - 28, TEAL_DARK, 11.5f, bodyType, bold = true)

            val imgArea = RectF(contentLeft + 14f, y + 32f, contentRight - 14f, y + slotHeight - 14f)
            val dest = fitCenterRect(bmp.width.toFloat(), bmp.height.toFloat(), imgArea)
            canvas.drawBitmap(bmp, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))

            y += slotHeight + 18f
        }

        drawFooter(canvas, bodyType, 2, totalPages)
    }

    private fun drawImeiBox(
        canvas: Canvas,
        left: Float,
        right: Float,
        y: Float,
        label: String,
        digits: String,
        isValid: Boolean,
        bodyType: Typeface,
        monoType: Typeface
    ): Float {
        val box = RectF(left, y, right, y + 48f)
        canvas.drawRoundRect(box, 8f, 8f, paintFill(BG_TINT))
        canvas.drawRoundRect(box, 8f, 8f, paintStroke(DIVIDER, 1f))

        drawText(canvas, label, left + 12f, y + 15f, 70, TEXT_MUTED, 10f, bodyType, bold = true)
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 18f
            typeface = Typeface.create(monoType, Typeface.BOLD)
        }
        canvas.drawText(ImeiValidator.formatForDisplay(digits), left + 78f, y + 31f, monoPaint)

        val badgeRect = RectF(right - 104f, y + 12f, right - 12f, y + 36f)
        canvas.drawRoundRect(badgeRect, 12f, 12f, paintFill(if (isValid) VALID_BG else FAIL_BG))
        drawText(
            canvas,
            if (isValid) "Luhn বৈধ" else "যাচাই করুন",
            badgeRect.left, badgeRect.top + 5f, badgeRect.width().toInt(),
            if (isValid) VALID_FG else FAIL_FG,
            9f, bodyType, bold = true, align = Layout.Alignment.ALIGN_CENTER
        )
        return y + 58f
    }

    private fun drawKvRow(
        canvas: Canvas,
        x: Float,
        width: Int,
        y: Float,
        label: String,
        value: String,
        bodyType: Typeface
    ): Float {
        val labelW = 92
        drawText(canvas, label, x, y, labelW, TEXT_MUTED, 9.5f, bodyType, bold = true)
        return drawText(canvas, value, x + labelW, y, width - labelW, TEXT_DARK, 9.5f, bodyType, bold = false)
    }

    private fun fitCenterRect(srcW: Float, srcH: Float, bounds: RectF): RectF {
        if (srcW <= 0f || srcH <= 0f) return bounds
        val scale = minOf(bounds.width() / srcW, bounds.height() / srcH)
        val dstW = srcW * scale
        val dstH = srcH * scale
        val left = bounds.left + (bounds.width() - dstW) / 2f
        val top = bounds.top + (bounds.height() - dstH) / 2f
        return RectF(left, top, left + dstW, top + dstH)
    }

    private fun drawFooter(canvas: Canvas, bodyType: Typeface, page: Int, totalPages: Int) {
        drawText(
            canvas,
            "IMEI চেকার অ্যাপ দ্বারা তৈরি (অবৈধ IMEI পরিবর্তন/স্পুফিং সমর্থিত নয়)  •  পৃষ্ঠা $page / $totalPages",
            MARGIN, PAGE_HEIGHT - 30f, (PAGE_WIDTH - MARGIN * 2).toInt(),
            TEXT_MUTED, 8.5f, bodyType, align = Layout.Alignment.ALIGN_CENTER
        )
    }

    private fun paintFill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.FILL
    }

    private fun paintStroke(color: Int, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeWidth = width
    }

    private fun drawText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        color: Int,
        size: Float,
        typeface: Typeface,
        bold: Boolean = false,
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
    ): Float {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            this.typeface = if (bold) Typeface.create(typeface, Typeface.BOLD) else typeface
        }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, width.coerceAtLeast(10))
            .setAlignment(align)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }
}
