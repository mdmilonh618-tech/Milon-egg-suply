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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.BakiLedgerRecord
import com.example.model.BengaliFormatters
import com.example.model.EggTransaction
import com.example.model.ShopRecord
import com.example.model.TxType
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditShopDialog
import com.example.ui.components.EditTransactionDialog
import com.example.ui.theme.EggAmber
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark
import com.example.util.CashMemoAndReportExporter

@Composable
fun BakiLedgerScreen(
    businessName: String,
    shops: List<ShopRecord>,
    transactions: List<EggTransaction>,
    bakiEntries: List<BakiLedgerRecord>,
    onBack: () -> Unit,
    onCollectPayment: (ShopRecord?, String, Long, String) -> Unit,
    onAddManualBaki: (ShopRecord?, String, String, Long, Long, Long, String) -> Unit,
    onDialShop: (ShopRecord) -> Unit,
    onUpdateShop: (Long, String, String, String, Long) -> Unit = { _, _, _, _, _ -> },
    onDeleteShop: (Long) -> Unit = {},
    onDeleteBakiEntry: (Long) -> Unit = {}
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var query by remember { mutableStateOf("") }
    var showOnlyDue by remember { mutableStateOf(true) }
    var collectShop by remember { mutableStateOf<ShopRecord?>(null) }
    var statementShop by remember { mutableStateOf<ShopRecord?>(null) }
    var editingShop by remember { mutableStateOf<ShopRecord?>(null) }
    var deletingShop by remember { mutableStateOf<ShopRecord?>(null) }
    var deletingBakiEntry by remember { mutableStateOf<BakiLedgerRecord?>(null) }
    var showManualBakiDialog by remember { mutableStateOf(false) }

    val totalDue = shops.sumOf { it.dueAmount }
    val dueShopsCount = shops.count { it.dueAmount > 0L }

    val filtered = remember(shops, query, showOnlyDue) {
        shops.filter { s ->
            val matchQ = query.isBlank() ||
                s.name.contains(query, ignoreCase = true) ||
                s.routeName.contains(query, ignoreCase = true)
            val matchDue = !showOnlyDue || s.dueAmount > 0L
            matchQ && matchDue
        }.sortedByDescending { it.dueAmount }
    }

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
                        .background(Brush.verticalGradient(listOf(EggRed, Color(0xFFB91C1C))))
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
                                Text("বাকি খাতা ও স্টেটমেন্ট", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    "মোট বাকি: ${BengaliFormatters.formatTaka(totalDue)} (${BengaliFormatters.formatNumber(dueShopsCount.toLong())}টি দোকান)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        Button(
                            onClick = { showManualBakiDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = EggRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("add_manual_baki_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("বাকি যোগ")
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("দোকান বা এলাকা খুঁজুন...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = showOnlyDue, onClick = { showOnlyDue = true }, label = { Text("শুধু বাকি (${BengaliFormatters.formatNumber(dueShopsCount.toLong())})") })
                        FilterChip(selected = !showOnlyDue, onClick = { showOnlyDue = false }, label = { Text("সব দোকান (${BengaliFormatters.formatNumber(shops.size.toLong())})") })
                    }
                }
            }

            items(filtered, key = { it.id }) { shop ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(shop.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(shop.routeName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (shop.dueAmount > 0L) EggRedSoft else EggEmeraldSoft
                            ) {
                                Text(
                                    text = if (shop.dueAmount > 0L) BengaliFormatters.formatTaka(shop.dueAmount) else "পরিশোধিত",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (shop.dueAmount > 0L) EggRed else EggEmerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { collectShop = shop },
                                colors = ButtonDefaults.buttonColors(containerColor = EggEmerald),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("আদায়")
                            }
                            OutlinedButton(
                                onClick = { statementShop = shop },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("স্টেটমেন্ট")
                            }
                            if (shop.phone.isNotBlank()) {
                                IconButton(onClick = {
                                    onDialShop(shop)
                                    CashMemoAndReportExporter.dialPhone(context, shop.phone)
                                }) {
                                    Icon(Icons.Rounded.Phone, contentDescription = "কল করুন", tint = EggRoyalBlue)
                                }
                            }
                            IconButton(onClick = { editingShop = shop }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EggRoyalBlue)
                            }
                            IconButton(onClick = { deletingShop = shop }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                            }
                        }
                    }
                }
            }

            if (bakiEntries.isNotEmpty()) {
                item {
                    Text(
                        text = "বাকি এন্ট্রি তালিকা (${BengaliFormatters.formatNumber(bakiEntries.size.toLong())}টি)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                items(bakiEntries, key = { "baki_${it.id}" }) { entry ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 3.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val entryDue = (entry.totalAmount - entry.paidAmount).coerceAtLeast(0L)
                                Text(entry.shopName, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${entry.dateKey} • মোট ${BengaliFormatters.formatTaka(entry.totalAmount, false)} • বাকি ${BengaliFormatters.formatTaka(entryDue, false)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entryDue > 0L) EggRed else EggEmerald
                                )
                            }
                            IconButton(onClick = { deletingBakiEntry = entry }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "বাকি এন্ট্রি মুছুন", tint = EggRed)
                            }
                        }
                    }
                }
            }
        }
    }

    collectShop?.let { shop ->
        BakiCollectDialog(
            shop = shop,
            onConfirm = { amount, method, note ->
                val fullNote = if (note.isBlank()) "মাধ্যম: $method" else "$method • $note"
                onCollectPayment(shop, shop.name, amount, fullNote)
                collectShop = null
            },
            onDismiss = { collectShop = null }
        )
    }

    statementShop?.let { shop ->
        ShopStatementDialog(
            businessName = businessName,
            shop = shop,
            transactions = transactions.filter { it.shopId == shop.id || it.shopName.equals(shop.name, true) },
            manualEntries = bakiEntries.filter { it.shopId?.toString() == shop.id || it.shopName.equals(shop.name, true) },
            onDismiss = { statementShop = null }
        )
    }

    if (showManualBakiDialog) {
        ManualBakiDialog(
            shops = shops,
            onConfirm = { shop, customName, dateKey, cases, loose, rate, note ->
                onAddManualBaki(shop, customName, dateKey, cases, loose, rate, note)
                showManualBakiDialog = false
            },
            onDismiss = { showManualBakiDialog = false }
        )
    }

    editingShop?.let { shop ->
        EditShopDialog(
            shop = shop,
            onSave = onUpdateShop,
            onDelete = onDeleteShop,
            onDismiss = { editingShop = null }
        )
    }

    deletingShop?.let { shop ->
        val idLong = shop.id.toLongOrNull()
        ConfirmDeleteDialog(
            title = "দোকান মুছে ফেলবেন?",
            message = "\"${shop.name}\" এবং এর বাকি হিসাব স্থায়ীভাবে মুছে যাবে।",
            onConfirm = { if (idLong != null) onDeleteShop(idLong) },
            onDismiss = { deletingShop = null }
        )
    }

    deletingBakiEntry?.let { entry ->
        ConfirmDeleteDialog(
            title = "বাকি এন্ট্রি মুছে ফেলবেন?",
            message = "${entry.shopName}-এর ${BengaliFormatters.formatTaka(entry.totalAmount)} টাকার বাকি এন্ট্রি স্থায়ীভাবে মুছে যাবে।",
            onConfirm = { onDeleteBakiEntry(entry.id) },
            onDismiss = { deletingBakiEntry = null }
        )
    }
}

