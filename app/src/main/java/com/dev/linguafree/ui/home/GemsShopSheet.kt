package com.dev.linguafree.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.linguafree.ui.components.Duo3DButton
import com.dev.linguafree.ui.theme.*

@Composable
fun GemsShopContent(
    currentXp: Int,
    streakFreezes: Int,
    hearts: Int,
    onBuyStreakFreeze: () -> Unit,
    onRefillHearts: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DuoDarkSurface)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Gems & Power-Ups",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DuoTextWhite
            )
            Text(
                text = "💎 $currentXp",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DuoBlue
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, DuoBlue.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .background(DuoDarkBg)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "❄️", fontSize = 32.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Streak Freeze ($streakFreezes / 2)",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DuoTextWhite
                    )
                    Text(
                        text = "Protects your streak if you miss a day of practice.",
                        fontSize = 13.sp,
                        color = DuoTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val canBuyFreeze = currentXp >= 50 && streakFreezes < 2
            Duo3DButton(
                text = when {
                    streakFreezes >= 2 -> "MAX EQUIPPED (2/2)"
                    currentXp < 50 -> "NEED 50 XP"
                    else -> "EQUIP FOR 50 XP"
                },
                backgroundColor = DuoBlue,
                shadowColor = DuoBlueDark,
                enabled = canBuyFreeze,
                onClick = onBuyStreakFreeze,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, DuoRed.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .background(DuoDarkBg)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "❤️", fontSize = 32.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Refill Hearts ($hearts / 5)",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DuoTextWhite
                    )
                    Text(
                        text = "Restore full hearts anytime for free!",
                        fontSize = 13.sp,
                        color = DuoTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Duo3DButton(
                text = if (hearts >= 5) "HEARTS FULL" else "REFILL FREE",
                backgroundColor = DuoRed,
                shadowColor = DuoRedDark,
                enabled = hearts < 5,
                onClick = onRefillHearts,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
