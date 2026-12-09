package app.globalbangla.panchang.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.globalbangla.panchang.AppVm
import app.globalbangla.panchang.data.Repo
import app.globalbangla.panchang.engine.BengaliCal
import app.globalbangla.panchang.engine.DayPanchang
import app.globalbangla.panchang.engine.Places
import app.globalbangla.panchang.engine.YEvent
import app.globalbangla.panchang.i18n.Names
import app.globalbangla.panchang.system.DeviceCalendar
import app.globalbangla.panchang.system.rememberCalendarPermission
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

@Composable
fun DayDetailScreen(vm: AppVm, startDay: Long, onBack: () -> Unit, nav: (Sub) -> Unit) {
    val lang = LocalLang.current
    val s = vm.settings
    val place = Places.byKey(vm.placeKey)
    val ctx = LocalContext.current
    var day by remember { mutableLongStateOf(startDay) }
    var p by remember { mutableStateOf<DayPanchang?>(null) }
    var events by remember { mutableStateOf<List<YEvent>>(emptyList()) }
    var failed by remember { mutableStateOf(false) }
    val perm = rememberCalendarPermission()

    LaunchedEffect(day, s) {
        failed = false
        p = null
        try {
            p = vm.repo.dayPanchang(day, s)
            events = vm.repo.dayEvents(day, s)
        } catch (e: Exception) {
            failed = true
        }
    }
    val minDay = LocalDate.of(Repo.MIN_YEAR, 1, 1).toEpochDay()
    val maxDay = LocalDate.of(Repo.MAX_YEAR, 12, 31).toEpochDay()
    val bd = BengaliCal.forDay(day, s.bengaliMode, s.ayanamsa)
    val placeName = if (lang == "bn") place.nameBn else place.name

    SubScaffold(tr("panchang_title"), onBack) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { day -= 1 }, enabled = day > minDay, modifier = Modifier.weight(1f)) { Text(tr("prev_day")) }
                OutlinedButton(onClick = { day += 1 }, enabled = day < maxDay, modifier = Modifier.weight(1f)) { Text(tr("next_day")) }
            }
            GbpCard {
                Text(weekdayName(day), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(gDate(day), style = MaterialTheme.typography.titleLarge)
                Text(bDate(bd), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Gap(6)
                KV(tr("month_length"), num(bd.monthLength) + " " + tr("days"))
                KV(tr("days_left"), num(bd.daysLeft) + " " + tr("days"))
                KV(tr("bengali_mode"), if (s.bengaliMode == 0) tr("mode_wb") else tr("mode_bd"))
            }
            if (day < LocalDate.of(Repo.VALIDATED_FROM, 1, 1).toEpochDay() || day > LocalDate.of(Repo.VALIDATED_TO, 12, 31).toEpochDay()) {
                GbpCard { Text(tr("outside_validated")) }
            }
            if (events.isNotEmpty()) {
                GbpCard {
                    Text(tr("events_today"), style = MaterialTheme.typography.titleMedium)
                    for (e in events) {
                        Text(Names.eventName(e, lang) + "  -  " + kindLabel(e.kind), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 6.dp), fontWeight = FontWeight.Medium)
                    }
                    for (e in events.filter { it.kind == app.globalbangla.panchang.engine.Kind.FESTIVAL }) {
                        OutlinedButton(onClick = { nav(Sub.Fest(e.key, e.epochDay)) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(Names.eventName(e, lang)) }
                    }
                }
            }
            val d = p
            if (d == null) {
                GbpCard { Text(if (failed) tr("calc_error") else tr("loading")) }
            } else {
                GbpCard {
                    Text(tr("panchang_at_sunrise"), style = MaterialTheme.typography.titleMedium)
                    Gap(4)
                    KV(tr("tithi"), Names.tithiFull(d.tithi, lang))
                    KV(tr("tithi_ends"), dateClock(d.tithiEnd, place))
                    KV(tr("nakshatra"), Names.nakshatra(d.nakshatra, lang))
                    KV(tr("nakshatra_ends"), dateClock(d.nakshatraEnd, place))
                    KV(tr("yoga"), Names.yoga(d.yoga))
                    KV(tr("yoga_ends"), dateClock(d.yogaEnd, place))
                    KV(tr("karana"), Names.karana(d.karana))
                    KV(tr("karana_ends"), dateClock(d.karanaEnd, place))
                    KV(tr("sun_sign"), Names.rashi(d.sunRashi))
                    KV(tr("moon_sign"), Names.rashi(d.moonRashi))
                }
                GbpCard {
                    Text(tr("sun_moon_times") + " - " + placeName, style = MaterialTheme.typography.titleMedium)
                    Gap(4)
                    KV(tr("sunrise"), clock(d.sunrise, place))
                    KV(tr("sunset"), clock(d.sunset, place))
                    KV(tr("moonrise"), if (d.moonrise == null) tr("none_today") else clock(d.moonrise, place))
                    KV(tr("moonset"), if (d.moonset == null) tr("none_today") else clock(d.moonset, place))
                    Text(tr("times_local"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                }
            }
            GbpCard {
                Text(tr("device_events"), style = MaterialTheme.typography.titleMedium)
                if (!perm.read) {
                    Text(tr(if (perm.blocked) "perm_blocked_msg" else "perm_why_msg"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 8.dp))
                    Button(onClick = perm.request, modifier = Modifier.fillMaxWidth()) { Text(tr(if (perm.blocked) "perm_open_settings" else "perm_request")) }
                } else {
                    val list = remember(day, perm.read) { DeviceCalendar.eventsOnDay(ctx, day) }
                    if (list.isEmpty()) Text(tr("dc_no_events"), modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    for (ev in list) {
                        val t = if (ev.allDay) tr("all_day") else LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(ev.begin), ZoneId.systemDefault()).toLocalTime().toString().take(5)
                        Text("$t  -  ${ev.title}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
            Text(tr("method_short"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
