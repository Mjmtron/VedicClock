package com.vedic.clock.data

/**
 * A selectable cosmic realm and the clock-speed multiplier it applies.
 *
 * [tier] places the realm relative to Bhuloka (Earth/Prithvi) in the
 * traditional 14-Loka cosmology: [LokaTier.UPPER] realms sit above
 * Bhuloka, [LokaTier.MIDDLE] is Bhuloka itself, and [LokaTier.LOWER]
 * realms (the 7 Patalas) sit below it. [order] is the display order,
 * ascending from the highest Loka (Satyaloka) down to the lowest
 * (Patala), with Bhuloka in the middle — used to render Prithvi
 * centered in the UI, exactly as the classical cosmology places it as
 * the boundary realm between the heavens and the netherworlds.
 */
data class Loka(
    val id: String,
    val displayName: String,
    val sanskritName: String,
    val multiplier: Double,
    val description: String,
    val tier: LokaTier,
    val order: Int
)

enum class LokaTier { UPPER, MIDDLE, LOWER }

/**
 * All 14 traditional Lokas (7 upper realms including Bhuloka/Earth, plus
 * the 7 lower Patala realms), per Puranic cosmology (e.g. Bhagavata
 * Purana / Vishnu Purana descriptions of the fourteen worlds).
 *
 * IMPORTANT: only Bhuloka (1x) and Swarloka (360x, the traditional
 * "1 deva-year = 360 human years" ratio) have a real scriptural time
 * ratio behind them. The other 12 multipliers are this app's own
 * illustrative extrapolation -- a smooth-ish progression that gets
 * faster the higher the Loka and slower the deeper the Patala -- chosen
 * to make the Loka speed-selector feature interesting across all 14
 * realms, not a claim about traditional/scriptural time ratios for each
 * one. This is called out explicitly in the in-app picker and in
 * FEATURES.md.
 */
object Lokas {
    // --- Upper Lokas (highest to lowest) ---
    val SATYALOKA = Loka(
        id = "satyaloka",
        displayName = "Satyaloka",
        sanskritName = "सत्यलोक",
        multiplier = 43_200.0,
        description = "The abode of Brahma (also called Brahmaloka) — the highest of the 14 worlds.",
        tier = LokaTier.UPPER,
        order = 0
    )
    val TAPOLOKA = Loka(
        id = "tapoloka",
        displayName = "Tapoloka",
        sanskritName = "तपोलोक",
        multiplier = 12_000.0,
        description = "Realm of ascetics who have transcended desire through tapas (austerity).",
        tier = LokaTier.UPPER,
        order = 1
    )
    val JANALOKA = Loka(
        id = "janaloka",
        displayName = "Janaloka",
        sanskritName = "जनलोक",
        multiplier = 4_320.0,
        description = "Realm of the sons of Brahma and other highly realized sages.",
        tier = LokaTier.UPPER,
        order = 2
    )
    val MAHARLOKA = Loka(
        id = "maharloka",
        displayName = "Maharloka",
        sanskritName = "महर्लोक",
        multiplier = 1_000.0,
        description = "Realm of great sages, said to survive the periodic dissolution of the lower worlds.",
        tier = LokaTier.UPPER,
        order = 3
    )
    val SWARLOKA = Loka(
        id = "swarloka",
        displayName = "Swarloka (Swarga)",
        sanskritName = "स्वर्लोक",
        multiplier = 360.0,
        description = "Indra's heaven — traditionally, one deva-year here equals 360 human years.",
        tier = LokaTier.UPPER,
        order = 4
    )
    val BHUVARLOKA = Loka(
        id = "bhuvarloka",
        displayName = "Bhuvarloka",
        sanskritName = "भुवर्लोक",
        multiplier = 10.0,
        description = "The atmospheric realm between Earth and Swarga, home to minor celestial beings.",
        tier = LokaTier.UPPER,
        order = 5
    )
    val BHULOKA = Loka(
        id = "bhuloka",
        displayName = "Prithvi (Earth)",
        sanskritName = "भूलोक",
        multiplier = 1.0,
        description = "The mortal realm — time flows at its natural pace. The middle world, between the six heavens above and the seven Patalas below.",
        tier = LokaTier.MIDDLE,
        order = 6
    )

    // --- Lower Lokas / Patalas (highest/nearest Earth to deepest) ---
    val ATALA = Loka(
        id = "atala",
        displayName = "Atala",
        sanskritName = "अतल",
        multiplier = 0.8,
        description = "The first of the seven Patalas, ruled by Bala, son of Maya.",
        tier = LokaTier.LOWER,
        order = 7
    )
    val VITALA = Loka(
        id = "vitala",
        displayName = "Vitala",
        sanskritName = "वितल",
        multiplier = 0.6,
        description = "Second Patala, associated with Hara and the attendants of Shiva.",
        tier = LokaTier.LOWER,
        order = 8
    )
    val SUTALA = Loka(
        id = "sutala",
        displayName = "Sutala",
        sanskritName = "सुतल",
        multiplier = 0.4,
        description = "Third Patala, ruled by King Bali, said to surpass even Swarga in splendor.",
        tier = LokaTier.LOWER,
        order = 9
    )
    val TALATALA = Loka(
        id = "talatala",
        displayName = "Talatala",
        sanskritName = "तलातल",
        multiplier = 0.3,
        description = "Fourth Patala, realm of the asura architect Maya.",
        tier = LokaTier.LOWER,
        order = 10
    )
    val MAHATALA = Loka(
        id = "mahatala",
        displayName = "Mahatala",
        sanskritName = "महातल",
        multiplier = 0.2,
        description = "Fifth Patala, home to many-hooded serpent beings (Nagas).",
        tier = LokaTier.LOWER,
        order = 11
    )
    val RASATALA = Loka(
        id = "rasatala",
        displayName = "Rasatala",
        sanskritName = "रसातल",
        multiplier = 0.1,
        description = "Sixth Patala, traditionally home to the Danavas and Daityas.",
        tier = LokaTier.LOWER,
        order = 12
    )
    val PATALA = Loka(
        id = "patala",
        displayName = "Patala",
        sanskritName = "पाताल",
        multiplier = 0.05,
        description = "The seventh and deepest Patala, ruled by the serpent king Vasuki — time flows at its slowest here.",
        tier = LokaTier.LOWER,
        order = 13
    )

    /** All 14 Lokas, ordered top (Satyaloka) to bottom (Patala) with Bhuloka/Prithvi in the middle. */
    val all: List<Loka> = listOf(
        SATYALOKA, TAPOLOKA, JANALOKA, MAHARLOKA, SWARLOKA, BHUVARLOKA,
        BHULOKA,
        ATALA, VITALA, SUTALA, TALATALA, MAHATALA, RASATALA, PATALA
    )

    val default = BHULOKA
}
