package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.CardThemeMode
import com.example.data.model.QuoteItem
import com.example.data.model.SupplyMode
import com.example.ui.i18n.AppStrings
import java.io.File
import java.io.FileOutputStream

object PlasticCardRenderer {

  fun renderAndSharePng(
    context: Context,
    items: List<QuoteItem>,
    fallbackSingleItem: QuoteItem?,
    supplyMode: SupplyMode,
    cardTheme: CardThemeMode,
    settings: AppSettings,
    advancePkr: Long,
    strings: AppStrings,
    warrantyNote: String = "",
    onError: () -> Unit
  ) {
    runCatching {
      val renderItems = items.ifEmpty { listOfNotNull(fallbackSingleItem) }
      val totalArea = renderItems.sumOf { it.areaSqFt }
      val totalAmt = renderItems.sumOf { it.totalPkr }
      val pendingAmt = (totalAmt - advancePkr).coerceAtLeast(0L)

      val bitmap = createCardBitmap(
        context = context,
        items = renderItems,
        supplyMode = supplyMode,
        cardTheme = cardTheme,
        settings = settings,
        totalArea = totalArea,
        totalAmt = totalAmt,
        advanceAmt = advancePkr,
        pendingAmt = pendingAmt,
        strings = strings,
        includeDarkBackdrop = true,
        warrantyNote = warrantyNote
      )

      val cardsDir = File(context.cacheDir, "cards").apply { mkdirs() }
      val outFile = File(cardsDir, "enduro_quote_card.png")
      FileOutputStream(outFile).use { fos ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
      }
      bitmap.recycle()

      val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        outFile
      )

      val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, "${strings.brandWordmark} — ${strings.tagline}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      val chooser = Intent.createChooser(shareIntent, strings.waCardPngBtn).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
    }.onFailure {
      onError()
    }
  }

  internal fun createCardBitmap(
    context: Context,
    items: List<QuoteItem>,
    supplyMode: SupplyMode,
    cardTheme: CardThemeMode,
    settings: AppSettings,
    totalArea: Double,
    totalAmt: Long,
    advanceAmt: Long,
    pendingAmt: Long,
    strings: AppStrings,
    includeDarkBackdrop: Boolean = true,
    warrantyNote: String = ""
  ): Bitmap {
    val width = 1080
    val outerPad = 36f
    val cardLeft = outerPad
    val cardRight = width - outerPad
    val cardWidth = cardRight - cardLeft
    val innerPad = 48f
    val contentLeft = cardLeft + innerPad
    val contentRight = cardRight - innerPad
    val contentWidth = contentRight - contentLeft
    val isRtl = strings.isRtl
    val lang = settings.lang

    val bodyBaseTypeface = ResourcesCompat.getFont(
      context,
      if (isRtl) R.font.noto_sans_arabic else R.font.plus_jakarta_sans
    ) ?: Typeface.DEFAULT
    val displayTypeface = ResourcesCompat.getFont(context, R.font.outfit) ?: Typeface.DEFAULT_BOLD
    val boldBodyTypeface = Typeface.create(bodyBaseTypeface, Typeface.BOLD)
    val boldDisplayTypeface = Typeface.create(displayTypeface, Typeface.BOLD)

    val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 42f
      typeface = boldBodyTypeface
    }
    val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(220, 255, 255, 255)
      textSize = 26f
      typeface = bodyBaseTypeface
    }
    val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor(cardTheme.accentHex)
      textSize = 22f
      typeface = boldBodyTypeface
    }
    val statLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(200, 255, 255, 255)
      textSize = 22f
      typeface = bodyBaseTypeface
    }
    val statValuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 31f
      typeface = boldDisplayTypeface
    }
    val statValueAccentPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor(cardTheme.accentHex)
      textSize = 31f
      typeface = boldDisplayTypeface
    }
    val thPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(215, 255, 255, 255)
      textSize = 23f
      typeface = boldBodyTypeface
    }
    val cellPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 24f
      typeface = bodyBaseTypeface
    }
    val cellMutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(195, 255, 255, 255)
      textSize = 20f
      typeface = bodyBaseTypeface
    }
    val cellNumPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor(cardTheme.accentHex)
      textSize = 25f
      typeface = boldDisplayTypeface
    }
    val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(210, 255, 255, 255)
      textSize = 22f
      typeface = bodyBaseTypeface
    }
    val chipTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor("#14120C")
      textSize = 21f
      typeface = boldDisplayTypeface
      letterSpacing = 0.14f
      textAlign = Paint.Align.CENTER
    }

    // Build owner title, contact line, and supply mode badge
    val ownerText = listOf(settings.masterName.trim(), settings.shopName.trim())
      .filter { it.isNotBlank() }
      .joinToString(" — ")
      .ifBlank { strings.defaultOwnerFallback }
    val contactText = if (settings.masterPhone.isNotBlank()) {
      "${strings.contactPrefix}: ${settings.masterPhone.trim()}"
    } else {
      strings.tagline
    }
    val supplyBadgeText = strings.supplyLabel(supplyMode)

    // Pre-measure height dynamically
    val chipW = 190f
    val headerTextW = (contentWidth - chipW - 24f).toInt()
    val ownerLayout = buildLayout(ownerText, titlePaint, headerTextW, isRtl)
    val contactLayout = buildLayout(contactText, subPaint, headerTextW, isRtl)
    val badgePadH = 22f
    val badgePadV = 9f
    val badgeTextW = badgeTextPaint.measureText(supplyBadgeText)
    val badgeW = (badgeTextW + badgePadH * 2f).coerceAtMost(headerTextW.toFloat())
    val badgeH = (badgeTextPaint.fontSpacing + badgePadV * 2f).coerceAtLeast(44f)
    val headerHeight = (ownerLayout.height + 6f + contactLayout.height + 14f + badgeH).coerceAtLeast(112f)

    val statGap = 16f
    val statW = (contentWidth - statGap) / 2f
    val statH = 112f
    val statsTotalHeight = statH * 2f + statGap

    val colAreaW = contentWidth * 0.23f
    val colWorkW = contentWidth * 0.30f
    val colSizeW = contentWidth * 0.26f
    val colAmtW = contentWidth * 0.21f

    data class RowLayouts(
      val room: StaticLayout,
      val work: StaticLayout,
      val size: StaticLayout,
      val amt: StaticLayout,
      val height: Float
    )

    val rowLayouts = items.map { item ->
      val roomL = buildLayout(item.roomName, cellPaint, colAreaW.toInt() - 12, isRtl)
      val workText = "${item.categoryName(lang)}\n${item.className(lang)} • ${strings.supplyLabel(item.supplyMode)}"
      val workL = buildLayout(workText, cellMutedPaint, colWorkW.toInt() - 12, isRtl)
      val sizeText = QuoteFormatter.formatSizeLabel(item, strings)
      val sizeL = buildLayout(sizeText, cellMutedPaint, colSizeW.toInt() - 12, isRtl)
      val amtL = buildLayout(QuoteFormatter.formatPkr(item.totalPkr), cellNumPaint, colAmtW.toInt() - 10, !isRtl)
      val h = maxOf(roomL.height, workL.height, sizeL.height, amtL.height) + 28f
      RowLayouts(roomL, workL, sizeL, amtL, h)
    }

    val cleanNote = warrantyNote.trim()
    val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(232, 255, 255, 255)
      textSize = 21f
      typeface = bodyBaseTypeface
    }
    val noteLayout = if (cleanNote.isNotEmpty()) {
      buildLayout(cleanNote, notePaint, (contentWidth - 44f).toInt(), isRtl)
    } else null
    val noteBoxH = noteLayout?.let { it.height + 32f } ?: 0f
    val noteSpacing = if (noteLayout != null) 22f else 0f

    val tableHeaderH = 56f
    val rowsSumH = rowLayouts.sumOf { it.height.toDouble() }.toFloat()
    val footerH = 68f
    val cardHeight = innerPad + headerHeight + 34f + statsTotalHeight + 38f + tableHeaderH + rowsSumH + noteSpacing + noteBoxH + 26f + footerH + innerPad
    val totalHeight = (cardHeight + outerPad * 2f).toInt().coerceAtLeast(640)

    val bitmap = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Crisp dark backdrop for PNG share, clean white for PDF print paper
    canvas.drawColor(if (includeDarkBackdrop) Color.parseColor("#0B0D11") else Color.WHITE)

    // Draw rounded metallic plastic card
    val cardRect = RectF(cardLeft, outerPad, cardRight, totalHeight - outerPad)
    val cornerRadius = 42f

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(
        cardRect.left,
        cardRect.top,
        cardRect.right,
        cardRect.bottom,
        intArrayOf(
          Color.parseColor(cardTheme.startHex),
          Color.parseColor(cardTheme.midHex),
          Color.parseColor(cardTheme.endHex)
        ),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, bgPaint)

    // Subtle diagonal metallic sheen
    val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = RadialGradient(
        cardRect.right - 120f,
        cardRect.top + 80f,
        520f,
        Color.argb(46, 255, 255, 255),
        Color.TRANSPARENT,
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, sheenPaint)

    // Translucent card border
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3f
      color = Color.argb(75, 255, 255, 255)
    }
    canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, borderPaint)

    // Header Row (Owner info + Supply Badge + PREMIUM gold chip)
    var cursorY = outerPad + innerPad
    val chipH = 52f
    val chipLeft = if (isRtl) contentLeft else contentRight - chipW
    val chipRect = RectF(chipLeft, cursorY + 4f, chipLeft + chipW, cursorY + 4f + chipH)
    val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(
        chipRect.left,
        chipRect.top,
        chipRect.right,
        chipRect.bottom,
        Color.parseColor("#F3D27A"),
        Color.parseColor("#B88424"),
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRoundRect(chipRect, chipH / 2f, chipH / 2f, chipPaint)
    val chipTextY = chipRect.centerY() - (chipTextPaint.descent() + chipTextPaint.ascent()) / 2f
    canvas.drawText("PREMIUM", chipRect.centerX(), chipTextY, chipTextPaint)

    val textStartX = if (isRtl) contentRight - headerTextW else contentLeft
    canvas.save()
    canvas.translate(textStartX, cursorY)
    ownerLayout.draw(canvas)
    canvas.translate(0f, ownerLayout.height + 6f)
    contactLayout.draw(canvas)
    canvas.restore()

    // Supply Mode Pill below contact line
    val badgeTop = cursorY + ownerLayout.height + 6f + contactLayout.height + 14f
    val badgeLeft = if (isRtl) contentRight - badgeW else contentLeft
    val badgeRect = RectF(badgeLeft, badgeTop, badgeLeft + badgeW, badgeTop + badgeH)
    val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(30, 255, 255, 255)
    }
    val badgeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2f
      color = Color.argb(66, 255, 255, 255)
    }
    canvas.drawRoundRect(badgeRect, badgeH / 2f, badgeH / 2f, badgeBgPaint)
    canvas.drawRoundRect(badgeRect, badgeH / 2f, badgeH / 2f, badgeBorderPaint)
    val badgeLayout = buildLayout(supplyBadgeText, badgeTextPaint, (badgeW - badgePadH * 1.4f).toInt(), isRtl)
    canvas.save()
    val badgeTextTop = badgeRect.centerY() - badgeLayout.height / 2f
    val badgeTextX = if (isRtl) badgeRect.right - badgePadH - (badgeW - badgePadH * 1.4f) else badgeRect.left + badgePadH
    canvas.translate(badgeTextX, badgeTextTop)
    badgeLayout.draw(canvas)
    canvas.restore()

    cursorY += headerHeight + 34f

    // 4 Stat Boxes (2x2 grid)
    val statItems = listOf(
      Triple(strings.cardTotalFtLabel, "${QuoteFormatter.formatArea(totalArea)} ${strings.sqFtUnit}", false),
      Triple(strings.cardTotalAmtLabel, QuoteFormatter.formatPkr(totalAmt), true),
      Triple(strings.cardAdvanceLabel, QuoteFormatter.formatPkr(advanceAmt), false),
      Triple(strings.cardPendingLabel, QuoteFormatter.formatPkr(pendingAmt), pendingAmt > 0L)
    )
    val statBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(24, 255, 255, 255)
    }
    val statBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2f
      color = Color.argb(44, 255, 255, 255)
    }

    statItems.forEachIndexed { idx, (label, value, highlight) ->
      val col = idx % 2
      val row = idx / 2
      val actualCol = if (isRtl) 1 - col else col
      val left = contentLeft + actualCol * (statW + statGap)
      val top = cursorY + row * (statH + statGap)
      val rect = RectF(left, top, left + statW, top + statH)
      canvas.drawRoundRect(rect, 22f, 22f, statBgPaint)
      canvas.drawRoundRect(rect, 22f, 22f, statBorderPaint)

      val lLayout = buildLayout(label, statLabelPaint, (statW - 40f).toInt(), isRtl)
      val vLayout = buildLayout(value, if (highlight) statValueAccentPaint else statValuePaint, (statW - 40f).toInt(), isRtl)
      canvas.save()
      canvas.translate(left + 20f, top + 18f)
      lLayout.draw(canvas)
      canvas.translate(0f, lLayout.height + 6f)
      vLayout.draw(canvas)
      canvas.restore()
    }

    cursorY += statsTotalHeight + 38f

    // Table Header
    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(48, 255, 255, 255)
      strokeWidth = 2f
    }
    val thAreaX: Float
    val thWorkX: Float
    val thSizeX: Float
    val thAmtX: Float
    if (isRtl) {
      thAreaX = contentRight - colAreaW
      thWorkX = thAreaX - colWorkW
      thSizeX = thWorkX - colSizeW
      thAmtX = contentLeft
    } else {
      thAreaX = contentLeft
      thWorkX = thAreaX + colAreaW
      thSizeX = thWorkX + colWorkW
      thAmtX = thSizeX + colSizeW
    }

    drawTextInColumn(canvas, strings.thArea, thPaint, thAreaX, cursorY, colAreaW, isRtl)
    drawTextInColumn(canvas, strings.thCategory, thPaint, thWorkX, cursorY, colWorkW, isRtl)
    drawTextInColumn(canvas, strings.thSize, thPaint, thSizeX, cursorY, colSizeW, isRtl)
    drawTextInColumn(canvas, strings.thEstimate, thPaint, thAmtX, cursorY, colAmtW, !isRtl)

    cursorY += tableHeaderH - 12f
    canvas.drawLine(contentLeft, cursorY, contentRight, cursorY, linePaint)
    cursorY += 12f

    // Table Rows
    rowLayouts.forEach { row ->
      val rowTop = cursorY + 12f
      canvas.save()
      canvas.translate(thAreaX + 6f, rowTop)
      row.room.draw(canvas)
      canvas.restore()

      canvas.save()
      canvas.translate(thWorkX + 6f, rowTop)
      row.work.draw(canvas)
      canvas.restore()

      canvas.save()
      canvas.translate(thSizeX + 6f, rowTop)
      row.size.draw(canvas)
      canvas.restore()

      canvas.save()
      canvas.translate(thAmtX + 4f, rowTop)
      row.amt.draw(canvas)
      canvas.restore()

      cursorY += row.height
      canvas.drawLine(contentLeft, cursorY, contentRight, cursorY, linePaint)
    }

    // Optional Warranty / Touch-up Note Banner
    if (noteLayout != null) {
      cursorY += 22f
      val noteRect = RectF(contentLeft, cursorY, contentRight, cursorY + noteBoxH)
      val noteBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(24, 255, 255, 255)
      }
      canvas.drawRoundRect(noteRect, 18f, 18f, noteBgPaint)
      canvas.save()
      canvas.translate(contentLeft + 22f, cursorY + 16f)
      noteLayout.draw(canvas)
      canvas.restore()
      cursorY += noteBoxH
    }

    // Dashed Footer Divider + Footer Text
    cursorY += 26f
    val dashedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(72, 255, 255, 255)
      strokeWidth = 2f
      pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
    }
    canvas.drawLine(contentLeft, cursorY, contentRight, cursorY, dashedPaint)
    cursorY += 22f

    val dateStr = QuoteFormatter.formatDate()
    val srcStr = strings.cardSourceLabel
    val leftFooter = if (isRtl) srcStr else dateStr
    val rightFooter = if (isRtl) dateStr else srcStr
    val fPaintLeft = TextPaint(footerPaint).apply { textAlign = Paint.Align.LEFT }
    val fPaintRight = TextPaint(footerPaint).apply { textAlign = Paint.Align.RIGHT }
    canvas.drawText(leftFooter, contentLeft, cursorY + 24f, fPaintLeft)
    canvas.drawText(rightFooter, contentRight, cursorY + 24f, fPaintRight)

    return bitmap
  }

  private fun buildLayout(
    text: String,
    paint: TextPaint,
    width: Int,
    alignRight: Boolean
  ): StaticLayout {
    val safeWidth = width.coerceAtLeast(16)
    val align = if (alignRight) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL
    return StaticLayout.Builder.obtain(text, 0, text.length, paint, safeWidth)
      .setAlignment(align)
      .setIncludePad(false)
      .build()
  }

  private fun drawTextInColumn(
    canvas: Canvas,
    text: String,
    paint: TextPaint,
    colLeft: Float,
    topY: Float,
    colWidth: Float,
    alignRight: Boolean
  ) {
    val layout = buildLayout(text, paint, colWidth.toInt() - 10, alignRight)
    canvas.save()
    canvas.translate(colLeft + 4f, topY)
    layout.draw(canvas)
    canvas.restore()
  }
}
