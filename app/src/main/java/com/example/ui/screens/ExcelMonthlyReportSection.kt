package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BengaliFormatters
import com.example.model.EggTransaction
import com.example.model.ShopRecord
import com.example.model.TxType
import com.example.util.CashMemoAndReportExporter
import java.util.Locale

private val ExcelYellow = Color(0xFFFFFF00)
private val ExcelColDate = Color(0xFF7FA9EA)
private val ExcelColRate = Color(0xFFFF00FF)
private val ExcelColCases = Color(0xFF00FFFF)
private val ExcelColTotal = Color(0xFFFFE599)
private val ExcelColCash = Color(0xFFE8F1F5)
private val ExcelColDue = Color(0xFFFF0000)
private val ExcelColDeposit = Color(0xFF00EE00)
private val ExcelColRunning = Color(0xFFD5A6BD)
private val ExcelSageTotal = Color(0xFFB6D7A8)
private val ExcelRedText = Color(0xFFDC2626)
private val ExcelBorderBlack = Color(0xFF000000)

private val BengaliMonths = mapOf(
    "01" to "জানুয়ারি",
    "02" to "ফেব্রুয়ারি",
    "03" to "মার্চ",
    "04" to "এপ্রিল",
    "05" to "মে",
    "06" to "জুন",
    "07" to "জুলাই",
    "08" to "আগস্ট",
    "09" to "সেপ্টেম্বর",
    "10" to "অক্টোবর",
    "11" to "নভেম্বর",
    "12" to "ডিসেম্বর"
)

data class ExcelReportRow(
    val txId: String,
    val isCollection: Boolean,
    val dateFormatted: String,
    val rate: Double,
    val casesDisplay: String,
    val casesNumeric: Double,
    val totalPrice: Long,
    val cashPaid: Long,
    val due: Long,
    val deposit: Long,
    val runningTotalDue: Long,
    val originalTx: EggTransaction
)

data class ExcelMonthBlock(
    val monthKey: String,
    val monthTitleBn: String,
    val openingDue: Long,
    val rows: List<ExcelReportRow>,
    val totalCases: Double,
    val totalPrice: Long,
    val totalCashPaid: Long,
    val totalNewDue: Long,
    val totalDeposit: Long,
    val closingDue: Long
)

object MonthlyExcelReportBuilder {

    fun monthKeyToBengaliTitle(monthKey: String): String {
        val parts = monthKey.split("-")
        if (parts.size != 2) return monthKey
        val yearBn = parts[0].map { ch ->
            when (ch) {
                in '0'..'9' -> '\u09E6' + (ch - '0')
                else -> ch
            }
        }.joinToString("")
        val monthBn = BengaliMonths[parts[1]] ?: parts[1]
        return "$monthBn $yearBn"
    }

    fun formatDateDdMmYy(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return dateKey
        val yy = parts[0].takeLast(2)
        return "${parts[2]}-${parts[1]}-$yy"
    }

    fun formatMoney(amount: Long): String =
        String.format(Locale.US, "%,.2f", amount.toDouble())

    fun formatDouble(value: Double): String =
        String.format(Locale.US, "%,.2f", value)

    fun formatCases(cases: Double): String {
        return if (kotlin.math.abs(cases - kotlin.math.round(cases)) < 0.005) {
            kotlin.math.round(cases).toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", cases)
        }
    }

