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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Warehouse
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BengaliFormatters
import com.example.model.CatalogProduct
import com.example.model.EggSupplyUser
import com.example.model.StockMovementRecord
import com.example.model.StockMovementType
import com.example.ui.components.EggPhotoPickerCard
import com.example.ui.theme.EggAmber
import com.example.ui.theme.EggAmberSoft
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldRich
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.theme.EggRoyalBlueDark
import com.example.ui.theme.EggRoyalBlueSoft
import com.example.ui.theme.EggTeal
import com.example.util.rememberProductImageBitmap

@Composable
fun CatalogAndGodownScreen(
    user: EggSupplyUser?,
    products: List<CatalogProduct>,
    movements: List<StockMovementRecord>,
    remainingCapital: Long = 0L,
    initialTab: Int = 0,
    openAddImmediately: Boolean = false,
    onBack: () -> Unit,
    onOpenCapital: () -> Unit = {},
    onSaveProduct: (CatalogProduct, Long?) -> Unit,
    onDeleteProduct: (Long) -> Unit,
    onAdjustProductStock: (Long, Long, StockMovementType, String) -> Unit,
    onTransferGodownVan: (Boolean, Long, Long, String) -> Unit
) {
    BackHandler { onBack() }

    var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
    var editingProductId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showAddDialog by rememberSaveable(openAddImmediately) { mutableStateOf(openAddImmediately) }
    var adjustTargetProduct by remember { mutableStateOf<CatalogProduct?>(null) }
    var transferToVan by remember { mutableStateOf<Boolean?>(null) }
    var showLowStockOnly by rememberSaveable { mutableStateOf(false) }
    var deletingProduct by remember { mutableStateOf<CatalogProduct?>(null) }
    val editingProduct = products.firstOrNull { it.id == editingProductId }

    val lowStockCount = products.count { it.isLowStock }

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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(onClick = onBack, modifier = Modifier.testTag("catalog_back_button")) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান", tint = Color.White)
                                }
                                Column {
                                    Text(
                                        text = "পণ্য, ছবি ও স্টক",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "মূলধন: ${BengaliFormatters.formatTaka(remainingCapital)} • ${
                                            BengaliFormatters.formatNumber(products.size.toLong())
                                        }টি ডিম",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.92f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            if (selectedTab == 0) {
                                Button(
                                    onClick = { showAddDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = EggRoyalBlue),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("add_catalog_product_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("নতুন ডিম", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val tabs = listOf("ক্যাটালগ", "গোডাউন ও ভ্যান", "স্টক ইতিহাস")
                            tabs.forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = selectedTab == idx,
                                    onClick = { selectedTab = idx },
                                    label = { Text(label, fontWeight = FontWeight.SemiBold) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                if (remainingCapital <= 0L) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = EggRedSoft),
                            border = BorderStroke(1.dp, EggRed.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ব্যবসার মূলধন ০ টাকা!",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EggRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "মূলধন না থাকলে নতুন ডিম স্টক করা যাবে না।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Button(
                                    onClick = onOpenCapital,
                                    colors = ButtonDefaults.buttonColors(containerColor = EggRoyalBlue),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("মূলধন যোগ", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (lowStockCount > 0) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = EggAmberSoft),
                            border = BorderStroke(1.dp, EggAmber.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = EggAmber)
                                    Text(
                                        text = "${BengaliFormatters.formatNumber(lowStockCount.toLong())}টি পণ্যের স্টক কম আছে",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EggAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                TextButton(onClick = { showLowStockOnly = !showLowStockOnly }) {
                                    Text(if (showLowStockOnly) "সব দেখুন" else "ফিল্টার")
                                }
                            }
                        }
                    }
                }

                val list = if (showLowStockOnly) products.filter { it.isLowStock } else products
                if (list.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.AddAPhoto,
                                    contentDescription = null,
                                    tint = EggRoyalBlue,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "এখনো কোনো ডিম স্টক করা হয়নি",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "নিজের ডিমের ছবি, সাইজ এবং কোয়ালিটি দিয়ে স্টক যোগ করুন। মূলধন থেকে টাকা কেটে স্টক যুক্ত হবে।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { showAddDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = EggRoyalBlue),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ছবি দিয়ে ডিম স্টক করুন", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(list, key = { it.id }) { product ->
                        val bitmap = rememberProductImageBitmap(product.imagePath)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (product.isLowStock) EggAmber.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = { editingProductId = product.id },
                                        shape = RoundedCornerShape(12.dp),
                                        color = EggRoyalBlueSoft,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .testTag("catalog_item_photo_${product.id}")
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (bitmap != null) {
                                                Image(
                                                    bitmap = bitmap,
                                                    contentDescription = product.name,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Egg,
                                                    contentDescription = null,
                                                    tint = EggRoyalBlue,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(topStart = 8.dp),
                                                color = EggRoyalBlue.copy(alpha = 0.88f),
                                                modifier = Modifier.align(Alignment.BottomEnd)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AddAPhoto,
                                                    contentDescription = "ছবি বদলান",
                                                    tint = Color.White,
                                                    modifier = Modifier
                                                        .padding(4.dp)
                                                        .size(12.dp)
                                                )
                                            }
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = product.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (product.eggSize.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = EggRoyalBlueSoft
                                                ) {
                                                    Text(
                                                        text = "সাইজ: ${product.eggSize}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EggRoyalBlueDark,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            if (product.eggQuality.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = EggEmeraldSoft
                                                ) {
                                                    Text(
                                                        text = product.eggQuality,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EggEmeraldRich,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "ক্রয়: ${BengaliFormatters.formatTaka(product.purchasePricePerCase, false)} • পাইকারি: ${
                                                BengaliFormatters.formatTaka(product.wholesalePricePerCase, false)
                                            }",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (product.isLowStock) EggRedSoft else EggEmeraldSoft
                                    ) {
                                        Text(
                                            text = "${BengaliFormatters.formatNumber(product.stockCases)} কেস\n${
                                                BengaliFormatters.formatNumber(product.stockLoose)
                                            } পিস",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (product.isLowStock) EggRed else EggEmeraldRich,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { adjustTargetProduct = product },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("স্টক +/-", fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(onClick = { editingProductId = product.id }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EggRoyalBlue)
                                    }
                                    IconButton(onClick = { deletingProduct = product }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                item {
                    val gCases = user?.godownCases ?: 0L
                    val gLoose = user?.godownLoosePieces ?: 0L
                    val gTotal = (gCases * 30L) + gLoose
                    val vCases = user?.vanCases ?: 0L
                    val vLoose = user?.vanLoosePieces ?: 0L
                    val vTotal = (vCases * 30L) + vLoose

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StockLocationCard(
                                title = "গোডাউন স্টক",
                                cases = gCases,
                                loose = gLoose,
                                total = gTotal,
                                icon = Icons.Rounded.Warehouse,
                                accent = EggTeal,
                                modifier = Modifier.weight(1f)
                            )
                            StockLocationCard(
                                title = "ভ্যান স্টক",
                                cases = vCases,
                                loose = vLoose,
                                total = vTotal,
                                icon = Icons.Rounded.LocalShipping,
                                accent = EggRoyalBlue,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { transferToVan = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EggRoyalBlue),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("গোডাউন → ভ্যান")
                            }
                            OutlinedButton(
                                onClick = { transferToVan = false },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ভ্যান → গোডাউন")
                            }
                        }

                        Text(
                            text = "পণ্যভিত্তিক মোট মজুদ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }

                items(products, key = { "stk_${it.id}" }) { p ->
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
                                Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "মোট ${BengaliFormatters.formatNumber(p.stockPieces)} পিস",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${BengaliFormatters.formatNumber(p.stockCases)} কেস ${BengaliFormatters.formatNumber(p.stockLoose)} পিস",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (p.isLowStock) EggRed else EggEmerald
                            )
                        }
                    }
                }
            } else {
                if (movements.isEmpty()) {
                    item {
                        Text(
                            text = "এখনো কোনো স্টক মুভমেন্ট রেকর্ড নেই",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(28.dp)
                        )
                    }
                } else {
                    items(movements, key = { it.id }) { m ->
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
                                    Text(m.productName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${m.movementType.bnLabel} • ${m.dateKey}${if (m.note.isNotBlank()) " • ${m.note}" else ""}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${if (m.piecesDelta >= 0L) "+" else ""}${BengaliFormatters.formatNumber(m.piecesDelta)} পিস",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (m.piecesDelta >= 0L) EggEmerald else EggRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog || editingProduct != null) {
        CatalogProductDialog(
            initial = editingProduct,
            remainingCapital = remainingCapital,
            onOpenCapital = {
                showAddDialog = false
                editingProductId = null
                onOpenCapital()
            },
            onSave = { prod, exactCost ->
                onSaveProduct(prod, exactCost)
                showAddDialog = false
                editingProductId = null
            },
            onDismiss = {
                showAddDialog = false
                editingProductId = null
            }
        )
    }

    adjustTargetProduct?.let { prod ->
        AdjustStockDialog(
            product = prod,
            remainingCapital = remainingCapital,
            onOpenCapital = {
                adjustTargetProduct = null
                onOpenCapital()
            },
            onConfirm = { delta, note ->
                onAdjustProductStock(
                    prod.id,
                    delta,
                    if (delta >= 0L) StockMovementType.IN else StockMovementType.ADJUSTMENT,
                    note
                )
                adjustTargetProduct = null
            },
            onDismiss = { adjustTargetProduct = null }
        )
    }

    transferToVan?.let { toVan ->
        TransferStockDialog(
            toVan = toVan,
            onConfirm = { cases, loose, note ->
                onTransferGodownVan(toVan, cases, loose, note)
                transferToVan = null
            },
            onDismiss = { transferToVan = null }
        )
    }

    deletingProduct?.let { prod ->
        ConfirmDeleteDialog(
            title = "ডিমের পণ্য মুছে ফেলবেন?",
            message = "\"${prod.name}\" স্থায়ীভাবে তালিকা থেকে মুছে যাবে।",
            onConfirm = { onDeleteProduct(prod.id) },
            onDismiss = { deletingProduct = null }
        )
    }
}

@Composable
private fun StockLocationCard(
    title: String,
    cases: Long,
    loose: Long,
    total: Long,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "${BengaliFormatters.formatNumber(cases)} কেস ${BengaliFormatters.formatNumber(loose)} পিস",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "মোট ${BengaliFormatters.formatNumber(total)} পিস",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CatalogProductDialog(
    initial: CatalogProduct?,
    remainingCapital: Long,
    onOpenCapital: () -> Unit,
    onSave: (CatalogProduct, Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val initialBuyCase = initial?.purchasePricePerCase ?: 285L
    val initialSellCase = initial?.wholesalePricePerCase ?: 310L

    var name by rememberSaveable(initial?.id) { mutableStateOf(initial?.name ?: "") }
    var eggSize by rememberSaveable(initial?.id) { mutableStateOf(initial?.eggSize ?: "বড়") }
    var eggQuality by rememberSaveable(initial?.id) { mutableStateOf(initial?.eggQuality ?: "এ-গ্রেড") }
    var imagePath by rememberSaveable(initial?.id) { mutableStateOf(initial?.imagePath ?: "") }
    var isCopyingPhoto by remember { mutableStateOf(false) }

    var perPieceBuyInput by rememberSaveable(initial?.id) {
        mutableStateOf(
            if (initial == null) "9.50"
            else java.lang.String.format(java.util.Locale.US, "%.2f", initialBuyCase / 30.0)
        )
    }
    var purchaseCaseInput by rememberSaveable(initial?.id) { mutableStateOf(initialBuyCase.toString()) }
    var perPieceSellInput by rememberSaveable(initial?.id) {
        mutableStateOf(java.lang.String.format(java.util.Locale.US, "%.2f", initialSellCase / 30.0))
    }
    var wholesaleCaseInput by rememberSaveable(initial?.id) { mutableStateOf(initialSellCase.toString()) }
    var retail by rememberSaveable(initial?.id) { mutableStateOf((initial?.retailPricePerCase ?: 325L).toString()) }
    var stockCasesInput by rememberSaveable(initial?.id) {
        mutableStateOf(((initial?.stockPieces ?: 0L) / 30L).let { if (it > 0L) it.toString() else if (initial == null) "1" else "0" })
    }
    var stockLooseInput by rememberSaveable(initial?.id) {
        mutableStateOf(((initial?.stockPieces ?: 0L) % 30L).let { if (it > 0L) it.toString() else "0" })
    }
    var lowThresh by rememberSaveable(initial?.id) { mutableStateOf((initial?.lowStockThreshold ?: 150L).toString()) }

    val cases = stockCasesInput.toLongOrNull() ?: 0L
    val loose = stockLooseInput.toLongOrNull() ?: 0L
    val totalPieces = (cases * 30L) + loose
    val addedPieces = if (initial == null) totalPieces else (totalPieces - initial.stockPieces)

    val perPieceBuyDouble = perPieceBuyInput.toDoubleOrNull()
    val purchaseCaseRate = purchaseCaseInput.toLongOrNull() ?: 0L
    val buyPoishaPerEgg = if (perPieceBuyDouble != null && perPieceBuyDouble >= 0.0) {
        kotlin.math.round(perPieceBuyDouble * 100.0).toLong()
    } else {
        kotlin.math.round((purchaseCaseRate / 30.0) * 100.0).toLong()
    }

    val exactCostForAdded = if (addedPieces > 0L) {
        ((addedPieces * buyPoishaPerEgg) / 100L).coerceAtLeast(0L)
    } else 0L
    val totalBatchCost = ((totalPieces * buyPoishaPerEgg) / 100L).coerceAtLeast(0L)

    val wholesaleCaseRate = wholesaleCaseInput.toLongOrNull() ?: 0L
    val expectedTotalSale = kotlin.math.round((totalPieces.toDouble() / 30.0) * wholesaleCaseRate.toDouble()).toLong()
    val expectedTotalProfit = expectedTotalSale - totalBatchCost
    val profitPerCase = wholesaleCaseRate - purchaseCaseRate

    val capitalMissing = addedPieces > 0L && (remainingCapital <= 0L || exactCostForAdded > remainingCapital)
    val remainingAfterStock = (remainingCapital - exactCostForAdded).coerceAtLeast(0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "ছবি ও সাইজ সহ ডিম স্টক" else "ডিম এডিট ও স্টক আপডেট",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EggPhotoPickerCard(
                    imagePath = imagePath,
                    onImagePathChange = { imagePath = it },
                    isCopyingPhoto = isCopyingPhoto,
                    onCopyingPhotoChange = { isCopyingPhoto = it },
                    subtitle = "গ্যালারি থেকে নিজের ডিমের ছবি দিন"
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ডিমের নাম (যেমন: বয়লার ডিম লাল)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_product_name_input")
                )

                Text(
                    text = "ডিমের সাইজ ও কোয়ালিটি",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("বড়", "মাঝারি", "ছোট", "জাম্বো").forEach { sz ->
                        FilterChip(
                            selected = eggSize == sz,
                            onClick = { eggSize = sz },
                            label = { Text(sz, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("এ-গ্রেড", "খামারি ফ্রেশ", "দেশি", "সুপার ফ্রেশ").forEach { q ->
                        FilterChip(
                            selected = eggQuality == q,
                            onClick = { eggQuality = q },
                            label = { Text(q, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                // Stock quantity (Cases & loose)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockCasesInput,
                        onValueChange = { stockCasesInput = it.filter(Char::isDigit) },
                        label = { Text("মজুদ কেস (×৩০)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("catalog_stock_cases_input")
                    )
                    OutlinedTextField(
                        value = stockLooseInput,
                        onValueChange = { stockLooseInput = it.filter(Char::isDigit) },
                        label = { Text("খুচরা পিস") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Buy price: Per Egg <-> Per Case
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = perPieceBuyInput,
                        onValueChange = { txt ->
                            val cleaned = txt.filter { it.isDigit() || it == '.' }
                            perPieceBuyInput = cleaned
                            val d = cleaned.toDoubleOrNull()
                            if (d != null) {
                                purchaseCaseInput = kotlin.math.round(d * 30.0).toLong().toString()
                            }
                        },
                        label = { Text("১ পিস ক্রয় (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("catalog_buy_per_piece_input")
                    )
                    OutlinedTextField(
                        value = purchaseCaseInput,
                        onValueChange = { txt ->
                            val cleaned = txt.filter(Char::isDigit)
                            purchaseCaseInput = cleaned
                            val c = cleaned.toLongOrNull()
                            if (c != null) {
                                perPieceBuyInput = java.lang.String.format(java.util.Locale.US, "%.2f", c / 30.0)
                            }
                        },
                        label = { Text("ক্রয়/কেস (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("catalog_buy_per_case_input")
                    )
                }

                // Sell price: Per Egg <-> Per Case
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = perPieceSellInput,
                        onValueChange = { txt ->
                            val cleaned = txt.filter { it.isDigit() || it == '.' }
                            perPieceSellInput = cleaned
                            val d = cleaned.toDoubleOrNull()
                            if (d != null) {
                                wholesaleCaseInput = kotlin.math.round(d * 30.0).toLong().toString()
                            }
                        },
                        label = { Text("১ পিস বিক্রয় (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("catalog_sell_per_piece_input")
                    )
                    OutlinedTextField(
                        value = wholesaleCaseInput,
                        onValueChange = { txt ->
                            val cleaned = txt.filter(Char::isDigit)
                            wholesaleCaseInput = cleaned
                            val c = cleaned.toLongOrNull()
                            if (c != null) {
                                perPieceSellInput = java.lang.String.format(java.util.Locale.US, "%.2f", c / 30.0)
                            }
                        },
                        label = { Text("বিক্রয়/কেস (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("catalog_sell_per_case_input")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = retail,
                        onValueChange = { retail = it.filter(Char::isDigit) },
                        label = { Text("খুচরা দর/কেস") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lowThresh,
                        onValueChange = { lowThresh = it.filter(Char::isDigit) },
                        label = { Text("লো-স্টক সীমা") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Live Cost, Capital Gate & Profit Summary Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (capitalMissing) EggRedSoft else EggEmeraldSoft,
                    border = BorderStroke(1.dp, if (capitalMissing) EggRed.copy(alpha = 0.45f) else EggEmerald.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "মোট ডিম: ${BengaliFormatters.formatNumber(cases)} কেস (${BengaliFormatters.formatNumber(totalPieces)} পিস)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "মোট ক্রয় খরচ: ${BengaliFormatters.formatTaka(totalBatchCost)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (capitalMissing) EggRed else EggRoyalBlueDark
                        )
                        Text(
                            text = if (addedPieces > 0L && !capitalMissing) {
                                "মূলধন: ${BengaliFormatters.formatTaka(remainingCapital)} → স্টকের পর থাকবে: ${
                                    BengaliFormatters.formatTaka(remainingAfterStock)
                                }"
                            } else {
                                "অবশিষ্ট মূলধন: ${BengaliFormatters.formatTaka(remainingCapital)}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (capitalMissing) EggRed else EggEmeraldRich
                        )
                        if (totalPieces > 0L && wholesaleCaseRate > 0L) {
                            Text(
                                text = "বিক্রয় (${BengaliFormatters.formatTaka(wholesaleCaseRate)}/কেস): ${
                                    BengaliFormatters.formatTaka(expectedTotalSale)
                                } • মোট লাভ: ${BengaliFormatters.formatTaka(expectedTotalProfit)} (কেসে ${
                                    BengaliFormatters.formatTaka(profitPerCase)
                                })",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (expectedTotalProfit >= 0L) EggEmeraldRich else EggRed
                            )
                        }
                        if (capitalMissing) {
                            Text(
                                text = if (remainingCapital <= 0L) "মূলধন নেই! আগে মূলধন যোগ করুন।"
                                else "অপর্যাপ্ত মূলধন (প্রয়োজন ${BengaliFormatters.formatTaka(exactCostForAdded)}, আছে ${
                                    BengaliFormatters.formatTaka(remainingCapital)
                                })",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EggRed
                            )
                            TextButton(onClick = onOpenCapital) {
                                Text("এখনই মূলধন যোগ করুন →", fontWeight = FontWeight.Bold, color = EggRoyalBlue)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !capitalMissing && !isCopyingPhoto,
                onClick = {
                    val finalName = name.trim().ifBlank { "$eggQuality ডিম ($eggSize)" }
                    onSave(
                        CatalogProduct(
                            id = initial?.id ?: 0L,
                            name = finalName,
                            eggSize = eggSize.trim(),
                            eggQuality = eggQuality.trim(),
                            imagePath = imagePath,
                            purchasePricePerCase = purchaseCaseRate,
                            wholesalePricePerCase = wholesaleCaseRate,
                            retailPricePerCase = retail.toLongOrNull() ?: (wholesaleCaseRate + 15L),
                            stockPieces = totalPieces,
                            lowStockThreshold = lowThresh.toLongOrNull() ?: 150L,
                            offerText = initial?.offerText ?: ""
                        ),
                        if (addedPieces > 0L) exactCostForAdded else null
                    )
                },
                modifier = Modifier.testTag("save_catalog_product_button")
            ) { Text("স্টক ও সেভ করুন", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun AdjustStockDialog(
    product: CatalogProduct,
    remainingCapital: Long,
    onOpenCapital: () -> Unit,
    onConfirm: (Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    var isAdd by remember { mutableStateOf(true) }
    var cases by remember { mutableStateOf("") }
    var pieces by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val total = ((cases.toLongOrNull() ?: 0L) * 30L) + (pieces.toLongOrNull() ?: 0L)
    val neededCost = if (isAdd && total > 0L) {
        ((total.toDouble() / product.cartonSize.coerceAtLeast(1L).toDouble()) * product.purchasePricePerCase.toDouble())
            .toLong().coerceAtLeast(0L)
    } else 0L
    val capitalMissing = isAdd && total > 0L && (remainingCapital <= 0L || neededCost > remainingCapital)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${product.name} স্টক আপডেট", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isAdd, onClick = { isAdd = true }, label = { Text("স্টক যোগ (+)") })
                    FilterChip(selected = !isAdd, onClick = { isAdd = false }, label = { Text("বাদ (-)") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cases, onValueChange = { cases = it.filter(Char::isDigit) }, label = { Text("কেস") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = pieces, onValueChange = { pieces = it.filter(Char::isDigit) }, label = { Text("পিস") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("কারণ / নোট") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                if (isAdd) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (capitalMissing) EggRedSoft else EggRoyalBlueSoft
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                            Text(
                                text = "অবশিষ্ট মূলধন: ${BengaliFormatters.formatTaka(remainingCapital)} • খরচ: ${
                                    BengaliFormatters.formatTaka(neededCost)
                                }",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (capitalMissing) EggRed else EggRoyalBlueDark
                            )
                            if (capitalMissing) {
                                Text(
                                    text = "মূলধন না থাকায় স্টক যোগ করা যাবে না।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EggRed,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = onOpenCapital) {
                                    Text("মূলধন যোগ করুন →", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = total > 0L && !capitalMissing,
                onClick = {
                    if (total > 0L) onConfirm(if (isAdd) total else -total, note)
                }
            ) { Text("নিশ্চিত করুন", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun TransferStockDialog(
    toVan: Boolean,
    onConfirm: (Long, Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    var cases by remember { mutableStateOf("") }
    var loose by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (toVan) "গোডাউন থেকে ভ্যানে নিন" else "ভ্যান থেকে গোডাউনে ফেরত দিন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cases, onValueChange = { cases = it.filter(Char::isDigit) }, label = { Text("কেস") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = loose, onValueChange = { loose = it.filter(Char::isDigit) }, label = { Text("খুচরা পিস") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("নোট") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(cases.toLongOrNull() ?: 0L, loose.toLongOrNull() ?: 0L, note)
                }
            ) { Text("ট্রান্সফার") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}
