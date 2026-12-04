package com.dev.linguafree.ui.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.linguafree.ui.components.Duo3DButton
import com.dev.linguafree.ui.theme.*

@Composable
fun LessonCompleteScreen(
    earnedXp: Int,
    accuracyPercent: Int,
    timeTaken: String,
    outOfHearts: Boolean,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DuoDarkBg)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (outOfHearts) "💔" else "🦉✨",
                fontSize = 72.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (outOfHearts) "Out of Hearts!" else "Lesson Complete!",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (outOfHearts) DuoRed else DuoGold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (outOfHearts) "Tap the heart icon on Home to refill for free!" else "You passed with an amazing performance!",
                fontSize = 15.sp,
                color = DuoTextMuted
            )
        }
        if (!outOfHearts) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCelebrationCard(
                    title = "TOTAL XP",
                    value = "⚡ $earnedXp",
                    accentColor = DuoPurple,
                    modifier = Modifier.weight(1f)
                )
                StatCelebrationCard(
                    title = "ACCURACY",
                    value = "🎯 $accuracyPercent%",
                    accentColor = DuoGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCelebrationCard(
                    title = "SPEED",
                    value = "⏱️ $timeTaken",
                    accentColor = DuoBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Duo3DButton(
            text = "CONTINUE",
            backgroundColor = DuoBlue,
            shadowColor = DuoBlueDark,
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StatCelebrationCard(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, accentColor, RoundedCornerShape(16.dp))
            .background(DuoDarkSurface),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(accentColor)
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DuoDarkBg
            )
        }
        Box(
            modifier = Modifier.padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor
            )
        }
    }
}
