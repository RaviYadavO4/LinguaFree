package com.dev.linguafree.ui.story

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import com.dev.linguafree.ui.components.Duo3DButton
import com.dev.linguafree.ui.theme.*

@Composable
fun StoryScreen(
    onNavigateBack: () -> Unit,
    viewModel: StoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isStoryComplete) {
        if (state.isStoryComplete) onNavigateBack()
    }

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
                Text(
                    text = state.storyTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DuoTextWhite
                )
            }
        },
        containerColor = DuoDarkBg
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = DuoPurple)
            }
            return@Scaffold
        }

        val allRevealed = state.visibleCount >= state.allLines.size

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(state.allLines.take(state.visibleCount)) { line ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = line.speakerEmoji, fontSize = 36.sp)
                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(2.dp, DuoDarkBorder, RoundedCornerShape(16.dp))
                                .background(DuoDarkSurface)
                                .clickable { viewModel.speakLine(line.targetText) }
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Listen",
                                    tint = DuoBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = line.targetText,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DuoTextWhite
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = line.englishHint,
                                fontSize = 13.sp,
                                color = DuoTextMuted
                            )
                        }
                    }
                }
                if (allRevealed) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .border(2.dp, DuoPurple, RoundedCornerShape(18.dp))
                                .background(DuoDarkSurface)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = state.quizQuestion,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DuoTextWhite
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            state.quizOptions.forEach { option ->
                                val isSelected = state.selectedOption == option
                                val borderColor = when {
                                    !state.isQuizAnswered -> DuoDarkBorder
                                    option == state.correctOption -> DuoGreen
                                    isSelected -> DuoRed
                                    else -> DuoDarkBorder
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                                        .background(DuoDarkBg)
                                        .clickable { viewModel.answerQuiz(option) }
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = option,
                                        fontWeight = FontWeight.Bold,
                                        color = DuoTextWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Box(modifier = Modifier.padding(vertical = 16.dp)) {
                if (!allRevealed) {
                    Duo3DButton(
                        text = "CONTINUE",
                        backgroundColor = DuoPurple,
                        shadowColor = DuoPurpleDark,
                        onClick = { viewModel.revealNextLine() },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Duo3DButton(
                        text = "FINISH STORY (+20 XP)",
                        backgroundColor = DuoGreen,
                        shadowColor = DuoGreenDark,
                        enabled = state.isQuizAnswered,
                        onClick = { viewModel.finishStory() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
