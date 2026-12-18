package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BengaliFormatters
import com.example.model.CapitalChalanHelper
import com.example.model.CapitalSummaryMetrics
import com.example.model.CashbookItem
import com.example.model.FarmStockPurchase
import com.example.model.ScheduleUrgency
import com.example.model.SupplierPaymentScheduleHelper
import com.example.model.SupplierProfile
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EggPhotoPickerCard
import com.example.ui.theme.EggAmber
import com.example.ui.theme.EggAmberSoft
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldRich
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark
import com.example.ui.theme.EggRoyalBlueSoft
import com.example.ui.theme.EggSlateDark
import com.example.ui.theme.EggTeal

private enum class SupplierLedgerSubTab(val bnLabel: String) {
    SUPPLIERS("খামারি লেজার"),
    CHALANS("চালান ও স্টক")
}

@Composable
fun FarmStockAndSupplierScreen(
    suppliers: List<SupplierProfile>,
    purchases: List<FarmStockPurchase>,
    capitalSummary: CapitalSummaryMetrics,
    startOnLedger: Boolean = false,
    onBack: () -> Unit,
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
    onRecordSupplierPayment: (
        supplierId: Long,
        amount: Long,
        stockPurchaseId: Long?,
        paymentMethod: String,
        dateKey: String,
        note: String
    ) -> Unit,
    onEditFarmPurchase: (
        purchaseId: Long,
        newCases: Long,
        newLoose: Long,
        newPricePerEggPoisha: Long,
        newChalan: String,
        newDateKey: String,
        newNote: String
    ) -> Unit,
    onDeleteFarmPurchase: (Long) -> Unit,
    onDeleteSupplier: (Long) -> Unit = {},
    onOpenCapitalDashboard: () -> Unit,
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
    var subTab by remember(startOnLedger) {
        mutableStateOf(if (startOnLedger) SupplierLedgerSubTab.SUPPLIERS else SupplierLedgerSubTab.CHALANS)
    }
    var showNewStockDialog by remember { mutableStateOf(false) }
    var paymentTargetSupplier by remember { mutableStateOf<SupplierProfile?>(null) }
    var paymentTargetChalanId by remember { mutableStateOf<Long?>(null) }
    var editingPurchase by remember { mutableStateOf<FarmStockPurchase?>(null) }
    var deletingPurchase by remember { mutableStateOf<FarmStockPurchase?>(null) }
    var deletingSupplier by remember { mutableStateOf<SupplierProfile?>(null) }

    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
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
                                modifier = Modifier.size(48.dp)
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
                                    text = "খামারি স্টক ও লেজার",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "অবশিষ্ট মূলধন: ${BengaliFormatters.formatTaka(capitalSummary.remainingCapital)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        Surface(
                            onClick = onOpenCapitalDashboard,
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "মূলধন",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeaderStatMini(
                            label = "মোট খামারি পাওনা",
                            value = BengaliFormatters.formatTaka(capitalSummary.totalSupplierDue),
                            modifier = Modifier.weight(1f)
                        )
                        HeaderStatMini(
                            label = "খামারিদের পরিশোধ",
                            value = BengaliFormatters.formatTaka(capitalSummary.totalFarmPayments),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showNewStockDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EggTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("new_farm_stock_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("খামারির কাছ থেকে ডিম স্টক করুন", style = MaterialTheme.typography.titleMedium)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SupplierLedgerSubTab.entries.forEach { tab ->
                        FilterChip(
                            selected = subTab == tab,
                            onClick = { subTab = tab },
                            label = { Text(tab.bnLabel) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (subTab == SupplierLedgerSubTab.SUPPLIERS) {
            if (suppliers.isEmpty()) {
                item {
                    EmptyLedgerCard(
                        icon = Icons.Rounded.Storefront,
                        title = "এখনো কোনো খামারি যোগ হয়নি",
                        subtitle = "খামারির কাছ থেকে ডিম স্টক করলেই খামারির লেজার ও পাওনা স্বয়ংক্রিয়ভাবে তৈরি হবে।"
                    )
                }
            } else {
                items(suppliers, key = { it.id }) { supplier ->
                    val schedule = remember(supplier, purchases) {
                        SupplierPaymentScheduleHelper.computeScheduleForSupplier(supplier, purchases)
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = supplier.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (supplier.phone.isNotBlank()) {
                                        Text(
                                            text = supplier.phone,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (supplier.dueAmount > 0L) EggRedSoft else EggEmeraldSoft
                                ) {
                                    Text(
                                        text = if (supplier.dueAmount > 0L) {
                                            "পাওনা ${BengaliFormatters.formatTaka(supplier.dueAmount, withUnit = false)}"
                                        } else "পরিশোধিত",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (supplier.dueAmount > 0L) EggRed else EggEmerald,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (schedule != null && supplier.dueAmount > 0L) {
                                val schedBg = when (schedule.urgency) {
                                    ScheduleUrgency.OVERDUE, ScheduleUrgency.DUE_TODAY -> EggRedSoft
                                    ScheduleUrgency.UPCOMING -> EggAmberSoft
                                    ScheduleUrgency.PAID -> EggEmeraldSoft
                                }
                                val schedTint = when (schedule.urgency) {
                                    ScheduleUrgency.OVERDUE, ScheduleUrgency.DUE_TODAY -> EggRed
                                    ScheduleUrgency.UPCOMING -> EggAmber
                                    ScheduleUrgency.PAID -> EggEmerald
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = schedBg
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = schedTint,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "৪ দিনের শিডিউল: ${schedule.dueDateKey}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = schedTint
                                            )
                                        }
                                        Text(
                                            text = schedule.statusLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = schedTint
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "মোট ক্রয়: ${BengaliFormatters.formatTaka(supplier.totalPurchasedAmount)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "পরিশোধ: ${BengaliFormatters.formatTaka(supplier.totalPaidAmount)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EggEmeraldRich,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (supplier.dueAmount > 0L) {
                                    Button(
                                        onClick = {
                                            paymentTargetSupplier = supplier
                                            paymentTargetChalanId = null
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EggRoyalBlue),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("বকেয়া পরিশোধ")
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                                IconButton(onClick = { deletingSupplier = supplier }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "খামারি মুছুন", tint = EggRed)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (purchases.isEmpty()) {
                item {
                    EmptyLedgerCard(
                        icon = Icons.Rounded.Inventory2,
                        title = "এখনো কোনো খামারি চালান নেই",
                        subtitle = "উপরের বাটনে ক্লিক করে প্রথম ডিমের স্টক ও চালান যোগ করুন।"
                    )
                }
            } else {
                items(purchases, key = { it.id }) { purchase ->
                    val eggPriceTaka = purchase.pricePerEggPoisha / 100.0
                    val serialNumber = purchases.size - purchases.indexOf(purchase)
                    val chalanSchedule = remember(purchase) {
                        SupplierPaymentScheduleHelper.computeScheduleForPurchase(purchase)
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${BengaliFormatters.formatNumber(serialNumber.toLong())} • ${purchase.supplierName} • ${purchase.chalanNumber}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${purchase.dateKey} • ${BengaliFormatters.formatNumber(purchase.casesCount)} কেস (${
                                            BengaliFormatters.formatNumber(purchase.totalPieces)
                                        } পিস) × ৳${String.format("%.2f", eggPriceTaka)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(onClick = { editingPurchase = purchase }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "সংশোধন", tint = EggRoyalBlue)
                                    }
                                    IconButton(onClick = { deletingPurchase = purchase }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "বাতিল", tint = EggRed)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "মোট: ${BengaliFormatters.formatTaka(purchase.totalPurchaseCost)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "জমা: ${BengaliFormatters.formatTaka(purchase.paidAgainstChalan)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EggEmeraldRich
                                )
                                Text(
                                    text = "বাকি: ${BengaliFormatters.formatTaka(purchase.dueAgainstChalan)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (purchase.dueAgainstChalan > 0L) EggRed else EggEmerald
                                )
                            }

                            if (purchase.dueAgainstChalan > 0L) {
                                Text(
                                    text = "📅 ৪ দিনের পেমেন্ট শিডিউল: ${chalanSchedule.dueDateKey} (${chalanSchedule.statusLabel})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chalanSchedule.urgency == ScheduleUrgency.OVERDUE || chalanSchedule.urgency == ScheduleUrgency.DUE_TODAY) EggRed else EggAmber
                                )
                                val matchingSupplier = suppliers.firstOrNull { it.id == purchase.supplierId }
                                if (matchingSupplier != null) {
                                    OutlinedButton(
                                        onClick = {
                                            paymentTargetSupplier = matchingSupplier
                                            paymentTargetChalanId = purchase.id
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("এই চালানের বাকি পরিশোধ করুন")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewStockDialog) {
        FarmStockPurchaseDialog(
            suppliers = suppliers,
            purchases = purchases,
            remainingCapital = capitalSummary.remainingCapital,
            onSave = { _, _, _, _, _, _, _, _, _, _ -> },
            onSaveWithCallback = onCreateFarmStockPurchase,
            onSyncCatalogEgg = onSyncCatalogEgg,
            onOpenCapital = {
                showNewStockDialog = false
                onOpenCapitalDashboard()
            },
            onDismiss = { showNewStockDialog = false }
        )
    }

    paymentTargetSupplier?.let { supplier ->
        SupplierPaymentDialog(
            supplier = supplier,
            remainingCapital = capitalSummary.remainingCapital,
            defaultAmount = paymentTargetChalanId?.let { cid ->
                purchases.firstOrNull { it.id == cid }?.dueAgainstChalan
            } ?: supplier.dueAmount,
            onPay = { amount, method, dateKey, note ->
                onRecordSupplierPayment(supplier.id, amount, paymentTargetChalanId, method, dateKey, note)
            },
            onDismiss = {
                paymentTargetSupplier = null
                paymentTargetChalanId = null
            }
        )
    }

    editingPurchase?.let { purchase ->
        EditFarmPurchaseDialog(
            purchase = purchase,
            onSave = { cases, loose, poisha, chalan, dateKey, note ->
                onEditFarmPurchase(purchase.id, cases, loose, poisha, chalan, dateKey, note)
            },
            onDismiss = { editingPurchase = null }
        )
    }

    deletingPurchase?.let { purchase ->
        AlertDialog(
            onDismissRequest = { deletingPurchase = null },
            title = { Text("চালান বাতিল করবেন?") },
            text = {
                Text(
                    "${purchase.supplierName}-এর চালান (${purchase.chalanNumber}) বাতিল করলে গোডাউন স্টক ও সংশ্লিষ্ট মূলধনের পেমেন্ট স্বয়ংক্রিয়ভাবে সমন্বয় হবে।"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteFarmPurchase(purchase.id)
                        deletingPurchase = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EggRed)
                ) {
                    Text("বাতিল করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPurchase = null }) { Text("না") }
            }
        )
    }

    deletingSupplier?.let { sup ->
        ConfirmDeleteDialog(
            title = "খামারি মুছে ফেলবেন?",
            message = "\"${sup.name}\" এবং এর সকল চালান ও পেমেন্ট হিসাব স্থায়ীভাবে মুছে যাবে।",
            onConfirm = { onDeleteSupplier(sup.id) },
            onDismiss = { deletingSupplier = null }
        )
    }
}

@Composable
fun CashbookScreen(
    items: List<CashbookItem>,
    capitalSummary: CapitalSummaryMetrics,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filterInOut by remember { mutableStateOf<Boolean?>(null) }
    val filtered = remember(items, filterInOut) {
        when (filterInOut) {
            null -> items
            true -> items.filter { it.isInflow }
            false -> items.filter { !it.isInflow }
        }
    }
    val totalIn = remember(items) { items.filter { it.isInflow }.sumOf { it.amount } }
    val totalOut = remember(items) { items.filter { !it.isInflow }.sumOf { it.amount } }

    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.verticalGradient(colors = listOf(EggRoyalBlue, EggRoyalBlueDark)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান", tint = EggSlateDark)
                            }
                        }
                        Column {
                            Text(
                                text = "ব্যবসায়িক ক্যাশবুক",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "মূলধন, বিক্রি ও খরচের সমন্বিত হিসাব",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeaderStatMini("মোট ক্যাশ ইন", BengaliFormatters.formatTaka(totalIn), Modifier.weight(1f))
                        HeaderStatMini("মোট ক্যাশ আউট", BengaliFormatters.formatTaka(totalOut), Modifier.weight(1f))
                    }
                    Text(
                        text = "অবশিষ্ট মূলধন: ${BengaliFormatters.formatTaka(capitalSummary.remainingCapital)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = filterInOut == null, onClick = { filterInOut = null }, label = { Text("সব") })
                FilterChip(selected = filterInOut == true, onClick = { filterInOut = true }, label = { Text("জমা / আয়") })
                FilterChip(selected = filterInOut == false, onClick = { filterInOut = false }, label = { Text("খরচ / পেমেন্ট") })
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyLedgerCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = "ক্যাশবুকে এখনো কোনো এন্ট্রি নেই",
                    subtitle = "মূলধন যোগ, ডিম স্টক, অর্ডার বিক্রি বা খরচ করলে এখানে স্বয়ংক্রিয়ভাবে দেখা যাবে।"
                )
            }
        } else {
            items(filtered, key = { it.uniqueKey }) { item ->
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
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.dateKey} • ${item.subtitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "রেফ: ${item.referenceCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${if (item.isInflow) "+" else "-"}${BengaliFormatters.formatTaka(item.amount, withUnit = false)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isInflow) EggEmerald else EggRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FarmStockPurchaseDialog(
    suppliers: List<SupplierProfile>,
    purchases: List<FarmStockPurchase> = emptyList(),
    remainingCapital: Long,
    onSave: (
        supplierName: String,
        phone: String,
        chalanNumber: String,
        cases: Long,
        loose: Long,
        pricePerEggPoisha: Long,
        paidNow: Long,
        paymentMethod: String,
        dateKey: String,
        note: String
    ) -> Unit,
    onSaveWithCallback: ((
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
    ) -> Unit)? = null,
    onSyncCatalogEgg: (
        name: String,
        eggSize: String,
        eggQuality: String,
        imagePath: String,
        addedPieces: Long,
        purchasePerCase: Long,
        wholesalePerCase: Long
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onOpenCapital: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val nextAutoSerial = purchases.size + 1
    val autoChalanNumber = remember(purchases) {
        CapitalChalanHelper.nextSequentialChalanNumber(purchases)
    }
    var supplierName by rememberSaveable { mutableStateOf(suppliers.firstOrNull()?.name ?: "") }
    var phone by rememberSaveable { mutableStateOf(suppliers.firstOrNull()?.phone ?: "") }
    var eggNameInput by rememberSaveable { mutableStateOf("বয়লার ডিম (লাল)") }
    var eggSize by rememberSaveable { mutableStateOf("বড়") }
    var eggQuality by rememberSaveable { mutableStateOf("খামারি ফ্রেশ") }
    var imagePath by rememberSaveable { mutableStateOf("") }
    var isCopyingPhoto by remember { mutableStateOf(false) }
    var chalanInput by rememberSaveable(autoChalanNumber) { mutableStateOf(autoChalanNumber) }
    var casesInput by rememberSaveable { mutableStateOf("10") }
    var looseInput by rememberSaveable { mutableStateOf("0") }
    var pricePerEggInput by rememberSaveable { mutableStateOf("9.50") }
    var wholesalePerCaseInput by rememberSaveable { mutableStateOf("310") }
    var paidInput by rememberSaveable { mutableStateOf("") }
    var paidManuallyEdited by rememberSaveable { mutableStateOf(false) }
    var paymentMethod by rememberSaveable { mutableStateOf("নগদ") }
    var dateInput by rememberSaveable { mutableStateOf(BengaliFormatters.todayDateKey()) }
    var noteInput by rememberSaveable { mutableStateOf("") }

    val cases = casesInput.toLongOrNull() ?: 0L
    val loose = looseInput.toLongOrNull() ?: 0L
    val totalPieces = (cases * 30L) + loose
    val pricePerEggDouble = pricePerEggInput.toDoubleOrNull() ?: 0.0
    val pricePerEggPoisha = kotlin.math.round(pricePerEggDouble * 100.0).toLong()
    val purchasePerCase = kotlin.math.round(pricePerEggDouble * 30.0).toLong().coerceAtLeast(0L)
    val totalPurchaseCost = kotlin.math.round((totalPieces.toDouble() * pricePerEggPoisha.toDouble()) / 100.0)
        .toLong()
        .coerceAtLeast(0L)
    val paidNow = if (!paidManuallyEdited && paidInput.isBlank()) {
        totalPurchaseCost
    } else {
        (paidInput.toLongOrNull() ?: 0L).coerceIn(0L, totalPurchaseCost)
    }
    val supplierDue = (totalPurchaseCost - paidNow).coerceAtLeast(0L)
    val wholesalePerCase = wholesalePerCaseInput.toLongOrNull() ?: (purchasePerCase + 15L)
    val expectedTotalSale = kotlin.math.round((totalPieces.toDouble() / 30.0) * wholesalePerCase.toDouble()).toLong()
    val expectedTotalProfit = expectedTotalSale - totalPurchaseCost
    val profitPerCase = wholesalePerCase - purchasePerCase
    val scheduledDueDateKey = remember(dateInput) {
        SupplierPaymentScheduleHelper.computeDueDateKey(dateInput, cycleDays = 4)
    }

    val capitalBlocked = remainingCapital <= 0L || paidNow > remainingCapital
    val remainingAfterStock = (remainingCapital - paidNow).coerceAtLeast(0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("খামারির কাছ থেকে ডিম স্টক", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (remainingCapital <= 0L) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EggRedSoft
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "মূলধন ০ টাকা! মূলধন না থাকলে ডিম স্টক করা যাবে না।",
                                style = MaterialTheme.typography.labelLarge,
                                color = EggRed,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = onOpenCapital) {
                                Text("আগে মূলধন যোগ করুন →", fontWeight = FontWeight.Bold, color = EggRoyalBlue)
                            }
                        }
                    }
                }

                // Auto Chalan Serial Banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EggRoyalBlueSoft
                ) {
                    Text(
                        text = "অটো চালান সিরিয়াল: #${BengaliFormatters.formatNumber(nextAutoSerial.toLong())} • নম্বর: $autoChalanNumber",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EggRoyalBlueDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("auto_chalan_serial_badge")
                    )
                }

                // Egg Photo Upload
                EggPhotoPickerCard(
                    imagePath = imagePath,
                    onImagePathChange = { imagePath = it },
                    isCopyingPhoto = isCopyingPhoto,
                    onCopyingPhotoChange = { isCopyingPhoto = it },
                    subtitle = "গ্যালারি থেকে ডিমের ছবি দিন (অর্ডার ও স্টক স্ক্রিনে দেখাবে)"
                )

                OutlinedTextField(
                    value = eggNameInput,
                    onValueChange = { eggNameInput = it },
                    label = { Text("ডিমের ধরন / নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("বড়", "মাঝারি", "ছোট").forEach { sz ->
                        FilterChip(
                            selected = eggSize == sz,
                            onClick = { eggSize = sz },
                            label = { Text("সাইজ: $sz", fontWeight = FontWeight.Bold) }
                        )
                    }
                    listOf("খামারি ফ্রেশ", "এ-গ্রেড", "দেশি").forEach { q ->
                        FilterChip(
                            selected = eggQuality == q,
                            onClick = { eggQuality = q },
                            label = { Text(q, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                if (suppliers.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        suppliers.forEach { s ->
                            FilterChip(
                                selected = supplierName.equals(s.name, ignoreCase = true),
                                onClick = {
                                    supplierName = s.name
                                    phone = s.phone
                                },
                                label = { Text(s.name) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = supplierName,
                    onValueChange = { supplierName = it },
                    label = { Text("খামারির নাম (যেমন: রহিম ফার্ম)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("farm_supplier_name_input")
                )
                Text(
                    text = "📅 ৪ দিনের পেমেন্ট শিডিউল: ${supplierName.ifBlank { "খামারি" }} — পরিশোধের তারিখ $scheduledDueDateKey",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = EggRoyalBlueDark
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chalanInput,
                        onValueChange = { chalanInput = it },
                        label = { Text("চালান নং (অটো)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("farm_chalan_input")
                    )
                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        label = { Text("তারিখ") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = casesInput,
                        onValueChange = { casesInput = it.filter(Char::isDigit) },
                        label = { Text("কেস (×৩০)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("farm_cases_input")
                    )
                    OutlinedTextField(
                        value = looseInput,
                        onValueChange = { looseInput = it.filter(Char::isDigit) },
                        label = { Text("খুচরা পিস") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pricePerEggInput,
                        onValueChange = { pricePerEggInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("১ পিস ক্রয় (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("farm_buy_per_piece_input")
                    )
                    OutlinedTextField(
                        value = wholesalePerCaseInput,
                        onValueChange = { txt ->
                            wholesalePerCaseInput = txt.filter(Char::isDigit)
                        },
                        label = { Text("বিক্রয় / কেস (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("farm_sell_per_case_input")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (capitalBlocked) EggRedSoft else EggRoyalBlueSoft
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "মোট ডিম: ${BengaliFormatters.formatNumber(cases)} কেস (${BengaliFormatters.formatNumber(totalPieces)} পিস) • ক্রয় খরচ: ${
                                BengaliFormatters.formatTaka(totalPurchaseCost)
                            }",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EggRoyalBlueDark
                        )
                        Text(
                            text = if (!capitalBlocked && paidNow > 0L) {
                                "মূলধন: ${BengaliFormatters.formatTaka(remainingCapital)} → থাকবে: ${
                                    BengaliFormatters.formatTaka(remainingAfterStock)
                                }"
                            } else {
                                "অবশিষ্ট মূলধন: ${BengaliFormatters.formatTaka(remainingCapital)}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (capitalBlocked) EggRed else EggSlateDark
                        )
                        if (totalPieces > 0L && wholesalePerCase > 0L) {
                            Text(
                                text = "মোট বিক্রয় (${BengaliFormatters.formatTaka(wholesalePerCase)}/কেস): ${
                                    BengaliFormatters.formatTaka(expectedTotalSale)
                                } • সম্ভাব্য লাভ: ${BengaliFormatters.formatTaka(expectedTotalProfit)} (কেসে ${
                                    BengaliFormatters.formatTaka(profitPerCase)
                                })",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (expectedTotalProfit >= 0L) EggEmeraldRich else EggRed
                            )
                        }
                        if (paidNow > remainingCapital && remainingCapital > 0L) {
                            Text(
                                text = "মূলধন অপর্যাপ্ত! প্রয়োজন ${BengaliFormatters.formatTaka(paidNow)}, আছে ${
                                    BengaliFormatters.formatTaka(remainingCapital)
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = EggRed,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = onOpenCapital) {
                                Text("আগে মূলধন যোগ করুন →", fontWeight = FontWeight.Bold, color = EggRoyalBlue)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = if (!paidManuallyEdited && paidInput.isBlank()) totalPurchaseCost.toString() else paidInput,
                    onValueChange = {
                        paidManuallyEdited = true
                        paidInput = it.filter(Char::isDigit)
                    },
                    label = { Text("খামারিকে নগদ পরিশোধ (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            paidManuallyEdited = true
                            paidInput = totalPurchaseCost.toString()
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("সম্পূর্ণ নগদ") }
                    OutlinedButton(
                        onClick = {
                            paidManuallyEdited = true
                            paidInput = (totalPurchaseCost / 2L).toString()
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("অর্ধেক") }
                    OutlinedButton(
                        onClick = {
                            paidManuallyEdited = true
                            paidInput = "0"
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("বাকি") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "মূলধন কাটবে: ${BengaliFormatters.formatTaka(paidNow)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EggRoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "খামারির পাওনা: ${BengaliFormatters.formatTaka(supplierDue)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (supplierDue > 0L) EggRed else EggEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("নগদ", "বিকাশ", "ব্যাংক").forEach { m ->
                        FilterChip(
                            selected = paymentMethod == m,
                            onClick = { paymentMethod = m },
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
                enabled = !capitalBlocked && !isCopyingPhoto && totalPieces > 0L,
                modifier = Modifier.testTag("save_farm_stock_button"),
                onClick = {
                    val finalSupplier = supplierName.trim().ifBlank { "মেইন খামারি" }
                    val cleanEggName = eggNameInput.trim().ifBlank { "বয়লার ডিম" }
                    val resolvedNote = noteInput.trim().ifBlank {
                        "$cleanEggName ($eggSize • $eggQuality) • ক্রয় ৳$purchasePerCase/কেস • বিক্রয় ৳$wholesalePerCase/কেস"
                    }
                    val syncAction = {
                        onSyncCatalogEgg(
                            cleanEggName,
                            eggSize,
                            eggQuality,
                            imagePath,
                            totalPieces,
                            purchasePerCase,
                            wholesalePerCase
                        )
                    }
                    if (onSaveWithCallback != null) {
                        onSaveWithCallback.invoke(
                            finalSupplier,
                            phone,
                            chalanInput,
                            cases,
                            loose,
                            pricePerEggPoisha,
                            paidNow,
                            paymentMethod,
                            dateInput,
                            resolvedNote,
                            syncAction
                        )
                    } else {
                        onSave(
                            finalSupplier,
                            phone,
                            chalanInput,
                            cases,
                            loose,
                            pricePerEggPoisha,
                            paidNow,
                            paymentMethod,
                            dateInput,
                            resolvedNote
                        )
                        syncAction()
                    }
                    onDismiss()
                }
            ) {
                Text("স্টক ও হিসাব সংরক্ষণ", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
fun SupplierPaymentDialog(
    supplier: SupplierProfile,
    remainingCapital: Long,
    defaultAmount: Long,
    onPay: (amount: Long, method: String, dateKey: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var amountInput by remember { mutableStateOf(defaultAmount.coerceAtLeast(0L).toString()) }
    var paymentMethod by remember { mutableStateOf("নগদ") }
    var dateInput by remember { mutableStateOf(BengaliFormatters.todayDateKey()) }
    var noteInput by remember { mutableStateOf("") }

    val payAmt = amountInput.toLongOrNull() ?: 0L
    val capitalBlocked = remainingCapital <= 0L || payAmt > remainingCapital

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${supplier.name} — বকেয়া পরিশোধ") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "খামারির পাওনা: ${BengaliFormatters.formatTaka(supplier.dueAmount)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EggRed,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "অবশিষ্ট মূলধন: ${BengaliFormatters.formatTaka(remainingCapital)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (capitalBlocked) EggRed else EggRoyalBlue,
                    fontWeight = FontWeight.Bold
                )
                if (capitalBlocked && payAmt > 0L) {
                    Text(
                        text = "মূলধনে পর্যাপ্ত টাকা না থাকায় পরিশোধ করা যাবে না।",
                        style = MaterialTheme.typography.labelSmall,
                        color = EggRed,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter(Char::isDigit) },
                    label = { Text("পরিশোধের পরিমাণ (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("নগদ", "বিকাশ", "ব্যাংক").forEach { m ->
                        FilterChip(
                            selected = paymentMethod == m,
                            onClick = { paymentMethod = m },
                            label = { Text(m) }
                        )
                    }
                }
                OutlinedTextField(
                    value = dateInput,
                    onValueChange = { dateInput = it },
                    label = { Text("তারিখ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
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
                enabled = payAmt > 0L && !capitalBlocked,
                onClick = {
                    if (payAmt > 0L) {
                        onPay(payAmt, paymentMethod, dateInput, noteInput)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EggEmerald)
            ) {
                Text("পরিশোধ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun EditFarmPurchaseDialog(
    purchase: FarmStockPurchase,
    onSave: (Long, Long, Long, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var casesInput by remember { mutableStateOf(purchase.casesCount.toString()) }
    var looseInput by remember { mutableStateOf(purchase.loosePieces.toString()) }
    var priceInput by remember { mutableStateOf((purchase.pricePerEggPoisha / 100.0).toString()) }
    var chalanInput by remember { mutableStateOf(purchase.chalanNumber) }
    var dateInput by remember { mutableStateOf(purchase.dateKey) }
    var noteInput by remember { mutableStateOf(purchase.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("চালান সংশোধন (${purchase.supplierName})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = casesInput,
                        onValueChange = { casesInput = it.filter(Char::isDigit) },
                        label = { Text("কেস") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = looseInput,
                        onValueChange = { looseInput = it.filter(Char::isDigit) },
                        label = { Text("পিস") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = priceInput,
                    onValueChange = { priceInput = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("প্রতি ডিমের দর (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = chalanInput,
                    onValueChange = { chalanInput = it },
                    label = { Text("চালান নং") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateInput,
                    onValueChange = { dateInput = it },
                    label = { Text("তারিখ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("নোট") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cases = casesInput.toLongOrNull() ?: 0L
                    val loose = looseInput.toLongOrNull() ?: 0L
                    val poisha = kotlin.math.round((priceInput.toDoubleOrNull() ?: 0.0) * 100.0).toLong()
                    if ((cases * purchase.piecesPerCase + loose) > 0L) {
                        onSave(cases, loose, poisha, chalanInput, dateInput, noteInput)
                        onDismiss()
                    }
                }
            ) { Text("সংরক্ষণ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun HeaderStatMini(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyLedgerCard(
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
