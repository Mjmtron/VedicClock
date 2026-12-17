package com.vedic.clock.calc

import com.vedic.clock.data.Nakshatra
import com.vedic.clock.data.Nakshatras
import kotlin.math.floor

/** One of the 30 Tithis (lunar days), each spanning 12° of Moon-Sun elongation. */
data class Tithi(
    val number: Int,        // 1..30 (overall count within the lunar month)
    val numberInPaksha: Int, // 1..15
    val paksha: Paksha,
    val name: String
)

enum class Paksha(val displayName: String) {
    SHUKLA("Shukla"), // waxing / bright fortnight
    KRISHNA("Krishna") // waning / dark fortnight
}

data class NakshatraInfo(
    val nakshatra: Nakshatra,
    val pada: Int,              // 1..4, quarter within the Nakshatra
    val degreeWithinNakshatra: Double
)

enum class MoonPhaseName(val displayName: String) {
    NEW_MOON("New Moon"),
    WAXING_CRESCENT("Waxing Crescent"),
    FIRST_QUARTER("First Quarter"),
    WAXING_GIBBOUS("Waxing Gibbous"),
    FULL_MOON("Full Moon"),
    WANING_GIBBOUS("Waning Gibbous"),
    LAST_QUARTER("Last Quarter"),
    WANING_CRESCENT("Waning Crescent")
}

data class MoonPhase(
    val illuminationPercent: Double, // 0..100
    val phaseName: MoonPhaseName
)

data class PanchangState(
    val jd: Double,
    val tithi: Tithi,
    val nakshatraInfo: NakshatraInfo,
    val maas: String,
    val isAdhikMaas: Boolean,
    val moonPhase: MoonPhase,
    val sunSiderealLongitude: Double,
    val moonSiderealLongitude: Double
)

/**
 * Panchang
 * ========
 * Calculators for the five core elements of the daily Hindu almanac
 * (Panchangam): Tithi, Nakshatra, Maas, Paksha, and Adhik-Maas detection,
 * plus Moon phase/illumination. Built on top of [AstronomicalEngine]'s
 * low-precision Meeus-style Sun/Moon longitudes — see the note at the top
 * of that file regarding precision.
 */
object Panchang {

    private const val SYNODIC_MONTH_DAYS = 29.530588853

    private val amantaMonthBySunRashi = listOf(
        "Vaisakha",     // Sun in Aries (0)
        "Jyeshtha",     // Sun in Taurus (1)
        "Ashadha",      // Sun in Gemini (2)
        "Shravana",     // Sun in Cancer (3)
        "Bhadrapada",   // Sun in Leo (4)
        "Ashwin",       // Sun in Virgo (5)
        "Kartika",      // Sun in Libra (6)
        "Margashirsha", // Sun in Scorpio (7)
        "Pausha",       // Sun in Sagittarius (8)
        "Magha",        // Sun in Capricorn (9)
        "Phalguna",     // Sun in Aquarius (10)
        "Chaitra"       // Sun in Pisces (11)
    )

    private fun norm360(deg: Double): Double {
        var d = deg % 360.0
        if (d < 0) d += 360.0
        return d
    }

