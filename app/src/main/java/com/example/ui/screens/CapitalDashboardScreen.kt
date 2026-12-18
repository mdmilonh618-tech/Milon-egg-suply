package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CapitalRepository
import com.example.model.BengaliFormatters
import com.example.model.CapitalAuditLog
import com.example.model.CapitalDirection
import com.example.model.CapitalEntry
import com.example.model.CapitalEntryType
import com.example.model.CapitalSummaryMetrics
import com.example.model.FarmStockPurchase
import com.example.model.SupplierProfile
import com.example.ui.theme.EggAmber
import com.example.ui.theme.EggAmberSoft
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldBright
import com.example.ui.theme.EggEmeraldRich
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark
import com.example.ui.theme.EggRoyalBlueSoft
import com.example.ui.theme.EggSlateDark
import com.example.ui.theme.EggTeal
import com.example.util.CapitalPdfExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class CapitalSubTab(val bnLabel: String) {
    ALL_ENTRIES("সব হিসাব"),
    EXPENSES("খরচের তালিকা"),
    REPORT("রিপোর্ট ও PDF"),
    HISTORY("পরিবর্তন ইতিহাস")
}

@Composable
fun CapitalDashboardScreen(
    businessName: String,
    summary: CapitalSummaryMetrics,
    entries: List<CapitalEntry>,
    auditLogs: List<CapitalAuditLog>,
    suppliers: List<SupplierProfile>,
    purchases: List<FarmStockPurchase> = emptyList(),
    onBack: () -> Unit,
    onAddCapital: (isInitial: Boolean, amount: Long, dateKey: String, source: String, note: String, method: String) -> Unit,
    onAddCapitalExpense: (amount: Long, dateKey: String, reason: String, note: String, method: String) -> Unit,
    onEditCapitalEntry: (entryId: Long, newAmount: Long, newReason: String, newNote: String, newMethod: String, newDate: String) -> Unit,
    onDeleteCapitalEntry: (entryId: Long) -> Unit,
    onCreateFarmStockPurchase: (
        supplierName: String,
        phone: String,
        chalanNumber: String,
        cases: Long,
        loose: Long,
        pricePerEggPoisha: Long,
        paidNow: Long,
        paymentMethod: String,
        dateKey: String,
        note: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onOpenFarmLedger: () -> Unit,
    onOpenCashbook: () -> Unit,
    onSyncPending: () -> Unit,
    onSyncCatalogEgg: (
        name: String,
        eggSize: String,
        eggQuality: String,
        imagePath: String,
        addedPieces: Long,
        purchasePerCase: Long,
        wholesalePerCase: Long
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSubTab by remember { mutableStateOf(CapitalSubTab.ALL_ENTRIES) }
    var dateFilter by remember { mutableStateOf("") }

    var showAddCapitalDialog by remember { mutableStateOf(false) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showFarmStockDialog by remember { mutableStateOf(false) }
    var inspectedEntry by remember { mutableStateOf<CapitalEntry?>(null) }
    var editingEntry by remember { mutableStateOf<CapitalEntry?>(null) }
    var deletingEntry by remember { mutableStateOf<CapitalEntry?>(null) }

    // Report state
    var reportStartDate by remember { mutableStateOf(BengaliFormatters.currentMonthKey() + "-01") }
    var reportEndDate by remember { mutableStateOf(BengaliFormatters.todayDateKey()) }

    val filteredEntries = remember(entries, dateFilter, selectedSubTab) {
        val base = when (selectedSubTab) {
            CapitalSubTab.EXPENSES -> entries.filter { it.direction == CapitalDirection.OUT }
            else -> entries
        }
        val q = dateFilter.trim()
        if (q.isEmpty()) base else base.filter { it.dateKey.contains(q) }
    }

    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // 1. Royal Blue Header + Remaining Capital Hero
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(Brush.verticalGradient(colors = listOf(EggRoyalBlue, EggRoyalBlueDark)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("capital_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "ফিরে যান",
                                        tint = EggSlateDark
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "ব্যবসার মূলধন",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = businessName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenCashbook,
                            shape = RoundedCornerShape(99.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "নগদ ক্যাশবুক",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Hero Remaining Capital Panel
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "বর্তমানে অবশিষ্ট মূলধন",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = BengaliFormatters.formatTaka(summary.remainingCapital),
                                style = MaterialTheme.typography.displayLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "খামারির মোট পাওনা: ${BengaliFormatters.formatTaka(summary.totalSupplierDue)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                                Text(
                                    text = "মোট খরচ: ${BengaliFormatters.formatTaka(summary.totalCapitalSpent)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. 4 Breakdown Cards + Primary Action Buttons
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CapitalMetricBox(
                        label = "প্রাথমিক মূলধন",
                        value = BengaliFormatters.formatTaka(summary.totalInitialCapital),
                        valueColor = EggRoyalBlue,
                        modifier = Modifier.weight(1f)
                    )
                    CapitalMetricBox(
                        label = "পরবর্তীতে যোগ",
                        value = BengaliFormatters.formatTaka(summary.totalAddedCapital),
                        valueColor = EggEmerald,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CapitalMetricBox(
                        label = "খামারিদের পরিশোধ",
                        value = BengaliFormatters.formatTaka(summary.totalFarmPayments),
                        valueColor = EggAmber,
                        modifier = Modifier.weight(1f)
                    )
                    CapitalMetricBox(
                        label = "অন্যান্য খরচ",
                        value = BengaliFormatters.formatTaka(summary.totalOtherCapitalExpenses),
                        valueColor = EggRed,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Primary Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showAddCapitalDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EggEmerald),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("add_capital_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("মূলধন যোগ করুন", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = { showFarmStockDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EggRoyalBlue),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("capital_farm_stock_button")
                    ) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("খামারি ডিম স্টক", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                // Secondary Module Links
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = { showAddExpenseDialog = true }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, tint = EggRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("অন্যান্য খরচ")
                    }
                    OutlinedButton(onClick = onOpenFarmLedger, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = EggAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("খামারি লেজার")
                    }
                    OutlinedButton(onClick = onOpenCashbook, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = EggTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ক্যাশবুক")
                    }
                }

                // Sub-tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CapitalSubTab.entries.forEach { tab ->
                        FilterChip(
                            selected = selectedSubTab == tab,
                            onClick = { selectedSubTab = tab },
                            label = { Text(tab.bnLabel) }
                        )
                    }
                }
            }
        }

        // 3. Sub-tab Content
        when (selectedSubTab) {
            CapitalSubTab.ALL_ENTRIES, CapitalSubTab.EXPENSES -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = dateFilter,
                            onValueChange = { dateFilter = it },
                            label = { Text("তারিখ ফিল্টার (যেমন ${BengaliFormatters.todayDateKey()})") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        if (dateFilter.isNotEmpty()) {
                            TextButton(onClick = { dateFilter = "" }) { Text("সব") }
                        }
                    }
                }

                if (filteredEntries.isEmpty()) {
                    item {
                        EmptyCapitalHintCard(
                            icon = Icons.Rounded.AccountBalance,
                            title = if (selectedSubTab == CapitalSubTab.EXPENSES) {
                                "এখনো মূলধন থেকে কোনো খরচ হয়নি"
                            } else {
                                "মূলধন খাতা এখনো খালি"
                            },
                            subtitle = "শুরুতে 'মূলধন যোগ করুন' বাটনে প্রাথমিক মূলধন বা নতুন টাকা যোগ করুন।"
                        )
                    }
                } else {
                    items(filteredEntries, key = { it.id }) { entry ->
                        CapitalEntryRowCard(
                            entry = entry,
                            onClick = { inspectedEntry = entry },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            CapitalSubTab.REPORT -> {
                item {
                    val report = remember(entries, reportStartDate, reportEndDate) {
                        CapitalRepository.computePeriodReport(entries, reportStartDate, reportEndDate)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Presets: আজকের, এই মাস, সব
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = reportStartDate == BengaliFormatters.todayDateKey() &&
                                    reportEndDate == BengaliFormatters.todayDateKey(),
                                onClick = {
                                    val today = BengaliFormatters.todayDateKey()
                                    reportStartDate = today
                                    reportEndDate = today
                                },
                                label = { Text("আজকের রিপোর্ট") }
                            )
                            FilterChip(
                                selected = reportStartDate == BengaliFormatters.currentMonthKey() + "-01",
                                onClick = {
                                    reportStartDate = BengaliFormatters.currentMonthKey() + "-01"
                                    reportEndDate = BengaliFormatters.todayDateKey()
                                },
                                label = { Text("মাসিক রিপোর্ট") }
                            )
                            FilterChip(
                                selected = reportStartDate.isBlank() && reportEndDate.isBlank(),
                                onClick = {
                                    reportStartDate = ""
                                    reportEndDate = ""
                                },
                                label = { Text("সর্বমোট") }
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = reportStartDate,
                                onValueChange = { reportStartDate = it },
                                label = { Text("শুরুর তারিখ (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = reportEndDate,
                                onValueChange = { reportEndDate = it },
                                label = { Text("শেষ তারিখ (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "মূলধনের সারসংক্ষেপ রিপোর্ট",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                ReportRow("শুরুতে মূলধন ছিল", BengaliFormatters.formatTaka(report.openingCapital))
                                ReportRow("মোট যোগ হয়েছে", BengaliFormatters.formatTaka(report.periodAdded), EggEmerald)
                                ReportRow("খামারিদের ডিম ক্রয় পরিশোধ", BengaliFormatters.formatTaka(report.periodFarmPayments), EggAmber)
                                ReportRow("অন্যান্য অনুমোদিত খরচ", BengaliFormatters.formatTaka(report.periodOtherExpenses), EggRed)
                                ReportRow("মোট খরচ হয়েছে", BengaliFormatters.formatTaka(report.periodTotalSpent), EggRed)
                                HorizontalDivider()
                                ReportRow(
                                    "বর্তমানে অবশিষ্ট আছে",
                                    BengaliFormatters.formatTaka(report.closingCapital),
                                    EggRoyalBlue,
                                    bold = true
                                )
                            }
                        }

                        Button(
                            onClick = {
                                CapitalPdfExporter.printOrSaveCapitalReportPdf(context, businessName, report)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EggEmeraldRich),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("export_capital_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("প্রিন্ট / PDF সেভ করুন", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            CapitalSubTab.HISTORY -> {
                if (auditLogs.isEmpty()) {
                    item {
                        EmptyCapitalHintCard(
                            icon = Icons.Rounded.History,
                            title = "পরিবর্তনের কোনো ইতিহাস নেই",
                            subtitle = "মূলধন যোগ, এডিট বা বাতিল করলে সম্পূর্ণ ইতিহাস এখানে সংরক্ষিত থাকবে।"
                        )
                    }
                } else {
                    items(auditLogs, key = { it.id }) { log ->
                        val timeText = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
                            .format(Date(log.timestampMillis))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = when (log.actionType) {
                                            "CREATE" -> "নতুন এন্ট্রি"
                                            "EDIT" -> "সংশোধন (Edit)"
                                            "DELETE" -> "বাতিল (Delete)"
                                            else -> log.actionType
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = when (log.actionType) {
                                            "EDIT" -> EggRoyalBlue
                                            "DELETE" -> EggRed
                                            else -> EggEmerald
                                        }
                                    )
                                    Text(
                                        text = timeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = log.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCapitalDialog) {
        AddOrEditCapitalDialog(
            existing = null,
            isExpenseMode = false,
            onSaveNew = { isInitial, amount, dateKey, source, note, method ->
                onAddCapital(isInitial, amount, dateKey, source, note, method)
            },
            onSaveEdit = { _, _, _, _, _, _ -> },
            onDismiss = { showAddCapitalDialog = false }
        )
    }

    if (showAddExpenseDialog) {
        AddOrEditCapitalDialog(
            existing = null,
            isExpenseMode = true,
            onSaveNew = { _, amount, dateKey, reason, note, method ->
                onAddCapitalExpense(amount, dateKey, reason, note, method)
            },
            onSaveEdit = { _, _, _, _, _, _ -> },
            onDismiss = { showAddExpenseDialog = false }
        )
    }

    if (showFarmStockDialog) {
        FarmStockPurchaseDialog(
            suppliers = suppliers,
            purchases = purchases,
            remainingCapital = summary.remainingCapital,
            onSave = { _, _, _, _, _, _, _, _, _, _ -> },
            onSaveWithCallback = onCreateFarmStockPurchase,
            onSyncCatalogEgg = onSyncCatalogEgg,
            onOpenCapital = { showFarmStockDialog = false },
            onDismiss = { showFarmStockDialog = false }
        )
    }

    inspectedEntry?.let { entry ->
        CapitalEntryDetailDialog(
            entry = entry,
            onEditClick = {
                inspectedEntry = null
                editingEntry = entry
            },
            onDeleteClick = {
                inspectedEntry = null
                deletingEntry = entry
            },
            onDismiss = { inspectedEntry = null }
        )
    }

    editingEntry?.let { entry ->
        AddOrEditCapitalDialog(
            existing = entry,
            isExpenseMode = entry.entryType == CapitalEntryType.OTHER_EXPENSE,
            onSaveNew = { _, _, _, _, _, _ -> },
            onSaveEdit = { id, amt, reason, note, method, date ->
                onEditCapitalEntry(id, amt, reason, note, method, date)
            },
            onDismiss = { editingEntry = null }
        )
    }

    deletingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { deletingEntry = null },
            title = { Text("এন্ট্রি বাতিল করবেন?") },
            text = {
                Text(
                    "${entry.sourceOrReason} (${BengaliFormatters.formatTaka(entry.amount)}) বাতিল করলে মূলধন ও খামারি পাওনা স্বয়ংক্রিয়ভাবে পুনরায় হিসাব হবে।"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCapitalEntry(entry.id)
                        deletingEntry = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EggRed)
                ) {
                    Text("বাতিল করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingEntry = null }) { Text("না") }
            }
        )
    }
}

@Composable
private fun CapitalEntryRowCard(
    entry: CapitalEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeText = remember(entry.timestampMillis) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(entry.timestampMillis))
    }
    val isIn = entry.direction == CapitalDirection.IN
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isIn) EggEmeraldSoft else EggRedSoft
                    ) {
                        Text(
                            text = entry.entryType.bnLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isIn) EggEmeraldRich else EggRed,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (entry.chalanNumber.isNotBlank()) {
                        Text(
                            text = "চালান ${entry.chalanNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EggRoyalBlue
                        )
                    }
                }
                Text(
                    text = if (entry.supplierName.isNotBlank()) {
                        "${entry.supplierName} — ${entry.sourceOrReason}"
                    } else entry.sourceOrReason,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.dateKey} ($timeText) • ${entry.paymentMethod} • রেফ: ${entry.referenceCode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${if (isIn) "+" else "-"}${BengaliFormatters.formatTaka(entry.amount, withUnit = false)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isIn) EggEmerald else EggRed
            )
        }
    }
}

@Composable
private fun CapitalEntryDetailDialog(
    entry: CapitalEntry,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val timeText = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(entry.timestampMillis))
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("মূলধন লেনদেনের বিস্তারিত") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailLine("তারিখ ও সময়", "${entry.dateKey} ($timeText)")
                DetailLine("ধরন", entry.entryType.bnLabel)
                if (entry.supplierName.isNotBlank()) {
                    DetailLine("খামারি / সরবরাহকারী", entry.supplierName)
                }
                if (entry.chalanNumber.isNotBlank()) {
                    DetailLine("চালান নম্বর", entry.chalanNumber)
                }
                DetailLine(
                    if (entry.direction == CapitalDirection.IN) "যোগকৃত টাকা" else "কাটা হয়েছে",
                    BengaliFormatters.formatTaka(entry.amount)
                )
                DetailLine("কারণ / উৎস", entry.sourceOrReason)
                DetailLine("পেমেন্টের ধরন", entry.paymentMethod)
                DetailLine("রেফারেন্স", entry.referenceCode)
                if (entry.note.isNotBlank()) {
                    DetailLine("নোট", entry.note)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onDeleteClick,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EggRed)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("বাতিল")
                }
                Button(onClick = onEditClick) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("এডিট")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বন্ধ") }
        }
    )
}

@Composable
private fun AddOrEditCapitalDialog(
    existing: CapitalEntry?,
    isExpenseMode: Boolean,
    onSaveNew: (isInitial: Boolean, amount: Long, dateKey: String, source: String, note: String, method: String) -> Unit,
    onSaveEdit: (entryId: Long, amount: Long, reason: String, note: String, method: String, dateKey: String) -> Unit,
    onDismiss: () -> Unit
) {
    var isInitial by remember(existing) {
        mutableStateOf(existing?.entryType == CapitalEntryType.INITIAL)
    }
    var amountInput by remember(existing) { mutableStateOf(existing?.amount?.toString() ?: "") }
    var dateInput by remember(existing) { mutableStateOf(existing?.dateKey ?: BengaliFormatters.todayDateKey()) }
    var sourceInput by remember(existing, isExpenseMode) {
        mutableStateOf(
            existing?.sourceOrReason ?: if (isExpenseMode) "অন্যান্য ব্যবসায়িক খরচ" else "নগদ মূলধন যোগ"
        )
    }
    var noteInput by remember(existing) { mutableStateOf(existing?.note ?: "") }
    var method by remember(existing) { mutableStateOf(existing?.paymentMethod ?: "নগদ") }

    val dialogTitle = when {
        existing != null -> "এন্ট্রি সংশোধন (Edit)"
        isExpenseMode -> "অন্যান্য মূলধন খরচ যোগ"
        else -> "মূলধন যোগ করুন"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (existing == null && !isExpenseMode) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isInitial, onCheckedChange = { isInitial = it })
                        Text("এটি প্রাথমিক মূলধন (Initial Capital)")
                    }
                }
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter(Char::isDigit) },
                    label = { Text("টাকার পরিমাণ (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateInput,
                    onValueChange = { dateInput = it },
                    label = { Text("তারিখ (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sourceInput,
                    onValueChange = { sourceInput = it },
                    label = { Text(if (isExpenseMode) "খরচের কারণ / বিবরণ" else "টাকার উৎস বা বিবরণ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("নগদ", "বিকাশ", "ব্যাংক").forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { method = m },
                            label = { Text(m) }
                        )
                    }
                }
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("নোট (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountInput.toLongOrNull() ?: 0L
                    if (amt > 0L) {
                        if (existing != null) {
                            onSaveEdit(existing.id, amt, sourceInput, noteInput, method, dateInput)
                        } else {
                            onSaveNew(isInitial, amt, dateInput, sourceInput, noteInput, method)
                        }
                        onDismiss()
                    }
                }
            ) { Text("সংরক্ষণ করুন") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun CapitalMetricBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReportRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EmptyCapitalHintCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = EggRoyalBlue, modifier = Modifier.size(36.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
