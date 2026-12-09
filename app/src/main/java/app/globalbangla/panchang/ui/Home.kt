package app.globalbangla.panchang.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.globalbangla.panchang.AppVm
import app.globalbangla.panchang.data.Repo
import app.globalbangla.panchang.data.Upcoming
import app.globalbangla.panchang.engine.BengaliCal
import app.globalbangla.panchang.engine.DayPanchang
import app.globalbangla.panchang.engine.Places
import app.globalbangla.panchang.engine.YEvent
import app.globalbangla.panchang.i18n.Names
import java.time.LocalDate

@Composable
fun HomeScreen(vm: AppVm, nav: (Sub) -> Unit, onOpenCalendar: () -> Unit) {
    val s = vm.settings
    val lang = LocalLang.current
    val place = Places.byKey(vm.placeKey)
    var day by remember { mutableStateOf<DayPanchang?>(null) }
    var up by remember { mutableStateOf<Upcoming?>(null) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(s) {
        failed = false
        try {
            day = vm.repo.dayPanchang(vm.today, s)
            up = vm.repo.upcoming(vm.today, s)
        } catch (e: Exception) {
            failed = true
        }
    }
    val bd = remember(s) { BengaliCal.forDay(vm.today, s.bengaliMode, s.ayanamsa) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer).padding(20.dp)
            ) {
                Column {
                    Text(tr("app_name"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(weekdayName(vm.today), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(top = 8.dp))
                    Text(bDate(bd), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(gDate(vm.today), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(
                        tr("month_len_left", "len" to num(bd.monthLength), "left" to num(bd.daysLeft)),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    val d = day
                    if (d != null) {
                        Text(
                            Names.tithiFull(d.tithi, lang) + "  -  " + tr("until") + " " + dateClock(d.tithiEnd, place),
                            style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { nav(Sub.Day(vm.today)) }, modifier = Modifier.weight(1f)) { Text(tr("view_panchang")) }
                OutlinedButton(onClick = onOpenCalendar, modifier = Modifier.weight(1f)) { Text(tr("nav_calendar")) }
            }
        }
        if (failed) {
            item { GbpCard { Text(tr("calc_error")) } }
        }
        val u = up
        if (u != null) {
            item { SectionTitle(tr("next_tithis")) }
            item { CountdownCard(vm, tr("next_amavasya"), u.amavasya, nav) }
            item { CountdownCard(vm, tr("next_purnima"), u.purnima, nav) }
            item { CountdownCard(vm, tr("next_ekadashi"), u.ekadashi, nav) }
            item { SectionTitle(tr("upcoming_festivals")) }
            for (f in u.festivals) {
                item { FestivalRow(vm, f, nav) }
            }
        }
        item {
            val y = LocalDate.ofEpochDay(vm.today).year
            val note = if (y < Repo.VALIDATED_FROM || y > Repo.VALIDATED_TO) tr("outside_validated") else tr("method_footer", "loc" to (if (lang == "bn") place.nameBn else place.name))
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
fun CountdownCard(vm: AppVm, label: String, e: YEvent?, nav: (Sub) -> Unit) {
    GbpCard(onClick = if (e != null) ({ nav(Sub.Day(e.epochDay)) }) else null) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (e == null) {
            Text("-", style = MaterialTheme.typography.titleMedium)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(weekdayName(e.epochDay) + ", " + gDate(e.epochDay), style = MaterialTheme.typography.titleMedium)
                    Text(tithiLabel(e), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(countdown(e.epochDay - vm.today), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun FestivalRow(vm: AppVm, e: YEvent, nav: (Sub) -> Unit) {
    val lang = LocalLang.current
    val bd = BengaliCal.forDay(e.epochDay, vm.bengaliMode, vm.ayanamsa)
    GbpCard(onClick = { nav(Sub.Fest(e.key, e.epochDay)) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(Names.eventName(e, lang), style = MaterialTheme.typography.titleMedium)
                Text(weekdayName(e.epochDay) + ", " + gDate(e.epochDay), style = MaterialTheme.typography.bodyMedium)
                Text(bDate(bd) + "  -  " + tithiLabel(e), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(countdown(e.epochDay - vm.today), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}
