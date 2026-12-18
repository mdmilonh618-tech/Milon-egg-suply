package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.model.BengaliFormatters
import com.example.model.CapitalDirection
import com.example.model.CapitalPeriodReport
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CapitalPdfExporter {

    fun printOrSaveCapitalReportPdf(
        context: Context,
        businessName: String,
        report: CapitalPeriodReport
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "Capital_Report_${report.startDateKey}_${report.endDateKey}"
        val adapter = CapitalPdfDocumentAdapter(context, businessName, report)
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    private class CapitalPdfDocumentAdapter(
        private val context: Context,
        private val businessName: String,
        private val report: CapitalPeriodReport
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
            val info = PrintDocumentInfo.Builder("capital_report.pdf")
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
                    textSize = 18f
                    typeface = Typeface.DEFAULT_BOLD
                }
                val headingPaint = Paint().apply {
                    color = Color.parseColor("#0F172A")
                    textSize = 13f
                    typeface = Typeface.DEFAULT_BOLD
                }
                val bodyPaint = Paint().apply {
                    color = Color.parseColor("#1E293B")
                    textSize = 11f
                }
                val mutedPaint = Paint().apply {
                    color = Color.parseColor("#64748B")
                    textSize = 10f
                }
                val linePaint = Paint().apply {
                    color = Color.parseColor("#CBD5E1")
                    strokeWidth = 1f
                }

                var y = 44f
                canvas.drawText("$businessName — মূলধন রিপোর্ট (Capital Report)", 36f, y, titlePaint)
                y += 20f
                val periodText = if (report.startDateKey.isBlank() && report.endDateKey.isBlank()) {
                    "সময়কাল: শুরু থেকে আজ পর্যন্ত (${BengaliFormatters.todayDateKey()})"
                } else {
                    "সময়কাল: ${report.startDateKey.ifBlank { "শুরু" }} থেকে ${report.endDateKey.ifBlank { "আজ" }}"
                }
                canvas.drawText(periodText, 36f, y, mutedPaint)
                y += 16f
                canvas.drawLine(36f, y, pageWidth - 36f, y, linePaint)
                y += 20f

                canvas.drawText("সারসংক্ষেপ (Summary)", 36f, y, headingPaint)
                y += 18f
                val summaryRows = listOf(
                    "শুরুতে মূলধন (Opening Capital)" to BengaliFormatters.formatTaka(report.openingCapital),
                    "মোট যোগ হয়েছে (Added)" to BengaliFormatters.formatTaka(report.periodAdded),
                    "খামারি ডিম ক্রয় পরিশোধ (Farm Paid)" to BengaliFormatters.formatTaka(report.periodFarmPayments),
                    "অন্যান্য অনুমোদিত খরচ (Other Expense)" to BengaliFormatters.formatTaka(report.periodOtherExpenses),
                    "মোট খরচ হয়েছে (Total Spent)" to BengaliFormatters.formatTaka(report.periodTotalSpent),
                    "বর্তমানে অবশিষ্ট মূলধন (Closing Capital)" to BengaliFormatters.formatTaka(report.closingCapital)
                )
                for ((label, value) in summaryRows) {
                    canvas.drawText(label, 40f, y, bodyPaint)
                    canvas.drawText(value, 390f, y, headingPaint)
                    y += 17f
                }

                y += 10f
                canvas.drawLine(36f, y, pageWidth - 36f, y, linePaint)
                y += 20f
                canvas.drawText("লেনদেনের তালিকা (${report.entries.size} টি)", 36f, y, headingPaint)
                y += 18f

                val timeFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
                for (entry in report.entries) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onWriteCancelled()
                        pdf.close()
                        return
                    }
                    if (y > pageHeight - 60f) {
                        pdf.finishPage(page)
                        pageNumber++
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                        canvas = page.canvas
                        y = 44f
                    }
                    val sign = if (entry.direction == CapitalDirection.IN) "+" else "-"
                    val rowTitle = "${entry.dateKey} | ${entry.entryType.bnLabel} | $sign${
                        BengaliFormatters.formatTaka(entry.amount, withUnit = false)
                    }"
                    val rowSub = buildString {
                        append(entry.sourceOrReason)
                        if (entry.supplierName.isNotBlank()) append(" • খামারি: ${entry.supplierName}")
                        if (entry.chalanNumber.isNotBlank()) append(" • চালান: ${entry.chalanNumber}")
                        append(" • ${entry.paymentMethod} (${timeFormat.format(Date(entry.timestampMillis))})")
                    }
                    canvas.drawText(rowTitle, 38f, y, headingPaint)
                    y += 14f
                    canvas.drawText(rowSub.take(86), 38f, y, mutedPaint)
                    y += 18f
                }

                pdf.finishPage(page)
                destination?.fileDescriptor?.let { fd ->
                    FileOutputStream(fd).use { out ->
                        pdf.writeTo(out)
                    }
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
