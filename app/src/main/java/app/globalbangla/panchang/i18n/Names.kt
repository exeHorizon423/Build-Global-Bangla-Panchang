package app.globalbangla.panchang.i18n

import app.globalbangla.panchang.engine.FestivalDb
import app.globalbangla.panchang.engine.Kind
import app.globalbangla.panchang.engine.YEvent
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

/** Names of calendar / panchang terms. Terms without a verified translation are shown in transliteration (Latin). */
object Names {
    private val bnMonthEn = listOf("Boishakh", "Joishtho", "Ashar", "Shrabon", "Bhadro", "Ashshin", "Kartik", "Ogrohayon", "Poush", "Magh", "Falgun", "Choitro")
    private val bnMonthBn = listOf("বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন", "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র")
    private val bnMonthHi = listOf("बैशाख", "ज्येष्ठ", "आषाढ़", "श्रावण", "भाद्रपद", "आश्विन", "कार्तिक", "अग्रहायण", "पौष", "माघ", "फाल्गुन", "चैत्र")

    private val lunEn = listOf("Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada", "Ashwin", "Kartik", "Agrahayana", "Pausha", "Magha", "Phalguna")
    private val lunBn = listOf("চৈত্র", "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন", "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন")
    private val lunHi = listOf("चैत्र", "वैशाख", "ज्येष्ठ", "आषाढ़", "श्रावण", "भाद्रपद", "आश्विन", "कार्तिक", "मार्गशीर्ष", "पौष", "माघ", "फाल्गुन")

    private val tithiEn = listOf("Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami", "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami", "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi")
    private val tithiBn = listOf("প্রতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী", "ষষ্ঠী", "সপ্তমী", "অষ্টমী", "নবমী", "দশমী", "একাদশী", "দ্বাদশী", "ত্রয়োদশী", "চতুর্দশী")
    private val tithiHi = listOf("प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी", "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी", "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी")

    private val nakEn = listOf("Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra", "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni", "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha", "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha", "Purva Bhadrapada", "Uttara Bhadrapada", "Revati")
    private val nakBn = listOf("অশ্বিনী", "ভরণী", "কৃত্তিকা", "রোহিণী", "মৃগশিরা", "আর্দ্রা", "পুনর্বসু", "পুষ্যা", "অশ্লেষা", "মঘা", "পূর্বফাল্গুনী", "উত্তরফাল্গুনী", "হস্তা", "চিত্রা", "স্বাতী", "বিশাখা", "অনুরাধা", "জ্যেষ্ঠা", "মূলা", "পূর্বাষাঢ়া", "উত্তরাষাঢ়া", "শ্রবণা", "ধনিষ্ঠা", "শতভিষা", "পূর্বভাদ্রপদ", "উত্তরভাদ্রপদ", "রেবতী")
    private val nakHi = listOf("अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा", "पुनर्वसु", "पुष्य", "आश्लेषा", "मघा", "पूर्वाफाल्गुनी", "उत्तराफाल्गुनी", "हस्त", "चित्रा", "स्वाति", "विशाखा", "अनुराधा", "ज्येष्ठा", "मूल", "पूर्वाषाढ़ा", "उत्तराषाढ़ा", "श्रवण", "धनिष्ठा", "शतभिषा", "पूर्वभाद्रपद", "उत्तरभाद्रपद", "रेवती")

    private val yogaEn = listOf("Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda", "Sukarma", "Dhriti", "Shula", "Ganda", "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra", "Siddhi", "Vyatipata", "Variyana", "Parigha", "Shiva", "Siddha", "Sadhya", "Shubha", "Shukla", "Brahma", "Indra", "Vaidhriti")
    private val karanaMovable = listOf("Bava", "Balava", "Kaulava", "Taitila", "Gara", "Vanija", "Vishti")
    private val karanaFixed = listOf("Shakuni", "Chatushpada", "Naga")

    private val bnWeek = listOf("রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার")
    private val bnWeekShort = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি")
    private val hiWeek = listOf("रविवार", "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार")
    private val hiWeekShort = listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")
    private val rashiEn = listOf("Mesha", "Vrishabha", "Mithuna", "Karka", "Simha", "Kanya", "Tula", "Vrishchika", "Dhanu", "Makara", "Kumbha", "Meena")

