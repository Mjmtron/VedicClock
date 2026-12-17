package com.vedic.clock.data

/** One of the 27 Nakshatras (lunar mansions), each spanning 360/27 = 13°20'. */
data class Nakshatra(
    val index: Int,       // 0-based, 0 = Ashwini
    val name: String,
    val startDegree: Double
)

object Nakshatras {
    const val SPAN_DEGREES = 360.0 / 27.0 // 13.333...

    val names = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishtha", "Shatabhisha",
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    val all: List<Nakshatra> = names.mapIndexed { i, n ->
        Nakshatra(index = i, name = n, startDegree = i * SPAN_DEGREES)
    }

    /** Returns the Nakshatra containing [siderealMoonLongitude] (degrees, 0..360). */
    fun forSiderealLongitude(siderealMoonLongitude: Double): Nakshatra {
        val norm = ((siderealMoonLongitude % 360.0) + 360.0) % 360.0
        val idx = (norm / SPAN_DEGREES).toInt().coerceIn(0, 26)
        return all[idx]
    }
}