    private val tithiNames = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami", "Shashthi",
        "Saptami", "Ashtami", "Navami", "Dashami", "Ekadashi", "Dwadashi",
        "Trayodashi", "Chaturdashi"
    )

    fun calculateTithi(jd: Double): Tithi {
        val elong = norm360(AstronomicalEngine.elongation(jd))
        val tithiIndex0 = floor(elong / 12.0).toInt().coerceIn(0, 29) // 0..29
        val tithiNumber = tithiIndex0 + 1 // 1..30
        val paksha = if (tithiNumber <= 15) Paksha.SHUKLA else Paksha.KRISHNA
        val numberInPaksha = if (tithiNumber <= 15) tithiNumber else tithiNumber - 15

        val name = when {
            numberInPaksha == 15 && paksha == Paksha.SHUKLA -> "Purnima"
            numberInPaksha == 15 && paksha == Paksha.KRISHNA -> "Amavasya"
            else -> tithiNames.getOrElse(numberInPaksha - 1) { "Tithi $numberInPaksha" }
        }

        return Tithi(
            number = tithiNumber,
            numberInPaksha = numberInPaksha,
            paksha = paksha,
            name = name
        )
    }

    fun calculateNakshatra(jd: Double): NakshatraInfo {
        val moonLon = norm360(AstronomicalEngine.moonSiderealLongitude(jd))
        val nakshatra = Nakshatras.forSiderealLongitude(moonLon)
        val degreeWithin = moonLon - nakshatra.startDegree
        val pada = (floor(degreeWithin / (Nakshatras.SPAN_DEGREES / 4.0)).toInt() + 1).coerceIn(1, 4)
        return NakshatraInfo(
            nakshatra = nakshatra,
            pada = pada,
            degreeWithinNakshatra = degreeWithin
        )
    }

    /** Amanta lunar month name, approximated from the Sun's sidereal rashi. */
    fun calculateMaas(jd: Double): String {
        val sunLon = norm360(AstronomicalEngine.sunSiderealLongitude(jd))
        val rashiIndex = (sunLon / 30.0).toInt().coerceIn(0, 11)
        return amantaMonthBySunRashi[rashiIndex]
    }

    /**
     * Approximate Adhik Maas (intercalary month) detection: a lunar month
     * is intercalary when it does not contain a solar sign transition
     * (Sankranti) — i.e. the Sun occupies the same rashi at both the
     * preceding and following new moon. We approximate the preceding/
     * following new-moon JDs from the current elongation rather than doing
     * a full iterative search, which is sufficient for a UI-level flag but
     * can occasionally mis-flag the day or two nearest an exact Sankranti.
     */
    fun isAdhikMaas(jd: Double): Boolean {
        val elong = norm360(AstronomicalEngine.elongation(jd))
        val daysSinceNewMoon = (elong / 360.0) * SYNODIC_MONTH_DAYS
        val lastNewMoonJd = jd - daysSinceNewMoon
        val nextNewMoonJd = lastNewMoonJd + SYNODIC_MONTH_DAYS

        val rashiAtStart = (norm360(AstronomicalEngine.sunSiderealLongitude(lastNewMoonJd)) / 30.0).toInt()
        val rashiAtEnd = (norm360(AstronomicalEngine.sunSiderealLongitude(nextNewMoonJd)) / 30.0).toInt()

        return rashiAtStart == rashiAtEnd
    }

    fun calculateMoonPhase(jd: Double): MoonPhase {
        val illumFraction = AstronomicalEngine.moonIlluminationFraction(jd)
        val elong = norm360(AstronomicalEngine.elongation(jd))

        val phaseName = when {
            elong < 11.25 || elong >= 348.75 -> MoonPhaseName.NEW_MOON
            elong < 78.75 -> MoonPhaseName.WAXING_CRESCENT
            elong < 101.25 -> MoonPhaseName.FIRST_QUARTER
            elong < 168.75 -> MoonPhaseName.WAXING_GIBBOUS
            elong < 191.25 -> MoonPhaseName.FULL_MOON
            elong < 258.75 -> MoonPhaseName.WANING_GIBBOUS
            elong < 281.25 -> MoonPhaseName.LAST_QUARTER
            else -> MoonPhaseName.WANING_CRESCENT
        }

        return MoonPhase(
            illuminationPercent = illumFraction * 100.0,
            phaseName = phaseName
        )
    }

    fun calculate(jd: Double): PanchangState {
        val sunLon = norm360(AstronomicalEngine.sunSiderealLongitude(jd))
        val moonLon = norm360(AstronomicalEngine.moonSiderealLongitude(jd))
        return PanchangState(
            jd = jd,
            tithi = calculateTithi(jd),
            nakshatraInfo = calculateNakshatra(jd),
            maas = calculateMaas(jd),
            isAdhikMaas = isAdhikMaas(jd),
            moonPhase = calculateMoonPhase(jd),
            sunSiderealLongitude = sunLon,
            moonSiderealLongitude = moonLon
        )
    }
}
