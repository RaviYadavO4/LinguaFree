package com.dev.linguafree.domain.model

data class Language(
    val code: String,      // e.g., "hi", "ja", "es", "fr", "en"
    val name: String,      // e.g., "Hindi", "Japanese", "Spanish"
    val region: String,    // "Indian", "Asian", "European", "US"
    val flagEmoji: String  // e.g., "🇮🇳", "🇯🇵", "🇪🇸"
)

object SupportedLanguages {
    val allLanguages = listOf(
        Language("en", "English (US)", "US", "🇺🇸"),
        Language("hi", "Hindi", "Indian", "🇮🇳"),
        Language("mr", "Marathi", "Indian", "🇮🇳"),
        Language("ta", "Tamil", "Indian", "🇮🇳"),
        Language("ja", "Japanese", "Asian", "🇯🇵"),
        Language("ko", "Korean", "Asian", "🇰🇷"),
        Language("es", "Spanish", "European", "🇪🇸"),
        Language("fr", "French", "European", "🇫🇷"),
        Language("de", "German", "European", "🇩🇪")
    )
}