@Composable
fun MemoHistoryScreen(
    businessName: String,
    businessPhone: String,
    businessAddress: String,
    shops: List<ShopRecord>,
    transactions: List<EggTransaction>,
    archivedMemoIds: Set<Long>,
    onBack: () -> Unit,
    onArchivePaidMemos: (List<Long>) -> Unit,
    onEditTransaction: (Long, String, Long, Long, Long, Long, String, String) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onDeleteTransaction: (Long) -> Unit = {}
) {
    BackHandler { onBack() }

    var search by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") }
    var viewingMemo by remember { mutableStateOf<EggTransaction?>(null) }
    var editingMemo by remember { mutableStateOf<EggTransaction?>(null) }
    var deletingMemo by remember { mutableStateOf<EggTransaction?>(null) }

    val memos = remember(transactions, archivedMemoIds, search, filterMode) {
        transactions.filter {
            val t = TxType.fromRaw(it.txType)
            t == TxType.ORDER || t == TxType.MEMO
        }.filter { tx ->
            val idNum = tx.id.toLongOrNull() ?: 0L
            val isArchived = archivedMemoIds.contains(idNum)
            val matchFilter = when (filterMode) {
                "DUE" -> !isArchived && tx.dueAmount > 0L
                "PAID" -> !isArchived && tx.dueAmount == 0L
                "ARCHIVED" -> isArchived
                else -> !isArchived
            }
            val matchQ = search.isBlank() || tx.shopName.contains(search, true) || tx.id.contains(search)
            matchFilter && matchQ
        }
    }

    val archivableIds = remember(transactions, archivedMemoIds) {
        transactions.filter {
            val t = TxType.fromRaw(it.txType)
            (t == TxType.ORDER || t == TxType.MEMO) && it.dueAmount == 0L
        }.mapNotNull { it.id.toLongOrNull() }
            .filterNot { archivedMemoIds.contains(it) }
    }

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
                                Text("ক্যাশ মেমো ইতিহাস", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("${BengaliFormatters.formatNumber(memos.size.toLong())}টি মেমো", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.88f))
                            }
                        }
                        if (archivableIds.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { onArchivePaidMemos(archivableIds) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("আর্কাইভ")
                            }
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("দোকান বা মেমো নং খুঁজুন...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(selected = filterMode == "ALL", onClick = { filterMode = "ALL" }, label = { Text("সক্রিয়") })
                        FilterChip(selected = filterMode == "DUE", onClick = { filterMode = "DUE" }, label = { Text("বাকি") })
                        FilterChip(selected = filterMode == "PAID", onClick = { filterMode = "PAID" }, label = { Text("পরিশোধিত") })
                        FilterChip(selected = filterMode == "ARCHIVED", onClick = { filterMode = "ARCHIVED" }, label = { Text("আর্কাইভ (${BengaliFormatters.formatNumber(archivedMemoIds.size.toLong())})") })
                    }
                }
            }

            items(memos, key = { it.id }) { tx ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                        .clickable { viewingMemo = tx },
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text("#MEMO-${tx.id} • ${tx.shopName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${tx.dateKey} • ${BengaliFormatters.formatNumber(tx.piecesCount)} পিস",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(BengaliFormatters.formatTaka(tx.totalAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EggRoyalBlue)
                                Text(
                                    text = if (tx.dueAmount > 0L) "বাকি ${BengaliFormatters.formatTaka(tx.dueAmount, false)}" else "PAID",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tx.dueAmount > 0L) EggRed else EggEmerald
                                )
                            }
                            IconButton(onClick = { editingMemo = tx }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EggRoyalBlue)
                            }
                            IconButton(onClick = { deletingMemo = tx }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                            }
                        }
                    }
                }
            }
        }
    }

    viewingMemo?.let { tx ->
        val matchedShop = shops.firstOrNull { it.id == tx.shopId || it.name.equals(tx.shopName, true) }
        val prevDue = ((matchedShop?.dueAmount ?: 0L) - tx.dueAmount).coerceAtLeast(0L)
        DigitalCashMemoDialog(
            businessName = businessName,
            businessPhone = businessPhone,
            businessAddress = businessAddress,
            tx = tx,
            previousDue = prevDue,
            onDismiss = { viewingMemo = null }
        )
    }

    editingMemo?.let { tx ->
        EditTransactionDialog(
            tx = tx,
            onSave = onEditTransaction,
            onDelete = onDeleteTransaction,
            onDismiss = { editingMemo = null }
        )
    }

    deletingMemo?.let { tx ->
        ConfirmDeleteDialog(
            title = "মেমো মুছে ফেলবেন?",
            message = "#MEMO-${tx.id} (${tx.shopName}) স্থায়ীভাবে মুছে স্টক ও বকেয়া সমন্বয় হবে।",
            onConfirm = { tx.id.toLongOrNull()?.let(onDeleteTransaction) },
            onDismiss = { deletingMemo = null }
        )
    }
}