    fun buildExcelMonthBlocks(
        transactions: List<EggTransaction>,
        selectedShop: ShopRecord?
    ): List<ExcelMonthBlock> {
        val filtered = transactions
            .filter {
                val type = TxType.fromRaw(it.txType)
                type == TxType.ORDER || type == TxType.COLLECTION
            }
            .filter { tx ->
                if (selectedShop == null) true
                else {
                    val shopMatchId = !tx.shopId.isNullOrBlank() && tx.shopId == selectedShop.id
                    val shopMatchName = tx.shopName.trim().equals(selectedShop.name.trim(), ignoreCase = true)
                    shopMatchId || shopMatchName
                }
            }
            .sortedWith(compareBy<EggTransaction> { it.dateKey }.thenBy { it.createdAtMillis }.thenBy { it.id })

        if (filtered.isEmpty()) {
            val currentKey = BengaliFormatters.currentMonthKey()
            return listOf(
                ExcelMonthBlock(
                    monthKey = currentKey,
                    monthTitleBn = monthKeyToBengaliTitle(currentKey),
                    openingDue = selectedShop?.dueAmount ?: 0L,
                    rows = emptyList(),
                    totalCases = 0.0,
                    totalPrice = 0L,
                    totalCashPaid = 0L,
                    totalNewDue = 0L,
                    totalDeposit = 0L,
                    closingDue = selectedShop?.dueAmount ?: 0L
                )
            )
        }

        val grouped = filtered.groupBy { it.monthKey.ifBlank { it.dateKey.take(7) } }
            .toSortedMap()

        var runningDue = 0L
        val blocks = mutableListOf<ExcelMonthBlock>()

        for ((monthKey, monthTxs) in grouped) {
            val openingDue = runningDue
            var sumCases = 0.0
            var sumPrice = 0L
            var sumCash = 0L
            var sumNewDue = 0L
            var sumDeposit = 0L
            val rows = mutableListOf<ExcelReportRow>()

            for (tx in monthTxs) {
                val type = TxType.fromRaw(tx.txType)
                if (type == TxType.COLLECTION) {
                    val dep = tx.paidAmount.coerceAtLeast(0L)
                    runningDue = (runningDue - dep).coerceAtLeast(0L)
                    sumDeposit += dep
                    rows.add(
                        ExcelReportRow(
                            txId = tx.id,
                            isCollection = true,
                            dateFormatted = formatDateDdMmYy(tx.dateKey),
                            rate = 0.0,
                            casesDisplay = "",
                            casesNumeric = 0.0,
                            totalPrice = 0L,
                            cashPaid = 0L,
                            due = 0L,
                            deposit = dep,
                            runningTotalDue = runningDue,
                            originalTx = tx
                        )
                    )
                } else {
                    val exactCases = if (tx.piecesCount > 0L) tx.piecesCount / 30.0 else tx.casesCount.toDouble()
                    val rate = if (tx.ratePerCase > 0L) {
                        tx.ratePerCase.toDouble()
                    } else if (exactCases > 0.0) {
                        tx.totalAmount.toDouble() / exactCases
                    } else {
                        0.0
                    }
                    runningDue += tx.dueAmount.coerceAtLeast(0L)
                    sumCases += exactCases
                    sumPrice += tx.totalAmount
                    sumCash += tx.paidAmount
                    sumNewDue += tx.dueAmount.coerceAtLeast(0L)
                    rows.add(
                        ExcelReportRow(
                            txId = tx.id,
                            isCollection = false,
                            dateFormatted = formatDateDdMmYy(tx.dateKey),
                            rate = rate,
                            casesDisplay = formatCases(exactCases),
                            casesNumeric = exactCases,
                            totalPrice = tx.totalAmount,
                            cashPaid = tx.paidAmount,
                            due = tx.dueAmount.coerceAtLeast(0L),
                            deposit = 0L,
                            runningTotalDue = runningDue,
                            originalTx = tx
                        )
                    )
                }
            }

            blocks.add(
                ExcelMonthBlock(
                    monthKey = monthKey,
                    monthTitleBn = monthKeyToBengaliTitle(monthKey),
                    openingDue = openingDue,
                    rows = rows,
                    totalCases = sumCases,
                    totalPrice = sumPrice,
                    totalCashPaid = sumCash,
                    totalNewDue = sumNewDue,
                    totalDeposit = sumDeposit,
                    closingDue = runningDue
                )
            )
        }
        return blocks
    }

