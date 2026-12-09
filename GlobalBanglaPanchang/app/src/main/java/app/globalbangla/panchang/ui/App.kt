package app.globalbangla.panchang.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.globalbangla.panchang.AppVm
import app.globalbangla.panchang.i18n.Lang
import app.globalbangla.panchang.i18n.Languages
import app.globalbangla.panchang.i18n.Strings

sealed class Sub {
    data class Day(val e: Long) : Sub()
    data class Fest(val key: String, val e: Long) : Sub()
    object DevCal : Sub()
    object Notifs : Sub()
    object Method : Sub()
    object Loc : Sub()
    object BengaliSet : Sub()
    object About : Sub()
    object Privacy : Sub()
    object Language : Sub()
}

@Composable
fun GbpApp(vm: AppVm) {
    val lang = vm.uiLang
    val rtl = Languages.isRtl(lang)
    GbpTheme(vm.themeMode) {
        CompositionLocalProvider(
            LocalLang provides lang,
            LocalBnDigits provides vm.bnDigits,
            LocalLayoutDirection provides (if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr)
        ) {
            if (vm.lang.isEmpty()) LanguageScreen(vm, first = true, onBack = {}) else Root(vm)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubScaffold(title: String, onBack: () -> Unit, content: @Composable (PaddingValues) -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("btn_back")) }
                }
            )
        },
        content = content
    )
}

@Composable
fun Root(vm: AppVm) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val stack = remember { mutableStateListOf<Sub>() }
    BackHandler(enabled = stack.isNotEmpty()) { stack.removeAt(stack.lastIndex) }
    val nav: (Sub) -> Unit = { stack.add(it) }
    val back: () -> Unit = { if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex) }

    if (stack.isNotEmpty()) {
        when (val s = stack.last()) {
            is Sub.Day -> DayDetailScreen(vm, s.e, back, nav)
            is Sub.Fest -> FestivalDetailScreen(vm, s.key, s.e, back)
            Sub.DevCal -> DeviceCalendarScreen(vm, back)
            Sub.Notifs -> NotificationScreen(vm, back)
            Sub.Method -> MethodScreen(vm, back)
            Sub.Loc -> LocationScreen(vm, back)
            Sub.BengaliSet -> BengaliSettingsScreen(vm, back)
            Sub.About -> InfoScreen(tr("set_about"), "about_text", back)
            Sub.Privacy -> InfoScreen(tr("set_privacy"), "privacy_text", back)
            Sub.Language -> LanguageScreen(vm, first = false, onBack = back)
        }
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text(tr("nav_home")) })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.DateRange, null) }, label = { Text(tr("nav_calendar")) })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.Star, null) }, label = { Text(tr("nav_festivals")) })
                NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text(tr("nav_settings")) })
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize().statusBarsPadding()) {
            when (tab) {
                0 -> HomeScreen(vm, nav, onOpenCalendar = { tab = 1 })
                1 -> CalendarScreen(vm, nav)
                2 -> FestivalsScreen(vm, nav)
                else -> SettingsScreen(vm, nav)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageScreen(vm: AppVm, first: Boolean, onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<Lang?>(null) }
    val list = Languages.search(query)
    if (!first) BackHandler { onBack() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (!first) TopAppBar(
                title = { Text(tr("set_language"), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("btn_back")) } }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).statusBarsPadding().padding(horizontal = 16.dp)) {
            if (first) {
                Text(tr("lang_title"), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 24.dp))
                Text(tr("lang_sub"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp, bottom = 12.dp))
            }
            OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                label = { Text(tr("lang_search")) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            if (list.isEmpty()) {
                Text(tr("lang_none"), modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LazyColumn(contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.code }) { l ->
                    val translated = Strings.isTranslated(l.code)
                    GbpCard(onClick = { pending = l }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(l.native, style = MaterialTheme.typography.titleMedium)
                                Text(l.english + "  (" + l.code + ")", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                if (translated) tr("lang_translated") else tr("lang_fallback"),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (translated) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    val p = pending
    if (p != null) {
        // First launch shows the dialog in English exactly as specified; later it uses the current UI language.
        val L = if (first) "en" else vm.uiLang
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(Strings.get(L, "dlg_cal_lang_title")) },
            text = {
                Column {
                    Text(Strings.get(L, "dlg_cal_lang_msg"))
                    if (!Strings.isTranslated(p.code)) {
                        Text(
                            Strings.get(L, "dlg_fallback_note").replace("{lang}", p.english),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.chooseLang(p.code); pending = null; if (!first) onBack() }) {
                    Text(Strings.get(L, "dlg_ok"), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.chooseLang("en"); pending = null; if (!first) onBack() }) {
                    Text(Strings.get(L, "dlg_to_english"))
                }
            }
        )
    }
}
