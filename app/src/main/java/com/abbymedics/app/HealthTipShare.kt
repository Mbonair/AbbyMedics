package com.abbymedics.app

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.abbymedics.app.data.HealthTip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Locale

internal object HealthTipShare {
    private const val SHARE_DIR = "shared_health_tips"
    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1350
    private const val SIGNATURE_TEXT = "Mbonea"
    private const val GENERAL_INFO_NOTE =
        "General wellbeing information from named sources. Not personalized medical advice."

    fun renderHealthTipBitmap(context: Context, tip: HealthTip): Bitmap {
        val language = AppLanguagePreferences.load(context)
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Branded medical teal/navy gradient backdrop (matches app launcher & splash theme)
        drawBackdrop(canvas)

        // 2. Elevated white rounded card matching the app's surface cards
        val cardLeft = 60f
        val cardTop = 64f
        val cardRight = CARD_WIDTH - 60f
        val cardBottom = CARD_HEIGHT - 64f
        val cardRect = RectF(cardLeft, cardTop, cardRight, cardBottom)
        val cardCorner = 52f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, 0, 20, 28)
        }
        val shadowRect = RectF(cardLeft, cardTop + 14f, cardRight, cardBottom + 14f)
        canvas.drawRoundRect(shadowRect, cardCorner, cardCorner, shadowPaint)

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        }
        canvas.drawRoundRect(cardRect, cardCorner, cardCorner, cardBgPaint)

        // Subtle inner card top accent ribbon clipped to rounded card
        canvas.save()
        val cardClipPath = Path().apply {
            addRoundRect(cardRect, cardCorner, cardCorner, Path.Direction.CW)
        }
        canvas.clipPath(cardClipPath)
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cardLeft, cardTop, cardRight, cardTop,
                intArrayOf(Color.parseColor("#006780"), Color.parseColor("#008099"), Color.parseColor("#00BFA5")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(cardLeft, cardTop, cardRight, cardTop + 16f, ribbonPaint)
        canvas.restore()

        val contentLeft = cardLeft + 64f
        val contentRight = cardRight - 64f
        val contentWidth = (contentRight - contentLeft).toInt()
        var y = cardTop + 68f

        // 3. Header with crisp app vector logo, app name, tagline, and date pill
        drawBrandHeader(context, canvas, contentLeft, contentRight, y, tip.dateKey, language)
        y += 120f

        // Thin divider
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D5E8EC")
            strokeWidth = 2.5f
        }
        canvas.drawLine(contentLeft, y, contentRight, y, dividerPaint)
        y += 44f

        // 4. Category & label pills ("TODAY'S HEALTH TIP" + category)
        val badgesBottom = drawBadgesRow(canvas, contentLeft, contentRight, y, tip.category, language)
        y = badgesBottom + 44f

        // 5. Reserve footer height so title/body always sit comfortably above source + note + signature
        val sourceBoxPaddingV = 28f
        val sourceTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#002B36")
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sourceMetaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#405762")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val sourceInnerWidth = contentWidth - 64
        val sourceLineLayout = buildStaticLayout(
            text = localizedText(language, "Source: ${tip.sourceName}"),
            paint = sourceTitlePaint,
            width = sourceInnerWidth,
            maxLines = 2
        )
        val reviewLineLayout = buildStaticLayout(
            text = localizedText(language, "Reviewed: ${tip.reviewedAt}"),
            paint = sourceMetaPaint,
            width = sourceInnerWidth,
            maxLines = 1
        )
        val sourceBoxHeight = sourceBoxPaddingV * 2 + sourceLineLayout.height + 10f + reviewLineLayout.height

        val footerAreaHeight = 128f
        val bottomPadding = 52f
        val sourceBoxTop = cardBottom - bottomPadding - footerAreaHeight - 28f - sourceBoxHeight
        val availableBodyHeight = (sourceBoxTop - y - 34f).coerceAtLeast(180f)

        // 6. Title & Summary (with graceful auto-sizing if a tip is unusually long)
        val (titleLayout, summaryLayout, keyPointLayouts) = layoutTipContent(
            tip = tip,
            width = contentWidth,
            maxHeight = availableBodyHeight
        )

        // Vertically center the tip content within the open body zone for balanced composition
        val totalContentHeight = titleLayout.height + 28f + summaryLayout.height +
            if (keyPointLayouts.isEmpty()) 0f else (24f + keyPointLayouts.sumOf { it.height + 14 }.toFloat())
        val verticalSlack = (availableBodyHeight - totalContentHeight).coerceAtLeast(0f)
        var textY = y + verticalSlack * 0.32f

        canvas.save()
        canvas.translate(contentLeft, textY)
        titleLayout.draw(canvas)
        canvas.restore()
        textY += titleLayout.height + 28f

        // Accent bar between title and summary
        val accentBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#008099")
        }
        canvas.drawRoundRect(
            RectF(contentLeft, textY, contentLeft + 76f, textY + 6f),
            3f, 3f, accentBarPaint
        )
        textY += 28f

        canvas.save()
        canvas.translate(contentLeft, textY)
        summaryLayout.draw(canvas)
        canvas.restore()
        textY += summaryLayout.height

        if (keyPointLayouts.isNotEmpty()) {
            textY += 24f
            keyPointLayouts.forEach { pointLayout ->
                canvas.save()
                canvas.translate(contentLeft, textY)
                pointLayout.draw(canvas)
                canvas.restore()
                textY += pointLayout.height + 12f
            }
        }

        // 7. Source and review date card
        val sourceRect = RectF(contentLeft, sourceBoxTop, contentRight, sourceBoxTop + sourceBoxHeight)
        val sourceBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F4F8FA")
        }
        val sourceBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D5E8EC")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(sourceRect, 26f, 26f, sourceBgPaint)
        canvas.drawRoundRect(sourceRect, 26f, 26f, sourceBorderPaint)

        // Small teal vertical indicator bar inside source box
        val sourceAccentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#006780")
        }
        canvas.drawRoundRect(
            RectF(contentLeft + 20f, sourceBoxTop + 22f, contentLeft + 28f, sourceBoxTop + sourceBoxHeight - 22f),
            4f, 4f, sourceAccentPaint
        )

        var sourceTextY = sourceBoxTop + sourceBoxPaddingV
        canvas.save()
        canvas.translate(contentLeft + 46f, sourceTextY)
        sourceLineLayout.draw(canvas)
        canvas.restore()
        sourceTextY += sourceLineLayout.height + 10f

        canvas.save()
        canvas.translate(contentLeft + 46f, sourceTextY)
        reviewLineLayout.draw(canvas)
        canvas.restore()

        // 8. Footer divider, general-information note, and signature "Mbonea"
        val footerTop = sourceBoxTop + sourceBoxHeight + 28f
        canvas.drawLine(contentLeft, footerTop, contentRight, footerTop, dividerPaint)

        drawFooter(canvas, contentLeft, contentRight, footerTop + 26f, language)

        return bitmap
    }

    private fun drawBackdrop(canvas: Canvas) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(),
                intArrayOf(
                    Color.parseColor("#002B36"),
                    Color.parseColor("#005568"),
                    Color.parseColor("#007E96")
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bgPaint)

        // Subtle ambient radial glows reminiscent of the app intro screen
        val topGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                CARD_WIDTH * 0.88f, CARD_HEIGHT * 0.08f, 460f,
                Color.argb(58, 0, 191, 165),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(CARD_WIDTH * 0.88f, CARD_HEIGHT * 0.08f, 460f, topGlowPaint)

        val bottomGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                CARD_WIDTH * 0.10f, CARD_HEIGHT * 0.94f, 520f,
                Color.argb(55, 184, 234, 255),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(CARD_WIDTH * 0.10f, CARD_HEIGHT * 0.94f, 520f, bottomGlowPaint)
    }

    private fun drawBrandHeader(
        context: Context,
        canvas: Canvas,
        left: Float,
        right: Float,
        top: Float,
        dateKey: String,
        language: AppLanguage
    ) {
        val badgeSize = 92
        val badgeRect = RectF(left, top, left + badgeSize, top + badgeSize)
        val badgeRadius = 24f

        // Render the app's crisp adaptive vector icon (background + foreground)
        canvas.save()
        val badgePath = Path().apply {
            addRoundRect(badgeRect, badgeRadius, badgeRadius, Path.Direction.CW)
        }
        canvas.clipPath(badgePath)
        val bgDrawable = ContextCompat.getDrawable(context, R.drawable.ic_launcher_background)
        bgDrawable?.setBounds(left.toInt(), top.toInt(), (left + badgeSize).toInt(), (top + badgeSize).toInt())
        bgDrawable?.draw(canvas)

        val fgDrawable = ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground)
        val fgPad = 4
        fgDrawable?.setBounds(
            left.toInt() - fgPad,
            top.toInt() - fgPad,
            (left + badgeSize).toInt() + fgPad,
            (top + badgeSize).toInt() + fgPad
        )
        fgDrawable?.draw(canvas)
        canvas.restore()

        val textX = left + badgeSize + 24f
        val appNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#002B36")
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val taglinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#405762")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText("Abby Medics", textX, top + 40f, appNamePaint)
        canvas.drawText(
            localizedText(language, "Better Health. Brighter Tomorrow."),
            textX,
            top + 72f,
            taglinePaint
        )

        // Optional date pill on top-right
        val dateLabel = formatDateForShare(dateKey, language)
        if (dateLabel.isNotBlank()) {
            val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#006780")
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val pillPaddingH = 22f
            val pillWidth = datePaint.measureText(dateLabel) + pillPaddingH * 2
            val pillHeight = 46f
            val pillRect = RectF(right - pillWidth, top + 22f, right, top + 22f + pillHeight)
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F4F8FA") }
            val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D5E8EC")
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, pillBg)
            canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, pillStroke)
            val baseline = pillRect.centerY() - (datePaint.descent() + datePaint.ascent()) / 2f
            canvas.drawText(dateLabel, pillRect.left + pillPaddingH, baseline, datePaint)
        }
    }

    private fun drawBadgesRow(
        canvas: Canvas,
        left: Float,
        right: Float,
        top: Float,
        category: String,
        language: AppLanguage
    ): Float {
        val pillHeight = 48f
        val primaryBadgeText = localizedText(language, "TODAY'S HEALTH TIP")
        val primaryTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#006780")
            textSize = 21f
            letterSpacing = 0.08f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val primaryPadH = 24f
        val primaryWidth = primaryTextPaint.measureText(primaryBadgeText) + primaryPadH * 2
        val primaryRect = RectF(left, top, left + primaryWidth, top + pillHeight)
        val primaryBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B8EAFF")
        }
        canvas.drawRoundRect(primaryRect, pillHeight / 2f, pillHeight / 2f, primaryBg)
        val primaryBaseline = primaryRect.centerY() - (primaryTextPaint.descent() + primaryTextPaint.ascent()) / 2f
        canvas.drawText(primaryBadgeText, primaryRect.left + primaryPadH, primaryBaseline, primaryTextPaint)

        // Category badge aligned to the right if it fits comfortably
        val cleanCategory = localizedText(language, category.trim())
        if (cleanCategory.isNotEmpty()) {
            val catPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E352C")
                textSize = 21f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val catPadH = 22f
            val maxCatWidth = (right - primaryRect.right - 20f).coerceAtLeast(100f)
            val ellipsizedCat = TextUtils.ellipsize(
                cleanCategory,
                TextPaint(catPaint),
                (maxCatWidth - catPadH * 2).coerceAtLeast(40f),
                TextUtils.TruncateAt.END
            ).toString()
            val catWidth = (catPaint.measureText(ellipsizedCat) + catPadH * 2).coerceAtMost(maxCatWidth)
            val catRect = RectF(right - catWidth, top, right, top + pillHeight)
            val catBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CEE8DB")
            }
            canvas.drawRoundRect(catRect, pillHeight / 2f, pillHeight / 2f, catBg)
            val catBaseline = catRect.centerY() - (catPaint.descent() + catPaint.ascent()) / 2f
            canvas.drawText(ellipsizedCat, catRect.left + catPadH, catBaseline, catPaint)
        }

        return top + pillHeight
    }

    private data class TipTextLayouts(
        val title: StaticLayout,
        val summary: StaticLayout,
        val keyPoints: List<StaticLayout>
    )

    private fun layoutTipContent(
        tip: HealthTip,
        width: Int,
        maxHeight: Float
    ): TipTextLayouts {
        val sizes = listOf(
            Triple(56f, 36f, 28f),
            Triple(50f, 33f, 26f),
            Triple(44f, 29f, 24f),
            Triple(38f, 26f, 22f)
        )
        var chosen: TipTextLayouts? = null
        for ((titleSize, bodySize, pointSize) in sizes) {
            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#002B36")
                textSize = titleSize
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2A4550")
                textSize = bodySize
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val pointPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#405762")
                textSize = pointSize
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val titleLayout = buildStaticLayout(
                text = tip.title,
                paint = titlePaint,
                width = width,
                lineSpacingMultiplier = 1.15f
            )
            val summaryLayout = buildStaticLayout(
                text = tip.shortSummary,
                paint = bodyPaint,
                width = width,
                lineSpacingMultiplier = 1.38f
            )
            val points = tip.keyPoints.take(3).map { point ->
                buildStaticLayout(
                    text = "•  $point",
                    paint = pointPaint,
                    width = width,
                    lineSpacingMultiplier = 1.25f
                )
            }
            val totalHeight = titleLayout.height + 56f + summaryLayout.height +
                if (points.isEmpty()) 0f else (24f + points.sumOf { it.height + 12 }.toFloat())

            chosen = TipTextLayouts(titleLayout, summaryLayout, points)
            if (totalHeight <= maxHeight) {
                return chosen
            }
        }
        return chosen!!
    }

    private fun drawFooter(
        canvas: Canvas,
        left: Float,
        right: Float,
        top: Float,
        language: AppLanguage
    ) {
        val signaturePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#006780")
            textSize = 42f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        }
        val signatureLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6A808A")
            textSize = 18f
            letterSpacing = 0.08f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sigWidth = signaturePaint.measureText(SIGNATURE_TEXT)
        val sigX = right - sigWidth
        canvas.drawText(localizedText(language, "SIGNATURE"), sigX, top + 18f, signatureLabelPaint)
        canvas.drawText(SIGNATURE_TEXT, sigX, top + 62f, signaturePaint)

        // Subtle signature underline flourish
        val flourishPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#008099")
            strokeWidth = 3f
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
        }
        val flourishPath = Path().apply {
            moveTo(sigX - 4f, top + 72f)
            quadTo(sigX + sigWidth * 0.5f, top + 66f, right + 2f, top + 74f)
        }
        canvas.drawPath(flourishPath, flourishPaint)

        // General-information note on the left with generous separation from the signature
        val noteWidth = (sigX - left - 36f).toInt().coerceAtLeast(240)
        val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#546B75")
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val noteLayout = buildStaticLayout(
            text = localizedText(language, GENERAL_INFO_NOTE),
            paint = notePaint,
            width = noteWidth,
            lineSpacingMultiplier = 1.28f,
            maxLines = 3
        )
        canvas.save()
        canvas.translate(left, top + 20f)
        noteLayout.draw(canvas)
        canvas.restore()
    }

    private fun buildStaticLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        lineSpacingMultiplier: Float = 1.2f,
        maxLines: Int = Int.MAX_VALUE
    ): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(1))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setLineSpacing(0f, lineSpacingMultiplier)
            .setMaxLines(maxLines)
            .build()
    }

    private fun formatDateForShare(dateKey: String, language: AppLanguage): String {
        if (dateKey.isBlank()) return ""
        return runCatching {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val date = parser.parse(dateKey) ?: return ""
            val displayLocale = if (language == AppLanguage.SWAHILI) Locale.forLanguageTag("sw") else Locale.getDefault()
            SimpleDateFormat("d MMM yyyy", displayLocale).format(date)
        }.getOrDefault("")
    }

    fun saveTipBitmapToCache(context: Context, tip: HealthTip, bitmap: Bitmap): File {
        val dir = File(context.cacheDir, SHARE_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        } else {
            // Keep only the latest shared image to avoid accumulating temporary files
            dir.listFiles()?.forEach { oldFile ->
                runCatching { oldFile.delete() }
            }
        }
        val safeId = tip.id.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "today" }
        val file = File(dir, "abby_medics_health_tip_$safeId.png")
        FileOutputStream(file).use { out ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                "Failed to encode health tip PNG."
            }
        }
        return file
    }

    fun openShareSheet(context: Context, tip: HealthTip, imageFile: File) {
        val language = AppLanguagePreferences.load(context)
        val authority = "${context.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(context, authority, imageFile)
        val companionText = buildString {
            appendLine(localizedText(language, "Today's Health Tip — Abby Medics"))
            appendLine()
            appendLine(tip.title)
            appendLine(tip.shortSummary)
            appendLine()
            appendLine(localizedText(language, "Source: ${tip.sourceName} • Reviewed: ${tip.reviewedAt}"))
            appendLine(localizedText(language, GENERAL_INFO_NOTE))
            append("— $SIGNATURE_TEXT")
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, localizedText(language, "Today's Health Tip: ${tip.title}"))
            putExtra(Intent.EXTRA_TEXT, companionText)
            clipData = ClipData.newUri(
                context.contentResolver,
                localizedText(language, "Today's Health Tip"),
                contentUri
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(
            shareIntent,
            localizedText(language, "Share Today's Health Tip")
        ).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        runCatching {
            context.startActivity(chooser)
        }.onFailure {
            Toast.makeText(
                context,
                localizedText(language, "No app available to share this image."),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

@Composable
internal fun rememberHealthTipShareAction(): Pair<Boolean, (HealthTip) -> Unit> {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val language = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    var isSharing by remember { mutableStateOf(false) }

    val shareAction: (HealthTip) -> Unit = { tip ->
        if (!isSharing) {
            isSharing = true
            scope.launch {
                try {
                    val result = runCatching {
                        withContext(Dispatchers.IO) {
                            val bitmap = HealthTipShare.renderHealthTipBitmap(appContext, tip)
                            try {
                                HealthTipShare.saveTipBitmapToCache(appContext, tip, bitmap)
                            } finally {
                                bitmap.recycle()
                            }
                        }
                    }
                    result
                        .onSuccess { file ->
                            HealthTipShare.openShareSheet(context, tip, file)
                        }
                        .onFailure {
                            Toast.makeText(
                                context,
                                localizedText(language, "Could not prepare the health tip image. Please try again."),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                } finally {
                    isSharing = false
                }
            }
        }
    }

    return isSharing to shareAction
}
