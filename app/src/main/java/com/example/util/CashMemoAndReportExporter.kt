package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.model.BengaliFormatters
import com.example.model.EggTransaction
import com.example.model.WorkerSalarySummary
import java.io.FileOutputStream

object CashMemoAndReportExporter {

    fun formatCashMemoShareText(
        businessName: String,
        businessPhone: String,
        businessAddress: String,
        tx: EggTransaction,
        previousShopDue: Long = 0L
    ): String = buildString {
        appendLine("বিসমিল্লাহির রাহমানির রাহিম")
        appendLine("════════════════════")
        appendLine(businessName)
        if (businessAddress.isNotBlank()) appendLine(businessAddress)
        if (businessPhone.isNotBlank()) appendLine("মোবাইল: $businessPhone")
        appendLine("────────────────────")
        appendLine("মেমো নং: #MEMO-${tx.id}")
        appendLine("তারিখ: ${tx.dateKey}")
        appendLine("দোকান/ক্রেতা: ${tx.shopName}")
        appendLine("────────────────────")
        if (tx.piecesCount > 0L) {
            val cases = tx.piecesCount / 30L
            val loose = tx.piecesCount % 30L
            val qtyStr = buildString {
                if (cases > 0L) append("${BengaliFormatters.formatNumber(cases)} কেস ")
                if (loose > 0L) append("${BengaliFormatters.formatNumber(loose)} পিস ")
                append("(${BengaliFormatters.formatNumber(tx.piecesCount)} পিস)")
            }
            appendLine("পরিমাণ: $qtyStr")
            if (tx.ratePerCase > 0L) {
                appendLine("দর: ${BengaliFormatters.formatTaka(tx.ratePerCase)} / কেস")
            }
        }
        if (!tx.note.isNullOrBlank()) {
            appendLine("বিবরণ: ${tx.note}")
        }
        appendLine("────────────────────")
        appendLine("মোট বিল: ${BengaliFormatters.formatTaka(tx.totalAmount)}")
        appendLine("নগদ জমা: ${BengaliFormatters.formatTaka(tx.paidAmount)}")
        appendLine("এই মেমোর বাকি: ${BengaliFormatters.formatTaka(tx.dueAmount)}")
        val totalShopDue = (previousShopDue + tx.dueAmount).coerceAtLeast(tx.dueAmount)
        if (previousShopDue > 0L) {
            appendLine("পূর্বের বকেয়া: ${BengaliFormatters.formatTaka(previousShopDue)}")
            appendLine("সর্বমোট বকেয়া: ${BengaliFormatters.formatTaka(totalShopDue)}")
        }
        appendLine("অবস্থা: ${if (tx.dueAmount == 0L) "পরিশোধিত (PAID)" else "বাকি (DUE)"}")
        appendLine("════════════════════")
        appendLine("ধন্যবাদ, আবার আসবেন।")
    }

    fun formatSalarySlipShareText(
        businessName: String,
        monthKey: String,
        summary: WorkerSalarySummary
    ): String = buildString {
        appendLine("$businessName — বেতন স্লিপ")
        appendLine("মাস: $monthKey")
        appendLine("কর্মী: ${summary.worker.name} (${summary.worker.designation})")
        appendLine("────────────────────")
        appendLine("মাসিক মূল বেতন: ${BengaliFormatters.formatTaka(summary.worker.monthlySalary)}")
        appendLine("উপস্থিত: ${BengaliFormatters.formatNumber(summary.presentDays.toLong())} দিন • হাফ: ${
            BengaliFormatters.formatNumber(summary.halfDays.toLong())
        } দিন • ছুটি: ${BengaliFormatters.formatNumber(summary.leaveDays.toLong())} দিন")
        appendLine("অর্জিত বেতন: ${BengaliFormatters.formatTaka(summary.earnedBaseSalary)}")
        appendLine("ভাতা (+): ${BengaliFormatters.formatTaka(summary.worker.allowance)}")
        appendLine("অগ্রিম (-): ${BengaliFormatters.formatTaka(summary.worker.advanceTaken)}")
        appendLine("কর্তন (-): ${BengaliFormatters.formatTaka(summary.worker.deduction)}")
        appendLine("────────────────────")
        appendLine("নিট প্রদেয় বেতন: ${BengaliFormatters.formatTaka(summary.netPayableSalary)}")
    }

