package com.vedic.clock.data

/** How a festival's date is traditionally determined. */
enum class FestivalDateBasis {
    /** Fixed to a specific Tithi within a specific Maas + Paksha. */
    TITHI,
    /** Fixed to a solar/sidereal event (e.g. Sun's ingress into Capricorn). */
    SOLAR,
    /** Fixed by the Islamic lunar calendar (not the Hindu luni-solar calendar). */
    ISLAMIC_LUNAR
}

data class Festival(
    val id: String,
    val name: String,
    val sanskritName: String,
    val basis: FestivalDateBasis,
    val maas: String? = null,       // e.g. "Chaitra" — null if not TITHI-based
    val paksha: String? = null,     // "Shukla" or "Krishna" — null if not TITHI-based
    val tithi: Int? = null,         // 1..15 within the paksha — null if not TITHI-based
    val description: String
)

object Festivals {
    val all: List<Festival> = listOf(
        Festival(
            id = "ugadi",
            name = "Ugadi",
            sanskritName = "युगादि",
            basis = FestivalDateBasis.TITHI,
            maas = "Chaitra", paksha = "Shukla", tithi = 1,
            description = "Hindu New Year celebrated in Karnataka, Andhra Pradesh, and Telangana."
        ),

        Festival(
            id = "gudi_padwa",
            name = "Gudi Padwa",
            sanskritName = "गुढी पाडवा",
            basis = FestivalDateBasis.TITHI,
            maas = "Chaitra", paksha = "Shukla", tithi = 1,
            description = "Traditional New Year celebrated in Maharashtra."
        ),

        Festival(
            id = "akshaya_tritiya",
            name = "Akshaya Tritiya",
            sanskritName = "अक्षय तृतीया",
            basis = FestivalDateBasis.TITHI,
            maas = "Vaisakha", paksha = "Shukla", tithi = 3,
            description = "An auspicious day for new beginnings, charity, and prosperity."
        ),

        Festival(
            id = "nirjala_ekadashi",
            name = "Nirjala Ekadashi",
            sanskritName = "निर्जला एकादशी",
            basis = FestivalDateBasis.TITHI,
            maas = "Jyeshtha", paksha = "Shukla", tithi = 11,
            description = "The strictest of all Ekadashi fasts, observed without water."
        ),

        Festival(
            id = "guru_purnima",
            name = "Guru Purnima",
            sanskritName = "गुरु पूर्णिमा",
            basis = FestivalDateBasis.TITHI,
            maas = "Ashadha", paksha = "Shukla", tithi = 15,
            description = "Honors spiritual and academic teachers."
        ),

        Festival(
            id = "nag_panchami",
            name = "Nag Panchami",
            sanskritName = "नाग पंचमी",
            basis = FestivalDateBasis.TITHI,
            maas = "Shravana", paksha = "Shukla", tithi = 5,
            description = "Festival dedicated to the worship of serpent deities."
        ),

        Festival(
            id = "raksha_bandhan",
            name = "Raksha Bandhan",
            sanskritName = "रक्षा बंधन",
            basis = FestivalDateBasis.TITHI,
            maas = "Shravana", paksha = "Shukla", tithi = 15,
            description = "Celebrates the bond between brothers and sisters."
        ),

        Festival(
            id = "varalakshmi_vratam",
            name = "Varalakshmi Vratam",
            sanskritName = "वरलक्ष्मी व्रतम्",
            basis = FestivalDateBasis.TITHI,
            description = "Observed on the Friday before the full moon of Shravana in honor of Goddess Lakshmi."
        ),

        Festival(
            id = "hartalika_teej",
            name = "Hartalika Teej",
            sanskritName = "हरितालिका तीज",
            basis = FestivalDateBasis.TITHI,
            maas = "Bhadrapada", paksha = "Shukla", tithi = 3,
            description = "Women observe a fast for marital happiness and the blessings of Lord Shiva and Goddess Parvati."
        ),

        Festival(
            id = "anant_chaturdashi",
            name = "Anant Chaturdashi",
            sanskritName = "अनंत चतुर्दशी",
            basis = FestivalDateBasis.TITHI,
            maas = "Bhadrapada", paksha = "Shukla", tithi = 14,
            description = "Dedicated to Lord Vishnu; also marks Ganesh Visarjan."
        ),

        Festival(
            id = "karva_chauth",
            name = "Karva Chauth",
            sanskritName = "करवा चौथ",
            basis = FestivalDateBasis.TITHI,
            maas = "Kartika", paksha = "Krishna", tithi = 4,
            description = "Married women observe a fast for the longevity of their husbands."
        ),

        Festival(
            id = "ahoi_ashtami",
            name = "Ahoi Ashtami",
            sanskritName = "अहोई अष्टमी",
            basis = FestivalDateBasis.TITHI,
            maas = "Kartika", paksha = "Krishna", tithi = 8,
            description = "Observed by mothers for the well-being of their children."
        ),

        Festival(
            id = "dhanteras",
            name = "Dhanteras",
            sanskritName = "धनतेरस",
            basis = FestivalDateBasis.TITHI,
            maas = "Ashwin", paksha = "Krishna", tithi = 13,
            description = "Marks the beginning of the Diwali festival and honors Lord Dhanvantari and Goddess Lakshmi."
        ),

        Festival(
            id = "naraka_chaturdashi",
            name = "Naraka Chaturdashi",
            sanskritName = "नरक चतुर्दशी",
            basis = FestivalDateBasis.TITHI,
            maas = "Ashwin", paksha = "Krishna", tithi = 14,
            description = "Celebrates Lord Krishna's victory over the demon Narakasura."
        ),

        Festival(
            id = "govardhan_puja",
            name = "Govardhan Puja",
            sanskritName = "गोवर्धन पूजा",
            basis = FestivalDateBasis.TITHI,
            maas = "Kartika", paksha = "Shukla", tithi = 1,
            description = "Commemorates Lord Krishna lifting Govardhan Hill."
        ),

        Festival(
            id = "bhai_dooj",
            name = "Bhai Dooj",
            sanskritName = "भाई दूज",
            basis = FestivalDateBasis.TITHI,
            maas = "Kartika", paksha = "Shukla", tithi = 2,
            description = "Celebrates the bond between brothers and sisters."
        ),

        Festival(
            id = "devuthani_ekadashi",
            name = "Devuthani Ekadashi",
            sanskritName = "देवउठनी एकादशी",
            basis = FestivalDateBasis.TITHI,
            maas = "Kartika", paksha = "Shukla", tithi = 11,
            description = "Marks the awakening of Lord Vishnu from Yoga Nidra."
        ),

        Festival(
            id = "kartik_purnima",
            name = "Kartik Purnima",
            sanskritName = "कार्तिक पूर्णिमा",
            basis = FestivalDateBasis.TITHI,
            maas = "Kartika", paksha = "Shukla", tithi = 15,
            description = "A sacred full moon dedicated to Lord Vishnu and Lord Shiva."
        )
    )
}
