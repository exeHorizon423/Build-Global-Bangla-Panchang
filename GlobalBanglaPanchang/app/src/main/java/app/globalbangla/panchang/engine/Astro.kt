package app.globalbangla.panchang.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tan

/**
 * Low-level astronomy: Sun / Moon ecliptic longitude (Meeus, "Astronomical Algorithms", ch. 25 and 47),
 * Delta-T (Espenak & Meeus polynomials), Lahiri / Fagan-Bradley ayanamsa, and rise/set search.
 * Pure Kotlin, no Android dependencies.
 */
object Astro {
    const val J2000 = 2451545.0
    const val EPOCH_JD = 2440587.5 // Julian Day of 1970-01-01T00:00Z
    private const val D2R = PI / 180.0
    private const val R2D = 180.0 / PI

    fun n360(x: Double): Double {
        val r = x % 360.0
        return if (r < 0.0) r + 360.0 else r
    }

    /** Smallest signed difference of two angles in (-180, 180]. */
    fun wrap180(x: Double): Double {
        var r = n360(x)
        if (r > 180.0) r -= 360.0
        return r
    }

    fun deltaT(y: Double): Double {
        return when {
            y < 1800.0 -> {
                val t = y - 1700.0
                8.83 + 0.1603 * t - 0.0059285 * t.pow(2) + 0.00013336 * t.pow(3) - t.pow(4) / 1174000.0
            }
            y < 1860.0 -> {
                val t = y - 1800.0
                13.72 - 0.332447 * t + 0.0068612 * t.pow(2) + 0.0041116 * t.pow(3) -
                    0.00037436 * t.pow(4) + 0.0000121272 * t.pow(5) - 0.0000001699 * t.pow(6) +
                    0.000000000875 * t.pow(7)
            }
            y < 1900.0 -> {
                val t = y - 1860.0
                7.62 + 0.5737 * t - 0.251754 * t.pow(2) + 0.01680668 * t.pow(3) -
                    0.0004473624 * t.pow(4) + t.pow(5) / 233174.0
            }
            y < 1920.0 -> {
                val t = y - 1900.0
                -2.79 + 1.494119 * t - 0.0598939 * t.pow(2) + 0.0061966 * t.pow(3) - 0.000197 * t.pow(4)
            }
            y < 1941.0 -> {
                val t = y - 1920.0
                21.20 + 0.84493 * t - 0.076100 * t.pow(2) + 0.0020936 * t.pow(3)
            }
            y < 1961.0 -> {
                val t = y - 1950.0
                29.07 + 0.407 * t - t.pow(2) / 233.0 + t.pow(3) / 2547.0
            }
            y < 1986.0 -> {
                val t = y - 1975.0
                45.45 + 1.067 * t - t.pow(2) / 260.0 - t.pow(3) / 718.0
            }
            y < 2005.0 -> {
                val t = y - 2000.0
                63.86 + 0.3345 * t - 0.060374 * t.pow(2) + 0.0017275 * t.pow(3) +
                    0.000651814 * t.pow(4) + 0.00002373599 * t.pow(5)
            }
            y < 2050.0 -> {
                val t = y - 2000.0
                62.92 + 0.32217 * t + 0.005589 * t.pow(2)
            }
            y < 2150.0 -> {
                val u = (y - 1820.0) / 100.0
                -20.0 + 32.0 * u * u - 0.5628 * (2150.0 - y)
            }
            else -> {
                val u = (y - 1820.0) / 100.0
                -20.0 + 32.0 * u * u
            }
        }
    }

    /** Julian centuries (TT) from J2000 for a UT Julian day. */
    fun tCent(jdUt: Double): Double {
        val y = 2000.0 + (jdUt - J2000) / 365.25
        return (jdUt + deltaT(y) / 86400.0 - J2000) / 36525.0
    }