@Composable
fun DigitalCashMemoDialog(
    businessName: String,
    businessPhone: String,
    businessAddress: String,
    tx: EggTransaction,
    previousDue: Long,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val shareContent = remember(tx, previousDue, businessName, businessPhone, businessAddress) {
        CashMemoAndReportExporter.formatCashMemoShareText(
            businessName = businessName,
            businessPhone = businessPhone,
            businessAddress = businessAddress,
            tx = tx,
            previousShopDue = previousDue
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("বিসমিল্লাহির রাহমানির রাহিম", style = MaterialTheme.typography.labelSmall, color = EggEmerald)
                Text(businessName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("মেমো #${tx.id} • ${tx.dateKey}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("দোকান / ক্রেতা: ${tx.shopName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (tx.piecesCount > 0L) {
                    Text(
                        "পরিমাণ: ${BengaliFormatters.formatNumber(tx.casesCount)} কেস (${BengaliFormatters.formatNumber(tx.piecesCount)} পিস) • দর ${
                            BengaliFormatters.formatTaka(tx.ratePerCase, false)
                        }/কেস"
                    )
                }
                if (!tx.note.isNullOrBlank()) {
                    Text("বিবরণ: ${tx.note}", style = MaterialTheme.typography.bodySmall)
                }
                HorizontalDivider()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("মোট বিল")
                    Text(BengaliFormatters.formatTaka(tx.totalAmount), fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("নগদ জমা")
                    Text(BengaliFormatters.formatTaka(tx.paidAmount), color = EggEmerald, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("এই মেমোর বাকি")
                    Text(BengaliFormatters.formatTaka(tx.dueAmount), color = if (tx.dueAmount > 0L) EggRed else EggEmerald, fontWeight = FontWeight.Bold)
                }
                if (previousDue > 0L) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("পূর্বের বাকি + মোট বাকি")
                        Text(BengaliFormatters.formatTaka(previousDue + tx.dueAmount), color = EggRed, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (tx.dueAmount == 0L) EggEmeraldSoft else EggRedSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (tx.dueAmount == 0L) "স্ট্যাটাস: পরিশোধিত (PAID)" else "স্ট্যাটাস: বাকি (DUE)",
                        color = if (tx.dueAmount == 0L) EggEmerald else EggRed,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    CashMemoAndReportExporter.printLinesPdf(
                        context = context,
                        jobName = "CashMemo_${tx.id}",
                        title = "$businessName — ক্যাশ মেমো #${tx.id}",
                        subtitle = "তারিখ: ${tx.dateKey} | মোবাইল: $businessPhone",
                        lines = shareContent.lines()
                    )
                }) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF")
                }
                Button(onClick = {
                    CashMemoAndReportExporter.shareText(context, "ক্যাশ মেমো #${tx.id}", shareContent)
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("শেয়ার")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বন্ধ করুন") }
        }
    )
}

@Composable
private fun BakiCollectDialog(
    shop: ShopRecord,
    onConfirm: (Long, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var amount by remember { mutableStateOf(shop.dueAmount.coerceAtLeast(0L).toString()) }
    var method by remember { mutableStateOf("নগদ") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${shop.name} — বকেয়া আদায়") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("বর্তমান বাকি: ${BengaliFormatters.formatTaka(shop.dueAmount)}", color = EggRed, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter(Char::isDigit) },
                    label = { Text("আদায় টাকা (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("নগদ", "বিকাশ", "নগদ অ্যাপ", "রকেট").forEach { m ->
                        FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                    }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("নোট (ঐচ্ছিক)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val a = amount.toLongOrNull() ?: 0L
                if (a > 0L) onConfirm(a, method, note)
            }) { Text("আদায় নিশ্চিত") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun ShopStatementDialog(
    businessName: String,
    shop: ShopRecord,
    transactions: List<EggTransaction>,
    manualEntries: List<BakiLedgerRecord>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val totalBilled = transactions.filter { TxType.fromRaw(it.txType) == TxType.ORDER }.sumOf { it.totalAmount } +
        manualEntries.sumOf { it.totalAmount }
    val totalPaid = transactions.filter {
        val t = TxType.fromRaw(it.txType)
        t == TxType.ORDER || t == TxType.COLLECTION
    }.sumOf { it.paidAmount }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${shop.name} — হিসাব স্টেটমেন্ট") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("রুট: ${shop.routeName}", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("মোট বিক্রি / বাকি এন্ট্রি")
                    Text(BengaliFormatters.formatTaka(totalBilled), fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("মোট জমা / আদায়")
                    Text(BengaliFormatters.formatTaka(totalPaid), color = EggEmerald, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("বর্তমান বকেয়া")
                    Text(BengaliFormatters.formatTaka(shop.dueAmount), color = EggRed, fontWeight = FontWeight.Bold)
                }
                HorizontalDivider()
                val preview = (transactions.take(5).map { "${it.dateKey}: ${TxType.fromRaw(it.txType).bnTitle} ${BengaliFormatters.formatTaka(it.totalAmount, false)}" } +
                    manualEntries.take(3).map { "${it.dateKey}: পুরানো বাকি ${BengaliFormatters.formatTaka(it.totalAmount, false)}" })
                if (preview.isEmpty()) {
                    Text("সাম্প্রতিক লেনদেন নেই", style = MaterialTheme.typography.bodySmall)
                } else {
                    preview.forEach { line -> Text("• $line", style = MaterialTheme.typography.bodySmall) }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val msg = buildString {
                    appendLine("$businessName — বকেয়া স্টেটমেন্ট")
                    appendLine("দোকান: ${shop.name} (${shop.routeName})")
                    appendLine("মোট বিল: ${BengaliFormatters.formatTaka(totalBilled)}")
                    appendLine("মোট আদায়: ${BengaliFormatters.formatTaka(totalPaid)}")
                    appendLine("বর্তমান বাকি: ${BengaliFormatters.formatTaka(shop.dueAmount)}")
                }
                CashMemoAndReportExporter.shareText(context, "${shop.name} স্টেটমেন্ট", msg)
            }) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("শেয়ার")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বন্ধ করুন") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualBakiDialog(
    shops: List<ShopRecord>,
    onConfirm: (ShopRecord?, String, String, Long, Long, Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedShop by remember { mutableStateOf(shops.firstOrNull()) }
    var customName by remember { mutableStateOf("") }
    var dateKey by remember { mutableStateOf(BengaliFormatters.todayDateKey()) }
    var cases by remember { mutableStateOf("0") }
    var loose by remember { mutableStateOf("0") }
    var rateOrAmount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ম্যানুয়াল / পুরানো বাকি যোগ") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (shops.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = selectedShop?.name ?: "অন্যান্য দোকান",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("দোকান নির্বাচন") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            shops.forEach { s ->
                                DropdownMenuItem(text = { Text("${s.name} (৳${s.dueAmount})") }, onClick = {
                                    selectedShop = s
                                    expanded = false
                                })
                            }
                        }
                    }
                } else {
                    OutlinedTextField(value = customName, onValueChange = { customName = it }, label = { Text("দোকানের নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(value = dateKey, onValueChange = { dateKey = it }, label = { Text("তারিখ (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cases, onValueChange = { cases = it.filter(Char::isDigit) }, label = { Text("কেস (ঐচ্ছিক)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = loose, onValueChange = { loose = it.filter(Char::isDigit) }, label = { Text("পিস (ঐচ্ছিক)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = rateOrAmount,
                    onValueChange = { rateOrAmount = it.filter(Char::isDigit) },
                    label = { Text("কেস দর অথবা সরাসরি মোট বাকি (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("নোট") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val c = cases.toLongOrNull() ?: 0L
                val l = loose.toLongOrNull() ?: 0L
                val r = rateOrAmount.toLongOrNull() ?: 0L
                if (r > 0L) onConfirm(selectedShop, customName, dateKey, c, l, r, note)
            }) { Text("যোগ করুন") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}