    fun shareText(context: Context, title: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun dialPhone(context: Context, phone: String) {
        val clean = phone.trim()
        if (clean.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        context.startActivity(intent)
    }

    fun printLinesPdf(
        context: Context,
        jobName: String,
        title: String,
        subtitle: String,
        lines: List<String>
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = SimpleLinesPdfAdapter(jobName, title, subtitle, lines)
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    data class ExcelPdfRow(
        val isCollection: Boolean,
        val dateText: String,
        val rateText: String,
        val casesText: String,
        val totalText: String,
        val cashText: String,
        val dueText: String,
        val depositText: String,
        val runningDueText: String
    )

    data class ExcelPdfMonthBlock(
        val monthTitleBn: String,
        val openingDueText: String,
        val rows: List<ExcelPdfRow>,
        val totalCasesText: String,
        val totalPriceText: String,
        val totalCashText: String,
        val totalNewDueText: String,
        val totalDepositText: String,
        val closingDueText: String
    )

    fun printExcelMonthlyReportPdf(
        context: Context,
        jobName: String,
        businessName: String,
        businessAddress: String,
        shopName: String,
        phone: String,
        address: String,
        blocks: List<ExcelPdfMonthBlock>
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = ExcelMonthlyPdfAdapter(
            fileLabel = jobName,
            businessName = businessName,
            businessAddress = businessAddress,
            shopName = shopName,
            phone = phone,
            address = address,
            blocks = blocks
        )
        printManager.print(
            jobName,
            adapter,
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
                .build()
        )
    }

    private class ExcelMonthlyPdfAdapter(
        private val fileLabel: String,
        private val businessName: String,
        private val businessAddress: String,
        private val shopName: String,
        private val phone: String,
        private val address: String,
        private val blocks: List<ExcelPdfMonthBlock>
    ) : PrintDocumentAdapter() {

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes?,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback?,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback?.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder("$fileLabel.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                .build()
            callback?.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor?,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback?
        ) {
            val pdf = PdfDocument()
            try {
                // Landscape A4
                val pageWidth = 842
                val pageHeight = 595
                val margin = 24f
                val tableWidth = pageWidth - (margin * 2f) // 794f
                val colRatios = floatArrayOf(0.11f, 0.10f, 0.10f, 0.15f, 0.13f, 0.14f, 0.13f, 0.14f)
                val colWidths = colRatios.map { it * tableWidth }
                val colStarts = FloatArray(8)
                var accX = margin
                for (i in 0 until 8) {
                    colStarts[i] = accX
                    accX += colWidths[i]
                }

                val borderPaint = Paint().apply {
                    color = Color.BLACK
                    style = Paint.Style.STROKE
                    strokeWidth = 0.8f
                }
                val fillPaint = Paint().apply { style = Paint.Style.FILL }
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.BLACK
                    textSize = 9.5f
                    textAlign = Paint.Align.CENTER
                }
                val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.BLACK
                    textSize = 10f
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = Paint.Align.CENTER
                }
                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.BLACK
                    textSize = 16f
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = Paint.Align.CENTER
                }
                val leftBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.BLACK
                    textSize = 9.5f
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = Paint.Align.LEFT
                }

                fun drawCell(
                    canvas: android.graphics.Canvas,
                    x: Float,
                    y: Float,
                    w: Float,
                    h: Float,
                    bgColor: Int,
                    text: String,
                    textColor: Int = Color.BLACK,
                    bold: Boolean = false,
                    alignLeft: Boolean = false
                ) {
                    fillPaint.color = bgColor
                    canvas.drawRect(x, y, x + w, y + h, fillPaint)
                    canvas.drawRect(x, y, x + w, y + h, borderPaint)
                    val p = if (alignLeft) leftBoldPaint else if (bold) boldPaint else textPaint
                    p.color = textColor
                    val baseline = y + (h / 2f) - ((p.descent() + p.ascent()) / 2f)
                    val tx = if (alignLeft) x + 6f else x + (w / 2f)
                    canvas.drawText(text, tx, baseline, p)
                }

                var pageNumber = 1
                var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                var canvas = page.canvas
                var y = 24f

                fun newPage() {
                    pdf.finishPage(page)
                    pageNumber++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    y = 24f
                }

                // Bright Yellow Header Block (#FFFF00)
                val yellow = Color.parseColor("#FFFF00")
                fillPaint.color = yellow
                canvas.drawRect(margin, y, margin + tableWidth, y + 40f, fillPaint)
                canvas.drawRect(margin, y, margin + tableWidth, y + 40f, borderPaint)
                canvas.drawText(businessName, margin + tableWidth / 2f, y + 19f, titlePaint)
                boldPaint.color = Color.BLACK
                boldPaint.textSize = 9.5f
                canvas.drawText(businessAddress.ifBlank { "হোলসেল ডিম সরবরাহ প্রতিষ্ঠান" }, margin + tableWidth / 2f, y + 33f, boldPaint)
                y += 40f

                val splitW = tableWidth * 0.56f
                drawCell(canvas, margin, y, splitW, 18f, yellow, "দোকান নাম: $shopName", bold = true, alignLeft = true)
                drawCell(canvas, margin + splitW, y, tableWidth - splitW, 18f, yellow, "মোবাইল নং: ${phone.ifBlank { "-" }}", bold = true, alignLeft = true)
                y += 18f
                drawCell(canvas, margin, y, tableWidth, 18f, yellow, "ঠিকানা: ${address.ifBlank { "-" }}", bold = true, alignLeft = true)
                y += 18f

                // Colored 8-Column Header Row
                val headerLabels = arrayOf("তারিখ", "দর", "মোট কেস", "টোটাল দাম", "নগদ টাকা", "বাকি", "জমা", "মোট বাকি")
                val headerBgs = intArrayOf(
                    Color.parseColor("#7FA9EA"),
                    Color.parseColor("#FF00FF"),
                    Color.parseColor("#00FFFF"),
                    Color.parseColor("#FFE599"),
                    Color.parseColor("#E8F1F5"),
                    Color.parseColor("#FF0000"),
                    Color.parseColor("#00EE00"),
                    Color.parseColor("#D5A6BD")
                )
                val headerTextColors = intArrayOf(
                    Color.BLACK, Color.BLACK, Color.BLACK, Color.BLACK,
                    Color.BLACK, Color.WHITE, Color.BLACK, Color.BLACK
                )
                for (i in 0 until 8) {
                    drawCell(canvas, colStarts[i], y, colWidths[i], 24f, headerBgs[i], headerLabels[i], headerTextColors[i], bold = true)
                }
                y += 28f

                val green = Color.parseColor("#00EE00")
                val sage = Color.parseColor("#B6D7A8")
                val red = Color.parseColor("#DC2626")

                for (block in blocks) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onWriteCancelled()
                        pdf.close()
                        return
                    }
                    if (y > pageHeight - 90f) newPage()

                    leftBoldPaint.color = Color.BLACK
                    leftBoldPaint.textSize = 11.5f
                    canvas.drawText(block.monthTitleBn, margin + 2f, y + 14f, leftBoldPaint)
                    leftBoldPaint.textSize = 9.5f
                    y += 20f

                    // Opening due row
                    drawCell(canvas, colStarts[0], y, colWidths[0], 18f, Color.WHITE, "")
                    val mergedW = colWidths[1] + colWidths[2] + colWidths[3] + colWidths[4] + colWidths[5] + colWidths[6]
                    drawCell(canvas, colStarts[1], y, mergedW, 18f, Color.WHITE, "আগের মাসের বাকি", bold = true)
                    drawCell(canvas, colStarts[7], y, colWidths[7], 18f, Color.WHITE, block.openingDueText, textColor = red, bold = true)
                    y += 18f

                    for (row in block.rows) {
                        if (y > pageHeight - 48f) newPage()
                        if (row.isCollection) {
                            drawCell(canvas, colStarts[0], y, colWidths[0], 17f, green, row.dateText, bold = true)
                            drawCell(canvas, colStarts[1], y, colWidths[1], 17f, green, "জমা", bold = true)
                            for (i in 2..5) {
                                drawCell(canvas, colStarts[i], y, colWidths[i], 17f, green, "")
                            }
                            drawCell(canvas, colStarts[6], y, colWidths[6], 17f, green, row.depositText, bold = true)
                            drawCell(canvas, colStarts[7], y, colWidths[7], 17f, Color.WHITE, row.runningDueText, textColor = red, bold = true)
                        } else {
                            drawCell(canvas, colStarts[0], y, colWidths[0], 17f, Color.WHITE, row.dateText, bold = true)
                            drawCell(canvas, colStarts[1], y, colWidths[1], 17f, Color.WHITE, row.rateText, bold = true)
                            drawCell(canvas, colStarts[2], y, colWidths[2], 17f, Color.WHITE, row.casesText, bold = true)
                            drawCell(canvas, colStarts[3], y, colWidths[3], 17f, Color.WHITE, row.totalText, bold = true)
                            drawCell(canvas, colStarts[4], y, colWidths[4], 17f, Color.WHITE, row.cashText, bold = true)
                            drawCell(canvas, colStarts[5], y, colWidths[5], 17f, Color.WHITE, row.dueText, textColor = red, bold = true)
                            drawCell(canvas, colStarts[6], y, colWidths[6], 17f, Color.WHITE, "")
                            drawCell(canvas, colStarts[7], y, colWidths[7], 17f, Color.WHITE, row.runningDueText, textColor = red, bold = true)
                        }
                        y += 17f
                    }

                    // Monthly total row (#B6D7A8)
                    val totalLabelW = colWidths[0] + colWidths[1]
                    drawCell(canvas, colStarts[0], y, totalLabelW, 28f, sage, "মাসের মোট", bold = true)
                    drawCell(canvas, colStarts[2], y, colWidths[2], 28f, sage, block.totalCasesText, bold = true)
                    drawCell(canvas, colStarts[3], y, colWidths[3], 28f, sage, block.totalPriceText, bold = true)
                    drawCell(canvas, colStarts[4], y, colWidths[4], 28f, sage, block.totalCashText, bold = true)
                    drawCell(canvas, colStarts[5], y, colWidths[5], 28f, sage, block.totalNewDueText, textColor = red, bold = true)
                    drawCell(canvas, colStarts[6], y, colWidths[6], 28f, sage, block.totalDepositText, bold = true)
                    drawCell(canvas, colStarts[7], y, colWidths[7], 28f, sage, block.closingDueText, textColor = red, bold = true)
                    y += 40f
                }

