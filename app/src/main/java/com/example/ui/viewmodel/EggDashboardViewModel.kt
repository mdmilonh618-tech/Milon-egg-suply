package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CapitalRepository
import com.example.data.EggLocalDatabase
import com.example.data.EggSupplyDao
import com.example.data.EggSupplyRepository
import com.example.model.BengaliFormatters
import com.example.model.CapitalAuditLog
import com.example.model.CapitalDirection
import com.example.model.CapitalEntry
import com.example.model.CapitalEntryType
import com.example.model.CapitalPeriodReport
import com.example.model.CapitalSummaryMetrics
import com.example.model.CashbookItem
import com.example.model.EggSupplyUser
import com.example.model.EggTab
import com.example.model.EggTransaction
import com.example.model.FarmStockPurchase
import com.example.model.ShopRecord
import com.example.model.SupplierProfile
import com.example.model.TxStatus
import com.example.model.TxType
import com.example.model.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "EggDashboardVM"
private const val STOP_TIMEOUT_MS = 5000L

data class HomeDashboardMetrics(
    val todaySales: Long = 0L,
    val todayCollection: Long = 0L,
    val todayDue: Long = 0L,
    val todayProfit: Long = 0L,
    val monthProfitEarned: Long = 0L,
    val unsyncedCount: Int = 0,
    val pendingCollectionCount: Int = 0,
    val pendingCollectionDueTotal: Long = 0L,
    val pendingOrderCount: Int = 0,
    val todayActivities: List<EggTransaction> = emptyList()
)

