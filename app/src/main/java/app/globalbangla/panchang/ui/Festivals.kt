package app.globalbangla.panchang.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.globalbangla.panchang.AppVm
import app.globalbangla.panchang.data.Repo
import app.globalbangla.panchang.engine.BengaliCal
import app.globalbangla.panchang.engine.FestivalDb
import app.globalbangla.panchang.engine.Kind
import app.globalbangla.panchang.engine.Places
import app.globalbangla.panchang.engine.YEvent
import app.globalbangla.panchang.i18n.Names
import app.globalbangla.panchang.system.DeviceCalendar
import app.globalbangla.panchang.system.rememberCalendarPermission
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FestivalsScreen(vm: AppVm, nav: (Sub) -> Unit) {
    val s = vm.settings
    var year by remember { mutableIntStateOf(LocalDate.ofEpochDay(vm.today).year) }
    var filter by remember { mutableIntStateOf(0) } // 0 festivals, 1 amavasya, 2 purnima, 3 ekadashi
    var events by remember { mutableStateOf<List<YEvent>>(emptyList()) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(year, s) {
        failed = false
        try { events = vm.repo.yearEvents(year, s) } catch (e: Exception) { failed = true; events = emptyList() }
    }
    val kind = when (filter) { 1 -> Kind.AMAVASYA; 2 -> Kind.PURNIMA; 3 -> Kind.EKADASHI; else -> Kind.FESTIVAL }
    val shown = events.filter { it.kind == kind }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(tr("fest_title"), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { year -= 1 }, enabled = year > Repo.MIN_YEAR) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("prev_year")) }
                Text(dg(year.toString()), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                IconButton(onClick = { year += 1 }, enabled = year < Repo.MAX_YEAR) { Icon(Icons.AutoMirrored.Filled.ArrowForward, tr("next_year")) }
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filter == 0, onClick = { filter = 0 }, label = { Text(tr("legend_festival")) })
                FilterChip(selected = filter == 1, onClick = { filter = 1 }, label = { Text(tr("legend_amavasya")) })
                FilterChip(selected = filter == 2, onClick = { filter = 2 }, label = { Text(tr("legend_purnima")) })
                FilterChip(selected = filter == 3, onClick = { filter = 3 }, label = { Text(tr("legend_ekadashi")) })
            }
        }
        if (year < Repo.VALIDATED_FROM || year > Repo.VALIDATED_TO) {
            item { GbpCard { Text(tr("outside_validated")) } }
        }
        if (failed) item { GbpCard { Text(tr("calc_error")) } }
        if (shown.isEmpty() && !failed) item { Text(tr("loading"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        for (e in shown) {
            item { FestivalRow(vm, e, nav) }
        }
    }
}

@Composable
fun FestivalDetailScreen(vm: AppVm, key: String, day: Long, onBack: () -> Unit) {
    val lang = LocalLang.current
    val s = vm.settings
    val place = Places.byKey(vm.placeKey)
    val def = FestivalDb.get(key)
    var ev by remember { mutableStateOf<YEvent?>(null) }
    LaunchedEffect(key, day, s) {
        ev = try { vm.repo.dayEvents(day, s).firstOrNull { it.key == key } } catch (e: Exception) { null }
    }
    val bd = BengaliCal.forDay(day, s.bengaliMode, s.ayanamsa)
    val name = Names.festivalName(key, lang)

    SubScaffold(name, onBack) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GbpCard {
                Text(name, style = MaterialTheme.typography.titleLarge)
                Text(countdown(day - vm.today), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Gap(8)
                KV(tr("fest_date"), weekdayName(day) + ", " + gDate(day))
                KV(tr("bengali_date"), bDate(bd))
                val e = ev
                if (e != null && e.lunarMonth >= 0) {
                    KV(tr("fest_month"), Names.lunarMonth(e.lunarMonth, lang))
                    KV(tr("fest_tithi"), Names.tithiFull(e.tithi, lang))
                    KV(tr("tithi_from"), dateClock(e.startJd, place))
                    KV(tr("tithi_to"), dateClock(e.endJd, place))
                } else {
                    KV(tr("fest_month"), Names.bengaliMonth(bd.month, lang))
                    KV(tr("fest_tithi"), tr("solar_date"))
                }
            }
            if (def != null) {
                GbpCard {
                    Text(tr("fest_desc"), style = MaterialTheme.typography.titleMedium)
                    Text(def.descEn, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 6.dp))
                    if (lang != "en") Text(tr("desc_english_note"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                }
                GbpCard {
                    Text(tr("fest_calc"), style = MaterialTheme.typography.titleMedium)
                    val ref = if (def.isSolar) tr("calc_ref_solar", "mode" to (if (vm.bengaliMode == 0) tr("mode_wb") else tr("mode_bd")))
                    else tr(
                        "calc_ref_lunar",
                        "month" to Names.lunarMonth(def.lunarMonth, lang),
                        "tithi" to Names.tithiFull(def.tithi, lang),
                        "rule" to tr("rule_" + def.rule.name),
                        "loc" to (if (lang == "bn") place.nameBn else place.name)
                    )
                    Text(ref, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 6.dp))
                }
            }
            AddToDeviceCalendar(name, def?.descEn ?: "", day)
        }
    }
}

@Composable
fun AddToDeviceCalendar(title: String, description: String, epochDay: Long) {
    val ctx = LocalContext.current
    val perm = rememberCalendarPermission()
    var selected by remember { mutableStateOf<Long?>(null) }
    var result by remember { mutableIntStateOf(2) }
    GbpCard {
        Text(tr("add_to_device"), style = MaterialTheme.typography.titleMedium)
        if (!perm.granted) {
            Text(tr(if (perm.blocked) "perm_blocked_msg" else "perm_why_msg"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 8.dp))
            Button(onClick = perm.request, modifier = Modifier.fillMaxWidth()) {
                Text(tr(if (perm.blocked) "perm_open_settings" else "perm_request"))
            }
        } else {
            val cals = remember(perm.granted) { DeviceCalendar.listCalendars(ctx).filter { it.writable } }
            if (cals.isEmpty()) {
                Text(tr("dc_no_calendars"), modifier = Modifier.padding(vertical = 8.dp))
            } else {
                val sel = selected ?: cals.first().id
                for (c in cals) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        RadioButton(selected = sel == c.id, onClick = { selected = c.id })
                        Column { Text(c.name); Text(c.account, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
                Button(onClick = { result = DeviceCalendar.addAllDayEvent(ctx, sel, title, description, epochDay) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(tr("add_to_device"))
                }
                when (result) {
                    1 -> Text(tr("dc_added"), color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 8.dp))
                    0 -> Text(tr("dc_exists"), modifier = Modifier.padding(top = 8.dp))
                    -1 -> Text(tr("dc_failed"), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}
