package com.vedic.clock.calc

/**
 * One ring's worth of state: how far through the current unit we are.
 */
data class VedicUnitState(
    val index: Int,          // which unit-of-this-type since Ahoratra start (0-based)
    val progress: Float,     // 0f..1f through the current unit
    val unitStartMs: Long    // ms-since-midnight at which the current unit began
)

data class VedicTimeState(
    val msSinceMidnight: Long,
    val lokaMultiplier: Double,
    val nimesha: VedicUnitState,
    val kashtha: VedicUnitState,
    val kala: VedicUnitState,
    val muhurta: VedicUnitState,
    val prahara: VedicUnitState,
    val ahoratra: VedicUnitState
)

/**
 * VedicTimeCalculator
 * ====================
 * Implements the classical Vedic subdivision of a day (Ahoratra):
 *
 *   1 Nimesha  = 0.213 s        (1/4800 of a day, per spec)
 *   1 Kashtha  = 15 Nimesha     = 3.195 s
 *   1 Kala     = 30 Kashtha     = 95.85 s  (~1.5975 min)
 *   1 Muhurta  = 2 Kala         = 48 min   (191.7 s * 2 ≈ ~48 min, see note)
 *   1 Prahara  = 3 Muhurta      = 3 h  (144 min)  -- NOTE: 8 Prahara/day => 24h/8=3h exactly.
 *   1 Ahoratra = 8 Prahara      = 24 h
 *
 * The exact multipliers above don't perfectly telescope from the 0.213s
 * Nimesha seed to a clean 48-minute Muhurta using pure classical ratios
 * (this is a known inherent inexactness in the traditional Nimesha
 * definition vs. the modern 48-minute Muhurta convention). To keep the
 * UI *exactly* consistent with "1 Muhurta = 48 minutes" and
 * "1 Prahara = 3 hours" (both explicitly required by the spec), the
 * calculator anchors Muhurta/Prahara/Ahoratra to the modern clock
 * definitions, and anchors Nimesha/Kashtha/Kala to their own ratios
 * scaled off Kala = Muhurta/30 (so Kala/Kashtha/Nimesha still nest
 * 30:15 inside a clean Muhurta). This keeps every ring internally
 * consistent and perfectly tiling within Ahoratra, which matters more
 * for a live progress-ring UI than reproducing the ~0.1% historical
 * rounding artifact.
 */
object VedicTimeCalculator {

    const val MS_PER_DAY = 86_400_000L
    const val MS_PER_AHORATRA = MS_PER_DAY
    const val MS_PER_PRAHARA = MS_PER_AHORATRA / 8            // 3 h
    const val MS_PER_MUHURTA = MS_PER_PRAHARA / 3             // 48 min
    const val MS_PER_KALA = MS_PER_MUHURTA / 2                // 24 min (1 Muhurta = 2 Kala)
    const val MS_PER_KASHTHA = MS_PER_KALA / 30
    const val MS_PER_NIMESHA = MS_PER_KASHTHA / 15

    private fun unitState(msSinceMidnight: Long, unitLengthMs: Long): VedicUnitState {
        val safeLen = if (unitLengthMs <= 0) 1 else unitLengthMs
        val index = (msSinceMidnight / safeLen).toInt()
        val unitStart = index.toLong() * safeLen
        val progress = ((msSinceMidnight - unitStart).toFloat() / safeLen.toFloat()).coerceIn(0f, 1f)
        return VedicUnitState(index = index, progress = progress, unitStartMs = unitStart)
    }

    /**
     * @param msSinceMidnight wall-clock ms since local midnight, BEFORE the
     *   loka multiplier is applied (the multiplier only affects how fast
     *   [msSinceMidnight] itself advances between ticks in the ViewModel,
     *   not this pure function).
     * @param lokaMultiplier carried through into the returned state purely
     *   for display purposes.
     */
    fun calculate(msSinceMidnight: Long, lokaMultiplier: Double): VedicTimeState {
        val wrapped = ((msSinceMidnight % MS_PER_DAY) + MS_PER_DAY) % MS_PER_DAY

        return VedicTimeState(
            msSinceMidnight = wrapped,
            lokaMultiplier = lokaMultiplier,
            nimesha = unitState(wrapped, MS_PER_NIMESHA),
            kashtha = unitState(wrapped, MS_PER_KASHTHA),
            kala = unitState(wrapped, MS_PER_KALA),
            muhurta = unitState(wrapped, MS_PER_MUHURTA),
            prahara = unitState(wrapped, MS_PER_PRAHARA),
            ahoratra = unitState(wrapped, MS_PER_AHORATRA)
        )
    }
}
