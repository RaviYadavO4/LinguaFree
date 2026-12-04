package com.dev.linguafree.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dev.linguafree.domain.model.NodeType
import com.dev.linguafree.domain.model.SupportedLanguages
import com.dev.linguafree.ui.theme.*
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onStartLesson: (Int, Boolean) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val currentLang = SupportedLanguages.allLanguages.find {
        it.code == state.userProgress.selectedLangCode
    } ?: SupportedLanguages.allLanguages.first()

    Scaffold(
        topBar = {
            DuoTopStatsBar(
                flagEmoji = currentLang.flagEmoji,
                streak = state.userProgress.streak,
                streakFreezes = state.userProgress.streakFreezes,
                xp = state.userProgress.xp,
                hearts = state.userProgress.hearts,
                onFlagClick = { viewModel.toggleLanguageSheet(true) },
                onXpClick = { viewModel.toggleShopSheet(true) },
                onHeartClick = { viewModel.toggleShopSheet(true) }
            )
        },
        containerColor = DuoDarkBg
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            state.units.forEach { unit ->
                item(key = "unit_${unit.unitNumber}") {
                    Spacer(modifier = Modifier.height(16.dp))
                    UnitHeaderBanner(
                        unitTitle = "${unit.title} • ${currentLang.name}",
                        subtitle = unit.subtitle,
                        bannerColor = unit.bannerColor
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                itemsIndexed(
                    items = unit.lessons,
                    key = { _, lesson -> "lesson_${lesson.id}" }
                ) { index, lesson ->
                    val xOffset = (sin(index * 1.2) * 68).dp
                    val isPopoverOpen = state.selectedNodeForPopover?.id == lesson.id

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        DuoPathNodeButton(
                            lesson = lesson,
                            offsetX = xOffset,
                            isSelectedForPopover = isPopoverOpen,
                            onNodeClick = { viewModel.onNodeClicked(lesson) },
                            onStartLesson = {
                                if (state.userProgress.hearts > 0) {
                                    viewModel.dismissPopover()
                                    val isStory = lesson.nodeType == NodeType.STORY
                                    onStartLesson(lesson.id, isStory)
                                } else {
                                    viewModel.toggleShopSheet(true)
                                }
                            }
                        )
                    }
                }
            }
        }

        if (state.showLanguageSheet) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.toggleLanguageSheet(false) },
                containerColor = DuoDarkSurface
            ) {
                LanguageSelectorContent(
                    selectedCode = state.userProgress.selectedLangCode,
                    onSelect = { viewModel.onLanguageSelected(it) }
                )
            }
        }

        if (state.showShopSheet) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.toggleShopSheet(false) },
                containerColor = DuoDarkSurface
            ) {
                GemsShopContent(
                    currentXp = state.userProgress.xp,
                    streakFreezes = state.userProgress.streakFreezes,
                    hearts = state.userProgress.hearts,
                    onBuyStreakFreeze = { viewModel.buyStreakFreeze() },
                    onRefillHearts = { viewModel.refillHearts() }
                )
            }
        }
    }
}
