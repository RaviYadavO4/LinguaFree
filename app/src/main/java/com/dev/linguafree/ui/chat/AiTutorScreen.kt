package com.dev.linguafree.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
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
import com.dev.linguafree.ui.theme.*

@Composable
fun AiTutorScreen(
    onNavigateBack: () -> Unit,
    viewModel: AiTutorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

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
                        text = "AI Roleplay Tutor 🦉",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DuoTextWhite
                    )
                    Text(
                        text = "Practice real-life cafe conversation",
                        fontSize = 13.sp,
                        color = DuoTextMuted
                    )
                }
            }
        },
        containerColor = DuoDarkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(state.messages) { msg ->
                    ChatBubbleItem(
                        message = msg,
                        onSpeakClick = { viewModel.speakMessage(msg.targetText) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.quickSuggestions.forEach { suggestion ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, DuoBlue, RoundedCornerShape(12.dp))
                            .background(DuoDarkSurface)
                            .clickable { viewModel.sendMessage(suggestion) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = suggestion,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DuoBlue
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DuoDarkSurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.inputText,
                    onValueChange = { viewModel.onInputChanged(it) },
                    placeholder = { Text("Type reply in English...", color = DuoTextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DuoDarkBg,
                        unfocusedContainerColor = DuoDarkBg,
                        focusedBorderColor = DuoBlue,
                        unfocusedBorderColor = DuoDarkBorder,
                        focusedTextColor = DuoTextWhite,
                        unfocusedTextColor = DuoTextWhite
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(10.dp))

                IconButton(
                    onClick = { viewModel.sendMessage() },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DuoGreen)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = DuoDarkBg
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    onSpeakClick: () -> Unit
) {
    val alignment = if (message.isBot) Alignment.Start else Alignment.End
    val bubbleColor = if (message.isBot) DuoDarkSurface else DuoBlue.copy(alpha = 0.22f)
    val borderColor = if (message.isBot) DuoDarkBorder else DuoBlue

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                .background(bubbleColor)
                .clickable { onSpeakClick() }
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen",
                    tint = DuoBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = message.targetText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoTextWhite
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message.englishHint,
                fontSize = 12.sp,
                color = DuoTextMuted
            )
        }
    }
}
