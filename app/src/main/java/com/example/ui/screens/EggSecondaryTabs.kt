package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Warehouse
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BengaliFormatters
import com.example.model.EggSupplyUser
import com.example.model.EggTransaction
import com.example.model.ShopRecord
import com.example.model.TxStatus
import com.example.model.TxType
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditShopDialog
import com.example.ui.components.EditTransactionDialog
import com.example.ui.theme.EggAmber
import com.example.ui.theme.EggAmberSoft
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldBright
import com.example.ui.theme.EggEmeraldRich
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggGold
import com.example.ui.theme.EggPurple
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark
import com.example.ui.theme.EggRoyalBlueSoft
import com.example.ui.viewmodel.HomeDashboardMetrics

@Composable
fun RouteTabScreen(
    shops: List<ShopRecord>,
    sortByGps: Boolean,
    onToggleSortByGps: () -> Unit,
    onOpenAddShop: () -> Unit,
    onOpenNewOrder: (ShopRecord) -> Unit,
    onOpenCollection: () -> Unit,
    onOpenRoutePlanner: () -> Unit = {},
    onUpdateShop: (Long, String, String, String, Long) -> Unit = { _, _, _, _, _ -> },
    onDeleteShop: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var editingShop by remember { mutableStateOf<ShopRecord?>(null) }
    var deletingShop by remember { mutableStateOf<ShopRecord?>(null) }
    val filteredShops = remember(shops, searchQuery, sortByGps) {
        val q = searchQuery.trim()
        val matched = if (q.isEmpty()) shops else {
            shops.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.routeName.contains(q, ignoreCase = true)
            }
        }
        if (sortByGps) matched.sortedBy { it.distanceMeters } else matched
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            TabBlueHeader(
                title = "রুট ও দোকান তালিকা",
                subtitle = "মোট ${BengaliFormatters.formatNumber(shops.size.toLong())}টি দোকান • বকেয়া ${
                    BengaliFormatters.formatTaka(shops.sumOf { it.dueAmount })
                }"
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("দোকান বা রুট খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = sortByGps,
                        onClick = onToggleSortByGps,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = if (sortByGps) EggRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text("কাছের দোকান (GPS)") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onOpenAddShop,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_shop_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("দোকান যোগ")
                    }
                }
                OutlinedButton(
                    onClick = onOpenRoutePlanner,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("দৈনিক রুট প্ল্যানার ও ভিজিট চেকলিস্ট")
                }
            }
        }

        if (filteredShops.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = EggGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "এখনো কোনো দোকান যোগ করা হয়নি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "নতুন দোকান যোগ করে রুট, বকেয়া ও অর্ডার ট্র্যাক করুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onOpenAddShop) {
                            Text("প্রথম দোকান যোগ করুন")
                        }
                    }
                }
            }
        } else {
            items(filteredShops, key = { it.id }) { shop ->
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
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = shop.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${shop.routeName} • ${BengaliFormatters.formatNumber(shop.distanceMeters)} মিটার",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (shop.phone.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Phone,
                                            contentDescription = null,
                                            tint = EggRoyalBlue,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = shop.phone,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EggRoyalBlue
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (shop.dueAmount > 0L) EggRedSoft else EggEmeraldSoft
                            ) {
                                Text(
                                    text = if (shop.dueAmount > 0L) {
                                        "বকেয়া ${BengaliFormatters.formatTaka(shop.dueAmount, withUnit = false)}"
                                    } else "পরিশোধিত",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (shop.dueAmount > 0L) EggRed else EggEmerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenNewOrder(shop) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("অর্ডার")
                            }
                            Button(
                                onClick = onOpenCollection,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EggEmerald),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("কালেকশন")
                            }
                            IconButton(onClick = { editingShop = shop }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "দোকান এডিট", tint = EggRoyalBlue)
                            }
                            IconButton(onClick = { deletingShop = shop }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "দোকান মুছুন", tint = EggRed)
                            }
                        }
                    }
                }
            }
        }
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
            message = "\"${shop.name}\" এবং এর ঠিকানা/বাকি হিসাব অ্যাপ থেকে স্থায়ীভাবে মুছে যাবে।",
            onConfirm = { if (idLong != null) onDeleteShop(idLong) },
            onDismiss = { deletingShop = null }
        )
    }
}

