package com.dev.linguafree.ui.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.linguafree.domain.model.*
import com.dev.linguafree.ui.components.Duo3DButton
import com.dev.linguafree.ui.theme.*

@Composable
fun DuoTopStatsBar(
    flagEmoji: String,
    streak: Int,
    streakFreezes: Int,
    xp: Int,
    hearts: Int,
    onFlagClick: () -> Unit,
    onXpClick: () -> Unit,
    onHeartClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DuoDarkBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = flagEmoji,
            fontSize = 28.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onFlagClick() }
                .padding(4.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = if (streakFreezes > 0) "❄️" else "🔥", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$streak",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = if (streakFreezes > 0) DuoBlue else DuoOrange
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onXpClick() }
        ) {
            Text(text = "💎", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "$xp", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = DuoBlue)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onHeartClick() }
        ) {
            Text(text = "❤️", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "$hearts", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = DuoRed)
        }
    }
}


@Composable
fun UnitHeaderBanner(unitTitle: String, subtitle: String, bannerColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bannerColor)
            .padding(16.dp)
    ) {
        Text(text = unitTitle, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = subtitle, color = Color.White.copy(alpha = 0.92f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun DuoPathNodeButton(
    lesson: LessonNode,
    offsetX: Dp,
    isSelectedForPopover: Boolean,
    onNodeClick: () -> Unit,
    onStartLesson: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val (bgColor, shadowColor) = when (lesson.status) {
        NodeStatus.COMPLETED -> DuoGold to DuoGoldDark
        NodeStatus.CURRENT -> lesson.themeColor to lesson.shadowColor
        NodeStatus.LOCKED -> DuoLockedNode to DuoLockedShadow
    }

    val offsetY by animateDpAsState(
        targetValue = if (isPressed) 6.dp else 0.dp,
        label = "nodePress"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .offset(x = offsetX)
                .size(78.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onNodeClick
                )
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.BottomCenter)
                    .clip(CircleShape)
                    .background(shadowColor)
            )
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .offset(y = offsetY)
                    .align(Alignment.TopCenter)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                val icon = when {
                    lesson.status == NodeStatus.LOCKED -> Icons.Rounded.Lock
                    lesson.nodeType == NodeType.HEADPHONES -> Icons.Rounded.Headphones
                    lesson.nodeType == NodeType.STORY -> Icons.AutoMirrored.Rounded.MenuBook
                    lesson.nodeType == NodeType.CHEST -> Icons.Rounded.Redeem
                    lesson.nodeType == NodeType.TROPHY -> Icons.Rounded.EmojiEvents
                    else -> Icons.Rounded.Star
                }
                Icon(
                    imageVector = icon,
                    contentDescription = lesson.title,
                    tint = if (lesson.status == NodeStatus.LOCKED) DuoTextMuted else Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        if (isSelectedForPopover) {
            Spacer(modifier = Modifier.height(10.dp))
            NodePopoverCard(lesson = lesson, onStartLesson = onStartLesson)
        }
    }
}

@Composable
fun NodePopoverCard(lesson: LessonNode, onStartLesson: () -> Unit) {
    val isLocked = lesson.status == NodeStatus.LOCKED
    val cardColor = if (isLocked) DuoDarkSurface else lesson.themeColor

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(2.dp, if (isLocked) DuoDarkBorder else Color.Transparent, RoundedCornerShape(18.dp))
            .background(cardColor)
            .padding(16.dp)
    ) {
        Text(
            text = lesson.title,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isLocked) "Complete previous levels to unlock!" else lesson.description,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.9f)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Duo3DButton(
            text = if (isLocked) "LOCKED" else "START +${lesson.xpReward} XP",
            backgroundColor = Color.White,
            shadowColor = Color(0xFFD0D7DE),
            textColor = if (isLocked) DuoTextMuted else lesson.themeColor,
            enabled = !isLocked,
            onClick = onStartLesson,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun LanguageSelectorContent(selectedCode: String, onSelect: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DuoDarkSurface)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Choose a Language",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DuoTextWhite
        )
        Spacer(modifier = Modifier.height(16.dp))

        SupportedLanguages.allLanguages.forEach { lang ->
            val isSelected = lang.code == selectedCode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(2.dp, if (isSelected) DuoBlue else DuoDarkBorder, RoundedCornerShape(14.dp))
                    .background(if (isSelected) DuoBlue.copy(alpha = 0.15f) else DuoDarkBg)
                    .clickable { onSelect(lang.code) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = lang.flagEmoji, fontSize = 26.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = lang.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DuoTextWhite)
                        Text(text = lang.region, fontSize = 12.sp, color = DuoTextMuted)
                    }
                }
                if (isSelected) {
                    Icon(imageVector = Icons.Rounded.Check, contentDescription = "Selected", tint = DuoBlue)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
