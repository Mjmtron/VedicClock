package com.vedic.clock.calc

import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * AstronomicalEngine
 * ===================
 * Pure-function astronomical calculations used throughout the app (Tithi,
 * Nakshatra, Moon phase, etc).
 *
 * IMPORTANT / VERIFICATION NOTE:
 * The original spec asked for this engine to be ported directly from a
 * separate "JyotishVeda" project. That source was not available in this
 * conversation, so this file implements a **low-precision Meeus-style
 * truncated series** instead (the explicitly-allowed fallback from the
 * spec). It is accurate to roughly 0.01°-0.1° for the Sun and a few
 * arc-minutes for the Moon over the last few thousand years, which is
 * more than sufficient for Tithi/Nakshatra/Paksha classification, but it
 * is NOT observatory-grade and should not be used for eclipse prediction
 * or anything requiring sub-arcsecond accuracy. See ADVANCED_GUIDE.md for
 * how to swap in a higher-precision engine (e.g. VSOP87 / ELP2000) later.
 *
 * All longitudes are TROPICAL (measured from the mean equinox of date).
 * Sidereal (nirayana) longitudes used for Nakshatra/Tithi purposes are
 * derived by subtracting the Lahiri ayanamsa (see [lahiriAyanamsa]).
 */
object AstronomicalEngine {

    private const val JD_EPOCH_2000 = 2451545.0 // J2000.0

    /** Converts an epoch-millis timestamp (UTC) to a Julian Day number. */
    fun toJulianDay(epochMillis: Long): Double {
        val unixDays = epochMillis / 86_400_000.0
        // Unix epoch (1970-01-01T00:00:00Z) = JD 2440587.5
        return unixDays + 2440587.5
    }

    fun toEpochMillis(jd: Double): Long {
        return (((jd - 2440587.5) * 86_400_000.0)).toLong()
    }

    private fun centuriesSinceJ2000(jd: Double): Double = (jd - JD_EPOCH_2000) / 36525.0

    private fun norm360(deg: Double): Double {
        var d = deg % 360.0
        if (d < 0) d += 360.0
        return d
    }

