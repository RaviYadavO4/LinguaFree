package com.dev.linguafree.ui.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.linguafree.core.AudioHelper
import com.dev.linguafree.core.SoundEffectHelper
import com.dev.linguafree.core.SpeechHelper
import com.dev.linguafree.data.local.UserPreferencesManager
import com.dev.linguafree.data.repository.LessonRepository
import com.dev.linguafree.domain.model.QuestionType
import com.dev.linguafree.domain.model.QuizQuestion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LessonUiState(
    val isLoading: Boolean = true,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val selectedWords: List<String> = emptyList(),
    val isAnswerChecked: Boolean = false,
    val isCorrect: Boolean = false,
    val isLessonComplete: Boolean = false,
    val hearts: Int = 5,
    val comboCount: Int = 0,
    val correctAnswersCount: Int = 0,
    val elapsedTimeFormatted: String = "0:45",
    val earnedXp: Int = 15
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)

    val progress: Float
        get() = if (questions.isEmpty()) 0f else (currentIndex.toFloat() / questions.size)

    val accuracyPercent: Int
        get() = if (questions.isEmpty()) 100 else ((correctAnswersCount * 100) / questions.size).coerceIn(0, 100)
}

@HiltViewModel
class LessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LessonRepository,
    private val prefsManager: UserPreferencesManager,
    private val audioHelper: AudioHelper,
    private val soundHelper: SoundEffectHelper,
    private val speechHelper: SpeechHelper
) : ViewModel() {

    private val lessonId: Int = savedStateHandle["lessonId"] ?: 1
    private val _uiState = MutableStateFlow(LessonUiState())
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    val isListening: StateFlow<Boolean> = speechHelper.isListening
    val spokenText: StateFlow<String> = speechHelper.spokenText

    private var lessonStartTimeMillis: Long = System.currentTimeMillis()

    init {
        loadLesson()
    }

    private fun loadLesson() {
        viewModelScope.launch {
            val userPrefs = prefsManager.userProgressFlow.first()
            _uiState.update { it.copy(isLoading = true, hearts = userPrefs.hearts) }
            val questions = repository.getQuestionsForLesson(lessonId, userPrefs.selectedLangCode)
            lessonStartTimeMillis = System.currentTimeMillis()
            _uiState.update { it.copy(isLoading = false, questions = questions) }
        }
    }

    fun speakAnswer() {
        val q = _uiState.value.currentQuestion ?: return
        audioHelper.speak(q.correctAnswer, q.targetLangCode)
    }

    fun startSpeakingPractice() {
        val q = _uiState.value.currentQuestion ?: return
        speechHelper.startListening(q.targetLangCode)
    }

    fun selectMcqOption(option: String) {
        val state = _uiState.value
        if (state.isAnswerChecked) return
        val langCode = state.currentQuestion?.targetLangCode ?: "es"

        audioHelper.speak(option, langCode)
        _uiState.update { it.copy(selectedOption = option) }
    }
    fun toggleWordChip(word: String) {

        val state = _uiState.value
        if (state.isAnswerChecked) return
        val langCode = state.currentQuestion?.targetLangCode ?: "es"

        val current = state.selectedWords.toMutableList()
        if (current.contains(word)) {
            current.remove(word)
        } else {
            current.add(word)
            audioHelper.speak(word, langCode)
        }
        _uiState.update { it.copy(selectedWords = current) }
    }

    fun checkAnswer() {
        val state = _uiState.value
        val q = state.currentQuestion ?: return

        val userAnswer = when (q.type) {
            QuestionType.SPEAKING -> spokenText.value
            else -> state.selectedOption ?: state.selectedWords.joinToString(" ")
        }

        val cleanUser = userAnswer.replace(Regex("[^\\p{L}\\p{Nd}\\s]"), "").trim()
        val cleanCorrect = q.correctAnswer.replace(Regex("[^\\p{L}\\p{Nd}\\s]"), "").trim()
        val correct = cleanUser.equals(cleanCorrect, ignoreCase = true)

        viewModelScope.launch {
            if (correct) {
                soundHelper.playSuccess()
                audioHelper.speak(q.correctAnswer, q.targetLangCode)
            } else {
                soundHelper.playError()
                prefsManager.loseHeart()
                _uiState.update { it.copy(hearts = (state.hearts - 1).coerceAtLeast(0)) }
            }
        }

        _uiState.update {
            it.copy(
                isAnswerChecked = true,
                isCorrect = correct,
                comboCount = if (correct) it.comboCount + 1 else 0,
                correctAnswersCount = if (correct) it.correctAnswersCount + 1 else it.correctAnswersCount
            )
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        speechHelper.stopListening()

        if (state.hearts == 0) {
            _uiState.update { it.copy(isLessonComplete = true) }
            return
        }

        if (state.currentIndex + 1 < state.questions.size) {
            _uiState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOption = null,
                    selectedWords = emptyList(),
                    isAnswerChecked = false,
                    isCorrect = false
                )
            }
        } else {
            val totalSeconds = ((System.currentTimeMillis() - lessonStartTimeMillis) / 1000).coerceAtLeast(5)
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            val formattedTime = String.format("%d:%02d", minutes, seconds)
            val bonusXp = if (state.comboCount >= 3) 20 else 15

            viewModelScope.launch {
                prefsManager.completeLesson(lessonId = lessonId, earnedXp = bonusXp)
                _uiState.update {
                    it.copy(
                        isLessonComplete = true,
                        elapsedTimeFormatted = formattedTime,
                        earnedXp = bonusXp
                    )
                }
            }
        }
    }
}
