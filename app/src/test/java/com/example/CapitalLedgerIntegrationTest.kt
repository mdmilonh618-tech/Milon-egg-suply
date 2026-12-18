package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CapitalRepository
import com.example.data.EggLocalDatabase
import com.example.data.EggSupplyRepository
import com.example.model.CapitalEntryType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CapitalLedgerIntegrationTest {

    private lateinit var db: EggLocalDatabase
    private lateinit var supplyRepository: EggSupplyRepository
    private lateinit var capitalRepository: CapitalRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, EggLocalDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        supplyRepository = EggSupplyRepository(db.eggSupplyDao())
        capitalRepository = CapitalRepository(db)
    }

    @After
    fun teardown() {
        db.close()
    }

    private suspend fun computeRemainingCapital(): Long {
        val entries = capitalRepository.observeCapitalEntries().first().filter { !it.isDeleted }
        val inTotal = entries
            .filter { it.entryType == CapitalEntryType.INITIAL || it.entryType == CapitalEntryType.ADDITION }
            .sumOf { it.amount }
        val outTotal = entries
            .filter { it.entryType == CapitalEntryType.FARM_PAYMENT || it.entryType == CapitalEntryType.OTHER_EXPENSE }
            .sumOf { it.amount }
        return inTotal - outTotal
    }

    @Test
    fun `section 9 full capital and supplier workflow recalculates accurately`() = runTest {
        supplyRepository.ensureUserInitialized()
        val initialUser = db.eggSupplyDao().getUserOnce()!!
        val startGodownPieces = (initialUser.godownCases * 30L) + initialUser.godownLoosePieces

        // Step 1: Initial Capital = 50,000
        capitalRepository.addCapitalEntry(
            isInitial = true,
            amount = 50_000L,
            dateKey = "2026-12-01",
            sourceOrReason = "প্রাথমিক ব্যবসায়িক মূলধন",
            paymentMethod = "নগদ"
        ).getOrThrow()
        assertEquals(50_000L, computeRemainingCapital())

        // Step 2: Farm stock from রহিম ফার্ম (10 cases * 30 = 300 eggs @ ৳9 = ৳2,700), pay 1,700 now
        val purchaseId = capitalRepository.createFarmStockPurchase(
            supplierName = "রহিম ফার্ম",
            chalanNumber = "CH-101",
            casesCount = 10L,
            loosePieces = 0L,
            piecesPerCase = 30L,
            pricePerEggPoisha = 900L,
            paidNowAmount = 1_700L,
            paymentMethod = "নগদ",
            dateKey = "2026-12-02"
        ).getOrThrow()

        assertEquals(48_300L, computeRemainingCapital())

        val userAfterStock = db.eggSupplyDao().getUserOnce()!!
        val afterGodownPieces = (userAfterStock.godownCases * 30L) + userAfterStock.godownLoosePieces
        assertEquals(startGodownPieces + 300L, afterGodownPieces)

        val suppliersStep2 = capitalRepository.observeSuppliers().first()
        val rahimStep2 = suppliersStep2.first { it.name == "রহিম ফার্ম" }
        assertEquals(2_700L, rahimStep2.totalPurchasedAmount)
        assertEquals(1_700L, rahimStep2.totalPaidAmount)
        assertEquals(1_000L, rahimStep2.dueAmount)

        // Step 3: Later pay remaining 1,000 due to রহিম ফার্ম
        capitalRepository.recordSupplierPayment(
            supplierId = rahimStep2.id,
            amount = 1_000L,
            stockPurchaseId = purchaseId,
            paymentMethod = "বিকাশ",
            dateKey = "2026-12-03"
        ).getOrThrow()

        assertEquals(47_300L, computeRemainingCapital())
        val rahimStep3 = capitalRepository.observeSuppliers().first().first { it.id == rahimStep2.id }
        assertEquals(0L, rahimStep3.dueAmount)
        assertEquals(2_700L, rahimStep3.totalPaidAmount)

        // Step 4: Add 5,000 new capital
        capitalRepository.addCapitalEntry(
            isInitial = false,
            amount = 5_000L,
            dateKey = "2026-12-04",
            sourceOrReason = "ব্যাংক থেকে উত্তোলন"
        ).getOrThrow()
        assertEquals(52_300L, computeRemainingCapital())

        // Step 5: Edit the first farm payment (1,700 -> 1,500)
        val firstPaymentEntry = capitalRepository.observeCapitalEntries().first()
            .first { it.entryType == CapitalEntryType.FARM_PAYMENT && it.amount == 1_700L }

        capitalRepository.editCapitalEntry(
            entryId = firstPaymentEntry.id,
            newAmount = 1_500L,
            newSourceOrReason = firstPaymentEntry.sourceOrReason,
            newNote = "সংশোধিত পেমেন্ট",
            newPaymentMethod = firstPaymentEntry.paymentMethod,
            newDateKey = firstPaymentEntry.dateKey
        ).getOrThrow()

        assertEquals(52_500L, computeRemainingCapital())
        val rahimStep5 = capitalRepository.observeSuppliers().first().first { it.id == rahimStep2.id }
        assertEquals(200L, rahimStep5.dueAmount)
        assertEquals(2_500L, rahimStep5.totalPaidAmount)

        val logs = capitalRepository.observeAuditLogs().first()
        assertTrue(logs.any { it.actionType == "EDIT" && it.oldAmount == 1_700L && it.newAmount == 1_500L })
    }

    @Test
    fun `idempotency key prevents duplicate capital and stock deductions`() = runTest {
        supplyRepository.ensureUserInitialized()
        val key = "idem_fixed_cap_01"
        capitalRepository.addCapitalEntry(
            isInitial = true,
            amount = 10_000L,
            dateKey = "2026-12-10",
            sourceOrReason = "মূলধন",
            idempotencyKey = key
        ).getOrThrow()
        capitalRepository.addCapitalEntry(
            isInitial = true,
            amount = 10_000L,
            dateKey = "2026-12-10",
            sourceOrReason = "মূলধন",
            idempotencyKey = key
        ).getOrThrow()

        val stockKey = "idem_fixed_stk_01"
        capitalRepository.createFarmStockPurchase(
            supplierName = "করিম পোল্ট্রি",
            casesCount = 5L,
            loosePieces = 0L,
            pricePerEggPoisha = 1_000L,
            paidNowAmount = 1_000L,
            dateKey = "2026-12-10",
            idempotencyKey = stockKey
        ).getOrThrow()
        capitalRepository.createFarmStockPurchase(
            supplierName = "করিম পোল্ট্রি",
            casesCount = 5L,
            loosePieces = 0L,
            pricePerEggPoisha = 1_000L,
            paidNowAmount = 1_000L,
            dateKey = "2026-12-10",
            idempotencyKey = stockKey
        ).getOrThrow()

        assertEquals(9_000L, computeRemainingCapital())
        assertEquals(1, capitalRepository.observeFarmStockPurchases().first().size)
    }

    @Test
    fun `date range report and stock purchase deletion recalculate cleanly`() = runTest {
        supplyRepository.ensureUserInitialized()
        val startPieces = db.eggSupplyDao().getUserOnce()!!.let { (it.godownCases * 30L) + it.godownLoosePieces }

        capitalRepository.addCapitalEntry(
            isInitial = true,
            amount = 30_000L,
            dateKey = "2026-12-01",
            sourceOrReason = "শুরুর মূলধন"
        ).getOrThrow()
        capitalRepository.addCapitalEntry(
            isInitial = false,
            amount = 5_000L,
            dateKey = "2026-12-05",
            sourceOrReason = "অতিরিক্ত মূলধন"
        ).getOrThrow()
        val purchaseId = capitalRepository.createFarmStockPurchase(
            supplierName = "মদিনা ফার্ম",
            casesCount = 4L,
            loosePieces = 0L,
            pricePerEggPoisha = 1_000L,
            paidNowAmount = 1_200L,
            dateKey = "2026-12-06"
        ).getOrThrow()
        capitalRepository.addOtherCapitalExpense(
            amount = 800L,
            dateKey = "2026-12-07",
            reason = "খাঁচা মেরামত"
        ).getOrThrow()

        val entries = capitalRepository.observeCapitalEntries().first()
        val report = CapitalRepository.computePeriodReport(entries, "2026-12-05", "2026-12-07")
        assertEquals(30_000L, report.openingCapital)
        assertEquals(5_000L, report.periodAdded)
        assertEquals(1_200L, report.periodFarmPayments)
        assertEquals(800L, report.periodOtherExpenses)
        assertEquals(2_000L, report.periodTotalSpent)
        assertEquals(33_000L, report.closingCapital)

        // Delete the farm purchase and verify stock & capital roll back cleanly
        capitalRepository.deleteFarmStockPurchase(purchaseId).getOrThrow()
        val endPieces = db.eggSupplyDao().getUserOnce()!!.let { (it.godownCases * 30L) + it.godownLoosePieces }
        assertEquals(startPieces, endPieces)
        assertEquals(34_200L, computeRemainingCapital())
        val supplier = capitalRepository.observeSuppliers().first().first { it.name == "মদিনা ফার্ম" }
        assertEquals(0L, supplier.dueAmount)
    }
}