    /** Sun tropical longitude (degrees), aberration included, nutation excluded. */
    fun sunLon(jd: Double): Double {
        val t = tCent(jd)
        val l0 = 280.46646 + 36000.76983 * t + 0.0003032 * t * t
        val m = (357.52911 + 35999.05029 * t - 0.0001537 * t * t) * D2R
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(m) +
            (0.019993 - 0.000101 * t) * sin(2.0 * m) +
            0.000289 * sin(3.0 * m)
        return n360(l0 + c - 0.00569)
    }

    // Meeus table 47.A (longitude, 1e-6 degree): D, M, M', F, coefficient
    private val MOON_LR = arrayOf(
        intArrayOf(0, 0, 1, 0, 6288774), intArrayOf(2, 0, -1, 0, 1274027), intArrayOf(2, 0, 0, 0, 658314),
        intArrayOf(0, 0, 2, 0, 213618), intArrayOf(0, 1, 0, 0, -185116), intArrayOf(0, 0, 0, 2, -114332),
        intArrayOf(2, 0, -2, 0, 58793), intArrayOf(2, -1, -1, 0, 57066), intArrayOf(2, 0, 1, 0, 53322),
        intArrayOf(2, -1, 0, 0, 45758), intArrayOf(0, 1, -1, 0, -40923), intArrayOf(1, 0, 0, 0, -34720),
        intArrayOf(0, 1, 1, 0, -30383), intArrayOf(2, 0, 0, -2, 15327), intArrayOf(0, 0, 1, 2, -12528),
        intArrayOf(0, 0, 1, -2, 10980), intArrayOf(4, 0, -1, 0, 10675), intArrayOf(0, 0, 3, 0, 10034),
        intArrayOf(4, 0, -2, 0, 8548), intArrayOf(2, 1, -1, 0, -7888), intArrayOf(2, 1, 0, 0, -6766),
        intArrayOf(1, 0, -1, 0, -5163), intArrayOf(1, 1, 0, 0, 4987), intArrayOf(2, -1, 1, 0, 4036),
        intArrayOf(2, 0, 2, 0, 3994), intArrayOf(4, 0, 0, 0, 3861), intArrayOf(2, 0, -3, 0, 3665),
        intArrayOf(0, 1, -2, 0, -2689), intArrayOf(2, 0, -1, 2, -2602), intArrayOf(2, -1, -2, 0, 2390),
        intArrayOf(1, 0, 1, 0, -2348), intArrayOf(2, -2, 0, 0, 2236), intArrayOf(0, 1, 2, 0, -2120),
        intArrayOf(0, 2, 0, 0, -2069), intArrayOf(2, -2, -1, 0, 2048), intArrayOf(2, 0, 1, -2, -1773),
        intArrayOf(2, 0, 0, 2, -1595), intArrayOf(4, -1, -1, 0, 1215), intArrayOf(0, 0, 2, 2, -1110),
        intArrayOf(3, 0, -1, 0, -892), intArrayOf(2, 1, 1, 0, -810), intArrayOf(4, -1, -2, 0, 759),
        intArrayOf(0, 2, -1, 0, -713), intArrayOf(2, 2, -1, 0, -700), intArrayOf(2, 1, -2, 0, 691),
        intArrayOf(2, -1, 0, -2, 596), intArrayOf(4, 0, 1, 0, 549), intArrayOf(0, 0, 4, 0, 537),
        intArrayOf(4, -1, 0, 0, 520), intArrayOf(1, 0, -2, 0, -487), intArrayOf(2, 1, 0, -2, -399),
        intArrayOf(0, 0, 2, -2, -381), intArrayOf(1, 1, 1, 0, 351), intArrayOf(3, 0, -2, 0, -340),
        intArrayOf(4, 0, -3, 0, 330), intArrayOf(2, -1, 2, 0, 327), intArrayOf(0, 2, 1, 0, -323),
        intArrayOf(1, 1, -1, 0, 299), intArrayOf(2, 0, 3, 0, 294)
    )

