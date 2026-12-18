package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Sell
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import com.example.model.BengaliFormatters
import com.example.model.BrokenEggRecord
import com.example.model.CatalogProduct
import com.example.model.DamageReturnRecord
import com.example.model.DamageType
import com.example.model.HouseholdSaleRecord
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.theme.EggAmber
import com.example.ui.theme.EggAmberSoft
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggPurple
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark

@Composable
fun BrokenAndDamageScreen(
    products: List<CatalogProduct>,
    brokenEggs: List<BrokenEggRecord>,
    damageReturns: List<DamageReturnRecord>,
    onBack: () -> Unit,
    onAddBroken: (CatalogProduct?, Long, Long, String) -> Unit,
    onSellBroken: (Long, Long, String) -> Unit,
    onSeparateSmall: (CatalogProduct?, Long, String) -> Unit,
    onAddDamageReturn: (DamageType, CatalogProduct?, String, Long, Long, String) -> Unit,
    onDeleteBroken: (Long) -> Unit = {},
    onDeleteDamageReturn: (Long) -> Unit = {}
) {
    BackHandler { onBack() }

    var activeTab by remember { mutableIntStateOf(0) }
    var showAddBrokenDialog by remember { mutableStateOf(false) }
    var showSellBrokenDialog by remember { mutableStateOf(false) }
    var showSmallEggDialog by remember { mutableStateOf(false) }
    var showDamageDialog by remember { mutableStateOf(false) }
    var deletingBroken by remember { mutableStateOf<BrokenEggRecord?>(null) }
    var deletingDamage by remember { mutableStateOf<DamageReturnRecord?>(null) }

    val totalBrokenQty = brokenEggs.sumOf { it.quantity }
    val unsoldBrokenQty = brokenEggs.sumOf { it.remainingUnsoldQty }
    val totalRecovery = brokenEggs.sumOf { it.recoveryAmount }
    val totalNetLoss = brokenEggs.sumOf { it.netLoss }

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
                        .background(Brush.verticalGradient(listOf(EggAmber, Color(0xFFB45309))))
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান", tint = Color.White)
                            }
                            Column {
                                Text("ভাঙা ডিম ও ড্যামেজ", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    "বিক্রি বাকি: ${BengaliFormatters.formatNumber(unsoldBrokenQty)} পিস • নিট ক্ষতি ${
                                        BengaliFormatters.formatTaka(totalNetLoss)
                                    }",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = activeTab == 0, onClick = { activeTab = 0 }, label = { Text("ভাঙা ও ছোট ডিম") }, modifier = Modifier.weight(1f))
                            FilterChip(selected = activeTab == 1, onClick = { activeTab = 1 }, label = { Text("ড্যামেজ ও রিটার্ন") }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            if (activeTab == 0) {
                item {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MiniKpiCard("মোট ভাঙা", "${BengaliFormatters.formatNumber(totalBrokenQty)} পিস", EggAmber, Modifier.weight(1f))
                            MiniKpiCard("বিক্রি আদায়", BengaliFormatters.formatTaka(totalRecovery), EggEmerald, Modifier.weight(1f))
                            MiniKpiCard("নিট ক্ষতি", BengaliFormatters.formatTaka(totalNetLoss), EggRed, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showAddBrokenDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EggRed),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.BrokenImage, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ভাঙা ডিম যোগ")
                            }
                            Button(
                                onClick = { showSellBrokenDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EggEmerald),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Sell, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ভাঙা বিক্রি")
                            }
                        }
                        OutlinedButton(
                            onClick = { showSmallEggDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("ছোট ডিম আলাদা করুন (স্টক থেকে সরান)")
                        }
                    }
                }

                items(brokenEggs, key = { it.id }) { item ->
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
                                Text("${item.productName} • ${BengaliFormatters.formatNumber(item.quantity)} পিস", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "বিক্রি বাকি: ${BengaliFormatters.formatNumber(item.remainingUnsoldQty)} পিস • ${item.dateKey}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("নিট ক্ষতি ${BengaliFormatters.formatTaka(item.netLoss, false)}", style = MaterialTheme.typography.labelLarge, color = EggRed, fontWeight = FontWeight.Bold)
                                    if (item.recoveryAmount > 0L) {
                                        Text("আদায় ${BengaliFormatters.formatTaka(item.recoveryAmount, false)}", style = MaterialTheme.typography.labelSmall, color = EggEmerald)
                                    }
                                }
                                IconButton(onClick = { deletingBroken = item }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showDamageDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = EggRoyalBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("নতুন ড্যামেজ / রিটার্ন যোগ করুন")
                        }
                    }
                }

                items(damageReturns, key = { it.id }) { dr ->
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
                                Text("${dr.damageType.bnLabel} • ${dr.productName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${BengaliFormatters.formatNumber(dr.quantity)} পিস • ${dr.shopName.ifBlank { dr.note }} • ${dr.dateKey}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = BengaliFormatters.formatTaka(dr.lossAmount),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = EggRed
                                )
                                IconButton(onClick = { deletingDamage = dr }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddBrokenDialog) {
        BrokenOrSmallDialog(
            title = "ভাঙা ডিম যোগ করুন",
            products = products,
            includeCost = true,
            onConfirm = { prod, qty, cost, note ->
                onAddBroken(prod, qty, cost, note)
                showAddBrokenDialog = false
            },
            onDismiss = { showAddBrokenDialog = false }
        )
    }

    if (showSmallEggDialog) {
        BrokenOrSmallDialog(
            title = "ছোট ডিম আলাদা করুন",
            products = products,
            includeCost = false,
            onConfirm = { prod, qty, _, note ->
                onSeparateSmall(prod, qty, note)
                showSmallEggDialog = false
            },
            onDismiss = { showSmallEggDialog = false }
        )
    }

    if (showSellBrokenDialog) {
        SellBrokenDialog(
            maxAvailable = unsoldBrokenQty,
            onConfirm = { qty, amt, note ->
                onSellBroken(qty, amt, note)
                showSellBrokenDialog = false
            },
            onDismiss = { showSellBrokenDialog = false }
        )
    }

    if (showDamageDialog) {
        AddDamageReturnDialog(
            products = products,
            onConfirm = { type, prod, shop, qty, loss, note ->
                onAddDamageReturn(type, prod, shop, qty, loss, note)
                showDamageDialog = false
            },
            onDismiss = { showDamageDialog = false }
        )
    }

    deletingBroken?.let { b ->
        ConfirmDeleteDialog(
            title = "ভাঙা ডিমের রেকর্ড মুছবেন?",
            message = "${b.productName} (${BengaliFormatters.formatNumber(b.quantity)} পিস) মুছে স্টক ফেরত আনবেন?",
            onConfirm = { onDeleteBroken(b.id) },
            onDismiss = { deletingBroken = null }
        )
    }

    deletingDamage?.let { dr ->
        ConfirmDeleteDialog(
            title = "ড্যামেজ/রিটার্ন মুছবেন?",
            message = "${dr.damageType.bnLabel}: ${dr.productName} (${BengaliFormatters.formatNumber(dr.quantity)} পিস) স্থায়ীভাবে মুছে স্টক ফেরত আসবে।",
            onConfirm = { onDeleteDamageReturn(dr.id) },
            onDismiss = { deletingDamage = null }
        )
    }
}

