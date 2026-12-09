package app.globalbangla.panchang

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import app.globalbangla.panchang.data.CalcSettings
import app.globalbangla.panchang.data.Prefs
import app.globalbangla.panchang.data.Repo
import app.globalbangla.panchang.i18n.Strings
import app.globalbangla.panchang.system.Notifier
import java.time.LocalDate

class AppVm(app: Application) : AndroidViewModel(app) {
    val prefs = Prefs(app)
    val repo = Repo(app)

    var lang by mutableStateOf(prefs.lang)
        private set
    var themeMode by mutableIntStateOf(prefs.themeMode)
        private set
    var bengaliMode by mutableIntStateOf(prefs.bengaliMode)
        private set
    var ayanamsa by mutableIntStateOf(prefs.ayanamsa)
        private set
    var placeKey by mutableStateOf(prefs.placeKey)
        private set
    var bnDigits by mutableStateOf(prefs.bnDigits)
        private set
    var notifGroups by mutableStateOf(prefs.notifGroups)
        private set
    var notifOffset by mutableIntStateOf(prefs.notifOffset)
        private set
    var notifHour by mutableIntStateOf(prefs.notifHour)
        private set

    val today: Long = LocalDate.now().toEpochDay()
    var viewYear by mutableIntStateOf(LocalDate.ofEpochDay(today).year)
    var viewMonth by mutableIntStateOf(LocalDate.ofEpochDay(today).monthValue)
    var selectedDay by mutableLongStateOf(today)

    val uiLang: String get() = Strings.effective(lang)
    val settings: CalcSettings get() = CalcSettings(placeKey, ayanamsa, bengaliMode)

    fun chooseLang(code: String) { lang = code; prefs.lang = code; Notifier.ensureChannel(getApplication<Application>()) }
    fun updateTheme(v: Int) { themeMode = v; prefs.themeMode = v }
    fun updateBengaliMode(v: Int) { bengaliMode = v; prefs.bengaliMode = v }
    fun updateAyanamsa(v: Int) { ayanamsa = v; prefs.ayanamsa = v }
    fun updatePlace(v: String) { placeKey = v; prefs.placeKey = v }
    fun updateBnDigits(v: Boolean) { bnDigits = v; prefs.bnDigits = v }

    fun updateNotifGroup(g: String, on: Boolean) {
        notifGroups = if (on) notifGroups + g else notifGroups - g
        prefs.notifGroups = notifGroups
        Notifier.ensureChannel(getApplication<Application>())
        Notifier.schedule(getApplication<Application>(), replace = true)
    }
    fun updateNotifOffset(v: Int) { notifOffset = v; prefs.notifOffset = v }
    fun updateNotifHour(v: Int) { notifHour = v; prefs.notifHour = v; Notifier.schedule(getApplication<Application>(), replace = true) }

    fun goToMonth(year: Int, month: Int) {
        viewYear = year.coerceIn(Repo.MIN_YEAR, Repo.MAX_YEAR)
        viewMonth = month
    }

    init {
        if (prefs.notifGroups.isNotEmpty()) Notifier.schedule(app, replace = false)
    }
}
