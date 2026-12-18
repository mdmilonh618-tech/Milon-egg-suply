package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SrCompanionRepository
import com.example.model.AccountAuditReport
import com.example.model.ActivityCategory
import com.example.model.ActivityLogRecord
import com.example.model.AppSettingsRecord
import com.example.model.AttendanceStatus
import com.example.model.BakiLedgerRecord
import com.example.model.BengaliFormatters
import com.example.model.BrokenEggRecord
import com.example.model.CatalogProduct
import com.example.model.DamageReturnRecord
import com.example.model.DamageType
import com.example.model.EggSupplyUser
import com.example.model.EggTransaction
import com.example.model.FarmStockPurchase
import com.example.model.HouseholdSaleRecord
import com.example.model.PersonalDirection
import com.example.model.PersonalLedgerRecord
import com.example.model.RoutePlanWithShops
import com.example.model.ShopRecord
import com.example.model.SrCompanionCalculator
import com.example.model.StockMovementRecord
import com.example.model.StockMovementType
import com.example.model.SupplierProfile
import com.example.model.WorkerAttendanceRecord
import com.example.model.WorkerProfile
import com.example.model.CapitalEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val SR_TAG = "SrCompanionVM"
private const val SR_STOP_TIMEOUT_MS = 5000L

class SrCompanionViewModel(
    private val repository: SrCompanionRepository
) : ViewModel() {

    val settingsState: StateFlow<AppSettingsRecord> = repository.observeSettings()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "settings", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), AppSettingsRecord())

    val catalogProductsState: StateFlow<List<CatalogProduct>> = repository.observeCatalogProducts()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "catalog", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    val stockMovementsState: StateFlow<List<StockMovementRecord>> = repository.observeStockMovements()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "movements", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    val brokenEggsState: StateFlow<List<BrokenEggRecord>> = repository.observeBrokenEggs()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "broken", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    val damageReturnsState: StateFlow<List<DamageReturnRecord>> = repository.observeDamageReturns()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "damage", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    val householdSalesState: StateFlow<List<HouseholdSaleRecord>> = repository.observeHouseholdSales()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "household", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    val bakiEntriesState: StateFlow<List<BakiLedgerRecord>> = repository.observeBakiEntries()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "baki", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    val personalEntriesState: StateFlow<List<PersonalLedgerRecord>> = repository.observePersonalEntries()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "personal", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    val routePlansState: StateFlow<List<RoutePlanWithShops>> = repository.observeRoutePlansWithShops()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "routes", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    val workersState: StateFlow<List<WorkerProfile>> = repository.observeWorkers()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "workers", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    val workerAttendanceState: StateFlow<List<WorkerAttendanceRecord>> = repository.observeWorkerAttendance()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "attendance", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    val activityLogsState: StateFlow<List<ActivityLogRecord>> = repository.observeActivityLogs()
        .catch { e -> if (e is CancellationException) throw e else Log.w(SR_TAG, "logs", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SR_STOP_TIMEOUT_MS), emptyList())

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultsSeeded()
        }
    }

    fun updateBusinessContact(phone: String, address: String) {
        viewModelScope.launch {
            repository.updateBusinessContact(phone, address)
        }
    }

    fun updateCaseCommission(ratePerCase: Long, threshold: Long, manualCasesToday: Long?) {
        viewModelScope.launch {
            repository.updateCaseCommissionSettings(ratePerCase, threshold, manualCasesToday)
                .onSuccess { _toastEvents.tryEmit("কেস কমিশন সেটিংস সংরক্ষণ হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "আপডেট ব্যর্থ হয়েছে") }
        }
    }

    fun saveProduct(product: CatalogProduct, exactAddedCost: Long? = null) {
        viewModelScope.launch {
            repository.upsertCatalogProduct(
                product = product,
                deductCapitalForAddedStock = true,
                exactAddedCost = exactAddedCost
            )
                .onSuccess { _toastEvents.tryEmit("ডিম স্টক ও হিসাব সংরক্ষণ হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "পণ্য সংরক্ষণ ব্যর্থ") }
        }
    }

    fun deleteProduct(id: Long) {
        viewModelScope.launch {
            repository.deleteCatalogProduct(id)
                .onSuccess { _toastEvents.tryEmit("পণ্য মুছে ফেলা হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "মুছতে ব্যর্থ") }
        }
    }

    fun adjustProductStock(productId: Long, addPieces: Long, type: StockMovementType, note: String) {
        viewModelScope.launch {
            repository.adjustProductStock(productId, addPieces, type, note)
                .onSuccess { _toastEvents.tryEmit("স্টক আপডেট হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "স্টক আপডেট ব্যর্থ") }
        }
    }

    fun recordOrderCatalogDeduction(productId: Long?, totalPieces: Long, shopName: String) {
        if (productId == null || totalPieces <= 0L) return
        viewModelScope.launch {
            repository.adjustProductStock(
                productId = productId,
                addPieces = -totalPieces,
                movementType = StockMovementType.OUT,
                note = "অর্ডার: $shopName"
            )
        }
    }

    fun syncCatalogAfterFarmStock(
        name: String,
        eggSize: String,
        eggQuality: String,
        imagePath: String,
        addedPieces: Long,
        purchasePerCase: Long,
        wholesalePerCase: Long
    ) {
        if (addedPieces <= 0L) return
        viewModelScope.launch {
            repository.syncCatalogAfterFarmStock(
                name = name,
                eggSize = eggSize,
                eggQuality = eggQuality,
                imagePath = imagePath,
                addedPieces = addedPieces,
                purchasePerCase = purchasePerCase,
                wholesalePerCase = wholesalePerCase
            )
        }
    }

    fun transferGodownVan(toVan: Boolean, cases: Long, loose: Long, note: String) {
        viewModelScope.launch {
            repository.transferGodownVanStock(toVan, cases, loose, note)
                .onSuccess {
                    _toastEvents.tryEmit(
                        if (toVan) "গোডাউন থেকে ভ্যানে স্টক ট্রান্সফার হয়েছে"
                        else "ভ্যান থেকে গোডাউনে স্টক ফেরত এসেছে"
                    )
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "ট্রান্সফার ব্যর্থ") }
        }
    }

    fun addBrokenEgg(product: CatalogProduct?, qty: Long, costLoss: Long, note: String) {
        viewModelScope.launch {
            repository.recordBrokenEgg(product, qty, costLoss, note)
                .onSuccess { _toastEvents.tryEmit("ভাঙা ডিমের হিসাব সংরক্ষণ হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "সংরক্ষণ ব্যর্থ") }
        }
    }

    fun sellBrokenEggs(qty: Long, saleAmount: Long, note: String) {
        viewModelScope.launch {
            repository.sellBrokenEggsFifo(qty, saleAmount, note)
                .onSuccess { _toastEvents.tryEmit("ভাঙা ডিম বিক্রি (FIFO) সংরক্ষণ হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "বিক্রি সংরক্ষণ ব্যর্থ") }
        }
    }

    fun separateSmallEggs(product: CatalogProduct?, qty: Long, note: String) {
        viewModelScope.launch {
            repository.separateSmallEggs(product, qty, note)
                .onSuccess { _toastEvents.tryEmit("ছোট ডিম আলাদা করা হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "আলাদা করা ব্যর্থ") }
        }
    }

    fun addDamageReturn(
        type: DamageType,
        product: CatalogProduct?,
        shopName: String,
        qty: Long,
        lossAmount: Long,
        note: String
    ) {
        viewModelScope.launch {
            repository.addDamageReturn(type, product, shopName, qty, lossAmount, note)
                .onSuccess { _toastEvents.tryEmit("${type.bnLabel} রেকর্ড সংরক্ষণ হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "সংরক্ষণ ব্যর্থ") }
        }
    }

    fun deleteBrokenEgg(id: Long) {
        viewModelScope.launch {
            repository.deleteBrokenEgg(id)
                .onSuccess { _toastEvents.tryEmit("ভাঙা ডিমের রেকর্ড মুছে স্টক ফেরত এসেছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "মুছতে ব্যর্থ") }
        }
    }

    fun deleteDamageReturn(id: Long) {
        viewModelScope.launch {
            repository.deleteDamageReturn(id)
                .onSuccess { _toastEvents.tryEmit("ড্যামেজ/রিটার্ন রেকর্ড মুছে স্টক ফেরত এসেছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "মুছতে ব্যর্থ") }
        }
    }

    fun addHouseholdSale(
        customerName: String,
        phone: String,
        product: CatalogProduct?,
        qty: Long,
        unitRate: Long,
        paidAmount: Long,
        profitAmount: Long,
        note: String
    ) {
        viewModelScope.launch {
            repository.addHouseholdSale(customerName, phone, product, qty, unitRate, paidAmount, profitAmount, note)
                .onSuccess { _toastEvents.tryEmit("খুচরা বিক্রি সংরক্ষণ হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "বিক্রি সংরক্ষণ ব্যর্থ") }
        }
    }

    fun collectHouseholdDue(saleId: Long, amount: Long) {
        viewModelScope.launch {
            repository.collectHouseholdDue(saleId, amount)
                .onSuccess { _toastEvents.tryEmit("খুচরা বাকি আদায় হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "আদায় ব্যর্থ") }
        }
    }

    fun deleteHouseholdSale(saleId: Long) {
        viewModelScope.launch {
            repository.deleteHouseholdSale(saleId)
                .onSuccess { _toastEvents.tryEmit("খুচরা বিক্রি মুছে স্টক ফেরত এসেছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "মুছতে ব্যর্থ") }
        }
    }

    fun addManualBaki(
        shop: ShopRecord?,
        customName: String,
        dateKey: String,
        cases: Long,
        loose: Long,
        rate: Long,
        note: String
    ) {
        viewModelScope.launch {
            repository.addManualBakiEntry(shop, customName, dateKey, cases, loose, rate, note)
                .onSuccess { _toastEvents.tryEmit("বাকি এন্ট্রি যোগ হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "বাকি যোগ ব্যর্থ") }
        }
    }

    fun recordOrderDueInBakiLedger(
        shop: ShopRecord?,
        shopName: String,
        dateKey: String,
        cases: Long,
        loose: Long,
        rate: Long,
        totalAmount: Long,
        paidAmount: Long,
        note: String
    ) {
        viewModelScope.launch {
            repository.recordOrderDueInBakiLedger(
                shop = shop,
                shopName = shopName,
                dateKey = dateKey,
                casesCount = cases,
                loosePieces = loose,
                ratePerCase = rate,
                totalAmount = totalAmount,
                paidAmount = paidAmount,
                note = note
            )
        }
    }

    fun settleBakiForCollection(shop: ShopRecord?, shopName: String, collectedAmount: Long) {
        if (collectedAmount <= 0L) return
        viewModelScope.launch {
            repository.settleBakiEntriesForCollection(
                shopId = shop?.id?.toLongOrNull(),
                shopName = shop?.name ?: shopName,
                collectedAmount = collectedAmount
            )
        }
    }

    fun deleteBakiEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deleteBakiEntry(entryId)
                .onSuccess { _toastEvents.tryEmit("বাকি এন্ট্রি স্থায়ীভাবে মুছে ফেলা হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "বাকি এন্ট্রি মোছা যায়নি") }
        }
    }

    fun cleanupSrForDeletedShop(shopId: Long, shopName: String) {
        viewModelScope.launch {
            repository.cleanupSrForDeletedShop(shopId, shopName)
        }
    }

    fun addPersonalEntry(
        direction: PersonalDirection,
        personName: String,
        phone: String,
        amount: Long,
        note: String,
        dateKey: String
    ) {
        viewModelScope.launch {
            repository.addPersonalEntry(direction, personName, phone, amount, note, dateKey)
                .onSuccess { _toastEvents.tryEmit("ব্যক্তিগত হিসাব সংরক্ষণ হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "সংরক্ষণ ব্যর্থ") }
        }
    }

    fun settlePersonalPartial(entryId: Long, amount: Long) {
        viewModelScope.launch {
            repository.recordPersonalSettlement(entryId, amount)
                .onSuccess { _toastEvents.tryEmit("আংশিক জমা সংরক্ষণ হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "জমা ব্যর্থ") }
        }
    }

    fun togglePersonalSettled(entryId: Long) {
        viewModelScope.launch { repository.togglePersonalSettled(entryId) }
    }

    fun deletePersonalEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deletePersonalEntry(entryId)
                .onSuccess { _toastEvents.tryEmit("হিসাব মুছে ফেলা হয়েছে") }
        }
    }

    fun createRoutePlan(name: String, area: String, dateKey: String, shops: List<ShopRecord>) {
        viewModelScope.launch {
            repository.createRoutePlan(name, area, dateKey, shops)
                .onSuccess { _toastEvents.tryEmit("নতুন রুট প্ল্যান তৈরি হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "তৈরি ব্যর্থ") }
        }
    }

    fun toggleRouteShopVisited(planShopId: Long) {
        viewModelScope.launch { repository.toggleRouteShopVisited(planShopId) }
    }

    fun addShopToRoutePlan(planId: Long, shop: ShopRecord) {
        viewModelScope.launch {
            repository.addShopToRoutePlan(planId, shop)
                .onSuccess { _toastEvents.tryEmit("দোকান রুটে যোগ হয়েছে") }
        }
    }

    fun deleteRoutePlan(planId: Long) {
        viewModelScope.launch {
            repository.deleteRoutePlan(planId)
                .onSuccess { _toastEvents.tryEmit("রুট প্ল্যান মুছে ফেলা হয়েছে") }
        }
    }

    fun saveWorker(worker: WorkerProfile) {
        viewModelScope.launch {
            repository.saveWorker(worker)
                .onSuccess { _toastEvents.tryEmit("কর্মীর তথ্য সংরক্ষণ হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "সংরক্ষণ ব্যর্থ") }
        }
    }

    fun deleteWorker(workerId: Long) {
        viewModelScope.launch {
            repository.deleteWorker(workerId)
                .onSuccess { _toastEvents.tryEmit("কর্মী মুছে ফেলা হয়েছে") }
        }
    }

    fun markAttendance(workerId: Long, dateKey: String, status: AttendanceStatus, note: String = "") {
        viewModelScope.launch {
            repository.markWorkerAttendance(workerId, dateKey, status, note)
                .onSuccess { _toastEvents.tryEmit("হাজিরা: ${status.bnLabel} সেভ হয়েছে") }
        }
    }

    fun logCallOrNote(category: ActivityCategory, title: String, detail: String, phone: String = "") {
        viewModelScope.launch {
            repository.logActivity(category, title, detail, phone)
        }
    }

    fun deleteActivityLog(id: Long) {
        viewModelScope.launch { repository.deleteActivityLog(id) }
    }

    fun archivePaidMemos(memoIds: List<Long>) {
        viewModelScope.launch {
            repository.archivePaidMemos(memoIds)
                .onSuccess { count ->
                    _toastEvents.tryEmit(
                        if (count > 0) "${BengaliFormatters.formatNumber(count.toLong())}টি পরিশোধিত মেমো আর্কাইভ হয়েছে"
                        else "কোনো নতুন পরিশোধিত মেমো নেই"
                    )
                }
        }
    }

    suspend fun exportBackupJson(): Result<String> = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            repository.importBackupJson(json)
                .onSuccess { msg -> _toastEvents.tryEmit(msg) }
                .onFailure { _toastEvents.tryEmit("ব্যাকআপ ফাইল সঠিক নয়: ${it.localizedMessage ?: ""}") }
        }
    }

    fun computeAuditReport(
        user: EggSupplyUser?,
        shops: List<ShopRecord>,
        transactions: List<EggTransaction>,
        suppliers: List<SupplierProfile>,
        farmPurchases: List<FarmStockPurchase>,
        capitalEntries: List<CapitalEntry>
    ): AccountAuditReport {
        val godownPcs = ((user?.godownCases ?: 0L) * 30L) + (user?.godownLoosePieces ?: 0L)
        val vanPcs = ((user?.vanCases ?: 0L) * 30L) + (user?.vanLoosePieces ?: 0L)
        return SrCompanionCalculator.runAccountAudit(
            godownTotalPieces = godownPcs,
            vanTotalPieces = vanPcs,
            shops = shops,
            transactions = transactions,
            bakiEntries = bakiEntriesState.value,
            suppliers = suppliers,
            farmPurchases = farmPurchases,
            capitalEntries = capitalEntries,
            brokenEggs = brokenEggsState.value
        )
    }
}
