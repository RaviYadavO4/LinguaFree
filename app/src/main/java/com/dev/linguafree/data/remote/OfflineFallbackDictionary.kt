package com.dev.linguafree.data.remote

object OfflineFallbackDictionary {

    private val translations: Map<String, Map<String, String>> = mapOf(
        "Hello" to mapOf(
            "es" to "Hola", "hi" to "नमस्ते", "fr" to "Bonjour",
            "de" to "Hallo", "ja" to "こんにちは", "ko" to "안녕하세요",
            "mr" to "नमस्कार", "ta" to "வணக்கம்"
        ),
        "Good morning" to mapOf(
            "es" to "Buenos días", "hi" to "सुप्रभात", "fr" to "Bonjour",
            "de" to "Guten Morgen", "ja" to "おはようございます", "ko" to "좋은 아침입니다",
            "mr" to "शुभ सकाळ", "ta" to "காலை வணக்கம்"
        ),
        "Good night" to mapOf(
            "es" to "Buenas noches", "hi" to "शुभ रात्रि", "fr" to "Bonne nuit",
            "de" to "Gute Nacht", "ja" to "おやすみなさい", "ko" to "안녕히 주무세요",
            "mr" to "शुभ रात्री", "ta" to "இனிய இரவு"
        ),
        "Goodbye" to mapOf(
            "es" to "Adiós", "hi" to "अलविदा", "fr" to "Au revoir",
            "de" to "Auf Wiedersehen", "ja" to "さようなら", "ko" to "안녕히 가세요",
            "mr" to "निरोप घेतो", "ta" to "பிரியாவிடை"
        ),
        "Please" to mapOf(
            "es" to "Por favor", "hi" to "कृपया", "fr" to "S'il vous plaît",
            "de" to "Bitte", "ja" to "お願いします", "ko" to "제발",
            "mr" to "कृपया", "ta" to "தயவுசெய்து"
        ),
        "Thank you" to mapOf(
            "es" to "Muchas gracias", "hi" to "धन्यवाद", "fr" to "Merci beaucoup",
            "de" to "Vielen Dank", "ja" to "ありがとうございます", "ko" to "감사합니다",
            "mr" to "धन्यवाद", "ta" to "நன்றி"
        ),
        "You are welcome" to mapOf(
            "es" to "De nada", "hi" to "आपका स्वागत है", "fr" to "De rien",
            "de" to "Gern geschehen", "ja" to "どういたしまして", "ko" to "천만에요",
            "mr" to "तुमचे स्वागत आहे", "ta" to "நல்வரவு"
        ),
        "Excuse me" to mapOf(
            "es" to "Disculpe", "hi" to "माफ़ कीजिए", "fr" to "Excusez-moi",
            "de" to "Entschuldigung", "ja" to "すみません", "ko" to "실례합니다",
            "mr" to "माफ करा", "ta" to "மன்னிக்கவும்"
        ),
        "Water" to mapOf(
            "es" to "Agua", "hi" to "पानी", "fr" to "Eau",
            "de" to "Wasser", "ja" to "水", "ko" to "물",
            "mr" to "पाणी", "ta" to "தண்ணீர்"
        ),
        "Hot tea" to mapOf(
            "es" to "Té caliente", "hi" to "गर्म चाय", "fr" to "Thé chaud",
            "de" to "Heißer Tee", "ja" to "熱いお茶", "ko" to "뜨거운 차",
            "mr" to "गरम चहा", "ta" to "சூடான தேநீர்"
        )
    )

    fun getFallback(phrase: String, targetLangCode: String): String {
        return translations[phrase]?.get(targetLangCode) ?: phrase
    }
}