    /**
     * Truncated low-precision solar ecliptic longitude (tropical), degrees.
     * Meeus, "Astronomical Algorithms", ch. 25 (low-precision solar coords).
     */
    fun sunEclipticLongitude(jd: Double): Double {
        val t = centuriesSinceJ2000(jd)
        val l0 = norm360(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = norm360(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
        val mRad = Math.toRadians(m)
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(mRad) +
            (0.019993 - 0.000101 * t) * sin(2 * mRad) +
            0.000289 * sin(3 * mRad)
        return norm360(l0 + c)
    }

    /**
     * Truncated low-precision lunar ecliptic longitude (tropical), degrees.
     * Meeus ch. 47-style truncated series (main periodic terms only).
     */
    fun moonEclipticLongitude(jd: Double): Double {
        val t = centuriesSinceJ2000(jd)

        val lPrime = norm360(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t)
        val d = norm360(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t)
        val m = norm360(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t)
        val mPrime = norm360(134.9633964 + 477198.8675055 * t + 0.0089970 * t * t)

        val dRad = Math.toRadians(d)
        val mRad = Math.toRadians(m)
        val mpRad = Math.toRadians(mPrime)

        // Main periodic perturbation terms (largest-amplitude subset).
        var deltaL = 6.288774 * sin(mpRad)
        deltaL += 1.274027 * sin(2 * dRad - mpRad)
        deltaL += 0.658314 * sin(2 * dRad)
        deltaL += 0.213618 * sin(2 * mpRad)
        deltaL -= 0.185116 * sin(mRad)
        deltaL -= 0.114332 * sin(2 * Math.toRadians(93.2720950 + 483202.0175233 * t))
        deltaL += 0.058793 * sin(2 * dRad - 2 * mpRad)
        deltaL += 0.057066 * sin(2 * dRad - mRad - mpRad)
        deltaL += 0.053322 * sin(2 * dRad + mpRad)
        deltaL += 0.045758 * sin(2 * dRad - mRad)
        deltaL -= 0.040923 * sin(mRad - mpRad)
        deltaL -= 0.034720 * sin(dRad)
        deltaL -= 0.030383 * sin(mRad + mpRad)

        return norm360(lPrime + deltaL)
    }

    /**
     * Lahiri (Chitrapaksha) ayanamsa in degrees for the given Julian Day.
     * Linear approximation good to a few arc-minutes across historical range.
     */
    fun lahiriAyanamsa(jd: Double): Double {
        val t = centuriesSinceJ2000(jd)
        // Ayanamsa ~23.85667 deg at J2000, precessing ~50.29"/year (~1.3970 deg/century)
        return 23.85667 + 1.39670 * t - 0.000132 * t * t
    }

    /** Sidereal (nirayana) Sun longitude, degrees, [0,360). */
    fun sunSiderealLongitude(jd: Double): Double =
        norm360(sunEclipticLongitude(jd) - lahiriAyanamsa(jd))

    /** Sidereal (nirayana) Moon longitude, degrees, [0,360). */
    fun moonSiderealLongitude(jd: Double): Double =
        norm360(moonEclipticLongitude(jd) - lahiriAyanamsa(jd))

    /** Moon-Sun elongation in degrees, [0,360), using SIDEREAL longitudes (cancels ayanamsa anyway). */
    fun elongation(jd: Double): Double =
        norm360(moonEclipticLongitude(jd) - sunEclipticLongitude(jd))

    /**
     * Fractional illumination of the Moon's disc, 0.0 (new) .. 1.0 (full),
     * from the phase angle approximation.
     */
    fun moonIlluminationFraction(jd: Double): Double {
        val elong = Math.toRadians(elongation(jd))
        return (1.0 - cos(elong)) / 2.0
    }

    /** Convenience: JD for "now". */
    fun nowJd(): Double = toJulianDay(System.currentTimeMillis())

    /** Floor-mod helper used by callers needing integer bucket indices. */
    fun floorDiv(value: Double, divisor: Double): Int = floor(value / divisor).toInt()

    /**
     * Converts a proleptic calendar date to a Julian Day number, using the
     * standard Meeus algorithm. Dates on/after 1582-10-15 are treated as
     * Gregorian; earlier dates use the (proleptic) Julian calendar, which
     * is the conventional choice for ancient/historical dates. [year] uses
     * astronomical year numbering, i.e. 1 BCE = year 0, 2 BCE = year -1,
     * etc. — callers converting from a "N BCE" label should pass
     * `-(N - 1)`.
     */
    fun julianDayFromCalendar(year: Int, month: Int, day: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val isGregorian = (year > 1582) || (year == 1582 && (month > 10 || (month == 10 && day >= 15)))
        val b = if (isGregorian) {
            val a = floor(y / 100.0)
            2 - a + floor(a / 4.0)
        } else {
            0.0
        }
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    /**
     * A calendar date result from [calendarDateFromJulianDay]. [year] uses
     * astronomical year numbering (1 BCE = 0); use [formatAstronomicalYear]
     * to render it as a "N BCE" / "N CE" label. [day] may carry a
     * fractional part representing the time of day, which callers of this
     * app can safely ignore/round since nothing here needs sub-day
     * precision on the *output* side.
     */
    data class CalendarDate(val year: Int, val month: Int, val day: Double)

    /**
     * Inverse of [julianDayFromCalendar] — converts a Julian Day number
     * back to a proleptic calendar date (Gregorian on/after JD 2299160.5,
     * i.e. 1582-10-15; Julian calendar before that), per Meeus ch. 7.
     */
    fun calendarDateFromJulianDay(jd: Double): CalendarDate {
        val jdShifted = jd + 0.5
        val z = floor(jdShifted)
        val f = jdShifted - z

        val a = if (z < 2299161.0) {
            z
        } else {
            val alpha = floor((z - 1867216.25) / 36524.25)
            z + 1 + alpha - floor(alpha / 4.0)
        }

        val b = a + 1524
        val c = floor((b - 122.1) / 365.25)
        val d = floor(365.25 * c)
        val e = floor((b - d) / 30.6001)

        val day = b - d - floor(30.6001 * e) + f
        val month = if (e < 14) e - 1 else e - 13
        val year = if (month > 2) c - 4716 else c - 4715

        return CalendarDate(year = year.toInt(), month = month.toInt(), day = day)
    }

    /**
     * Formats an astronomical-year-numbering year (1 BCE = 0, as used
     * throughout this file) as a human "N BCE" / "N CE" label.
     */
    fun formatAstronomicalYear(astronomicalYear: Int): String {
        return if (astronomicalYear <= 0) {
            "${1 - astronomicalYear} BCE"
        } else {
            "$astronomicalYear CE"
        }
    }
}
