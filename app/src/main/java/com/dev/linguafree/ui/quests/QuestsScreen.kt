package com.dev.linguafree.ui.quests

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.linguafree.core.SoundEffectHelper
import com.dev.linguafree.data.local.UserPreferencesManager
import com.dev.linguafree.data.local.UserProgress
import com.dev.linguafree.ui.components.Duo3DButton
import com.dev.linguafree.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuestsViewModel @Inject constructor(
    private val prefsManager: UserPreferencesManager,
    private val soundHelper: SoundEffectHelper
) : ViewModel() {

    val progressState = prefsManager.userProgressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserProgress()
    )

    fun claimChest(questId: String, bonusXp: Int) {
        viewModelScope.launch {
            soundHelper.playSuccess()
            prefsManager.claimQuestReward(questId, bonusXp)
        }
    }
}

@Composable
fun QuestsScreen(
    viewModel: QuestsViewModel = hiltViewModel()
) {
    val progress by viewModel.progressState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DuoDarkBg)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Daily Quests 🎯",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DuoTextWhite
            )
            Text(
                text = "Complete daily goals to unlock Treasure Chests!",
                fontSize = 14.sp,
                color = DuoTextMuted
            )
        }

        item {
            QuestCard(
                title = "Complete 1 Lesson Today",
                icon = "⚡",
                current = progress.todayLessonsCount,
                target = 1,
                bonusXp = 15,
                isClaimed = progress.claimedQuestIds.contains("q1"),
                onClaim = { viewModel.claimChest("q1", 15) }
            )
        }
        item {
            QuestCard(
                title = "Earn 30 XP Today",
                icon = "🔥",
                current = progress.todayXp,
                target = 30,
                bonusXp = 25,
                isClaimed = progress.claimedQuestIds.contains("q2"),
                onClaim = { viewModel.claimChest("q2", 25) }
            )
        }
        item {
            QuestCard(
                title = "Complete 2 Lessons Today",
                icon = "🦉",
                current = progress.todayLessonsCount,
                target = 2,
                bonusXp = 40,
                isClaimed = progress.claimedQuestIds.contains("q3"),
                onClaim = { viewModel.claimChest("q3", 40) }
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your Achievements 🏅",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DuoTextWhite
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BadgeBox(
                    emoji = "🔥",
                    title = "Wildfire",
                    subtitle = "${progress.streak}/3 Days",
                    unlocked = progress.streak >= 3,
                    modifier = Modifier.weight(1f)
                )
                BadgeBox(
                    emoji = "💎",
                    title = "Scholar",
                    subtitle = "${progress.xp}/100 XP",
                    unlocked = progress.xp >= 100,
                    modifier = Modifier.weight(1f)
                )
                BadgeBox(
                    emoji = "👑",
                    title = "Legend",
                    subtitle = "${progress.completedLessonIds.size}/5 Units",
                    unlocked = progress.completedLessonIds.size >= 5,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuestCard(
    title: String,
    icon: String,
    current: Int,
    target: Int,
    bonusXp: Int,
    isClaimed: Boolean,
    onClaim: () -> Unit
) {
    val isCompleted = current >= target
    val ratio = (current.toFloat() / target).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(2.dp, if (isCompleted) DuoGold else DuoDarkBorder, RoundedCornerShape(18.dp))
            .background(DuoDarkSurface)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = icon, fontSize = 26.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DuoTextWhite)
            }
            Text(text = "🎁", fontSize = 24.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(DuoDarkBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(if (isCompleted) DuoGold else DuoGreen)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${current.coerceAtMost(target)} / $target",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = DuoTextMuted
        )

        if (isCompleted) {
            Spacer(modifier = Modifier.height(12.dp))
            Duo3DButton(
                text = if (isClaimed) "CLAIMED ✅" else "CLAIM CHEST (+$bonusXp XP)",
                backgroundColor = DuoGold,
                shadowColor = DuoGoldDark,
                textColor = DuoDarkBg,
                enabled = !isClaimed,
                onClick = onClaim,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BadgeBox(
    emoji: String,
    title: String,
    subtitle: String,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, if (unlocked) DuoGold else DuoDarkBorder, RoundedCornerShape(16.dp))
            .background(DuoDarkSurface)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = if (unlocked) emoji else "🔒", fontSize = 30.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = title, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = DuoTextWhite)
        Text(text = subtitle, fontSize = 11.sp, color = DuoTextMuted)
    }
}
