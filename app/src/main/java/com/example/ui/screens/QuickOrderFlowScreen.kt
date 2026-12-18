package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BengaliFormatters
import com.example.model.CatalogProduct
import com.example.model.EggSupplyUser
import com.example.model.EggTransaction
import com.example.model.ShopRecord
import com.example.model.TxType
import com.example.ui.theme.EggAmber
import com.example.ui.theme.EggAmberSoft
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldBright
import com.example.ui.theme.EggEmeraldRich
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggGold
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark
import com.example.ui.theme.EggRoyalBlueSoft
import com.example.ui.theme.EggSlateDark
import com.example.util.rememberProductImageBitmap

data class EggProductCatalogItem(
    val id: String,
    val dbId: Long? = null,
    val name: String,
    val eggSize: String,
    val eggQuality: String,
    val imagePath: String,
    val purchasePricePerCase: Long = 0L,
    val defaultRatePerCase: Long,
    val mrpPerCase: Long,
    val stockCases: Long = 0L,
    val stockLoose: Long = 0L
)

private enum class QuickOrderStep {
    SELECT_SHOP,
    SELECT_PRODUCT,
    CONFIRM_PAYMENT
}

private enum class OrderPaymentMethod(val label: String, val emoji: String) {
    CASH("ক্যাশ", "💵"),
    FULL_BAKI("সম্পূর্ণ বাকি", "📋"),
    BKASH("বিকাশ", "📱"),
    ROCKET("রকেট", "🚀"),
    NAGAD("নগদ", "💳")
}

