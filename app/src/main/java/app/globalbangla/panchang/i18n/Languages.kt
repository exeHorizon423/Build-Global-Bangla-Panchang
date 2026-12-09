package app.globalbangla.panchang.i18n

class Lang(val code: String, val english: String, val native: String, val rtl: Boolean = false)

/**
 * Language catalogue: ISO 639-1 languages plus a few ISO 639-3 languages of the Bengal / South Asia region.
 * Interface translations exist only for [Strings.translated]; every other language falls back to English
 * and the app says so explicitly.
 */
object Languages {
    val all: List<Lang> = listOf(
        Lang("aa", "Afar", "Afaraf"), Lang("ab", "Abkhazian", "Аҧсуа бызшәа"), Lang("af", "Afrikaans", "Afrikaans"),
        Lang("am", "Amharic", "አማርኛ"), Lang("ar", "Arabic", "العربية", true), Lang("as", "Assamese", "অসমীয়া"),
        Lang("ay", "Aymara", "Aymar aru"), Lang("az", "Azerbaijani", "Azərbaycan dili"), Lang("ba", "Bashkir", "Башҡорт теле"),
        Lang("be", "Belarusian", "Беларуская"), Lang("bg", "Bulgarian", "Български"), Lang("bi", "Bislama", "Bislama"),
        Lang("bm", "Bambara", "Bamanankan"), Lang("bn", "Bengali", "বাংলা"), Lang("bo", "Tibetan", "བོད་ཡིག"),
        Lang("br", "Breton", "Brezhoneg"), Lang("brx", "Bodo", "बड़ो"), Lang("bs", "Bosnian", "Bosanski"),
        Lang("bho", "Bhojpuri", "भोजपुरी"), Lang("ca", "Catalan", "Català"), Lang("ce", "Chechen", "Нохчийн мотт"),
        Lang("ch", "Chamorro", "Chamoru"), Lang("ckb", "Central Kurdish", "کوردیی ناوەندی", true), Lang("co", "Corsican", "Corsu"),
        Lang("cs", "Czech", "Čeština"), Lang("cy", "Welsh", "Cymraeg"), Lang("da", "Danish", "Dansk"),
        Lang("de", "German", "Deutsch"), Lang("doi", "Dogri", "डोगरी"), Lang("dv", "Divehi", "ދިވެހި", true),
        Lang("dz", "Dzongkha", "རྫོང་ཁ"), Lang("ee", "Ewe", "Eʋegbe"), Lang("el", "Greek", "Ελληνικά"),
        Lang("en", "English", "English"), Lang("eo", "Esperanto", "Esperanto"), Lang("es", "Spanish", "Español"),
        Lang("et", "Estonian", "Eesti"), Lang("eu", "Basque", "Euskara"), Lang("fa", "Persian", "فارسی", true),
        Lang("ff", "Fula", "Fulfulde"), Lang("fi", "Finnish", "Suomi"), Lang("fil", "Filipino", "Filipino"),
        Lang("fj", "Fijian", "Vosa Vakaviti"), Lang("fo", "Faroese", "Føroyskt"), Lang("fr", "French", "Français"),
        Lang("fy", "Western Frisian", "Frysk"), Lang("ga", "Irish", "Gaeilge"), Lang("gd", "Scottish Gaelic", "Gàidhlig"),
        Lang("gl", "Galician", "Galego"), Lang("gn", "Guarani", "Avañe'ẽ"), Lang("gu", "Gujarati", "ગુજરાતી"),
        Lang("gv", "Manx", "Gaelg"), Lang("ha", "Hausa", "Hausa"), Lang("haw", "Hawaiian", "ʻŌlelo Hawaiʻi"),
        Lang("he", "Hebrew", "עברית", true), Lang("hi", "Hindi", "हिन्दी"), Lang("hr", "Croatian", "Hrvatski"),
        Lang("ht", "Haitian Creole", "Kreyòl ayisyen"), Lang("hu", "Hungarian", "Magyar"), Lang("hy", "Armenian", "Հայերեն"),
        Lang("id", "Indonesian", "Bahasa Indonesia"), Lang("ig", "Igbo", "Igbo"), Lang("is", "Icelandic", "Íslenska"),
        Lang("it", "Italian", "Italiano"), Lang("iu", "Inuktitut", "ᐃᓄᒃᑎᑐᑦ"), Lang("ja", "Japanese", "日本語"),
        Lang("jv", "Javanese", "Basa Jawa"), Lang("ka", "Georgian", "ქართული"), Lang("kk", "Kazakh", "Қазақ тілі"),
        Lang("kl", "Kalaallisut", "Kalaallisut"), Lang("km", "Khmer", "ខ្មែរ"), Lang("kn", "Kannada", "ಕನ್ನಡ"),
        Lang("ko", "Korean", "한국어"), Lang("kok", "Konkani", "कोंकणी"), Lang("ks", "Kashmiri", "کٲشُر", true),
        Lang("ku", "Kurdish", "Kurdî"), Lang("ky", "Kyrgyz", "Кыргызча"), Lang("la", "Latin", "Latina"),
        Lang("lb", "Luxembourgish", "Lëtzebuergesch"), Lang("lg", "Ganda", "Luganda"), Lang("ln", "Lingala", "Lingála"),
        Lang("lo", "Lao", "ລາວ"), Lang("lt", "Lithuanian", "Lietuvių"), Lang("lv", "Latvian", "Latviešu"),
        Lang("mai", "Maithili", "मैथिली"), Lang("mg", "Malagasy", "Malagasy"), Lang("mi", "Māori", "Te Reo Māori"),
        Lang("mk", "Macedonian", "Македонски"), Lang("ml", "Malayalam", "മലയാളം"), Lang("mn", "Mongolian", "Монгол"),
        Lang("mni", "Meitei (Manipuri)", "ꯃꯦꯇꯦꯏꯂꯣꯟ"), Lang("mr", "Marathi", "मराठी"), Lang("ms", "Malay", "Bahasa Melayu"),
        Lang("mt", "Maltese", "Malti"), Lang("my", "Burmese", "မြန်မာဘာသာ"), Lang("ne", "Nepali", "नेपाली"),
        Lang("nl", "Dutch", "Nederlands"), Lang("no", "Norwegian", "Norsk"), Lang("ny", "Chichewa", "Chichewa"),
        Lang("oc", "Occitan", "Occitan"), Lang("om", "Oromo", "Afaan Oromoo"), Lang("or", "Odia", "ଓଡ଼ିଆ"),
        Lang("pa", "Punjabi", "ਪੰਜਾਬੀ"), Lang("pl", "Polish", "Polski"), Lang("ps", "Pashto", "پښتو", true),
        Lang("pt", "Portuguese", "Português"), Lang("qu", "Quechua", "Runasimi"), Lang("rm", "Romansh", "Rumantsch"),
        Lang("rn", "Kirundi", "Ikirundi"), Lang("ro", "Romanian", "Română"), Lang("ru", "Russian", "Русский"),
        Lang("rw", "Kinyarwanda", "Ikinyarwanda"), Lang("sa", "Sanskrit", "संस्कृतम्"), Lang("sat", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ"),
        Lang("sd", "Sindhi", "سنڌي", true), Lang("si", "Sinhala", "සිංහල"), Lang("sk", "Slovak", "Slovenčina"),
        Lang("sl", "Slovenian", "Slovenščina"), Lang("sm", "Samoan", "Gagana Samoa"), Lang("sn", "Shona", "chiShona"),
        Lang("so", "Somali", "Soomaali"), Lang("sq", "Albanian", "Shqip"), Lang("sr", "Serbian", "Српски"),
        Lang("st", "Southern Sotho", "Sesotho"), Lang("su", "Sundanese", "Basa Sunda"), Lang("sv", "Swedish", "Svenska"),
        Lang("sw", "Swahili", "Kiswahili"), Lang("syl", "Sylheti", "ꠍꠤꠟꠐꠤ"), Lang("ta", "Tamil", "தமிழ்"),
        Lang("te", "Telugu", "తెలుగు"), Lang("tg", "Tajik", "Тоҷикӣ"), Lang("th", "Thai", "ไทย"),
        Lang("ti", "Tigrinya", "ትግርኛ"), Lang("tk", "Turkmen", "Türkmen"), Lang("tl", "Tagalog", "Tagalog"),
        Lang("tn", "Tswana", "Setswana"), Lang("to", "Tongan", "Lea faka-Tonga"), Lang("tr", "Turkish", "Türkçe"),
        Lang("ts", "Tsonga", "Xitsonga"), Lang("tt", "Tatar", "Татар теле"), Lang("ug", "Uyghur", "ئۇيغۇرچە", true),
        Lang("uk", "Ukrainian", "Українська"), Lang("ur", "Urdu", "اردو", true), Lang("uz", "Uzbek", "Oʻzbekcha"),
        Lang("ve", "Venda", "Tshivenḓa"), Lang("vi", "Vietnamese", "Tiếng Việt"), Lang("wo", "Wolof", "Wolof"),
        Lang("xh", "Xhosa", "isiXhosa"), Lang("yi", "Yiddish", "ייִדיש", true), Lang("yo", "Yoruba", "Yorùbá"),
        Lang("yue", "Cantonese", "粵語"), Lang("zh", "Chinese", "中文"), Lang("zu", "Zulu", "isiZulu")
    )

    /** Shown first in the list; the rest are alphabetical by English name. */
    private val featured = listOf("bn", "en", "hi", "ja", "ru", "ar", "zh", "es", "fr", "de", "pt", "ko", "ur", "ne", "ta", "te", "mr", "gu", "pa")

    val ordered: List<Lang> by lazy {
        val top = featured.mapNotNull { c -> all.firstOrNull { it.code == c } }
        top + all.filter { it.code !in featured }.sortedBy { it.english }
    }

    fun find(code: String): Lang? = all.firstOrNull { it.code == code }
    fun isRtl(code: String): Boolean = find(code)?.rtl ?: false

    fun search(q: String): List<Lang> {
        val s = q.trim().lowercase()
        if (s.isEmpty()) return ordered
        return ordered.filter {
            it.code.lowercase() == s || it.english.lowercase().contains(s) || it.native.lowercase().contains(s)
        }
    }
}