@Composable
fun HouseholdSalesScreen(
    products: List<CatalogProduct>,
    sales: List<HouseholdSaleRecord>,
    onBack: () -> Unit,
    onAddSale: (String, String, CatalogProduct?, Long, Long, Long, Long, String) -> Unit,
    onCollectDue: (Long, Long) -> Unit,
    onDeleteSale: (Long) -> Unit
) {
    BackHandler { onBack() }

    var showAddDialog by remember { mutableStateOf(false) }
    var collectTarget by remember { mutableStateOf<HouseholdSaleRecord?>(null) }
    var deletingSale by remember { mutableStateOf<HouseholdSaleRecord?>(null) }

    val totalSales = sales.sumOf { it.totalAmount }
    val totalDue = sales.sumOf { it.dueAmount }
    val totalProfit = sales.sumOf { it.profitAmount }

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
                        .background(Brush.verticalGradient(listOf(EggEmerald, Color(0xFF047857))))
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
                                Text("বাসাবাড়ি / খুচরা বিক্রি", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    "মোট বিক্রি: ${BengaliFormatters.formatTaka(totalSales)} • বাকি: ${BengaliFormatters.formatTaka(totalDue)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = EggEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("add_household_sale_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("বিক্রি")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniKpiCard("খুচরা বিক্রি", BengaliFormatters.formatTaka(totalSales), EggRoyalBlue, Modifier.weight(1f))
                    MiniKpiCard("বকেয়া", BengaliFormatters.formatTaka(totalDue), EggRed, Modifier.weight(1f))
                    MiniKpiCard("খুচরা লাভ", BengaliFormatters.formatTaka(totalProfit), EggPurple, Modifier.weight(1f))
                }
            }

            items(sales, key = { it.id }) { sale ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    shape = RoundedCornerShape(14.dp),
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
                                Text(sale.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${sale.productName} • ${BengaliFormatters.formatNumber(sale.quantity)} পিস × ৳${
                                        BengaliFormatters.formatNumber(sale.unitRate)
                                    } • ${sale.dateKey}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(BengaliFormatters.formatTaka(sale.totalAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EggRoyalBlue)
                                if (sale.dueAmount > 0L) {
                                    Text("বাকি ${BengaliFormatters.formatTaka(sale.dueAmount, false)}", style = MaterialTheme.typography.labelSmall, color = EggRed)
                                } else {
                                    Text("পরিশোধিত", style = MaterialTheme.typography.labelSmall, color = EggEmerald)
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            if (sale.dueAmount > 0L) {
                                OutlinedButton(onClick = { collectTarget = sale }, shape = RoundedCornerShape(10.dp)) {
                                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("টাকা জমা নিন")
                                }
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }
                            IconButton(onClick = { deletingSale = sale }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddHouseholdSaleDialog(
            products = products,
            onConfirm = { name, phone, prod, qty, rate, paid, profit, note ->
                onAddSale(name, phone, prod, qty, rate, paid, profit, note)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    collectTarget?.let { sale ->
        var amountInput by remember { mutableStateOf(sale.dueAmount.toString()) }
        AlertDialog(
            onDismissRequest = { collectTarget = null },
            title = { Text("${sale.customerName} — বকেয়া আদায়") },
            text = {
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter(Char::isDigit) },
                    label = { Text("জমা টাকা (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val v = amountInput.toLongOrNull() ?: 0L
                    if (v > 0L) onCollectDue(sale.id, v)
                    collectTarget = null
                }) { Text("জমা দিন") }
            },
            dismissButton = { TextButton(onClick = { collectTarget = null }) { Text("বাতিল") } }
        )
    }

    deletingSale?.let { sale ->
        ConfirmDeleteDialog(
            title = "খুচরা বিক্রি মুছে ফেলবেন?",
            message = "${sale.customerName}-এর ${BengaliFormatters.formatTaka(sale.totalAmount)} টাকার বিক্রি স্থায়ীভাবে মুছে স্টক ফেরত আসবে।",
            onConfirm = { onDeleteSale(sale.id) },
            onDismiss = { deletingSale = null }
        )
    }
}

@Composable
private fun MiniKpiCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductDropdown(
    products: List<CatalogProduct>,
    selected: CatalogProduct?,
    onSelect: (CatalogProduct) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selected?.name ?: "বয়লার ডিম",
            onValueChange = {},
            readOnly = true,
            label = { Text("পণ্য") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            products.forEach { prod ->
                DropdownMenuItem(
                    text = { Text("${prod.name} (${BengaliFormatters.formatNumber(prod.stockPieces)} পিস)") },
                    onClick = {
                        onSelect(prod)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun BrokenOrSmallDialog(
    title: String,
    products: List<CatalogProduct>,
    includeCost: Boolean,
    onConfirm: (CatalogProduct?, Long, Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(products.firstOrNull()) }
    var qtyInput by remember { mutableStateOf("") }
    var costInput by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (products.isNotEmpty()) ProductDropdown(products, selected) { selected = it }
                OutlinedTextField(
                    value = qtyInput,
                    onValueChange = { qtyInput = it.filter(Char::isDigit) },
                    label = { Text("ডিমের সংখ্যা (পিস)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (includeCost) {
                    OutlinedTextField(
                        value = costInput,
                        onValueChange = { costInput = it.filter(Char::isDigit) },
                        label = { Text("ক্ষতির পরিমাণ (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("নোট") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val q = qtyInput.toLongOrNull() ?: 0L
                val c = costInput.toLongOrNull() ?: (q * 9L)
                if (q > 0L) onConfirm(selected, q, c, note)
            }) { Text("সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun SellBrokenDialog(
    maxAvailable: Long,
    onConfirm: (Long, Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    var qty by remember { mutableStateOf(maxAvailable.coerceAtLeast(0L).toString()) }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ভাঙা ডিম বিক্রি (FIFO)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("বিক্রিযোগ্য মজুদ: ${BengaliFormatters.formatNumber(maxAvailable)} পিস", style = MaterialTheme.typography.labelLarge, color = EggEmerald)
                OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = { Text("বিক্রির সংখ্যা (পিস)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = { Text("মোট বিক্রি মূল্য (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("ক্রেতা / নোট") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val q = qty.toLongOrNull() ?: 0L
                val a = amount.toLongOrNull() ?: 0L
                if (q > 0L) onConfirm(q, a, note)
            }) { Text("বিক্রি সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun AddDamageReturnDialog(
    products: List<CatalogProduct>,
    onConfirm: (DamageType, CatalogProduct?, String, Long, Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    var type by remember { mutableStateOf(DamageType.DAMAGED) }
    var selected by remember { mutableStateOf(products.firstOrNull()) }
    var shopName by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }
    var loss by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ড্যামেজ / রিটার্ন রেকর্ড") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DamageType.entries.take(3).forEach { dt ->
                        FilterChip(selected = type == dt, onClick = { type = dt }, label = { Text(dt.bnLabel) }, modifier = Modifier.weight(1f))
                    }
                }
                if (products.isNotEmpty()) ProductDropdown(products, selected) { selected = it }
                OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("দোকানের নাম (ঐচ্ছিক)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = { Text("পিস") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = loss, onValueChange = { loss = it.filter(Char::isDigit) }, label = { Text("ক্ষতি (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("নোট") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val q = qty.toLongOrNull() ?: 0L
                val l = loss.toLongOrNull() ?: (q * 9L)
                if (q > 0L) onConfirm(type, selected, shopName, q, l, note)
            }) { Text("সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun AddHouseholdSaleDialog(
    products: List<CatalogProduct>,
    onConfirm: (String, String, CatalogProduct?, Long, Long, Long, Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    var customer by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(products.firstOrNull()) }
    var qty by remember { mutableStateOf("30") }
    var rate by remember { mutableStateOf("11") }
    var paid by remember { mutableStateOf("330") }
    var profit by remember { mutableStateOf("30") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন খুচরা বিক্রি") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = customer, onValueChange = { customer = it }, label = { Text("ক্রেতার নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("মোবাইল (ঐচ্ছিক)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                if (products.isNotEmpty()) ProductDropdown(products, selected) { selected = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = { Text("পরিমাণ (পিস)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rate, onValueChange = { rate = it.filter(Char::isDigit) }, label = { Text("দর/পিস (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = paid, onValueChange = { paid = it.filter(Char::isDigit) }, label = { Text("নগদ জমা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = profit, onValueChange = { profit = it.filter(Char::isDigit) }, label = { Text("লাভ (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("নোট") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val q = qty.toLongOrNull() ?: 0L
                val r = rate.toLongOrNull() ?: 0L
                val p = paid.toLongOrNull() ?: (q * r)
                val pr = profit.toLongOrNull() ?: 0L
                if (q > 0L) onConfirm(customer, phone, selected, q, r, p, pr, note)
            }) { Text("বিক্রি সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}
