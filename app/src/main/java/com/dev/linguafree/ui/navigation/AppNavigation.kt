package com.dev.linguafree.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.dev.linguafree.ui.alphabet.AlphabetScreen
import com.dev.linguafree.ui.chat.AiTutorScreen
import com.dev.linguafree.ui.home.HomeScreen
import com.dev.linguafree.ui.leagues.LeaguesScreen
import com.dev.linguafree.ui.lesson.LessonScreen
import com.dev.linguafree.ui.match.MatchGameScreen
import com.dev.linguafree.ui.quests.QuestsScreen
import com.dev.linguafree.ui.story.StoryScreen
import com.dev.linguafree.ui.theme.DuoBlue
import com.dev.linguafree.ui.theme.DuoDarkBg
import com.dev.linguafree.ui.theme.DuoDarkSurface
import com.dev.linguafree.ui.theme.DuoTextMuted
import com.dev.linguafree.ui.translator.TranslatorScreen
import com.dev.linguafree.ui.wordbook.WordbookScreen

sealed class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    data object Learn : BottomTab("home", "Learn", Icons.Rounded.Home)
    data object Words : BottomTab("wordbook", "Words", Icons.AutoMirrored.Rounded.MenuBook)
    data object Quests : BottomTab("quests", "Quests", Icons.Rounded.LocalFireDepartment)
    data object Translate : BottomTab("translator", "Translate", Icons.Rounded.Translate)
    data object Leagues : BottomTab("leagues", "Leagues", Icons.Rounded.EmojiEvents)
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomTabs = listOf(
        BottomTab.Learn,
        BottomTab.Words,
        BottomTab.Quests,
        BottomTab.Translate,
        BottomTab.Leagues
    )
    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    Scaffold(
        containerColor = DuoDarkBg,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = DuoDarkBg) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = DuoDarkSurface
                            ),
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) DuoBlue else DuoTextMuted
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    color = if (selected) DuoBlue else DuoTextMuted
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    onStartLesson = { lessonId, isStory ->
                        if (isStory) {
                            navController.navigate("story/$lessonId")
                        } else {
                            navController.navigate("lesson/$lessonId")
                        }
                    }
                )
            }
            composable("wordbook") {
                WordbookScreen(
                    onPlayMatchGame = { navController.navigate("match_game") },
                    onOpenAlphabet = { navController.navigate("alphabet") }
                )
            }
            composable("quests") {
                QuestsScreen()
            }
            composable("translator") {
                TranslatorScreen(
                    onOpenAiTutor = { navController.navigate("ai_tutor") }
                )
            }
            composable("leagues") {
                LeaguesScreen()
            }
            composable("match_game") {
                MatchGameScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("alphabet") {
                AlphabetScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("ai_tutor") {
                AiTutorScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "story/{lessonId}",
                arguments = listOf(navArgument("lessonId") { type = NavType.IntType })
            ) {
                StoryScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "lesson/{lessonId}",
                arguments = listOf(navArgument("lessonId") { type = NavType.IntType })
            ) {
                LessonScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
