package com.example

import com.example.model.AttendanceStatus
import com.example.model.BrokenEggRecord
import com.example.model.CapitalDirection
import com.example.model.CapitalEntry
import com.example.model.CapitalEntryType
import com.example.model.FarmStockPurchase
import com.example.model.ShopRecord
import com.example.model.SrCompanionCalculator
import com.example.model.SupplierProfile
import com.example.model.WorkerAttendanceRecord
import com.example.model.WorkerProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SrCompanionUnitTest {

    @Test
    fun `case commission charges only above free threshold`() {
        assertEquals(0L, SrCompanionCalculator.calculateCaseCommission(todayCases = 90L, threshold = 100L, ratePerCase = 10L))
        assertEquals(0L, SrCompanionCalculator.calculateCaseCommission(todayCases = 100L, threshold = 100L, ratePerCase = 10L))
        assertEquals(250L, SrCompanionCalculator.calculateCaseCommission(todayCases = 125L, threshold = 100L, ratePerCase = 10L))
    }

    @Test
    fun `broken eggs FIFO sale allocates across oldest batches proportionally`() {
        val records = listOf(
            BrokenEggRecord(
                id = 1L,
                productName = "বয়লার ডিম",
                quantity = 30L,
                costLoss = 300L,
                soldQuantity = 10L,
                recoveryAmount = 50L,
                dateKey = "2026-12-10",
                createdAtMillis = 1000L
            ),
            BrokenEggRecord(
                id = 2L,
                productName = "সাদা ডিম",
                quantity = 40L,
                costLoss = 400L,
                soldQuantity = 0L,
                recoveryAmount = 0L,
                dateKey = "2026-12-11",
                createdAtMillis = 2000L
            )
        )

        val allocs = SrCompanionCalculator.allocateBrokenSaleFifo(records, sellQuantity = 30L, totalRecoveryAmount = 150L)
        assertEquals(2, allocs.size)

        // Batch 1 had 20 remaining -> takes all 20, becomes SOLD (30/30)
        assertEquals(1L, allocs[0].recordId)
        assertEquals(20L, allocs[0].newlySoldQty)
        assertEquals(30L, allocs[0].newSoldQtyTotal)
        assertEquals("SOLD", allocs[0].newStatus)
        assertEquals(100L, allocs[0].newlyRecoveredAmount)
        assertEquals(150L, allocs[0].newRecoveryTotal)

        // Batch 2 takes remaining 10 -> PARTIAL (10/40)
        assertEquals(2L, allocs[1].recordId)
        assertEquals(10L, allocs[1].newlySoldQty)
        assertEquals(10L, allocs[1].newSoldQtyTotal)
        assertEquals("PARTIAL", allocs[1].newStatus)
        assertEquals(50L, allocs[1].newlyRecoveredAmount)
    }

    @Test
    fun `worker salary summary prorates by attendance half days and deductions`() {
        val worker = WorkerProfile(
            id = 1L,
            name = "রফিক",
            monthlySalary = 15000L,
            allowance = 1000L,
            advanceTaken = 2000L,
            deduction = 500L
        )
        val attendance = buildList {
            for (d in 1..20) {
                add(WorkerAttendanceRecord(id = d.toLong(), workerId = 1L, dateKey = "2026-12-${d.toString().padStart(2, '0')}", monthKey = "2026-12", status = AttendanceStatus.PRESENT))
            }
            add(WorkerAttendanceRecord(id = 21L, workerId = 1L, dateKey = "2026-12-21", monthKey = "2026-12", status = AttendanceStatus.HALF))
            add(WorkerAttendanceRecord(id = 22L, workerId = 1L, dateKey = "2026-12-22", monthKey = "2026-12", status = AttendanceStatus.HALF))
            add(WorkerAttendanceRecord(id = 23L, workerId = 1L, dateKey = "2026-12-23", monthKey = "2026-12", status = AttendanceStatus.LEAVE))
            add(WorkerAttendanceRecord(id = 24L, workerId = 1L, dateKey = "2026-12-24", monthKey = "2026-12", status = AttendanceStatus.ABSENT))
        }

        // Effective = 20 + 2*0.5 + 1 = 22 days out of 30 -> 15000/30*22 = 11000 earned + 1000 - 2000 - 500 = 9500
        val summary = SrCompanionCalculator.calculateWorkerSalarySummary(worker, attendance, daysInMonth = 30)
        assertEquals(22.0, summary.effectiveDays, 0.01)
        assertEquals(11000L, summary.earnedBaseSalary)
        assertEquals(9500L, summary.netPayableSalary)
    }

    @Test
    fun `account audit detects inconsistencies and passes healthy ledger`() {
        val healthy = SrCompanionCalculator.runAccountAudit(
            godownTotalPieces = 300L,
            vanTotalPieces = 60L,
            shops = listOf(ShopRecord(id = "1", name = "আলী স্টোর", dueAmount = 500L)),
            transactions = emptyList(),
            bakiEntries = emptyList(),
            suppliers = listOf(SupplierProfile(id = 1L, name = "রহিম ফার্ম", totalPurchasedAmount = 2000L, totalPaidAmount = 1500L, dueAmount = 500L)),
            farmPurchases = listOf(
                FarmStockPurchase(
                    id = 1L,
                    chalanNumber = "C-1",
                    supplierId = 1L,
                    supplierName = "রহিম ফার্ম",
                    casesCount = 10L,
                    loosePieces = 0L,
                    piecesPerCase = 30L,
                    totalPieces = 300L,
                    pricePerEggPoisha = 900L,
                    totalPurchaseCost = 2000L,
                    paidAgainstChalan = 1500L,
                    dueAgainstChalan = 500L,
                    note = "",
                    isDeleted = false,
                    dateKey = "2026-12-10",
                    timestampMillis = 1000L
                )
            ),
            capitalEntries = listOf(
                CapitalEntry(
                    id = 1L,
                    entryType = CapitalEntryType.INITIAL,
                    direction = CapitalDirection.IN,
                    amount = 10000L,
                    sourceOrReason = "মূলধন",
                    note = "",
                    paymentMethod = "নগদ",
                    supplierId = null,
                    supplierName = "",
                    stockPurchaseId = null,
                    chalanNumber = "",
                    referenceCode = "CAP-1",
                    idempotencyKey = "k1",
                    isDeleted = false,
                    dateKey = "2026-12-10",
                    timestampMillis = 1000L,
                    syncStatus = "SYNCED"
                )
            ),
            brokenEggs = emptyList()
        )
        assertTrue(healthy.allHealthy)

        val brokenOverflow = SrCompanionCalculator.runAccountAudit(
            godownTotalPieces = -10L,
            vanTotalPieces = 0L,
            shops = emptyList(),
            transactions = emptyList(),
            bakiEntries = emptyList(),
            suppliers = emptyList(),
            farmPurchases = emptyList(),
            capitalEntries = emptyList(),
            brokenEggs = listOf(
                BrokenEggRecord(id = 1L, productName = "ডিম", quantity = 10L, costLoss = 100L, soldQuantity = 15L, dateKey = "2026-12-10", createdAtMillis = 1000L)
            )
        )
        assertFalse(brokenOverflow.allHealthy)
        assertEquals(2, brokenOverflow.issueCount)
    }
}