                pdf.finishPage(page)
                destination?.fileDescriptor?.let { fd ->
                    FileOutputStream(fd).use { out -> pdf.writeTo(out) }
                }
                callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback?.onWriteFailed(e.localizedMessage ?: "Excel PDF export failed")
            } finally {
                pdf.close()
            }
        }
    }

    private class SimpleLinesPdfAdapter(
        private val fileLabel: String,
        private val title: String,
        private val subtitle: String,
        private val lines: List<String>
    ) : PrintDocumentAdapter() {

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes?,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback?,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback?.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder("$fileLabel.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                .build()
            callback?.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor?,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback?
        ) {
            val pdf = PdfDocument()
            try {
                val pageWidth = 595
                val pageHeight = 842
                var pageNumber = 1
                var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                var canvas = page.canvas

                val titlePaint = Paint().apply {
                    color = Color.parseColor("#1D4ED8")
                    textSize = 17f
                    typeface = Typeface.DEFAULT_BOLD
                }
                val subPaint = Paint().apply {
                    color = Color.parseColor("#475569")
                    textSize = 11f
                }
                val bodyPaint = Paint().apply {
                    color = Color.parseColor("#0F172A")
                    textSize = 12f
                }
                val linePaint = Paint().apply {
                    color = Color.parseColor("#CBD5E1")
                    strokeWidth = 1f
                }

                var y = 46f
                canvas.drawText(title, 36f, y, titlePaint)
                y += 18f
                canvas.drawText(subtitle, 36f, y, subPaint)
                y += 14f
                canvas.drawLine(36f, y, pageWidth - 36f, y, linePaint)
                y += 22f

                for (line in lines) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onWriteCancelled()
                        pdf.close()
                        return
                    }
                    if (y > pageHeight - 50f) {
                        pdf.finishPage(page)
                        pageNumber++
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                        canvas = page.canvas
                        y = 46f
                    }
                    canvas.drawText(line.take(90), 36f, y, bodyPaint)
                    y += 18f
                }

                pdf.finishPage(page)
                destination?.fileDescriptor?.let { fd ->
                    FileOutputStream(fd).use { out -> pdf.writeTo(out) }
                }
                callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback?.onWriteFailed(e.localizedMessage ?: "PDF export failed")
            } finally {
                pdf.close()
            }
        }
    }
}
