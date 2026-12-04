package com.dev.linguafree.ui.lesson

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.linguafree.ui.theme.*

@Composable
fun QuestionPromptHeader(
    prompt: String,
    sourceText: String,
    onSpeakClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = prompt,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DuoTextWhite
        )

        Spacer(modifier = Modifier.height(18.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "🦉", fontSize = 42.sp)
            Spacer(modifier = Modifier.width(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, DuoDarkBorder, RoundedCornerShape(16.dp))
                    .background(DuoDarkSurface)
                    .clickable { onSpeakClick() }
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen",
                    tint = DuoBlue,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = sourceText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoTextWhite
                )
            }
        }
    }
}

@Composable
fun McqOptionsSection(
    options: List<String>,
    selectedOption: String?,
    onSelect: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            val borderColor = if (isSelected) DuoBlue else DuoDarkBorder
            val bgColor = if (isSelected) DuoBlue.copy(alpha = 0.16f) else DuoDarkSurface

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, borderColor, RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .clickable { onSelect(option) }
                    .padding(18.dp)
            ) {
                Text(
                    text = option,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) DuoBlue else DuoTextWhite
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordBankSection(
    allWords: List<String>,
    selectedWords: List<String>,
    onToggleWord: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 105.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, DuoDarkBorder, RoundedCornerShape(16.dp))
                .background(DuoDarkSurface.copy(alpha = 0.5f))
                .padding(12.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                selectedWords.forEach { word ->
                    WordChip(word = word, isSelected = false, onClick = { onToggleWord(word) })
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            allWords.forEach { word ->
                val alreadyPicked = selectedWords.contains(word)
                WordChip(
                    word = word,
                    isSelected = alreadyPicked,
                    onClick = { if (!alreadyPicked) onToggleWord(word) }
                )
            }
        }
    }
}

@Composable
private fun WordChip(word: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 2.dp,
                color = if (isSelected) DuoDarkSurface else DuoDarkBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .background(if (isSelected) DuoDarkSurface else DuoDarkSurface)
            .clickable(enabled = !isSelected, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = word,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.Transparent else DuoTextWhite
        )
    }
}

@Composable
fun SpeakingSection(
    isListening: Boolean,
    spokenText: String,
    onStartListening: () -> Unit
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) onStartListening()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, if (isListening) DuoBlue else DuoDarkBorder, RoundedCornerShape(16.dp))
                .background(if (isListening) DuoBlue.copy(alpha = 0.18f) else DuoDarkSurface)
                .clickable { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = "Speak",
                tint = DuoBlue,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (isListening) "LISTENING..." else "TAP TO SPEAK",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DuoBlue
            )
        }

        if (spokenText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "You said: \"$spokenText\"",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DuoTextWhite
            )
        }
    }
}
