package com.example.data

import androidx.room.withTransaction
import com.example.model.ActivityCategory
import com.example.model.ActivityLogRecord
import com.example.model.AppSettingsRecord
import com.example.model.AttendanceStatus
import com.example.model.BakiLedgerRecord
import com.example.model.BengaliFormatters
import com.example.model.BrokenEggRecord
import com.example.model.CapitalDirection
import com.example.model.CapitalEntryType
import com.example.model.CatalogProduct
import com.example.model.DamageReturnRecord
import com.example.model.DamageType
import com.example.model.HouseholdSaleRecord
import com.example.model.PersonalDirection
import com.example.model.PersonalLedgerRecord
import com.example.model.RoutePlanShopRecord
import com.example.model.RoutePlanWithShops
import com.example.model.SrCompanionCalculator
import com.example.model.StockMovementRecord
import com.example.model.StockMovementType
import com.example.model.TxStatus
import com.example.model.TxType
import com.example.model.WorkerAttendanceRecord
import com.example.model.WorkerProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class SrCompanionRepository(
    private val db: EggLocalDatabase
) {
    private val dao: SrCompanionDao = db.srCompanionDao()
    private val coreDao: EggSupplyDao = db.eggSupplyDao()

    fun observeSettings(): Flow<AppSettingsRecord> =
        dao.observeSettings().map { entity ->
            if (entity == null) AppSettingsRecord()
            else AppSettingsRecord(
                caseCommissionRate = entity.caseCommissionRate,
                caseCommissionThreshold = entity.caseCommissionThreshold,
                manualCasesToday = entity.manualCasesToday,
                manualCasesDateKey = entity.manualCasesDateKey,
                businessPhone = entity.businessPhone,
                businessAddress = entity.businessAddress,
                archivedMemoIds = entity.archivedMemoIdsCsv
                    .split(",")
                    .mapNotNull { it.trim().toLongOrNull() }
                    .toSet()
            )
        }

    fun observeCatalogProducts(): Flow<List<CatalogProduct>> =
        dao.observeCatalogProducts().map { list ->
            list.map {
                CatalogProduct(
                    id = it.id,
                    name = it.name,
                    eggSize = it.eggSize,
                    eggQuality = it.eggQuality,
                    imagePath = it.imagePath,
                    unitLabel = it.unitLabel,
                    cartonSize = it.cartonSize,
                    purchasePricePerCase = it.purchasePricePerCase,
                    wholesalePricePerCase = it.wholesalePricePerCase,
                    retailPricePerCase = it.retailPricePerCase,
                    stockPieces = it.stockPieces,
                    lowStockThreshold = it.lowStockThreshold,
                    offerText = it.offerText,
                    isActive = it.isActive
                )
            }
        }

    fun observeStockMovements(): Flow<List<StockMovementRecord>> =
        dao.observeStockMovements().map { list ->
            list.map {
                StockMovementRecord(
                    id = it.id,
                    productId = it.productId,
                    productName = it.productName,
                    movementType = StockMovementType.fromRaw(it.movementType),
                    piecesDelta = it.piecesDelta,
                    note = it.note,
                    dateKey = it.dateKey,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    fun observeBrokenEggs(): Flow<List<BrokenEggRecord>> =
        dao.observeBrokenEggs().map { list ->
            list.map {
                BrokenEggRecord(
                    id = it.id,
                    productId = it.productId,
                    productName = it.productName,
                    quantity = it.quantity,
                    costLoss = it.costLoss,
                    soldQuantity = it.soldQuantity,
                    recoveryAmount = it.recoveryAmount,
                    status = it.status,
                    note = it.note,
                    dateKey = it.dateKey,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    fun observeDamageReturns(): Flow<List<DamageReturnRecord>> =
        dao.observeDamageReturns().map { list ->
            list.map {
                DamageReturnRecord(
                    id = it.id,
                    damageType = DamageType.fromRaw(it.damageType),
                    productId = it.productId,
                    productName = it.productName,
                    shopName = it.shopName,
                    quantity = it.quantity,
                    lossAmount = it.lossAmount,
                    note = it.note,
                    dateKey = it.dateKey,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    fun observeHouseholdSales(): Flow<List<HouseholdSaleRecord>> =
        dao.observeHouseholdSales().map { list ->
            list.map {
                HouseholdSaleRecord(
                    id = it.id,
                    customerName = it.customerName,
                    phone = it.phone,
                    productId = it.productId,
                    productName = it.productName,
                    quantity = it.quantity,
                    unitRate = it.unitRate,
                    totalAmount = it.totalAmount,
                    paidAmount = it.paidAmount,
                    dueAmount = it.dueAmount,
                    profitAmount = it.profitAmount,
                    note = it.note,
                    dateKey = it.dateKey,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    fun observeBakiEntries(): Flow<List<BakiLedgerRecord>> =
        dao.observeBakiEntries().map { list ->
            list.map {
                BakiLedgerRecord(
                    id = it.id,
                    shopId = it.shopId,
                    shopName = it.shopName,
                    dateKey = it.dateKey,
                    casesCount = it.casesCount,
                    piecesCount = it.piecesCount,
                    ratePerCase = it.ratePerCase,
                    totalAmount = it.totalAmount,
                    paidAmount = it.paidAmount,
                    note = it.note,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    fun observePersonalEntries(): Flow<List<PersonalLedgerRecord>> =
        dao.observePersonalEntries().map { list ->
            list.map {
                PersonalLedgerRecord(
                    id = it.id,
                    direction = PersonalDirection.fromRaw(it.direction),
                    personName = it.personName,
                    phone = it.phone,
                    amount = it.amount,
                    settledAmount = it.settledAmount,
                    isSettled = it.isSettled,
                    note = it.note,
                    dateKey = it.dateKey,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    fun observeRoutePlansWithShops(): Flow<List<RoutePlanWithShops>> =
        combine(dao.observeRoutePlans(), dao.observeRoutePlanShops()) { plans, planShops ->
            val grouped = planShops.groupBy { it.routePlanId }
            plans.map { plan ->
                RoutePlanWithShops(
                    id = plan.id,
                    name = plan.name,
                    area = plan.area,
                    dateKey = plan.dateKey,
                    createdAtMillis = plan.createdAtMillis,
                    shops = grouped[plan.id].orEmpty().map { s ->
                        RoutePlanShopRecord(
                            id = s.id,
                            routePlanId = s.routePlanId,
                            shopId = s.shopId,
                            shopName = s.shopName,
                            phone = s.phone,
                            areaName = s.areaName,
                            visited = s.visited,
                            visitedAtMillis = s.visitedAtMillis,
                            sequenceOrder = s.sequenceOrder
                        )
                    }
                )
            }
        }

    fun observeWorkers(): Flow<List<WorkerProfile>> =
        dao.observeWorkers().map { list ->
            list.map {
                WorkerProfile(
                    id = it.id,
                    name = it.name,
                    designation = it.designation,
                    phone = it.phone,
                    address = it.address,
                    startDateKey = it.startDateKey,
                    monthlySalary = it.monthlySalary,
                    allowance = it.allowance,
                    advanceTaken = it.advanceTaken,
                    deduction = it.deduction,
                    isActive = it.isActive
                )
            }
        }

    fun observeWorkerAttendance(): Flow<List<WorkerAttendanceRecord>> =
        dao.observeWorkerAttendance().map { list ->
            list.map {
                WorkerAttendanceRecord(
                    id = it.id,
                    workerId = it.workerId,
                    dateKey = it.dateKey,
                    monthKey = it.monthKey,
                    status = AttendanceStatus.fromRaw(it.status),
                    note = it.note
                )
            }
        }

    fun observeActivityLogs(): Flow<List<ActivityLogRecord>> =
        dao.observeActivityLogs().map { list ->
            list.map {
                ActivityLogRecord(
                    id = it.id,
                    category = ActivityCategory.fromRaw(it.category),
                    title = it.title,
                    detail = it.detail,
                    phone = it.phone,
                    dateKey = it.dateKey,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    suspend fun ensureDefaultsSeeded() {
        try {
            db.withTransaction {
                val settings = dao.getSettingsOnce()
                if (settings == null) {
                    dao.upsertSettings(AppSettingsEntity(id = 1, catalogSeeded = true))
                } else if (!settings.catalogSeeded) {
                    dao.upsertSettings(settings.copy(catalogSeeded = true))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    suspend fun updateBusinessContact(phone: String, address: String): Result<Unit> = runSafe {
        val current = dao.getSettingsOnce() ?: AppSettingsEntity(id = 1)
        dao.upsertSettings(
            current.copy(
                businessPhone = phone.trim().ifBlank { "01610340207" }.take(30),
                businessAddress = address.trim().take(160)
            )
        )
    }

    suspend fun updateCaseCommissionSettings(
        ratePerCase: Long,
        threshold: Long,
        manualCasesToday: Long?
    ): Result<Unit> = runSafe {
        val current = dao.getSettingsOnce() ?: AppSettingsEntity(id = 1)
        val todayKey = BengaliFormatters.todayDateKey()
        dao.upsertSettings(
            current.copy(
                caseCommissionRate = ratePerCase.coerceAtLeast(0L),
                caseCommissionThreshold = threshold.coerceAtLeast(0L),
                manualCasesToday = manualCasesToday ?: -1L,
                manualCasesDateKey = if (manualCasesToday != null) todayKey else ""
            )
        )
    }

    suspend fun upsertCatalogProduct(
        product: CatalogProduct,
        deductCapitalForAddedStock: Boolean = true,
        exactAddedCost: Long? = null
    ): Result<Unit> = runSafe {
        db.withTransaction {
            val isNew = product.id == 0L
            val existing = if (!isNew) dao.getCatalogProductById(product.id) else null
            val safeStock = product.stockPieces.coerceAtLeast(0L)
            val safeCarton = product.cartonSize.coerceIn(1L, 100L)
            val safePurchase = product.purchasePricePerCase.coerceAtLeast(0L)
            val delta = if (isNew) safeStock else (safeStock - (existing?.stockPieces ?: 0L))

            if (delta > 0L && deductCapitalForAddedStock) {
                val remainingCap = computeRemainingCapitalInsideTx()
                if (remainingCap <= 0L) {
                    throw IllegalStateException("মূলধন নেই! আগে মূলধন যোগ করুন, তারপর ডিম স্টক করুন।")
                }
                val computedCost = kotlin.math.round(
                    (delta.toDouble() / safeCarton.toDouble()) * safePurchase.toDouble()
                ).toLong().coerceAtLeast(0L)
                val stockCost = (exactAddedCost ?: computedCost).coerceAtLeast(0L)
                if (stockCost > remainingCap) {
                    throw IllegalStateException(
                        "মূলধনে পর্যাপ্ত টাকা নেই (প্রয়োজন ${BengaliFormatters.formatTaka(stockCost)}, অবশিষ্ট ${
                            BengaliFormatters.formatTaka(remainingCap)
                        })"
                    )
                }
                if (stockCost > 0L) {
                    val now = System.currentTimeMillis()
                    coreDao.insertCapitalEntry(
                        CapitalEntryEntity(
                            entryType = CapitalEntryType.FARM_PAYMENT.name,
                            direction = CapitalDirection.OUT.name,
                            amount = stockCost,
                            sourceOrReason = "ডিম স্টক ক্রয়",
                            note = "${product.name.trim()} (${delta} পিস)",
                            paymentMethod = "নগদ",
                            supplierId = null,
                            supplierName = product.name.trim(),
                            stockPurchaseId = null,
                            chalanNumber = "",
                            referenceCode = "STK-${(now % 100000L).toString().padStart(5, '0')}",
                            idempotencyKey = "cat_stk_${now}_${product.name.hashCode()}",
                            isDeleted = false,
                            dateKey = BengaliFormatters.todayDateKey(),
                            timestampMillis = now,
                            syncStatus = "SYNCED"
                        )
                    )
                }
            }

            val savedId = dao.upsertCatalogProduct(
                CatalogProductEntity(
                    id = product.id,
                    name = product.name.trim().ifBlank { "নতুন ডিম" }.take(80),
                    eggSize = product.eggSize.trim().take(40),
                    eggQuality = product.eggQuality.trim().take(40),
                    imagePath = product.imagePath.trim(),
                    unitLabel = product.unitLabel.trim().ifBlank { "পিস" }.take(20),
                    cartonSize = safeCarton,
                    purchasePricePerCase = safePurchase,
                    wholesalePricePerCase = product.wholesalePricePerCase.coerceAtLeast(0L),
                    retailPricePerCase = product.retailPricePerCase.coerceAtLeast(0L),
                    stockPieces = safeStock,
                    lowStockThreshold = product.lowStockThreshold.coerceAtLeast(0L),
                    offerText = product.offerText.trim().take(24),
                    isActive = product.isActive
                )
            )
            if (delta != 0L) {
                dao.insertStockMovement(
                    StockMovementEntity(
                        productId = savedId,
                        productName = product.name.trim().ifBlank { "নতুন ডিম" },
                        movementType = if (delta > 0L) StockMovementType.IN.name else StockMovementType.ADJUSTMENT.name,
                        piecesDelta = delta,
                        note = if (isNew) "নতুন ডিম স্টক ও ছবি যোগ" else "ডিম স্টক আপডেট",
                        dateKey = BengaliFormatters.todayDateKey(),
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
                adjustGodownUserPieces(delta)
            }
        }
    }

    suspend fun deleteCatalogProduct(id: Long): Result<Unit> = runSafe {
        dao.deleteCatalogProduct(id)
    }

    suspend fun adjustProductStock(
        productId: Long,
        addPieces: Long,
        movementType: StockMovementType,
        note: String
    ): Result<Unit> = runSafe {
        db.withTransaction {
            val product = dao.getCatalogProductById(productId)
                ?: throw IllegalArgumentException("পণ্য খুঁজে পাওয়া যায়নি")

            if (addPieces > 0L && (movementType == StockMovementType.IN || movementType == StockMovementType.ADJUSTMENT)) {
                val remainingCap = computeRemainingCapitalInsideTx()
                if (remainingCap <= 0L) {
                    throw IllegalStateException("মূলধন নেই! আগে মূলধন যোগ করুন, তারপর ডিম স্টক করুন।")
                }
                val carton = product.cartonSize.coerceAtLeast(1L)
                val stockCost = kotlin.math.round(
                    (addPieces.toDouble() / carton.toDouble()) * product.purchasePricePerCase.toDouble()
                ).toLong().coerceAtLeast(0L)
                if (stockCost > remainingCap) {
                    throw IllegalStateException(
                        "মূলধনে পর্যাপ্ত টাকা নেই (প্রয়োজন ${BengaliFormatters.formatTaka(stockCost)}, অবশিষ্ট ${
                            BengaliFormatters.formatTaka(remainingCap)
                        })"
                    )
                }
                if (stockCost > 0L) {
                    val now = System.currentTimeMillis()
                    coreDao.insertCapitalEntry(
                        CapitalEntryEntity(
                            entryType = CapitalEntryType.FARM_PAYMENT.name,
                            direction = CapitalDirection.OUT.name,
                            amount = stockCost,
                            sourceOrReason = "ডিম স্টক যোগ",
                            note = "${product.name} (+${addPieces} পিস)",
                            paymentMethod = "নগদ",
                            supplierId = null,
                            supplierName = product.name,
                            stockPurchaseId = null,
                            chalanNumber = "",
                            referenceCode = "ADJ-${(now % 100000L).toString().padStart(5, '0')}",
                            idempotencyKey = "adj_stk_${productId}_$now",
                            isDeleted = false,
                            dateKey = BengaliFormatters.todayDateKey(),
                            timestampMillis = now,
                            syncStatus = "SYNCED"
                        )
                    )
                }
            }

            val nextStock = (product.stockPieces + addPieces).coerceAtLeast(0L)
            dao.updateProductStock(productId, nextStock)
            dao.insertStockMovement(
                StockMovementEntity(
                    productId = productId,
                    productName = product.name,
                    movementType = movementType.name,
                    piecesDelta = addPieces,
                    note = note.trim().take(200),
                    dateKey = BengaliFormatters.todayDateKey(),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            if (movementType == StockMovementType.IN || movementType == StockMovementType.ADJUSTMENT) {
                adjustGodownUserPieces(addPieces)
            }
        }
    }

    suspend fun syncCatalogAfterFarmStock(
        name: String,
        eggSize: String,
        eggQuality: String,
        imagePath: String,
        addedPieces: Long,
        purchasePerCase: Long,
        wholesalePerCase: Long
    ): Result<Unit> = runSafe {
        if (addedPieces <= 0L) return@runSafe
        val cleanName = name.trim().ifBlank { "খামারি ডিম" }
        db.withTransaction {
            val existing = dao.getAllCatalogProductsOnce().firstOrNull {
                it.name.equals(cleanName, ignoreCase = true) &&
                    it.eggSize.equals(eggSize.trim(), ignoreCase = true)
            }
            if (existing != null) {
                dao.upsertCatalogProduct(
                    existing.copy(
                        eggQuality = eggQuality.trim().ifBlank { existing.eggQuality },
                        imagePath = imagePath.ifBlank { existing.imagePath },
                        purchasePricePerCase = purchasePerCase.coerceAtLeast(0L),
                        wholesalePricePerCase = wholesalePerCase.coerceAtLeast(purchasePerCase),
                        retailPricePerCase = (wholesalePerCase + 15L).coerceAtLeast(wholesalePerCase),
                        stockPieces = existing.stockPieces + addedPieces
                    )
                )
            } else {
                dao.upsertCatalogProduct(
                    CatalogProductEntity(
                        name = cleanName.take(80),
                        eggSize = eggSize.trim().take(40),
                        eggQuality = eggQuality.trim().take(40),
                        imagePath = imagePath.trim(),
                        cartonSize = 30L,
                        purchasePricePerCase = purchasePerCase.coerceAtLeast(0L),
                        wholesalePricePerCase = wholesalePerCase.coerceAtLeast(purchasePerCase),
                        retailPricePerCase = (wholesalePerCase + 15L).coerceAtLeast(wholesalePerCase),
                        stockPieces = addedPieces,
                        lowStockThreshold = 150L,
                        offerText = ""
                    )
                )
            }
            dao.insertStockMovement(
                StockMovementEntity(
                    productId = existing?.id,
                    productName = cleanName,
                    movementType = StockMovementType.IN.name,
                    piecesDelta = addedPieces,
                    note = "খামারি স্টক চালান (ক্রয় ৳$purchasePerCase/কেস • বিক্রয় ৳$wholesalePerCase/কেস)",
                    dateKey = BengaliFormatters.todayDateKey(),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun transferGodownVanStock(
        toVan: Boolean,
        casesCount: Long,
        loosePieces: Long,
        note: String
    ): Result<Unit> = runSafe {
        val totalPcs = (casesCount.coerceAtLeast(0L) * 30L) + loosePieces.coerceAtLeast(0L)
        if (totalPcs <= 0L) throw IllegalArgumentException("সঠিক পরিমাণ দিন")
        db.withTransaction {
            val user = coreDao.getUserOnce() ?: throw IllegalArgumentException("ব্যবহারকারীর তথ্য নেই")
            val godownPcs = (user.godownCases * 30L) + user.godownLoosePieces
            val vanPcs = (user.vanCases * 30L) + user.vanLoosePieces
            val (nextGodown, nextVan) = if (toVan) {
                if (totalPcs > godownPcs) throw IllegalArgumentException("গোডাউনে পর্যাপ্ত ডিম নেই")
                (godownPcs - totalPcs) to (vanPcs + totalPcs)
            } else {
                if (totalPcs > vanPcs) throw IllegalArgumentException("ভ্যানে পর্যাপ্ত ডিম নেই")
                (godownPcs + totalPcs) to (vanPcs - totalPcs)
            }
            coreDao.upsertUser(
                user.copy(
                    godownCases = nextGodown / 30L,
                    godownLoosePieces = nextGodown % 30L,
                    vanCases = nextVan / 30L,
                    vanLoosePieces = nextVan % 30L
                )
            )
            dao.insertStockMovement(
                StockMovementEntity(
                    productId = null,
                    productName = if (toVan) "গোডাউন → ভ্যান স্টক" else "ভ্যান → গোডাউন স্টক",
                    movementType = if (toVan) StockMovementType.TRANSFER_TO_VAN.name else StockMovementType.TRANSFER_TO_GODOWN.name,
                    piecesDelta = if (toVan) -totalPcs else totalPcs,
                    note = note.trim().ifBlank { "${casesCount} কেস ${loosePieces} পিস ট্রান্সফার" },
                    dateKey = BengaliFormatters.todayDateKey(),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun recordBrokenEgg(
        product: CatalogProduct?,
        quantity: Long,
        costLoss: Long,
        note: String
    ): Result<Unit> = runSafe {
        if (quantity <= 0L) throw IllegalArgumentException("ভাঙা ডিমের সংখ্যা দিন")
        val prodName = product?.name ?: "বয়লার ডিম"
        val now = System.currentTimeMillis()
        val today = BengaliFormatters.todayDateKey()
        db.withTransaction {
            dao.insertBrokenEgg(
                BrokenEggEntity(
                    productId = product?.id,
                    productName = prodName,
                    quantity = quantity,
                    costLoss = costLoss.coerceAtLeast(0L),
                    soldQuantity = 0L,
                    recoveryAmount = 0L,
                    status = "UNSOLD",
                    note = note.trim().take(200),
                    dateKey = today,
                    createdAtMillis = now
                )
            )
            if (product != null) {
                val cur = dao.getCatalogProductById(product.id)
                if (cur != null) {
                    dao.updateProductStock(product.id, (cur.stockPieces - quantity).coerceAtLeast(0L))
                }
            }
            adjustGodownUserPieces(-quantity)
            dao.insertStockMovement(
                StockMovementEntity(
                    productId = product?.id,
                    productName = prodName,
                    movementType = StockMovementType.BROKEN.name,
                    piecesDelta = -quantity,
                    note = note.trim().ifBlank { "ভাঙা ডিম রেকর্ড" },
                    dateKey = today,
                    createdAtMillis = now
                )
            )
            coreDao.insertTransaction(
                TransactionEntity(
                    txType = TxType.BROKEN_EGG.name,
                    shopId = null,
                    shopName = "$prodName (ভাঙা)",
                    casesCount = quantity / 30L,
                    piecesCount = quantity,
                    ratePerCase = 0L,
                    totalAmount = costLoss.coerceAtLeast(0L),
                    paidAmount = 0L,
                    dueAmount = 0L,
                    profitAmount = -costLoss.coerceAtLeast(0L),
                    status = TxStatus.COMPLETED.name,
                    synced = false,
                    note = note.trim().ifBlank { "ভাঙা ডিম ক্ষতি" },
                    dateKey = today,
                    monthKey = BengaliFormatters.currentMonthKey(),
                    createdAtMillis = now
                )
            )
        }
    }

    suspend fun sellBrokenEggsFifo(
        sellQuantity: Long,
        saleAmount: Long,
        note: String
    ): Result<Unit> = runSafe {
        if (sellQuantity <= 0L) throw IllegalArgumentException("বিক্রির পরিমাণ দিন")
        db.withTransaction {
            val all = dao.getAllBrokenEggsOnce().map {
                BrokenEggRecord(
                    id = it.id,
                    productId = it.productId,
                    productName = it.productName,
                    quantity = it.quantity,
                    costLoss = it.costLoss,
                    soldQuantity = it.soldQuantity,
                    recoveryAmount = it.recoveryAmount,
                    status = it.status,
                    note = it.note,
                    dateKey = it.dateKey,
                    createdAtMillis = it.createdAtMillis
                )
            }
            val allocations = SrCompanionCalculator.allocateBrokenSaleFifo(all, sellQuantity, saleAmount.coerceAtLeast(0L))
            if (allocations.isEmpty()) throw IllegalArgumentException("বিক্রি করার মতো অবশিষ্ট ভাঙা ডিম নেই")

            allocations.forEach { alloc ->
                dao.updateBrokenEggSale(
                    id = alloc.recordId,
                    soldQty = alloc.newSoldQtyTotal,
                    recoveryAmt = alloc.newRecoveryTotal,
                    status = alloc.newStatus
                )
            }
            val totalSold = allocations.sumOf { it.newlySoldQty }
            if (saleAmount > 0L) {
                val now = System.currentTimeMillis()
                val today = BengaliFormatters.todayDateKey()
                val txId = coreDao.insertTransaction(
                    TransactionEntity(
                        txType = TxType.COLLECTION.name,
                        shopId = null,
                        shopName = "ভাঙা ডিম বিক্রি ($totalSold পিস)",
                        casesCount = totalSold / 30L,
                        piecesCount = totalSold,
                        ratePerCase = 0L,
                        totalAmount = saleAmount,
                        paidAmount = saleAmount,
                        dueAmount = 0L,
                        profitAmount = saleAmount,
                        status = TxStatus.COMPLETED.name,
                        synced = true,
                        note = note.trim().ifBlank { "ভাঙা ডিম রিকভারি আয়" },
                        dateKey = today,
                        monthKey = BengaliFormatters.currentMonthKey(),
                        createdAtMillis = now
                    )
                )
                creditCashToCapitalInsideTx(
                    amount = saleAmount,
                    source = "ভাঙা ডিম বিক্রি মূলধনে জমা",
                    note = "$totalSold পিস ভাঙা ডিম",
                    refCode = "BRK-$txId",
                    idempotencyKey = "sales_cap_brk_${txId}_$now"
                )
            }
        }
    }

    suspend fun separateSmallEggs(
        sourceProduct: CatalogProduct?,
        quantity: Long,
        note: String
    ): Result<Unit> = runSafe {
        if (quantity <= 0L) throw IllegalArgumentException("ছোট ডিমের সংখ্যা দিন")
        db.withTransaction {
            val sourceName = sourceProduct?.name ?: "বয়লার ডিম"
            if (sourceProduct != null) {
                val cur = dao.getCatalogProductById(sourceProduct.id)
                if (cur != null) {
                    dao.updateProductStock(sourceProduct.id, (cur.stockPieces - quantity).coerceAtLeast(0L))
                }
            }
            val smallProduct = dao.getAllCatalogProductsOnce()
                .firstOrNull { it.name.contains("ছোট") && it.id != sourceProduct?.id }
            if (smallProduct != null) {
                dao.updateProductStock(smallProduct.id, smallProduct.stockPieces + quantity)
            }
            dao.insertStockMovement(
                StockMovementEntity(
                    productId = sourceProduct?.id,
                    productName = "$sourceName → ছোট ডিম",
                    movementType = StockMovementType.SMALL.name,
                    piecesDelta = -quantity,
                    note = note.trim().ifBlank { "$quantity পিস ছোট ডিম আলাদা করা হয়েছে" },
                    dateKey = BengaliFormatters.todayDateKey(),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun addDamageReturn(
        type: DamageType,
        product: CatalogProduct?,
        shopName: String,
        quantity: Long,
        lossAmount: Long,
        note: String
    ): Result<Unit> = runSafe {
        if (quantity <= 0L) throw IllegalArgumentException("ডিমের পরিমাণ দিন")
        val prodName = product?.name ?: "বয়লার ডিম"
        val today = BengaliFormatters.todayDateKey()
        val now = System.currentTimeMillis()
        db.withTransaction {
            dao.insertDamageReturn(
                DamageReturnEntity(
                    damageType = type.name,
                    productId = product?.id,
                    productName = prodName,
                    shopName = shopName.trim().take(100),
                    quantity = quantity,
                    lossAmount = lossAmount.coerceAtLeast(0L),
                    note = note.trim().take(200),
                    dateKey = today,
                    createdAtMillis = now
                )
            )
            if (product != null) {
                val cur = dao.getCatalogProductById(product.id)
                if (cur != null) {
                    dao.updateProductStock(product.id, (cur.stockPieces - quantity).coerceAtLeast(0L))
                }
            }
            adjustGodownUserPieces(-quantity)
            dao.insertStockMovement(
                StockMovementEntity(
                    productId = product?.id,
                    productName = prodName,
                    movementType = StockMovementType.RETURN.name,
                    piecesDelta = -quantity,
                    note = "${type.bnLabel}: ${shopName.ifBlank { note }}",
                    dateKey = today,
                    createdAtMillis = now
                )
            )
        }
    }

    suspend fun addHouseholdSale(
        customerName: String,
        phone: String,
        product: CatalogProduct?,
        quantity: Long,
        unitRate: Long,
        paidAmount: Long,
        profitAmount: Long,
        note: String
    ): Result<Unit> = runSafe {
        if (quantity <= 0L) throw IllegalArgumentException("সঠিক পরিমাণ দিন")
        val total = (quantity * unitRate).coerceAtLeast(0L)
        val paid = paidAmount.coerceIn(0L, total)
        val due = (total - paid).coerceAtLeast(0L)
        val prodName = product?.name ?: "বয়লার ডিম"
        val today = BengaliFormatters.todayDateKey()
        val now = System.currentTimeMillis()
        db.withTransaction {
            dao.insertHouseholdSale(
                HouseholdSaleEntity(
                    customerName = customerName.trim().ifBlank { "বাসাবাড়ি ক্রেতা" }.take(80),
                    phone = phone.trim().take(30),
                    productId = product?.id,
                    productName = prodName,
                    quantity = quantity,
                    unitRate = unitRate,
                    totalAmount = total,
                    paidAmount = paid,
                    dueAmount = due,
                    profitAmount = profitAmount,
                    note = note.trim().take(200),
                    dateKey = today,
                    createdAtMillis = now
                )
            )
            if (product != null) {
                val cur = dao.getCatalogProductById(product.id)
                if (cur != null) {
                    dao.updateProductStock(product.id, (cur.stockPieces - quantity).coerceAtLeast(0L))
                }
            }
            adjustGodownUserPieces(-quantity)
            dao.insertStockMovement(
                StockMovementEntity(
                    productId = product?.id,
                    productName = prodName,
                    movementType = StockMovementType.HOUSEHOLD.name,
                    piecesDelta = -quantity,
                    note = "খুচরা বিক্রি: ${customerName.ifBlank { "বাসাবাড়ি" }}",
                    dateKey = today,
                    createdAtMillis = now
                )
            )
            if (paid > 0L) {
                creditCashToCapitalInsideTx(
                    amount = paid,
                    source = "বাসাবাড়ি বিক্রি মূলধনে জমা",
                    note = "${customerName.ifBlank { "বাসাবাড়ি" }} ($quantity পিস)",
                    refCode = "HH-${now % 100000L}",
                    idempotencyKey = "sales_cap_hh_${now}_$quantity"
                )
            }
        }
    }

    suspend fun collectHouseholdDue(saleId: Long, collectAmount: Long): Result<Unit> = runSafe {
        if (collectAmount <= 0L) throw IllegalArgumentException("জমার পরিমাণ দিন")
        db.withTransaction {
            val sale = dao.getHouseholdSaleById(saleId) ?: throw IllegalArgumentException("তথ্য পাওয়া যায়নি")
            val actualCollect = collectAmount.coerceAtMost(sale.dueAmount)
            val newPaid = (sale.paidAmount + actualCollect).coerceAtMost(sale.totalAmount)
            val newDue = (sale.totalAmount - newPaid).coerceAtLeast(0L)
            dao.updateHouseholdSalePayment(saleId, newPaid, newDue)
            if (actualCollect > 0L) {
                val now = System.currentTimeMillis()
                creditCashToCapitalInsideTx(
                    amount = actualCollect,
                    source = "বাসাবাড়ি বাকি আদায় মূলধনে জমা",
                    note = sale.customerName,
                    refCode = "HHC-${saleId}",
                    idempotencyKey = "sales_cap_hhc_${saleId}_$now"
                )
            }
        }
    }

    suspend fun deleteHouseholdSale(saleId: Long): Result<Unit> = runSafe {
        db.withTransaction {
            val sale = dao.getHouseholdSaleById(saleId) ?: return@withTransaction
            dao.deleteHouseholdSale(saleId)
            if (sale.productId != null) {
                val prod = dao.getCatalogProductById(sale.productId)
                if (prod != null) {
                    dao.updateProductStock(prod.id, prod.stockPieces + sale.quantity)
                }
            }
            adjustGodownUserPieces(sale.quantity)
        }
    }

    suspend fun addManualBakiEntry(
        shop: com.example.model.ShopRecord?,
        customShopName: String,
        dateKey: String,
        casesCount: Long,
        loosePieces: Long,
        ratePerCase: Long,
        note: String
    ): Result<Unit> = runSafe {
        val totalPcs = (casesCount.coerceAtLeast(0L) * 30L) + loosePieces.coerceAtLeast(0L)
        val totalAmt = if (totalPcs > 0L) {
            kotlin.math.round((totalPcs.toDouble() / 30.0) * ratePerCase.coerceAtLeast(0L).toDouble()).toLong()
        } else {
            ratePerCase.coerceAtLeast(0L)
        }
        if (totalAmt <= 0L) throw IllegalArgumentException("সঠিক পরিমাণ বা টাকা দিন")
        val finalName = (shop?.name ?: customShopName).trim().ifBlank { "পুরানো বাকি" }.take(100)
        db.withTransaction {
            val resolvedShopId = shop?.id?.toLongOrNull()
                ?: coreDao.findShopByName(finalName)?.id
                ?: coreDao.insertShop(
                    ShopEntity(
                        name = finalName,
                        routeName = "বাকি খাতা",
                        phone = "",
                        dueAmount = 0L,
                        distanceMeters = 0L
                    )
                )
            dao.insertBakiEntry(
                BakiLedgerEntity(
                    shopId = resolvedShopId,
                    shopName = finalName,
                    dateKey = dateKey.ifBlank { BengaliFormatters.todayDateKey() },
                    casesCount = casesCount.coerceAtLeast(0L),
                    piecesCount = totalPcs,
                    ratePerCase = ratePerCase.coerceAtLeast(0L),
                    totalAmount = totalAmt,
                    paidAmount = 0L,
                    note = note.trim().take(200),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            val latest = coreDao.getShopById(resolvedShopId)
            if (latest != null) {
                coreDao.updateShopDue(resolvedShopId, latest.dueAmount + totalAmt)
            }
        }
    }

    suspend fun recordOrderDueInBakiLedger(
        shop: com.example.model.ShopRecord?,
        shopName: String,
        dateKey: String,
        casesCount: Long,
        loosePieces: Long,
        ratePerCase: Long,
        totalAmount: Long,
        paidAmount: Long,
        note: String
    ): Result<Unit> = runSafe {
        val due = (totalAmount - paidAmount).coerceAtLeast(0L)
        if (due <= 0L) return@runSafe
        val finalName = (shop?.name ?: shopName).trim().ifBlank { "অজ্ঞাত দোকান (Walk-in)" }.take(100)
        val shopIdLong = shop?.id?.toLongOrNull() ?: coreDao.getAllShopsOnce()
            .firstOrNull { it.name.equals(finalName, ignoreCase = true) }?.id
        val totalPcs = (casesCount.coerceAtLeast(0L) * 30L) + loosePieces.coerceAtLeast(0L)
        dao.insertBakiEntry(
            BakiLedgerEntity(
                shopId = shopIdLong,
                shopName = finalName,
                dateKey = dateKey.trim().ifBlank { BengaliFormatters.todayDateKey() },
                casesCount = casesCount.coerceAtLeast(0L),
                piecesCount = totalPcs,
                ratePerCase = ratePerCase.coerceAtLeast(0L),
                totalAmount = totalAmount.coerceAtLeast(0L),
                paidAmount = paidAmount.coerceIn(0L, totalAmount.coerceAtLeast(0L)),
                note = note.trim().take(200),
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun settleBakiEntriesForCollection(
        shopId: Long?,
        shopName: String,
        collectedAmount: Long
    ): Result<Unit> = runSafe {
        if (collectedAmount <= 0L) return@runSafe
        val cleanName = shopName.trim()
        db.withTransaction {
            val byId = if (shopId != null) dao.getOpenBakiEntriesForShopId(shopId) else emptyList()
            val byName = if (cleanName.isNotBlank()) dao.getOpenBakiEntriesForShopName(cleanName) else emptyList()
            val openEntries = (byId + byName).distinctBy { it.id }.sortedBy { it.createdAtMillis }
            var remaining = collectedAmount
            for (entry in openEntries) {
                if (remaining <= 0L) break
                val openDue = (entry.totalAmount - entry.paidAmount).coerceAtLeast(0L)
                val apply = minOf(remaining, openDue)
                if (apply > 0L) {
                    dao.updateBakiPaidAmount(entry.id, entry.paidAmount + apply)
                    remaining -= apply
                }
            }
        }
    }

    suspend fun deleteBakiEntry(entryId: Long): Result<Unit> = runSafe {
        db.withTransaction {
            val entry = dao.getBakiEntryById(entryId) ?: return@withTransaction
            val remainingDue = (entry.totalAmount - entry.paidAmount).coerceAtLeast(0L)
            if (remainingDue > 0L) {
                val shop = entry.shopId?.let { coreDao.getShopById(it) } ?: coreDao.findShopByName(entry.shopName)
                if (shop != null) {
                    coreDao.updateShopDue(shop.id, (shop.dueAmount - remainingDue).coerceAtLeast(0L))
                }
            }
            dao.deleteBakiEntry(entryId)
        }
    }

    suspend fun cleanupSrForDeletedShop(shopId: Long, shopName: String): Result<Unit> = runSafe {
        dao.deleteBakiEntriesForShop(shopId, shopName)
    }

    suspend fun deleteBrokenEgg(id: Long): Result<Unit> = runSafe {
        db.withTransaction {
            val rec = dao.getBrokenEggById(id) ?: return@withTransaction
            val unsold = (rec.quantity - rec.soldQuantity).coerceAtLeast(0L)
            if (unsold > 0L) {
                if (rec.productId != null) {
                    val prod = dao.getCatalogProductById(rec.productId)
                    if (prod != null) dao.updateProductStock(prod.id, prod.stockPieces + unsold)
                }
                adjustGodownUserPieces(unsold)
            }
            dao.deleteBrokenEgg(id)
        }
    }

    suspend fun deleteDamageReturn(id: Long): Result<Unit> = runSafe {
        db.withTransaction {
            val rec = dao.getDamageReturnById(id) ?: return@withTransaction
            if (rec.quantity > 0L) {
                if (rec.productId != null) {
                    val prod = dao.getCatalogProductById(rec.productId)
                    if (prod != null) dao.updateProductStock(prod.id, prod.stockPieces + rec.quantity)
                }
                adjustGodownUserPieces(rec.quantity)
            }
            dao.deleteDamageReturn(id)
        }
    }

    suspend fun addPersonalEntry(
        direction: PersonalDirection,
        personName: String,
        phone: String,
        amount: Long,
        note: String,
        dateKey: String
    ): Result<Unit> = runSafe {
        if (personName.isBlank()) throw IllegalArgumentException("ব্যক্তির নাম দিন")
        if (direction != PersonalDirection.NOTE && amount <= 0L) throw IllegalArgumentException("সঠিক টাকা দিন")
        dao.upsertPersonalEntry(
            PersonalLedgerEntity(
                direction = direction.name,
                personName = personName.trim().take(80),
                phone = phone.trim().take(30),
                amount = amount.coerceAtLeast(0L),
                settledAmount = 0L,
                isSettled = direction == PersonalDirection.NOTE,
                note = note.trim().take(240),
                dateKey = dateKey.ifBlank { BengaliFormatters.todayDateKey() },
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordPersonalSettlement(entryId: Long, depositAmount: Long): Result<Unit> = runSafe {
        if (depositAmount <= 0L) throw IllegalArgumentException("জমার পরিমাণ দিন")
        val item = dao.getPersonalEntryById(entryId) ?: throw IllegalArgumentException("তথ্য পাওয়া যায়নি")
        val newSettled = (item.settledAmount + depositAmount).coerceAtMost(item.amount)
        dao.upsertPersonalEntry(
            item.copy(
                settledAmount = newSettled,
                isSettled = newSettled >= item.amount
            )
        )
    }

    suspend fun togglePersonalSettled(entryId: Long): Result<Unit> = runSafe {
        val item = dao.getPersonalEntryById(entryId) ?: return@runSafe
        val nextSettled = !item.isSettled
        dao.upsertPersonalEntry(
            item.copy(
                isSettled = nextSettled,
                settledAmount = if (nextSettled) item.amount else item.settledAmount
            )
        )
    }

    suspend fun deletePersonalEntry(entryId: Long): Result<Unit> = runSafe {
        dao.deletePersonalEntry(entryId)
    }

    suspend fun createRoutePlan(
        name: String,
        area: String,
        dateKey: String,
        shops: List<com.example.model.ShopRecord>
    ): Result<Unit> = runSafe {
        if (name.isBlank()) throw IllegalArgumentException("রুটের নাম দিন")
        db.withTransaction {
            val planId = dao.insertRoutePlan(
                RoutePlanEntity(
                    name = name.trim().take(80),
                    area = area.trim().ifBlank { "সাধারণ এলাকা" }.take(80),
                    dateKey = dateKey.ifBlank { BengaliFormatters.todayDateKey() },
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            shops.forEachIndexed { idx, shop ->
                dao.insertRoutePlanShop(
                    RoutePlanShopEntity(
                        routePlanId = planId,
                        shopId = shop.id.toLongOrNull() ?: 0L,
                        shopName = shop.name,
                        phone = shop.phone,
                        areaName = shop.routeName,
                        visited = false,
                        visitedAtMillis = null,
                        sequenceOrder = idx + 1
                    )
                )
            }
        }
    }

    suspend fun toggleRouteShopVisited(planShopId: Long): Result<Unit> = runSafe {
        val item = dao.getRoutePlanShopById(planShopId) ?: return@runSafe
        val next = !item.visited
        dao.updateRoutePlanShopVisited(
            id = planShopId,
            visited = next,
            visitedAtMillis = if (next) System.currentTimeMillis() else null
        )
    }

    suspend fun addShopToRoutePlan(planId: Long, shop: com.example.model.ShopRecord): Result<Unit> = runSafe {
        dao.insertRoutePlanShop(
            RoutePlanShopEntity(
                routePlanId = planId,
                shopId = shop.id.toLongOrNull() ?: 0L,
                shopName = shop.name,
                phone = shop.phone,
                areaName = shop.routeName,
                visited = false,
                visitedAtMillis = null,
                sequenceOrder = 99
            )
        )
    }

    suspend fun deleteRoutePlan(planId: Long): Result<Unit> = runSafe {
        db.withTransaction {
            dao.deleteRoutePlanShopsForPlan(planId)
            dao.deleteRoutePlan(planId)
        }
    }

    suspend fun saveWorker(worker: WorkerProfile): Result<Unit> = runSafe {
        if (worker.name.isBlank()) throw IllegalArgumentException("কর্মীর নাম দিন")
        dao.upsertWorker(
            WorkerEntity(
                id = worker.id,
                name = worker.name.trim().take(80),
                designation = worker.designation.trim().ifBlank { "ডেলিভারি সহকারী" }.take(60),
                phone = worker.phone.trim().take(30),
                address = worker.address.trim().take(140),
                startDateKey = worker.startDateKey.ifBlank { BengaliFormatters.todayDateKey() },
                monthlySalary = worker.monthlySalary.coerceAtLeast(0L),
                allowance = worker.allowance.coerceAtLeast(0L),
                advanceTaken = worker.advanceTaken.coerceAtLeast(0L),
                deduction = worker.deduction.coerceAtLeast(0L),
                isActive = worker.isActive
            )
        )
    }

    suspend fun deleteWorker(workerId: Long): Result<Unit> = runSafe {
        db.withTransaction {
            dao.deleteAttendanceForWorker(workerId)
            dao.deleteWorker(workerId)
        }
    }

    suspend fun markWorkerAttendance(
        workerId: Long,
        dateKey: String,
        status: AttendanceStatus,
        note: String = ""
    ): Result<Unit> = runSafe {
        val monthKey = if (dateKey.length >= 7) dateKey.substring(0, 7) else BengaliFormatters.currentMonthKey()
        dao.upsertAttendance(
            WorkerAttendanceEntity(
                workerId = workerId,
                dateKey = dateKey,
                monthKey = monthKey,
                status = status.name,
                note = note.trim().take(120)
            )
        )
    }

    suspend fun logActivity(
        category: ActivityCategory,
        title: String,
        detail: String = "",
        phone: String = ""
    ): Result<Unit> = runSafe {
        dao.insertActivityLog(
            ActivityLogEntity(
                category = category.name,
                title = title.trim().ifBlank { category.bnLabel }.take(100),
                detail = detail.trim().take(240),
                phone = phone.trim().take(30),
                dateKey = BengaliFormatters.todayDateKey(),
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteActivityLog(id: Long): Result<Unit> = runSafe {
        dao.deleteActivityLog(id)
    }

    suspend fun archivePaidMemos(memoIds: List<Long>): Result<Int> {
        return try {
            val current = dao.getSettingsOnce() ?: AppSettingsEntity(id = 1)
            val existingSet = current.archivedMemoIdsCsv
                .split(",")
                .mapNotNull { it.trim().toLongOrNull() }
                .toMutableSet()
            val added = memoIds.count { existingSet.add(it) }
            dao.upsertSettings(current.copy(archivedMemoIdsCsv = existingSet.joinToString(",")))
            Result.success(added)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportBackupJson(): Result<String> {
        return try {
            val root = JSONObject()
            root.put("version", 3)
            root.put("exportedAtMillis", System.currentTimeMillis())

            coreDao.getUserOnce()?.let { u ->
                root.put(
                    "user",
                    JSONObject().apply {
                        put("displayName", u.displayName)
                        put("roleTitle", u.roleTitle)
                        put("businessName", u.businessName)
                        put("godownCases", u.godownCases)
                        put("godownLoosePieces", u.godownLoosePieces)
                        put("vanCases", u.vanCases)
                        put("vanLoosePieces", u.vanLoosePieces)
                        put("monthlyProfitTarget", u.monthlyProfitTarget)
                    }
                )
            }

            val shopsArr = JSONArray()
            coreDao.getAllShopsOnce().forEach { s ->
                shopsArr.put(
                    JSONObject().apply {
                        put("id", s.id)
                        put("name", s.name)
                        put("routeName", s.routeName)
                        put("phone", s.phone)
                        put("dueAmount", s.dueAmount)
                        put("distanceMeters", s.distanceMeters)
                    }
                )
            }
            root.put("shops", shopsArr)

            val txArr = JSONArray()
            coreDao.getAllTransactionsOnce().forEach { t ->
                txArr.put(
                    JSONObject().apply {
                        put("txType", t.txType)
                        put("shopId", t.shopId ?: "")
                        put("shopName", t.shopName)
                        put("casesCount", t.casesCount)
                        put("piecesCount", t.piecesCount)
                        put("ratePerCase", t.ratePerCase)
                        put("totalAmount", t.totalAmount)
                        put("paidAmount", t.paidAmount)
                        put("dueAmount", t.dueAmount)
                        put("profitAmount", t.profitAmount)
                        put("status", t.status)
                        put("note", t.note ?: "")
                        put("dateKey", t.dateKey)
                        put("monthKey", t.monthKey)
                        put("createdAtMillis", t.createdAtMillis)
                    }
                )
            }
            root.put("transactions", txArr)

            val productsArr = JSONArray()
            dao.getAllCatalogProductsOnce().forEach { p ->
                productsArr.put(
                    JSONObject().apply {
                        put("name", p.name)
                        put("eggSize", p.eggSize)
                        put("eggQuality", p.eggQuality)
                        put("imagePath", p.imagePath)
                        put("unitLabel", p.unitLabel)
                        put("cartonSize", p.cartonSize)
                        put("purchasePricePerCase", p.purchasePricePerCase)
                        put("wholesalePricePerCase", p.wholesalePricePerCase)
                        put("retailPricePerCase", p.retailPricePerCase)
                        put("stockPieces", p.stockPieces)
                        put("lowStockThreshold", p.lowStockThreshold)
                        put("offerText", p.offerText)
                    }
                )
            }
            root.put("catalogProducts", productsArr)

            val personalArr = JSONArray()
            dao.getAllPersonalEntriesOnce().forEach { p ->
                personalArr.put(
                    JSONObject().apply {
                        put("direction", p.direction)
                        put("personName", p.personName)
                        put("phone", p.phone)
                        put("amount", p.amount)
                        put("settledAmount", p.settledAmount)
                        put("isSettled", p.isSettled)
                        put("note", p.note)
                        put("dateKey", p.dateKey)
                        put("createdAtMillis", p.createdAtMillis)
                    }
                )
            }
            root.put("personalEntries", personalArr)

            Result.success(root.toString(2))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importBackupJson(jsonText: String): Result<String> {
        return try {
            val root = JSONObject(jsonText)
            var restoredCount = 0
            db.withTransaction {
                root.optJSONObject("user")?.let { u ->
                    coreDao.upsertUser(
                        EggUserEntity(
                            id = 1,
                            displayName = u.optString("displayName", "Md Milon Mia"),
                            roleTitle = u.optString("roleTitle", "এসআর"),
                            businessName = u.optString("businessName", "Milon Fresh Egg Supply"),
                            godownCases = u.optLong("godownCases", 0L),
                            godownLoosePieces = u.optLong("godownLoosePieces", 0L),
                            vanCases = u.optLong("vanCases", 0L),
                            vanLoosePieces = u.optLong("vanLoosePieces", 0L),
                            monthlyProfitTarget = u.optLong("monthlyProfitTarget", 50000L)
                        )
                    )
                    restoredCount++
                }
                val existingShopNames = coreDao.getAllShopsOnce().map { it.name.lowercase() }.toMutableSet()
                root.optJSONArray("shops")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val s = arr.getJSONObject(i)
                        val name = s.optString("name").trim()
                        if (name.isNotBlank() && existingShopNames.add(name.lowercase())) {
                            coreDao.insertShop(
                                ShopEntity(
                                    name = name,
                                    routeName = s.optString("routeName", "মেইন রুট"),
                                    phone = s.optString("phone", ""),
                                    dueAmount = s.optLong("dueAmount", 0L),
                                    distanceMeters = s.optLong("distanceMeters", 500L)
                                )
                            )
                            restoredCount++
                        }
                    }
                }
                val existingTxTimestamps = coreDao.getAllTransactionsOnce().map { it.createdAtMillis }.toMutableSet()
                root.optJSONArray("transactions")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val t = arr.getJSONObject(i)
                        val ts = t.optLong("createdAtMillis", System.currentTimeMillis() + i)
                        if (existingTxTimestamps.add(ts)) {
                            coreDao.insertTransaction(
                                TransactionEntity(
                                    txType = t.optString("txType", TxType.ORDER.name),
                                    shopId = t.optString("shopId").takeIf { it.isNotBlank() },
                                    shopName = t.optString("shopName", "দোকান"),
                                    casesCount = t.optLong("casesCount", 0L),
                                    piecesCount = t.optLong("piecesCount", 0L),
                                    ratePerCase = t.optLong("ratePerCase", 0L),
                                    totalAmount = t.optLong("totalAmount", 0L),
                                    paidAmount = t.optLong("paidAmount", 0L),
                                    dueAmount = t.optLong("dueAmount", 0L),
                                    profitAmount = t.optLong("profitAmount", 0L),
                                    status = t.optString("status", TxStatus.COMPLETED.name),
                                    synced = true,
                                    note = t.optString("note").takeIf { it.isNotBlank() },
                                    dateKey = t.optString("dateKey", BengaliFormatters.todayDateKey()),
                                    monthKey = t.optString("monthKey", BengaliFormatters.currentMonthKey()),
                                    createdAtMillis = ts
                                )
                            )
                            restoredCount++
                        }
                    }
                }
                val existingPersonals = dao.getAllPersonalEntriesOnce().map { it.createdAtMillis }.toMutableSet()
                root.optJSONArray("personalEntries")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val p = arr.getJSONObject(i)
                        val ts = p.optLong("createdAtMillis", System.currentTimeMillis() + i)
                        if (existingPersonals.add(ts)) {
                            dao.upsertPersonalEntry(
                                PersonalLedgerEntity(
                                    direction = p.optString("direction", PersonalDirection.GAVE.name),
                                    personName = p.optString("personName", "ব্যক্তি"),
                                    phone = p.optString("phone", ""),
                                    amount = p.optLong("amount", 0L),
                                    settledAmount = p.optLong("settledAmount", 0L),
                                    isSettled = p.optBoolean("isSettled", false),
                                    note = p.optString("note", ""),
                                    dateKey = p.optString("dateKey", BengaliFormatters.todayDateKey()),
                                    createdAtMillis = ts
                                )
                            )
                            restoredCount++
                        }
                    }
                }
            }
            Result.success("${BengaliFormatters.formatNumber(restoredCount.toLong())}টি রেকর্ড রিস্টোর হয়েছে")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun computeRemainingCapitalInsideTx(): Long {
        val active = coreDao.getAllCapitalEntriesOnce().filter { !it.isDeleted }
        val inTotal = active.filter { it.direction == CapitalDirection.IN.name }.sumOf { it.amount }
        val outTotal = active.filter { it.direction == CapitalDirection.OUT.name }.sumOf { it.amount }
        return inTotal - outTotal
    }

    private suspend fun creditCashToCapitalInsideTx(
        amount: Long,
        source: String,
        note: String,
        refCode: String,
        idempotencyKey: String
    ) {
        if (amount <= 0L) return
        val now = System.currentTimeMillis()
        coreDao.insertCapitalEntry(
            CapitalEntryEntity(
                entryType = CapitalEntryType.ADDITION.name,
                direction = CapitalDirection.IN.name,
                amount = amount,
                sourceOrReason = source,
                note = note.take(240),
                paymentMethod = "নগদ",
                supplierId = null,
                supplierName = note.take(100),
                stockPurchaseId = null,
                chalanNumber = "",
                referenceCode = refCode,
                idempotencyKey = idempotencyKey,
                isDeleted = false,
                dateKey = BengaliFormatters.todayDateKey(),
                timestampMillis = now,
                syncStatus = "SYNCED"
            )
        )
    }

    private suspend fun adjustGodownUserPieces(deltaPieces: Long) {
        val current = coreDao.getUserOnce() ?: return
        val curTotal = (current.godownCases * 30L) + current.godownLoosePieces
        val nextTotal = (curTotal + deltaPieces).coerceIn(0L, 30_000_000L)
        coreDao.upsertUser(
            current.copy(
                godownCases = nextTotal / 30L,
                godownLoosePieces = nextTotal % 30L
            )
        )
    }

    private inline fun runSafe(block: () -> Unit): Result<Unit> {
        return try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
