package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ActivityCategory
import com.example.model.AppSettingsRecord
import com.example.model.BengaliFormatters
import com.example.model.EggTab
import com.example.model.EggTransaction
import com.example.model.ShopRecord
import com.example.model.SrCompanionCalculator
import com.example.model.TxType
import com.example.model.UiState
import com.example.ui.components.CollectionDialog
import com.example.ui.components.DealerSaleDialog
import com.example.ui.components.EditTargetDialog
import com.example.ui.components.EggCalculatorDialog
import com.example.ui.components.QuickActionEntryDialog
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueSoft
import com.example.ui.viewmodel.EggDashboardViewModel
import com.example.ui.viewmodel.SrCompanionViewModel
import kotlinx.coroutines.launch

private enum class OverlayModule {
    NONE,
    CAPITAL,
    FARM_STOCK,
    SUPPLIER_LEDGER,
    CASHBOOK,
    CATALOG,
    GODOWN_VAN,
    BROKEN_DAMAGE,
    HOUSEHOLD_SALES,
    BAKI_LEDGER,
    MEMO_HISTORY,
    PERSONAL_LEDGER,
    WORKER_SALARY,
    ROUTE_PLANNER,
    REPORTS_AUDIT
}

@Composable
fun EggMainShell(
    viewModel: EggDashboardViewModel,
    srViewModel: SrCompanionViewModel,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val userUi by viewModel.userState.collectAsStateWithLifecycle()
    val shopsUi by viewModel.shopsState.collectAsStateWithLifecycle()
    val transactionsUi by viewModel.transactionsState.collectAsStateWithLifecycle()
    val metrics by viewModel.homeMetrics.collectAsStateWithLifecycle()

    val capitalSummary by viewModel.capitalSummary.collectAsStateWithLifecycle()
    val capitalEntries by viewModel.capitalEntriesState.collectAsStateWithLifecycle()
    val suppliers by viewModel.suppliersState.collectAsStateWithLifecycle()
    val farmPurchases by viewModel.farmPurchasesState.collectAsStateWithLifecycle()
    val capitalAuditLogs by viewModel.capitalAuditLogsState.collectAsStateWithLifecycle()
    val cashbookItems by viewModel.cashbookItems.collectAsStateWithLifecycle()

    val settings by srViewModel.settingsState.collectAsStateWithLifecycle()
    val catalogProducts by srViewModel.catalogProductsState.collectAsStateWithLifecycle()
    val stockMovements by srViewModel.stockMovementsState.collectAsStateWithLifecycle()
    val brokenEggs by srViewModel.brokenEggsState.collectAsStateWithLifecycle()
    val damageReturns by srViewModel.damageReturnsState.collectAsStateWithLifecycle()
    val householdSales by srViewModel.householdSalesState.collectAsStateWithLifecycle()
    val bakiEntries by srViewModel.bakiEntriesState.collectAsStateWithLifecycle()
    val personalEntries by srViewModel.personalEntriesState.collectAsStateWithLifecycle()
    val routePlans by srViewModel.routePlansState.collectAsStateWithLifecycle()
    val workers by srViewModel.workersState.collectAsStateWithLifecycle()
    val workerAttendance by srViewModel.workerAttendanceState.collectAsStateWithLifecycle()
    val activityLogs by srViewModel.activityLogsState.collectAsStateWithLifecycle()

    val user = (userUi as? UiState.Success)?.data
    val shops = (shopsUi as? UiState.Success)?.data.orEmpty()
    val transactions = (transactionsUi as? UiState.Success)?.data.orEmpty()

    var showQuickOrderFlow by rememberSaveable { mutableStateOf(false) }
    var quickOrderInitialShop by remember { mutableStateOf<ShopRecord?>(null) }
    var quickOrderStartInProducts by rememberSaveable { mutableStateOf(false) }
    var quickOrderInProductStep by rememberSaveable { mutableStateOf(false) }
    var activeOverlay by rememberSaveable { mutableStateOf(OverlayModule.NONE) }

    var showCollectionDialog by rememberSaveable { mutableStateOf(false) }
    var showDealerSaleDialog by rememberSaveable { mutableStateOf(false) }
    var showEditTargetDialog by rememberSaveable { mutableStateOf(false) }
    var showEditCommissionDialog by rememberSaveable { mutableStateOf(false) }
    var showCalculatorDialog by rememberSaveable { mutableStateOf(false) }
    var showNotificationsDialog by rememberSaveable { mutableStateOf(false) }
    var showAddShopDialog by rememberSaveable { mutableStateOf(false) }
    var showQuickCatalogAddDialog by rememberSaveable { mutableStateOf(false) }
    var editingQuickCatalogProductId by rememberSaveable { mutableStateOf<Long?>(null) }
    var quickActionType by remember { mutableStateOf<TxType?>(null) }
    var viewingMemoTx by remember { mutableStateOf<EggTransaction?>(null) }
    var sortByGps by rememberSaveable { mutableStateOf(true) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                srViewModel.exportBackupJson().onSuccess { json ->
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                        snackbarHostState.showSnackbar("অফলাইন ব্যাকআপ ফাইল সংরক্ষণ সম্পন্ন হয়েছে")
                    } catch (e: Exception) {
                        snackbarHostState.showSnackbar("ফাইল লিখতে সমস্যা হয়েছে")
                    }
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    if (!json.isNullOrBlank()) {
                        srViewModel.importBackupJson(json)
                    }
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("ব্যাকআপ ফাইল পড়া যায়নি")
                }
            }
        }
    }

    var pendingExcelCsv by remember { mutableStateOf<String?>(null) }
    val exportExcelCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val content = pendingExcelCsv
        pendingExcelCsv = null
        if (uri != null && !content.isNullOrEmpty()) {
            scope.launch {
                try {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(content.toByteArray(Charsets.UTF_8))
                    }
                    snackbarHostState.showSnackbar("এক্সেল ফাইল (CSV) সংরক্ষণ সম্পন্ন হয়েছে")
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("এক্সেল ফাইল সংরক্ষণ করা যায়নি")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }
    LaunchedEffect(Unit) {
        srViewModel.toastEvents.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    BackHandler(enabled = !showQuickOrderFlow && activeOverlay == OverlayModule.NONE && selectedTab != EggTab.HOME) {
        viewModel.selectTab(EggTab.HOME)
    }

    val openQuickOrder: (ShopRecord?, Boolean) -> Unit = { shop, startProducts ->
        quickOrderInitialShop = shop
        quickOrderStartInProducts = startProducts
        quickOrderInProductStep = startProducts
        activeOverlay = OverlayModule.NONE
        showQuickOrderFlow = true
    }

    val todayKey = remember { BengaliFormatters.todayDateKey() }
    val autoTodayCases = remember(transactions, todayKey) {
        transactions.filter { it.dateKey == todayKey && TxType.fromRaw(it.txType) == TxType.ORDER }
            .sumOf { it.casesCount }
    }
    val effectiveTodayCases = if (settings.manualCasesDateKey == todayKey && settings.manualCasesToday >= 0L) {
        settings.manualCasesToday
    } else {
        autoTodayCases
    }
    val caseCommissionEarned = SrCompanionCalculator.calculateCaseCommission(
        todayCases = effectiveTodayCases,
        threshold = settings.caseCommissionThreshold,
        ratePerCase = settings.caseCommissionRate
    )
    val lowStockCount = catalogProducts.count { it.isLowStock }
    val brokenUnsoldCount = brokenEggs.sumOf { it.remainingUnsoldQty }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (!showQuickOrderFlow) {
                FloatingActionButton(
                    onClick = { showCalculatorDialog = true },
                    shape = CircleShape,
                    containerColor = EggRed,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .size(58.dp)
                        .testTag("calculator_fab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Calculate,
                        contentDescription = "ক্যালকুলেটর",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        bottomBar = {
            if (!showQuickOrderFlow && activeOverlay == OverlayModule.NONE) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    val navItems = listOf(
                        EggTab.HOME to Icons.Rounded.Home,
                        EggTab.ROUTE to Icons.Rounded.LocationOn,
                        EggTab.ORDER to Icons.Rounded.ShoppingCart,
                        EggTab.PROFIT to Icons.AutoMirrored.Rounded.ShowChart,
                        EggTab.PROFILE to Icons.Rounded.Person
                    )
                    navItems.forEach { (tab, icon) ->
                        val selected = selectedTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.bnLabel,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(text = tab.bnLabel, style = MaterialTheme.typography.labelSmall)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EggRoyalBlue,
                                selectedTextColor = EggRoyalBlue,
                                indicatorColor = EggRoyalBlueSoft,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            if (showQuickOrderFlow) {
                QuickOrderFlowScreen(
                    user = user,
                    shops = shops,
                    transactions = transactions,
                    catalogProducts = catalogProducts,
                    remainingCapital = capitalSummary.remainingCapital,
                    initialShop = quickOrderInitialShop,
                    startInProductStep = quickOrderStartInProducts,
                    onProductStepChanged = { inProducts -> quickOrderInProductStep = inProducts },
                    onOpenCalculator = { showCalculatorDialog = true },
                    onOpenAddEggStock = { showQuickCatalogAddDialog = true },
                    onEditCatalogProduct = { dbId -> editingQuickCatalogProductId = dbId },
                    onOpenCapital = {
                        showQuickOrderFlow = false
                        activeOverlay = OverlayModule.CAPITAL
                    },
                    onOpenMonthlyReport = {
                        showQuickOrderFlow = false
                        activeOverlay = OverlayModule.REPORTS_AUDIT
                    },
                    onOpenAddShop = { showAddShopDialog = true },
                    onSubmitOrder = { shop, shopName, cases, loose, rate, paid, profit, _, note, productId ->
                        viewModel.createOrder(shop, shopName, cases, loose, rate, paid, profit, false, note)
                        srViewModel.recordOrderCatalogDeduction(productId, (cases * 30L) + loose, shopName)
                    },
                    onSubmitFullOrder = { shop, shopName, cases, loose, rate, customTotal, paid, profit, method, dateKey, note, productId ->
                        val computedTotal = kotlin.math.round(((cases * 30L + loose).toDouble() / 30.0) * rate.toDouble()).toLong()
                        val effectiveTotal = (customTotal ?: computedTotal).coerceAtLeast(0L)
                        viewModel.createOrder(
                            shop = shop,
                            shopNameInput = shopName,
                            cases = cases,
                            loosePieces = loose,
                            ratePerCase = rate,
                            paidAmount = paid,
                            profitAmount = profit,
                            isPendingOrder = false,
                            note = note,
                            customTotalAmount = effectiveTotal,
                            dateKey = dateKey,
                            paymentMethod = method
                        )
                        if (effectiveTotal > paid) {
                            srViewModel.recordOrderDueInBakiLedger(
                                shop = shop,
                                shopName = shopName,
                                dateKey = dateKey,
                                cases = cases,
                                loose = loose,
                                rate = rate,
                                totalAmount = effectiveTotal,
                                paidAmount = paid,
                                note = note
                            )
                        }
                        srViewModel.recordOrderCatalogDeduction(productId, (cases * 30L) + loose, shopName)
                    },
                    onClose = { showQuickOrderFlow = false }
                )
            } else if (activeOverlay != OverlayModule.NONE) {
                val businessName = user?.businessName ?: "Milon Fresh Egg Supply"
                when (activeOverlay) {
                    OverlayModule.CAPITAL -> CapitalDashboardScreen(
                        businessName = businessName,
                        summary = capitalSummary,
                        entries = capitalEntries,
                        auditLogs = capitalAuditLogs,
                        suppliers = suppliers,
                        purchases = farmPurchases,
                        onBack = { activeOverlay = OverlayModule.NONE },
                        onAddCapital = { isInitial, amount, dateKey, source, note, method ->
                            viewModel.addCapital(isInitial, amount, dateKey, source, note, method)
                        },
                        onAddCapitalExpense = { amount, dateKey, reason, note, method ->
                            viewModel.addCapitalExpense(amount, dateKey, reason, note, method)
                        },
                        onEditCapitalEntry = { id, amt, reason, note, method, dateKey ->
                            viewModel.editCapitalEntry(id, amt, reason, note, method, dateKey)
                        },
                        onDeleteCapitalEntry = { id -> viewModel.deleteCapitalEntry(id) },
                        onCreateFarmStockPurchase = { name, phone, chalan, cases, loose, poisha, paidNow, method, dateKey, note, onSuccess ->
                            viewModel.createFarmStockPurchase(name, phone, chalan, cases, loose, poisha, paidNow, method, dateKey, note, onSuccess)
                        },
                        onOpenFarmLedger = { activeOverlay = OverlayModule.SUPPLIER_LEDGER },
                        onOpenCashbook = { activeOverlay = OverlayModule.CASHBOOK },
                        onSyncPending = { viewModel.syncAllUnsent() },
                        onSyncCatalogEgg = { eggName, size, quality, img, pcs, purch, sale ->
                            srViewModel.syncCatalogAfterFarmStock(eggName, size, quality, img, pcs, purch, sale)
                        }
                    )

                    OverlayModule.FARM_STOCK, OverlayModule.SUPPLIER_LEDGER -> FarmStockAndSupplierScreen(
                        suppliers = suppliers,
                        purchases = farmPurchases,
                        capitalSummary = capitalSummary,
                        startOnLedger = activeOverlay == OverlayModule.SUPPLIER_LEDGER,
                        onBack = { activeOverlay = OverlayModule.NONE },
                        onCreateFarmStockPurchase = { name, phone, chalan, cases, loose, poisha, paidNow, method, dateKey, note, onSuccess ->
                            viewModel.createFarmStockPurchase(name, phone, chalan, cases, loose, poisha, paidNow, method, dateKey, note, onSuccess)
                        },
                        onRecordSupplierPayment = { supplierId, amount, chalanId, method, dateKey, note ->
                            viewModel.recordSupplierPayment(supplierId, amount, chalanId, method, dateKey, note)
                        },
                        onEditFarmPurchase = { id, cases, loose, poisha, chalan, dateKey, note ->
                            viewModel.editFarmStockPurchase(id, cases, loose, poisha, chalan, dateKey, note)
                        },
                        onDeleteFarmPurchase = { id -> viewModel.deleteFarmStockPurchase(id) },
                        onDeleteSupplier = { supId -> viewModel.deleteSupplier(supId) },
                        onOpenCapitalDashboard = { activeOverlay = OverlayModule.CAPITAL },
                        onSyncCatalogEgg = { eggName, size, quality, img, pcs, purch, sale ->
                            srViewModel.syncCatalogAfterFarmStock(eggName, size, quality, img, pcs, purch, sale)
                        }
                    )

                    OverlayModule.CASHBOOK -> CashbookScreen(
                        items = cashbookItems,
                        capitalSummary = capitalSummary,
                        onBack = { activeOverlay = OverlayModule.NONE }
                    )

                    OverlayModule.CATALOG, OverlayModule.GODOWN_VAN -> CatalogAndGodownScreen(
                        user = user,
                        products = catalogProducts,
                        movements = stockMovements,
                        remainingCapital = capitalSummary.remainingCapital,
                        initialTab = if (activeOverlay == OverlayModule.GODOWN_VAN) 1 else 0,
                        onBack = { activeOverlay = OverlayModule.NONE },
                        onOpenCapital = { activeOverlay = OverlayModule.CAPITAL },
                        onSaveProduct = { prod, exactCost -> srViewModel.saveProduct(prod, exactCost) },
                        onDeleteProduct = { srViewModel.deleteProduct(it) },
                        onAdjustProductStock = { id, delta, type, note ->
                            srViewModel.adjustProductStock(id, delta, type, note)
                        },
                        onTransferGodownVan = { toVan, cases, loose, note ->
                            srViewModel.transferGodownVan(toVan, cases, loose, note)
                        }
                    )

                    OverlayModule.BROKEN_DAMAGE -> BrokenAndDamageScreen(
                        products = catalogProducts,
                        brokenEggs = brokenEggs,
                        damageReturns = damageReturns,
                        onBack = { activeOverlay = OverlayModule.NONE },
                        onAddBroken = { prod, qty, loss, note -> srViewModel.addBrokenEgg(prod, qty, loss, note) },
                        onSellBroken = { qty, amt, note -> srViewModel.sellBrokenEggs(qty, amt, note) },
                        onSeparateSmall = { prod, qty, note -> srViewModel.separateSmallEggs(prod, qty, note) },
                        onAddDamageReturn = { type, prod, shop, qty, loss, note ->
                            srViewModel.addDamageReturn(type, prod, shop, qty, loss, note)
                        },
                        onDeleteBroken = { id -> srViewModel.deleteBrokenEgg(id) },
                        onDeleteDamageReturn = { id -> srViewModel.deleteDamageReturn(id) }
                    )

                    OverlayModule.HOUSEHOLD_SALES -> HouseholdSalesScreen(
                        products = catalogProducts,
                        sales = householdSales,
                        onBack = { activeOverlay = OverlayModule.NONE },
                        onAddSale = { name, phone, prod, qty, rate, paid, profit, note ->
                            srViewModel.addHouseholdSale(name, phone, prod, qty, rate, paid, profit, note)
                        },
                        onCollectDue = { id, amt -> srViewModel.collectHouseholdDue(id, amt) },
                        onDeleteSale = { id -> srViewModel.deleteHouseholdSale(id) }
                    )

                    OverlayModule.BAKI_LEDGER -> BakiLedgerScreen(
                        businessName = businessName,
                        shops = shops,
                        transactions = transactions,
                        bakiEntries = bakiEntries,
                        onBack = { activeOverlay = OverlayModule.NONE },
                        onCollectPayment = { shop, name, amt, note ->
                            viewModel.recordCollection(shop, name, amt, note) {
                                srViewModel.settleBakiForCollection(shop, name, amt)
                            }
                        },
                        onAddManualBaki = { shop, name, dateKey, cases, loose, rate, note ->
                            srViewModel.addManualBaki(shop, name, dateKey, cases, loose, rate, note)
                        },
                        onDialShop = { shop ->
                            srViewModel.logCallOrNote(ActivityCategory.CALL, shop.name, "দোকানে কল", shop.phone)
                        },
                        onUpdateShop = { id, name, route, phone, due ->
                            viewModel.updateShop(id, name, route, phone, due)
                        },
                        onDeleteShop = { shopId ->
                            viewModel.deleteShop(shopId) { deletedName ->
                                srViewModel.cleanupSrForDeletedShop(shopId, deletedName)
                            }
                        },
                        onDeleteBakiEntry = { entryId -> srViewModel.deleteBakiEntry(entryId) }
                    )

                    OverlayModule.MEMO_HISTORY -> MemoHistoryScreen(
                        businessName = businessName,
                        businessPhone = settings.businessPhone,
                        businessAddress = settings.businessAddress,
                        shops = shops,
                        transactions = transactions,
                        archivedMemoIds = settings.archivedMemoIds,
                        onBack = { activeOverlay = OverlayModule.NONE },
                        onArchivePaidMemos = { ids -> srViewModel.archivePaidMemos(ids) },
                        onEditTransaction = { id, shop, pcs, rate, total, paid, note, dateKey ->
                            viewModel.editTransaction(id, shop, pcs, rate, total, paid, note, dateKey)
                        },
                        onDeleteTransaction = { id -> viewModel.deleteTransaction(id) }
                    )

                    OverlayModule.PERSONAL_LEDGER -> PersonalLedgerScreen(
                        entries = personalEntries,
                        onBack = { activeOverlay = OverlayModule.NONE },
                        onAddEntry = { dir, name, phone, amt, note, dateKey ->
                            srViewModel.addPersonalEntry(dir, name, phone, amt, note, dateKey)
                        },
                        onSettlePartial = { id, amt -> srViewModel.settlePersonalPartial(id, amt) },
                        onToggleSettled = { id -> srViewModel.togglePersonalSettled(id) },
                        onDeleteEntry = { id -> srViewModel.deletePersonalEntry(id) }
                    )

                    OverlayModule.WORKER_SALARY -> WorkerSalaryScreen(
                        businessName = businessName,
                        workers = workers,
                        attendance = workerAttendance,
                        onBack = { activeOverlay = OverlayModule.NONE },
                        onSaveWorker = { srViewModel.saveWorker(it) },
                        onDeleteWorker = { srViewModel.deleteWorker(it) },
                        onMarkAttendance = { id, dateKey, status, note ->
                            srViewModel.markAttendance(id, dateKey, status, note)
                        }
                    )

                    OverlayModule.ROUTE_PLANNER -> RoutePlannerScreen(
                        shops = shops,
                        routePlans = routePlans,
                        onBack = { activeOverlay = OverlayModule.NONE },
                        onCreatePlan = { name, area, dateKey, chosen ->
                            srViewModel.createRoutePlan(name, area, dateKey, chosen)
                        },
                        onToggleVisited = { id -> srViewModel.toggleRouteShopVisited(id) },
                        onDeletePlan = { id -> srViewModel.deleteRoutePlan(id) },
                        onLogCall = { shop ->
                            srViewModel.logCallOrNote(ActivityCategory.CALL, shop.name, "রুট প্ল্যানার থেকে কল", shop.phone)
                        }
                    )

                    OverlayModule.REPORTS_AUDIT -> {
                        val audit = srViewModel.computeAuditReport(
                            user = user,
                            shops = shops,
                            transactions = transactions,
                            suppliers = suppliers,
                            farmPurchases = farmPurchases,
                            capitalEntries = capitalEntries
                        )
                        ReportsAndAuditScreen(
                            businessName = businessName,
                            businessAddress = settings.businessAddress,
                            businessPhone = settings.businessPhone,
                            user = user,
                            shops = shops,
                            suppliers = suppliers,
                            transactions = transactions,
                            brokenEggs = brokenEggs,
                            householdSales = householdSales,
                            activityLogs = activityLogs,
                            auditReport = audit,
                            onBack = { activeOverlay = OverlayModule.NONE },
                            onAddLog = { cat, title, detail -> srViewModel.logCallOrNote(cat, title, detail) },
                            onDeleteLog = { id -> srViewModel.deleteActivityLog(id) },
                            onExportExcelCsv = { fileName, csv ->
                                pendingExcelCsv = csv
                                exportExcelCsvLauncher.launch(fileName)
                            },
                            onRefresh = {
                                scope.launch {
                                    snackbarHostState.showSnackbar("রিপোর্ট হালনাগাদ হয়েছে")
                                }
                            },
                            onEditTransaction = { id, shop, pcs, rate, total, paid, note, dateKey ->
                                viewModel.editTransaction(id, shop, pcs, rate, total, paid, note, dateKey)
                            },
                            onDeleteTransaction = { id -> viewModel.deleteTransaction(id) }
                        )
                    }

                    OverlayModule.NONE -> Unit
                }
            } else {
                when (selectedTab) {
                    EggTab.HOME -> EggHomeScreen(
                        user = user,
                        metrics = metrics,
                        remainingCapital = capitalSummary.remainingCapital,
                        totalSupplierDue = capitalSummary.totalSupplierDue,
                        todayCasesTotal = effectiveTodayCases,
                        caseCommissionEarned = caseCommissionEarned,
                        lowStockCount = lowStockCount,
                        brokenUnsoldCount = brokenUnsoldCount,
                        darkTheme = darkTheme,
                        onToggleTheme = onToggleTheme,
                        onOpenNotifications = { showNotificationsDialog = true },
                        onOpenNewOrder = { openQuickOrder(null, false) },
                        onOpenDealerStock = { showDealerSaleDialog = true },
                        onOpenCapital = { activeOverlay = OverlayModule.CAPITAL },
                        onOpenFarmStock = { activeOverlay = OverlayModule.FARM_STOCK },
                        onOpenSupplierLedger = { activeOverlay = OverlayModule.SUPPLIER_LEDGER },
                        onOpenCashbook = { activeOverlay = OverlayModule.CASHBOOK },
                        onOpenShopsRoute = { viewModel.selectTab(EggTab.ROUTE) },
                        onOpenProfitTab = { viewModel.selectTab(EggTab.PROFIT) },
                        onOpenOrdersTab = { viewModel.selectTab(EggTab.ORDER) },
                        onOpenCollectionDialog = { showCollectionDialog = true },
                        onOpenQuickAction = { type -> quickActionType = type },
                        onEditMonthlyTarget = { showEditTargetDialog = true },
                        onOpenNearbyShops = {
                            sortByGps = true
                            viewModel.selectTab(EggTab.ROUTE)
                        },
                        onEditCaseCommission = { showEditCommissionDialog = true },
                        onOpenCatalog = { activeOverlay = OverlayModule.CATALOG },
                        onOpenGodownVan = { activeOverlay = OverlayModule.GODOWN_VAN },
                        onOpenBrokenDamage = { activeOverlay = OverlayModule.BROKEN_DAMAGE },
                        onOpenHouseholdSales = { activeOverlay = OverlayModule.HOUSEHOLD_SALES },
                        onOpenBakiLedger = { activeOverlay = OverlayModule.BAKI_LEDGER },
                        onOpenMemoHistory = { activeOverlay = OverlayModule.MEMO_HISTORY },
                        onOpenPersonalLedger = { activeOverlay = OverlayModule.PERSONAL_LEDGER },
                        onOpenWorkerSalary = { activeOverlay = OverlayModule.WORKER_SALARY },
                        onOpenRoutePlanner = { activeOverlay = OverlayModule.ROUTE_PLANNER },
                        onOpenReportsAudit = { activeOverlay = OverlayModule.REPORTS_AUDIT },
                        onEditTransaction = { id, shop, pcs, rate, total, paid, note, dateKey ->
                            viewModel.editTransaction(id, shop, pcs, rate, total, paid, note, dateKey)
                        },
                        onDeleteTransaction = { id -> viewModel.deleteTransaction(id) }
                    )

                    EggTab.ROUTE -> RouteTabScreen(
                        shops = shops,
                        sortByGps = sortByGps,
                        onToggleSortByGps = { sortByGps = !sortByGps },
                        onOpenAddShop = { showAddShopDialog = true },
                        onOpenNewOrder = { shop -> openQuickOrder(shop, true) },
                        onOpenCollection = { showCollectionDialog = true },
                        onOpenRoutePlanner = { activeOverlay = OverlayModule.ROUTE_PLANNER },
                        onUpdateShop = { id, name, route, phone, due ->
                            viewModel.updateShop(id, name, route, phone, due)
                        },
                        onDeleteShop = { shopId ->
                            viewModel.deleteShop(shopId) { deletedName ->
                                srViewModel.cleanupSrForDeletedShop(shopId, deletedName)
                            }
                        }
                    )

                    EggTab.ORDER -> OrderTabScreen(
                        transactions = transactions,
                        onOpenNewOrder = { openQuickOrder(null, false) },
                        onMarkDelivered = { tx -> viewModel.markOrderDelivered(tx) },
                        onOpenMemoHistory = { activeOverlay = OverlayModule.MEMO_HISTORY },
                        onViewMemo = { tx -> viewingMemoTx = tx },
                        onEditTransaction = { id, shop, pcs, rate, total, paid, note, dateKey ->
                            viewModel.editTransaction(id, shop, pcs, rate, total, paid, note, dateKey)
                        },
                        onDeleteTransaction = { id -> viewModel.deleteTransaction(id) }
                    )

                    EggTab.PROFIT -> ProfitTabScreen(
                        user = user,
                        metrics = metrics,
                        transactions = transactions,
                        onEditTarget = { showEditTargetDialog = true },
                        onOpenReportsAudit = { activeOverlay = OverlayModule.REPORTS_AUDIT }
                    )

                    EggTab.PROFILE -> ProfileTabScreen(
                        user = user,
                        businessPhone = settings.businessPhone,
                        businessAddress = settings.businessAddress,
                        darkTheme = darkTheme,
                        onToggleTheme = onToggleTheme,
                        onUpdateProfile = { name, role, business, phone, address ->
                            viewModel.updateProfile(name, role, business)
                            srViewModel.updateBusinessContact(phone, address)
                        },
                        onOpenDealerStock = { activeOverlay = OverlayModule.GODOWN_VAN },
                        onExportBackup = {
                            exportBackupLauncher.launch("MilonEggSupply_Backup_${BengaliFormatters.todayDateKey()}.json")
                        },
                        onImportBackup = {
                            importBackupLauncher.launch(arrayOf("application/json", "*/*"))
                        }
                    )
                }
            }
        }
    }

    if (showCollectionDialog) {
        CollectionDialog(
            shops = shops,
            onSaveCollection = { shop, customName, amount, note ->
                viewModel.recordCollection(shop, customName, amount, note) {
                    srViewModel.settleBakiForCollection(shop, customName, amount)
                }
            },
            onDismiss = { showCollectionDialog = false }
        )
    }

    if (showDealerSaleDialog) {
        val godownPcs = ((user?.godownCases ?: 0L) * 30L) + (user?.godownLoosePieces ?: 0L)
        DealerSaleDialog(
            products = catalogProducts,
            godownTotalPieces = godownPcs,
            onConfirmSale = { dealerName, dealerAddress, product, cases, loose, ratePerCase, totalAmount, paidAmount, profitAmount, method ->
                val totalPcs = (cases * 30L) + loose
                val matchedDealer = shops.firstOrNull { it.name.equals(dealerName, ignoreCase = true) }
                val noteSummary = buildString {
                    append("ডিলার বিক্রি: ")
                    append(product?.name ?: "ডিম")
                    append(" • ")
                    append(dealerAddress)
                    append(" • ")
                    append(method)
                }
                viewModel.createOrder(
                    shop = matchedDealer,
                    shopNameInput = dealerName,
                    cases = cases,
                    loosePieces = loose,
                    ratePerCase = ratePerCase,
                    paidAmount = paidAmount,
                    profitAmount = profitAmount,
                    isPendingOrder = false,
                    note = noteSummary,
                    customTotalAmount = totalAmount,
                    dateKey = todayKey,
                    paymentMethod = method,
                    shopRouteInput = dealerAddress
                )
                srViewModel.recordOrderCatalogDeduction(product?.id, totalPcs, dealerName)
                if (totalAmount > paidAmount) {
                    srViewModel.recordOrderDueInBakiLedger(
                        shop = matchedDealer,
                        shopName = dealerName,
                        dateKey = todayKey,
                        cases = cases,
                        loose = loose,
                        rate = ratePerCase,
                        totalAmount = totalAmount,
                        paidAmount = paidAmount,
                        note = noteSummary
                    )
                }
            },
            onDismiss = { showDealerSaleDialog = false }
        )
    }

    if (showEditTargetDialog) {
        EditTargetDialog(
            currentTarget = user?.monthlyProfitTarget ?: 50000L,
            onSave = { target -> viewModel.updateMonthlyTarget(target) },
            onDismiss = { showEditTargetDialog = false }
        )
    }

    if (showEditCommissionDialog) {
        CaseCommissionEditDialog(
            settings = settings,
            todayKey = todayKey,
            autoTodayCases = autoTodayCases,
            onSave = { rate, threshold, manualCases ->
                srViewModel.updateCaseCommission(rate, threshold, manualCases)
            },
            onDismiss = { showEditCommissionDialog = false }
        )
    }

    if (showCalculatorDialog) {
        EggCalculatorDialog(onDismiss = { showCalculatorDialog = false })
    }

    quickActionType?.let { type ->
        QuickActionEntryDialog(
            txType = type,
            onSave = { title, amount, pieces, note ->
                viewModel.recordQuickAction(type, title, amount, pieces, note)
            },
            onDismiss = { quickActionType = null }
        )
    }

    if (showAddShopDialog) {
        AddShopDialog(
            onAddShop = { name, routeName, phone, due, dist ->
                viewModel.addShop(name, routeName, phone, due, dist)
            },
            onDismiss = { showAddShopDialog = false }
        )
    }

    viewingMemoTx?.let { tx ->
        val matchedShop = shops.firstOrNull { it.id == tx.shopId || it.name.equals(tx.shopName, true) }
        val prevDue = ((matchedShop?.dueAmount ?: 0L) - tx.dueAmount).coerceAtLeast(0L)
        DigitalCashMemoDialog(
            businessName = user?.businessName ?: "Milon Fresh Egg Supply",
            businessPhone = settings.businessPhone,
            businessAddress = settings.businessAddress,
            tx = tx,
            previousDue = prevDue,
            onDismiss = { viewingMemoTx = null }
        )
    }

    val quickEditProduct = editingQuickCatalogProductId?.let { targetId ->
        catalogProducts.firstOrNull { it.id == targetId }
    }
    if (showQuickCatalogAddDialog || quickEditProduct != null) {
        CatalogProductDialog(
            initial = quickEditProduct,
            remainingCapital = capitalSummary.remainingCapital,
            onOpenCapital = {
                showQuickCatalogAddDialog = false
                editingQuickCatalogProductId = null
                showQuickOrderFlow = false
                activeOverlay = OverlayModule.CAPITAL
            },
            onSave = { product, exactCost ->
                srViewModel.saveProduct(product, exactCost)
                showQuickCatalogAddDialog = false
                editingQuickCatalogProductId = null
            },
            onDismiss = {
                showQuickCatalogAddDialog = false
                editingQuickCatalogProductId = null
            }
        )
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            shape = RoundedCornerShape(20.dp),
            title = { Text("আজকের রিমাইন্ডার") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "• অবশিষ্ট মূলধন: ${BengaliFormatters.formatTaka(capitalSummary.remainingCapital)}",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "• কালেকশন বাকি: ${BengaliFormatters.formatNumber(metrics.pendingCollectionCount.toLong())}টি দোকান (${
                            BengaliFormatters.formatTaka(metrics.pendingCollectionDueTotal)
                        })"
                    )
                    if (lowStockCount > 0) {
                        Text("• লো-স্টক সতর্কতা: ${BengaliFormatters.formatNumber(lowStockCount.toLong())}টি পণ্য", color = EggRed)
                    }
                    if (brokenUnsoldCount > 0L) {
                        Text("• বিক্রি বাকি ভাঙা ডিম: ${BengaliFormatters.formatNumber(brokenUnsoldCount)} পিস")
                    }
                    val dueSchedules = suppliers.mapNotNull { sup ->
                        com.example.model.SupplierPaymentScheduleHelper.computeScheduleForSupplier(sup, farmPurchases)
                    }.filter { it.dueAmount > 0L }
                    if (dueSchedules.isNotEmpty()) {
                        dueSchedules.take(3).forEach { sched ->
                            Text(
                                text = "• খামারি পেমেন্ট (${sched.supplierName}): ${sched.dueDateKey} (${sched.statusLabel})",
                                color = if (sched.urgency == com.example.model.ScheduleUrgency.OVERDUE ||
                                    sched.urgency == com.example.model.ScheduleUrgency.DUE_TODAY
                                ) EggRed else EggRoyalBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) { Text("ঠিক আছে") }
            }
        )
    }
}

@Composable
private fun CaseCommissionEditDialog(
    settings: AppSettingsRecord,
    todayKey: String,
    autoTodayCases: Long,
    onSave: (ratePerCase: Long, threshold: Long, manualCases: Long?) -> Unit,
    onDismiss: () -> Unit
) {
    var rateInput by remember { mutableStateOf(if (settings.caseCommissionRate > 0L) settings.caseCommissionRate.toString() else "") }
    var thresholdInput by remember { mutableStateOf(settings.caseCommissionThreshold.toString()) }
    var casesInput by remember {
        mutableStateOf(
            if (settings.manualCasesDateKey == todayKey && settings.manualCasesToday >= 0L) {
                settings.manualCasesToday.toString()
            } else ""
        )
    }

    val previewCases = casesInput.toLongOrNull() ?: autoTodayCases
    val previewThresh = thresholdInput.toLongOrNull() ?: 0L
    val previewRate = rateInput.toLongOrNull() ?: 0L
    val previewCommission = SrCompanionCalculator.calculateCaseCommission(previewCases, previewThresh, previewRate)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("কেস টার্গেট ও কমিশন এডিট") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = rateInput,
                    onValueChange = { rateInput = it.filter(Char::isDigit) },
                    label = { Text("প্রতি কেসে কমিশন (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = thresholdInput,
                    onValueChange = { thresholdInput = it.filter(Char::isDigit) },
                    label = { Text("কত কেস ফ্রি (তারপর কমিশন)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = casesInput,
                    onValueChange = { casesInput = it.filter(Char::isDigit) },
                    label = { Text("আজকের কেস (খালি রাখলে অটো: ${BengaliFormatters.formatNumber(autoTodayCases)})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "হিসাব: ${BengaliFormatters.formatNumber(previewCases)} − ${
                        BengaliFormatters.formatNumber(previewThresh)
                    } ফ্রি × ৳${BengaliFormatters.formatNumber(previewRate)} = ${
                        BengaliFormatters.formatTaka(previewCommission)
                    }",
                    style = MaterialTheme.typography.labelLarge,
                    color = EggEmerald,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    rateInput.toLongOrNull() ?: 0L,
                    thresholdInput.toLongOrNull() ?: 0L,
                    casesInput.toLongOrNull()
                )
                onDismiss()
            }) { Text("সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}
