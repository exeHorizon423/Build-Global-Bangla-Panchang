package app.globalbangla.panchang.data

import android.content.Context
import android.content.SharedPreferences
import app.globalbangla.panchang.engine.Groups

/** Local-only settings storage (SharedPreferences). Nothing is ever sent off the device. */
class Prefs(ctx: Context) {
    private val sp: SharedPreferences = ctx.applicationContext.getSharedPreferences("gbp_prefs", Context.MODE_PRIVATE)

    var lang: String
        get() = sp.getString("lang", "") ?: ""
        set(v) = sp.edit().putString("lang", v).apply()

    /** 0 = follow system, 1 = light, 2 = dark */
    var themeMode: Int
        get() = sp.getInt("theme", 1)
        set(v) = sp.edit().putInt("theme", v).apply()

    /** 0 = West Bengal, 1 = Bangladesh */
    var bengaliMode: Int
        get() = sp.getInt("bmode", 0)
        set(v) = sp.edit().putInt("bmode", v).apply()

    /** 0 = Lahiri, 1 = Fagan-Bradley */
    var ayanamsa: Int
        get() = sp.getInt("ayan", 0)
        set(v) = sp.edit().putInt("ayan", v).apply()

    var placeKey: String
        get() = sp.getString("place", "kolkata") ?: "kolkata"
        set(v) = sp.edit().putString("place", v).apply()

    var bnDigits: Boolean
        get() = sp.getBoolean("bndigits", true)
        set(v) = sp.edit().putBoolean("bndigits", v).apply()

    var notifGroups: Set<String>
        get() = (sp.getStringSet("ngroups", emptySet()) ?: emptySet()).toSet()
        set(v) = sp.edit().putStringSet("ngroups", v.toSet()).apply()

    /** Days before the event: 0, 1, 2 or 7 */
    var notifOffset: Int
        get() = sp.getInt("noffset", 1)
        set(v) = sp.edit().putInt("noffset", v).apply()

    var notifHour: Int
        get() = sp.getInt("nhour", 8)
        set(v) = sp.edit().putInt("nhour", v).apply()

    /** true once the runtime calendar permission dialog has been shown at least once */
    var calAsked: Boolean
        get() = sp.getBoolean("calasked", false)
        set(v) = sp.edit().putBoolean("calasked", v).apply()

    var notifAsked: Boolean
        get() = sp.getBoolean("notifasked", false)
        set(v) = sp.edit().putBoolean("notifasked", v).apply()

    val allGroups: List<String> get() = Groups.all
}