class EggDashboardViewModel(
    private val repository: EggSupplyRepository,
    private val capitalRepository: CapitalRepository,
    private val roomDb: EggLocalDatabase? = null,
    private val dao: EggSupplyDao? = null
) : ViewModel() {

    val userState: StateFlow<UiState<EggSupplyUser?>> =
        repository.observeUser()
            .map<EggSupplyUser?, UiState<EggSupplyUser?>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing user", error)
                emit(UiState.Error(error.message ?: "প্রোফাইল লোড করা যায়নি"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val shopsState: StateFlow<UiState<List<ShopRecord>>> =
        repository.observeShops()
            .map<List<ShopRecord>, UiState<List<ShopRecord>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing shops", error)
                emit(UiState.Error(error.message ?: "দোকান তালিকা লোড করা যায়নি"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val transactionsState: StateFlow<UiState<List<EggTransaction>>> =
        repository.observeTransactions()
            .map<List<EggTransaction>, UiState<List<EggTransaction>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing transactions", error)
                emit(UiState.Error(error.message ?: "হিসাব লোড করা যায়নি"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val capitalEntriesState: StateFlow<List<CapitalEntry>> =
        capitalRepository.observeCapitalEntries()
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing capital entries", error)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val suppliersState: StateFlow<List<SupplierProfile>> =
        capitalRepository.observeSuppliers()
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing suppliers", error)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val farmPurchasesState: StateFlow<List<FarmStockPurchase>> =
        capitalRepository.observeFarmStockPurchases()
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing farm purchases", error)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val capitalAuditLogsState: StateFlow<List<CapitalAuditLog>> =
        capitalRepository.observeAuditLogs()
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing audit logs", error)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val capitalSummary: StateFlow<CapitalSummaryMetrics> =
        combine(capitalEntriesState, suppliersState) { entries, suppliers ->
            val active = entries.filter { !it.isDeleted }
            val initialCap = active
                .filter { it.entryType == CapitalEntryType.INITIAL }
                .sumOf { it.amount }
            val addedCap = active
                .filter { it.entryType == CapitalEntryType.ADDITION }
                .sumOf { it.amount }
            val farmPaid = active
                .filter { it.entryType == CapitalEntryType.FARM_PAYMENT }
                .sumOf { it.amount }
            val otherExp = active
                .filter { it.entryType == CapitalEntryType.OTHER_EXPENSE }
                .sumOf { it.amount }
            val totalSpent = farmPaid + otherExp
            val remaining = initialCap + addedCap - totalSpent
            val totalDue = suppliers.sumOf { it.dueAmount }
            val pendingSync = active.count { it.syncStatus != "SYNCED" }

            CapitalSummaryMetrics(
                totalInitialCapital = initialCap,
                totalAddedCapital = addedCap,
                totalFarmPayments = farmPaid,
                totalOtherCapitalExpenses = otherExp,
                totalCapitalSpent = totalSpent,
                remainingCapital = remaining,
                totalSupplierDue = totalDue,
                pendingSyncCount = pendingSync
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = CapitalSummaryMetrics()
        )

    val cashbookItems: StateFlow<List<CashbookItem>> =
        combine(transactionsState, capitalEntriesState) { txsUi, capEntries ->
            val txs = (txsUi as? UiState.Success)?.data.orEmpty()
            val txCashItems = txs.mapNotNull { tx ->
                val type = TxType.fromRaw(tx.txType)
                when (type) {
                    TxType.ORDER, TxType.COLLECTION -> {
                        if (tx.paidAmount <= 0L) null
                        else CashbookItem(
                            uniqueKey = "tx_${tx.id}",
                            title = tx.shopName,
                            subtitle = "${type.bnTitle} • ${tx.note ?: "নগদ আদায়"}",
                            amount = tx.paidAmount,
                            isInflow = true,
                            categoryLabel = type.bnTitle,
                            referenceCode = "ORD-${tx.id}",
                            dateKey = tx.dateKey,
                            timestampMillis = tx.createdAtMillis
                        )
                    }

                    TxType.EXPENSE, TxType.BROKEN_EGG -> {
                        if (tx.totalAmount <= 0L) null
                        else CashbookItem(
                            uniqueKey = "tx_${tx.id}",
                            title = tx.shopName,
                            subtitle = tx.note ?: type.bnTitle,
                            amount = tx.totalAmount,
                            isInflow = false,
                            categoryLabel = type.bnTitle,
                            referenceCode = "EXP-${tx.id}",
                            dateKey = tx.dateKey,
                            timestampMillis = tx.createdAtMillis
                        )
                    }

                    // Dealer stock & Memo don't duplicate capital_entries
                    TxType.DEALER_STOCK, TxType.MEMO -> null
                }
            }

            val capCashItems = capEntries
                .filter { !it.isDeleted && !it.idempotencyKey.startsWith("sales_cap_") }
                .map { entry ->
                CashbookItem(
                    uniqueKey = "cap_${entry.id}",
                    title = entry.supplierName.ifBlank { entry.sourceOrReason },
                    subtitle = buildString {
                        append(entry.entryType.bnLabel)
                        if (entry.chalanNumber.isNotBlank()) append(" • চালান ${entry.chalanNumber}")
                        if (entry.note.isNotBlank()) append(" • ${entry.note}")
                    },
                    amount = entry.amount,
                    isInflow = entry.direction == CapitalDirection.IN,
                    categoryLabel = entry.entryType.bnLabel,
                    referenceCode = entry.referenceCode,
                    dateKey = entry.dateKey,
                    timestampMillis = entry.timestampMillis
                )
            }

            (txCashItems + capCashItems).sortedByDescending { it.timestampMillis }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList()
        )

    val homeMetrics: StateFlow<HomeDashboardMetrics> =
        combine(shopsState, transactionsState, capitalEntriesState) { shopsUi, txsUi, _ ->
            val shops = (shopsUi as? UiState.Success)?.data.orEmpty()
            val txs = (txsUi as? UiState.Success)?.data.orEmpty()
            computeHomeMetrics(
                shops = shops,
                txs = txs,
                todayKey = BengaliFormatters.todayDateKey(),
                monthKey = BengaliFormatters.currentMonthKey()
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = HomeDashboardMetrics()
        )

    companion object {
        fun computeHomeMetrics(
            shops: List<ShopRecord>,
            txs: List<EggTransaction>,
            todayKey: String = BengaliFormatters.todayDateKey(),
            monthKey: String = BengaliFormatters.currentMonthKey()
        ): HomeDashboardMetrics {
            val todayTxs = txs.filter { it.dateKey == todayKey }
            val monthTxs = txs.filter { it.monthKey == monthKey }

            val todaySales = todayTxs
                .filter { TxType.fromRaw(it.txType) == TxType.ORDER }
                .sumOf { it.totalAmount }

            // শুধুমাত্র বকেয়া আদায় (COLLECTION) কালেকশনে যোগ হবে; সরাসরি বিক্রি (ORDER) নয়
            val todayCollection = todayTxs
                .filter { TxType.fromRaw(it.txType) == TxType.COLLECTION }
                .sumOf { it.paidAmount }

            val todayDue = todayTxs
                .filter { TxType.fromRaw(it.txType) == TxType.ORDER }
                .sumOf { it.dueAmount }

            val todayProfit = todayTxs.sumOf { it.profitAmount }
            val monthProfitEarned = monthTxs.sumOf { it.profitAmount }

            val dueShops = shops.filter { it.dueAmount > 0L }
            val pendingCollectionCount = dueShops.size
            val pendingCollectionDueTotal = dueShops.sumOf { it.dueAmount }

            return HomeDashboardMetrics(
                todaySales = todaySales,
                todayCollection = todayCollection,
                todayDue = todayDue,
                todayProfit = todayProfit,
                monthProfitEarned = monthProfitEarned,
                unsyncedCount = 0,
                pendingCollectionCount = pendingCollectionCount,
                pendingCollectionDueTotal = pendingCollectionDueTotal,
                pendingOrderCount = 0,
                todayActivities = todayTxs
            )
        }
    }

    private val _selectedTab = MutableStateFlow(EggTab.HOME)
    val selectedTab: StateFlow<EggTab> = _selectedTab.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserInitialized()
        }
    }

    private fun triggerAutoCloudSync() {
        // Local-only mode: all records are persisted immediately in Room
    }

    fun selectTab(tab: EggTab) {
        _selectedTab.value = tab
    }

    fun updateMonthlyTarget(newTarget: Long) {
        viewModelScope.launch {
            repository.updateMonthlyTarget(newTarget)
                .onSuccess {
                    _toastEvents.tryEmit("মাসিক লাভের টার্গেট আপডেট হয়েছে")
                    triggerAutoCloudSync()
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "আপডেট ব্যর্থ হয়েছে") }
        }
    }

    fun updateProfile(displayName: String, roleTitle: String, businessName: String) {
        viewModelScope.launch {
            repository.updateProfile(displayName, roleTitle, businessName)
                .onSuccess {
                    _toastEvents.tryEmit("প্রোফাইল সংরক্ষণ হয়েছে")
                    triggerAutoCloudSync()
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "সংরক্ষণ ব্যর্থ হয়েছে") }
        }
    }

    fun addDealerStock(cases: Long, pieces: Long, dealerName: String, totalCost: Long) {
        viewModelScope.launch {
            repository.addDealerStock(cases, pieces, dealerName, totalCost)
                .onSuccess {
                    _toastEvents.tryEmit("গোডাউনে স্টক যোগ হয়েছে")
                    triggerAutoCloudSync()
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "স্টক যোগ ব্যর্থ হয়েছে") }
        }
    }

    fun addShop(name: String, routeName: String, phone: String, dueAmount: Long, distanceMeters: Long) {
        viewModelScope.launch {
            repository.addShop(name, routeName, phone, dueAmount, distanceMeters)
                .onSuccess {
                    _toastEvents.tryEmit("নতুন দোকান যোগ হয়েছে")
                    triggerAutoCloudSync()
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "দোকান যোগ করা যায়নি") }
        }
    }

    fun updateShop(
        shopId: Long,
        name: String,
        routeName: String,
        phone: String,
        dueAmount: Long
    ) {
        viewModelScope.launch {
            repository.updateShop(shopId, name, routeName, phone, dueAmount)
                .onSuccess { _toastEvents.tryEmit("দোকানের তথ্য আপডেট হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "দোকান আপডেট ব্যর্থ হয়েছে") }
        }
    }

    fun deleteShop(shopId: Long, onDeleted: (String) -> Unit = {}) {
        viewModelScope.launch {
            val shopName = (shopsState.value as? UiState.Success)?.data
                ?.firstOrNull { it.id == shopId.toString() }?.name.orEmpty()
            repository.deleteShop(shopId)
                .onSuccess {
                    onDeleted(shopName)
                    _toastEvents.tryEmit("দোকান স্থায়ীভাবে মুছে ফেলা হয়েছে")
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "দোকান মোছা যায়নি") }
        }
    }

    fun editTransaction(
        txId: Long,
        shopName: String,
        piecesCount: Long,
        ratePerCase: Long,
        totalAmount: Long,
        paidAmount: Long,
        note: String,
        dateKey: String
    ) {
        viewModelScope.launch {
            val existingProfit = (transactionsState.value as? UiState.Success)?.data
                ?.firstOrNull { it.id == txId.toString() }?.profitAmount ?: 0L
            repository.editTransaction(
                txId = txId,
                shopName = shopName,
                cases = piecesCount / 30L,
                loosePieces = piecesCount % 30L,
                ratePerCase = ratePerCase,
                totalAmount = totalAmount,
                paidAmount = paidAmount,
                profitAmount = existingProfit,
                note = note,
                dateKey = dateKey
            ).onSuccess {
                _toastEvents.tryEmit("হিসাব সফলভাবে আপডেট হয়েছে")
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "হিসাব আপডেট ব্যর্থ হয়েছে")
            }
        }
    }

    fun deleteTransaction(txId: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(txId)
                .onSuccess { _toastEvents.tryEmit("হিসাব স্থায়ীভাবে মুছে ফেলা হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "হিসাব মোছা যায়নি") }
        }
    }

    fun createOrder(
        shop: ShopRecord?,
        shopNameInput: String,
        cases: Long,
        loosePieces: Long,
        ratePerCase: Long,
        paidAmount: Long,
        profitAmount: Long,
        isPendingOrder: Boolean,
        note: String,
        customTotalAmount: Long? = null,
        dateKey: String = BengaliFormatters.todayDateKey(),
        paymentMethod: String = "নগদ",
        shopRouteInput: String = "অর্ডার বাকি"
    ) {
        viewModelScope.launch {
            repository.createOrder(
                shop = shop,
                shopNameInput = shopNameInput,
                cases = cases,
                loosePieces = loosePieces,
                ratePerCase = ratePerCase,
                paidAmount = paidAmount,
                profitAmount = profitAmount,
                isPendingOrder = isPendingOrder,
                note = note,
                customTotalAmount = customTotalAmount,
                dateKey = dateKey,
                paymentMethod = paymentMethod,
                shopRouteInput = shopRouteInput
            ).onSuccess {
                _toastEvents.tryEmit("নতুন অর্ডার সফলভাবে কাটা হয়েছে")
                triggerAutoCloudSync()
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "অর্ডার সংরক্ষণ ব্যর্থ হয়েছে")
            }
        }
    }

    fun recordCollection(
        shop: ShopRecord?,
        shopNameInput: String,
        amount: Long,
        note: String,
        onSettled: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.recordCollection(shop, shopNameInput, amount, note)
                .onSuccess {
                    onSettled()
                    _toastEvents.tryEmit("কালেকশন যোগ হয়েছে ও বকেয়া পরিশোধ আপডেট হয়েছে")
                    triggerAutoCloudSync()
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "কালেকশন ব্যর্থ হয়েছে") }
        }
    }

    fun recordQuickAction(txType: TxType, title: String, amount: Long, piecesCount: Long = 0L, note: String = "") {
        viewModelScope.launch {
            repository.recordQuickAction(txType, title, amount, piecesCount, note)
                .onSuccess {
                    _toastEvents.tryEmit("${txType.bnTitle} সংরক্ষণ হয়েছে")
                    triggerAutoCloudSync()
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "হিসাব সংরক্ষণ ব্যর্থ হয়েছে") }
        }
    }

    fun markOrderDelivered(tx: EggTransaction) {
        viewModelScope.launch {
            repository.markOrderDelivered(tx)
                .onSuccess {
                    _toastEvents.tryEmit("অর্ডার ডেলিভারি সম্পন্ন হয়েছে")
                    triggerAutoCloudSync()
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "আপডেট ব্যর্থ হয়েছে") }
        }
    }

    fun syncAllUnsent() {
        val totalUnsent = homeMetrics.value.unsyncedCount
        viewModelScope.launch {
            if (totalUnsent == 0) {
                _toastEvents.tryEmit("সব হিসাব লোকালি সংরক্ষিত আছে")
                return@launch
            }
            repository.syncAllUnsent()
            capitalRepository.syncPendingCapitalRecords()
                .onSuccess {
                    _toastEvents.tryEmit("${BengaliFormatters.formatNumber(totalUnsent.toLong())}টি হিসাব ভেরিফাই ও সংরক্ষণ সম্পন্ন")
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "সংরক্ষণ ব্যর্থ হয়েছে") }
        }
    }

    // --- Business Capital & Farm/Supplier Ledger Actions ---

    fun addCapital(
        isInitial: Boolean,
        amount: Long,
        dateKey: String,
        sourceOrReason: String,
        note: String,
        paymentMethod: String
    ) {
        viewModelScope.launch {
            capitalRepository.addCapitalEntry(
                isInitial = isInitial,
                amount = amount,
                dateKey = dateKey,
                sourceOrReason = sourceOrReason,
                note = note,
                paymentMethod = paymentMethod
            ).onSuccess {
                _toastEvents.tryEmit("মূলধন ${BengaliFormatters.formatTaka(amount)} যোগ হয়েছে")
                triggerAutoCloudSync()
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "মূলধন যোগ করা যায়নি")
            }
        }
    }

    fun addCapitalExpense(
        amount: Long,
        dateKey: String,
        reason: String,
        note: String,
        paymentMethod: String
    ) {
        viewModelScope.launch {
            capitalRepository.addOtherCapitalExpense(
                amount = amount,
                dateKey = dateKey,
                reason = reason,
                note = note,
                paymentMethod = paymentMethod
            ).onSuccess {
                _toastEvents.tryEmit("মূলধন খরচ ${BengaliFormatters.formatTaka(amount)} সংরক্ষণ হয়েছে")
                triggerAutoCloudSync()
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "খরচ সংরক্ষণ ব্যর্থ হয়েছে")
            }
        }
    }

    fun createFarmStockPurchase(
        supplierName: String,
        supplierPhone: String,
        chalanNumber: String,
        casesCount: Long,
        loosePieces: Long,
        pricePerEggPoisha: Long,
        paidNowAmount: Long,
        paymentMethod: String,
        dateKey: String,
        note: String,
        onSuccessCallback: () -> Unit = {}
    ) {
        viewModelScope.launch {
            capitalRepository.createFarmStockPurchase(
                supplierName = supplierName,
                supplierPhone = supplierPhone,
                chalanNumber = chalanNumber,
                casesCount = casesCount,
                loosePieces = loosePieces,
                piecesPerCase = 30L,
                pricePerEggPoisha = pricePerEggPoisha,
                paidNowAmount = paidNowAmount,
                paymentMethod = paymentMethod,
                dateKey = dateKey,
                note = note
            ).onSuccess {
                onSuccessCallback()
                val msg = if (paidNowAmount > 0L) {
                    "খামারি স্টক যোগ ও মূলধন থেকে ${BengaliFormatters.formatTaka(paidNowAmount)} কাটা হয়েছে"
                } else {
                    "খামারি স্টক বাকিতে যোগ হয়েছে (মূলধন অপরিবর্তিত)"
                }
                _toastEvents.tryEmit(msg)
                triggerAutoCloudSync()
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "স্টক সংরক্ষণ ব্যর্থ হয়েছে")
            }
        }
    }

    fun recordSupplierPayment(
        supplierId: Long,
        amount: Long,
        stockPurchaseId: Long?,
        paymentMethod: String,
        dateKey: String,
        note: String
    ) {
        viewModelScope.launch {
            capitalRepository.recordSupplierPayment(
                supplierId = supplierId,
                amount = amount,
                stockPurchaseId = stockPurchaseId,
                paymentMethod = paymentMethod,
                dateKey = dateKey,
                note = note
            ).onSuccess {
                _toastEvents.tryEmit("খামারিকে ${BengaliFormatters.formatTaka(amount)} পরিশোধ ও মূলধন আপডেট হয়েছে")
                triggerAutoCloudSync()
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "পেমেন্ট ব্যর্থ হয়েছে")
            }
        }
    }

    fun editCapitalEntry(
        entryId: Long,
        newAmount: Long,
        newSourceOrReason: String,
        newNote: String,
        newPaymentMethod: String,
        newDateKey: String
    ) {
        viewModelScope.launch {
            capitalRepository.editCapitalEntry(
                entryId = entryId,
                newAmount = newAmount,
                newSourceOrReason = newSourceOrReason,
                newNote = newNote,
                newPaymentMethod = newPaymentMethod,
                newDateKey = newDateKey
            ).onSuccess {
                _toastEvents.tryEmit("এন্ট্রি সংশোধন হয়েছে এবং সব হিসাব সমন্বয় হয়েছে")
                triggerAutoCloudSync()
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "সংশোধন ব্যর্থ হয়েছে")
            }
        }
    }

    fun deleteCapitalEntry(entryId: Long) {
        viewModelScope.launch {
            capitalRepository.deleteCapitalEntry(entryId)
                .onSuccess {
                    _toastEvents.tryEmit("এন্ট্রি বাতিল হয়েছে এবং মূলধন সমন্বয় হয়েছে")
                    triggerAutoCloudSync()
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "বাতিল ব্যর্থ হয়েছে") }
        }
    }

    fun editFarmStockPurchase(
        purchaseId: Long,
        newCases: Long,
        newLoose: Long,
        newPricePerEggPoisha: Long,
        newChalanNumber: String,
        newDateKey: String,
        newNote: String
    ) {
        viewModelScope.launch {
            capitalRepository.editFarmStockPurchase(
                purchaseId = purchaseId,
                newCases = newCases,
                newLoose = newLoose,
                newPricePerEggPoisha = newPricePerEggPoisha,
                newChalanNumber = newChalanNumber,
                newDateKey = newDateKey,
                newNote = newNote
            ).onSuccess {
                _toastEvents.tryEmit("চালান ও স্টক সংশোধন হয়েছে")
                triggerAutoCloudSync()
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "চালান সংশোধন ব্যর্থ হয়েছে")
            }
        }
    }

    fun deleteFarmStockPurchase(purchaseId: Long) {
        viewModelScope.launch {
            capitalRepository.deleteFarmStockPurchase(purchaseId)
                .onSuccess {
                    _toastEvents.tryEmit("চালান বাতিল ও স্টক/মূলধন সমন্বয় হয়েছে")
                    triggerAutoCloudSync()
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "চালান বাতিল ব্যর্থ হয়েছে") }
        }
    }

    fun deleteSupplier(supplierId: Long) {
        viewModelScope.launch {
            capitalRepository.deleteSupplier(supplierId)
                .onSuccess { _toastEvents.tryEmit("খামারি স্থায়ীভাবে মুছে ফেলা হয়েছে") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "খামারি মোছা যায়নি") }
        }
    }

    fun computeCapitalReport(startDateKey: String, endDateKey: String): CapitalPeriodReport =
        CapitalRepository.computePeriodReport(capitalEntriesState.value, startDateKey, endDateKey)
}
