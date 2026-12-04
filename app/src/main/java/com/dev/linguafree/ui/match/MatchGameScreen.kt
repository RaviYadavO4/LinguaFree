package com.dev.linguafree.ui.match

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dev.linguafree.ui.components.Duo3DButton
import com.dev.linguafree.ui.theme.*

@Composable
fun MatchGameScreen(
    onNavigateBack: () -> Unit,
    viewModel: MatchGameViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = DuoTextMuted)
                }
                Text(
                    text = "Tap the Pairs",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DuoTextWhite
                )
                Text(
                    text = "⏱️ ${state.timeLeftSeconds}s",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (state.timeLeftSeconds <= 10) DuoRed else DuoGold
                )
            }
        },
        containerColor = DuoDarkBg
    ) { padding ->
        if (state.isGameWon || state.isTimeUp) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = if (state.isGameWon) "⚡🏆" else "⏰", fontSize = 68.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (state.isGameWon) "Match Master! +20 XP" else "Time's Up!",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (state.isGameWon) DuoGold else DuoRed
                )
                Spacer(modifier = Modifier.height(32.dp))
                Duo3DButton(
                    text = "PLAY AGAIN",
                    onClick = { viewModel.startNewGame() },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Duo3DButton(
                    text = "DONE",
                    backgroundColor = DuoBlue,
                    shadowColor = DuoBlueDark,
                    onClick = onNavigateBack,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            return@Scaffold
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.leftCards.forEach { card ->
                    MatchPairItemCard(
                        card = card,
                        isSelected = state.selectedLeftId == card.id,
                        isWrong = state.isWrongMatch && state.selectedLeftId == card.id,
                        onClick = { viewModel.onCardClicked(card) }
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.rightCards.forEach { card ->
                    MatchPairItemCard(
                        card = card,
                        isSelected = state.selectedRightId == card.id,
                        isWrong = state.isWrongMatch && state.selectedRightId == card.id,
                        onClick = { viewModel.onCardClicked(card) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchPairItemCard(
    card: MatchCard,
    isSelected: Boolean,
    isWrong: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        card.isMatched -> DuoGreen.copy(alpha = 0.4f)
        isWrong -> DuoRed
        isSelected -> DuoBlue
        else -> DuoDarkBorder
    }

    val bgColor = when {
        card.isMatched -> DuoDarkBg
        isWrong -> DuoRed.copy(alpha = 0.18f)
        isSelected -> DuoBlue.copy(alpha = 0.18f)
        else -> DuoDarkSurface
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(enabled = !card.isMatched, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = card.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = if (card.isMatched) DuoTextMuted.copy(alpha = 0.4f) else DuoTextWhite
        )
    }
}
