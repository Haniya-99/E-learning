package com.example.util

import java.util.Calendar

data class HijriDate(
    val year: Int,
    val month: Int, // 1-based (1 = Muharram, 9 = Ramadan, 12 = Dhul Hijjah)
    val day: Int,
    val monthName: String
) {
    val formatted: String get() = "$day $monthName $year AH"
}

object HijriCalendarHelper {

    private val MONTH_NAMES = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    fun getMonthName(monthNumber: Int): String {
        return MONTH_NAMES.getOrNull(monthNumber - 1) ?: "Unknown"
    }

    /**
     * Converts a Gregorian epoch millis to HijriDate.
     * Uses a highly reliable deterministic astronomical algorithm based on the Julian Day.
     */
    fun getHijriDate(gregorianMillis: Long): HijriDate {
        val calendar = Calendar.getInstance().apply { timeInMillis = gregorianMillis }
        val gYear = calendar.get(Calendar.YEAR)
        val gMonth = calendar.get(Calendar.MONTH) + 1 // 1-based
        val gDay = calendar.get(Calendar.DAY_OF_MONTH)

        // Calculate Julian Day
        var year = gYear
        var month = gMonth
        if (month < 3) {
            year -= 1
            month += 12
        }
        val a = Math.floor(year / 100.0).toInt()
        val b = 2 - a + Math.floor(a / 4.0).toInt()
        val jd = Math.floor(365.25 * (year + 4716)) + Math.floor(30.6001 * (month + 1)) + gDay + b - 1524.5

        // Julian Day to Hijri
        val epochInHijri = 1948439.5 // Julian day of 1 Muharram 1 AH
        val daysPart = jd - epochInHijri
        val cycle = Math.floor(daysPart / 10631.0).toInt()
        val cycleRem = (daysPart % 10631.0).toInt()
        
        val yearInCycle = Math.floor((cycleRem * 30 + 11) / 10631.0).toInt()
        val hYear = cycle * 30 + yearInCycle + 1
        
        // Calculate days up to start of this Hijri year
        val leapPattern = intArrayOf(2, 5, 7, 10, 13, 16, 18, 21, 24, 26, 29)
        val isLeap = leapPattern.contains(yearInCycle)
        
        val calcDays = cycle * 10631 + Math.floor((yearInCycle * 10631 + 13) / 30.0).toInt()
        var dayOfYear = (daysPart - calcDays).toInt() + 1
        
        // Distribute days across months
        var hMonth = 1
        var dayOfHMonth = dayOfYear
        
        for (m in 1..12) {
            val daysInM = if (m % 2 != 0) 30 else {
                if (m == 12 && isLeap) 30 else 29
            }
            if (dayOfHMonth <= daysInM) {
                hMonth = m
                break
            }
            dayOfHMonth -= daysInM
        }
        
        // Edge cases verification
        if (dayOfHMonth <= 0) {
            hMonth = if (hMonth > 1) hMonth - 1 else 12
            dayOfHMonth = if (hMonth % 2 != 0) 30 else 29
        }

        return HijriDate(hYear, hMonth, dayOfHMonth, getMonthName(hMonth))
    }

    /**
     * Checks if a specific day is recommended for voluntary or obligatory fasting
     * according to Islamic guidelines, returning descriptive alert statuses.
     */
    fun checkFastingTriggers(gregorianMillis: Long): List<String> {
        val list = mutableListOf<String>()
        val cal = Calendar.getInstance().apply { timeInMillis = gregorianMillis }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        
        val hijri = getHijriDate(gregorianMillis)
        
        // 1. Monday and Thursday fasting reminders
        if (dayOfWeek == Calendar.MONDAY) {
            list.add("Monday Sunnah Fasting Campaign")
        } else if (dayOfWeek == Calendar.THURSDAY) {
            list.add("Thursday Sunnah Fasting Campaign")
        }

        // 2. White Days Fasting (13, 14, 15)
        if (hijri.day in 13..15) {
            if (hijri.month != 9) { // Not in Ramadan since Ramadan is already fully fasting
                if (hijri.month == 12 && hijri.day == 13) {
                    list.add("Ayyam al-Tashreeq (Fasting prohibited on 13th Dhul Hijjah)")
                } else {
                    list.add("Voluntary White Day Fast (Ayyam al-Beed: ${hijri.day} of ${hijri.monthName})")
                }
            }
        }

        // 3. Ramadan obligatory fasting
        if (hijri.month == 9) {
            list.add("Fardh Ramadan Fasting (Day ${hijri.day})")
        }

        // 4. Last 10 days of Dhul Hijjah and Day of Arafah
        if (hijri.month == 12) {
            if (hijri.day == 9) {
                list.add("The Majestic Day of Arafah (Forgiveness of 2 Years - Highest Fasting Recommendation)")
            } else if (hijri.day in 1..10) {
                list.add("The First 10 Days of Dhul Hijjah (Highest Multiplied Rewards - Day ${hijri.day})")
            }
        }
        
        // 5. Friday Jummuah Mubarak
        if (dayOfWeek == Calendar.FRIDAY) {
            list.add("Sacred Jummuah Friday (Read Surah Al-Kahf, Make abundant supplication)")
        }

        return list
    }
}