    // Principal terms of Meeus table 47.B (latitude, 1e-6 degree)
    private val MOON_B = arrayOf(
        intArrayOf(0, 0, 0, 1, 5128122), intArrayOf(0, 0, 1, 1, 280602), intArrayOf(0, 0, 1, -1, 277693),
        intArrayOf(2, 0, 0, -1, 173237), intArrayOf(2, 0, -1, 1, 55413), intArrayOf(2, 0, -1, -1, 46271),
        intArrayOf(2, 0, 0, 1, 32573), intArrayOf(0, 0, 2, 1, 17198), intArrayOf(2, 0, 1, -1, 9266),
        intArrayOf(0, 0, 2, -1, 8822), intArrayOf(2, -1, 0, -1, 8216), intArrayOf(2, 0, -2, -1, 4324),
        intArrayOf(2, 0, 1, 1, 4200), intArrayOf(2, 1, 0, -1, -3359)
    )

    private fun eFactor(m: Int, e: Double): Double {
        val a = abs(m)
        return if (a == 1) e else if (a == 2) e * e else 1.0
    }

    /** Moon tropical longitude in degrees (no nutation). */
    fun moonLon(jd: Double): Double {
        val t = tCent(jd)
        val lp = 218.3164477 + 481267.88123421 * t - 0.0015786 * t * t + t.pow(3) / 538841.0 - t.pow(4) / 65194000.0
        val d = (297.8501921 + 445267.1114034 * t - 0.0018819 * t * t + t.pow(3) / 545868.0 - t.pow(4) / 113065000.0) * D2R
        val m = (357.5291092 + 35999.0502909 * t - 0.0001536 * t * t + t.pow(3) / 24490000.0) * D2R
        val mp = (134.9633964 + 477198.8675055 * t + 0.0087414 * t * t + t.pow(3) / 69699.0 - t.pow(4) / 14712000.0) * D2R
        val f = (93.2720950 + 483202.0175233 * t - 0.0036539 * t * t - t.pow(3) / 3526000.0 + t.pow(4) / 863310000.0) * D2R
        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t
        var s = 0.0
        for (r in MOON_LR) {
            s += r[4] * eFactor(r[1], e) * sin(r[0] * d + r[1] * m + r[2] * mp + r[3] * f)
        }
        val a1 = (119.75 + 131.849 * t) * D2R
        val a2 = (53.09 + 479264.290 * t) * D2R
        s += 3958.0 * sin(a1) + 1962.0 * sin(lp * D2R - f) + 318.0 * sin(a2)
        return n360(lp + s / 1.0e6)
    }

    /** Moon ecliptic latitude in degrees (principal terms; adequate for rise/set to a few minutes). */
    fun moonLat(jd: Double): Double {
        val t = tCent(jd)
        val lp = (218.3164477 + 481267.88123421 * t - 0.0015786 * t * t + t.pow(3) / 538841.0 - t.pow(4) / 65194000.0) * D2R
        val d = (297.8501921 + 445267.1114034 * t - 0.0018819 * t * t + t.pow(3) / 545868.0 - t.pow(4) / 113065000.0) * D2R
        val m = (357.5291092 + 35999.0502909 * t - 0.0001536 * t * t + t.pow(3) / 24490000.0) * D2R
        val mp = (134.9633964 + 477198.8675055 * t + 0.0087414 * t * t + t.pow(3) / 69699.0 - t.pow(4) / 14712000.0) * D2R
        val f = (93.2720950 + 483202.0175233 * t - 0.0036539 * t * t - t.pow(3) / 3526000.0 + t.pow(4) / 863310000.0) * D2R
        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t
        var s = 0.0
        for (r in MOON_B) {
            s += r[4] * eFactor(r[1], e) * sin(r[0] * d + r[1] * m + r[2] * mp + r[3] * f)
        }
        val a1 = (119.75 + 131.849 * t) * D2R
        val a3 = (313.45 + 481266.484 * t) * D2R
        s += -2235.0 * sin(lp) + 382.0 * sin(a3) + 175.0 * sin(a1 - f) + 175.0 * sin(a1 + f) +
            127.0 * sin(lp - mp) - 115.0 * sin(lp + mp)
        return s / 1.0e6
    }

