package app.globalbangla.panchang.i18n

/**
 * UI strings. Only languages listed in [translated] have a full table; all others use English and the UI says so.
 * (The translations were prepared by the app author and have not been reviewed by native-speaking editors.)
 */
object Strings {
    val translated: Set<String> = setOf("en", "bn", "hi", "es", "ar")

    fun isTranslated(code: String): Boolean = code in translated
    fun effective(code: String): String = if (code in translated) code else "en"

    private val tables: Map<String, Map<String, String>> by lazy {
        mapOf("en" to STRINGS_EN, "bn" to STRINGS_BN, "hi" to STRINGS_HI, "es" to STRINGS_ES, "ar" to STRINGS_AR)
    }

    fun get(lang: String, key: String): String =
        tables[lang]?.get(key) ?: STRINGS_EN[key] ?: key
}
