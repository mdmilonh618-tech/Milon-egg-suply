package com.example.data

import android.content.Context
import androidx.room.withTransaction
import com.example.model.BengaliFormatters
import com.example.model.CapitalAuditLog
import com.example.model.CapitalDirection
import com.example.model.CapitalEntry
import com.example.model.CapitalEntryType
import com.example.model.CapitalPeriodReport
import com.example.model.FarmStockPurchase
import com.example.model.SupplierProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class CapitalRepository(
    private val db: EggLocalDatabase,
    private val dao: EggSupplyDao = db.eggSupplyDao()
) {
    constructor(context: Context) : this(EggLocalDatabase.getInstance(context))

    fun observeCapitalEntries(): Flow<List<CapitalEntry>> =
        dao.observeCapitalEntries().map { list ->
            list.map { it.toDomain() }
        }

    fun observeSuppliers(): Flow<List<SupplierProfile>> =
        dao.observeSuppliers().map { list ->
            list.map { it.toDomain() }
        }

    fun observeFarmStockPurchases(): Flow<List<FarmStockPurchase>> =
        dao.observeFarmStockPurchases().map { list ->
            list.map { it.toDomain() }
        }

    fun observeAuditLogs(): Flow<List<CapitalAuditLog>> =
        dao.observeCapitalAuditLogs().map { list ->
            list.map {
                CapitalAuditLog(
                    id = it.id,
                    targetType = it.targetType,
                    targetId = it.targetId,
                    actionType = it.actionType,
                    summary = it.summary,
                    oldAmount = it.oldAmount,
                    newAmount = it.newAmount,
                    timestampMillis = it.timestampMillis
                )
            }
        }

    suspend fun addCapitalEntry(
        isInitial: Boolean,
        amount: Long,
        dateKey: String,
        sourceOrReason: String,
        note: String = "",
        paymentMethod: String = "নগদ",
        idempotencyKey: String = "cap_${UUID.randomUUID()}"
    ): Result<Long> = runSafe {
        val safeAmt = amount.coerceAtLeast(0L)
        require(safeAmt > 0L) { "টাকার পরিমাণ শূন্যের বেশি হতে হবে" }
        val safeDate = dateKey.ifBlank { BengaliFormatters.todayDateKey() }
        val type = if (isInitial) CapitalEntryType.INITIAL else CapitalEntryType.ADDITION
        val defaultTitle = if (isInitial) "প্রাথমিক মূলধন" else "মূলধন যোগ"

        db.withTransaction {
            val existing = dao.getCapitalEntryByIdempotencyKey(idempotencyKey)
            if (existing != null) return@withTransaction existing.id

            val now = System.currentTimeMillis()
            val refCode = "CAP-${(now % 100000L).toString().padStart(5, '0')}"
            val insertedId = dao.insertCapitalEntry(
                CapitalEntryEntity(
                    entryType = type.name,
                    direction = CapitalDirection.IN.name,
                    amount = safeAmt,
                    sourceOrReason = sourceOrReason.trim().ifBlank { defaultTitle }.take(120),
                    note = note.trim().take(300),
                    paymentMethod = paymentMethod.trim().ifBlank { "নগদ" },
                    supplierId = null,
                    supplierName = "",
                    stockPurchaseId = null,
                    chalanNumber = "",
                    referenceCode = refCode,
                    idempotencyKey = idempotencyKey,
                    isDeleted = false,
                    dateKey = safeDate,
                    timestampMillis = now,
                    syncStatus = "SYNCED"
                )
            )
            val resolvedId = if (insertedId > 0L) insertedId else (dao.getCapitalEntryByIdempotencyKey(idempotencyKey)?.id ?: 0L)
            dao.insertAuditLog(
                CapitalAuditLogEntity(
                    targetType = "CAPITAL_ENTRY",
                    targetId = resolvedId,
                    actionType = "CREATE",
                    summary = "${type.bnLabel}: ${BengaliFormatters.formatTaka(safeAmt)} (${sourceOrReason.ifBlank { defaultTitle }})",
                    oldAmount = null,
                    newAmount = safeAmt,
                    timestampMillis = now
                )
            )
            resolvedId
        }
    }

    suspend fun addOtherCapitalExpense(
        amount: Long,
        dateKey: String,
        reason: String,
        note: String = "",
        paymentMethod: String = "নগদ",
        idempotencyKey: String = "exp_${UUID.randomUUID()}"
    ): Result<Long> = runSafe {
        val safeAmt = amount.coerceAtLeast(0L)
        require(safeAmt > 0L) { "খরচের পরিমাণ শূন্যের বেশি হতে হবে" }
        val safeDate = dateKey.ifBlank { BengaliFormatters.todayDateKey() }

        db.withTransaction {
            val existing = dao.getCapitalEntryByIdempotencyKey(idempotencyKey)
            if (existing != null) return@withTransaction existing.id

            val now = System.currentTimeMillis()
            val refCode = "EXP-${(now % 100000L).toString().padStart(5, '0')}"
            val insertedId = dao.insertCapitalEntry(
                CapitalEntryEntity(
                    entryType = CapitalEntryType.OTHER_EXPENSE.name,
                    direction = CapitalDirection.OUT.name,
                    amount = safeAmt,
                    sourceOrReason = reason.trim().ifBlank { "অন্যান্য মূলধন খরচ" }.take(120),
                    note = note.trim().take(300),
                    paymentMethod = paymentMethod.trim().ifBlank { "নগদ" },
                    supplierId = null,
                    supplierName = "",
                    stockPurchaseId = null,
                    chalanNumber = "",
                    referenceCode = refCode,
                    idempotencyKey = idempotencyKey,
                    isDeleted = false,
                    dateKey = safeDate,
                    timestampMillis = now,
                    syncStatus = "SYNCED"
                )
            )
            dao.insertAuditLog(
                CapitalAuditLogEntity(
                    targetType = "CAPITAL_ENTRY",
                    targetId = insertedId,
                    actionType = "CREATE",
                    summary = "মূলধন খরচ: ${BengaliFormatters.formatTaka(safeAmt)} (${reason.ifBlank { "অন্যান্য খরচ" }})",
                    oldAmount = null,
                    newAmount = safeAmt,
                    timestampMillis = now
                )
            )
            insertedId
        }
    }

    suspend fun createFarmStockPurchase(
        supplierName: String,
        supplierPhone: String = "",
        chalanNumber: String = "",
        casesCount: Long,
        loosePieces: Long = 0L,
        piecesPerCase: Long = 30L,
        pricePerEggPoisha: Long,
        paidNowAmount: Long,
        paymentMethod: String = "নগদ",
        dateKey: String = BengaliFormatters.todayDateKey(),
        note: String = "",
        idempotencyKey: String = "stk_${UUID.randomUUID()}"
    ): Result<Long> = runSafe {
        val safeCases = casesCount.coerceAtLeast(0L)
        val safeLoose = loosePieces.coerceAtLeast(0L)
        val safePerCase = piecesPerCase.coerceAtLeast(1L)
        val totalPieces = (safeCases * safePerCase) + safeLoose
        require(totalPieces > 0L) { "অন্তত ১টি ডিম স্টক করতে হবে" }
        require(pricePerEggPoisha >= 0L) { "ডিমের দর সঠিক নয়" }

        val totalCost = kotlin.math.round((totalPieces.toDouble() * pricePerEggPoisha.toDouble()) / 100.0)
            .toLong()
            .coerceAtLeast(0L)
        val paidNow = paidNowAmount.coerceIn(0L, totalCost)
        val cleanSupplierName = supplierName.trim().ifBlank { "সাধারণ খামারি" }.take(100)
        val safeDate = dateKey.ifBlank { BengaliFormatters.todayDateKey() }

        db.withTransaction {
            val existingPurchase = dao.getFarmStockPurchaseByIdempotencyKey(idempotencyKey)
            if (existingPurchase != null) return@withTransaction existingPurchase.id

            val remainingCapital = computeRemainingCapitalInsideTx()
            if (remainingCapital <= 0L) {
                throw IllegalStateException("মূলধন নেই! আগে মূলধন যোগ করুন, তারপর ডিম স্টক করুন।")
            }
            if (paidNow > remainingCapital) {
                throw IllegalStateException(
                    "মূলধনে পর্যাপ্ত টাকা নেই (অবশিষ্ট মূলধন: ${BengaliFormatters.formatTaka(remainingCapital)})"
                )
            }

            val now = System.currentTimeMillis()
            val allPurchases = dao.getAllFarmStockPurchasesOnce()
            val digitsSuffix = Regex("(\\d+)$")
            val maxSeq = allPurchases.mapNotNull {
                digitsSuffix.find(it.chalanNumber.trim())?.groupValues?.getOrNull(1)?.toLongOrNull()
            }.maxOrNull() ?: 0L
            val nextSeq = maxOf(maxSeq, allPurchases.size.toLong()) + 1L
            val resolvedChalan = chalanNumber.trim().ifBlank {
                "CH-${nextSeq.toString().padStart(4, '0')}"
            }

            // 1. Ensure Supplier record exists
            val existingSupplier = dao.findSupplierByName(cleanSupplierName)
            val supplierId = if (existingSupplier != null) {
                existingSupplier.id
            } else {
                dao.upsertSupplier(
                    SupplierEntity(
                        name = cleanSupplierName,
                        phone = supplierPhone.trim().take(30),
                        address = "",
                        totalPurchasedAmount = 0L,
                        totalPaidAmount = 0L,
                        dueAmount = 0L,
                        updatedAtMillis = now
                    )
                )
            }

            // 2. Insert Farm Stock Purchase
            val purchaseId = dao.insertFarmStockPurchase(
                FarmStockPurchaseEntity(
                    chalanNumber = resolvedChalan,
                    supplierId = supplierId,
                    supplierName = cleanSupplierName,
                    casesCount = safeCases,
                    loosePieces = safeLoose,
                    piecesPerCase = safePerCase,
                    totalPieces = totalPieces,
                    pricePerEggPoisha = pricePerEggPoisha,
                    totalPurchaseCost = totalCost,
                    paidAgainstChalan = paidNow,
                    dueAgainstChalan = (totalCost - paidNow).coerceAtLeast(0L),
                    note = note.trim().take(300),
                    isDeleted = false,
                    dateKey = safeDate,
                    timestampMillis = now,
                    idempotencyKey = idempotencyKey
                )
            )

            // 3. Add eggs to Godown stock (preserve existing user profile)
            val currentUser = ensureUserRow()
            val currentPieces = (currentUser.godownCases * 30L) + currentUser.godownLoosePieces
            val nextPieces = (currentPieces + totalPieces).coerceAtLeast(0L)
            dao.upsertUser(
                currentUser.copy(
                    godownCases = nextPieces / 30L,
                    godownLoosePieces = nextPieces % 30L
                )
            )

            // 4. Deduct ONLY actually paid amount from Business Capital (never full cost if partial/due)
            if (paidNow > 0L) {
                val payRef = "PAY-${(now % 100000L).toString().padStart(5, '0')}"
                val payEntryId = dao.insertCapitalEntry(
                    CapitalEntryEntity(
                        entryType = CapitalEntryType.FARM_PAYMENT.name,
                        direction = CapitalDirection.OUT.name,
                        amount = paidNow,
                        sourceOrReason = "খামারির কাছ থেকে ডিম ক্রয়",
                        note = note.trim().ifBlank {
                            "$cleanSupplierName • ${BengaliFormatters.formatNumber(totalPieces)} পিস ডিম"
                        }.take(300),
                        paymentMethod = paymentMethod.trim().ifBlank { "নগদ" },
                        supplierId = supplierId,
                        supplierName = cleanSupplierName,
                        stockPurchaseId = purchaseId,
                        chalanNumber = resolvedChalan,
                        referenceCode = payRef,
                        idempotencyKey = "${idempotencyKey}_pay",
                        isDeleted = false,
                        dateKey = safeDate,
                        timestampMillis = now,
                        syncStatus = "SYNCED"
                    )
                )
                dao.insertAuditLog(
                    CapitalAuditLogEntity(
                        targetType = "CAPITAL_ENTRY",
                        targetId = payEntryId,
                        actionType = "CREATE",
                        summary = "$cleanSupplierName-কে স্টক পেমেন্ট: ${BengaliFormatters.formatTaka(paidNow)} (চালান $resolvedChalan)",
                        oldAmount = null,
                        newAmount = paidNow,
                        timestampMillis = now
                    )
                )
            }

            // 5. Recalculate supplier due & chalan paid/due cleanly
            recalculateSupplierAndChalans(supplierId)

            dao.insertAuditLog(
                CapitalAuditLogEntity(
                    targetType = "STOCK_PURCHASE",
                    targetId = purchaseId,
                    actionType = "CREATE",
                    summary = "$cleanSupplierName থেকে ${BengaliFormatters.formatNumber(totalPieces)} পিস স্টক (মোট ${
                        BengaliFormatters.formatTaka(totalCost)
                    }, নগদ ${BengaliFormatters.formatTaka(paidNow)})",
                    oldAmount = null,
                    newAmount = totalCost,
                    timestampMillis = now
                )
            )
            purchaseId
        }
    }

    suspend fun recordSupplierPayment(
        supplierId: Long,
        amount: Long,
        stockPurchaseId: Long? = null,
        paymentMethod: String = "নগদ",
        dateKey: String = BengaliFormatters.todayDateKey(),
        note: String = "",
        idempotencyKey: String = "spay_${UUID.randomUUID()}"
    ): Result<Long> = runSafe {
        val safeAmt = amount.coerceAtLeast(0L)
        require(safeAmt > 0L) { "পেমেন্টের পরিমাণ শূন্যের বেশি হতে হবে" }
        val safeDate = dateKey.ifBlank { BengaliFormatters.todayDateKey() }

        db.withTransaction {
            val existing = dao.getCapitalEntryByIdempotencyKey(idempotencyKey)
            if (existing != null) return@withTransaction existing.id

            val remainingCapital = computeRemainingCapitalInsideTx()
            if (remainingCapital <= 0L || safeAmt > remainingCapital) {
                throw IllegalStateException(
                    "মূলধনে পর্যাপ্ত টাকা নেই (অবশিষ্ট: ${BengaliFormatters.formatTaka(remainingCapital)})"
                )
            }

            val supplier = dao.getSupplierById(supplierId)
                ?: throw IllegalStateException("খামারি পাওয়া যায়নি")
            val linkedPurchase = stockPurchaseId?.let { dao.getFarmStockPurchaseById(it) }
            val now = System.currentTimeMillis()
            val refCode = "PAY-${(now % 100000L).toString().padStart(5, '0')}"

            val entryId = dao.insertCapitalEntry(
                CapitalEntryEntity(
                    entryType = CapitalEntryType.FARM_PAYMENT.name,
                    direction = CapitalDirection.OUT.name,
                    amount = safeAmt,
                    sourceOrReason = "খামারির বকেয়া পরিশোধ",
                    note = note.trim().ifBlank { "${supplier.name}-এর পাওনা পরিশোধ" }.take(300),
                    paymentMethod = paymentMethod.trim().ifBlank { "নগদ" },
                    supplierId = supplier.id,
                    supplierName = supplier.name,
                    stockPurchaseId = linkedPurchase?.id,
                    chalanNumber = linkedPurchase?.chalanNumber ?: "",
                    referenceCode = refCode,
                    idempotencyKey = idempotencyKey,
                    isDeleted = false,
                    dateKey = safeDate,
                    timestampMillis = now,
                    syncStatus = "SYNCED"
                )
            )

            recalculateSupplierAndChalans(supplier.id)

            dao.insertAuditLog(
                CapitalAuditLogEntity(
                    targetType = "CAPITAL_ENTRY",
                    targetId = entryId,
                    actionType = "CREATE",
                    summary = "${supplier.name}-কে বকেয়া পরিশোধ: ${BengaliFormatters.formatTaka(safeAmt)}",
                    oldAmount = null,
                    newAmount = safeAmt,
                    timestampMillis = now
                )
            )
            entryId
        }
    }

    suspend fun editCapitalEntry(
        entryId: Long,
        newAmount: Long,
        newSourceOrReason: String,
        newNote: String,
        newPaymentMethod: String,
        newDateKey: String
    ): Result<Unit> = runSafe {
        val safeAmt = newAmount.coerceAtLeast(0L)
        require(safeAmt > 0L) { "টাকার পরিমাণ শূন্যের বেশি হতে হবে" }

        db.withTransaction {
            val old = dao.getCapitalEntryById(entryId)
                ?: throw IllegalStateException("লেনদেনটি পাওয়া যায়নি")
            if (old.isDeleted) throw IllegalStateException("বাতিলকৃত এন্ট্রি এডিট করা যাবে না")

            val cleanReason = newSourceOrReason.trim().ifBlank { old.sourceOrReason }.take(120)
            val cleanNote = newNote.trim().take(300)
            val cleanMethod = newPaymentMethod.trim().ifBlank { old.paymentMethod }
            val cleanDate = newDateKey.trim().ifBlank { old.dateKey }

            dao.updateCapitalEntryFields(
                id = entryId,
                amount = safeAmt,
                sourceOrReason = cleanReason,
                note = cleanNote,
                paymentMethod = cleanMethod,
                dateKey = cleanDate
            )

            if (old.supplierId != null) {
                recalculateSupplierAndChalans(old.supplierId)
            }

            dao.insertAuditLog(
                CapitalAuditLogEntity(
                    targetType = "CAPITAL_ENTRY",
                    targetId = entryId,
                    actionType = "EDIT",
                    summary = "${old.supplierName.ifBlank { cleanReason }} সংশোধন: ${
                        BengaliFormatters.formatTaka(old.amount)
                    } → ${BengaliFormatters.formatTaka(safeAmt)}",
                    oldAmount = old.amount,
                    newAmount = safeAmt,
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteCapitalEntry(entryId: Long): Result<Unit> = runSafe {
        db.withTransaction {
            val old = dao.getCapitalEntryById(entryId)
                ?: throw IllegalStateException("লেনদেনটি পাওয়া যায়নি")
            if (old.isDeleted) return@withTransaction

            dao.softDeleteCapitalEntry(entryId)

            if (old.supplierId != null) {
                recalculateSupplierAndChalans(old.supplierId)
            }

            dao.insertAuditLog(
                CapitalAuditLogEntity(
                    targetType = "CAPITAL_ENTRY",
                    targetId = entryId,
                    actionType = "DELETE",
                    summary = "বাতিল: ${old.supplierName.ifBlank { old.sourceOrReason }} (${
                        BengaliFormatters.formatTaka(old.amount)
                    })",
                    oldAmount = old.amount,
                    newAmount = 0L,
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun editFarmStockPurchase(
        purchaseId: Long,
        newCases: Long,
        newLoose: Long,
        newPricePerEggPoisha: Long,
        newChalanNumber: String,
        newDateKey: String,
        newNote: String
    ): Result<Unit> = runSafe {
        db.withTransaction {
            val old = dao.getFarmStockPurchaseById(purchaseId)
                ?: throw IllegalStateException("চালান পাওয়া যায়নি")
            if (old.isDeleted) throw IllegalStateException("বাতিলকৃত চালান এডিট করা যাবে না")

            val safeCases = newCases.coerceAtLeast(0L)
            val safeLoose = newLoose.coerceAtLeast(0L)
            val newTotalPieces = (safeCases * old.piecesPerCase) + safeLoose
            require(newTotalPieces > 0L) { "ডিমের সংখ্যা শূন্য হতে পারবে না" }
            val newTotalCost = ((newTotalPieces * newPricePerEggPoisha.coerceAtLeast(0L)) / 100L)

            // Adjust Godown Stock by delta
            val pieceDelta = newTotalPieces - old.totalPieces
            val user = ensureUserRow()
            val curTotal = (user.godownCases * 30L) + user.godownLoosePieces
            val nextTotal = (curTotal + pieceDelta).coerceAtLeast(0L)
            dao.upsertUser(
                user.copy(
                    godownCases = nextTotal / 30L,
                    godownLoosePieces = nextTotal % 30L
                )
            )

            dao.updateFarmStockPurchaseFields(
                id = purchaseId,
                chalanNumber = newChalanNumber.trim().ifBlank { old.chalanNumber },
                casesCount = safeCases,
                loosePieces = safeLoose,
                piecesPerCase = old.piecesPerCase,
                totalPieces = newTotalPieces,
                pricePerEggPoisha = newPricePerEggPoisha.coerceAtLeast(0L),
                totalPurchaseCost = newTotalCost,
                note = newNote.trim().take(300),
                dateKey = newDateKey.trim().ifBlank { old.dateKey }
            )

            recalculateSupplierAndChalans(old.supplierId)

            dao.insertAuditLog(
                CapitalAuditLogEntity(
                    targetType = "STOCK_PURCHASE",
                    targetId = purchaseId,
                    actionType = "EDIT",
                    summary = "${old.supplierName} চালান (${old.chalanNumber}) সংশোধন: ${
                        BengaliFormatters.formatTaka(old.totalPurchaseCost)
                    } → ${BengaliFormatters.formatTaka(newTotalCost)}",
                    oldAmount = old.totalPurchaseCost,
                    newAmount = newTotalCost,
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteFarmStockPurchase(purchaseId: Long): Result<Unit> = runSafe {
        db.withTransaction {
            val old = dao.getFarmStockPurchaseById(purchaseId)
                ?: throw IllegalStateException("চালান পাওয়া যায়নি")
            if (old.isDeleted) return@withTransaction

            // Reverse godown pieces
            val user = ensureUserRow()
            val curTotal = (user.godownCases * 30L) + user.godownLoosePieces
            val nextTotal = (curTotal - old.totalPieces).coerceAtLeast(0L)
            dao.upsertUser(
                user.copy(
                    godownCases = nextTotal / 30L,
                    godownLoosePieces = nextTotal % 30L
                )
            )

            dao.softDeleteFarmStockPurchase(purchaseId)
            dao.softDeleteCapitalEntriesForPurchase(purchaseId)
            recalculateSupplierAndChalans(old.supplierId)

            dao.insertAuditLog(
                CapitalAuditLogEntity(
                    targetType = "STOCK_PURCHASE",
                    targetId = purchaseId,
                    actionType = "DELETE",
                    summary = "${old.supplierName} চালান (${old.chalanNumber}) বাতিল করা হয়েছে",
                    oldAmount = old.totalPurchaseCost,
                    newAmount = 0L,
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteSupplier(supplierId: Long): Result<Unit> = runSafe {
        db.withTransaction {
            val supplier = dao.getSupplierById(supplierId)
                ?: throw IllegalStateException("খামারি পাওয়া যায়নি")
            val activePurchases = dao.getActivePurchasesForSupplier(supplierId)
            val piecesToRemove = activePurchases.sumOf { it.totalPieces }
            if (piecesToRemove > 0L) {
                val user = ensureUserRow()
                val curTotal = (user.godownCases * 30L) + user.godownLoosePieces
                val nextTotal = (curTotal - piecesToRemove).coerceAtLeast(0L)
                dao.upsertUser(
                    user.copy(
                        godownCases = nextTotal / 30L,
                        godownLoosePieces = nextTotal % 30L
                    )
                )
            }
            dao.deleteCapitalEntriesForSupplier(supplierId)
            dao.deletePurchasesForSupplier(supplierId)
            dao.deleteSupplier(supplierId)
            dao.insertAuditLog(
                CapitalAuditLogEntity(
                    targetType = "SUPPLIER",
                    targetId = supplierId,
                    actionType = "DELETE",
                    summary = "খামারি স্থায়ীভাবে মুছে ফেলা হয়েছে: ${supplier.name}",
                    oldAmount = supplier.dueAmount,
                    newAmount = 0L,
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun syncPendingCapitalRecords(): Result<Unit> = runSafe {
        db.withTransaction {
            dao.markAllCapitalSynced()
            dao.markAllSynced()
        }
    }

    private suspend fun recalculateSupplierAndChalans(supplierId: Long) {
        val totalPurchased = dao.sumActivePurchasesForSupplier(supplierId)
        val totalPaid = dao.sumActivePaymentsForSupplier(supplierId)
        val dueAmount = (totalPurchased - totalPaid).coerceAtLeast(0L)
        dao.updateSupplierTotals(
            supplierId = supplierId,
            totalPurchased = totalPurchased,
            totalPaid = totalPaid,
            dueAmount = dueAmount,
            updatedAtMillis = System.currentTimeMillis()
        )

        val purchases = dao.getActivePurchasesForSupplier(supplierId)
        val directPaidMap = mutableMapOf<Long, Long>()
        var sumDirectPaid = 0L
        for (p in purchases) {
            val direct = dao.sumActivePaymentsForPurchase(p.id)
            directPaidMap[p.id] = direct
            sumDirectPaid += direct
        }
        var unlinkedPool = (totalPaid - sumDirectPaid).coerceAtLeast(0L)
        for (p in purchases) {
            val direct = directPaidMap[p.id] ?: 0L
            val remainingNeed = (p.totalPurchaseCost - direct).coerceAtLeast(0L)
            val extra = minOf(unlinkedPool, remainingNeed)
            unlinkedPool -= extra
            val paidForChalan = direct + extra
            val dueForChalan = (p.totalPurchaseCost - paidForChalan).coerceAtLeast(0L)
            dao.updatePurchasePaidAndDue(p.id, paidForChalan, dueForChalan)
        }
    }

    private suspend fun ensureUserRow(): EggUserEntity {
        val existing = dao.getUserOnce()
        if (existing != null) return existing
        val created = EggUserEntity(
            id = 1,
            displayName = "Md Milon Mia",
            roleTitle = "এসআর",
            businessName = "Milon Fresh Egg Supply",
            godownCases = 0L,
            godownLoosePieces = 0L,
            vanCases = 0L,
            vanLoosePieces = 0L,
            monthlyProfitTarget = 50000L
        )
        dao.upsertUser(created)
        return created
    }

    private suspend fun computeRemainingCapitalInsideTx(): Long {
        val active = dao.getAllCapitalEntriesOnce().filter { !it.isDeleted }
        val inTotal = active.filter { it.direction == CapitalDirection.IN.name }.sumOf { it.amount }
        val outTotal = active.filter { it.direction == CapitalDirection.OUT.name }.sumOf { it.amount }
        return inTotal - outTotal
    }

    private suspend fun <T> runSafe(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        fun computePeriodReport(
            allEntries: List<CapitalEntry>,
            startDateKey: String,
            endDateKey: String
        ): CapitalPeriodReport {
            val active = allEntries.filter { !it.isDeleted }
            val beforeStart = if (startDateKey.isBlank()) emptyList() else {
                active.filter { it.dateKey < startDateKey }
            }
            val openingIn = beforeStart.filter { it.direction == CapitalDirection.IN }.sumOf { it.amount }
            val openingOut = beforeStart.filter { it.direction == CapitalDirection.OUT }.sumOf { it.amount }
            val openingCapital = openingIn - openingOut

            val inPeriod = active.filter { entry ->
                val afterStart = startDateKey.isBlank() || entry.dateKey >= startDateKey
                val beforeEnd = endDateKey.isBlank() || entry.dateKey <= endDateKey
                afterStart && beforeEnd
            }

            val periodAdded = inPeriod
                .filter { it.entryType == CapitalEntryType.INITIAL || it.entryType == CapitalEntryType.ADDITION }
                .sumOf { it.amount }
            val periodFarmPayments = inPeriod
                .filter { it.entryType == CapitalEntryType.FARM_PAYMENT }
                .sumOf { it.amount }
            val periodOtherExpenses = inPeriod
                .filter { it.entryType == CapitalEntryType.OTHER_EXPENSE }
                .sumOf { it.amount }
            val periodTotalSpent = periodFarmPayments + periodOtherExpenses
            val closingCapital = openingCapital + periodAdded - periodTotalSpent

            return CapitalPeriodReport(
                startDateKey = startDateKey,
                endDateKey = endDateKey,
                openingCapital = openingCapital,
                periodAdded = periodAdded,
                periodFarmPayments = periodFarmPayments,
                periodOtherExpenses = periodOtherExpenses,
                periodTotalSpent = periodTotalSpent,
                closingCapital = closingCapital,
                entries = inPeriod
            )
        }
    }
}

private fun CapitalEntryEntity.toDomain() = CapitalEntry(
    id = id,
    entryType = CapitalEntryType.fromRaw(entryType),
    direction = CapitalDirection.fromRaw(direction),
    amount = amount,
    sourceOrReason = sourceOrReason,
    note = note,
    paymentMethod = paymentMethod,
    supplierId = supplierId,
    supplierName = supplierName,
    stockPurchaseId = stockPurchaseId,
    chalanNumber = chalanNumber,
    referenceCode = referenceCode,
    idempotencyKey = idempotencyKey,
    isDeleted = isDeleted,
    dateKey = dateKey,
    timestampMillis = timestampMillis,
    syncStatus = syncStatus
)

private fun SupplierEntity.toDomain() = SupplierProfile(
    id = id,
    name = name,
    phone = phone,
    address = address,
    totalPurchasedAmount = totalPurchasedAmount,
    totalPaidAmount = totalPaidAmount,
    dueAmount = dueAmount,
    updatedAtMillis = updatedAtMillis
)

private fun FarmStockPurchaseEntity.toDomain() = FarmStockPurchase(
    id = id,
    chalanNumber = chalanNumber,
    supplierId = supplierId,
    supplierName = supplierName,
    casesCount = casesCount,
    loosePieces = loosePieces,
    piecesPerCase = piecesPerCase,
    totalPieces = totalPieces,
    pricePerEggPoisha = pricePerEggPoisha,
    totalPurchaseCost = totalPurchaseCost,
    paidAgainstChalan = paidAgainstChalan,
    dueAgainstChalan = dueAgainstChalan,
    note = note,
    isDeleted = isDeleted,
    dateKey = dateKey,
    timestampMillis = timestampMillis,
    idempotencyKey = idempotencyKey
)
