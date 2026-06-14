package com.example.fitsync.util

import java.time.LocalDate
import java.time.temporal.WeekFields

object WeekUtils {

    // დღევანდელი დღის ინდექსი: 0=ორშ ... 6=კვი (შესაბამისობაშია Strings.dayOfWeek-თან)
    fun todayDayOfWeek(): Int = LocalDate.now().dayOfWeek.value - 1

    // მიმდინარე კვირის ინდექსი დაგეგმილი კვირებიდან, ციკლურად (1 -> 2 -> 1 -> 2 ...)
    fun currentWeekIndex(usedWeekIndices: List<Int>): Int = weekIndexForDate(usedWeekIndices, LocalDate.now())

    // მითითებული თარიღის შესაბამისი კვირის ინდექსი დაგეგმილი კვირებიდან, ციკლურად
    fun weekIndexForDate(usedWeekIndices: List<Int>, date: LocalDate): Int {
        if (usedWeekIndices.isEmpty()) return 0
        val sorted = usedWeekIndices.sorted()
        val isoWeek = date.get(WeekFields.ISO.weekOfWeekBasedYear())
        return sorted[isoWeek % sorted.size]
    }
}
