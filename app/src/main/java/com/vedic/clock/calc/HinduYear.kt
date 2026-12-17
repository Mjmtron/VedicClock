package com.vedic.clock.calc

import com.vedic.clock.data.SamvatsaraNames

data class HinduYearState(
    val samvatsaraName: String,
    val samvatsaraIndex: Int, // 0-based, into SamvatsaraNames.names
    val vikramSamvat: Int,
    val shakaSamvat: Int
)

/**
 * HinduYear
 * =========
 * Computes the current "year name" info for the Hindu luni-solar
 * calendar: the 60-year cycle Samvatsara name, plus the two most common
 * Hindu-calendar year-numbering systems, Vikram Samvat and Shaka Samvat.
 *
 * APPROXIMATION NOTE: the Hindu calendar year rolls over at Chaitra
 * Shukla Pratipada, which falls in March or early April on the Gregorian
 * calendar and shifts slightly year to year. This calculator uses a
 * fixed "April 1" cutoff as a simple proxy for that rollover rather than
 * computing the exact Tithi-based rollover date, so results within a
 * few weeks of the actual Hindu new year may be off by one in the
 * displayed year numbers/Samvatsara name. This is the same class of
 * simplification already used elsewhere in this app (e.g. Adhik Maas
 * detection, Maas-from-rashi) and is called out here for the same
 * reason: precision beyond "close enough for a daily-glance app" would
 * require a full exact-new-moon/exact-Sankranti solver.
 */
object HinduYear {

    private const val ROLLOVER_MONTH = 4 // proxy for Chaitra Shukla Pratipada (actual: ~March 22 - April 20)

    fun calculate(jd: Double): HinduYearState {
        val cal = AstronomicalEngine.calendarDateFromJulianDay(jd)
        val gregorianYear = cal.year
        val afterRollover = cal.month >= ROLLOVER_MONTH

        val shakaSamvat = if (afterRollover) gregorianYear - 78 else gregorianYear - 79
        val vikramSamvat = if (afterRollover) gregorianYear + 57 else gregorianYear + 56

        val index = (((shakaSamvat + 12) % 60) + 60) % 60

        return HinduYearState(
            samvatsaraName = SamvatsaraNames.names[index],
            samvatsaraIndex = index,
            vikramSamvat = vikramSamvat,
            shakaSamvat = shakaSamvat
        )
    }
}