@Composable
fun QuickOrderFlowScreen(
    user: EggSupplyUser?,
    shops: List<ShopRecord>,
    transactions: List<EggTransaction>,
    catalogProducts: List<CatalogProduct> = emptyList(),
    remainingCapital: Long = 0L,
    initialShop: ShopRecord? = null,
    startInProductStep: Boolean = false,
    onProductStepChanged: (Boolean) -> Unit = {},
    onOpenCalculator: () -> Unit = {},
    onOpenAddEggStock: () -> Unit = {},
    onEditCatalogProduct: (Long) -> Unit = {},
    onOpenCapital: () -> Unit = {},
    onOpenMonthlyReport: () -> Unit,
    onOpenAddShop: () -> Unit,
    onSubmitOrder: (
        shop: ShopRecord?,
        shopNameInput: String,
        cases: Long,
        loosePieces: Long,
        ratePerCase: Long,
        paidAmount: Long,
        profitAmount: Long,
        isPending: Boolean,
        note: String,
        catalogProductId: Long?
    ) -> Unit,
    onSubmitFullOrder: (
        shop: ShopRecord?,
        shopNameInput: String,
        cases: Long,
        loosePieces: Long,
        ratePerCase: Long,
        customTotalAmount: Long?,
        paidAmount: Long,
        profitAmount: Long,
        paymentMethod: String,
        dateKey: String,
        note: String,
        catalogProductId: Long?
    ) -> Unit = { shop, shopName, cases, loose, rate, _, paid, profit, _, note, _, prodId ->
        onSubmitOrder(shop, shopName, cases, loose, rate, paid, profit, false, note, prodId)
    },
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by rememberSaveable(startInProductStep) {
        mutableStateOf(
            if (startInProductStep) QuickOrderStep.SELECT_PRODUCT else QuickOrderStep.SELECT_SHOP
        )
    }
    var selectedShop by remember(initialShop) { mutableStateOf(initialShop) }
    var isWalkIn by rememberSaveable(initialShop?.id) { mutableStateOf(initialShop == null) }

    val availableCatalog = remember(catalogProducts) {
        catalogProducts.filter { it.isActive }.map {
            EggProductCatalogItem(
                id = "cat_${it.id}",
                dbId = it.id,
                name = it.name,
                eggSize = it.eggSize,
                eggQuality = it.eggQuality,
                imagePath = it.imagePath,
                purchasePricePerCase = it.purchasePricePerCase,
                defaultRatePerCase = it.wholesalePricePerCase,
                mrpPerCase = it.retailPricePerCase,
                stockCases = it.stockCases,
                stockLoose = it.stockLoose
            )
        }
    }

    var selectedProductDbId by rememberSaveable { mutableStateOf<Long?>(null) }
    val selectedProduct = remember(availableCatalog, selectedProductDbId) {
        availableCatalog.firstOrNull { it.dbId == selectedProductDbId } ?: availableCatalog.firstOrNull()
    }
    var ratePerCase by rememberSaveable(selectedProduct?.id) {
        mutableLongStateOf(selectedProduct?.defaultRatePerCase ?: 310L)
    }
    var totalPiecesInCart by rememberSaveable { mutableLongStateOf(0L) }
    var customTotalOverride by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(step) {
        onProductStepChanged(step == QuickOrderStep.SELECT_PRODUCT || step == QuickOrderStep.CONFIRM_PAYMENT)
    }

    BackHandler {
        when (step) {
            QuickOrderStep.CONFIRM_PAYMENT -> step = QuickOrderStep.SELECT_PRODUCT
            QuickOrderStep.SELECT_PRODUCT -> if (startInProductStep) onClose() else step = QuickOrderStep.SELECT_SHOP
            QuickOrderStep.SELECT_SHOP -> onClose()
        }
    }

    when (step) {
        QuickOrderStep.SELECT_SHOP -> {
            QuickOrderShopPickerStep(
                shops = shops,
                onBack = onClose,
                onSelectWalkIn = {
                    selectedShop = null
                    isWalkIn = true
                    step = QuickOrderStep.SELECT_PRODUCT
                },
                onSelectShop = { shop ->
                    selectedShop = shop
                    isWalkIn = false
                    step = QuickOrderStep.SELECT_PRODUCT
                },
                onOpenAddShop = onOpenAddShop,
                modifier = modifier
            )
        }

        QuickOrderStep.SELECT_PRODUCT -> {
            QuickOrderProductPickerStep(
                selectedShop = if (isWalkIn) null else selectedShop,
                transactions = transactions,
                availableCatalog = availableCatalog,
                selectedProduct = selectedProduct,
                ratePerCase = ratePerCase,
                totalPiecesInCart = totalPiecesInCart,
                customTotalOverride = customTotalOverride,
                remainingCapital = remainingCapital,
                onSelectProduct = { prod ->
                    selectedProductDbId = prod.dbId
                    ratePerCase = prod.defaultRatePerCase
                    customTotalOverride = null
                },
                onRateChanged = { newRate ->
                    ratePerCase = newRate
                    customTotalOverride = null
                },
                onPiecesChanged = { newPieces ->
                    totalPiecesInCart = newPieces.coerceAtLeast(0L)
                    customTotalOverride = null
                },
                onCustomTotalChanged = { newTotal ->
                    customTotalOverride = newTotal
                },
                onBackToShopPicker = {
                    if (startInProductStep) onClose()
                    else step = QuickOrderStep.SELECT_SHOP
                },
                onOpenCalculator = onOpenCalculator,
                onOpenAddEggStock = onOpenAddEggStock,
                onEditCatalogProduct = onEditCatalogProduct,
                onOpenCapital = onOpenCapital,
                onOpenMonthlyReport = onOpenMonthlyReport,
                onProceedToPayment = {
                    if (totalPiecesInCart > 0L && selectedProduct != null) {
                        step = QuickOrderStep.CONFIRM_PAYMENT
                    }
                },
                modifier = modifier
            )
        }

        QuickOrderStep.CONFIRM_PAYMENT -> {
            val activeProduct = selectedProduct
            if (activeProduct == null || totalPiecesInCart <= 0L) {
                step = QuickOrderStep.SELECT_PRODUCT
            } else {
                val computedTotal = kotlin.math.round((totalPiecesInCart.toDouble() / 30.0) * ratePerCase.toDouble()).toLong()
                val effectiveTotal = (customTotalOverride ?: computedTotal).coerceAtLeast(0L)
                QuickOrderPaymentConfirmStep(
                    selectedShop = if (isWalkIn) null else selectedShop,
                    product = activeProduct,
                    totalPieces = totalPiecesInCart,
                    ratePerCase = ratePerCase,
                    totalBill = effectiveTotal,
                    onUpdateTotalBill = { edited -> customTotalOverride = edited },
                    onBack = { step = QuickOrderStep.SELECT_PRODUCT },
                    onOpenCalculator = onOpenCalculator,
                    onConfirmFinalOrder = { finalShopName, paid, profit, paymentMethod, dateKey, note ->
                        val cases = totalPiecesInCart / 30L
                        val loose = totalPiecesInCart % 30L
                        onSubmitFullOrder(
                            if (isWalkIn) null else selectedShop,
                            finalShopName,
                            cases,
                            loose,
                            ratePerCase,
                            customTotalOverride ?: effectiveTotal,
                            paid,
                            profit,
                            paymentMethod,
                            dateKey,
                            note,
                            activeProduct.dbId
                        )
                        onClose()
                    },
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
private fun QuickOrderShopPickerStep(
    shops: List<ShopRecord>,
    onBack: () -> Unit,
    onSelectWalkIn: () -> Unit,
    onSelectShop: (ShopRecord) -> Unit,
    onOpenAddShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredShops = remember(shops, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) shops
        else shops.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.routeName.contains(q, ignoreCase = true) ||
                it.phone.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                    .background(Brush.verticalGradient(colors = listOf(EggRoyalBlue, EggRoyalBlueDark)))
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quick_order_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "ফিরে যান",
                                tint = EggSlateDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "⚡", fontSize = 20.sp)
                        Text(
                            text = "দ্রুত নগদ অর্ডার",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("দোকান খুঁজুন...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "দোকান খুঁজুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_order_shop_search")
                )

                Surface(
                    onClick = onSelectWalkIn,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("walk_in_order_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(colors = listOf(EggRoyalBlue, EggRoyalBlueDark)))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "⚡ নাম ছাড়াই নগদ অর্ডার",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "এক ট্যাপে অর্ডার শুরু করুন — সঙ্গে সঙ্গে নগদে জমা হবে",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        if (filteredShops.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (shops.isEmpty()) "এখনো কোনো দোকান যুক্ত করা হয়নি" else "কোনো দোকান পাওয়া যায়নি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(onClick = onOpenAddShop) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("নতুন দোকান যোগ করুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(filteredShops, key = { it.id }) { shop ->
                ShopSelectorRowCard(
                    shop = shop,
                    onClick = { onSelectShop(shop) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ShopSelectorRowCard(
    shop: ShopRecord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(EggRoyalBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = EggRoyalBlue,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = shop.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (shop.phone.isNotBlank()) {
                        Text(
                            text = shop.phone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = shop.routeName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (shop.dueAmount > 0L) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = EggRedSoft
                    ) {
                        Text(
                            text = "বকেয়া ${BengaliFormatters.formatTaka(shop.dueAmount, withUnit = false)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EggRed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickOrderProductPickerStep(
    selectedShop: ShopRecord?,
    transactions: List<EggTransaction>,
    availableCatalog: List<EggProductCatalogItem>,
    selectedProduct: EggProductCatalogItem?,
    ratePerCase: Long,
    totalPiecesInCart: Long,
    customTotalOverride: Long?,
    remainingCapital: Long,
    onSelectProduct: (EggProductCatalogItem) -> Unit,
    onRateChanged: (Long) -> Unit,
    onPiecesChanged: (Long) -> Unit,
    onCustomTotalChanged: (Long?) -> Unit,
    onBackToShopPicker: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenAddEggStock: () -> Unit,
    onEditCatalogProduct: (Long) -> Unit = {},
    onOpenCapital: () -> Unit,
    onOpenMonthlyReport: () -> Unit,
    onProceedToPayment: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showRateEditDialog by remember { mutableStateOf(false) }
    var showTotalEditDialog by remember { mutableStateOf(false) }
    var showCaseCountDialog by remember { mutableStateOf(false) }
    var showVoiceNoteDialog by remember { mutableStateOf(false) }

    val filteredProducts = remember(searchQuery, availableCatalog) {
        val q = searchQuery.trim()
        if (q.isEmpty()) availableCatalog
        else availableCatalog.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.eggSize.contains(q, ignoreCase = true) ||
                it.eggQuality.contains(q, ignoreCase = true)
        }
    }

    val lastOrder = remember(transactions, selectedShop) {
        val orders = transactions.filter { TxType.fromRaw(it.txType) == TxType.ORDER && it.piecesCount > 0L }
        if (selectedShop != null) {
            orders.firstOrNull { it.shopId == selectedShop.id || it.shopName == selectedShop.name }
                ?: orders.firstOrNull()
        } else {
            orders.firstOrNull()
        }
    }

    val computedTotalTaka = remember(totalPiecesInCart, ratePerCase) {
        kotlin.math.round((totalPiecesInCart.toDouble() / 30.0) * ratePerCase.toDouble()).toLong()
    }
    val cartTotalTaka = (customTotalOverride ?: computedTotalTaka).coerceAtLeast(0L)
    val cartCases = totalPiecesInCart / 30L
    val cartLoose = totalPiecesInCart % 30L
    val chunkedProducts = remember(filteredProducts) { filteredProducts.chunked(2) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .testTag("quick_order_product_list"),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
            // Top Blue Header (compact, NO unsynced banner)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
                        .background(Brush.verticalGradient(colors = listOf(EggRoyalBlue, EggRoyalBlueDark)))
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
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
                            Surface(
                                onClick = onBackToShopPicker,
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "দোকান বদলান",
                                        tint = EggSlateDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedShop?.name ?: "অজ্ঞাত দোকান (Walk-in)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${if (selectedShop != null) selectedShop.routeName else "Walk-in"} • মূলধন: ${
                                        BengaliFormatters.formatTaka(remainingCapital)
                                    }",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenMonthlyReport,
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier.testTag("monthly_report_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = EggSlateDark,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "মাসিক\nরিপোর্ট",
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EggSlateDark
                                )
                            }
                        }
                    }
                }
            }

            // Compact Search Row + Slim Repeat + Frequent Chips (only if >1 product) + Section Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = onBackToShopPicker,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = "দোকান পরিবর্তন",
                                    tint = EggSlateDark,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("পণ্য খুঁজুন...", fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )

                        Surface(
                            onClick = { showVoiceNoteDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = EggRoyalBlue,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "দ্রুত পরিমাণ",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    if (availableCatalog.isNotEmpty()) {
                        Surface(
                            onClick = {
                                if (lastOrder != null && lastOrder.piecesCount > 0L) {
                                    if (lastOrder.ratePerCase > 0L) {
                                        onRateChanged(lastOrder.ratePerCase)
                                    }
                                    onPiecesChanged(lastOrder.piecesCount)
                                } else {
                                    onPiecesChanged(totalPiecesInCart + 30L)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = EggRoyalBlueSoft.copy(alpha = 0.5f),
                            border = BorderStroke(0.8.dp, EggRoyalBlue.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("repeat_last_order_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = EggRoyalBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                val subtitle = if (lastOrder != null) {
                                    "${BengaliFormatters.formatNumber(lastOrder.casesCount)} কেস (${
                                        BengaliFormatters.formatNumber(lastOrder.piecesCount)
                                    } পিস)"
                                } else {
                                    "+১ কেস দ্রুত যোগ"
                                }
                                Text(
                                    text = "শেষ অর্ডার রিপিট • $subtitle",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = EggRoyalBlueDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Show "সচরাচর অর্ডার" quick strip when multiple products exist
                        if (availableCatalog.size > 1) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = EggGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "দ্রুত:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                availableCatalog.forEach { prod ->
                                    val thumb = rememberProductImageBitmap(prod.imagePath)
                                    val isChosen = selectedProduct?.id == prod.id
                                    val activeCases = if (isChosen) cartCases else 0L
                                    Surface(
                                        onClick = {
                                            if (!isChosen) {
                                                onSelectProduct(prod)
                                                onPiecesChanged(30L)
                                            } else {
                                                onPiecesChanged(totalPiecesInCart + 30L)
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isChosen && activeCases > 0L) EggRoyalBlueSoft else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isChosen) EggRoyalBlue else MaterialTheme.colorScheme.outlineVariant
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(EggRoyalBlueSoft),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (thumb != null) {
                                                    Image(
                                                        bitmap = thumb,
                                                        contentDescription = prod.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Egg,
                                                        contentDescription = null,
                                                        tint = EggRoyalBlue,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "${prod.name} • ${
                                                    BengaliFormatters.formatTaka(
                                                        if (isChosen) ratePerCase else prod.defaultRatePerCase,
                                                        withUnit = false
                                                    )
                                                }",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (activeCases > 0L) {
                                                Surface(shape = CircleShape, color = EggRoyalBlueSoft) {
                                                    Text(
                                                        text = activeCases.toString(),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = EggRoyalBlue,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section header: সকল পণ্য (N) + স্টক যোগ
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "📦 সকল পণ্য (${filteredProducts.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            onClick = onOpenAddEggStock,
                            shape = RoundedCornerShape(9.dp),
                            color = EggRoyalBlueSoft,
                            border = BorderStroke(1.dp, EggRoyalBlue.copy(alpha = 0.4f)),
                            modifier = Modifier.testTag("quick_add_egg_stock_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddAPhoto,
                                    contentDescription = null,
                                    tint = EggRoyalBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "+ ছবি ও স্টক",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EggRoyalBlueDark
                                )
                            }
                        }
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddAPhoto,
                                contentDescription = null,
                                tint = EggRoyalBlue,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "কোনো ডিম স্টক করা নেই",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "আপনি যে ডিমের ছবি, সাইজ ও কোয়ালিটি আপলোড করে স্টক করবেন, শুধু সেগুলোই এখানে থাকবে।",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (remainingCapital <= 0L) {
                                Text(
                                    text = "মূলধন ০ টাকা — স্টক করার আগে মূলধন যোগ করুন।",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = EggRed
                                )
                                Button(
                                    onClick = onOpenCapital,
                                    colors = ButtonDefaults.buttonColors(containerColor = EggRoyalBlue),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("আগে মূলধন যোগ করুন", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = onOpenAddEggStock,
                                    colors = ButtonDefaults.buttonColors(containerColor = EggRoyalBlue),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("empty_add_egg_stock_button")
                                ) {
                                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ছবি দিয়ে ডিম স্টক করুন", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                // Full-width compact card when 1 item (no skinny half-screen whitespace!), compact 2-column grid for pairs
                items(chunkedProducts, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                    val isSingleInRow = pair.size == 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { product ->
                            val isSelected = selectedProduct?.id == product.id
                            val activePieces = if (isSelected) totalPiecesInCart else 0L
                            val activeRate = if (isSelected) ratePerCase else product.defaultRatePerCase
                            val activeTotal = if (isSelected) cartTotalTaka else 0L

                            EggProductOrderCard(
                                product = product,
                                ratePerCase = activeRate,
                                currentCartPieces = activePieces,
                                currentCartTotalTaka = activeTotal,
                                fullWidthCompact = isSingleInRow,
                                onEditRateClick = {
                                    if (!isSelected) onSelectProduct(product)
                                    showRateEditDialog = true
                                },
                                onEditTotalClick = {
                                    if (!isSelected) onSelectProduct(product)
                                    showTotalEditDialog = true
                                },
                                onEditCaseCountClick = {
                                    if (!isSelected) onSelectProduct(product)
                                    showCaseCountDialog = true
                                },
                                onAddPieces = { delta ->
                                    if (!isSelected) {
                                        onSelectProduct(product)
                                        onPiecesChanged(delta.coerceAtLeast(0L))
                                    } else {
                                        onPiecesChanged((totalPiecesInCart + delta).coerceAtLeast(0L))
                                    }
                                },
                                onEditPhotoClick = {
                                    product.dbId?.let(onEditCatalogProduct)
                                },
                                onClearCart = { if (isSelected) onPiecesChanged(0L) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            }

            // Bottom Selected Chip Strip + Checkout Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                if (totalPiecesInCart > 0L && selectedProduct != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = EggRoyalBlueSoft.copy(alpha = 0.7f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${selectedProduct.name} ×${
                                        if (cartLoose > 0L) "$cartCases.${cartLoose}p" else "$cartCases"
                                    }",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EggRoyalBlueDark
                                )
                                Text(
                                    text = BengaliFormatters.formatTaka(cartTotalTaka, withUnit = false),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingCart,
                                contentDescription = null,
                                tint = EggRoyalBlue,
                                modifier = Modifier
                                    .padding(top = 4.dp, end = 6.dp)
                                    .size(24.dp)
                            )
                            if (totalPiecesInCart > 0L) {
                                Surface(
                                    shape = CircleShape,
                                    color = EggRoyalBlue
                                ) {
                                    Text(
                                        text = "1",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Column {
                            Text(
                                text = BengaliFormatters.formatTaka(cartTotalTaka, withUnit = false),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val itemSummary = if (totalPiecesInCart == 0L) {
                                "🥚 ০ ডিম • ০ আইটেম"
                            } else {
                                "🥚 ${BengaliFormatters.formatNumber(totalPiecesInCart)} ডিম • ১ আইটেম"
                            }
                            Text(
                                text = itemSummary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = onProceedToPayment,
                        enabled = totalPiecesInCart > 0L && selectedProduct != null,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EggEmeraldBright,
                            contentColor = Color.White,
                            disabledContainerColor = EggEmeraldBright.copy(alpha = 0.45f),
                            disabledContentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("submit_quick_order_button")
                    ) {
                        Text(
                            text = "অর্ডার দিন",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        }

        // Compact Floating Calculator Button positioned cleanly above bottom checkout bar
        FloatingActionButton(
            onClick = onOpenCalculator,
            shape = CircleShape,
            containerColor = EggRed,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 5.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 10.dp, bottom = 78.dp)
                .size(48.dp)
                .testTag("quick_order_calc_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = "ক্যালকুলেটর",
                modifier = Modifier.size(22.dp)
            )
        }
    }

    if (showRateEditDialog) {
        EditCaseRateDialog(
            currentRate = ratePerCase,
            onSave = { onRateChanged(it) },
            onDismiss = { showRateEditDialog = false }
        )
    }

    if (showTotalEditDialog) {
        EditOrderTotalDialog(
            currentTotal = cartTotalTaka,
            onSave = { onCustomTotalChanged(it) },
            onDismiss = { showTotalEditDialog = false }
        )
    }

    if (showCaseCountDialog) {
        EditCaseCountDialog(
            currentCases = cartCases,
            currentLoose = cartLoose,
            onSave = { c, l -> onPiecesChanged((c * 30L) + l) },
            onDismiss = { showCaseCountDialog = false }
        )
    }

    if (showVoiceNoteDialog) {
        QuickQtyInputDialog(
            onAddPieces = { pcs -> onPiecesChanged(totalPiecesInCart + pcs) },
            onDismiss = { showVoiceNoteDialog = false }
        )
    }
}

@Composable
private fun QuickOrderPaymentConfirmStep(
    selectedShop: ShopRecord?,
    product: EggProductCatalogItem,
    totalPieces: Long,
    ratePerCase: Long,
    totalBill: Long,
    onUpdateTotalBill: (Long) -> Unit,
    onBack: () -> Unit,
    onOpenCalculator: () -> Unit,
    onConfirmFinalOrder: (
        finalShopName: String,
        paidAmount: Long,
        profitAmount: Long,
        paymentMethod: String,
        dateKey: String,
        note: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val cases = totalPieces / 30L
    val loose = totalPieces % 30L
    val marginPerCase = if (product.purchasePricePerCase > 0L) (ratePerCase - product.purchasePricePerCase) else 25L
    val computedTotalCost = if (product.purchasePricePerCase > 0L) {
        kotlin.math.round((totalPieces.toDouble() / 30.0) * product.purchasePricePerCase.toDouble()).toLong()
    } else {
        (totalBill - kotlin.math.round((totalPieces.toDouble() / 30.0) * marginPerCase.toDouble()).toLong()).coerceAtLeast(0L)
    }
    val autoProfit = totalBill - computedTotalCost

    var paymentMethod by remember { mutableStateOf(OrderPaymentMethod.CASH) }
    var paidInput by remember(totalBill) { mutableStateOf(totalBill.toString()) }
    var customProfitOverride by remember(autoProfit) { mutableStateOf<Long?>(null) }
    var dateInput by remember { mutableStateOf(BengaliFormatters.todayDateKey()) }
    var noteInput by remember { mutableStateOf("") }
    var walkInCustomerName by remember(selectedShop) {
        mutableStateOf(selectedShop?.name ?: "অজ্ঞাত দোকান (Walk-in)")
    }
    var showEditTotalDialog by remember { mutableStateOf(false) }
    var showEditProfitDialog by remember { mutableStateOf(false) }

    val paid = if (paymentMethod == OrderPaymentMethod.FULL_BAKI) {
        0L
    } else {
        (paidInput.toLongOrNull() ?: 0L).coerceIn(0L, totalBill)
    }
    val due = (totalBill - paid).coerceAtLeast(0L)
    val effectiveProfit = customProfitOverride ?: autoProfit

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Blue Header: 💳 পেমেন্ট ও কনফার্ম (NO unsynced banner)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                    .background(Brush.verticalGradient(colors = listOf(EggRoyalBlue, EggRoyalBlueDark)))
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "পেছনে যান",
                                tint = EggSlateDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = "💳 পেমেন্ট ও কনফার্ম",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Order Summary Card (matching Screenshot 1)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(EggRoyalBlueSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Storefront,
                                        contentDescription = null,
                                        tint = EggRoyalBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = selectedShop?.name ?: walkInCustomerName.ifBlank { "অজ্ঞাত দোকান (Walk-in)" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "১ আইটেম • ${BengaliFormatters.formatNumber(totalPieces)} পিস",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = BengaliFormatters.formatTaka(totalBill, withUnit = false),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = EggRoyalBlue
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { showEditTotalDialog = true },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val qtyLabel = if (loose > 0L) "$cases কেস $loose পিস" else "× $cases"
                            Text(
                                text = "${product.name} $qtyLabel",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = BengaliFormatters.formatTaka(totalBill, withUnit = false),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textDecoration = TextDecoration.Underline
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "মোট এডিট",
                                    tint = EggRoyalBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }

                // Section: পেমেন্ট পদ্ধতি (5 clean tiles matching Screenshot 1)
                Text(
                    text = "পেমেন্ট পদ্ধতি",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            OrderPaymentMethod.CASH,
                            OrderPaymentMethod.FULL_BAKI,
                            OrderPaymentMethod.BKASH
                        ).forEach { method ->
                            PaymentMethodCardTile(
                                method = method,
                                selected = paymentMethod == method,
                                onClick = {
                                    paymentMethod = method
                                    paidInput = if (method == OrderPaymentMethod.FULL_BAKI) {
                                        "0"
                                    } else {
                                        if ((paidInput.toLongOrNull() ?: 0L) == 0L) totalBill.toString() else paidInput
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_method_${method.name.lowercase()}")
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            OrderPaymentMethod.ROCKET,
                            OrderPaymentMethod.NAGAD
                        ).forEach { method ->
                            PaymentMethodCardTile(
                                method = method,
                                selected = paymentMethod == method,
                                onClick = {
                                    paymentMethod = method
                                    if ((paidInput.toLongOrNull() ?: 0L) == 0L) {
                                        paidInput = totalBill.toString()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_method_${method.name.lowercase()}")
                            )
                        }
                    }
                }

                // If any amount is due & Walk-in, let user name customer for বাকির খাতা
                if (due > 0L && selectedShop == null) {
                    OutlinedTextField(
                        value = walkInCustomerName,
                        onValueChange = { walkInCustomerName = it },
                        label = { Text("ক্রেতার / দোকানের নাম (বাকির খাতায় বসবে)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("walkin_baki_name_input")
                    )
                }

                // পরিশোধিত টাকা input (centered bold matching Screenshot 1)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "পরিশোধিত টাকা",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = if (paymentMethod == OrderPaymentMethod.FULL_BAKI) "0" else paidInput,
                        onValueChange = { txt ->
                            val clean = txt.filter(Char::isDigit)
                            paidInput = clean
                            if (paymentMethod == OrderPaymentMethod.FULL_BAKI && (clean.toLongOrNull() ?: 0L) > 0L) {
                                paymentMethod = OrderPaymentMethod.CASH
                            }
                        },
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_paid_amount_input")
                    )
                }

                // অর্ডারের তারিখ
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "অর্ডারের তারিখ",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = "তারিখ",
                                tint = EggSlateDark,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // নোট (ঐচ্ছিক)
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    placeholder = { Text("নোট (ঐচ্ছিক)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Summary Breakdown Card (matching Screenshot 1)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("মোট", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = BengaliFormatters.formatTaka(totalBill, withUnit = false),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("🥚 মোট ডিম", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${BengaliFormatters.formatNumber(totalPieces)} পিস",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EggAmber
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("পেয়েছি", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = BengaliFormatters.formatTaka(paid, withUnit = false),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = EggRoyalBlue
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { showEditProfitDialog = true },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📈 লাভ (গড় ক্রয়মূল্য)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = BengaliFormatters.formatTaka(effectiveProfit, withUnit = false),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (effectiveProfit >= 0L) EggEmeraldRich else EggRed
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "লাভ এডিট",
                                    tint = EggEmeraldRich,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("বাকি", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                if (due > 0L) {
                                    Text(
                                        text = "অটোমেটিক বাকির খাতায় যোগ হবে",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EggRed
                                    )
                                }
                            }
                            Text(
                                text = BengaliFormatters.formatTaka(due, withUnit = false),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (due > 0L) EggRed else EggRoyalBlue
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            // Full-width bottom Green Confirm Button
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = {
                        val finalShopName = selectedShop?.name
                            ?: walkInCustomerName.trim().ifBlank { "অজ্ঞাত দোকান (Walk-in)" }
                        val builtNote = buildString {
                            append("${product.name} (${BengaliFormatters.formatTaka(ratePerCase, withUnit = false)}/কেস)")
                            append(" • ${paymentMethod.label}")
                            if (noteInput.isNotBlank()) append(" • ${noteInput.trim()}")
                        }
                        onConfirmFinalOrder(
                            finalShopName,
                            paid,
                            effectiveProfit,
                            paymentMethod.label,
                            dateInput,
                            builtNote
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EggEmeraldBright,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .height(54.dp)
                        .testTag("confirm_final_order_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckBox,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "অর্ডার নিশ্চিত করুন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Red Floating Calculator Button on right edge
        FloatingActionButton(
            onClick = onOpenCalculator,
            shape = CircleShape,
            containerColor = EggRed,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
                .size(52.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = "ক্যালকুলেটর",
                modifier = Modifier.size(24.dp)
            )
        }
    }

    if (showEditTotalDialog) {
        EditOrderTotalDialog(
            currentTotal = totalBill,
            onSave = onUpdateTotalBill,
            onDismiss = { showEditTotalDialog = false }
        )
    }

    if (showEditProfitDialog) {
        EditProfitDialog(
            currentProfit = effectiveProfit,
            onSave = { customProfitOverride = it },
            onDismiss = { showEditProfitDialog = false }
        )
    }
}

@Composable
private fun PaymentMethodCardTile(
    method: OrderPaymentMethod,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) EggRoyalBlue else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) EggRoyalBlue else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = if (selected) 3.dp else 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = method.emoji, fontSize = 18.sp)
            Text(
                text = method.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EggProductOrderCard(
    product: EggProductCatalogItem,
    ratePerCase: Long,
    currentCartPieces: Long,
    currentCartTotalTaka: Long,
    fullWidthCompact: Boolean = false,
    onEditRateClick: () -> Unit,
    onEditTotalClick: () -> Unit,
    onEditCaseCountClick: () -> Unit,
    onAddPieces: (Long) -> Unit,
    onEditPhotoClick: () -> Unit = {},
    onClearCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoBitmap = rememberProductImageBitmap(product.imagePath)
    val perPieceTaka = ratePerCase / 30L
    val perPiecePoisha = ((ratePerCase % 30L) * 100L) / 30L
    val perPieceLabel = "🥚 ${BengaliFormatters.formatNumber(perPieceTaka)} টাকা ${
        BengaliFormatters.formatNumber(perPiecePoisha).padStart(2, '০')
    } পয়সা / পিস • ৩০ পিস = ১ কেস"

    val cartCases = currentCartPieces / 30L
    val cartLoose = currentCartPieces % 30L
    val discountPct = if (product.mrpPerCase > ratePerCase && product.mrpPerCase > 0L) {
        (((product.mrpPerCase - ratePerCase) * 100L) / product.mrpPerCase).coerceAtLeast(1L)
    } else 0L

    val stockText = buildString {
        append(BengaliFormatters.formatNumber(product.stockCases))
        append(" কেস")
        if (product.stockLoose > 0L) {
            append(" ")
            append(BengaliFormatters.formatNumber(product.stockLoose))
            append("পিস")
        }
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            width = if (currentCartPieces > 0L) 1.5.dp else 1.dp,
            color = if (currentCartPieces > 0L) EggRoyalBlue else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(if (fullWidthCompact) 8.dp else 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (fullWidthCompact) {
                // Full-width horizontal top section: Photo left + details/rate right (no wasted space!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(EggRoyalBlueSoft)
                            .clickable(onClick = onEditPhotoClick)
                            .testTag("order_card_photo_${product.id}")
                    ) {
                        if (photoBitmap != null) {
                            Image(
                                bitmap = photoBitmap,
                                contentDescription = product.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Egg,
                                    contentDescription = product.name,
                                    tint = EggRoyalBlue,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        if (discountPct > 0L) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EggEmeraldBright,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(4.dp)
                            ) {
                                Text(
                                    text = "-$discountPct%",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }

                        if (currentCartPieces > 0L) {
                            Surface(
                                shape = CircleShape,
                                color = EggRoyalBlue,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                            ) {
                                Text(
                                    text = if (cartCases > 0L) "$cartCases" else "${cartLoose}p",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (product.stockCases > 0L || product.stockLoose > 0L) EggEmeraldRich else EggRed,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                        ) {
                            Text(
                                text = stockText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (product.eggSize.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(5.dp), color = EggRoyalBlueSoft) {
                                    Text(
                                        text = product.eggSize,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EggRoyalBlueDark,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            if (product.eggQuality.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(5.dp), color = EggEmeraldSoft) {
                                    Text(
                                        text = product.eggQuality,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EggEmeraldRich,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = perPieceLabel,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EggAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { onEditRateClick() }
                                .testTag("edit_case_rate_row_${product.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = BengaliFormatters.formatTaka(ratePerCase, withUnit = false),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EggRoyalBlue,
                                    textDecoration = TextDecoration.Underline
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "কেসের দর এডিট",
                                    tint = EggRoyalBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                if (product.mrpPerCase > ratePerCase) {
                                    Text(
                                        text = BengaliFormatters.formatTaka(product.mrpPerCase, withUnit = false),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                }
                            }
                            Text(
                                text = "/case • ছবি বদলান 📷",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // Compact 2-Column Top Banner & Details
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(76.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(EggRoyalBlueSoft)
                        .clickable(onClick = onEditPhotoClick)
                        .testTag("order_card_photo_${product.id}")
                ) {
                    if (photoBitmap != null) {
                        Image(
                            bitmap = photoBitmap,
                            contentDescription = product.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Egg,
                                contentDescription = product.name,
                                tint = EggRoyalBlue,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    if (discountPct > 0L) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = EggEmeraldBright,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(4.dp)
                        ) {
                            Text(
                                text = "-$discountPct%",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }

                    if (currentCartPieces > 0L) {
                        Surface(
                            shape = CircleShape,
                            color = EggRoyalBlue,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                        ) {
                            Text(
                                text = if (cartCases > 0L) "$cartCases" else "${cartLoose}p",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddAPhoto,
                            contentDescription = "ডিমের ছবি এডিট",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(11.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (product.stockCases > 0L || product.stockLoose > 0L) EggEmeraldRich else EggRed,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = stockText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = perPieceLabel,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = EggAmber,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { onEditRateClick() }
                        .testTag("edit_case_rate_row_${product.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = BengaliFormatters.formatTaka(ratePerCase, withUnit = false),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EggRoyalBlue,
                            textDecoration = TextDecoration.Underline
                        )
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "কেসের দর এডিট",
                            tint = EggRoyalBlue,
                            modifier = Modifier.size(12.dp)
                        )
                        if (product.mrpPerCase > ratePerCase) {
                            Text(
                                text = BengaliFormatters.formatTaka(product.mrpPerCase, withUnit = false),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                    Text(
                        text = "/case",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Compact Stepper Row: [-] [qty] [+]
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = { onAddPieces(-30L) },
                    enabled = currentCartPieces > 0L,
                    shape = RoundedCornerShape(9.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "১ কেস কমান",
                            tint = if (currentCartPieces > 0L) EggSlateDark else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    onClick = onEditCaseCountClick,
                    shape = RoundedCornerShape(9.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (cartCases > 0L || cartLoose == 0L) cartCases.toString() else "${cartLoose}p",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    onClick = { onAddPieces(30L) },
                    shape = RoundedCornerShape(9.dp),
                    color = EggRoyalBlue,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "১ কেস বাড়ান",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Compact Single Row for Active Cart Controls (মোট ৳... ✎ + সরিয়ে দিন)
            if (currentCartPieces > 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onEditTotalClick,
                        shape = RoundedCornerShape(9.dp),
                        color = EggRoyalBlueSoft,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_order_total_pill_${product.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${BengaliFormatters.formatNumber(currentCartPieces)} পিস • ${
                                    BengaliFormatters.formatNumber(cartCases)
                                } কেস",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = EggRoyalBlueDark,
                                maxLines = 1
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "মোট ${BengaliFormatters.formatTaka(currentCartTotalTaka, withUnit = false)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EggRoyalBlue,
                                    textDecoration = TextDecoration.Underline,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "মোট টাকা এডিট",
                                    tint = EggRoyalBlue,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onClearCart,
                        shape = RoundedCornerShape(9.dp),
                        color = EggRedSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "সরিয়ে দিন",
                                tint = EggRed,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "বাদ",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = EggRed
                            )
                        }
                    }
                }
            }

            // Ultra-compact 2x3 Quick-Add Grid (tight vertical padding, zero clipping)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                QuickEggChip("+১ কেস", "৩০ পিস", { onAddPieces(30L) }, Modifier.weight(1f))
                QuickEggChip("+২ কেস", "৬০ পিস", { onAddPieces(60L) }, Modifier.weight(1f))
                QuickEggChip("+১০০ পিস", "১০০ ডিম", { onAddPieces(100L) }, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                QuickEggChip("+৫ কেস", "১৫০ পিস", { onAddPieces(150L) }, Modifier.weight(1f))
                QuickEggChip("+১০ কেস", "৩০০ পিস", { onAddPieces(300L) }, Modifier.weight(1f))
                QuickEggChip("+১৫ কেস", "৪৫০ পিস", { onAddPieces(450L) }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickEggChip(
    topLabel: String,
    bottomLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = EggRoyalBlueSoft.copy(alpha = 0.6f),
        border = BorderStroke(0.8.dp, EggRoyalBlue.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(
                text = topLabel,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = EggRoyalBlueDark,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = bottomLabel,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun EditCaseRateDialog(
    currentRate: Long,
    onSave: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var rateInput by remember { mutableStateOf(currentRate.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("কেসের দর পরিবর্তন করুন", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = rateInput,
                onValueChange = { rateInput = it.filter(Char::isDigit) },
                label = { Text("প্রতি কেস দাম (৳)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_rate_input")
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = rateInput.toLongOrNull()
                    if (v != null && v > 0L) onSave(v)
                    onDismiss()
                }
            ) {
                Text("ঠিক আছে", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun EditOrderTotalDialog(
    currentTotal: Long,
    onSave: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var totalInput by remember { mutableStateOf(currentTotal.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("মোট টাকা এডিট করুন", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = totalInput,
                onValueChange = { totalInput = it.filter(Char::isDigit) },
                label = { Text("মোট বিল (৳)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_total_input")
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = totalInput.toLongOrNull()
                    if (v != null && v >= 0L) onSave(v)
                    onDismiss()
                }
            ) {
                Text("সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun EditCaseCountDialog(
    currentCases: Long,
    currentLoose: Long,
    onSave: (Long, Long) -> Unit,
    onDismiss: () -> Unit
) {
    var casesInput by remember { mutableStateOf(currentCases.toString()) }
    var looseInput by remember { mutableStateOf(currentLoose.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("কেস ও পিস সংখ্যা লিখুন", fontWeight = FontWeight.Bold) },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = casesInput,
                    onValueChange = { casesInput = it.filter(Char::isDigit) },
                    label = { Text("কেস (×৩০)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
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
        },
        confirmButton = {
            Button(
                onClick = {
                    val c = casesInput.toLongOrNull() ?: 0L
                    val l = looseInput.toLongOrNull() ?: 0L
                    onSave(c, l)
                    onDismiss()
                }
            ) {
                Text("ঠিক আছে", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun EditProfitDialog(
    currentProfit: Long,
    onSave: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var profitInput by remember { mutableStateOf(currentProfit.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("লাভ এডিট করুন", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = profitInput,
                onValueChange = { profitInput = it.filter { ch -> ch.isDigit() || ch == '-' } },
                label = { Text("মোট লাভ (৳)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = profitInput.toLongOrNull()
                    if (v != null) onSave(v)
                    onDismiss()
                }
            ) {
                Text("ঠিক আছে", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun QuickQtyInputDialog(
    onAddPieces: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var casesInput by remember { mutableStateOf("") }
    var pcsInput by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("কাস্টম পরিমাণ যোগ করুন", fontWeight = FontWeight.Bold) },
        text = {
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
                    value = pcsInput,
                    onValueChange = { pcsInput = it.filter(Char::isDigit) },
                    label = { Text("পিস") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val c = casesInput.toLongOrNull() ?: 0L
                    val p = pcsInput.toLongOrNull() ?: 0L
                    val total = (c * 30L) + p
                    if (total > 0L) onAddPieces(total)
                    onDismiss()
                }
            ) {
                Text("যোগ করুন", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}
