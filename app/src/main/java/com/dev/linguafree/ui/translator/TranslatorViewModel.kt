package com.dev.linguafree.ui.translator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.linguafree.core.AudioHelper
import com.dev.linguafree.data.local.UserPreferencesManager
import com.dev.linguafree.data.remote.TranslationApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TranslatorUiState(
    val inputText: String = "",
    val translatedText: String = "",
    val targetLangCode: String = "es",
    val isLoading: Boolean = false
)

@HiltViewModel
class TranslatorViewModel @Inject constructor(
    private val api: TranslationApiService,
    private val prefsManager: UserPreferencesManager,
    private val audioHelper: AudioHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(TranslatorUiState())
    val uiState: StateFlow<TranslatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsManager.userProgressFlow.collect { progress ->
                _uiState.update { it.copy(targetLangCode = progress.selectedLangCode) }
            }
        }
    }

    fun onInputChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun translateText() {
        val text = _uiState.value.inputText.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val target = _uiState.value.targetLangCode
            val langPair = if (target == "en") "hi|en" else "en|$target"

            val result = try {
                val res = api.translate(text, langPair)
                res.responseData?.translatedText ?: "Translation unavailable"
            } catch (e: Exception) {
                "Check internet connection"
            }

            _uiState.update {
                it.copy(isLoading = false, translatedText = result)
            }
        }
    }

    fun speakTranslated() {
        val text = _uiState.value.translatedText
        if (text.isNotEmpty()) {
            audioHelper.speak(text, _uiState.value.targetLangCode)
        }
    }
}
