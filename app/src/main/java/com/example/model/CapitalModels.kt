package com.example.model

enum class CapitalEntryType(val bnLabel: String) {
    INITIAL("প্রাথমিক মূলধন"),
    ADDITION("মূলধন যোগ"),
    FARM_PAYMENT("খামারি ডিম ক্রয় পেমেন্ট"),
    OTHER_EXPENSE("অন্যান্য মূলধন খরচ");

    companion object {
        fun fromRaw(raw: String?): CapitalEntryType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ADDITION
    }
}

enum class CapitalDirection(val bnLabel: String) {
    IN("আয় / যোগ"),
    OUT("ব্যয় / কাটা");

    companion object {
        fun fromRaw(raw: String?): CapitalDirection =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OUT
    }
}

data class CapitalEntry(
    val id: Long = 0L,
    val entryType: CapitalEntryType = CapitalEntryType.ADDITION,
    val direction: CapitalDirection = CapitalDirection.IN,
    val amount: Long = 0L,
    val sourceOrReason: String = "",
    val note: String = "",
    val paymentMethod: String = "নগদ",
    val supplierId: Long? = null,
    val supplierName: String = "",
    val stockPurchaseId: Long? = null,
    val chalanNumber: String = "",
    val referenceCode: String = "",
    val idempotencyKey: String = "",
    val isDeleted: Boolean = false,
    val dateKey: String = "",
    val timestampMillis: Long = 0L,
    val syncStatus: String = "SYNCED"
)

