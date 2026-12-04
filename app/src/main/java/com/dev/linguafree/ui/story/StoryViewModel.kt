package com.dev.linguafree.ui.story

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.linguafree.core.AudioHelper
import com.dev.linguafree.core.SoundEffectHelper
import com.dev.linguafree.data.local.UserPreferencesManager
import com.dev.linguafree.data.remote.OfflineFallbackDictionary
import com.dev.linguafree.data.remote.TranslationApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StoryLine(
    val speakerName: String,
    val speakerEmoji: String,
    val targetText: String,
    val englishHint: String
)

data class StoryUiState(
    val isLoading: Boolean = true,
    val storyTitle: String = "At the Cafe ☕",
    val allLines: List<StoryLine> = emptyList(),
    val visibleCount: Int = 1,
    val quizQuestion: String = "What did Alex order?",
    val quizOptions: List<String> = listOf("Hot tea", "Cold water", "Bread"),
    val correctOption: String = "Hot tea",
    val selectedOption: String? = null,
    val isQuizAnswered: Boolean = false,
    val isStoryComplete: Boolean = false,
    val langCode: String = "es"
)

@HiltViewModel
class StoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val api: TranslationApiService,
    private val prefsManager: UserPreferencesManager,
    private val audioHelper: AudioHelper,
    private val soundHelper: SoundEffectHelper
) : ViewModel() {

    private val lessonId: Int = savedStateHandle["lessonId"] ?: 3
    private val _uiState = MutableStateFlow(StoryUiState())
    val uiState: StateFlow<StoryUiState> = _uiState.asStateFlow()

    init {
        loadStory()
    }

    private fun loadStory() {
        viewModelScope.launch {
            val prefs = prefsManager.userProgressFlow.first()
            val targetLang = prefs.selectedLangCode
            val langPair = if (targetLang == "en") "hi|en" else "en|$targetLang"

            val rawDialogues = listOf(
                Triple("Duo", "🦉", "Good morning"),
                Triple("Zari", "🦊", "Hello"),
                Triple("Duo", "🦉", "Hot tea"),
                Triple("Zari", "🦊", "Please"),
                Triple("Duo", "🦉", "Thank you")
            )

            val translatedLines = rawDialogues.map { (name, emoji, engText) ->
                val translated = try {
                    val res = api.translate(engText, langPair)
                    val apiText = res.responseData?.translatedText
                    if (!apiText.isNullOrBlank() && !apiText.equals(engText, ignoreCase = true)) {
                        apiText
                    } else {
                        OfflineFallbackDictionary.getFallback(engText, targetLang)
                    }
                } catch (e: Exception) {
                    OfflineFallbackDictionary.getFallback(engText, targetLang)
                }
                StoryLine(name, emoji, translated, engText)
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    allLines = translatedLines,
                    langCode = targetLang
                )
            }
            translatedLines.firstOrNull()?.let { audioHelper.speak(it.targetText, targetLang) }
        }
    }

    fun speakLine(text: String) {
        audioHelper.speak(text, _uiState.value.langCode)
    }

    fun revealNextLine() {
        val state = _uiState.value
        if (state.visibleCount < state.allLines.size) {
            val nextIdx = state.visibleCount
            val nextLine = state.allLines[nextIdx]
            audioHelper.speak(nextLine.targetText, state.langCode)
            _uiState.update { it.copy(visibleCount = nextIdx + 1) }
        }
    }

    fun answerQuiz(option: String) {
        val state = _uiState.value
        if (state.isQuizAnswered) return
        val isCorrect = option == state.correctOption
        if (isCorrect) soundHelper.playSuccess() else soundHelper.playError()
        _uiState.update { it.copy(selectedOption = option, isQuizAnswered = true) }
    }

    fun finishStory() {
        viewModelScope.launch {
            prefsManager.completeLesson(lessonId = lessonId, earnedXp = 20)
            _uiState.update { it.copy(isStoryComplete = true) }
        }
    }
}