    fun formatExcelCsv(
        businessName: String,
        businessAddress: String,
        headerShopName: String,
        headerPhone: String,
        headerAddress: String,
        blocks: List<ExcelMonthBlock>
    ): String = buildString {
        // UTF-8 BOM so Microsoft Excel renders Bengali cleanly
        append('\uFEFF')
        appendLine(csvCell(businessName))
        appendLine(csvCell(businessAddress))
        appendLine("${csvCell("দোকান নাম: $headerShopName")},${csvCell("মোবাইল নং: $headerPhone")},${csvCell("ঠিকানা: $headerAddress")}")
        appendLine("তারিখ,দর,মোট কেস,টোটাল দাম,নগদ টাকা,বাকি,জমা,মোট বাকি")
        for (block in blocks) {
            appendLine(csvCell(block.monthTitleBn))
            appendLine(",আগের মাসের বাকি,,,,,,${formatMoney(block.openingDue)}")
            for (r in block.rows) {
                if (r.isCollection) {
                    appendLine("${r.dateFormatted},জমা,,,,,${formatMoney(r.deposit)},${formatMoney(r.runningTotalDue)}")
                } else {
                    appendLine(
                        "${r.dateFormatted},${formatDouble(r.rate)},${r.casesDisplay},${formatMoney(r.totalPrice)},${formatMoney(r.cashPaid)},${formatMoney(r.due)},,${formatMoney(r.runningTotalDue)}"
                    )
                }
            }
            appendLine(
                "মাসের মোট,,${formatCases(block.totalCases)},${formatMoney(block.totalPrice)},${formatMoney(block.totalCashPaid)},${formatMoney(block.totalNewDue)},${formatMoney(block.totalDeposit)},${formatMoney(block.closingDue)}"
            )
            appendLine()
        }
    }

    fun toPdfBlocks(blocks: List<ExcelMonthBlock>): List<CashMemoAndReportExporter.ExcelPdfMonthBlock> =
        blocks.map { b ->
            CashMemoAndReportExporter.ExcelPdfMonthBlock(
                monthTitleBn = b.monthTitleBn,
                openingDueText = formatMoney(b.openingDue),
                rows = b.rows.map { r ->
                    CashMemoAndReportExporter.ExcelPdfRow(
                        isCollection = r.isCollection,
                        dateText = r.dateFormatted,
                        rateText = if (r.isCollection) "জমা" else formatDouble(r.rate),
                        casesText = r.casesDisplay,
                        totalText = formatMoney(r.totalPrice),
                        cashText = formatMoney(r.cashPaid),
                        dueText = formatMoney(r.due),
                        depositText = formatMoney(r.deposit),
                        runningDueText = formatMoney(r.runningTotalDue)
                    )
                },
                totalCasesText = formatCases(b.totalCases),
                totalPriceText = formatMoney(b.totalPrice),
                totalCashText = formatMoney(b.totalCashPaid),
                totalNewDueText = formatMoney(b.totalNewDue),
                totalDepositText = formatMoney(b.totalDeposit),
                closingDueText = formatMoney(b.closingDue)
            )
        }

