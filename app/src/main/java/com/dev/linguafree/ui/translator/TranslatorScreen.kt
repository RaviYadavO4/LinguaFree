package com.dev.linguafree.ui.translator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
fun TranslatorScreen(
    onOpenAiTutor: () -> Unit,
    viewModel: TranslatorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val targetLang = SupportedLanguages.allLanguages.find {
        it.code == state.targetLangCode
    } ?: SupportedLanguages.allLanguages.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DuoDarkBg)
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        Text(
            text = "Live Translator (${targetLang.flagEmoji} ${targetLang.name})",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DuoTextWhite
        )

        Spacer(modifier = Modifier.height(14.dp))

        Duo3DButton(
            text = "🤖 AI ROLEPLAY CHAT",
            backgroundColor = DuoPurple,
            shadowColor = DuoPurpleDark,
            textColor = DuoTextWhite,
            onClick = onOpenAiTutor,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = state.inputText,
            onValueChange = { viewModel.onInputChanged(it) },
            placeholder = { Text("Type anything in English to translate...", color = DuoTextMuted) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DuoDarkSurface,
                unfocusedContainerColor = DuoDarkSurface,
                focusedBorderColor = DuoBlue,
                unfocusedBorderColor = DuoDarkBorder,
                focusedTextColor = DuoTextWhite,
                unfocusedTextColor = DuoTextWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(125.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Duo3DButton(
            text = if (state.isLoading) "TRANSLATING..." else "TRANSLATE",
            enabled = state.inputText.isNotBlank() && !state.isLoading,
            onClick = { viewModel.translateText() },
            modifier = Modifier.fillMaxWidth()
        )

        if (state.translatedText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, DuoBlue, RoundedCornerShape(16.dp))
                    .background(DuoDarkSurface)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = state.translatedText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoTextWhite,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { viewModel.speakTranslated() }) {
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
