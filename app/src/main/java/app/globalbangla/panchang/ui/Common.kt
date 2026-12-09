package app.globalbangla.panchang.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.globalbangla.panchang.engine.Astro
import app.globalbangla.panchang.engine.BengaliCal
import app.globalbangla.panchang.engine.Kind
import app.globalbangla.panchang.engine.Place
import app.globalbangla.panchang.engine.YEvent
import app.globalbangla.panchang.i18n.Names
import app.globalbangla.panchang.i18n.Strings
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

val LocalLang = compositionLocalOf { "en" }
val LocalBnDigits = compositionLocalOf { true }

@Composable
fun tr(key: String, vararg args: Pair<String, String>): String {
    var s = Strings.get(LocalLang.current, key)
    for ((k, v) in args) s = s.replace("{$k}", v)
    return s
}

@Composable
fun dg(s: String): String = Names.localizeDigits(s, LocalLang.current, LocalBnDigits.current)

@Composable
fun num(n: Int): String = dg(n.toString())

@Composable
fun gDate(e: Long): String {
    val d = LocalDate.ofEpochDay(e)
    return dg("${d.dayOfMonth} ${Names.gregorianMonth(d.monthValue, LocalLang.current)} ${d.year}")
}

@Composable
fun bDate(b: BengaliCal.BDate): String = dg("${b.day} ${Names.bengaliMonth(b.month, LocalLang.current)} ${b.year}")

@Composable
fun weekdayName(e: Long, short: Boolean = false): String = Names.weekday(e, LocalLang.current, short)

/** Local clock time (HH:mm) of a UT Julian day at [place]; "-" when the event does not occur. */
fun clock(jd: Double?, place: Place): String {
    if (jd == null) return "-"
    val e = place.epochDayOf(jd)
    val secs = ((jd - Astro.EPOCH_JD) * 86400.0 + place.offsetHours(e) * 3600.0).toLong()
    val t = LocalDateTime.ofEpochSecond(secs, 0, ZoneOffset.UTC)
    return "%02d:%02d".format(t.hour, t.minute)
}

fun dateClock(jd: Double, place: Place): String {
    val e = place.epochDayOf(jd)
    val d = LocalDate.ofEpochDay(e)
    return "%02d/%02d %s".format(d.dayOfMonth, d.monthValue, clock(jd, place))
}

@Composable
fun countdown(days: Long): String = when {
    days == 0L -> tr("today")
    days == 1L -> tr("tomorrow")
    days > 1L -> tr("in_days", "n" to num(days.toInt()))
    days == -1L -> tr("yesterday")
    else -> tr("days_ago", "n" to num((-days).toInt()))
}

@Composable
fun tithiLabel(e: YEvent): String {
    val lang = LocalLang.current
    return if (e.lunarMonth >= 0 && e.tithi > 0) {
        Names.lunarMonth(e.lunarMonth, lang) + " " + Names.tithiFull(e.tithi, lang)
    } else tr("solar_date")
}

@Composable
fun kindLabel(k: Kind): String = when (k) {
    Kind.FESTIVAL -> tr("legend_festival")
    Kind.AMAVASYA -> tr("legend_amavasya")
    Kind.PURNIMA -> tr("legend_purnima")
    Kind.EKADASHI -> tr("legend_ekadashi")
    Kind.PRADOSH -> tr("legend_pradosh")
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 8.dp)
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun GbpCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val m = modifier.fillMaxWidth()
    if (onClick != null) {
        Card(onClick = onClick, modifier = m, shape = RoundedCornerShape(16.dp), colors = colors, border = border) {
            Column(Modifier.padding(16.dp)) { content() }
        }
    } else {
        Card(modifier = m, shape = RoundedCornerShape(16.dp), colors = colors, border = border) {
            Column(Modifier.padding(16.dp)) { content() }
        }
    }
}

@Composable
fun KV(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.42f))
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(0.58f))
    }
}

@Composable
fun SettingRow(title: String, subtitle: String? = null, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun Gap(h: Int = 12) { Spacer(Modifier.height(h.dp)) }
