package app.globalbangla.panchang.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.globalbangla.panchang.AppVm
import app.globalbangla.panchang.data.DayCell
import app.globalbangla.panchang.data.MonthData
import app.globalbangla.panchang.data.Repo
import app.globalbangla.panchang.engine.BengaliCal
import app.globalbangla.panchang.engine.Kind
import app.globalbangla.panchang.engine.YEvent
import app.globalbangla.panchang.i18n.Names
import java.time.LocalDate

private fun kindColor(k: Kind): Color = when (k) {
    Kind.FESTIVAL -> Saffron
    Kind.PURNIMA -> Gold
    Kind.AMAVASYA -> Ink
    Kind.EKADASHI -> Teal
    Kind.PRADOSH -> Color(0xFF8E4A9E)
}

@Composable
fun YearPicker(title: String, from: Int, to: Int, current: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val st = rememberLazyListState(initialFirstVisibleItemIndex = (current - from - 3).coerceAtLeast(0))
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(state = st, modifier = Modifier.height(320.dp)) {
                items(to - from + 1) { i ->
                    val y = from + i
                    Text(
                        dg(y.toString()),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (y == current) FontWeight.Bold else FontWeight.Normal,
                        color = if (y == current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().clickable { onPick(y) }.padding(vertical = 12.dp, horizontal = 8.dp)
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("btn_close")) } }
    )
}

