package com.dev.linguafree.ui.lesson

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dev.linguafree.domain.model.QuestionType
import com.dev.linguafree.ui.components.Duo3DButton
import com.dev.linguafree.ui.theme.*

@Composable
fun LessonScreen(
    onNavigateBack: () -> Unit,
    viewModel: LessonViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val spokenText by viewModel.spokenText.collectAsState()
    if (state.isLessonComplete) {
        LessonCompleteScreen(
            earnedXp = state.earnedXp,
            accuracyPercent = state.accuracyPercent,
            timeTaken = state.elapsedTimeFormatted,
            outOfHearts = state.hearts == 0,
            onContinue = onNavigateBack
        )
        return
    }

    Scaffold(
        topBar = {
            LessonTopBar(
                progress = state.progress,
                hearts = state.hearts,
                comboCount = state.comboCount,
                onClose = onNavigateBack
            )
        },
        containerColor = DuoDarkBg
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = DuoGreen)
            }
            return@Scaffold
        }

        val question = state.currentQuestion ?: return@Scaffold

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                QuestionPromptHeader(
                    prompt = question.prompt,
                    sourceText = question.sourceText,
                    onSpeakClick = { viewModel.speakAnswer() }
                )

                Spacer(modifier = Modifier.height(24.dp))

                when (question.type) {
                    QuestionType.MULTIPLE_CHOICE -> {
                        McqOptionsSection(
                            options = question.options,
                            selectedOption = state.selectedOption,
                            onSelect = { viewModel.selectMcqOption(it) }
                        )
                    }
                    QuestionType.WORD_BANK -> {
                        WordBankSection(
                            allWords = question.options,
                            selectedWords = state.selectedWords,
                            onToggleWord = { viewModel.toggleWordChip(it) }
                        )
                    }
                    QuestionType.SPEAKING -> {
                        SpeakingSection(
                            isListening = isListening,
                            spokenText = spokenText,
                            onStartListening = { viewModel.startSpeakingPractice() }
                        )
                    }
                }
            }

            val hasSelection = state.selectedOption != null ||
                    state.selectedWords.isNotEmpty() ||
                    (question.type == QuestionType.SPEAKING && spokenText.isNotEmpty())

            if (!state.isAnswerChecked) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (question.type == QuestionType.SPEAKING) {
                        Text(
                            text = "CAN'T SPEAK NOW",
                            color = DuoTextMuted,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .clickable { viewModel.nextQuestion() }
                                .padding(bottom = 14.dp)
                        )
                    }

                    Duo3DButton(
                        text = "CHECK",
                        enabled = hasSelection,
                        onClick = { viewModel.checkAnswer() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                DuoFeedbackBottomSheet(
                    isCorrect = state.isCorrect,
                    correctAnswer = question.correctAnswer,
                    onContinue = { viewModel.nextQuestion() },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
fun LessonTopBar(
    progress: Float,
    hearts: Int,
    comboCount: Int,
    onClose: () -> Unit
) {
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "progress")
    val isComboActive = comboCount >= 3
    val barColor = if (isComboActive) DuoGold else DuoGreen

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        if (isComboActive) {
            Text(
                text = "🔥 ${comboCount}x COMBO!",
                color = DuoGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = 48.dp, bottom = 2.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = DuoTextMuted)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(DuoDarkSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0.05f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "❤️ $hearts", fontWeight = FontWeight.ExtraBold, color = DuoRed)
        }
    }
}

@Composable
fun DuoFeedbackBottomSheet(
    isCorrect: Boolean,
    correctAnswer: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isCorrect) Color(0xFF1B3318) else Color(0xFF3A1A1D)
    val titleColor = if (isCorrect) DuoGreen else DuoRed
    val btnColor = if (isCorrect) DuoGreen else DuoRed
    val btnShadow = if (isCorrect) DuoGreenDark else DuoRedDark

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(20.dp)
    ) {
        Text(
            text = if (isCorrect) "Nicely done!" else "Correct solution:",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = titleColor
        )
        if (!isCorrect) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = correctAnswer,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DuoTextWhite
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Duo3DButton(
            text = "CONTINUE",
            backgroundColor = btnColor,
            shadowColor = btnShadow,
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
