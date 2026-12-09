package app.globalbangla.panchang.engine

import java.time.LocalDate

enum class Kind { FESTIVAL, AMAVASYA, PURNIMA, EKADASHI, PRADOSH }

/** One computed occurrence. tithi is 1..30 (16..30 = Krishna paksha); lunarMonth is 0..11 (Chaitra = 0) or -1 for solar festivals. */
class YEvent(
    val key: String,
    val kind: Kind,
    val epochDay: Long,
    val tithi: Int,
    val lunarMonth: Int,
    val startJd: Double,
    val endJd: Double
)

/** Notification groups used in Settings. */
object Groups {
    const val AMAVASYA = "AMAVASYA"
    const val PURNIMA = "PURNIMA"
    const val EKADASHI = "EKADASHI"
    const val KALI = "KALI"
    const val DURGA = "DURGA"
    const val OTHER = "OTHER"
    val all = listOf(AMAVASYA, PURNIMA, EKADASHI, KALI, DURGA, OTHER)
}

class FestivalDef(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val group: String,
    val lunarMonth: Int,        // amanta month, Chaitra = 0; -1 when solar
    val tithi: Int,             // 1..30
    val rule: Rule,
    val solarMonth: Int,        // Bengali month 0..11 when solar, else -1
    val solarDay: Int,          // day of Bengali month; 0 = last day of month
    val descEn: String
) {
    val isSolar: Boolean get() = solarMonth >= 0
}

object FestivalDb {
    private fun lunar(id: String, en: String, bn: String, group: String, m: Int, t: Int, r: Rule, d: String) =
        FestivalDef(id, en, bn, group, m, t, r, -1, 0, d)

    private fun solar(id: String, en: String, bn: String, group: String, bm: Int, bd: Int, d: String) =
        FestivalDef(id, en, bn, group, -1, 0, Rule.SUNRISE, bm, bd, d)

