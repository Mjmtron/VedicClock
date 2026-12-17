package com.vedic.clock.data

/**
 * A pre-loaded historical/mythological date used by the Converter tab.
 *
 * [bceYear] is the traditional "N BCE" label used for display. For the
 * actual Julian Day calculation we convert to astronomical year numbering
 * (1 BCE = year 0) via `-(bceYear - 1)`, anchored to Jan 1 of that
 * proleptic-Julian year as a nominal placeholder date — these are
 * legendary/traditional dates, not astronomically-attested events, so a
 * day-level anchor is already far finer precision than the underlying
 * sources support.
 */
data class HistoricalDate(
    val id: String,
    val title: String,
    val sanskritTitle: String,
    val bceYear: Int,
    val note: String
) {
    /** Astronomical-year-numbering year (1 BCE = 0) for JD conversion. */
    val astronomicalYear: Int get() = -(bceYear - 1)
}

object HistoricalDates {
    val RAMA_JANMA = HistoricalDate(
        id = "rama_janma",
        title = "Rama Janma",
        sanskritTitle = "राम जन्म",
        bceYear = 5114,
        note = "Traditional date of Lord Rama's birth (Treta Yuga)."
    )
    val KRISHNA_JANMA = HistoricalDate(
        id = "krishna_janma",
        title = "Krishna Janma",
        sanskritTitle = "कृष्ण जन्म",
        bceYear = 3228,
        note = "Traditional date of Lord Krishna's birth (Dwapara Yuga)."
    )
    val MAHABHARATA_WAR = HistoricalDate(
        id = "mahabharata_war",
        title = "Mahabharata War",
        sanskritTitle = "महाभारत युद्ध",
        bceYear = 3139,
        note = "Traditional date of the start of the Kurukshetra War."
    )
    val BUDDHA_PURNIMA = HistoricalDate(
        id = "buddha_purnima",
        title = "Buddha Purnima",
        sanskritTitle = "बुद्ध पूर्णिमा",
        bceYear = 623,
        note = "Traditional date of Gautama Buddha's birth."
    )

    val all = listOf(RAMA_JANMA, KRISHNA_JANMA, MAHABHARATA_WAR, BUDDHA_PURNIMA)
}
