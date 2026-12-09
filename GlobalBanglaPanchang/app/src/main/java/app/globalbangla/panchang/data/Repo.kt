package app.globalbangla.panchang.data

import android.content.Context
import app.globalbangla.panchang.engine.BengaliCal
import app.globalbangla.panchang.engine.DayPanchang
import app.globalbangla.panchang.engine.Kind
import app.globalbangla.panchang.engine.PanchangEngine
import app.globalbangla.panchang.engine.Places
import app.globalbangla.panchang.engine.YEvent
import app.globalbangla.panchang.engine.YearIndexer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** Settings that influence calculation results. */
data class CalcSettings(val placeKey: String, val ayanamsa: Int, val bengaliMode: Int) {
    val tag: String get() = "$placeKey|$ayanamsa|$bengaliMode"
}

class DayCell(
    val epochDay: Long,
    val gregorianDay: Int,
    val bengaliDay: Int,
    val bengaliMonth: Int,
    val bengaliYear: Int,
    val tithiAtSunrise: Int,
    val events: List<YEvent>
)

class MonthData(val year: Int, val month: Int, val cells: List<DayCell>) {
    val firstBengaliMonth: Int get() = cells.first().bengaliMonth
    val lastBengaliMonth: Int get() = cells.last().bengaliMonth
    val firstBengaliYear: Int get() = cells.first().bengaliYear
    val lastBengaliYear: Int get() = cells.last().bengaliYear
}

class Upcoming(
    val amavasya: YEvent?,
    val purnima: YEvent?,
    val ekadashi: YEvent?,
    val festivals: List<YEvent>
)

class Repo(ctx: Context) {
    private val db = AppDb.get(ctx)
    private val memory = HashMap<String, List<YEvent>>()
    private val engines = HashMap<String, PanchangEngine>()

    companion object {
        /** Bump when the calculation changes so stale cached rows are ignored and purged. */
        const val ENGINE_VERSION = "v1"
        const val MIN_YEAR = 1793
        const val MAX_YEAR = 2593
        /** Years 1950..2050 were cross-checked against published almanac dates by the app author; others are computed only. */
        const val VALIDATED_FROM = 1950
        const val VALIDATED_TO = 2050
    }

    @Synchronized
    fun engine(s: CalcSettings): PanchangEngine =
        engines.getOrPut("${s.placeKey}|${s.ayanamsa}") { PanchangEngine(Places.byKey(s.placeKey), s.ayanamsa) }

    suspend fun yearEvents(year: Int, s: CalcSettings): List<YEvent> = withContext(Dispatchers.Default) {
        val group = "$ENGINE_VERSION|$year|${s.tag}"
        synchronized(memory) { memory[group] }?.let { return@withContext it }
        var list: List<YEvent> = emptyList()
        try {
            list = db.events().byGroup(group).map {
                YEvent(it.eventKey, Kind.valueOf(it.kind), it.epochDay, it.tithi, it.lunarMonth, it.startJd, it.endJd)
            }
        } catch (e: Exception) {
            list = emptyList()
        }
        if (list.isEmpty()) {
            list = YearIndexer(engine(s), s.bengaliMode).build(year)
            try {
                db.events().deleteOtherVersions("$ENGINE_VERSION|%")
                db.events().insertAll(list.map {
                    EventEntity(
                        groupKey = group, eventKey = it.key, kind = it.kind.name, epochDay = it.epochDay,
                        tithi = it.tithi, lunarMonth = it.lunarMonth, startJd = it.startJd, endJd = it.endJd
                    )
                })
            } catch (e: Exception) {
                // Cache is optional; results are still returned.
            }
        }
        synchronized(memory) { memory[group] = list }
        list
    }

    suspend fun monthData(year: Int, month: Int, s: CalcSettings): MonthData {
        val events = yearEvents(year, s)
        return withContext(Dispatchers.Default) {
            val eng = engine(s)
            val first = LocalDate.of(year, month, 1)
            val cells = ArrayList<DayCell>()
            for (d in 1..first.lengthOfMonth()) {
                val e = first.plusDays((d - 1).toLong()).toEpochDay()
                val b = BengaliCal.forDay(e, s.bengaliMode, s.ayanamsa)
                cells.add(DayCell(e, d, b.day, b.month, b.year, eng.tithiAtSunrise(e), events.filter { it.epochDay == e }))
            }
            MonthData(year, month, cells)
        }
    }

    suspend fun dayEvents(epochDay: Long, s: CalcSettings): List<YEvent> {
        val y = LocalDate.ofEpochDay(epochDay).year
        return yearEvents(y, s).filter { it.epochDay == epochDay }
    }

    suspend fun dayPanchang(epochDay: Long, s: CalcSettings): DayPanchang =
        withContext(Dispatchers.Default) { engine(s).dayPanchang(epochDay) }

    suspend fun upcoming(today: Long, s: CalcSettings): Upcoming {
        val y = LocalDate.ofEpochDay(today).year
        val all = ArrayList<YEvent>()
        all.addAll(yearEvents(y, s))
        if (y + 1 <= MAX_YEAR) all.addAll(yearEvents(y + 1, s))
        val future = all.filter { it.epochDay >= today }.sortedBy { it.epochDay }
        return Upcoming(
            amavasya = future.firstOrNull { it.kind == Kind.AMAVASYA },
            purnima = future.firstOrNull { it.kind == Kind.PURNIMA },
            ekadashi = future.firstOrNull { it.kind == Kind.EKADASHI },
            festivals = future.filter { it.kind == Kind.FESTIVAL }.take(6)
        )
    }
}