    private fun nl(lang: String) = if (lang == "bn" || lang == "hi") lang else "en"

    private fun pick(lang: String, en: List<String>, bn: List<String>, hi: List<String>, i: Int): String =
        when (nl(lang)) { "bn" -> bn[i]; "hi" -> hi[i]; else -> en[i] }

    fun bengaliMonth(i: Int, lang: String) = pick(lang, bnMonthEn, bnMonthBn, bnMonthHi, i)
    fun lunarMonth(i: Int, lang: String) = pick(lang, lunEn, lunBn, lunHi, i)
    fun nakshatra(n: Int, lang: String) = pick(lang, nakEn, nakBn, nakHi, (n - 1).coerceIn(0, 26))
    fun yoga(n: Int) = yogaEn[(n - 1).coerceIn(0, 26)]
    fun rashi(i: Int) = rashiEn[i.coerceIn(0, 11)]

    fun karana(k: Int): String = when {
        k <= 0 -> "Kimstughna"
        k >= 57 -> karanaFixed[(k - 57).coerceIn(0, 2)]
        else -> karanaMovable[(k - 1) % 7]
    }

    /** n in 1..30. 15 = Purnima, 30 = Amavasya. */
    fun tithi(n: Int, lang: String): String {
        val l = nl(lang)
        return when {
            n == 15 -> when (l) { "bn" -> "পূর্ণিমা"; "hi" -> "पूर्णिमा"; else -> "Purnima" }
            n == 30 -> when (l) { "bn" -> "অমাবস্যা"; "hi" -> "अमावस्या"; else -> "Amavasya" }
            else -> pick(lang, tithiEn, tithiBn, tithiHi, (n - 1) % 15)
        }
    }

    fun paksha(n: Int, lang: String): String {
        val shukla = n <= 15
        return when (nl(lang)) {
            "bn" -> if (shukla) "শুক্ল" else "কৃষ্ণ"
            "hi" -> if (shukla) "शुक्ल" else "कृष्ण"
            else -> if (shukla) "Shukla" else "Krishna"
        }
    }

    fun tithiFull(n: Int, lang: String): String =
        if (n == 15 || n == 30) tithi(n, lang) else paksha(n, lang) + " " + tithi(n, lang)

    private fun locale(lang: String): Locale =
        if (Strings.isTranslated(lang)) Locale.forLanguageTag(lang) else Locale.ENGLISH

    fun weekdayIndex(epochDay: Long): Int = LocalDate.ofEpochDay(epochDay).dayOfWeek.value % 7 // Sunday = 0

    fun weekday(epochDay: Long, lang: String, short: Boolean = false): String {
        val i = weekdayIndex(epochDay)
        return when (nl(lang)) {
            "bn" -> if (short) bnWeekShort[i] else bnWeek[i]
            "hi" -> if (short) hiWeekShort[i] else hiWeek[i]
            else -> {
                val dow = LocalDate.ofEpochDay(epochDay).dayOfWeek
                dow.getDisplayName(if (short) TextStyle.SHORT else TextStyle.FULL, locale(lang))
            }
        }
    }

    fun weekdayShortByIndex(i: Int, lang: String): String = weekday(3L + i, lang, true) // epochDay 3 = Sunday 1970-01-04

    fun gregorianMonth(m: Int, lang: String): String =
        Month.of(m).getDisplayName(TextStyle.FULL_STANDALONE, locale(lang))

    fun festivalName(key: String, lang: String): String {
        val f = FestivalDb.get(key)
        if (f != null) return if (lang == "bn") f.nameBn else f.nameEn
        return when (key) {
            Kind.AMAVASYA.name -> tithi(30, lang)
            Kind.PURNIMA.name -> tithi(15, lang)
            Kind.EKADASHI.name -> tithi(11, lang)
            Kind.PRADOSH.name -> if (lang == "bn") "প্রদোষ" else "Pradosh"
            else -> key
        }
    }

    fun eventName(e: YEvent, lang: String): String = festivalName(e.key, lang)

    fun localizeDigits(s: String, lang: String, useBn: Boolean): String {
        if (lang != "bn" || !useBn) return s
        val sb = StringBuilder(s.length)
        for (c in s) sb.append(if (c in '0'..'9') ('০' + (c - '0')) else c)
        return sb.toString()
    }
}