    private fun csvCell(raw: String): String {
        val escaped = raw.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExcelMonthlyReportView(
    businessName: String,
    businessAddress: String,
    businessPhone: String,
    shops: List<ShopRecord>,
    transactions: List<EggTransaction>,
    onExportExcelCsv: (fileName: String, csvContent: String) -> Unit,
    onRefresh: () -> Unit,
    onSelectTransaction: (EggTransaction) -> Unit
) {
    val context = LocalContext.current
    var selectedShop by remember { mutableStateOf<ShopRecord?>(null) } // null == সব দোকানদার
    var dropdownExpanded by remember { mutableStateOf(false) }
    var zoomScale by remember { mutableFloatStateOf(1.0f) }
    val horizontalScroll = rememberScrollState()

    val blocks = remember(transactions, selectedShop) {
        MonthlyExcelReportBuilder.buildExcelMonthBlocks(transactions, selectedShop)
    }

    val headerShopName = selectedShop?.name ?: "সব দোকানদার"
    val headerPhone = selectedShop?.phone?.ifBlank { businessPhone }.orEmpty().ifBlank { businessPhone }
    val headerAddress = selectedShop?.routeName?.ifBlank { businessAddress }.orEmpty().ifBlank { businessAddress }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Shopkeeper / All-shops Selector (Yellow border like screenshot 1)
        ExposedDropdownMenuBox(
            expanded = dropdownExpanded,
            onExpandedChange = { dropdownExpanded = !dropdownExpanded }
        ) {
            OutlinedTextField(
                value = headerShopName,
                onValueChange = {},
                readOnly = true,
                label = { Text("দোকানদার নির্বাচন করুন") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFD4A017),
                    unfocusedBorderColor = Color(0xFFD4A017),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .testTag("excel_report_shop_dropdown")
            )
            ExposedDropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("সব দোকানদার (একত্রে)", fontWeight = FontWeight.Bold) },
                    onClick = {
                        selectedShop = null
                        dropdownExpanded = false
                    }
                )
                shops.forEach { shop ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(shop.name, fontWeight = FontWeight.SemiBold)
                                val sub = buildString {
                                    if (shop.routeName.isNotBlank()) append(shop.routeName)
                                    if (shop.dueAmount > 0L) {
                                        if (isNotEmpty()) append(" • ")
                                        append("বাকি: ${BengaliFormatters.formatTaka(shop.dueAmount)}")
                                    }
                                }
                                if (sub.isNotBlank()) {
                                    Text(sub, style = MaterialTheme.typography.labelSmall, color = ExcelRedText)
                                }
                            }
                        },
                        onClick = {
                            selectedShop = shop
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        // Action Toolbar: এক্সেল | পিডিএফ | রিফ্রেশ
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val csv = MonthlyExcelReportBuilder.formatExcelCsv(
                        businessName = businessName,
                        businessAddress = businessAddress,
                        headerShopName = headerShopName,
                        headerPhone = headerPhone,
                        headerAddress = headerAddress,
                        blocks = blocks
                    )
                    val safeName = headerShopName.replace(Regex("[^a-zA-Z0-9\u0980-\u09FF]+"), "_").take(24)
                    onExportExcelCsv("MonthlyReport_${safeName}.csv", csv)
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                modifier = Modifier.testTag("excel_export_button")
            ) {
                Icon(Icons.Rounded.Download, contentDescription = "এক্সেল", modifier = Modifier.size(18.dp), tint = Color(0xFF0F172A))
                Spacer(modifier = Modifier.width(6.dp))
                Text("এক্সেল", fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
            }

            OutlinedButton(
                onClick = {
                    CashMemoAndReportExporter.printExcelMonthlyReportPdf(
                        context = context,
                        jobName = "MonthlyStatement_${BengaliFormatters.currentMonthKey()}",
                        businessName = businessName,
                        businessAddress = businessAddress,
                        shopName = headerShopName,
                        phone = headerPhone,
                        address = headerAddress,
                        blocks = MonthlyExcelReportBuilder.toPdfBlocks(blocks)
                    )
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                modifier = Modifier.testTag("excel_pdf_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = "পিডিএফ", modifier = Modifier.size(18.dp), tint = Color(0xFF0F172A))
                Spacer(modifier = Modifier.width(6.dp))
                Text("পিডিএফ", fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
            }

            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("excel_refresh_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "রিফ্রেশ", tint = Color(0xFF0F172A))
            }
        }

        // Zoom Toolbar (right-aligned like screenshot 1)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "সারিতে ট্যাপ করে এডিট বা ডিলিট করুন",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { zoomScale = (zoomScale - 0.15f).coerceAtLeast(0.65f) },
                    modifier = Modifier.testTag("excel_zoom_out")
                ) {
                    Icon(Icons.Rounded.ZoomOut, contentDescription = "ছোট করুন")
                }
                IconButton(
                    onClick = { zoomScale = 1.0f },
                    modifier = Modifier.testTag("excel_zoom_reset")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "১০০% রিসেট")
                }
                IconButton(
                    onClick = { zoomScale = (zoomScale + 0.15f).coerceAtLeast(0.65f).coerceAtMost(1.8f) },
                    modifier = Modifier.testTag("excel_zoom_in")
                ) {
                    Icon(Icons.Rounded.ZoomIn, contentDescription = "বড় করুন")
                }
            }
        }

        // Scaled column widths (generous widths so totals never collide)
        val wDate = (70 * zoomScale).dp
        val wRate = (60 * zoomScale).dp
        val wCases = (58 * zoomScale).dp
        val wTotal = (86 * zoomScale).dp
        val wCash = (76 * zoomScale).dp
        val wDue = (82 * zoomScale).dp
        val wDeposit = (76 * zoomScale).dp
        val wRunning = (84 * zoomScale).dp
        val tableTotalWidth = wDate + wRate + wCases + wTotal + wCash + wDue + wDeposit + wRunning
        val fontSizeBody = (10.5f * zoomScale).coerceIn(8.5f, 16f).sp
        val fontSizeHeader = (11f * zoomScale).coerceIn(8.5f, 16f).sp

        // Scrollable Excel Spreadsheet Container
        Surface(
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(horizontalScroll)
        ) {
            Column(modifier = Modifier.width(tableTotalWidth)) {
                // Bright Yellow Header Block (#FFFF00)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ExcelYellow)
                        .border(1.dp, ExcelBorderBlack)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = businessName,
                            color = Color.Black,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (18f * zoomScale).coerceIn(13f, 26f).sp,
                            textAlign = TextAlign.Center
                        )
                        if (businessAddress.isNotBlank()) {
                            Text(
                                text = businessAddress,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = (10.5f * zoomScale).coerceIn(8.5f, 15f).sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.8.dp, ExcelBorderBlack)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.55f)
                                .border(0.5.dp, ExcelBorderBlack)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "দোকান নাম: $headerShopName",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = fontSizeBody,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(0.45f)
                                .border(0.5.dp, ExcelBorderBlack)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "মোবাইল নং: ${headerPhone.ifBlank { "-" }}",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = fontSizeBody,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.8.dp, ExcelBorderBlack)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ঠিকানা: ${headerAddress.ifBlank { "-" }}",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = fontSizeBody,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 8 Colored Column Header Row
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExcelCell("তারিখ", wDate, ExcelColDate, Color.Black, fontSizeHeader, bold = true, height = (34 * zoomScale).dp)
                    ExcelCell("দর", wRate, ExcelColRate, Color.Black, fontSizeHeader, bold = true, height = (34 * zoomScale).dp)
                    ExcelCell("মোট কেস", wCases, ExcelColCases, Color.Black, fontSizeHeader, bold = true, height = (34 * zoomScale).dp)
                    ExcelCell("টোটাল দাম", wTotal, ExcelColTotal, Color.Black, fontSizeHeader, bold = true, height = (34 * zoomScale).dp)
                    ExcelCell("নগদ\nটাকা", wCash, ExcelColCash, Color.Black, fontSizeHeader, bold = true, height = (34 * zoomScale).dp)
                    ExcelCell("বাকি", wDue, ExcelColDue, Color.White, fontSizeHeader, bold = true, height = (34 * zoomScale).dp)
                    ExcelCell("জমা", wDeposit, ExcelColDeposit, Color.Black, fontSizeHeader, bold = true, height = (34 * zoomScale).dp)
                    ExcelCell("মোট বাকি", wRunning, ExcelColRunning, Color.Black, fontSizeHeader, bold = true, height = (34 * zoomScale).dp)
                }

                // Monthly Blocks (Chronological ascending)
                blocks.forEach { block ->
                    Spacer(modifier = Modifier.height((10 * zoomScale).dp))
                    Text(
                        text = block.monthTitleBn,
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = (14f * zoomScale).coerceIn(11f, 20f).sp,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )

                    val rowH = (24 * zoomScale).dp
                    // Opening Carry-Forward Due Row
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ExcelCell("", wDate, Color.White, Color.Black, fontSizeBody, height = rowH)
                        val mergedW = wRate + wCases + wTotal + wCash + wDue + wDeposit
                        ExcelCell("আগের মাসের বাকি", mergedW, Color.White, Color.Black, fontSizeBody, bold = true, height = rowH)
                        ExcelCell(
                            MonthlyExcelReportBuilder.formatMoney(block.openingDue),
                            wRunning,
                            Color.White,
                            ExcelRedText,
                            fontSizeBody,
                            bold = true,
                            height = rowH
                        )
                    }

                    if (block.rows.isEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            ExcelCell(
                                "এই মাসে কোনো অর্ডার বা জমা নেই",
                                tableTotalWidth,
                                Color(0xFFF8FAFC),
                                Color(0xFF64748B),
                                fontSizeBody,
                                height = (30 * zoomScale).dp
                            )
                        }
                    } else {
                        block.rows.forEach { row ->
                            if (row.isCollection) {
                                // Entire row bright green (#00EE00) except running total due cell (white bg, red text)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectTransaction(row.originalTx) }
                                ) {
                                    ExcelCell(row.dateFormatted, wDate, ExcelColDeposit, Color.Black, fontSizeBody, bold = true, height = rowH)
                                    ExcelCell("জমা", wRate, ExcelColDeposit, Color.Black, fontSizeBody, bold = true, height = rowH)
                                    ExcelCell("", wCases, ExcelColDeposit, Color.Black, fontSizeBody, height = rowH)
                                    ExcelCell("", wTotal, ExcelColDeposit, Color.Black, fontSizeBody, height = rowH)
                                    ExcelCell("", wCash, ExcelColDeposit, Color.Black, fontSizeBody, height = rowH)
                                    ExcelCell("", wDue, ExcelColDeposit, Color.Black, fontSizeBody, height = rowH)
                                    ExcelCell(
                                        MonthlyExcelReportBuilder.formatMoney(row.deposit),
                                        wDeposit,
                                        ExcelColDeposit,
                                        Color.Black,
                                        fontSizeBody,
                                        bold = true,
                                        height = rowH
                                    )
                                    ExcelCell(
                                        MonthlyExcelReportBuilder.formatMoney(row.runningTotalDue),
                                        wRunning,
                                        Color.White,
                                        ExcelRedText,
                                        fontSizeBody,
                                        bold = true,
                                        height = rowH
                                    )
                                }
                            } else {
                                // Order/Sale Row (White bg, red due & running total)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectTransaction(row.originalTx) }
                                ) {
                                    ExcelCell(row.dateFormatted, wDate, Color.White, Color.Black, fontSizeBody, bold = true, height = rowH)
                                    ExcelCell(MonthlyExcelReportBuilder.formatDouble(row.rate), wRate, Color.White, Color.Black, fontSizeBody, bold = true, height = rowH)
                                    ExcelCell(row.casesDisplay, wCases, Color.White, Color.Black, fontSizeBody, bold = true, height = rowH)
                                    ExcelCell(MonthlyExcelReportBuilder.formatMoney(row.totalPrice), wTotal, Color.White, Color.Black, fontSizeBody, bold = true, height = rowH)
                                    ExcelCell(MonthlyExcelReportBuilder.formatMoney(row.cashPaid), wCash, Color.White, Color.Black, fontSizeBody, bold = true, height = rowH)
                                    ExcelCell(MonthlyExcelReportBuilder.formatMoney(row.due), wDue, Color.White, ExcelRedText, fontSizeBody, bold = true, height = rowH)
                                    ExcelCell("", wDeposit, Color.White, Color.Black, fontSizeBody, height = rowH)
                                    ExcelCell(MonthlyExcelReportBuilder.formatMoney(row.runningTotalDue), wRunning, Color.White, ExcelRedText, fontSizeBody, bold = true, height = rowH)
                                }
                            }
                        }
                    }

                    // Monthly Total Row (Sage Green #B6D7A8)
                    val totalH = (38 * zoomScale).dp
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ExcelCell("মাসের মোট", wDate + wRate, ExcelSageTotal, Color.Black, fontSizeBody, bold = true, height = totalH)
                        ExcelCell(MonthlyExcelReportBuilder.formatCases(block.totalCases), wCases, ExcelSageTotal, Color.Black, fontSizeBody, bold = true, height = totalH)
                        ExcelCell(MonthlyExcelReportBuilder.formatMoney(block.totalPrice), wTotal, ExcelSageTotal, Color.Black, fontSizeBody, bold = true, height = totalH)
                        ExcelCell(MonthlyExcelReportBuilder.formatMoney(block.totalCashPaid), wCash, ExcelSageTotal, Color.Black, fontSizeBody, bold = true, height = totalH)
                        ExcelCell(MonthlyExcelReportBuilder.formatMoney(block.totalNewDue), wDue, ExcelSageTotal, ExcelRedText, fontSizeBody, bold = true, height = totalH)
                        ExcelCell(MonthlyExcelReportBuilder.formatMoney(block.totalDeposit), wDeposit, ExcelSageTotal, Color.Black, fontSizeBody, bold = true, height = totalH)
                        ExcelCell(MonthlyExcelReportBuilder.formatMoney(block.closingDue), wRunning, ExcelSageTotal, ExcelRedText, fontSizeBody, bold = true, height = totalH)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun ExcelCell(
    text: String,
    width: Dp,
    background: Color,
    textColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    bold: Boolean = false,
    height: Dp = 24.dp
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(background)
            .border(0.6.dp, ExcelBorderBlack)
            .padding(horizontal = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = fontSize,
            lineHeight = fontSize * 1.15f,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
