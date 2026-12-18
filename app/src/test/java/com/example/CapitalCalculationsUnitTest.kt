package com.example

import com.example.data.CapitalRepository
import com.example.model.CapitalDirection
import com.example.model.CapitalEntry
import com.example.model.CapitalEntryType
import org.junit.Assert.assertEquals
import org.junit.Test

class CapitalCalculationsUnitTest {

    private fun entry(
        id: Long,
        type: CapitalEntryType,
        amount: Long,
        dateKey: String,
        supplierId: Long? = null,
        isDeleted: Boolean = false
    ): CapitalEntry {
        val dir = if (type == CapitalEntryType.INITIAL || type == CapitalEntryType.ADDITION) {
            CapitalDirection.IN
        } else {
            CapitalDirection.OUT
        }
        return CapitalEntry(
            id = id,
            entryType = type,
            direction = dir,
            amount = amount,
            supplierId = supplierId,
            dateKey = dateKey,
            isDeleted = isDeleted
        )
    }

    @Test
    fun `section 9 scenario period and remaining balance match exact expected numbers`() {
        // 1. Initial Capital 50,000
        val entries = mutableListOf(
            entry(1L, CapitalEntryType.INITIAL, 50_000L, "2026-12-01")
        )
        val afterStep1 = CapitalRepository.computePeriodReport(entries, "2026-12-01", "2026-12-10")
        assertEquals(50_000L, afterStep1.closingCapital)

        // 2. Rahims Farm stock: 10 cases * 30 * 9 = 2,700; paid 1,700 -> remaining 48,300, due 1,000
        val purchaseTotalCost = (10L * 30L * 900L) / 100L
        assertEquals(2_700L, purchaseTotalCost)
        entries += entry(2L, CapitalEntryType.FARM_PAYMENT, 1_700L, "2026-12-02", supplierId = 1L)
        val afterStep2 = CapitalRepository.computePeriodReport(entries, "2026-12-01", "2026-12-10")
        assertEquals(48_300L, afterStep2.closingCapital)
        assertEquals(1_000L, purchaseTotalCost - afterStep2.periodFarmPayments)

        // 3. Pay remaining 1,000 due -> remaining 47,300, due 0
        entries += entry(3L, CapitalEntryType.FARM_PAYMENT, 1_000L, "2026-12-03", supplierId = 1L)
        val afterStep3 = CapitalRepository.computePeriodReport(entries, "2026-12-01", "2026-12-10")
        assertEquals(47_300L, afterStep3.closingCapital)
        assertEquals(0L, purchaseTotalCost - afterStep3.periodFarmPayments)

        // 4. Add 5,000 new capital -> remaining 52,300
        entries += entry(4L, CapitalEntryType.ADDITION, 5_000L, "2026-12-04")
        val afterStep4 = CapitalRepository.computePeriodReport(entries, "2026-12-01", "2026-12-10")
        assertEquals(52_300L, afterStep4.closingCapital)

        // 5. Edit entry 2 from 1,700 -> 1,500 => remaining 52,500 & supplier due 200
        entries[1] = entries[1].copy(amount = 1_500L)
        val afterStep5 = CapitalRepository.computePeriodReport(entries, "2026-12-01", "2026-12-10")
        assertEquals(52_500L, afterStep5.closingCapital)
        assertEquals(200L, purchaseTotalCost - afterStep5.periodFarmPayments)
    }

    @Test
    fun `period report computes opening capital and excludes deleted entries`() {
        val entries = listOf(
            entry(1L, CapitalEntryType.INITIAL, 40_000L, "2026-11-25"),
            entry(2L, CapitalEntryType.FARM_PAYMENT, 5_000L, "2026-11-28"),
            entry(3L, CapitalEntryType.ADDITION, 10_000L, "2026-12-01"),
            entry(4L, CapitalEntryType.FARM_PAYMENT, 3_000L, "2026-12-03"),
            entry(5L, CapitalEntryType.OTHER_EXPENSE, 1_200L, "2026-12-05"),
            entry(6L, CapitalEntryType.OTHER_EXPENSE, 9_999L, "2026-12-05", isDeleted = true)
        )

        val report = CapitalRepository.computePeriodReport(entries, "2026-12-01", "2026-12-16")
        assertEquals(35_000L, report.openingCapital)
        assertEquals(10_000L, report.periodAdded)
        assertEquals(3_000L, report.periodFarmPayments)
        assertEquals(1_200L, report.periodOtherExpenses)
        assertEquals(4_200L, report.periodTotalSpent)
        assertEquals(40_800L, report.closingCapital)
        assertEquals(3, report.entries.size)
    }
}
