package app.globalbangla.panchang.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.globalbangla.panchang.AppVm
import app.globalbangla.panchang.data.Repo
import app.globalbangla.panchang.engine.BengaliCal
import app.globalbangla.panchang.engine.Groups
import app.globalbangla.panchang.engine.Places
import app.globalbangla.panchang.i18n.Languages
import app.globalbangla.panchang.i18n.Names
import app.globalbangla.panchang.system.DeviceCalendar
import app.globalbangla.panchang.system.openAppSettings
import app.globalbangla.panchang.system.rememberCalendarPermission
import app.globalbangla.panchang.system.rememberNotificationPermission
import java.time.LocalDate

@Composable
private fun RadioRow(selected: Boolean, title: String, subtitle: String? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onClick)
        Column(Modifier.padding(start = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SettingsScreen(vm: AppVm, nav: (Sub) -> Unit) {
    val ctx = LocalContext.current
    val perm = rememberCalendarPermission()
    val lang = LocalLang.current
    val place = Places.byKey(vm.placeKey)
    val langObj = Languages.find(vm.lang)

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(tr("nav_settings"), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary) }
        item {
            GbpCard {
                Text(tr("set_language"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                SettingRow(tr("set_language"), (langObj?.native ?: vm.lang) + " (" + (langObj?.english ?: "") + ")") { nav(Sub.Language) }
                HorizontalDivider()
                SettingRow(tr("set_convert_en"), tr("set_convert_en_sub")) { vm.chooseLang("en") }
            }
        }
        item {
            GbpCard {
                Text(tr("set_cal_perm"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Gap(6)
                KV(tr("perm_read"), if (perm.read) tr("perm_granted") else tr("perm_denied"))
                KV(tr("perm_write"), if (perm.write) tr("perm_granted") else tr("perm_denied"))
                KV(tr("perm_status"), if (perm.granted) tr("perm_status_ok") else if (perm.blocked) tr("perm_status_blocked") else tr("perm_status_none"))
                Text(tr("perm_independent"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
                if (!perm.granted && !perm.blocked) {
                    Button(onClick = perm.request, modifier = Modifier.fillMaxWidth()) { Text(tr("perm_request")) }
                    Gap(8)
                }
                OutlinedButton(onClick = { openAppSettings(ctx) }, modifier = Modifier.fillMaxWidth()) { Text(tr("perm_open_settings")) }
                Gap(8)
                OutlinedButton(onClick = { nav(Sub.DevCal) }, modifier = Modifier.fillMaxWidth()) { Text(tr("dc_title")) }
            }
        }
        item {
            GbpCard {
                SettingRow(tr("set_bengali"), if (vm.bengaliMode == 0) tr("mode_wb") else tr("mode_bd")) { nav(Sub.BengaliSet) }
                HorizontalDivider()
                SettingRow(tr("set_method"), if (vm.ayanamsa == 0) tr("ayan_lahiri") else tr("ayan_fb")) { nav(Sub.Method) }
                HorizontalDivider()
                SettingRow(tr("set_location"), if (lang == "bn") place.nameBn else place.name) { nav(Sub.Loc) }
                HorizontalDivider()
                SettingRow(tr("set_notifications"), if (vm.notifGroups.isEmpty()) tr("off") else tr("on")) { nav(Sub.Notifs) }
            }
        }
        item {
            GbpCard {
                Text(tr("set_theme"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                RadioRow(vm.themeMode == 1, tr("theme_light")) { vm.updateTheme(1) }
                RadioRow(vm.themeMode == 2, tr("theme_dark")) { vm.updateTheme(2) }
                RadioRow(vm.themeMode == 0, tr("theme_system")) { vm.updateTheme(0) }
            }
        }
        item {
            GbpCard {
                SettingRow(tr("set_about"), tr("version_line", "v" to "1.0.0")) { nav(Sub.About) }
                HorizontalDivider()
                SettingRow(tr("set_privacy"), tr("set_privacy_sub")) { nav(Sub.Privacy) }
            }
        }
    }
}

@Composable
fun DeviceCalendarScreen(vm: AppVm, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val perm = rememberCalendarPermission()
    SubScaffold(tr("dc_title"), onBack) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GbpCard {
                Text(tr("perm_why_title"), style = MaterialTheme.typography.titleMedium)
                Text(tr("perm_why_msg"), modifier = Modifier.padding(top = 6.dp))
                Text(tr("perm_independent"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            }
            if (!perm.granted) {
                GbpCard {
                    if (perm.blocked) Text(tr("perm_blocked_msg"), modifier = Modifier.padding(bottom = 8.dp))
                    else if (perm.read != perm.write || (!perm.read && !perm.write)) Text(tr("perm_denied_msg"), modifier = Modifier.padding(bottom = 8.dp))
                    Button(onClick = perm.request, modifier = Modifier.fillMaxWidth()) {
                        Text(tr(if (perm.blocked) "perm_open_settings" else "perm_request"))
                    }
                }
            } else {
                val cals = remember(perm.granted) { DeviceCalendar.listCalendars(ctx) }
                GbpCard {
                    Text(tr("dc_choose"), style = MaterialTheme.typography.titleMedium)
                    if (cals.isEmpty()) Text(tr("dc_no_calendars"), modifier = Modifier.padding(top = 6.dp))
                    for (c in cals) {
                        Column(Modifier.padding(vertical = 6.dp)) {
                            Text(c.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text(c.account + "  -  " + (if (c.writable) tr("dc_writable") else tr("dc_readonly")), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Text(tr("dc_hint"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun NotificationScreen(vm: AppVm, onBack: () -> Unit) {
    val np = rememberNotificationPermission()
    val groups = listOf(
        Groups.AMAVASYA to "legend_amavasya", Groups.PURNIMA to "legend_purnima", Groups.EKADASHI to "legend_ekadashi",
        Groups.KALI to "notif_group_kali", Groups.DURGA to "notif_group_durga", Groups.OTHER to "notif_group_other"
    )
    SubScaffold(tr("set_notifications"), onBack) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!np.granted) {
                GbpCard {
                    Text(tr(if (np.blocked) "notif_perm_blocked" else "notif_perm_msg"))
                    Button(onClick = np.request, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text(tr(if (np.blocked) "perm_open_settings" else "perm_request"))
                    }
                }
            }
            GbpCard {
                Text(tr("notif_remind_for"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                for ((g, k) in groups) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(tr(k), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Switch(checked = g in vm.notifGroups, onCheckedChange = { on ->
                            vm.updateNotifGroup(g, on)
                            if (on && !np.granted && !np.blocked) np.request()
                        })
                    }
                }
            }
            GbpCard {
                Text(tr("notif_timing"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                RadioRow(vm.notifOffset == 0, tr("timing_same_day")) { vm.updateNotifOffset(0) }
                RadioRow(vm.notifOffset == 1, tr("timing_1d")) { vm.updateNotifOffset(1) }
                RadioRow(vm.notifOffset == 2, tr("timing_2d")) { vm.updateNotifOffset(2) }
                RadioRow(vm.notifOffset == 7, tr("timing_1w")) { vm.updateNotifOffset(7) }
            }
            GbpCard {
                Text(tr("notif_time"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                for (h in listOf(6, 7, 8, 9, 12, 18, 20)) {
                    RadioRow(vm.notifHour == h, dg("%02d:00".format(h))) { vm.updateNotifHour(h) }
                }
            }
            Text(tr("notif_note"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun MethodScreen(vm: AppVm, onBack: () -> Unit) {
    SubScaffold(tr("set_method"), onBack) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GbpCard {
                Text(tr("ayanamsa"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                RadioRow(vm.ayanamsa == 0, tr("ayan_lahiri"), tr("ayan_lahiri_sub")) { vm.updateAyanamsa(0) }
                RadioRow(vm.ayanamsa == 1, tr("ayan_fb"), tr("ayan_fb_sub")) { vm.updateAyanamsa(1) }
            }
            GbpCard {
                Text(tr("calc_info_title"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(tr("calc_info_text"), modifier = Modifier.padding(top = 6.dp))
            }
            GbpCard {
                Text(tr("accuracy_title"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(tr("accuracy_text", "from" to dg(Repo.VALIDATED_FROM.toString()), "to" to dg(Repo.VALIDATED_TO.toString()), "min" to dg(Repo.MIN_YEAR.toString()), "max" to dg(Repo.MAX_YEAR.toString())), modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

@Composable
fun LocationScreen(vm: AppVm, onBack: () -> Unit) {
    val lang = LocalLang.current
    SubScaffold(tr("set_location"), onBack) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(tr("loc_note"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            GbpCard {
                for (p in Places.all) {
                    RadioRow(vm.placeKey == p.key, if (lang == "bn") p.nameBn else p.name, dg("%.2f, %.2f  -  %s".format(p.lat, p.lon, p.tzId))) { vm.updatePlace(p.key) }
                }
            }
        }
    }
}

@Composable
fun BengaliSettingsScreen(vm: AppVm, onBack: () -> Unit) {
    val lang = LocalLang.current
    val s = vm.settings
    val today = LocalDate.ofEpochDay(vm.today)
    val bd = BengaliCal.forDay(vm.today, s.bengaliMode, s.ayanamsa)
    val starts = remember(s, bd.year) { BengaliCal.starts(bd.year + 593, s.bengaliMode, s.ayanamsa) }
    SubScaffold(tr("set_bengali"), onBack) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GbpCard {
                Text(tr("bengali_mode"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                RadioRow(vm.bengaliMode == 0, tr("mode_wb"), tr("mode_wb_desc")) { vm.updateBengaliMode(0) }
                RadioRow(vm.bengaliMode == 1, tr("mode_bd"), tr("mode_bd_desc")) { vm.updateBengaliMode(1) }
            }
            GbpCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("set_digits"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Switch(checked = vm.bnDigits, onCheckedChange = { vm.updateBnDigits(it) })
                }
                Text(tr("set_digits_sub"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            GbpCard {
                Text(tr("year_table", "y" to dg(bd.year.toString())), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Gap(6)
                for (k in 0 until 12) {
                    val len = (starts[k + 1] - starts[k]).toInt()
                    val d = LocalDate.ofEpochDay(starts[k])
                    KV(Names.bengaliMonth(k, lang), dg("$len ${tr("days")}  -  ${d.dayOfMonth} ${Names.gregorianMonth(d.monthValue, lang)} ${d.year}"))
                }
            }
            Text(tr("bengali_rules_note"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun InfoScreen(title: String, bodyKey: String, onBack: () -> Unit) {
    SubScaffold(title, onBack) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp)) {
            GbpCard { Text(tr(bodyKey), style = MaterialTheme.typography.bodyLarge) }
        }
    }
}