@Composable
fun CalendarScreen(vm: AppVm, nav: (Sub) -> Unit) {
    val s = vm.settings
    val lang = LocalLang.current
    var data by remember { mutableStateOf<MonthData?>(null) }
    var failed by remember { mutableStateOf(false) }
    var pickG by remember { mutableStateOf(false) }
    var pickB by remember { mutableStateOf(false) }

    LaunchedEffect(vm.viewYear, vm.viewMonth, s) {
        failed = false
        data = null
        try {
            data = vm.repo.monthData(vm.viewYear, vm.viewMonth, s)
        } catch (e: Exception) {
            failed = true
        }
    }

    val first = LocalDate.of(vm.viewYear, vm.viewMonth, 1)
    val canPrev = first.minusMonths(1).year >= Repo.MIN_YEAR
    val canNext = first.plusMonths(1).year <= Repo.MAX_YEAR

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { val p = first.minusMonths(1); vm.goToMonth(p.year, p.monthValue) }, enabled = canPrev) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("prev_month"))
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(dg(Names.gregorianMonth(vm.viewMonth, lang) + " " + vm.viewYear), style = MaterialTheme.typography.titleLarge)
                    val d = data
                    if (d != null) {
                        val a = Names.bengaliMonth(d.firstBengaliMonth, lang)
                        val b = Names.bengaliMonth(d.lastBengaliMonth, lang)
                        val yr = if (d.firstBengaliYear == d.lastBengaliYear) "${d.firstBengaliYear}" else "${d.firstBengaliYear}-${d.lastBengaliYear}"
                        Text(dg((if (a == b) a else "$a - $b") + " " + yr), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
                IconButton(onClick = { val p = first.plusMonths(1); vm.goToMonth(p.year, p.monthValue) }, enabled = canNext) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = tr("next_month"))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = {
                    val t = LocalDate.ofEpochDay(vm.today); vm.goToMonth(t.year, t.monthValue); vm.selectedDay = vm.today
                }, modifier = Modifier.weight(1f)) { Text(tr("today_btn")) }
                OutlinedButton(onClick = { pickG = true }, modifier = Modifier.weight(1f)) { Text(tr("gregorian_year")) }
                OutlinedButton(onClick = { pickB = true }, modifier = Modifier.weight(1f)) { Text(tr("bengali_year")) }
            }
        }
        if (vm.viewYear < Repo.VALIDATED_FROM || vm.viewYear > Repo.VALIDATED_TO) {
            item {
                GbpCard { Text(tr("outside_validated"), style = MaterialTheme.typography.bodyMedium) }
            }
        }
        item { MonthGrid(vm, data, failed) }
        item { Legend() }
        val d = data
        if (d != null) {
            val cell = d.cells.firstOrNull { it.epochDay == vm.selectedDay } ?: d.cells.first()
            item { SelectedDayCard(vm, cell, nav) }
            val withEvents = d.cells.filter { c -> c.events.any { it.kind != Kind.PRADOSH } }
            item { SectionTitle(tr("events_this_month")) }
            if (withEvents.isEmpty()) {
                item { Text(tr("no_events"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            for (c in withEvents) {
                for (e in c.events.filter { it.kind != Kind.PRADOSH }) {
                    item { MonthEventRow(vm, c, e) }
                }
            }
        }
    }

    if (pickG) {
        YearPicker(tr("gregorian_year"), Repo.MIN_YEAR, Repo.MAX_YEAR, vm.viewYear, onPick = { y ->
            vm.goToMonth(y, vm.viewMonth); pickG = false
        }, onDismiss = { pickG = false })
    }
    if (pickB) {
        val curB = data?.firstBengaliYear ?: (vm.viewYear - 593)
        YearPicker(tr("bengali_year"), Repo.MIN_YEAR - 593 + 1, Repo.MAX_YEAR - 593, curB, onPick = { by ->
            val e = BengaliCal.newYearDay(by, s.bengaliMode, s.ayanamsa)
            val ld = LocalDate.ofEpochDay(e)
            vm.goToMonth(ld.year, ld.monthValue)
            vm.selectedDay = e
            pickB = false
        }, onDismiss = { pickB = false })
    }
}

@Composable
private fun MonthGrid(vm: AppVm, data: MonthData?, failed: Boolean) {
    val lang = LocalLang.current
    GbpCard {
        Row(Modifier.fillMaxWidth()) {
            for (i in 0 until 7) {
                Text(
                    Names.weekdayShortByIndex(i, lang), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (i == 0) SundayRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).padding(bottom = 8.dp)
                )
            }
        }
        if (data == null) {
            Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                Text(if (failed) tr("calc_error") else tr("loading"), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@GbpCard
        }
        val lead = Names.weekdayIndex(data.cells.first().epochDay)
        val slots: List<DayCell?> = List(lead) { null } + data.cells
        val rows = (slots.size + 6) / 7
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                for (c in 0 until 7) {
                    val cell = slots.getOrNull(r * 7 + c)
                    Box(Modifier.weight(1f).padding(2.dp)) {
                        if (cell != null) {
                            DayCellView(cell, cell.epochDay == vm.selectedDay, cell.epochDay == vm.today, c == 0) { vm.selectedDay = cell.epochDay }
                        } else {
                            Spacer(Modifier.height(62.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCellView(c: DayCell, selected: Boolean, today: Boolean, sunday: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val border = if (today) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else BorderStroke(0.dp, Color.Transparent)
    Column(
        Modifier.fillMaxWidth().height(62.dp).clip(RoundedCornerShape(12.dp)).background(bg)
            .border(border, RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Text(
            num(c.gregorianDay), fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
            color = if (sunday) SundayRed else MaterialTheme.colorScheme.onSurface
        )
        Text(num(c.bengaliDay), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.height(8.dp).padding(top = 2.dp)) {
            val kinds = c.events.map { it.kind }.filter { it != Kind.PRADOSH }.distinct().take(3)
            for (k in kinds) Box(Modifier.size(6.dp).clip(CircleShape).background(kindColor(k)))
        }
    }
}

@Composable
private fun Legend() {
    GbpCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendItem(Kind.FESTIVAL)
            LegendItem(Kind.PURNIMA)
            LegendItem(Kind.AMAVASYA)
            LegendItem(Kind.EKADASHI)
        }
        Text(tr("legend_note"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun LegendItem(k: Kind) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(kindColor(k)))
        Spacer(Modifier.width(6.dp))
        Text(kindLabel(k), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SelectedDayCard(vm: AppVm, c: DayCell, nav: (Sub) -> Unit) {
    val lang = LocalLang.current
    val bd = BengaliCal.forDay(c.epochDay, vm.bengaliMode, vm.ayanamsa)
    GbpCard {
        Text(weekdayName(c.epochDay) + ", " + gDate(c.epochDay), style = MaterialTheme.typography.titleLarge)
        Text(bDate(bd), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            tr("tithi") + ": " + Names.tithiFull(c.tithiAtSunrise, lang) + "  (" + tr("at_sunrise") + ")",
            style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            tr("month_len_left", "len" to num(bd.monthLength), "left" to num(bd.daysLeft)),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        val shown = c.events.filter { it.kind != Kind.PRADOSH }
        if (shown.isNotEmpty()) Gap(8)
        for (e in shown) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(kindColor(e.kind)))
                Spacer(Modifier.width(8.dp))
                Text(Names.eventName(e, lang), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                if (e.kind == Kind.FESTIVAL) {
                    TextButton(onClick = { nav(Sub.Fest(e.key, e.epochDay)) }) { Text(tr("btn_details")) }
                }
            }
        }
        Gap(8)
        Button(onClick = { nav(Sub.Day(c.epochDay)) }, modifier = Modifier.fillMaxWidth()) { Text(tr("view_panchang")) }
    }
}

@Composable
private fun MonthEventRow(vm: AppVm, c: DayCell, e: YEvent) {
    val lang = LocalLang.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { vm.selectedDay = c.epochDay }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(kindColor(e.kind).copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) { Text(num(c.gregorianDay), style = MaterialTheme.typography.titleMedium, color = kindColor(e.kind)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(Names.eventName(e, lang), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(weekdayName(c.epochDay) + "  -  " + tithiLabel(e), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
