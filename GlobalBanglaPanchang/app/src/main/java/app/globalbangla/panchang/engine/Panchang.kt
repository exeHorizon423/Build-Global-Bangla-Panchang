package app.globalbangla.panchang.engine

import java.time.Instant
import java.time.ZoneId
import kotlin.math.floor

class Place(
    val key: String,
    val name: String,
    val nameBn: String,
    val lat: Double,
    val lon: Double,
    val tzId: String
) {
    private val zone: ZoneId by lazy { ZoneId.of(tzId) }

    /** UTC offset in hours for a civil day. Time-zone rules are used for 1970-2035; outside that the 2000 standard offset is used. */
    fun offsetHours(epochDay: Long): Double {
        val sec = if (epochDay in 0L..24000L) epochDay * 86400L + 43200L else 946728000L
        return zone.rules.getOffset(Instant.ofEpochSecond(sec)).totalSeconds / 3600.0
    }

    fun epochDayOf(jdUt: Double): Long {
        val utDay = floor(jdUt - Astro.EPOCH_JD).toLong()
        return floor(jdUt - Astro.EPOCH_JD + offsetHours(utDay) / 24.0).toLong()
    }
}

object Places {
    val all: List<Place> = listOf(
        Place("kolkata", "Kolkata", "কলকাতা", 22.5726, 88.3639, "Asia/Kolkata"),
        Place("siliguri", "Siliguri", "শিলিগুড়ি", 26.7271, 88.3953, "Asia/Kolkata"),
        Place("durgapur", "Durgapur", "দুর্গাপুর", 23.5204, 87.3119, "Asia/Kolkata"),
        Place("asansol", "Asansol", "আসানসোল", 23.6739, 86.9524, "Asia/Kolkata"),
        Place("delhi", "Delhi", "দিল্লি", 28.6139, 77.2090, "Asia/Kolkata"),
        Place("mumbai", "Mumbai", "মুম্বই", 19.0760, 72.8777, "Asia/Kolkata"),
        Place("chennai", "Chennai", "চেন্নাই", 13.0827, 80.2707, "Asia/Kolkata"),
        Place("bengaluru", "Bengaluru", "বেঙ্গালুরু", 12.9716, 77.5946, "Asia/Kolkata"),
        Place("guwahati", "Guwahati", "গুয়াহাটি", 26.1445, 91.7362, "Asia/Kolkata"),
        Place("agartala", "Agartala", "আগরতলা", 23.8315, 91.2868, "Asia/Kolkata"),
        Place("bhubaneswar", "Bhubaneswar", "ভুবনেশ্বর", 20.2961, 85.8245, "Asia/Kolkata"),
        Place("patna", "Patna", "পাটনা", 25.5941, 85.1376, "Asia/Kolkata"),
        Place("varanasi", "Varanasi", "বারাণসী", 25.3176, 82.9739, "Asia/Kolkata"),
        Place("dhaka", "Dhaka", "ঢাকা", 23.8103, 90.4125, "Asia/Dhaka"),
        Place("chattogram", "Chattogram", "চট্টগ্রাম", 22.3569, 91.7832, "Asia/Dhaka"),
        Place("kathmandu", "Kathmandu", "কাঠমান্ডু", 27.7172, 85.3240, "Asia/Kathmandu"),
        Place("singapore", "Singapore", "সিঙ্গাপুর", 1.3521, 103.8198, "Asia/Singapore"),
        Place("dubai", "Dubai", "দুবাই", 25.2048, 55.2708, "Asia/Dubai"),
        Place("london", "London", "লন্ডন", 51.5074, -0.1278, "Europe/London"),
        Place("newyork", "New York", "নিউ ইয়র্ক", 40.7128, -74.0060, "America/New_York")
    )

    fun byKey(key: String): Place = all.firstOrNull { it.key == key } ?: all[0]
}

/** Which instant of a civil day decides which tithi "belongs" to the day. */
enum class Rule { SUNRISE, MORNING, MIDDAY, AFTERNOON, PRADOSH, NIGHT }

class Span(val start: Double, val end: Double)

class DayPanchang(
    val epochDay: Long,
    val sunrise: Double?,
    val sunset: Double?,
    val moonrise: Double?,
    val moonset: Double?,
    val tithi: Int,
    val tithiStart: Double,
    val tithiEnd: Double,
    val nakshatra: Int,
    val nakshatraEnd: Double,
    val yoga: Int,
    val yogaEnd: Double,
    val karana: Int,
    val karanaEnd: Double,
    val sunRashi: Int,
    val moonRashi: Int
)

class PanchangEngine(val place: Place, val method: Int) {
    private val srCache = HashMap<Long, Double?>()
    private val ssCache = HashMap<Long, Double?>()

    fun midnightJd(e: Long): Double = Astro.EPOCH_JD + e - place.offsetHours(e) / 24.0

