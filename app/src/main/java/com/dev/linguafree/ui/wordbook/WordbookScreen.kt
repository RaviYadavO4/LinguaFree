package com.dev.linguafree.ui.wordbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dev.linguafree.domain.model.SupportedLanguages
import com.dev.linguafree.ui.components.Duo3DButton
import com.dev.linguafree.ui.theme.*

@Composable
fun WordbookScreen(
    onPlayMatchGame: () -> Unit,
    onOpenAlphabet: () -> Unit,
    viewModel: WordbookViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val currentLang = SupportedLanguages.allLanguages.find {
        it.code == state.langCode
    } ?: SupportedLanguages.allLanguages.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DuoDarkBg)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Practice & Wordbook (${currentLang.flagEmoji})",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DuoTextWhite
        )
        Text(
            text = "${state.savedWords.size} words saved for offline practice",
            fontSize = 14.sp,
            color = DuoTextMuted
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Duo3DButton(
                text = "⚡ MATCH GAME",
                backgroundColor = DuoGold,
                shadowColor = DuoGoldDark,
                textColor = DuoDarkBg,
                onClick = onPlayMatchGame,
                modifier = Modifier.weight(1f)
            )

            Duo3DButton(
                text = "✍️ LETTERS",
                backgroundColor = DuoBlue,
                shadowColor = DuoBlueDark,
                textColor = DuoTextWhite,
                onClick = onOpenAlphabet,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (state.savedWords.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Start a lesson to save words here!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoTextMuted
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.savedWords) { word ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, DuoDarkBorder, RoundedCornerShape(16.dp))
                            .background(DuoDarkSurface)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = word.translatedWord,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DuoTextWhite
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = word.originalWord,
                                fontSize = 14.sp,
                                color = DuoTextMuted
                            )
                        }

                        IconButton(onClick = { viewModel.speakWord(word.translatedWord) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Listen",
                                tint = DuoBlue
                            )
                        }
                    }
                }
            }
        }
    }
}
