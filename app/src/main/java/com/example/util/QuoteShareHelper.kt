package com.example.util

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import com.example.data.model.AppLang
import com.example.data.model.AppSettings
import com.example.data.model.CalcMode
import com.example.data.model.CardThemeMode
import com.example.data.model.EstimateResult
import com.example.data.model.ModeComparison
import com.example.data.model.QuoteItem
import com.example.data.model.SupplyMode
import com.example.ui.i18n.AppStrings
import java.io.FileOutputStream
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

object QuoteFormatter {
  private val pkrFormat = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
  private val dimFormat = DecimalFormat("0.##", DecimalFormatSymbols(Locale.US))
  private val areaFormat = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))

  fun formatPkr(amount: Long): String = "PKR ${pkrFormat.format(amount)}"
  fun formatPkr(amount: Double): String = "PKR ${pkrFormat.format(amount)}"
  fun formatDim(value: Double): String = dimFormat.format(value)
  fun formatArea(value: Double): String = areaFormat.format(value)
  fun formatRate(value: Double): String = pkrFormat.format(value)

  fun formatConvertedArea(netSqFt: Double, strings: AppStrings): String =
    "${String.format(Locale.US, "%.2f", netSqFt)} ${strings.ftUnit}"

  fun formatDimWithIn(ft: Double, inch: Double): String {
    return if (inch > 0.0) {
      "${formatDim(ft)}'${formatDim(inch)}\""
    } else {
      "${formatDim(ft)}'0\""
    }
  }

  fun formatDimsLabel(
    isDirectFt: Boolean,
    lengthFt: Double,
    lengthIn: Double,
    widthFt: Double,
    widthIn: Double,
    deductSqFt: Double,
    netAreaSqFt: Double,
    strings: AppStrings
  ): String {
    val deductSuffix = if (deductSqFt > 0.0) {
      " (-${formatArea(deductSqFt)} ${strings.ftUnit})"
    } else {
      ""
    }
    val netText = "${formatArea(netAreaSqFt)} ${strings.sqFtUnit}"
    return when {
      isDirectFt -> "$netText$deductSuffix"
      lengthIn > 0.0 || widthIn > 0.0 ->
        "${formatDimWithIn(lengthFt, lengthIn)} × ${formatDimWithIn(widthFt, widthIn)}$deductSuffix ($netText)"
      else ->
        "${formatDim(lengthFt)} × ${formatDim(widthFt)} ${strings.ftUnit}$deductSuffix ($netText)"
    }
  }

  fun formatSizeLabel(item: QuoteItem, strings: AppStrings): String {
    val custom = item.customDimsLabel
    if (!custom.isNullOrBlank()) return custom
    return formatDimsLabel(
      isDirectFt = item.isDirectFt,
      lengthFt = item.lengthFt,
      lengthIn = item.lengthIn,
      widthFt = item.widthFt,
      widthIn = item.widthIn,
      deductSqFt = item.deductSqFt,
      netAreaSqFt = item.areaSqFt,
      strings = strings
    )
  }

  fun formatDate(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.US)
    return sdf.format(Date())
  }
}

object QuoteShareHelper {

  private fun appendProfileLines(builder: StringBuilder, settings: AppSettings) {
    val name = settings.masterName.trim()
    val shop = settings.shopName.trim()
    val phone = settings.masterPhone.trim()
    if (name.isNotBlank()) builder.appendLine("👤 *$name*")
    if (shop.isNotBlank()) builder.appendLine("🏢 $shop")
    if (phone.isNotBlank()) builder.appendLine("📞 $phone")
  }