    val all: List<FestivalDef> = listOf(
        solar("POILA_BOISHAKH", "Poila Boishakh (Bengali New Year)", "পয়লা বৈশাখ", Groups.OTHER, 0, 1,
            "First day of the Bengali year. Celebrated with Haal Khata (new account books), new clothes, processions and festive food."),
        solar("RABINDRA_JAYANTI", "Rabindra Jayanti", "রবীন্দ্র জয়ন্তী", Groups.OTHER, 0, 25,
            "Birth anniversary of Rabindranath Tagore (born 7 May 1861), observed on 25 Boishakh."),
        solar("NAZRUL_JAYANTI", "Nazrul Jayanti", "নজরুল জয়ন্তী", Groups.OTHER, 1, 11,
            "Birth anniversary of Kazi Nazrul Islam (born 25 May 1899), observed on 11 Joishtho."),
        solar("POUSH_SANKRANTI", "Poush Sankranti (Makar Sankranti)", "পৌষ সংক্রান্তি", Groups.OTHER, 8, 0,
            "Last day of the month of Poush. Harvest festival with pithe-puli, and the Gangasagar Mela."),
        solar("CHARAK", "Chaitra Sankranti (Charak / Gajan)", "চৈত্র সংক্রান্তি (চড়ক)", Groups.OTHER, 11, 0,
            "Last day of the Bengali year. Associated with Charak Puja and the Gajan festival of Lord Shiva."),
        lunar("RAM_NAVAMI", "Rama Navami", "রামনবমী", Groups.OTHER, 0, 9, Rule.MIDDAY,
            "Birth anniversary of Lord Rama, on Chaitra Shukla Navami. Observed when Navami prevails at midday."),
        lunar("AKSHAYA", "Akshaya Tritiya", "অক্ষয় তৃতীয়া", Groups.OTHER, 1, 3, Rule.MORNING,
            "Vaishakha Shukla Tritiya, regarded as an auspicious day for new beginnings. Businesses in Bengal perform Haal Khata."),
        lunar("BUDDHA", "Buddha Purnima", "বুদ্ধ পূর্ণিমা", Groups.OTHER, 1, 15, Rule.SUNRISE,
            "Vaishakha Purnima. Commemorates the birth, enlightenment and passing of Gautama Buddha."),
        lunar("RATH", "Rath Yatra", "রথযাত্রা", Groups.OTHER, 3, 2, Rule.SUNRISE,
            "Chariot festival of Lord Jagannath on Ashadha Shukla Dwitiya."),
        lunar("GURU_PURNIMA", "Guru Purnima", "গুরু পূর্ণিমা", Groups.OTHER, 3, 15, Rule.SUNRISE,
            "Ashadha Purnima. A day to honour teachers and spiritual guides."),
        lunar("RAKHI", "Raksha Bandhan / Jhulan Purnima", "রাখী বন্ধন / ঝুলন পূর্ণিমা", Groups.OTHER, 4, 15, Rule.AFTERNOON,
            "Shravana Purnima. Siblings' festival; the Jhulan Yatra of Radha-Krishna concludes on this day."),
        lunar("JANMASHTAMI", "Janmashtami", "জন্মাষ্টমী", Groups.OTHER, 4, 23, Rule.NIGHT,
            "Birth anniversary of Lord Krishna, on Krishna Ashtami of Shravana (amanta), observed at midnight."),
        lunar("GANESH", "Ganesh Chaturthi", "গণেশ চতুর্থী", Groups.OTHER, 5, 4, Rule.MIDDAY,
            "Bhadrapada Shukla Chaturthi, the birth anniversary of Lord Ganesha."),
        lunar("MAHALAYA", "Mahalaya", "মহালয়া", Groups.DURGA, 5, 30, Rule.SUNRISE,
            "Sarvapitri Amavasya. Tarpan is offered to ancestors and Devi Paksha begins, heralding Durga Puja."),
        lunar("SHASHTHI", "Durga Puja: Maha Shashthi", "দুর্গাপূজা: মহাষষ্ঠী", Groups.DURGA, 6, 6, Rule.SUNRISE,
            "Ashwin Shukla Shashthi. Bodhon and the unveiling of the Goddess; Durga Puja begins."),
        lunar("SAPTAMI", "Durga Puja: Maha Saptami", "দুর্গাপূজা: মহাসপ্তমী", Groups.DURGA, 6, 7, Rule.SUNRISE,
            "Ashwin Shukla Saptami. Nabapatrika (Kola Bou) snan and main worship begin."),
        lunar("ASHTAMI", "Durga Puja: Maha Ashtami", "দুর্গাপূজা: মহাঅষ্টমী", Groups.DURGA, 6, 8, Rule.SUNRISE,
            "Ashwin Shukla Ashtami. Pushpanjali, Kumari Puja and Sandhi Puja."),
        lunar("NAVAMI", "Durga Puja: Maha Navami", "দুর্গাপূজা: মহানবমী", Groups.DURGA, 6, 9, Rule.SUNRISE,
            "Ashwin Shukla Navami. Final day of worship, with the Navami Bhog."),
        lunar("DASHAMI", "Durga Puja: Bijoya Dashami", "দুর্গাপূজা: বিজয়া দশমী", Groups.DURGA, 6, 10, Rule.AFTERNOON,
            "Ashwin Shukla Dashami. Sindoor Khela, immersion (bisarjan) and Bijoya greetings."),
        lunar("LAKSHMI", "Kojagari Lakshmi Puja", "কোজাগরী লক্ষ্মীপূজা", Groups.OTHER, 6, 15, Rule.NIGHT,
            "Ashwin Purnima night. Goddess Lakshmi is worshipped with alpona and traditional sweets."),
        lunar("KALI", "Kali Puja (Shyama Puja)", "কালীপূজা", Groups.KALI, 6, 30, Rule.NIGHT,
            "New-moon night of Ashwin (amanta). Goddess Kali is worshipped at midnight (Nishita)."),
        lunar("DIWALI", "Diwali (Deepavali)", "দীপাবলি", Groups.KALI, 6, 30, Rule.PRADOSH,
            "Festival of lights; Lakshmi Puja at Pradosh on Ashwin Amavasya (amanta)."),
        lunar("JAGADDHATRI", "Jagaddhatri Puja", "জগদ্ধাত্রী পূজা", Groups.OTHER, 7, 9, Rule.SUNRISE,
            "Kartik Shukla Navami. Goddess Jagaddhatri is worshipped, most famously at Chandannagar and Krishnanagar."),
        lunar("BHAI_PHONTA", "Bhai Phonta", "ভাইফোঁটা", Groups.OTHER, 7, 2, Rule.AFTERNOON,
            "Kartik Shukla Dwitiya. Sisters apply a protective tilak on their brothers' foreheads."),
        lunar("SARASWATI", "Saraswati Puja (Basant Panchami)", "সরস্বতী পূজা", Groups.OTHER, 10, 5, Rule.MORNING,
            "Magha Shukla Panchami. Goddess Saraswati, patron of learning, is worshipped, especially in the morning."),
        lunar("SHIVARATRI", "Maha Shivaratri", "মহাশিবরাত্রি", Groups.OTHER, 10, 29, Rule.NIGHT,
            "Magha Krishna Chaturdashi (amanta). Night-long worship of Lord Shiva."),
        lunar("DOL", "Dol Jatra / Dol Purnima (Holi)", "দোলযাত্রা", Groups.OTHER, 11, 15, Rule.SUNRISE,
            "Phalguna Purnima. Festival of colours; also the birth anniversary of Sri Chaitanya (Gaur Purnima).")
    )