    @Synchronized
    fun sunrise(e: Long): Double? {
        if (srCache.containsKey(e)) return srCache[e]
        val v = Astro.riseSet(midnightJd(e), place.lat, place.lon, false, true)
        srCache[e] = v
        return v
    }

    @Synchronized
    fun sunset(e: Long): Double? {
        if (ssCache.containsKey(e)) return ssCache[e]
        val v = Astro.riseSet(midnightJd(e), place.lat, place.lon, false, false)
        ssCache[e] = v
        return v
    }

    fun moonrise(e: Long): Double? = Astro.riseSet(midnightJd(e), place.lat, place.lon, true, true)
    fun moonset(e: Long): Double? = Astro.riseSet(midnightJd(e), place.lat, place.lon, true, false)

    fun ruleTime(e: Long, rule: Rule): Double {
        val sr = sunrise(e)
        val ss = sunset(e)
        if (sr == null || ss == null) return midnightJd(e) + 0.5
        val dl = ss - sr
        return when (rule) {
            Rule.SUNRISE -> sr
            Rule.MORNING -> sr + 0.3 * dl
            Rule.MIDDAY -> sr + 0.5 * dl
            Rule.AFTERNOON -> sr + 0.7 * dl
            Rule.PRADOSH -> ss + 72.0 / 1440.0
            Rule.NIGHT -> {
                val sr2 = sunrise(e + 1) ?: (sr + 1.0)
                (ss + sr2) / 2.0
            }
        }
    }

    /** Start/end (UT Julian day) of tithi [t] (1..30) belonging to the lunation starting at [newMoon]. */
    fun tithiSpan(t: Int, newMoon: Double): Span {
        val startDeg = ((t - 1) * 12).toDouble()
        val ts = Astro.solveElong(startDeg % 360.0, newMoon + startDeg / 12.19)
        val te = Astro.solveElong((t * 12).toDouble() % 360.0, ts + 1.0)
        return Span(ts, te)
    }

    /**
     * Civil day on which a tithi is observed: the first day whose [rule] instant lies inside the tithi.
     * If the tithi never covers that instant (kshaya), the sunrise rule is tried, then the day the tithi begins.
     */
    fun resolveDay(span: Span, rule: Rule): Long {
        val first = place.epochDayOf(span.start) - 1
        val last = place.epochDayOf(span.end) + 1
        val chain = if (rule == Rule.SUNRISE) listOf(Rule.SUNRISE) else listOf(rule, Rule.SUNRISE)
        for (r in chain) {
            var e = first
            while (e < last) {
                val rt = ruleTime(e, r)
                if (rt >= span.start && rt < span.end) return e
                e++
            }
        }
        return place.epochDayOf(span.start)
    }

    fun tithiAtSunrise(e: Long): Int {
        val jd = sunrise(e) ?: (midnightJd(e) + 0.25)
        return (Astro.elong(jd) / 12.0).toInt() + 1
    }

    fun dayPanchang(e: Long): DayPanchang {
        val sr = sunrise(e)
        val ss = sunset(e)
        val jd = sr ?: (midnightJd(e) + 0.25)
        val m = method

        val el = Astro.elong(jd)
        val tithi = (el / 12.0).toInt() + 1
        val tStartDeg = ((tithi - 1) * 12).toDouble()
        val tStart = Astro.solveElong(tStartDeg % 360.0, jd - (el - tStartDeg) / 12.19)
        val tEnd = Astro.solveElong((tithi * 12).toDouble() % 360.0, jd + (tithi * 12.0 - el) / 12.19)

        val seg = 360.0 / 27.0
        val ms = Astro.moonSid(jd, m)
        val nak = (ms / seg).toInt() + 1
        val nakEnd = Astro.solveAngle({ Astro.moonSid(it, m) }, (nak * seg) % 360.0, jd + (nak * seg - ms) / 13.176, 13.176)

        val sum = Astro.n360(Astro.sunSid(jd, m) + ms)
        val yoga = (sum / seg).toInt() + 1
        val yogaEnd = Astro.solveAngle(
            { Astro.n360(Astro.sunSid(it, m) + Astro.moonSid(it, m)) },
            (yoga * seg) % 360.0, jd + (yoga * seg - sum) / 14.15, 14.15
        )

        val k = (el / 6.0).toInt()
        val kEnd = Astro.solveElong(((k + 1) * 6).toDouble() % 360.0, jd + ((k + 1) * 6.0 - el) / 12.19)

        return DayPanchang(
            epochDay = e, sunrise = sr, sunset = ss, moonrise = moonrise(e), moonset = moonset(e),
            tithi = tithi, tithiStart = tStart, tithiEnd = tEnd,
            nakshatra = nak, nakshatraEnd = nakEnd, yoga = yoga, yogaEnd = yogaEnd,
            karana = k, karanaEnd = kEnd,
            sunRashi = (Astro.sunSid(jd, m) / 30.0).toInt(),
            moonRashi = (ms / 30.0).toInt()
        )
    }
}
