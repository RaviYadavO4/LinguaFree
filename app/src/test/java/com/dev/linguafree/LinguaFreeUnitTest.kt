package com.dev.linguafree

import com.dev.linguafree.data.remote.CurriculumData
import com.dev.linguafree.data.remote.OfflineFallbackDictionary
import com.dev.linguafree.domain.model.AlphabetScriptData
import com.dev.linguafree.domain.model.SupportedLanguages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LinguaFreeUnitTest {

    @Test
    fun verifyAll20ChaptersExist() {
        assertEquals(20, CurriculumData.allChapters.size)
        assertTrue(CurriculumData.allChapters[1]?.contains("Hello") == true)
        assertTrue(CurriculumData.allChapters[20]?.contains("Help me") == true)
    }

    @Test
    fun verifyOfflineDictionaryTranslations() {
        assertEquals("Hola", OfflineFallbackDictionary.getFallback("Hello", "es"))
        assertEquals("नमस्ते", OfflineFallbackDictionary.getFallback("Hello", "hi"))
        assertEquals("こんにちは", OfflineFallbackDictionary.getFallback("Hello", "ja"))
        assertEquals("Bonjour", OfflineFallbackDictionary.getFallback("Hello", "fr"))
    }

    @Test
    fun verifyHindiFullVarnamalaLoaded() {
        val (title, chars) = AlphabetScriptData.getCharactersForLanguage("hi")
        assertTrue(title.contains("Devanagari"))
        assertEquals("अ", chars.first().symbol)
        assertEquals("ज्ञ", chars.last().symbol)
    }

    @Test
    fun verifySupportedLanguagesCoverage() {
        val codes = SupportedLanguages.allLanguages.map { it.code }
        assertTrue(codes.contains("hi"))
        assertTrue(codes.contains("es"))
        assertTrue(codes.contains("ja"))
        assertTrue(codes.contains("en"))
    }
}
