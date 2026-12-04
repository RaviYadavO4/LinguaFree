package com.dev.linguafree.ui.leagues

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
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
import com.dev.linguafree.ui.home.HomeViewModel
import com.dev.linguafree.ui.theme.*

data class LeaguePlayer(
    val name: String,
    val avatarEmoji: String,
    val xp: Int,
    val isCurrentUser: Boolean = false
)

@Composable
fun LeaguesScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val userXp = state.userProgress.xp

    val players = remember(userXp) {
        listOf(
            LeaguePlayer("Aarav (India)", "🦊", 120),
            LeaguePlayer("Sakura (Japan)", "🐼", 95),
            LeaguePlayer("Carlos (Spain)", "🦁", 60),
            LeaguePlayer("You", "🦉", userXp, isCurrentUser = true),
            LeaguePlayer("Emma (USA)", "🐨", 30),
            LeaguePlayer("Lucas (France)", "🐸", 15)
        ).sortedByDescending { it.xp }
    }

    val leagueTitle = when {
        userXp >= 100 -> "🏆 Gold League"
        userXp >= 45 -> "🥈 Silver League"
        else -> "🥉 Bronze League"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DuoDarkBg)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = leagueTitle,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DuoTextWhite
        )
        Text(
            text = "Complete lessons to earn XP and climb the ranks!",
            fontSize = 14.sp,
            color = DuoTextMuted
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(players) { index, player ->
                val rank = index + 1
                val bgColor = if (player.isCurrentUser) DuoGreen.copy(alpha = 0.18f) else DuoDarkSurface
                val borderColor = if (player.isCurrentUser) DuoGreen else DuoDarkBorder

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, borderColor, RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$rank",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = if (rank <= 3) DuoGold else DuoTextMuted,
                        modifier = Modifier.width(28.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(DuoDarkBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = player.avatarEmoji, fontSize = 22.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = player.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DuoTextWhite,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "${player.xp} XP",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = DuoBlue
                    )
                }
            }
        }
    }
}
