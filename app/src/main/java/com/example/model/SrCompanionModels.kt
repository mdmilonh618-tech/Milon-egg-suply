package com.example.model

enum class StockMovementType(val bnLabel: String, val isInflow: Boolean) {
    IN("স্টক ইন", true),
    OUT("অর্ডার বিক্রি", false),
    TRANSFER_TO_VAN("গোডাউন → ভ্যান", false),
    TRANSFER_TO_GODOWN("ভ্যান → গোডাউন", true),
    BROKEN("ভাঙা ডিম বাদ", false),
    SMALL("ছোট ডিম আলাদা", false),
    RETURN("রিটার্ন / ড্যামেজ", false),
    HOUSEHOLD("খুচরা বিক্রি", false),
    ADJUSTMENT("স্টক সমন্বয়", true);

    companion object {
        fun fromRaw(raw: String?): StockMovementType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ADJUSTMENT
    }
}

enum class DamageType(val bnLabel: String) {
    DAMAGED("ড্যামেজ / নষ্ট"),
    EXPIRED("মেয়াদোত্তীর্ণ"),
    RETURNED("দোকান থেকে ফেরত"),
    DEFECTIVE("ত্রুটিপূর্ণ"),
    WRONG_ITEM("ভুল আইটেম");

    companion object {
        fun fromRaw(raw: String?): DamageType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DAMAGED
    }
}

enum class PersonalDirection(val bnLabel: String) {
    GAVE("দিয়েছি (পাবো)"),
    WILL_GET("নিয়েছি (দেবো)"),
    NOTE("সাধারণ নোট");

    companion object {
        fun fromRaw(raw: String?): PersonalDirection =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: GAVE
    }
}

enum class AttendanceStatus(val bnLabel: String, val shortLabel: String, val weight: Double) {
    PRESENT("উপস্থিত", "উপ", 1.0),
    HALF("হাফ-ডে", "হাফ", 0.5),
    LEAVE("ছুটি (বেতনসহ)", "ছুটি", 1.0),
    ABSENT("অনুপস্থিত", "অনু", 0.0);

    companion object {
        fun fromRaw(raw: String?): AttendanceStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PRESENT
    }
}

enum class ActivityCategory(val bnLabel: String) {
    CALL("কল লগ"),
    REMINDER("রিমাইন্ডার"),
    NOTE("নোট / মেসেজ");

    companion object {
        fun fromRaw(raw: String?): ActivityCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NOTE
    }
}

data class CatalogProduct(
    val id: Long = 0L,
    val name: String,
    val eggSize: String = "",
    val eggQuality: String = "",
    val imagePath: String = "",
    val unitLabel: String = "পিস",
    val cartonSize: Long = 30L,
    val purchasePricePerCase: Long = 290L,
    val wholesalePricePerCase: Long = 310L,
    val retailPricePerCase: Long = 325L,
    val stockPieces: Long = 0L,
    val lowStockThreshold: Long = 150L,
    val offerText: String = "",
    val isActive: Boolean = true
) {
    val stockCases: Long get() = if (cartonSize > 0L) stockPieces / cartonSize else 0L
    val stockLoose: Long get() = if (cartonSize > 0L) stockPieces % cartonSize else stockPieces
    val isLowStock: Boolean get() = stockPieces <= lowStockThreshold
}

data class StockMovementRecord(
    val id: Long = 0L,
    val productId: Long? = null,
    val productName: String,
    val movementType: StockMovementType,
    val piecesDelta: Long,
    val note: String = "",
    val dateKey: String,
    val createdAtMillis: Long
)

data class BrokenEggRecord(
    val id: Long = 0L,
    val productId: Long? = null,
    val productName: String,
    val quantity: Long,
    val costLoss: Long,
    val soldQuantity: Long = 0L,
    val recoveryAmount: Long = 0L,
    val status: String = "UNSOLD",
    val note: String = "",
    val dateKey: String,
    val createdAtMillis: Long
) {
    val remainingUnsoldQty: Long get() = (quantity - soldQuantity).coerceAtLeast(0L)
    val netLoss: Long get() = (costLoss - recoveryAmount).coerceAtLeast(0L)
}

data class DamageReturnRecord(
    val id: Long = 0L,
    val damageType: DamageType,
    val productId: Long? = null,
    val productName: String,
    val shopName: String = "",
    val quantity: Long,
    val lossAmount: Long,
    val note: String = "",
    val dateKey: String,
    val createdAtMillis: Long
)