data class SupplierProfile(
    val id: Long = 0L,
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val totalPurchasedAmount: Long = 0L,
    val totalPaidAmount: Long = 0L,
    val dueAmount: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class FarmStockPurchase(
    val id: Long = 0L,
    val chalanNumber: String = "",
    val supplierId: Long = 0L,
    val supplierName: String = "",
    val casesCount: Long = 0L,
    val loosePieces: Long = 0L,
    val piecesPerCase: Long = 30L,
    val totalPieces: Long = 0L,
    val pricePerEggPoisha: Long = 900L,
    val totalPurchaseCost: Long = 0L,
    val paidAgainstChalan: Long = 0L,
    val dueAgainstChalan: Long = 0L,
    val note: String = "",
    val isDeleted: Boolean = false,
    val dateKey: String = "",
    val timestampMillis: Long = 0L,
    val idempotencyKey: String = ""
)

data class CapitalAuditLog(
    val id: Long = 0L,
    val targetType: String = "",
    val targetId: Long = 0L,
    val actionType: String = "",
    val summary: String = "",
    val oldAmount: Long? = null,
    val newAmount: Long? = null,
    val timestampMillis: Long = 0L
)

data class CapitalSummaryMetrics(
    val totalInitialCapital: Long = 0L,
    val totalAddedCapital: Long = 0L,
    val totalFarmPayments: Long = 0L,
    val totalOtherCapitalExpenses: Long = 0L,
    val totalCapitalSpent: Long = 0L,
    val remainingCapital: Long = 0L,
    val totalSupplierDue: Long = 0L,
    val pendingSyncCount: Int = 0
)

data class CapitalPeriodReport(
    val startDateKey: String = "",
    val endDateKey: String = "",
    val openingCapital: Long = 0L,
    val periodAdded: Long = 0L,
    val periodFarmPayments: Long = 0L,
    val periodOtherExpenses: Long = 0L,
    val periodTotalSpent: Long = 0L,
    val closingCapital: Long = 0L,
    val entries: List<CapitalEntry> = emptyList()
)

data class CashbookItem(
    val uniqueKey: String,
    val title: String,
    val subtitle: String,
    val amount: Long,
    val isInflow: Boolean,
    val categoryLabel: String,
    val referenceCode: String,
    val dateKey: String,
    val timestampMillis: Long
)

enum class ScheduleUrgency {
    PAID,
    UPCOMING,
    DUE_TODAY,
    OVERDUE
}

data class SupplierPaymentSchedule(
    val supplierId: Long,
    val supplierName: String,
    val chalanNumber: String,
    val purchaseDateKey: String,
    val dueDateKey: String,
    val dueAmount: Long,
    val daysRemaining: Long,
    val urgency: ScheduleUrgency,
    val statusLabel: String
)

object CapitalChalanHelper {
    private val digitsSuffixRegex = Regex("(\\d+)$")

    fun nextSequentialChalanNumber(existingPurchases: List<FarmStockPurchase>): String {
        val maxParsed = existingPurchases.mapNotNull { purchase ->
            digitsSuffixRegex.find(purchase.chalanNumber.trim())?.groupValues?.getOrNull(1)?.toLongOrNull()
        }.maxOrNull() ?: 0L
        val nextNumber = maxOf(maxParsed, existingPurchases.size.toLong()) + 1L
        return "CH-${nextNumber.toString().padStart(4, '0')}"
    }
}

object SupplierPaymentScheduleHelper {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    private fun parseDateMillis(dateKey: String): Long? {
        val parts = dateKey.trim().split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.YEAR, y)
            set(java.util.Calendar.MONTH, (m - 1).coerceIn(0, 11))
            set(java.util.Calendar.DAY_OF_MONTH, d.coerceIn(1, 31))
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun computeDueDateKey(purchaseDateKey: String, cycleDays: Int = 4): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val baseMillis = parseDateMillis(purchaseDateKey) ?: System.currentTimeMillis()
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = baseMillis
            add(java.util.Calendar.DAY_OF_MONTH, cycleDays)
        }
        return sdf.format(java.util.Date(cal.timeInMillis))
    }

    fun computeScheduleForPurchase(
        purchase: FarmStockPurchase,
        todayKey: String = BengaliFormatters.todayDateKey(),
        cycleDays: Int = 4
    ): SupplierPaymentSchedule {
        val dueDateKey = computeDueDateKey(purchase.dateKey, cycleDays)
        if (purchase.dueAgainstChalan <= 0L) {
            return SupplierPaymentSchedule(
                supplierId = purchase.supplierId,
                supplierName = purchase.supplierName,
                chalanNumber = purchase.chalanNumber,
                purchaseDateKey = purchase.dateKey,
                dueDateKey = dueDateKey,
                dueAmount = 0L,
                daysRemaining = 0L,
                urgency = ScheduleUrgency.PAID,
                statusLabel = "পরিশোধিত"
            )
        }

        val todayMillis = parseDateMillis(todayKey) ?: System.currentTimeMillis()
        val dueMillis = parseDateMillis(dueDateKey) ?: (todayMillis + cycleDays * DAY_MS)
        val daysRemaining = kotlin.math.round((dueMillis - todayMillis).toDouble() / DAY_MS.toDouble()).toLong()

        val (urgency, label) = when {
            daysRemaining < 0L -> ScheduleUrgency.OVERDUE to "${BengaliFormatters.formatNumber(-daysRemaining)} দিন পেরিয়েছে"
            daysRemaining == 0L -> ScheduleUrgency.DUE_TODAY to "আজই পরিশোধের দিন"
            else -> ScheduleUrgency.UPCOMING to "বাকি ${BengaliFormatters.formatNumber(daysRemaining)} দিন"
        }

        return SupplierPaymentSchedule(
            supplierId = purchase.supplierId,
            supplierName = purchase.supplierName,
            chalanNumber = purchase.chalanNumber,
            purchaseDateKey = purchase.dateKey,
            dueDateKey = dueDateKey,
            dueAmount = purchase.dueAgainstChalan,
            daysRemaining = daysRemaining,
            urgency = urgency,
            statusLabel = label
        )
    }

    fun computeScheduleForSupplier(
        supplier: SupplierProfile,
        purchases: List<FarmStockPurchase>,
        todayKey: String = BengaliFormatters.todayDateKey(),
        cycleDays: Int = 4
    ): SupplierPaymentSchedule? {
        val supplierPurchases = purchases.filter { !it.isDeleted && it.supplierId == supplier.id }
        if (supplierPurchases.isEmpty()) return null
        val unpaidOldest = supplierPurchases
            .filter { it.dueAgainstChalan > 0L }
            .minByOrNull { it.dateKey }
        val target = unpaidOldest ?: supplierPurchases.maxByOrNull { it.dateKey } ?: return null
        val schedule = computeScheduleForPurchase(target, todayKey, cycleDays)
        return if (supplier.dueAmount <= 0L) {
            schedule.copy(dueAmount = 0L, urgency = ScheduleUrgency.PAID, statusLabel = "পরিশোধিত")
        } else {
            schedule.copy(dueAmount = supplier.dueAmount)
        }
    }
}

