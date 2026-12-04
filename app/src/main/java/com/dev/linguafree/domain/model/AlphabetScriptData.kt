package com.dev.linguafree.domain.model

data class ScriptCharacter(
    val symbol: String,
    val romanization: String
)

object AlphabetScriptData {

    fun getCharactersForLanguage(langCode: String): Pair<String, List<ScriptCharacter>> {
        return when (langCode) {
            "hi", "mr" -> "Devanagari Varnamala (अ - ज्ञ)" to listOf(
                ScriptCharacter("अ", "a"), ScriptCharacter("आ", "aa"), ScriptCharacter("इ", "i"),
                ScriptCharacter("ई", "ee"), ScriptCharacter("उ", "u"), ScriptCharacter("ऊ", "oo"),
                ScriptCharacter("ऋ", "ri"), ScriptCharacter("ए", "e"), ScriptCharacter("ऐ", "ai"),
                ScriptCharacter("ओ", "o"), ScriptCharacter("औ", "au"), ScriptCharacter("अं", "ang"),
                ScriptCharacter("अः", "aha"),
                ScriptCharacter("क", "ka"), ScriptCharacter("ख", "kha"), ScriptCharacter("ग", "ga"),

                ScriptCharacter("घ", "gha"), ScriptCharacter("ङ", "nga"),
                ScriptCharacter("च", "cha"), ScriptCharacter("छ", "chha"), ScriptCharacter("ज", "ja"),
                ScriptCharacter("झ", "jha"), ScriptCharacter("ञ", "nya"),
                ScriptCharacter("ट", "ta"), ScriptCharacter("ठ", "tha"), ScriptCharacter("ड", "da"),
                ScriptCharacter("ढ", "dha"), ScriptCharacter("ण", "na"),
                ScriptCharacter("त", "ta"), ScriptCharacter("थ", "tha"), ScriptCharacter("द", "da"),
                ScriptCharacter("ध", "dha"), ScriptCharacter("न", "na"),
                ScriptCharacter("प", "pa"), ScriptCharacter("फ", "pha"), ScriptCharacter("ब", "ba"),
                ScriptCharacter("भ", "bha"), ScriptCharacter("म", "ma"),
                ScriptCharacter("य", "ya"), ScriptCharacter("र", "ra"), ScriptCharacter("ल", "la"),
                ScriptCharacter("व", "va"), ScriptCharacter("श", "sha"), ScriptCharacter("ष", "shha"),
                ScriptCharacter("स", "sa"), ScriptCharacter("ह", "ha"),
                ScriptCharacter("क्ष", "ksha"), ScriptCharacter("त्र", "tra"), ScriptCharacter("ज्ञ", "gya")
            )
            "ja" -> "Japanese Hiragana (Full)" to listOf(
                ScriptCharacter("あ", "a"), ScriptCharacter("い", "i"), ScriptCharacter("う", "u"),
                ScriptCharacter("え", "e"), ScriptCharacter("お", "o"),
                ScriptCharacter("か", "ka"), ScriptCharacter("き", "ki"), ScriptCharacter("く", "ku"),
                ScriptCharacter("け", "ke"), ScriptCharacter("こ", "ko"),
                ScriptCharacter("さ", "sa"), ScriptCharacter("し", "shi"), ScriptCharacter("す", "su"),
                ScriptCharacter("せ", "se"), ScriptCharacter("そ", "so"),
                ScriptCharacter("た", "ta"), ScriptCharacter("ち", "chi"), ScriptCharacter("つ", "tsu"),
                ScriptCharacter("て", "te"), ScriptCharacter("と", "to"),
                ScriptCharacter("な", "na"), ScriptCharacter("に", "ni"), ScriptCharacter("ぬ", "nu"),
                ScriptCharacter("ね", "ne"), ScriptCharacter("の", "no"),
                ScriptCharacter("は", "ha"), ScriptCharacter("ひ", "hi"), ScriptCharacter("ふ", "fu"),
                ScriptCharacter("へ", "he"), ScriptCharacter("ほ", "ho"),
                ScriptCharacter("ま", "ma"), ScriptCharacter("み", "mi"), ScriptCharacter("む", "mu"),
                ScriptCharacter("め", "me"), ScriptCharacter("も", "mo"),
                ScriptCharacter("や", "ya"), ScriptCharacter("ゆ", "yu"), ScriptCharacter("よ", "yo"),
                ScriptCharacter("ら", "ra"), ScriptCharacter("り", "ri"), ScriptCharacter("る", "ru"),
                ScriptCharacter("れ", "re"), ScriptCharacter("ろ", "ro"),
                ScriptCharacter("わ", "wa"), ScriptCharacter("を", "wo"), ScriptCharacter("ん", "n")
            )
            "ko" -> "Korean Hangul (Full)" to listOf(
                ScriptCharacter("가", "ga"), ScriptCharacter("나", "na"), ScriptCharacter("다", "da"),
                ScriptCharacter("라", "ra"), ScriptCharacter("마", "ma"), ScriptCharacter("바", "ba"),
                ScriptCharacter("사", "sa"), ScriptCharacter("아", "a"), ScriptCharacter("자", "ja"),
                ScriptCharacter("차", "cha"), ScriptCharacter("카", "ka"), ScriptCharacter("타", "ta"),
                ScriptCharacter("파", "pa"), ScriptCharacter("하", "ha"),
                ScriptCharacter("고", "go"), ScriptCharacter("노", "no"), ScriptCharacter("도", "do"),
                ScriptCharacter("로", "ro"), ScriptCharacter("모", "mo"), ScriptCharacter("보", "bo"),
                ScriptCharacter("소", "so"), ScriptCharacter("오", "o"), ScriptCharacter("조", "jo")
            )
            "ta" -> "Tamil Script (உயிர் & மெய்)" to listOf(
                ScriptCharacter("அ", "a"), ScriptCharacter("ஆ", "aa"), ScriptCharacter("இ", "i"),
                ScriptCharacter("ஈ", "ee"), ScriptCharacter("உ", "u"), ScriptCharacter("ஊ", "oo"),
                ScriptCharacter("எ", "e"), ScriptCharacter("ஏ", "ae"), ScriptCharacter("ஐ", "ai"),
                ScriptCharacter("ஒ", "o"), ScriptCharacter("ஓ", "oo"), ScriptCharacter("ஔ", "au"),
                ScriptCharacter("க", "ka"), ScriptCharacter("ங", "nga"), ScriptCharacter("ச", "cha"),
                ScriptCharacter("ஞ", "nya"), ScriptCharacter("ட", "ta"), ScriptCharacter("ண", "na"),
                ScriptCharacter("த", "tha"), ScriptCharacter("ந", "na"), ScriptCharacter("ப", "pa"),
                ScriptCharacter("ம", "ma"), ScriptCharacter("ய", "ya"), ScriptCharacter("ர", "ra"),
                ScriptCharacter("ல", "la"), ScriptCharacter("வ", "va")
            )
            else -> "Alphabet & Accents (A - Z)" to listOf(
                ScriptCharacter("A", "ay"), ScriptCharacter("B", "bee"), ScriptCharacter("C", "see"),
                ScriptCharacter("D", "dee"), ScriptCharacter("E", "ee"), ScriptCharacter("F", "ef"),
                ScriptCharacter("G", "jee"), ScriptCharacter("H", "aych"), ScriptCharacter("I", "eye"),
                ScriptCharacter("J", "jay"), ScriptCharacter("K", "kay"), ScriptCharacter("L", "el"),
                ScriptCharacter("M", "em"), ScriptCharacter("N", "en"), ScriptCharacter("Ñ", "enyeh"),
                ScriptCharacter("O", "oh"), ScriptCharacter("P", "pee"), ScriptCharacter("Q", "kyoo"),
                ScriptCharacter("R", "ar"), ScriptCharacter("S", "ess"), ScriptCharacter("T", "tee"),
                ScriptCharacter("U", "yoo"), ScriptCharacter("V", "vee"), ScriptCharacter("W", "double-u"),
                ScriptCharacter("X", "eks"), ScriptCharacter("Y", "why"), ScriptCharacter("Z", "zed")
            )
        }
    }
}