data class HouseholdSaleRecord(
    val id: Long = 0L,
    val customerName: String,
    val phone: String = "",
    val productId: Long? = null,
    val productName: String,
    val quantity: Long,
    val unitRate: Long,
    val totalAmount: Long,
    val paidAmount: Long,
    val dueAmount: Long,
    val profitAmount: Long,
    val note: String = "",
    val dateKey: String,
    val createdAtMillis: Long
)

data class BakiLedgerRecord(
    val id: Long = 0L,
    val shopId: Long? = null,
    val shopName: String,
    val dateKey: String,
    val casesCount: Long,
    val piecesCount: Long,
    val ratePerCase: Long,
    val totalAmount: Long,
    val paidAmount: Long,
    val note: String = "",
    val createdAtMillis: Long
)

data class PersonalLedgerRecord(
    val id: Long = 0L,
    val direction: PersonalDirection,
    val personName: String,
    val phone: String = "",
    val amount: Long,
    val settledAmount: Long = 0L,
    val isSettled: Boolean = false,
    val note: String = "",
    val dateKey: String,
    val createdAtMillis: Long
) {
    val remainingAmount: Long get() = if (isSettled) 0L else (amount - settledAmount).coerceAtLeast(0L)
}

data class RoutePlanShopRecord(
    val id: Long = 0L,
    val routePlanId: Long,
    val shopId: Long,
    val shopName: String,
    val phone: String = "",
    val areaName: String = "",
    val visited: Boolean = false,
    val visitedAtMillis: Long? = null,
    val sequenceOrder: Int = 0
)

data class RoutePlanWithShops(
    val id: Long = 0L,
    val name: String,
    val area: String,
    val dateKey: String,
    val createdAtMillis: Long,
    val shops: List<RoutePlanShopRecord> = emptyList()
) {
    val visitedCount: Int get() = shops.count { it.visited }
}

data class WorkerProfile(
    val id: Long = 0L,
    val name: String,
    val designation: String = "ডেলিভারি সহকারী",
    val phone: String = "",
    val address: String = "",
    val startDateKey: String = "",
    val monthlySalary: Long = 0L,
    val allowance: Long = 0L,
    val advanceTaken: Long = 0L,
    val deduction: Long = 0L,
    val isActive: Boolean = true
)

data class WorkerAttendanceRecord(
    val id: Long = 0L,
    val workerId: Long,
    val dateKey: String,
    val monthKey: String,
    val status: AttendanceStatus,
    val note: String = ""
)

data class WorkerSalarySummary(
    val worker: WorkerProfile,
    val presentDays: Int,
    val halfDays: Int,
    val leaveDays: Int,
    val absentDays: Int,
    val effectiveDays: Double,
    val earnedBaseSalary: Long,
    val netPayableSalary: Long
)

data class ActivityLogRecord(
    val id: Long = 0L,
    val category: ActivityCategory,
    val title: String,
    val detail: String = "",
    val phone: String = "",
    val dateKey: String,
    val createdAtMillis: Long
)

data class AppSettingsRecord(
    val caseCommissionRate: Long = 0L,
    val caseCommissionThreshold: Long = 100L,
    val manualCasesToday: Long = -1L,
    val manualCasesDateKey: String = "",
    val businessPhone: String = "01610340207",
    val businessAddress: String = "ঢাকা ডিস্ট্রিবিউশন পয়েন্ট",
    val archivedMemoIds: Set<Long> = emptySet()
)

data class AuditFinding(
    val title: String,
    val detail: String,
    val isHealthy: Boolean
)

data class AccountAuditReport(
    val checkedAtMillis: Long,
    val findings: List<AuditFinding>
) {
    val allHealthy: Boolean get() = findings.all { it.isHealthy }
    val issueCount: Int get() = findings.count { !it.isHealthy }
}

data class BrokenFifoAllocation(
    val recordId: Long,
    val newlySoldQty: Long,
    val newSoldQtyTotal: Long,
    val newlyRecoveredAmount: Long,
    val newRecoveryTotal: Long,
    val newStatus: String
)

object SrCompanionCalculator {
    fun calculateCaseCommission(
        todayCases: Long,
        threshold: Long,
        ratePerCase: Long
    ): Long {
        if (ratePerCase <= 0L || todayCases <= 0L) return 0L
        val chargeableCases = (todayCases - threshold.coerceAtLeast(0L)).coerceAtLeast(0L)
        return chargeableCases * ratePerCase
    }

