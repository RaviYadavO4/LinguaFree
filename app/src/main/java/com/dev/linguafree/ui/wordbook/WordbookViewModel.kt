package com.dev.linguafree.ui.wordbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.linguafree.core.AudioHelper
import com.dev.linguafree.data.local.UserPreferencesManager
import com.dev.linguafree.data.local.db.SavedWordDao
import com.dev.linguafree.data.local.db.SavedWordEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class WordbookUiState(
    val langCode: String = "es",
    val savedWords: List<SavedWordEntity> = emptyList()
)

@HiltViewModel
class WordbookViewModel @Inject constructor(
    private val prefsManager: UserPreferencesManager,
    private val wordDao: SavedWordDao,
    private val audioHelper: AudioHelper
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<WordbookUiState> = prefsManager.userProgressFlow
        .flatMapLatest { progress ->
            wordDao.getWordsByLanguage(progress.selectedLangCode).map { words ->
                WordbookUiState(
                    langCode = progress.selectedLangCode,
                    savedWords = words
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WordbookUiState()
        )

    fun speakWord(word: String) {
        audioHelper.speak(word, uiState.value.langCode)
    }
}