  private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }

  fun buildSingleItemText(
    roomName: String,
    categoryName: String,
    className: String,
    supplyMode: SupplyMode,
    calcMode: CalcMode,
    lengthFt: Double,
    lengthIn: Double,
    widthFt: Double,
    widthIn: Double,
    estimate: EstimateResult,
    settings: AppSettings,
    strings: AppStrings
  ): String {
    val safeRoom = roomName.ifBlank { strings.roomPlaceholder }
    val sizeText = QuoteFormatter.formatDimsLabel(
      isDirectFt = calcMode == CalcMode.TOTAL_FT,
      lengthFt = lengthFt,
      lengthIn = lengthIn,
      widthFt = widthFt,
      widthIn = widthIn,
      deductSqFt = estimate.deductSqFt,
      netAreaSqFt = estimate.netAreaSqFt,
      strings = strings
    )
    return buildString {
      appendLine("*${strings.brandWordmark}*")
      appendLine("_${strings.tagline}_")
      appendProfileLines(this, settings)
      appendLine("📅 ${strings.invoiceDateLabel}: ${QuoteFormatter.formatDate()}")
      appendLine("────────────────")
      appendLine("${strings.thArea}: *$safeRoom*")
      appendLine("${strings.thCategory}: $categoryName — $className")
      appendLine("${strings.modeStatusPrefix}: ${strings.supplyLabel(supplyMode)}")
      appendLine("${strings.thSize}: $sizeText")
      appendLine("────────────────")
      appendLine("*${strings.thEstimate}: ${QuoteFormatter.formatPkr(estimate.finalPkr)}*")
      append(strings.cardSourceLabel)
    }
  }

  fun buildFullQuoteText(
    items: List<QuoteItem>,
    settings: AppSettings,
    advancePkr: Long,
    lang: AppLang,
    strings: AppStrings
  ): String {
    val grandTotal = items.sumOf { it.totalPkr }
    val totalArea = items.sumOf { it.areaSqFt }
    val pending = (grandTotal - advancePkr).coerceAtLeast(0L)
    return buildString {
      appendLine("*${strings.brandWordmark}* — _PREMIUM_")
      appendLine("_${strings.tagline}_")
      appendProfileLines(this, settings)
      appendLine("📅 ${strings.invoiceDateLabel}: ${QuoteFormatter.formatDate()}")
      appendLine("────────────────")
      items.forEachIndexed { index, item ->
        appendLine("${index + 1}. *${item.roomName}*")
        appendLine("   ${item.categoryName(lang)} • ${item.className(lang)} • ${strings.supplyLabel(item.supplyMode)}")
        appendLine(
          "   ${QuoteFormatter.formatSizeLabel(item, strings)} — " +
            "*${QuoteFormatter.formatPkr(item.totalPkr)}*"
        )
      }
      appendLine("────────────────")
      appendLine("${strings.cardTotalFtLabel}: ${QuoteFormatter.formatArea(totalArea)} ${strings.sqFtUnit}")
      appendLine("*${strings.cardTotalAmtLabel}: ${QuoteFormatter.formatPkr(grandTotal)}*")
      if (advancePkr > 0L) {
        appendLine("${strings.cardAdvanceLabel}: ${QuoteFormatter.formatPkr(advancePkr)}")
        appendLine("*${strings.cardPendingLabel}: ${QuoteFormatter.formatPkr(pending)}*")
      }
      append(strings.cardSourceLabel)
    }
  }

  fun buildComparisonWhatsAppText(
    comparison: ModeComparison,
    settings: AppSettings,
    warrantyNote: String,
    strings: AppStrings
  ): String {
    val owner = listOf(settings.masterName.trim(), settings.shopName.trim(), settings.masterPhone.trim())
      .filter { it.isNotBlank() }
      .joinToString(" | ")
      .ifBlank { strings.brandWordmark }
    val totalFtStr = String.format(Locale.US, "%.2f", comparison.totalAreaSqFt)
    return buildString {
      appendLine("*$owner*")
      appendLine("${strings.cmpTotalAreaPrefix}: $totalFtStr ${strings.ftUnit}")
      appendLine("• ${strings.cmpOptionA}: *${QuoteFormatter.formatPkr(comparison.withMaterialPkr)}*")
      appendLine("• ${strings.cmpOptionB}: *${QuoteFormatter.formatPkr(comparison.laborOnlyPkr)}*")
      if (warrantyNote.isNotBlank()) {
        appendLine("${strings.warrantyNotePrefix}: $warrantyNote")
      }
      append("_${strings.cardSourceLabel}_")
    }
  }

  fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
  }

  fun shareText(context: Context, text: String, chooserTitle: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
  }

  /**
   * Prints the metallic plastic estimate card directly via Android's native
   * PrintedPdfDocument & PrintDocumentAdapter — avoiding WebView/Chromium entirely.
   */
  fun printQuotePdf(
    context: Context,
    items: List<QuoteItem>,
    fallbackSingleItem: QuoteItem?,
    supplyMode: SupplyMode,
    cardTheme: CardThemeMode,
    settings: AppSettings,
    advancePkr: Long,
    @Suppress("UNUSED_PARAMETER") lang: AppLang,
    strings: AppStrings,
    warrantyNote: String = "",
    onError: () -> Unit
  ) {
    val hostContext = context.findActivity() ?: context
    val printManager = hostContext.getSystemService(Context.PRINT_SERVICE) as? PrintManager
    if (printManager == null) {
      onError()
      return
    }

    val printableItems = items.ifEmpty { listOfNotNull(fallbackSingleItem) }
    val grandTotal = printableItems.sumOf { it.totalPkr }
    val totalArea = printableItems.sumOf { it.areaSqFt }
    val pendingAmt = (grandTotal - advancePkr).coerceAtLeast(0L)
    val jobName = "Enduro_Card_${SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())}"

    runCatching {
      val adapter = EnduroCardPrintAdapter(
        context = hostContext.applicationContext,
        jobName = jobName,
        items = printableItems,
        supplyMode = supplyMode,
        cardTheme = cardTheme,
        settings = settings,
        totalArea = totalArea,
        totalAmt = grandTotal,
        advanceAmt = advancePkr,
        pendingAmt = pendingAmt,
        strings = strings,
        warrantyNote = warrantyNote
      )
      printManager.print(
        jobName,
        adapter,
        PrintAttributes.Builder()
          .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
          .build()
      )
    }.onFailure {
      onError()
    }
  }

  private class EnduroCardPrintAdapter(
    private val context: Context,
    private val jobName: String,
    private val items: List<QuoteItem>,
    private val supplyMode: SupplyMode,
    private val cardTheme: CardThemeMode,
    private val settings: AppSettings,
    private val totalArea: Double,
    private val totalAmt: Long,
    private val advanceAmt: Long,
    private val pendingAmt: Long,
    private val strings: AppStrings,
    private val warrantyNote: String
  ) : PrintDocumentAdapter() {

    private var printAttributes: PrintAttributes? = null
    private var cachedBitmap: Bitmap? = null
    private var pageCount: Int = 1

    private fun ensureBitmap(): Bitmap {
      val existing = cachedBitmap
      if (existing != null && !existing.isRecycled) return existing
      val fresh = PlasticCardRenderer.createCardBitmap(
        context = context,
        items = items,
        supplyMode = supplyMode,
        cardTheme = cardTheme,
        settings = settings,
        totalArea = totalArea,
        totalAmt = totalAmt,
        advanceAmt = advanceAmt,
        pendingAmt = pendingAmt,
        strings = strings,
        includeDarkBackdrop = false,
        warrantyNote = warrantyNote
      )
      cachedBitmap = fresh
      return fresh
    }

    override fun onLayout(
      oldAttributes: PrintAttributes?,
      newAttributes: PrintAttributes,
      cancellationSignal: CancellationSignal?,
      callback: LayoutResultCallback,
      extras: Bundle?
    ) {
      if (cancellationSignal?.isCanceled == true) {
        callback.onLayoutCancelled()
        return
      }
      printAttributes = newAttributes

      runCatching {
        val bitmap = ensureBitmap()
        val mediaSize = newAttributes.mediaSize ?: PrintAttributes.MediaSize.ISO_A4
        val pageW = (mediaSize.widthMils * 72f) / 1000f
        val pageH = (mediaSize.heightMils * 72f) / 1000f
        val margin = 20f
        val availW = (pageW - margin * 2f).coerceAtLeast(100f)
        val availH = (pageH - margin * 2f).coerceAtLeast(100f)
        val scale = availW / bitmap.width.toFloat()
        val scaledH = bitmap.height * scale
        pageCount = ceil(scaledH / availH).toInt().coerceAtLeast(1)

        val info = PrintDocumentInfo.Builder("$jobName.pdf")
          .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
          .setPageCount(pageCount)
          .build()
        callback.onLayoutFinished(info, newAttributes != oldAttributes)
      }.onFailure { err ->
        callback.onLayoutFailed(err.message ?: strings.printError)
      }
    }

    override fun onWrite(
      pages: Array<out PageRange>?,
      destination: ParcelFileDescriptor,
      cancellationSignal: CancellationSignal?,
      callback: WriteResultCallback
    ) {
      if (cancellationSignal?.isCanceled == true) {
        callback.onWriteCancelled()
        return
      }

      val attrs = printAttributes ?: PrintAttributes.Builder()
        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
        .build()

      var pdfDocument: PrintedPdfDocument? = null
      try {
        val bitmap = ensureBitmap()
        pdfDocument = PrintedPdfDocument(context, attrs)
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        val requestedPages = pages ?: arrayOf(PageRange.ALL_PAGES)
        val written = mutableListOf<PageRange>()

        for (pageIndex in 0 until pageCount) {
          if (cancellationSignal?.isCanceled == true) {
            callback.onWriteCancelled()
            return
          }
          if (!isPageRequested(pageIndex, requestedPages)) continue

          val page = pdfDocument.startPage(pageIndex)
          val canvas: Canvas = page.canvas
          canvas.drawColor(Color.WHITE)

          val contentRect = page.info.contentRect
          val margin = 20f
          val availW = (contentRect.width() - margin * 2f).coerceAtLeast(100f)
          val availH = (contentRect.height() - margin * 2f).coerceAtLeast(100f)
          val scale = availW / bitmap.width.toFloat()
          val sliceHeightPx = (availH / scale).toInt().coerceAtLeast(1)

          val srcTop = (pageIndex * sliceHeightPx).coerceAtMost(bitmap.height)
          val srcBottom = (srcTop + sliceHeightPx).coerceAtMost(bitmap.height)
          if (srcBottom > srcTop) {
            val srcRect = Rect(0, srcTop, bitmap.width, srcBottom)
            val destLeft = contentRect.left + margin
            val destTop = contentRect.top + margin
            val destHeight = (srcBottom - srcTop) * scale
            val destRect = RectF(destLeft, destTop, destLeft + availW, destTop + destHeight)
            canvas.drawBitmap(bitmap, srcRect, destRect, bitmapPaint)
          }

          pdfDocument.finishPage(page)
          written.add(PageRange(pageIndex, pageIndex))
        }

        FileOutputStream(destination.fileDescriptor).use { out ->
          pdfDocument.writeTo(out)
        }
        callback.onWriteFinished(
          if (written.isEmpty()) arrayOf(PageRange.ALL_PAGES) else written.toTypedArray()
        )
      } catch (e: Exception) {
        callback.onWriteFailed(e.message ?: strings.printError)
      } finally {
        pdfDocument?.close()
      }
    }

    override fun onFinish() {
      cachedBitmap?.let { bmp ->
        if (!bmp.isRecycled) bmp.recycle()
      }
      cachedBitmap = null
    }

    private fun isPageRequested(pageIndex: Int, ranges: Array<out PageRange>): Boolean {
      return ranges.any { range ->
        range == PageRange.ALL_PAGES || (pageIndex >= range.start && pageIndex <= range.end)
      }
    }
  }
}