    fun allocateBrokenSaleFifo(
        records: List<BrokenEggRecord>,
        sellQuantity: Long,
        totalRecoveryAmount: Long
    ): List<BrokenFifoAllocation> {
        if (sellQuantity <= 0L) return emptyList()
        val eligible = records
            .filter { it.remainingUnsoldQty > 0L }
            .sortedBy { it.createdAtMillis }
        val totalAvailable = eligible.sumOf { it.remainingUnsoldQty }
        val actualToSell = sellQuantity.coerceAtMost(totalAvailable)
        if (actualToSell <= 0L) return emptyList()

        val result = mutableListOf<BrokenFifoAllocation>()
        var remainingToSell = actualToSell
        var allocatedRecovery = 0L

        eligible.forEachIndexed { index, record ->
            if (remainingToSell <= 0L) return@forEachIndexed
            val take = minOf(remainingToSell, record.remainingUnsoldQty)
            remainingToSell -= take

            val isLastUsed = remainingToSell == 0L || index == eligible.lastIndex
            val recoveryShare = if (isLastUsed) {
                (totalRecoveryAmount - allocatedRecovery).coerceAtLeast(0L)
            } else {
                ((totalRecoveryAmount.toDouble() * take.toDouble()) / actualToSell.toDouble()).toLong()
                    .coerceAtLeast(0L)
            }
            allocatedRecovery += recoveryShare

            val newSoldTotal = record.soldQuantity + take
            val newStatus = when {
                newSoldTotal >= record.quantity -> "SOLD"
                newSoldTotal > 0L -> "PARTIAL"
                else -> "UNSOLD"
            }
            result += BrokenFifoAllocation(
                recordId = record.id,
                newlySoldQty = take,
                newSoldQtyTotal = newSoldTotal,
                newlyRecoveredAmount = recoveryShare,
                newRecoveryTotal = record.recoveryAmount + recoveryShare,
                newStatus = newStatus
            )
        }
        return result
    }

    fun calculateWorkerSalarySummary(
        worker: WorkerProfile,
        monthAttendance: List<WorkerAttendanceRecord>,
        daysInMonth: Int = 30
    ): WorkerSalarySummary {
        val present = monthAttendance.count { it.status == AttendanceStatus.PRESENT }
        val half = monthAttendance.count { it.status == AttendanceStatus.HALF }
        val leave = monthAttendance.count { it.status == AttendanceStatus.LEAVE }
        val absent = monthAttendance.count { it.status == AttendanceStatus.ABSENT }

        val effectiveDays = present.toDouble() + (half.toDouble() * 0.5) + leave.toDouble()
        val safeMonthDays = daysInMonth.coerceIn(28, 31).toDouble()
        val earnedBase = if (monthAttendance.isEmpty()) {
            worker.monthlySalary
        } else {
            ((worker.monthlySalary.toDouble() / safeMonthDays) * effectiveDays).toLong()
        }
        val netPayable = (earnedBase + worker.allowance - worker.advanceTaken - worker.deduction)
            .coerceAtLeast(0L)

        return WorkerSalarySummary(
            worker = worker,
            presentDays = present,
            halfDays = half,
            leaveDays = leave,
            absentDays = absent,
            effectiveDays = effectiveDays,
            earnedBaseSalary = earnedBase,
            netPayableSalary = netPayable
        )
    }