    /** Mean ayanamsa in degrees. method 0 = Lahiri (Chitrapaksha), 1 = Fagan-Bradley. */
    fun ayanamsa(jd: Double, method: Int): Double {
        val t = tCent(jd)
        val prec = (5028.796195 * t + 1.1054348 * t * t) / 3600.0
        val base = if (method == 1) 24.7405 else 23.85306
        return base + prec
    }

    fun elong(jd: Double): Double = n360(moonLon(jd) - sunLon(jd))
    fun sunSid(jd: Double, method: Int): Double = n360(sunLon(jd) - ayanamsa(jd, method))
    fun moonSid(jd: Double, method: Int): Double = n360(moonLon(jd) - ayanamsa(jd, method))

    /** Newton-style solver for an angle function f(jd) (degrees, mod 360) reaching [target]. */
    fun solveAngle(f: (Double) -> Double, target: Double, guess: Double, rate: Double): Double {
        var jd = guess
        for (i in 0 until 60) {
            val diff = wrap180(target - f(jd))
            jd += diff / rate
            if (abs(diff) < 1.0e-8) break
        }
        return jd
    }

    fun solveElong(target: Double, guess: Double): Double = solveAngle({ elong(it) }, target, guess, 12.19)

    fun prevNewMoon(jd: Double): Double {
        val e = elong(jd)
        var n = solveElong(0.0, jd - e / 12.19)
        if (n > jd) n = solveElong(0.0, n - 29.53)
        return n
    }

    fun nextNewMoon(newMoon: Double): Double = solveElong(0.0, newMoon + 29.53)

    fun gmst(jd: Double): Double {
        val t = (jd - J2000) / 36525.0
        return n360(280.46061837 + 360.98564736629 * (jd - J2000) + 0.000387933 * t * t - t.pow(3) / 38710000.0)
    }

    private fun altitude(jd: Double, lat: Double, lon: Double, moon: Boolean): Double {
        val t = tCent(jd)
        val eclLon = if (moon) moonLon(jd) else sunLon(jd)
        val eclLat = if (moon) moonLat(jd) else 0.0
        val eps = (23.4392911 - 0.0130042 * t) * D2R
        val l = eclLon * D2R
        val b = eclLat * D2R
        val ra = atan2(sin(l) * cos(eps) - tan(b) * sin(eps), cos(l)) * R2D
        val dec = asin(sin(b) * cos(eps) + cos(b) * sin(eps) * sin(l))
        val h = (gmst(jd) + lon - ra) * D2R
        val p = lat * D2R
        return asin(sin(p) * sin(dec) + cos(p) * cos(dec) * cos(h)) * R2D
    }

    /** First rise (rising=true) or set within 24 h after [startJd] (UT); null if none (polar day/night, no moonrise). */
    fun riseSet(startJd: Double, lat: Double, lon: Double, moon: Boolean, rising: Boolean): Double? {
        val h0 = if (moon) 0.125 else -0.8333
        val step = 1.0 / 72.0
        var t = startJd
        var f0 = altitude(t, lat, lon, moon) - h0
        for (i in 0 until 72) {
            val t1 = t + step
            val f1 = altitude(t1, lat, lon, moon) - h0
            val hit = if (rising) (f0 < 0.0 && f1 >= 0.0) else (f0 >= 0.0 && f1 < 0.0)
            if (hit) {
                var a = t
                var b = t1
                for (k in 0 until 40) {
                    val mid = (a + b) / 2.0
                    val fm = altitude(mid, lat, lon, moon) - h0
                    if ((fm >= 0.0) == (f1 >= 0.0)) b = mid else a = mid
                }
                return (a + b) / 2.0
            }
            t = t1
            f0 = f1
        }
        return null
    }

    fun floorDiv(x: Double): Long = floor(x).toLong()
}
