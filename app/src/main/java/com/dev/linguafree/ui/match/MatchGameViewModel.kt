package com.dev.linguafree.ui.match

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.linguafree.core.AudioHelper
import com.dev.linguafree.core.SoundEffectHelper
import com.dev.linguafree.data.local.UserPreferencesManager
import com.dev.linguafree.data.local.db.SavedWordDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MatchCard(
    val id: Int,
    val text: String,
    val isLeftColumn: Boolean,
    val isMatched: Boolean = false
)

data class MatchGameUiState(
    val leftCards: List<MatchCard> = emptyList(),
    val rightCards: List<MatchCard> = emptyList(),
    val selectedLeftId: Int? = null,
    val selectedRightId: Int? = null,
    val isWrongMatch: Boolean = false,
    val timeLeftSeconds: Int = 60,
    val isGameWon: Boolean = false,
    val isTimeUp: Boolean = false
)

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class MatchGameViewModel @Inject constructor(
    private val wordDao: SavedWordDao,
    private val prefsManager: UserPreferencesManager,
    private val audioHelper: AudioHelper,
    private val soundHelper: SoundEffectHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchGameUiState())
    val uiState: StateFlow<MatchGameUiState> = _uiState.asStateFlow()

    private var currentLangCode = "es"

    init {
        startNewGame()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun startNewGame() {
        viewModelScope.launch {
            val prefs = prefsManager.userProgressFlow.first()
            currentLangCode = prefs.selectedLangCode
            val savedWords = wordDao.getWordsByLanguage(currentLangCode).first()

            val pairs = if (savedWords.size >= 4) {
                savedWords.shuffled().take(5).map { it.originalWord to it.translatedWord }
            } else {
                val defaultWords = listOf("Hello", "Water", "Please", "Thank you", "Goodbye")
                defaultWords.map { engWord ->
                    val translated = com.dev.linguafree.data.remote.OfflineFallbackDictionary
                        .getFallback(engWord, currentLangCode)
                    engWord to translated
                }
            }

            val left = pairs.mapIndexed { idx, pair ->
                MatchCard(id = idx, text = pair.first, isLeftColumn = true)
            }.shuffled()

            val right = pairs.mapIndexed { idx, pair ->
                MatchCard(id = idx, text = pair.second, isLeftColumn = false)
            }.shuffled()

            _uiState.value = MatchGameUiState(leftCards = left, rightCards = right)
            runTimer()
        }
    }

    private fun runTimer() {
        viewModelScope.launch {
            while (_uiState.value.timeLeftSeconds > 0 && !_uiState.value.isGameWon) {
                delay(1000L)
                _uiState.update { state ->
                    val nextTime = state.timeLeftSeconds - 1
                    state.copy(
                        timeLeftSeconds = nextTime,
                        isTimeUp = nextTime == 0 && !state.isGameWon
                    )
                }
            }
        }
    }

    fun onCardClicked(card: MatchCard) {
        val state = _uiState.value
        if (card.isMatched || state.isGameWon || state.isTimeUp) return

        if (!card.isLeftColumn) {
            audioHelper.speak(card.text, currentLangCode)
        }

        val newLeftId = if (card.isLeftColumn) card.id else state.selectedLeftId
        val newRightId = if (!card.isLeftColumn) card.id else state.selectedRightId

        _uiState.update {
            it.copy(selectedLeftId = newLeftId, selectedRightId = newRightId, isWrongMatch = false)
        }

        if (newLeftId != null && newRightId != null) {
            checkMatch(newLeftId, newRightId)
        }
    }

    private fun checkMatch(leftId: Int, rightId: Int) {
        viewModelScope.launch {
            if (leftId == rightId) {
                soundHelper.playSuccess()
                val updatedLeft = _uiState.value.leftCards.map {
                    if (it.id == leftId) it.copy(isMatched = true) else it
                }
                val updatedRight = _uiState.value.rightCards.map {
                    if (it.id == rightId) it.copy(isMatched = true) else it
                }
                val allMatched = updatedLeft.all { it.isMatched }

                if (allMatched) {
                    prefsManager.completeLesson(lessonId = 999, earnedXp = 20)
                }

                _uiState.update {
                    it.copy(
                        leftCards = updatedLeft,
                        rightCards = updatedRight,
                        selectedLeftId = null,
                        selectedRightId = null,
                        isGameWon = allMatched
                    )
                }
            } else {
                soundHelper.playError()
                _uiState.update { it.copy(isWrongMatch = true) }
                delay(400L)
                _uiState.update {
                    it.copy(selectedLeftId = null, selectedRightId = null, isWrongMatch = false)
                }
            }
        }
    }
}
