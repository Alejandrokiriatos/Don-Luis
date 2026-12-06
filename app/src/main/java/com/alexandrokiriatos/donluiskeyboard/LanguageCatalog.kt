package com.alexandrokiriatos.donluiskeyboard

data class LanguageOption(val tag: String, val label: String, val flag: String)

object LanguageCatalog {
    val options = listOf(
        LanguageOption("es", "Español", "🇪🇸"),
        LanguageOption("en", "Inglés", "🇬🇧"),
        LanguageOption("pt", "Portugués", "🇵🇹"),
        LanguageOption("fr", "Francés", "🇫🇷"),
        LanguageOption("de", "Alemán", "🇩🇪"),
        LanguageOption("it", "Italiano", "🇮🇹"),
        LanguageOption("ru", "Ruso", "🇷🇺"),
        LanguageOption("ja", "Japonés", "🇯🇵"),
        LanguageOption("ko", "Coreano", "🇰🇷"),
        LanguageOption("zh", "Chino", "🇨🇳"),
        LanguageOption("ar", "Árabe", "🇸🇦"),
        LanguageOption("hi", "Hindi", "🇮🇳"),
        LanguageOption("nl", "Neerlandés", "🇳🇱"),
        LanguageOption("pl", "Polaco", "🇵🇱"),
        LanguageOption("tr", "Turco", "🇹🇷"),
        LanguageOption("uk", "Ucraniano", "🇺🇦"),
        LanguageOption("vi", "Vietnamita", "🇻🇳"),
        LanguageOption("th", "Tailandés", "🇹🇭"),
        LanguageOption("sv", "Sueco", "🇸🇪"),
        LanguageOption("el", "Griego", "🇬🇷")
    )
    fun byTag(tag: String): LanguageOption = options.firstOrNull { it.tag == tag } ?: options.first()
    fun supportedTag(tag: String): String? =
        com.google.mlkit.nl.translate.TranslateLanguage.fromLanguageTag(tag)
}
