package com.example.smartreminder

// Arithmetic Jalali-to-Gregorian conversion.
object Jalali {
    fun toGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> = jdnToGregorian(jalaliToJdn(jy, jm, jd))
    private fun jalaliToJdn(jy: Int, jm: Int, jd: Int): Long {
        val epbase = jy - if (jy >= 0) 474 else 473
        val epyear = 474 + Math.floorMod(epbase, 2820)
        val monthDays = if (jm <= 7) (jm - 1) * 31 else (jm - 1) * 30 + 6
        return jd + monthDays + Math.floorDiv(epyear * 682 - 110, 2816) +
            (epyear - 1) * 365L + Math.floorDiv(epbase.toLong(), 2820) * 1029983L + 1948320L - 1L
    }
    private fun jdnToGregorian(jdn: Long): Triple<Int, Int, Int> {
        val j = jdn + 32044
        val g = j / 146097
        val dg = j % 146097
        val c = (dg / 36524 + 1) * 3 / 4
        val dc = dg - c * 36524
        val b = dc / 1461
        val db = dc % 1461
        val a = (db / 365 + 1) * 3 / 4
        val da = db - a * 365
        val y = g * 400 + c * 100 + b * 4 + a
        val m = (da * 5 + 308) / 153 - 2
        val d = da - (m + 4) * 153 / 5 + 122
        val year = y + (m + 2) / 12
        val month = (m + 2) % 12 + 1
        val day = d + 1
        return Triple(year.toInt(), month.toInt(), day.toInt())
    }
}
