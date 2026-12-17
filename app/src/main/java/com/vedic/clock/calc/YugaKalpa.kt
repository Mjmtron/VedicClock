package com.vedic.clock.calc

/**
 * YugaKalpa
 * =========
 * Traditional (Puranic) Hindu cosmological time cycles: the four Yugas,
 * the Mahayuga they compose, the Manvantara (71 Mahayugas), and the
 * Kalpa (14 Manvantaras / 1000 Mahayugas / one "day of Brahma").
 *
 * IMPORTANT: these are traditional/scriptural figures, not scientific or
 * astronomical claims — they're presented here as cultural/religious
 * reference material, the same way a historical or mythological timeline
 * would be. All "years" below are ordinary solar years (365.2425 days),
 * used only to convert the huge traditional year-counts into an
 * approximate "years/days remaining from today" figure for display.
 *
 * Traditional per-Yuga lengths (in years):
 *   Satya (Krita) Yuga : 1,728,000
 *   Treta Yuga         : 1,296,000
 *   Dvapara Yuga        :   864,000
 *   Kali Yuga           :   432,000
 *   ---------------------------------
 *   Mahayuga (Chatur Yuga), sum : 4,320,000
 *
 * Manvantara = 71 Mahayugas ≈ 306,720,000 years (the traditional figure
 * also includes additional "sandhi" twilight periods between Manvantaras
 * so that 14 Manvantaras sum to exactly 1000 Mahayugas over a Kalpa; this
 * simplified model omits those sandhi periods, which is a small — a few
 * percent — approximation on the Manvantara/Kalpa figures below).
 *
 * Kalpa = 14 Manvantaras = 1000 Mahayugas = 4,320,000,000 years = one day
 * in the life of Brahma.
 *
 * Traditional current position: we are in the 7th Manvantara (Vaivasvata)
 * of the current Kalpa (Shveta Varaha Kalpa) — i.e. 6 Manvantaras have
 * already passed — in the 28th Mahayuga of this Manvantara — i.e. 27
 * Mahayugas of this Manvantara have already passed — and within that
 * Mahayuga, Satya/Treta/Dvapara have passed and we are now in Kali Yuga,
 * traditionally said to have begun at midnight on 18 February 3102 BCE
 * (proleptic Julian calendar).
 */
object YugaKalpa {

    const val SATYA_YUGA_YEARS = 1_728_000L
    const val TRETA_YUGA_YEARS = 1_296_000L
    const val DVAPARA_YUGA_YEARS = 864_000L
    const val KALI_YUGA_YEARS = 432_000L
    val MAHAYUGA_YEARS: Long = SATYA_YUGA_YEARS + TRETA_YUGA_YEARS + DVAPARA_YUGA_YEARS + KALI_YUGA_YEARS // 4,320,000

    const val MAHAYUGAS_PER_MANVANTARA = 71
    val MANVANTARA_YEARS: Long = MAHAYUGAS_PER_MANVANTARA * MAHAYUGA_YEARS // 306,720,000 (sandhi-free approximation)

    const val MANVANTARAS_PER_KALPA = 14
    const val MAHAYUGAS_PER_KALPA = 1000
    val KALPA_YEARS: Long = MAHAYUGAS_PER_KALPA * MAHAYUGA_YEARS // 4,320,000,000

    // Traditional current position within the current Kalpa.
    const val MANVANTARAS_PASSED = 6   // we're in the 7th (Vaivasvata) Manvantara
    const val MAHAYUGAS_PASSED_IN_MANVANTARA = 27 // we're in the 28th Mahayuga of it
    const val CURRENT_MANVANTARA_NAME = "Vaivasvata"
    const val CURRENT_KALPA_NAME = "Shveta Varaha"

    private const val SOLAR_YEAR_DAYS = 365.2425

    // Traditional start of the current Kali Yuga: midnight, 18 Feb 3102 BCE
    // (proleptic Julian calendar). 3102 BCE -> astronomical year -3101.
    private val KALI_YUGA_START_JD: Double = AstronomicalEngine.julianDayFromCalendar(-3101, 2, 18.0)

    data class YugaKalpaState(
        val yearsElapsedInKaliYuga: Double,
        val yearsRemainingInKaliYuga: Double,
        val yearsElapsedInCurrentKalpa: Double,
        val yearsRemainingInCurrentKalpa: Double
    )

    fun yearsElapsedInKaliYuga(jd: Double): Double =
        ((jd - KALI_YUGA_START_JD) / SOLAR_YEAR_DAYS).coerceAtLeast(0.0)

    fun yearsRemainingInKaliYuga(jd: Double): Double =
        (KALI_YUGA_YEARS - yearsElapsedInKaliYuga(jd)).coerceAtLeast(0.0)

    /** Total years elapsed in the current Kalpa so far, per the traditional position above. */
    fun yearsElapsedInCurrentKalpa(jd: Double): Double {
        val pastManvantaraYears = MANVANTARAS_PASSED.toDouble() * MANVANTARA_YEARS
        val pastMahayugaYears = MAHAYUGAS_PASSED_IN_MANVANTARA.toDouble() * MAHAYUGA_YEARS
        val pastYugasInCurrentMahayuga = (SATYA_YUGA_YEARS + TRETA_YUGA_YEARS + DVAPARA_YUGA_YEARS).toDouble()
        return pastManvantaraYears + pastMahayugaYears + pastYugasInCurrentMahayuga + yearsElapsedInKaliYuga(jd)
    }

    fun yearsRemainingInCurrentKalpa(jd: Double): Double =
        (KALPA_YEARS - yearsElapsedInCurrentKalpa(jd)).coerceAtLeast(0.0)

    fun calculate(jd: Double): YugaKalpaState = YugaKalpaState(
        yearsElapsedInKaliYuga = yearsElapsedInKaliYuga(jd),
        yearsRemainingInKaliYuga = yearsRemainingInKaliYuga(jd),
        yearsElapsedInCurrentKalpa = yearsElapsedInCurrentKalpa(jd),
        yearsRemainingInCurrentKalpa = yearsRemainingInCurrentKalpa(jd)
    )
}
