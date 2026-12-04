package com.dev.linguafree.ui.alphabet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.linguafree.core.AudioHelper
import com.dev.linguafree.data.local.UserPreferencesManager
import com.dev.linguafree.domain.model.AlphabetScriptData
import com.dev.linguafree.domain.model.ScriptCharacter
import com.dev.linguafree.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AlphabetViewModel @Inject constructor(
    prefsManager: UserPreferencesManager,
    private val audioHelper: AudioHelper
) : ViewModel() {

    val uiState = prefsManager.userProgressFlow.map { prefs ->
        val (scriptTitle, chars) = AlphabetScriptData.getCharactersForLanguage(prefs.selectedLangCode)
        Triple(prefs.selectedLangCode, scriptTitle, chars)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Triple("es", "Pronunciation", emptyList())
    )

    fun speakCharacter(symbol: String, langCode: String) {
        audioHelper.speak(symbol, langCode)
    }
}

@Composable
fun AlphabetScreen(
    onNavigateBack: () -> Unit,
    viewModel: AlphabetViewModel = hiltViewModel()
) {
    val (langCode, scriptTitle, characters) = viewModel.uiState.collectAsState().value
    var selectedSymbol by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = DuoTextMuted)
                }
                Column {
                    Text(
                        text = scriptTitle,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DuoTextWhite
                    )
                    Text(
                        text = "Tap any character to hear its sound",
                        fontSize = 13.sp,
                        color = DuoTextMuted
                    )
                }
            }
        },
        containerColor = DuoDarkBg
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(characters) { item ->
                CharacterTile(
                    character = item,
                    isSelected = selectedSymbol == item.symbol,
                    onClick = {
                        selectedSymbol = item.symbol
                        viewModel.speakCharacter(item.symbol, langCode)
                    }
                )
            }
        }
    }
}

@Composable
private fun CharacterTile(
    character: ScriptCharacter,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 2.dp,
                color = if (isSelected) DuoBlue else DuoDarkBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .background(if (isSelected) DuoBlue.copy(alpha = 0.18f) else DuoDarkSurface)
            .clickable { onClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = character.symbol,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DuoTextWhite
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = character.romanization,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) DuoBlue else DuoTextMuted
        )
    }
}
