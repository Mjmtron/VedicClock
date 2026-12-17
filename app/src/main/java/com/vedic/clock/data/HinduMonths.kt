package com.vedic.clock.data

/**
 * The 12 lunar (Amanta-system) month names, in traditional calendar
 * order starting from Chaitra — the first month of the Hindu calendar
 * year. (`Panchang.calculateMaas` derives the *current* month from the
 * Sun's sidereal rashi; this list is the fixed reference order used for
 * display, e.g. showing "all months" with the current one highlighted.)
 */
object HinduMonths {
    val namesInYearOrder: List<String> = listOf(
        "Chaitra", "Vaisakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada",
        "Ashwin", "Kartika", "Margashirsha", "Pausha", "Magha", "Phalguna"
    )
}
