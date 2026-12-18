package com.example.data

import android.content.Context
import com.example.model.BengaliFormatters
import com.example.model.CapitalDirection
import com.example.model.CapitalEntryType
import com.example.model.EggSupplyUser
import com.example.model.EggTransaction
import com.example.model.ShopRecord
import com.example.model.TxStatus
import com.example.model.TxType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EggSupplyRepository(
    private val dao: EggSupplyDao
) {
    constructor(context: Context) : this(
        EggLocalDatabase.getInstance(context).eggSupplyDao()
    )

    fun observeUser(): Flow<EggSupplyUser?> =
        dao.observeUser().map { entity ->
            entity?.let {
                EggSupplyUser(
                    id = it.id.toString(),
                    displayName = it.displayName,
                    roleTitle = it.roleTitle,
                    businessName = it.businessName,
                    godownCases = it.godownCases,
                    godownLoosePieces = it.godownLoosePieces,
                    vanCases = it.vanCases,
                    vanLoosePieces = it.vanLoosePieces,
                    monthlyProfitTarget = it.monthlyProfitTarget
                )
            }
        }

    fun observeShops(): Flow<List<ShopRecord>> =
        dao.observeShops().map { list ->
            list.map {
                ShopRecord(
                    id = it.id.toString(),
                    name = it.name,
                    routeName = it.routeName,
                    phone = it.phone,
                    dueAmount = it.dueAmount,
                    distanceMeters = it.distanceMeters
                )
            }
        }

    fun observeTransactions(): Flow<List<EggTransaction>> =
        dao.observeTransactions().map { list ->
            list.map {
                EggTransaction(
                    id = it.id.toString(),
                    txType = it.txType,
                    shopId = it.shopId,
                    shopName = it.shopName,
                    casesCount = it.casesCount,
                    piecesCount = it.piecesCount,
                    ratePerCase = it.ratePerCase,
                    totalAmount = it.totalAmount,
                    paidAmount = it.paidAmount,
                    dueAmount = it.dueAmount,
                    profitAmount = it.profitAmount,
                    status = it.status,
                    synced = it.synced,
                    note = it.note,
                    dateKey = it.dateKey,
                    monthKey = it.monthKey,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    suspend fun ensureUserInitialized(defaultDisplayName: String? = null): Result<Unit> {
        return try {
            val existing = dao.getUserOnce()
            if (existing == null) {
                dao.upsertUser(
                    EggUserEntity(
                        id = 1,
                        displayName = defaultDisplayName?.trim()?.ifBlank { null }?.take(80) ?: "Md Milon Mia",
                        roleTitle = "এসআর",
                        businessName = "Milon Fresh Egg Supply",
                        godownCases = 0L,
                        godownLoosePieces = 0L,
                        vanCases = 0L,
                        vanLoosePieces = 0L,
                        monthlyProfitTarget = 50000L
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMonthlyTarget(newTarget: Long): Result<Unit> {
        return try {
            val current = dao.getUserOnce() ?: EggUserEntity(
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
            dao.upsertUser(current.copy(monthlyProfitTarget = newTarget.coerceIn(0L, 100_000_000L)))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String,
        roleTitle: String,
        businessName: String
    ): Result<Unit> {
        return try {
            val current = dao.getUserOnce() ?: EggUserEntity(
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
            dao.upsertUser(
                current.copy(
                    displayName = displayName.trim().ifBlank { "Md Milon Mia" }.take(80),
                    roleTitle = roleTitle.trim().ifBlank { "এসআর" }.take(40),
                    businessName = businessName.trim().ifBlank { "Milon Fresh Egg Supply" }.take(80)
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addDealerStock(
        addCases: Long,
        addPieces: Long,
        dealerName: String,
        totalCost: Long
    ): Result<Unit> {
        return try {
            val activeCapital = dao.getAllCapitalEntriesOnce().filter { !it.isDeleted }
            val capIn = activeCapital.filter { it.direction == CapitalDirection.IN.name }.sumOf { it.amount }
            val capOut = activeCapital.filter { it.direction == CapitalDirection.OUT.name }.sumOf { it.amount }
            val remainingCap = capIn - capOut
            if (remainingCap <= 0L || totalCost > remainingCap) {
                return Result.failure(
                    IllegalStateException("মূলধন নেই বা অপর্যাপ্ত! আগে মূলধন যোগ করুন, তারপর ডিম স্টক করুন।")
                )
            }
            val current = dao.getUserOnce() ?: EggUserEntity(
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
            val currentTotalPcs = (current.godownCases * 30L) + current.godownLoosePieces
            val addedTotalPcs = (addCases.coerceAtLeast(0L) * 30L) + addPieces.coerceAtLeast(0L)
            val newTotalPcs = (currentTotalPcs + addedTotalPcs).coerceIn(0L, 30_000_000L)
            dao.upsertUser(
                current.copy(
                    godownCases = newTotalPcs / 30L,
                    godownLoosePieces = newTotalPcs % 30L
                )
            )
            dao.insertTransaction(
                TransactionEntity(
                    txType = TxType.DEALER_STOCK.name,
                    shopId = null,
                    shopName = dealerName.trim().ifBlank { "ডিলার স্টক" }.take(100),
                    casesCount = addCases.coerceIn(0L, 100000L),
                    piecesCount = addedTotalPcs.coerceIn(0L, 1000000L),
                    ratePerCase = if (addCases > 0L) (totalCost / addCases).coerceIn(0L, 100000L) else 0L,
                    totalAmount = totalCost.coerceIn(0L, 100_000_000L),
                    paidAmount = totalCost.coerceIn(0L, 100_000_000L),
                    dueAmount = 0L,
                    profitAmount = 0L,
                    status = TxStatus.COMPLETED.name,
                    synced = true,
                    note = "গোডাউন স্টক যোগ",
                    dateKey = BengaliFormatters.todayDateKey(),
                    monthKey = BengaliFormatters.currentMonthKey(),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addShop(
        name: String,
        routeName: String,
        phone: String,
        dueAmount: Long,
        distanceMeters: Long
    ): Result<Unit> {
        return try {
            dao.insertShop(
                ShopEntity(
                    name = name.trim().ifBlank { "নতুন দোকান" }.take(100),
                    routeName = routeName.trim().ifBlank { "মেইন রুট" }.take(80),
                    phone = phone.trim().take(30),
                    dueAmount = dueAmount.coerceIn(0L, 100_000_000L),
                    distanceMeters = distanceMeters.coerceIn(0L, 500_000L)
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createOrder(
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
    ): Result<Unit> {
        return try {
            val totalPcs = (cases.coerceAtLeast(0L) * 30L) + loosePieces.coerceAtLeast(0L)
            val computedAmt = kotlin.math.round((totalPcs.toDouble() / 30.0) * ratePerCase.coerceAtLeast(0L).toDouble())
                .toLong()
                .coerceIn(0L, 100_000_000L)
            val totalAmt = (customTotalAmount ?: computedAmt).coerceIn(0L, 100_000_000L)
            val paid = paidAmount.coerceIn(0L, totalAmt)
            val due = (totalAmt - paid).coerceAtLeast(0L)
            val finalShopName = (shop?.name ?: shopNameInput).trim().ifBlank { "অজ্ঞাত দোকান (Walk-in)" }.take(100)
            val cleanMethod = paymentMethod.trim().ifBlank { "নগদ" }
            val finalDateKey = dateKey.trim().ifBlank { BengaliFormatters.todayDateKey() }
            val cleanRoute = shopRouteInput.trim().ifBlank { "অর্ডার বাকি" }.take(80)

            val now = System.currentTimeMillis()
            var resolvedShopId = shop?.id?.toLongOrNull()
            if (resolvedShopId == null && due > 0L) {
                val existingShop = dao.findShopByName(finalShopName)
                resolvedShopId = existingShop?.id ?: dao.insertShop(
                    ShopEntity(
                        name = finalShopName,
                        routeName = cleanRoute,
                        phone = "",
                        dueAmount = 0L,
                        distanceMeters = 0L
                    )
                )
            }

            val txId = dao.insertTransaction(
                TransactionEntity(
                    txType = TxType.ORDER.name,
                    shopId = resolvedShopId?.toString() ?: shop?.id?.takeIf { it.isNotBlank() },
                    shopName = finalShopName,
                    casesCount = (totalPcs / 30L).coerceIn(0L, 100000L),
                    piecesCount = totalPcs.coerceIn(0L, 1000000L),
                    ratePerCase = ratePerCase.coerceIn(0L, 100000L),
                    totalAmount = totalAmt,
                    paidAmount = paid,
                    dueAmount = due,
                    profitAmount = profitAmount.coerceIn(-10_000_000L, 100_000_000L),
                    status = TxStatus.COMPLETED.name,
                    synced = true,
                    note = note.trim().takeIf { it.isNotBlank() }?.take(300),
                    dateKey = finalDateKey,
                    monthKey = finalDateKey.take(7).ifBlank { BengaliFormatters.currentMonthKey() },
                    createdAtMillis = now
                )
            )

            if (totalPcs > 0L) {
                val currentUser = dao.getUserOnce()
                if (currentUser != null) {
                    val curTotal = (currentUser.godownCases * 30L) + currentUser.godownLoosePieces
                    val remain = (curTotal - totalPcs).coerceAtLeast(0L)
                    dao.upsertUser(
                        currentUser.copy(
                            godownCases = remain / 30L,
                            godownLoosePieces = remain % 30L
                        )
                    )
                }
            }

            if (paid > 0L) {
                dao.insertCapitalEntry(
                    CapitalEntryEntity(
                        entryType = CapitalEntryType.ADDITION.name,
                        direction = CapitalDirection.IN.name,
                        amount = paid,
                        sourceOrReason = "বিক্রি নগদ মূলধনে জমা",
                        note = "$finalShopName (${totalPcs} পিস ডিম • $cleanMethod)",
                        paymentMethod = cleanMethod,
                        supplierId = null,
                        supplierName = finalShopName,
                        stockPurchaseId = null,
                        chalanNumber = "",
                        referenceCode = "SALE-${txId}",
                        idempotencyKey = "sales_cap_ord_${txId}_$now",
                        isDeleted = false,
                        dateKey = finalDateKey,
                        timestampMillis = now,
                        syncStatus = "SYNCED"
                    )
                )
            }

            if (resolvedShopId != null && due > 0L) {
                val latestShop = dao.getShopById(resolvedShopId)
                if (latestShop != null) {
                    dao.updateShopDue(
                        shopId = resolvedShopId,
                        dueAmount = (latestShop.dueAmount + due).coerceIn(0L, 100_000_000L)
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordCollection(
        shop: ShopRecord?,
        shopNameInput: String,
        collectedAmount: Long,
        note: String
    ): Result<Unit> {
        return try {
            val safeAmt = collectedAmount.coerceIn(0L, 100_000_000L)
            val name = (shop?.name ?: shopNameInput).trim().ifBlank { "বকেয়া আদায়" }.take(100)
            val now = System.currentTimeMillis()
            val today = BengaliFormatters.todayDateKey()

            val matchedShop = shop?.id?.toLongOrNull()?.let { dao.getShopById(it) }
                ?: dao.findShopByName(name)
            val resolvedShopIdStr = matchedShop?.id?.toString() ?: shop?.id?.takeIf { it.isNotBlank() }

            val txId = dao.insertTransaction(
                TransactionEntity(
                    txType = TxType.COLLECTION.name,
                    shopId = resolvedShopIdStr,
                    shopName = matchedShop?.name ?: name,
                    casesCount = 0L,
                    piecesCount = 0L,
                    ratePerCase = 0L,
                    totalAmount = safeAmt,
                    paidAmount = safeAmt,
                    dueAmount = 0L,
                    profitAmount = 0L,
                    status = TxStatus.COMPLETED.name,
                    synced = true,
                    note = note.trim().takeIf { it.isNotBlank() }?.take(300),
                    dateKey = today,
                    monthKey = BengaliFormatters.currentMonthKey(),
                    createdAtMillis = now
                )
            )

            if (safeAmt > 0L) {
                dao.insertCapitalEntry(
                    CapitalEntryEntity(
                        entryType = CapitalEntryType.ADDITION.name,
                        direction = CapitalDirection.IN.name,
                        amount = safeAmt,
                        sourceOrReason = "বকেয়া আদায় মূলধনে জমা",
                        note = matchedShop?.name ?: name,
                        paymentMethod = "নগদ",
                        supplierId = null,
                        supplierName = matchedShop?.name ?: name,
                        stockPurchaseId = null,
                        chalanNumber = "",
                        referenceCode = "COL-${txId}",
                        idempotencyKey = "sales_cap_col_${txId}_$now",
                        isDeleted = false,
                        dateKey = today,
                        timestampMillis = now,
                        syncStatus = "SYNCED"
                    )
                )

                // 1. Reduce Shop.dueAmount (also handles custom shop name matches)
                if (matchedShop != null) {
                    dao.updateShopDue(
                        shopId = matchedShop.id,
                        dueAmount = (matchedShop.dueAmount - safeAmt).coerceAtLeast(0L)
                    )
                }

                // 2. FIFO-settle open ORDER transactions' dueAmount so todayDue, MemoHistory, and OrderTab update to PAID/0
                val dueById = if (resolvedShopIdStr != null) {
                    dao.getDueOrderTransactionsForShopId(resolvedShopIdStr)
                } else emptyList()
                val dueByName = dao.getDueOrderTransactionsForShopName(matchedShop?.name ?: name)
                val openOrderTxs = (dueById + dueByName).distinctBy { it.id }.sortedBy { it.createdAtMillis }

                var remainingToSettle = safeAmt
                for (orderTx in openOrderTxs) {
                    if (remainingToSettle <= 0L) break
                    val apply = minOf(remainingToSettle, orderTx.dueAmount)
                    if (apply > 0L) {
                        dao.updateTransactionDueAmount(
                            txId = orderTx.id,
                            dueAmount = (orderTx.dueAmount - apply).coerceAtLeast(0L)
                        )
                        remainingToSettle -= apply
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordQuickAction(
        txType: TxType,
        title: String,
        amount: Long,
        piecesCount: Long = 0L,
        note: String = ""
    ): Result<Unit> {
        return try {
            val safeAmt = amount.coerceIn(0L, 100_000_000L)
            val profitImpact = when (txType) {
                TxType.EXPENSE, TxType.BROKEN_EGG -> -safeAmt
                else -> 0L
            }
            dao.insertTransaction(
                TransactionEntity(
                    txType = txType.name,
                    shopId = null,
                    shopName = title.trim().ifBlank { txType.bnTitle }.take(100),
                    casesCount = (piecesCount / 30L).coerceIn(0L, 100000L),
                    piecesCount = piecesCount.coerceIn(0L, 1000000L),
                    ratePerCase = 0L,
                    totalAmount = safeAmt,
                    paidAmount = safeAmt,
                    dueAmount = 0L,
                    profitAmount = profitImpact.coerceIn(-10_000_000L, 100_000_000L),
                    status = TxStatus.COMPLETED.name,
                    synced = true,
                    note = note.trim().takeIf { it.isNotBlank() }?.take(300),
                    dateKey = BengaliFormatters.todayDateKey(),
                    monthKey = BengaliFormatters.currentMonthKey(),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markOrderDelivered(tx: EggTransaction): Result<Unit> {
        return try {
            val idLong = tx.id.toLongOrNull() ?: return Result.failure(IllegalArgumentException("Invalid transaction ID"))
            dao.updateTransactionStatus(idLong, TxStatus.COMPLETED.name)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateShop(
        shopId: Long,
        name: String,
        routeName: String,
        phone: String,
        dueAmount: Long
    ): Result<Unit> {
        return try {
            val cleanName = name.trim().take(100)
            if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("দোকানের নাম দিন"))
            dao.updateShopDetails(
                shopId = shopId,
                name = cleanName,
                routeName = routeName.trim().ifBlank { "মেইন রুট" }.take(80),
                phone = phone.trim().take(30),
                dueAmount = dueAmount.coerceIn(0L, 100_000_000L)
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteShop(shopId: Long): Result<Unit> {
        return try {
            dao.deleteShop(shopId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun editTransaction(
        txId: Long,
        shopName: String,
        cases: Long,
        loosePieces: Long,
        ratePerCase: Long,
        totalAmount: Long,
        paidAmount: Long,
        profitAmount: Long,
        note: String,
        dateKey: String
    ): Result<Unit> {
        return try {
            val old = dao.getTransactionById(txId)
                ?: return Result.failure(IllegalArgumentException("লেনদেন খুঁজে পাওয়া যায়নি"))
            val cleanName = shopName.trim().ifBlank { old.shopName }.take(100)
            val safeDate = dateKey.trim().ifBlank { old.dateKey }
            val safeMonth = safeDate.take(7).ifBlank { old.monthKey }
            val txType = TxType.fromRaw(old.txType)
            val totalPcs = if (txType == TxType.ORDER) {
                (cases.coerceAtLeast(0L) * 30L) + loosePieces.coerceAtLeast(0L)
            } else old.piecesCount
            val safeTotal = totalAmount.coerceIn(0L, 100_000_000L)
            val safePaid = if (txType == TxType.COLLECTION) safeTotal else paidAmount.coerceIn(0L, safeTotal)
            val safeDue = if (txType == TxType.ORDER) (safeTotal - safePaid).coerceAtLeast(0L) else 0L

            dao.updateTransactionFields(
                txId = txId,
                shopName = cleanName,
                casesCount = if (txType == TxType.ORDER) (totalPcs / 30L) else old.casesCount,
                piecesCount = totalPcs,
                ratePerCase = ratePerCase.coerceAtLeast(0L),
                totalAmount = safeTotal,
                paidAmount = safePaid,
                dueAmount = safeDue,
                profitAmount = profitAmount.coerceIn(-10_000_000L, 100_000_000L),
                note = note.trim().takeIf { it.isNotBlank() }?.take(300),
                dateKey = safeDate,
                monthKey = safeMonth
            )

            // Sync godown stock delta for ORDER edits
            if (txType == TxType.ORDER) {
                val pcsDiff = old.piecesCount - totalPcs // positive = return to godown
                if (pcsDiff != 0L) {
                    val user = dao.getUserOnce()
                    if (user != null) {
                        val nextTotal = ((user.godownCases * 30L) + user.godownLoosePieces + pcsDiff).coerceAtLeast(0L)
                        dao.upsertUser(user.copy(godownCases = nextTotal / 30L, godownLoosePieces = nextTotal % 30L))
                    }
                }
                // Sync matched shop due delta
                val dueDelta = safeDue - old.dueAmount
                if (dueDelta != 0L) {
                    val shop = old.shopId?.toLongOrNull()?.let { dao.getShopById(it) } ?: dao.findShopByName(old.shopName)
                    if (shop != null) {
                        dao.updateShopDue(shop.id, (shop.dueAmount + dueDelta).coerceAtLeast(0L))
                    }
                }
                dao.updateCapitalEntryByReference("SALE-$txId", safePaid, "$cleanName ($totalPcs পিস ডিম)", safeDate)
            } else if (txType == TxType.COLLECTION) {
                val colDelta = safePaid - old.paidAmount
                if (colDelta != 0L) {
                    val shop = old.shopId?.toLongOrNull()?.let { dao.getShopById(it) } ?: dao.findShopByName(old.shopName)
                    if (shop != null) {
                        dao.updateShopDue(shop.id, (shop.dueAmount - colDelta).coerceAtLeast(0L))
                    }
                }
                dao.updateCapitalEntryByReference("COL-$txId", safePaid, cleanName, safeDate)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(txId: Long): Result<Unit> {
        return try {
            val old = dao.getTransactionById(txId)
                ?: return Result.failure(IllegalArgumentException("লেনদেন খুঁজে পাওয়া যায়নি"))
            val txType = TxType.fromRaw(old.txType)
            val matchedShop = old.shopId?.toLongOrNull()?.let { dao.getShopById(it) } ?: dao.findShopByName(old.shopName)

            when (txType) {
                TxType.ORDER -> {
                    // Restore godown egg stock
                    if (old.piecesCount > 0L) {
                        val user = dao.getUserOnce()
                        if (user != null) {
                            val nextTotal = ((user.godownCases * 30L) + user.godownLoosePieces + old.piecesCount).coerceAtLeast(0L)
                            dao.upsertUser(user.copy(godownCases = nextTotal / 30L, godownLoosePieces = nextTotal % 30L))
                        }
                    }
                    // Subtract remaining due from shop
                    if (matchedShop != null && old.dueAmount > 0L) {
                        dao.updateShopDue(matchedShop.id, (matchedShop.dueAmount - old.dueAmount).coerceAtLeast(0L))
                    }
                    dao.deleteCapitalEntriesByReference("SALE-$txId")
                }

                TxType.COLLECTION -> {
                    // Restore due on shop when a collection payment is permanently deleted
                    if (matchedShop != null && old.paidAmount > 0L) {
                        dao.updateShopDue(matchedShop.id, (matchedShop.dueAmount + old.paidAmount).coerceAtLeast(0L))
                        // Re-open the latest matching ORDER tx due so todayDue/memo stay consistent
                        val shopOrders = dao.getAllTransactionsOnce().filter {
                            TxType.fromRaw(it.txType) == TxType.ORDER &&
                                (it.shopId == matchedShop.id.toString() || it.shopName.equals(matchedShop.name, true))
                        }.sortedByDescending { it.createdAtMillis }
                        var restore = old.paidAmount
                        for (ord in shopOrders) {
                            if (restore <= 0L) break
                            val maxDueRoom = (ord.totalAmount - ord.dueAmount).coerceAtLeast(0L)
                            val add = minOf(restore, maxDueRoom)
                            if (add > 0L) {
                                dao.updateTransactionDueAmount(ord.id, ord.dueAmount + add)
                                restore -= add
                            }
                        }
                    }
                    dao.deleteCapitalEntriesByReference("COL-$txId")
                }

                else -> Unit
            }

            dao.deleteTransaction(txId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncAllUnsent(): Result<Unit> {
        return try {
            dao.markAllSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
