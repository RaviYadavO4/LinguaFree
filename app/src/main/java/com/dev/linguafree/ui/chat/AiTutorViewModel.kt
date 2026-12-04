package com.dev.linguafree.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.linguafree.core.AudioHelper
import com.dev.linguafree.data.local.UserPreferencesManager
import com.dev.linguafree.data.remote.OfflineFallbackDictionary
import com.dev.linguafree.data.remote.TranslationApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(
    val id: Int,
    val isBot: Boolean,
    val targetText: String,
    val englishHint: String
)

data class AiTutorUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val quickSuggestions: List<String> = listOf("Hello!", "I want hot tea", "How much is this?", "Thank you"),
    val isTyping: Boolean = false,
    val langCode: String = "es"
)

@HiltViewModel
class AiTutorViewModel @Inject constructor(
    private val api: TranslationApiService,
    private val prefsManager: UserPreferencesManager,
    private val audioHelper: AudioHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiTutorUiState())
    val uiState: StateFlow<AiTutorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = prefsManager.userProgressFlow.first()
            val code = prefs.selectedLangCode
            _uiState.update { it.copy(langCode = code) }
            sendBotGreeting(code)
        }
    }

    private suspend fun translateSafe(text: String, targetLang: String): String {
        val langPair = if (targetLang == "en") "hi|en" else "en|$targetLang"
        return try {
            val res = api.translate(text, langPair)
            val apiText = res.responseData?.translatedText
            if (!apiText.isNullOrBlank() && !apiText.equals(text, ignoreCase = true)) {
                apiText
            } else {
                OfflineFallbackDictionary.getFallback(text, targetLang)
            }
        } catch (e: Exception) {
            OfflineFallbackDictionary.getFallback(text, targetLang)
        }
    }

    private fun sendBotGreeting(langCode: String) {
        viewModelScope.launch {
            val engGreeting = "Hello! Welcome to the cafe. What would you like?"
            val translated = translateSafe(engGreeting, langCode)
            val botMsg = ChatMessage(1, isBot = true, targetText = translated, englishHint = engGreeting)
            _uiState.update { it.copy(messages = listOf(botMsg)) }
            audioHelper.speak(translated, langCode)
        }
    }

    fun onInputChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun sendMessage(rawEnglishOrTarget: String = _uiState.value.inputText) {
        val text = rawEnglishOrTarget.trim()
        if (text.isEmpty()) return

        val langCode = _uiState.value.langCode
        _uiState.update { it.copy(inputText = "", isTyping = true) }

        viewModelScope.launch {
            val userTranslated = translateSafe(text, langCode)
            val userMsg = ChatMessage(
                id = _uiState.value.messages.size + 1,
                isBot = false,
                targetText = userTranslated,
                englishHint = text
            )
            _uiState.update { it.copy(messages = it.messages + userMsg) }

            val botEngReply = generateRoleplayReply(text)
            val botTranslated = translateSafe(botEngReply, langCode)
            val botMsg = ChatMessage(
                id = _uiState.value.messages.size + 1,
                isBot = true,
                targetText = botTranslated,
                englishHint = botEngReply
            )

            _uiState.update {
                it.copy(messages = it.messages + botMsg, isTyping = false)
            }
            audioHelper.speak(botTranslated, langCode)
        }
    }

    private fun generateRoleplayReply(userInput: String): String {
        val lower = userInput.lowercase()
        return when {
            lower.contains("hello") || lower.contains("hi") -> "Good morning! How are you today?"
            lower.contains("tea") || lower.contains("coffee") || lower.contains("water") -> "Sure! Coming right up. Anything else?"
            lower.contains("much") || lower.contains("price") || lower.contains("bill") -> "It is 5 dollars. Thank you!"
            lower.contains("thank") -> "You are welcome! Have a great day!"
            else -> "That sounds great! Tell me more."
        }
    }

    fun speakMessage(text: String) {
        audioHelper.speak(text, _uiState.value.langCode)
    }
}