    private val byId: Map<String, FestivalDef> = all.associateBy { it.id }
    fun get(id: String): FestivalDef? = byId[id]

    fun groupOf(e: YEvent): String = when (e.kind) {
        Kind.AMAVASYA -> Groups.AMAVASYA
        Kind.PURNIMA -> Groups.PURNIMA
        Kind.EKADASHI -> Groups.EKADASHI
        Kind.PRADOSH -> Groups.OTHER
        Kind.FESTIVAL -> get(e.key)?.group ?: Groups.OTHER
    }
}

/**
 * Computes all festival and special tithi days of one Gregorian year.
 * Lunar months are amanta (new moon to new moon), named by the sidereal sign of the Sun at the starting new moon;
 * adhika months (no sankranti) are skipped for festivals.
 */
class YearIndexer(private val engine: PanchangEngine, private val bengaliMode: Int) {

    private class Lunation(val start: Double, val end: Double, val month: Int, val adhika: Boolean)

    private fun lunations(year: Int): List<Lunation> {
        val jd0 = Astro.EPOCH_JD + LocalDate.of(year - 1, 12, 1).toEpochDay()
        val endJd = Astro.EPOCH_JD + LocalDate.of(year + 1, 2, 15).toEpochDay()
        val out = ArrayList<Lunation>()
        var n0 = Astro.prevNewMoon(jd0)
        while (n0 < endJd) {
            val n1 = Astro.nextNewMoon(n0)
            val r0 = (Astro.sunSid(n0, engine.method) / 30.0).toInt()
            val r1 = (Astro.sunSid(n1, engine.method) / 30.0).toInt()
            out.add(Lunation(n0, n1, (r0 + 1) % 12, r0 == r1))
            n0 = n1
        }
        return out
    }

    fun build(year: Int): List<YEvent> {
        val res = ArrayList<YEvent>()
        fun inYear(e: Long) = LocalDate.ofEpochDay(e).year == year

        for (ln in lunations(year)) {
            // Special tithis (every lunation, including adhika months)
            val specials = listOf(
                Triple(11, Kind.EKADASHI, Rule.SUNRISE), Triple(26, Kind.EKADASHI, Rule.SUNRISE),
                Triple(15, Kind.PURNIMA, Rule.SUNRISE), Triple(30, Kind.AMAVASYA, Rule.SUNRISE),
                Triple(13, Kind.PRADOSH, Rule.PRADOSH), Triple(28, Kind.PRADOSH, Rule.PRADOSH)
            )
            for ((t, kind, rule) in specials) {
                val sp = engine.tithiSpan(t, ln.start)
                val e = engine.resolveDay(sp, rule)
                if (inYear(e)) res.add(YEvent(kind.name, kind, e, t, ln.month, sp.start, sp.end))
            }
            if (ln.adhika) continue
            for (f in FestivalDb.all) {
                if (f.isSolar || f.lunarMonth != ln.month) continue
                val sp = engine.tithiSpan(f.tithi, ln.start)
                val e = engine.resolveDay(sp, f.rule)
                if (inYear(e)) res.add(YEvent(f.id, Kind.FESTIVAL, e, f.tithi, ln.month, sp.start, sp.end))
            }
        }

        // Solar (Bengali-calendar) festivals
        val cur = BengaliCal.starts(year, bengaliMode, engine.method)
        val prev = BengaliCal.starts(year - 1, bengaliMode, engine.method)
        for (f in FestivalDb.all) {
            if (!f.isSolar) continue
            val e: Long = when (f.id) {
                "POUSH_SANKRANTI" -> prev[9] - 1        // last day of Poush, falls in January of [year]
                "CHARAK" -> cur[0] - 1                   // last day of Choitro, falls in April of [year]
                else -> cur[f.solarMonth] + (f.solarDay - 1)
            }
            if (inYear(e)) res.add(YEvent(f.id, Kind.FESTIVAL, e, 0, -1, 0.0, 0.0))
        }
        res.sortWith(compareBy<YEvent>({ it.epochDay }, { it.key }))
        return res
    }
}
