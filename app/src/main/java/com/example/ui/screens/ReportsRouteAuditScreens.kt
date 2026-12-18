package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.dp
import com.example.model.AccountAuditReport
import com.example.model.ActivityCategory
import com.example.model.ActivityLogRecord
import com.example.model.BengaliFormatters
import com.example.model.BrokenEggRecord
import com.example.model.EggSupplyUser
import com.example.model.EggTransaction
import com.example.model.HouseholdSaleRecord
import com.example.model.RoutePlanWithShops
import com.example.model.ShopRecord
import com.example.model.SupplierProfile
import com.example.model.TxType
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditTransactionDialog
import com.example.ui.theme.EggAmber
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggPurple
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark
import com.example.ui.theme.EggTeal
import com.example.util.CashMemoAndReportExporter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun RoutePlannerScreen(
    shops: List<ShopRecord>,
    routePlans: List<RoutePlanWithShops>,
    onBack: () -> Unit,
    onCreatePlan: (String, String, String, List<ShopRecord>) -> Unit,
    onToggleVisited: (Long) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onLogCall: (ShopRecord) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var deletingPlan by remember { mutableStateOf<RoutePlanWithShops?>(null) }

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(Brush.verticalGradient(listOf(EggTeal, Color(0xFF0F766E))))
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান", tint = Color.White)
                            }
                            Column {
                                Text("দৈনিক রুট প্ল্যানার", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("${BengaliFormatters.formatNumber(routePlans.size.toLong())}টি রুট প্ল্যান", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.88f))
                            }
                        }
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = EggTeal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("create_route_plan_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("নতুন রুট")
                        }
                    }
                }
            }

            if (routePlans.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Map, contentDescription = null, tint = EggTeal, modifier = Modifier.size(36.dp))
                            Text("কোনো রুট প্ল্যান তৈরি করা হয়নি", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Button(onClick = { showCreateDialog = true }) { Text("রুট প্ল্যান তৈরি করুন") }
                        }
                    }
                }
            } else {
                items(routePlans, key = { it.id }) { plan ->
                    val total = plan.shops.size
                    val progress = if (total > 0) plan.visitedCount.toFloat() / total.toFloat() else 0f
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(plan.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${plan.area} • ${plan.dateKey} (${plan.visitedCount}/$total ভিজিট)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { deletingPlan = plan }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "রুট মুছুন", tint = EggRed)
                                }
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = EggEmerald
                            )
                            plan.shops.forEach { rShop ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Checkbox(checked = rShop.visited, onCheckedChange = { onToggleVisited(rShop.id) })
                                        Column {
                                            Text(rShop.shopName, style = MaterialTheme.typography.bodyMedium, fontWeight = if (rShop.visited) FontWeight.Normal else FontWeight.SemiBold)
                                            if (rShop.areaName.isNotBlank()) {
                                                Text(rShop.areaName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                    if (rShop.phone.isNotBlank()) {
                                        IconButton(onClick = {
                                            val matched = shops.firstOrNull { it.id == rShop.shopId.toString() }
                                            if (matched != null) onLogCall(matched)
                                            CashMemoAndReportExporter.dialPhone(context, rShop.phone)
                                        }) {
                                            Icon(Icons.Rounded.Phone, contentDescription = "কল", tint = EggRoyalBlue)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateRoutePlanDialog(
            shops = shops,
            onConfirm = { name, area, dateKey, selected ->
                onCreatePlan(name, area, dateKey, selected)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    deletingPlan?.let { plan ->
        ConfirmDeleteDialog(
            title = "রুট প্ল্যান মুছে ফেলবেন?",
            message = "\"${plan.name}\" রুট প্ল্যানটি স্থায়ীভাবে মুছে যাবে।",
            onConfirm = { onDeletePlan(plan.id) },
            onDismiss = { deletingPlan = null }
        )
    }
}

@Composable
fun ReportsAndAuditScreen(
    businessName: String,
    businessAddress: String = "",
    businessPhone: String = "",
    user: EggSupplyUser?,
    shops: List<ShopRecord>,
    suppliers: List<SupplierProfile>,
    transactions: List<EggTransaction>,
    brokenEggs: List<BrokenEggRecord>,
    householdSales: List<HouseholdSaleRecord>,
    activityLogs: List<ActivityLogRecord>,
    auditReport: AccountAuditReport,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onAddLog: (ActivityCategory, String, String) -> Unit,
    onDeleteLog: (Long) -> Unit,
    onExportExcelCsv: (fileName: String, csvContent: String) -> Unit = { _, _ -> },
    onRefresh: () -> Unit = {},
    onEditTransaction: (Long, String, Long, Long, Long, Long, String, String) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onDeleteTransaction: (Long) -> Unit = {}
) {
    BackHandler { onBack() }

    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var monthOffset by remember { mutableIntStateOf(0) }
    val cal = remember(monthOffset) {
        Calendar.getInstance().apply { add(Calendar.MONTH, monthOffset) }
    }
    val monthKey = remember(monthOffset) { SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time) }
    val monthTitle = remember(monthOffset) { SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<EggTransaction?>(null) }
    var deletingLog by remember { mutableStateOf<ActivityLogRecord?>(null) }

    val monthTxs = remember(transactions, monthKey) { transactions.filter { it.monthKey == monthKey } }
    val monthSales = monthTxs.filter { TxType.fromRaw(it.txType) == TxType.ORDER }.sumOf { it.totalAmount }
    val monthCases = monthTxs.filter { TxType.fromRaw(it.txType) == TxType.ORDER }.sumOf { it.casesCount }
    val monthCollection = monthTxs.filter {
        val t = TxType.fromRaw(it.txType)
        t == TxType.ORDER || t == TxType.COLLECTION
    }.sumOf { it.paidAmount }
    val monthDue = monthTxs.filter { TxType.fromRaw(it.txType) == TxType.ORDER }.sumOf { it.dueAmount }
    val monthExpenses = monthTxs.filter { TxType.fromRaw(it.txType) == TxType.EXPENSE }.sumOf { it.totalAmount }
    val monthBrokenNet = brokenEggs.filter { it.dateKey.startsWith(monthKey) }.sumOf { it.netLoss }
    val monthHouseholdProfit = householdSales.filter { it.dateKey.startsWith(monthKey) }.sumOf { it.profitAmount }
    val monthNetProfit = monthTxs.sumOf { it.profitAmount } + monthHouseholdProfit

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(Brush.verticalGradient(listOf(EggRoyalBlue, EggRoyalBlueDark)))
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান", tint = Color.White)
                            }
                            Column {
                                Text("রিপোর্ট, অডিট ও ইতিহাস", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(monthTitle, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.88f))
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("মাসিক রিপোর্ট", "দৈনিক ইতিহাস", "হিসাব অডিট", "পারফরম্যান্স ও লগ").forEachIndexed { idx, label ->
                                FilterChip(selected = activeTab == idx, onClick = { activeTab = idx }, label = { Text(label) })
                            }
                        }
                    }
                }
            }

            if (activeTab == 1) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { monthOffset-- }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "পূর্বের মাস")
                        }
                        Text(monthTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { monthOffset++ }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "পরের মাস")
                        }
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    item {
                        ExcelMonthlyReportView(
                            businessName = businessName,
                            businessAddress = businessAddress,
                            businessPhone = businessPhone,
                            shops = shops,
                            transactions = transactions,
                            onExportExcelCsv = onExportExcelCsv,
                            onRefresh = onRefresh,
                            onSelectTransaction = { tx -> editingTx = tx }
                        )
                    }
                }

                1 -> {
                    val dailyGroups = monthTxs.groupBy { it.dateKey }.toList().sortedByDescending { it.first }
                    if (dailyGroups.isEmpty()) {
                        item { Text("এই মাসে কোনো লেনদেন নেই", modifier = Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    } else {
                        items(dailyGroups, key = { it.first }) { (date, list) ->
                            val sales = list.filter { TxType.fromRaw(it.txType) == TxType.ORDER }.sumOf { it.totalAmount }
                            val col = list.filter {
                                val t = TxType.fromRaw(it.txType)
                                t == TxType.ORDER || t == TxType.COLLECTION
                            }.sumOf { it.paidAmount }
                            val profit = list.sumOf { it.profitAmount }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(date, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${BengaliFormatters.formatNumber(list.size.toLong())}টি লেনদেন", style = MaterialTheme.typography.labelMedium)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("বিক্রি: ${BengaliFormatters.formatTaka(sales, false)}", color = EggRoyalBlue)
                                        Text("আদায়: ${BengaliFormatters.formatTaka(col, false)}", color = EggEmerald)
                                        Text("লাভ: ${BengaliFormatters.formatTaka(profit, false)}", color = if (profit >= 0L) EggPurple else EggRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = if (auditReport.allHealthy) EggEmeraldSoft else EggRedSoft)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(
                                    imageVector = if (auditReport.allHealthy) Icons.Rounded.Verified else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (auditReport.allHealthy) EggEmerald else EggRed,
                                    modifier = Modifier.size(32.dp)
                                )
                                Column {
                                    Text(
                                        text = if (auditReport.allHealthy) "সব হিসাব ১০০% নির্ভুল আছে" else "${auditReport.issueCount}টি অসঙ্গতি পাওয়া গেছে",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (auditReport.allHealthy) EggEmerald else EggRed
                                    )
                                    Text("স্বয়ংক্রিয় স্টক, বকেয়া, খামারি ও মূলধন অডিট সম্পন্ন", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    items(auditReport.findings, key = { it.title }) { f ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, if (f.isHealthy) EggEmerald.copy(alpha = 0.3f) else EggRed.copy(alpha = 0.5f))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(
                                    imageVector = if (f.isHealthy) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (f.isHealthy) EggEmerald else EggRed
                                )
                                Column {
                                    Text(f.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(f.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                else -> {
                    item {
                        val activeDays = monthTxs.map { it.dateKey }.distinct().size.coerceAtLeast(1)
                        val avgDailySales = monthSales / activeDays
                        val colRatio = if (monthSales > 0L) ((monthCollection * 100L) / monthSales).coerceIn(0L, 100L) else 100L

                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("পারফরম্যান্স ও রেশিও", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    ReportRow("গড় দৈনিক বিক্রি", BengaliFormatters.formatTaka(avgDailySales), EggRoyalBlue)
                                    ReportRow("কালেকশন রেশিও", "${BengaliFormatters.formatNumber(colRatio)}%", EggEmerald)
                                    ReportRow("মাসিক অর্ডার কেস", "${BengaliFormatters.formatNumber(monthCases)} কেস", EggPurple)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("কল ও অ্যাক্টিভিটি লগ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { showAddNoteDialog = true }) { Text("+ নোট / রিমাইন্ডার") }
                            }
                        }
                    }
                    items(activityLogs, key = { it.id }) { log ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(14.dp),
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${log.category.bnLabel} • ${log.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${log.dateKey}${if (log.detail.isNotBlank()) " • ${log.detail}" else ""}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { deletingLog = log }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddNoteDialog) {
        var title by remember { mutableStateOf("") }
        var detail by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(ActivityCategory.REMINDER) }
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            title = { Text("রিমাইন্ডার / নোট যোগ করুন") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ActivityCategory.entries.forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.bnLabel) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("শিরোনাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("বিস্তারিত") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onAddLog(category, title, detail)
                        showAddNoteDialog = false
                    }
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { showAddNoteDialog = false }) { Text("বাতিল") } }
        )
    }

    editingTx?.let { tx ->
        EditTransactionDialog(
            tx = tx,
            onSave = onEditTransaction,
            onDelete = onDeleteTransaction,
            onDismiss = { editingTx = null }
        )
    }

    deletingLog?.let { log ->
        ConfirmDeleteDialog(
            title = "লগ মুছে ফেলবেন?",
            message = "\"${log.title}\" লগ এন্ট্রিটি স্থায়ীভাবে মুছে যাবে।",
            onConfirm = { onDeleteLog(log.id) },
            onDismiss = { deletingLog = null }
        )
    }
}

@Composable
private fun ReportRow(label: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun CreateRoutePlanDialog(
    shops: List<ShopRecord>,
    onConfirm: (String, String, String, List<ShopRecord>) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("আজকের ডেলিভারি রুট") }
    var area by remember { mutableStateOf("মেইন বাজার") }
    var dateKey by remember { mutableStateOf(BengaliFormatters.todayDateKey()) }
    val selectedIds = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন রুট প্ল্যান") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("রুটের নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("এলাকা") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dateKey, onValueChange = { dateKey = it }, label = { Text("তারিখ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (shops.isNotEmpty()) {
                    Text("দোকান নির্বাচন করুন:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    shops.take(6).forEach { s ->
                        val checked = selectedIds.contains(s.id)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (checked) selectedIds.remove(s.id) else selectedIds.add(s.id)
                                }
                            )
                            Text("${s.name} (${s.routeName})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val chosen = shops.filter { selectedIds.contains(it.id) }
                if (name.isNotBlank()) onConfirm(name, area, dateKey, chosen)
            }) { Text("তৈরি করুন") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}