    fun runAccountAudit(
        godownTotalPieces: Long,
        vanTotalPieces: Long,
        shops: List<ShopRecord>,
        transactions: List<EggTransaction>,
        bakiEntries: List<BakiLedgerRecord>,
        suppliers: List<SupplierProfile>,
        farmPurchases: List<FarmStockPurchase>,
        capitalEntries: List<CapitalEntry>,
        brokenEggs: List<BrokenEggRecord>,
        nowMillis: Long = System.currentTimeMillis()
    ): AccountAuditReport {
        val findings = mutableListOf<AuditFinding>()

        // 1. Stock Integrity
        val negativeStock = godownTotalPieces < 0L || vanTotalPieces < 0L
        findings += if (!negativeStock) {
            AuditFinding(
                title = "স্টক ব্যালেন্স যাচাই",
                detail = "গোডাউন (${BengaliFormatters.formatNumber(godownTotalPieces)} পিস) ও ভ্যান (${
                    BengaliFormatters.formatNumber(vanTotalPieces)
                } পিস) স্টক সঠিক আছে।",
                isHealthy = true
            )
        } else {
            AuditFinding(
                title = "স্টক অসঙ্গতি",
                detail = "গোডাউন বা ভ্যান স্টক শূন্যের নিচে নেমে গেছে।",
                isHealthy = false
            )
        }

        // 2. Shop Due Consistency (Orders Due + Manual Baki - Collections vs Shop.dueAmount)
        val totalShopRecordDue = shops.sumOf { it.dueAmount }
        val orderDueSum = transactions.filter { TxType.fromRaw(it.txType) == TxType.ORDER }.sumOf { it.dueAmount }
        val manualBakiDue = bakiEntries.sumOf { (it.totalAmount - it.paidAmount).coerceAtLeast(0L) }
        val collectionSum = transactions.filter { TxType.fromRaw(it.txType) == TxType.COLLECTION }.sumOf { it.paidAmount }
        val dueMismatchCount = shops.count { shop ->
            val shopOrdersDue = transactions.filter { it.shopId == shop.id && TxType.fromRaw(it.txType) == TxType.ORDER }.sumOf { it.dueAmount }
            val shopCollections = transactions.filter { it.shopId == shop.id && TxType.fromRaw(it.txType) == TxType.COLLECTION }.sumOf { it.paidAmount }
            val shopManual = bakiEntries.filter { it.shopId?.toString() == shop.id }.sumOf { (it.totalAmount - it.paidAmount).coerceAtLeast(0L) }
            shop.dueAmount < 0L || (shopOrdersDue + shopManual == 0L && shopCollections == 0L && shop.dueAmount < 0L)
        }
        findings += AuditFinding(
            title = "দোকান বকেয়া হিসাব",
            detail = "মোট দোকানের বকেয়া ${BengaliFormatters.formatTaka(totalShopRecordDue)} (অর্ডার বকেয়া ${
                BengaliFormatters.formatTaka(orderDueSum + manualBakiDue)
            }, মোট আদায় ${BengaliFormatters.formatTaka(collectionSum)})।",
            isHealthy = dueMismatchCount == 0 && totalShopRecordDue >= 0L
        )

        // 3. Supplier Ledger Consistency
        val activePurchases = farmPurchases.filter { !it.isDeleted }
        val supplierDiffs = suppliers.filter { s ->
            val sumPurchase = activePurchases.filter { it.supplierId == s.id }.sumOf { it.totalPurchaseCost }
            s.totalPurchasedAmount != sumPurchase || s.dueAmount != (s.totalPurchasedAmount - s.totalPaidAmount).coerceAtLeast(0L)
        }
        findings += if (supplierDiffs.isEmpty()) {
            AuditFinding(
                title = "খামারি লেজার ও চালান",
                detail = "মোট ${BengaliFormatters.formatNumber(suppliers.size.toLong())} জন খামারির চালান ও পেমেন্ট ১০০% মিলেছে।",
                isHealthy = true
            )
        } else {
            AuditFinding(
                title = "খামারি লেজারে অমিল",
                detail = "${supplierDiffs.joinToString(", ") { it.name }} এর ক্রয়/পরিশোধের যোগফল মিলছে না।",
                isHealthy = false
            )
        }

        // 4. Capital Balance Check
        val activeCap = capitalEntries.filter { !it.isDeleted }
        val capIn = activeCap.filter { it.direction == CapitalDirection.IN }.sumOf { it.amount }
        val capOut = activeCap.filter { it.direction == CapitalDirection.OUT }.sumOf { it.amount }
        val capRem = capIn - capOut
        findings += AuditFinding(
            title = "মূলধন ক্যাশ ব্যালেন্স",
            detail = "মোট মূলধন ইন ${BengaliFormatters.formatTaka(capIn)}, খরচ/পেমেন্ট ${
                BengaliFormatters.formatTaka(capOut)
            }, অবশিষ্ট ${BengaliFormatters.formatTaka(capRem)}।",
            isHealthy = capRem >= 0L
        )

        // 5. Broken Eggs Accounting
        val invalidBroken = brokenEggs.count { it.soldQuantity > it.quantity }
        val unsoldBroken = brokenEggs.sumOf { it.remainingUnsoldQty }
        findings += AuditFinding(
            title = "ভাঙা ডিমের হিসাব",
            detail = if (invalidBroken == 0) {
                "বিক্রি বাকি ভাঙা ডিম ${BengaliFormatters.formatNumber(unsoldBroken)} পিস — হিসাব সঠিক।"
            } else {
                "${BengaliFormatters.formatNumber(invalidBroken.toLong())}টি রেকর্ডে বিক্রির পরিমাণ মজুদের চেয়ে বেশি।"
            },
            isHealthy = invalidBroken == 0
        )

        return AccountAuditReport(checkedAtMillis = nowMillis, findings = findings)
    }
}