private enum class OrderFilterOption(val bnLabel: String) {
    ALL("সব"),
    COMPLETED("নগদ অর্ডার"),
    LEDGER("হিসাব খাতা")
}

@Composable
fun OrderTabScreen(
    transactions: List<EggTransaction>,
    onOpenNewOrder: () -> Unit,
    onMarkDelivered: (EggTransaction) -> Unit,
    onOpenMemoHistory: () -> Unit = {},
    onViewMemo: (EggTransaction) -> Unit = {},
    onEditTransaction: (Long, String, Long, Long, Long, Long, String, String) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onDeleteTransaction: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(OrderFilterOption.ALL) }
    var editingTx by remember { mutableStateOf<EggTransaction?>(null) }
    var deletingTx by remember { mutableStateOf<EggTransaction?>(null) }
    val filtered = remember(transactions, filter) {
        when (filter) {
            OrderFilterOption.ALL -> transactions
            OrderFilterOption.COMPLETED -> transactions.filter {
                TxType.fromRaw(it.txType) == TxType.ORDER || TxStatus.fromRaw(it.status) == TxStatus.COMPLETED
            }
            OrderFilterOption.LEDGER -> transactions.filter {
                val t = TxType.fromRaw(it.txType)
                t == TxType.EXPENSE || t == TxType.MEMO || t == TxType.BROKEN_EGG || t == TxType.COLLECTION
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            TabBlueHeader(
                title = "অর্ডার ও হিসাব খাতা",
                subtitle = "মোট ${BengaliFormatters.formatNumber(transactions.size.toLong())}টি লেনদেন"
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenNewOrder,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("orders_tab_new_order_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("নতুন অর্ডার", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedButton(
                        onClick = onOpenMemoHistory,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("ক্যাশ মেমো ইতিহাস")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OrderFilterOption.entries.forEach { opt ->
                        FilterChip(
                            selected = filter == opt,
                            onClick = { filter = opt },
                            label = { Text(opt.bnLabel) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Text(
                    text = "এই তালিকায় এখনো কোনো হিসাব নেই",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp)
                )
            }
        } else {
            items(filtered, key = { it.id }) { tx ->
                val txType = TxType.fromRaw(tx.txType)
                val status = TxStatus.fromRaw(tx.status)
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
                                    text = tx.shopName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${txType.bnTitle} • ${tx.dateKey}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (status == TxStatus.PENDING) EggAmberSoft else EggEmeraldSoft
                            ) {
                                Text(
                                    text = status.bnLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (status == TxStatus.PENDING) EggAmber else EggEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (tx.piecesCount > 0L) {
                                    "${BengaliFormatters.formatNumber(tx.casesCount)} কেস (${BengaliFormatters.formatNumber(tx.piecesCount)} পিস)"
                                } else (tx.note ?: "লেনদেন"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = BengaliFormatters.formatTaka(tx.totalAmount),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (txType == TxType.EXPENSE || txType == TxType.BROKEN_EGG) EggRed else EggRoyalBlue
                            )
                        }

                        if (tx.dueAmount > 0L || tx.profitAmount != 0L) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (tx.dueAmount > 0L) {
                                    Text(
                                        text = "বকেয়া: ${BengaliFormatters.formatTaka(tx.dueAmount)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EggRed
                                    )
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }
                                if (tx.profitAmount != 0L) {
                                    Text(
                                        text = "লাভ: ${BengaliFormatters.formatTaka(tx.profitAmount)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (tx.profitAmount >= 0L) EggEmerald else EggRed
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (txType == TxType.ORDER || txType == TxType.MEMO) {
                                OutlinedButton(
                                    onClick = { onViewMemo(tx) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("মেমো")
                                }
                                if (txType == TxType.ORDER && status == TxStatus.PENDING) {
                                    Button(
                                        onClick = { onMarkDelivered(tx) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EggEmerald),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("সম্পন্ন")
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                            IconButton(onClick = { editingTx = tx }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EggRoyalBlue)
                            }
                            IconButton(onClick = { deletingTx = tx }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                            }
                        }
                    }
                }
            }
        }
    }

    editingTx?.let { tx ->
        EditTransactionDialog(
            tx = tx,
            onSave = onEditTransaction,
            onDelete = onDeleteTransaction,
            onDismiss = { editingTx = null }
        )
    }

    deletingTx?.let { tx ->
        ConfirmDeleteDialog(
            title = "লেনদেন মুছে ফেলবেন?",
            message = "${tx.shopName}-এর ${BengaliFormatters.formatTaka(tx.totalAmount)} টাকার এই হিসাব স্থায়ীভাবে মুছে যাবে।",
            onConfirm = { tx.id.toLongOrNull()?.let(onDeleteTransaction) },
            onDismiss = { deletingTx = null }
        )
    }
}

@Composable
fun ProfitTabScreen(
    user: EggSupplyUser?,
    metrics: HomeDashboardMetrics,
    transactions: List<EggTransaction>,
    onEditTarget: () -> Unit,
    onOpenReportsAudit: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val monthKey = remember { BengaliFormatters.currentMonthKey() }
    val monthTxs = remember(transactions, monthKey) { transactions.filter { it.monthKey == monthKey } }
    val monthSales = monthTxs.filter { TxType.fromRaw(it.txType) == TxType.ORDER }.sumOf { it.totalAmount }
    val monthCollection = monthTxs.filter {
        val t = TxType.fromRaw(it.txType)
        t == TxType.ORDER || t == TxType.COLLECTION
    }.sumOf { it.paidAmount }
    val monthExpenses = monthTxs.filter { TxType.fromRaw(it.txType) == TxType.EXPENSE }.sumOf { it.totalAmount }
    val monthBrokenLoss = monthTxs.filter { TxType.fromRaw(it.txType) == TxType.BROKEN_EGG }.sumOf { it.totalAmount }
    val target = user?.monthlyProfitTarget ?: 50000L
    val earned = metrics.monthProfitEarned
    val progress = if (target > 0L) (earned.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            TabBlueHeader(
                title = "লাভ ও বিশ্লেষণ",
                subtitle = "আজকের ও চলতি মাসের নিট লাভের সারসংক্ষেপ"
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "মাসিক টার্গেট অগ্রগতি",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = onEditTarget) {
                                Text("পরিবর্তন")
                            }
                        }
                        Text(
                            text = "${BengaliFormatters.formatTaka(earned)} / ${BengaliFormatters.formatTaka(target)}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = EggEmeraldRich
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = EggEmeraldBright,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryStatBox("মাসের বিক্রি", BengaliFormatters.formatTaka(monthSales), EggRoyalBlue, Modifier.weight(1f))
                    SummaryStatBox("মাসের কালেকশন", BengaliFormatters.formatTaka(monthCollection), EggEmerald, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryStatBox("মাসের খরচ", BengaliFormatters.formatTaka(monthExpenses), EggRed, Modifier.weight(1f))
                    SummaryStatBox("ভাঙা/ছোট ক্ষতি", BengaliFormatters.formatTaka(monthBrokenLoss), EggAmber, Modifier.weight(1f))
                }
                SummaryStatBox(
                    label = "আজকের নিট লাভ",
                    value = BengaliFormatters.formatTaka(metrics.todayProfit),
                    color = EggPurple,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = onOpenReportsAudit,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("মাসিক রিপোর্ট, দৈনিক ইতিহাস ও হিসাব অডিট")
                }

                Text(
                    text = "লাভের হিসাব তালিকা",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        val profitTxs = monthTxs.filter { it.profitAmount != 0L }
        if (profitTxs.isEmpty()) {
            item {
                Text(
                    text = "চলতি মাসে এখনো লাভের হিসাব যুক্ত হয়নি",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        } else {
            items(profitTxs, key = { it.id }) { tx ->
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
                            Text(tx.shopName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${TxType.fromRaw(tx.txType).bnTitle} • ${tx.dateKey}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = BengaliFormatters.formatTaka(tx.profitAmount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.profitAmount >= 0L) EggEmerald else EggRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileTabScreen(
    user: EggSupplyUser?,
    businessPhone: String = "01610340207",
    businessAddress: String = "",
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onUpdateProfile: (displayName: String, roleTitle: String, businessName: String, phone: String, address: String) -> Unit,
    onOpenDealerStock: () -> Unit,
    onExportBackup: () -> Unit = {},
    onImportBackup: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var nameInput by remember(user?.displayName) { mutableStateOf(user?.displayName ?: "Md Milon Mia") }
    var roleInput by remember(user?.roleTitle) { mutableStateOf(user?.roleTitle ?: "এসআর") }
    var businessInput by remember(user?.businessName) {
        mutableStateOf(user?.businessName ?: "Milon Fresh Egg Supply")
    }
    var phoneInput by remember(businessPhone) { mutableStateOf(businessPhone) }
    var addressInput by remember(businessAddress) { mutableStateOf(businessAddress) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            TabBlueHeader(
                title = "প্রোফাইল ও সেটিংস",
                subtitle = user?.businessName ?: "Milon Fresh Egg Supply"
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(EggRoyalBlueSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "প্রোফাইল",
                                tint = EggRoyalBlue,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.displayName ?: "Md Milon Mia",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${user?.roleTitle ?: "এসআর"} • ${user?.businessName ?: "Milon Fresh Egg Supply"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "অফলাইন লোকাল ডেটা • সরাসরি সংরক্ষিত",
                                style = MaterialTheme.typography.labelMedium,
                                color = EggEmerald,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "তথ্য পরিবর্তন করুন",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("নাম") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = roleInput,
                            onValueChange = { roleInput = it },
                            label = { Text("পদবী") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = businessInput,
                            onValueChange = { businessInput = it },
                            label = { Text("প্রতিষ্ঠানের নাম") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("ব্যবসার মোবাইল নম্বর (মেমোর জন্য)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = addressInput,
                            onValueChange = { addressInput = it },
                            label = { Text("ঠিকানা (মেমোর জন্য)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onUpdateProfile(nameInput, roleInput, businessInput, phoneInput, addressInput) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("প্রোফাইল সংরক্ষণ")
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = EggRoyalBlue)
                                Text("ডার্ক মোড", style = MaterialTheme.typography.titleMedium)
                            }
                            Switch(checked = darkTheme, onCheckedChange = { onToggleTheme() })
                        }

                        OutlinedButton(
                            onClick = onOpenDealerStock,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Warehouse, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("গোডাউন স্টক যোগ / আপডেট")
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onExportBackup,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_backup_button")
                            ) {
                                Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ব্যাকআপ নিন")
                            }
                            OutlinedButton(
                                onClick = onImportBackup,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_backup_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("রিস্টোর করুন")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddShopDialog(
    onAddShop: (name: String, routeName: String, phone: String, dueAmount: Long, distanceMeters: Long) -> Unit,
    onDismiss: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var routeInput by remember { mutableStateOf("মেইন বাজার রুট") }
    var phoneInput by remember { mutableStateOf("") }
    var dueInput by remember { mutableStateOf("0") }
    var distanceInput by remember { mutableStateOf("350") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন দোকান যোগ করুন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("দোকানের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = routeInput,
                    onValueChange = { routeInput = it },
                    label = { Text("রুট / এলাকা") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    label = { Text("মোবাইল নম্বর (ঐচ্ছিক)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dueInput,
                        onValueChange = { dueInput = it.filter(Char::isDigit) },
                        label = { Text("পূর্বের বকেয়া (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = distanceInput,
                        onValueChange = { distanceInput = it.filter(Char::isDigit) },
                        label = { Text("দূরত্ব (মিটার)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameInput.isNotBlank()) {
                        onAddShop(
                            nameInput,
                            routeInput,
                            phoneInput,
                            dueInput.toLongOrNull() ?: 0L,
                            distanceInput.toLongOrNull() ?: 500L
                        )
                        onDismiss()
                    }
                }
            ) {
                Text("যোগ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun TabBlueHeader(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(Brush.verticalGradient(colors = listOf(EggRoyalBlue, EggRoyalBlueDark)))
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun SummaryStatBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
