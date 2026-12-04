package com.dev.linguafree

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dev.linguafree.ui.components.Duo3DButton
import com.dev.linguafree.ui.home.GemsShopContent
import com.dev.linguafree.ui.theme.LinguaFreeTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LinguaFreeUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun verifyDuo3DButtonClickAndDisplay() {
        var clicked = false

        composeTestRule.setContent {
            LinguaFreeTheme {
                Duo3DButton(
                    text = "START LESSON",
                    onClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("START LESSON").assertIsDisplayed()
        composeTestRule.onNodeWithText("START LESSON").performClick()
        assertTrue(clicked)
    }

    @Test
    fun verifyGemsShopDisplaysStreakFreezeOption() {
        composeTestRule.setContent {
            LinguaFreeTheme {
                GemsShopContent(
                    currentXp = 100,
                    streakFreezes = 0,
                    hearts = 5,
                    onBuyStreakFreeze = {},
                    onRefillHearts = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Gems & Power-Ups").assertIsDisplayed()
        composeTestRule.onNodeWithText("EQUIP FOR 50 XP").assertIsDisplayed()
    }
}
