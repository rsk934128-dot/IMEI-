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
 * Renders branded, high-resolution shareable PNG verification report cards
 * for both Single IMEI analysis and Box / Dual-SIM Match reports.
 */
object ReportCardGenerator {

    private const val CARD_WIDTH = 1080
    private const val PADDING = 56f
    private const val SHARE_DIR = "shared_reports"

    private val TEAL_DARK = Color.parseColor("#0B3B3C")
    private val TEAL_MID = Color.parseColor("#0B6E68")
    private val BG_SURFACE = Color.parseColor("#F4FAF8")
    private val CARD_WHITE = Color.WHITE
    private val TEXT_DARK = Color.parseColor("#112624")
    private val TEXT_MUTED = Color.parseColor("#546E6B")
    private val DIVIDER = Color.parseColor("#D8E6E3")

    private val VALID_BG = Color.parseColor("#E6F7F0")
    private val VALID_FG = Color.parseColor("#065F46")
    private val VALID_ACCENT = Color.parseColor("#10B981")

    private val WARN_BG = Color.parseColor("#FEF3C7")
    private val WARN_FG = Color.parseColor("#92400E")
    private val WARN_ACCENT = Color.parseColor("#F59E0B")

    private val FAIL_BG = Color.parseColor("#FEE2E2")
    private val FAIL_FG = Color.parseColor("#991B1B")
    private val FAIL_ACCENT = Color.parseColor("#EF4444")

    private fun bodyTypeface(context: Context): Typeface =
        ResourcesCompat.getFont(context, R.font.hind_siliguri) ?: Typeface.DEFAULT

    private fun monoTypeface(context: Context): Typeface =
        ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE

    fun generateSingleReportCard(context: Context, result: ImeiAnalysisResult): Bitmap {
        val bodyFont = bodyTypeface(context)
        val monoFont = monoTypeface(context)
        val height = 1320
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(BG_SURFACE)
        drawHeader(
            canvas = canvas,
            bodyFont = bodyFont,
            title = "IMEI যাচাই রিপোর্ট কার্ড",
            subtitle = "GSMA Luhn ফরম্যাট ও TAC/SNR বিশ্লেষণ"
        )

        val contentLeft = PADDING
        val contentRight = CARD_WIDTH - PADDING
        var y = 264f

        // Outer white container card
        val containerTop = y
        val containerRect = RectF(contentLeft, containerTop, contentRight, height - 116f)
        drawShadowedRoundedCard(canvas, containerRect, 34f, CARD_WHITE)

        val innerLeft = contentLeft + 44f
        val innerRight = contentRight - 44f
        val innerWidth = (innerRight - innerLeft).toInt()
        y += 42f

        // Verdict Banner
        val (statusBg, statusFg, statusAccent) = if (result.isLuhnValid) {
            Triple(VALID_BG, VALID_FG, VALID_ACCENT)
        } else {
            Triple(FAIL_BG, FAIL_FG, FAIL_ACCENT)
        }
        val verdictRect = RectF(innerLeft, y, innerRight, y + 148f)
        canvas.drawRoundRect(verdictRect, 24f, 24f, paintFill(statusBg))
        canvas.drawRoundRect(verdictRect, 24f, 24f, paintStroke(statusAccent, 3f))

        drawText(
            canvas = canvas,
            text = if (result.isLuhnValid) "✓  বৈধ IMEI ফরম্যাট (Luhn পাস)" else "✕  অবৈধ চেকসাম (Luhn মেলেনি)",
            x = innerLeft + 32f,
            y = y + 36f,
            width = innerWidth - 64,
            color = statusFg,
            size = 40f,
            typeface = bodyFont,
            bold = true
        )
        drawText(
            canvas = canvas,
            text = result.errorMessageBn ?: "১৫-ডিজিট নম্বরটি GSMA-র Luhn গাণিতিক চেকসাম পরীক্ষায় উত্তীর্ণ হয়েছে।",
            x = innerLeft + 32f,
            y = y + 92f,
            width = innerWidth - 64,
            color = statusFg,
            size = 25f,
            typeface = bodyFont
        )
        y += 186f

        // Formatted IMEI Hero Box
        drawText(
            canvas = canvas,
            text = "যাচাইকৃত IMEI নম্বর",
            x = innerLeft,
            y = y,
            width = innerWidth,
            color = TEXT_MUTED,
            size = 24f,
            typeface = bodyFont,
            bold = true
        )
        y += 38f
        val imeiBox = RectF(innerLeft, y, innerRight, y + 110f)
        canvas.drawRoundRect(imeiBox, 20f, 20f, paintFill(BG_SURFACE))
        val imeiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 54f
            typeface = Typeface.create(monoFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(result.formattedImei, (innerLeft + innerRight) / 2f, y + 73f, imeiPaint)
        y += 148f

        // TAC / SNR / CD three segment cards
        val gap = 18f
        val totalW = innerRight - innerLeft
        val tacW = totalW * 0.44f
        val snrW = totalW * 0.36f
        val cdW = totalW - tacW - snrW - gap * 2f

        drawSegmentCard(
            canvas, RectF(innerLeft, y, innerLeft + tacW, y + 132f),
            value = result.tac, label = "TAC (মডেল কোড)", accent = Color.parseColor("#0B6E68"),
            bodyFont = bodyFont, monoFont = monoFont
        )
        drawSegmentCard(
            canvas, RectF(innerLeft + tacW + gap, y, innerLeft + tacW + gap + snrW, y + 132f),
            value = result.snr, label = "SNR (সিরিয়াল)", accent = Color.parseColor("#2563EB"),
            bodyFont = bodyFont, monoFont = monoFont
        )
        drawSegmentCard(
            canvas, RectF(innerLeft + tacW + gap + snrW + gap, y, innerRight, y + 132f),
            value = result.actualCheckDigit?.toString().orEmpty(),
            label = "চেক ডিজিট",
            accent = if (result.isLuhnValid) VALID_ACCENT else FAIL_ACCENT,
            bodyFont = bodyFont, monoFont = monoFont
        )
        y += 172f

        canvas.drawLine(innerLeft, y, innerRight, y, paintStroke(DIVIDER, 2f))
        y += 28f

        // GSMA RBI
        drawText(
            canvas = canvas,
            text = "GSMA রিপোর্টিং বডি (${result.rbiCode})",
            x = innerLeft,
            y = y,
            width = innerWidth,
            color = TEXT_DARK,
            size = 26f,
            typeface = bodyFont,
            bold = true
        )
        y += 38f
        drawText(
            canvas = canvas,
            text = result.rbiAuthority,
            x = innerLeft,
            y = y,
            width = innerWidth,
            color = TEXT_MUTED,
            size = 24f,
            typeface = bodyFont
        )
        y += 64f
        drawQrVerificationBlock(
            canvas = canvas,
            left = innerLeft,
            right = innerRight,
            y = y,
            payload = QrCodeGenerator.buildSingleImeiPayload(result),
            bodyFont = bodyFont
        )

        drawFooter(canvas, bodyFont, height - 76f)
        return bitmap
    }

    fun generateBoxMatchReportCard(context: Context, report: BoxMatchReport): Bitmap {
        val bodyFont = bodyTypeface(context)
        val monoFont = monoTypeface(context)

        val rowCount = report.checks.size.coerceAtLeast(1)
        val dynamicHeight = (1160 + rowCount * 116).coerceAtLeast(1380)
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, dynamicHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(BG_SURFACE)
        drawHeader(
            canvas = canvas,
            bodyFont = bodyFont,
            title = "বক্স ও ডুয়াল-সিম ম্যাচ রিপোর্ট",
            subtitle = "ফোন (*#06#) বনাম বক্স/ইনভয়েস তুলনা"
        )

        val contentLeft = PADDING
        val contentRight = CARD_WIDTH - PADDING
        var y = 264f
        val containerRect = RectF(contentLeft, y, contentRight, dynamicHeight - 110f)
        drawShadowedRoundedCard(canvas, containerRect, 34f, CARD_WHITE)

        val innerLeft = contentLeft + 44f
        val innerRight = contentRight - 44f
        val innerWidth = (innerRight - innerLeft).toInt()
        y += 40f

        val (statusBg, statusFg, statusAccent) = when (report.verdict) {
            MatchVerdict.PERFECT_MATCH -> Triple(VALID_BG, VALID_FG, VALID_ACCENT)
            MatchVerdict.MISMATCH_FOUND -> Triple(FAIL_BG, FAIL_FG, FAIL_ACCENT)
            else -> Triple(WARN_BG, WARN_FG, WARN_ACCENT)
        }
        val symbol = when (report.verdict) {
            MatchVerdict.PERFECT_MATCH -> "✓"
            MatchVerdict.MISMATCH_FOUND -> "✕"
            else -> "!"
        }

        val verdictRect = RectF(innerLeft, y, innerRight, y + 152f)
        canvas.drawRoundRect(verdictRect, 24f, 24f, paintFill(statusBg))
        canvas.drawRoundRect(verdictRect, 24f, 24f, paintStroke(statusAccent, 3f))
        drawText(
            canvas = canvas,
            text = "$symbol  ${report.verdict.titleBn}",
            x = innerLeft + 30f,
            y = y + 32f,
            width = innerWidth - 60,
            color = statusFg,
            size = 38f,
            typeface = bodyFont,
            bold = true
        )
        drawText(
            canvas = canvas,
            text = report.verdict.subtitleBn,
            x = innerLeft + 30f,
            y = y + 86f,
            width = innerWidth - 60,
            color = statusFg,
            size = 24f,
            typeface = bodyFont
        )
        y += 186f

        // IMEI Summary Grid
        drawPairLine(canvas, innerLeft, innerRight, y, "ফোন IMEI 1", report.phoneImei1, bodyFont, monoFont)
        y += 66f
        drawPairLine(canvas, innerLeft, innerRight, y, "বক্স IMEI 1", report.boxImei1, bodyFont, monoFont)
        y += 66f
        if (report.phoneImei2.isNotBlank() || report.boxImei2.isNotBlank()) {
            drawPairLine(canvas, innerLeft, innerRight, y, "ফোন IMEI 2", report.phoneImei2.ifBlank { "—" }, bodyFont, monoFont)
            y += 66f
            drawPairLine(canvas, innerLeft, innerRight, y, "বক্স IMEI 2", report.boxImei2.ifBlank { "—" }, bodyFont, monoFont)
            y += 66f
        }

        y += 12f
        canvas.drawLine(innerLeft, y, innerRight, y, paintStroke(DIVIDER, 2f))
        y += 28f

        // Checks List
        report.checks.forEach { row ->
            val accent = when (row.status) {
                CheckStatus.PASS -> VALID_ACCENT
                CheckStatus.WARNING -> WARN_ACCENT
                CheckStatus.FAIL -> FAIL_ACCENT
            }
            val dotSymbol = when (row.status) {
                CheckStatus.PASS -> "✓"
                CheckStatus.WARNING -> "!"
                CheckStatus.FAIL -> "✕"
            }

            canvas.drawCircle(innerLeft + 18f, y + 22f, 18f, paintFill(accent))
            val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 22f
                typeface = Typeface.create(bodyFont, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(dotSymbol, innerLeft + 18f, y + 30f, iconPaint)

            val textX = innerLeft + 52f
            val textW = innerWidth - 52
            val titleH = drawText(canvas, row.title, textX, y, textW, TEXT_DARK, 27f, bodyFont, bold = true)
            val detailH = drawText(canvas, row.detail, textX, y + titleH + 4f, textW, TEXT_MUTED, 22f, bodyFont)
            y += maxOf(76f, titleH + detailH + 26f)
        }

        val qrY = (dynamicHeight - 332f).coerceAtLeast(y + 18f)
        drawQrVerificationBlock(
            canvas = canvas,
            left = innerLeft,
            right = innerRight,
            y = qrY,
            payload = QrCodeGenerator.buildBoxMatchPayload(report),
            bodyFont = bodyFont
        )

        drawFooter(canvas, bodyFont, dynamicHeight - 72f)
        return bitmap
    }

    suspend fun saveForSharing(context: Context, bitmap: Bitmap, prefix: String): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, SHARE_DIR)
                if (!dir.exists()) dir.mkdirs()

                // Keep cache folder tidy
                dir.listFiles()?.forEach { old ->
                    if (System.currentTimeMillis() - old.lastModified() > 24 * 60 * 60 * 1000L) {
                        old.delete()
                    }
                }

                val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.png")
                FileOutputStream(outFile).use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    stream.flush()
                }
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile
                )
            }
        }

    private fun drawHeader(canvas: Canvas, bodyFont: Typeface, title: String, subtitle: String) {
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, CARD_WIDTH.toFloat(), 230f,
                TEAL_DARK, TEAL_MID, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), 236f, headerPaint)

        // Decorative emerald badge circle
        canvas.drawCircle(CARD_WIDTH - 96f, 114f, 44f, paintFill(Color.argb(45, 16, 185, 129)))
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 40f
            typeface = Typeface.create(bodyFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✓", CARD_WIDTH - 96f, 128f, badgePaint)

        drawText(canvas, "IMEI চেকার • ভেরিফিকেশন রিপোর্ট", PADDING, 46f, 820, Color.parseColor("#A7F3D0"), 24f, bodyFont, bold = true)
        drawText(canvas, title, PADDING, 84f, 820, Color.WHITE, 46f, bodyFont, bold = true)
        drawText(canvas, subtitle, PADDING, 152f, 820, Color.parseColor("#D1FAE5"), 26f, bodyFont)
    }

    private fun drawQrVerificationBlock(
        canvas: Canvas,
        left: Float,
        right: Float,
        y: Float,
        payload: String,
        bodyFont: Typeface
    ) {
        val boxHeight = 196f
        val qrSize = 156
        val rect = RectF(left, y, right, y + boxHeight)
        canvas.drawRoundRect(rect, 22f, 22f, paintFill(BG_SURFACE))
        canvas.drawRoundRect(rect, 22f, 22f, paintStroke(DIVIDER, 2f))

        val qrBitmap = QrCodeGenerator.generateQrBitmap(payload, qrSize)
        val qrX = left + 22f
        val qrY = y + (boxHeight - qrSize) / 2f
        val qrFrame = RectF(qrX - 6f, qrY - 6f, qrX + qrSize + 6f, qrY + qrSize + 6f)
        canvas.drawRoundRect(qrFrame, 14f, 14f, paintFill(Color.WHITE))
        canvas.drawRoundRect(qrFrame, 14f, 14f, paintStroke(DIVIDER, 1.5f))
        if (qrBitmap != null) {
            canvas.drawBitmap(qrBitmap, qrX, qrY, null)
            qrBitmap.recycle()
        }

        val textX = qrX + qrSize + 32f
        val textW = (right - textX - 24f).toInt()
        drawText(
            canvas = canvas,
            text = "স্ক্যানযোগ্য QR ভেরিফিকেশন",
            x = textX,
            y = y + 38f,
            width = textW,
            color = TEAL_DARK,
            size = 28f,
            typeface = bodyFont,
            bold = true
        )
        drawText(
            canvas = canvas,
            text = "যেকোনো ক্যামেরা বা QR স্ক্যানার দিয়ে স্ক্যান করে IMEI নম্বর, ফলাফল ও যাচাইয়ের তারিখ সরাসরি দেখে নিন।",
            x = textX,
            y = y + 84f,
            width = textW,
            color = TEXT_MUTED,
            size = 22f,
            typeface = bodyFont
        )
    }

    private fun drawFooter(canvas: Canvas, bodyFont: Typeface, y: Float) {
        val stamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        drawText(
            canvas = canvas,
            text = "তৈরির সময়: $stamp  •  IMEI চেকার অ্যাপ (অফলাইন Luhn ও তুলনা রিপোর্ট)",
            x = PADDING,
            y = y,
            width = (CARD_WIDTH - PADDING * 2).toInt(),
            color = TEXT_MUTED,
            size = 22f,
            typeface = bodyFont,
            align = Layout.Alignment.ALIGN_CENTER
        )
    }

    private fun drawPairLine(
        canvas: Canvas,
        left: Float,
        right: Float,
        y: Float,
        label: String,
        value: String,
        bodyFont: Typeface,
        monoFont: Typeface
    ) {
        val bg = RectF(left, y, right, y + 54f)
        canvas.drawRoundRect(bg, 12f, 12f, paintFill(BG_SURFACE))
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 23f
            typeface = Typeface.create(bodyFont, Typeface.BOLD)
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 28f
            typeface = Typeface.create(monoFont, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(label, left + 20f, y + 36f, labelPaint)
        canvas.drawText(value, right - 20f, y + 36f, valPaint)
    }

    private fun drawSegmentCard(
        canvas: Canvas,
        rect: RectF,
        value: String,
        label: String,
        accent: Int,
        bodyFont: Typeface,
        monoFont: Typeface
    ) {
        canvas.drawRoundRect(rect, 18f, 18f, paintFill(Color.argb(26, Color.red(accent), Color.green(accent), Color.blue(accent))))
        canvas.drawRoundRect(rect, 18f, 18f, paintStroke(Color.argb(90, Color.red(accent), Color.green(accent), Color.blue(accent)), 2f))

        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 36f
            typeface = Typeface.create(monoFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 21f
            typeface = Typeface.create(bodyFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val cx = (rect.left + rect.right) / 2f
        canvas.drawText(value, cx, rect.top + 62f, valPaint)
        canvas.drawText(label, cx, rect.top + 104f, labelPaint)
    }

    private fun drawShadowedRoundedCard(canvas: Canvas, rect: RectF, radius: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            setShadowLayer(18f, 0f, 6f, Color.argb(24, 11, 59, 60))
        }
        canvas.drawRoundRect(rect, radius, radius, paint)
        canvas.drawRoundRect(rect, radius, radius, paintStroke(DIVIDER, 2f))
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
