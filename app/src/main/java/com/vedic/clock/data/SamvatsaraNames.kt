package com.vedic.clock.data

/**
 * The 60 traditional Samvatsara names — the Hindu calendar's 60-year
 * repeating cycle of named years (linked to Brihaspati/Jupiter's ~60-year
 * synodic cycle relative to the nakshatras). Index 0 = Prabhava,
 * index 59 = Akshaya, then the cycle repeats.
 *
 * Note: some regional traditions start the cycle or number the years
 * slightly differently — this is the commonly published order used in
 * most modern Panchangs.
 */
object SamvatsaraNames {
    val names: List<String> = listOf(
        "Prabhava", "Vibhava", "Shukla", "Pramoda", "Prajapati",
        "Angirasa", "Shrimukha", "Bhava", "Yuva", "Dhatri",
        "Ishvara", "Bahudhanya", "Pramathi", "Vikrama", "Vishu",
        "Chitrabhanu", "Subhanu", "Tarana", "Parthiva", "Vyaya",
        "Sarvajit", "Sarvadhari", "Virodhi", "Vikriti", "Khara",
        "Nandana", "Vijaya", "Jaya", "Manmatha", "Durmukhi",
        "Hemalambi", "Vilambi", "Vikari", "Sharvari", "Plava",
        "Shubhakrit", "Shobhakrit", "Krodhi", "Vishvavasu", "Parabhava",
        "Plavanga", "Kilaka", "Saumya", "Sadharana", "Virodhikrit",
        "Paridhavi", "Pramadi", "Ananda", "Rakshasa", "Anala",
        "Pingala", "Kalayukti", "Siddharthi", "Raudra", "Durmati",
        "Dundubhi", "Rudhirodgari", "Raktakshi", "Krodhana", "Akshaya"
    )
}
