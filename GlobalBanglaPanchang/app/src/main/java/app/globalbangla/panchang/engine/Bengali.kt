package app.globalbangla.panchang.engine

import java.time.LocalDate
import kotlin.math.floor

/**
 * Bengali calendar.
 *
 * WEST_BENGAL: solar calendar. A month begins on the civil day AFTER the day (IST, UTC+5:30) on which the Sun
 * enters the next sidereal sign (sankranti). This is the modern-astronomy form of the traditional West Bengal
 * rule; printed panjikas that use Surya Siddhanta values can differ by one day in some months.
 *
 * BANGLADESH: the revised calendar with fixed Gregorian start dates (Bangla Academy table, 2019 revision),
 * applied uniformly here for comparison.
 */
object BengaliCal {
    const val WEST_BENGAL = 0
    const val BANGLADESH = 1

    class BDate(val year: Int, val month: Int, val day: Int, val monthLength: Int, val monthStart: Long) {
        val daysLeft: Int get() = monthLength - day
    }

    private val cache = HashMap<String, LongArray>()

    private fun sankrantiDay(gYear: Int, k: Int, method: Int): Long {
        val guess = Astro.EPOCH_JD + LocalDate.of(gYear, 4, 14).toEpochDay() + k * 30.4368
        val jd = Astro.solveAngle({ Astro.sunSid(it, method) }, 30.0 * k, guess, 0.9856)
        return floor(jd - Astro.EPOCH_JD + 5.5 / 24.0).toLong()
    }

    /** 13 month-start epoch days for the Bengali year that begins in Gregorian year [gYear]. */
    @Synchronized
    fun starts(gYear: Int, mode: Int, method: Int): LongArray {
        val key = "$mode|$method|$gYear"
        cache[key]?.let { return it }
        val s = LongArray(13)
        if (mode == BANGLADESH) {
            val d = arrayOf(
                intArrayOf(0, 4, 14), intArrayOf(0, 5, 15), intArrayOf(0, 6, 15), intArrayOf(0, 7, 16),
                intArrayOf(0, 8, 16), intArrayOf(0, 9, 16), intArrayOf(0, 10, 17), intArrayOf(0, 11, 16),
                intArrayOf(0, 12, 16), intArrayOf(1, 1, 15), intArrayOf(1, 2, 14), intArrayOf(1, 3, 15),
                intArrayOf(1, 4, 14)
            )
            for (i in 0 until 13) s[i] = LocalDate.of(gYear + d[i][0], d[i][1], d[i][2]).toEpochDay()
        } else {
            for (k in 0 until 12) s[k] = sankrantiDay(gYear, k, method) + 1
            s[12] = sankrantiDay(gYear + 1, 0, method) + 1
        }
        cache[key] = s
        return s
    }

    fun forDay(epochDay: Long, mode: Int, method: Int): BDate {
        var gy = LocalDate.ofEpochDay(epochDay).year
        var s = starts(gy, mode, method)
        if (epochDay < s[0]) {
            gy -= 1
            s = starts(gy, mode, method)
        }
        var k = 11
        while (k > 0 && s[k] > epochDay) k--
        return BDate(gy - 593, k, (epochDay - s[k]).toInt() + 1, (s[k + 1] - s[k]).toInt(), s[k])
    }

    /** Epoch day of 1 Boishakh of Bengali year [bYear]. */
    fun newYearDay(bYear: Int, mode: Int, method: Int): Long = starts(bYear + 593, mode, method)[0]
}
