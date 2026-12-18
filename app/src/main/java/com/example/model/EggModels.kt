package com.example.model

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class EggTab(val bnLabel: String) {
    HOME("হোম"),
    ROUTE("রুট"),
    ORDER("অর্ডার"),
    PROFIT("লাভ"),
    PROFILE("প্রোফাইল")
}

enum class TxType(val bnTitle: String) {
    ORDER("অর্ডার বিক্রি"),
    COLLECTION("বকেয়া কালেকশন"),
    EXPENSE("খরচ"),
    MEMO("মেমো"),
    BROKEN_EGG("ভাঙা / ছোট ডিম"),
    DEALER_STOCK("ডিলার স্টক ইন");

    companion object {
        fun fromRaw(raw: String?): TxType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ORDER
    }
}

enum class TxStatus(val bnLabel: String) {
    COMPLETED("সম্পন্ন"),
    PENDING("পেন্ডিং");

    companion object {
        fun fromRaw(raw: String?): TxStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: COMPLETED
    }
}

data class EggSupplyUser(
    val id: String = "local_sr",
    val displayName: String = "Md Milon Mia",
    val roleTitle: String = "এসআর",
    val businessName: String = "Milon Fresh Egg Supply",
    val godownCases: Long = 0L,
    val godownLoosePieces: Long = 0L,
    val vanCases: Long = 0L,
    val vanLoosePieces: Long = 0L,
    val monthlyProfitTarget: Long = 50000L
)

data class ShopRecord(
    val id: String = "",
    val name: String = "",
    val routeName: String = "",
    val phone: String = "",
    val dueAmount: Long = 0L,
    val distanceMeters: Long = 500L
)

data class EggTransaction(
    val id: String = "",
    val txType: String = TxType.ORDER.name,
    val shopId: String? = null,
    val shopName: String = "",
    val casesCount: Long = 0L,
    val piecesCount: Long = 0L,
    val ratePerCase: Long = 0L,
    val totalAmount: Long = 0L,
    val paidAmount: Long = 0L,
    val dueAmount: Long = 0L,
    val profitAmount: Long = 0L,
    val status: String = TxStatus.COMPLETED.name,
    val synced: Boolean = false,
    val note: String? = null,
    val dateKey: String = "",
    val monthKey: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

object BengaliFormatters {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBanglaDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            if (ch in '0'..'9') append(banglaDigits[ch - '0'])
            else append(ch)
        }
    }

    fun formatNumber(value: Long): String {
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(value)
        return toBanglaDigits(formatted)
    }

    fun formatTaka(amount: Long, withUnit: Boolean = true): String {
        val absFormatted = NumberFormat.getNumberInstance(Locale.US).format(kotlin.math.abs(amount))
        val sign = if (amount < 0) "-" else ""
        val numBn = toBanglaDigits(absFormatted)
        return if (withUnit) "৳$sign$numBn টাকা" else "৳$sign$numBn"
    }

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun currentMonthKey(): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

    fun gregorianDateLabel(): String =
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())

    fun bengaliWeekday(): String {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "শনিবার"
            Calendar.SUNDAY -> "রবিবার"
            Calendar.MONDAY -> "সোমবার"
            Calendar.TUESDAY -> "মঙ্গলবার"
            Calendar.WEDNESDAY -> "বুধবার"
            Calendar.THURSDAY -> "বৃহস্পতিবার"
            Calendar.FRIDAY -> "শুক্রবার"
            else -> "আজ"
        }
    }

    fun bengaliTimeGreeting(): Pair<String, String> {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour in 5..11 -> "শুভ সকাল!" to "☀️"
            hour in 12..16 -> "শুভ দুপুর!" to "🌤️"
            hour in 17..19 -> "শুভ সন্ধ্যা!" to "🌙"
            else -> "শুভ রাত্রি!" to "🌙"
        }
    }

    fun bengaliCalendarDateLabel(): String {
        val cal = Calendar.getInstance()
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val year = cal.get(Calendar.YEAR)
        val banglaYear = if (month > 4 || (month == 4 && day >= 14)) year - 593 else year - 594
        val (bnMonth, bnDay) = when {
            month == 12 && day >= 15 -> "পৌষ" to (day - 14)
            month == 12 -> "অগ্রহায়ণ" to (day + 16)
            month == 1 && day <= 13 -> "পৌষ" to (day + 17)
            month == 1 -> "মাঘ" to (day - 13)
            month == 2 && day <= 12 -> "মাঘ" to (day + 18)
            month == 2 -> "ফাল্গুন" to (day - 12)
            month == 3 && day <= 14 -> "ফাল্গুন" to (day + 16)
            month == 3 -> "চৈত্র" to (day - 14)
            month == 4 && day <= 13 -> "চৈত্র" to (day + 17)
            month == 4 -> "বৈশাখ" to (day - 13)
            month == 5 && day <= 14 -> "বৈশাখ" to (day + 17)
            month == 5 -> "জ্যৈষ্ঠ" to (day - 14)
            month == 6 && day <= 14 -> "জ্যৈষ্ঠ" to (day + 17)
            month == 6 -> "আষাঢ়" to (day - 14)
            month == 7 && day <= 15 -> "আষাঢ়" to (day + 16)
            month == 7 -> "শ্রাবণ" to (day - 15)
            month == 8 && day <= 15 -> "শ্রাবণ" to (day + 16)
            month == 8 -> "ভাদ্র" to (day - 15)
            month == 9 && day <= 15 -> "ভাদ্র" to (day + 16)
            month == 9 -> "আশ্বিন" to (day - 15)
            month == 10 && day <= 15 -> "আশ্বিন" to (day + 15)
            month == 10 -> "কার্তিক" to (day - 15)
            month == 11 && day <= 14 -> "কার্তিক" to (day + 16)
            else -> "অগ্রহায়ণ" to (day - 14)
        }
        return "${toBanglaDigits(bnDay.toString())} $bnMonth ${toBanglaDigits(banglaYear.toString())}"
    }

    fun hijriDateLabel(): String {
        val cal = Calendar.getInstance()
        val hijriMonths = listOf(
            "মুহররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
            "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান",
            "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ"
        )
        return try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                val islCal = android.icu.util.IslamicCalendar()
                islCal.time = cal.time
                val hDay = islCal.get(android.icu.util.IslamicCalendar.DATE)
                val hMonth = hijriMonths[islCal.get(android.icu.util.IslamicCalendar.MONTH).coerceIn(0, 11)]
                val hYear = islCal.get(android.icu.util.IslamicCalendar.YEAR)
                "${toBanglaDigits(hDay.toString())} $hMonth ${toBanglaDigits(hYear.toString())}"
            } else {
                "৭ রজব ১৪৪৮"
            }
        } catch (_: Exception) {
            "৭ রজব ১৪৪৮"
        }
    }

    fun monthProgress(): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance()
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val remaining = (totalDays - day + 1).coerceAtLeast(1)
        return Triple(day, totalDays, remaining)
    }
}
