package com.dev.linguafree.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "user_progress_prefs")

data class UserProgress(
    val selectedLangCode: String = "es",
    val streak: Int = 1,
    val xp: Int = 0,
    val hearts: Int = 5,
    val streakFreezes: Int = 0,
    val completedLessonIds: Set<String> = emptySet(),
    val todayXp: Int = 0,
    val todayLessonsCount: Int = 0,
    val claimedQuestIds: Set<String> = emptySet()
)

@Singleton
class UserPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val SELECTED_LANG = stringPreferencesKey("selected_lang")
        val STREAK = intPreferencesKey("streak")
        val XP = intPreferencesKey("xp")
        val HEARTS = intPreferencesKey("hearts")
        val STREAK_FREEZES = intPreferencesKey("streak_freezes")
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val LAST_ACTIVE_DAY = longPreferencesKey("last_active_day")
        val TODAY_XP = intPreferencesKey("today_xp")
        val TODAY_LESSONS = intPreferencesKey("today_lessons")
        val CLAIMED_QUESTS = stringSetPreferencesKey("claimed_quests")
    }

    val userProgressFlow: Flow<UserProgress> = context.dataStore.data.map { prefs ->
        val todayEpochDay = LocalDate.now().toEpochDay()
        val lastDay = prefs[LAST_ACTIVE_DAY] ?: 0L
        val isToday = lastDay == todayEpochDay

        UserProgress(
            selectedLangCode = prefs[SELECTED_LANG] ?: "es",
            streak = prefs[STREAK] ?: 1,
            xp = prefs[XP] ?: 0,
            hearts = prefs[HEARTS] ?: 5,
            streakFreezes = prefs[STREAK_FREEZES] ?: 0,
            completedLessonIds = prefs[COMPLETED_LESSONS] ?: emptySet(),
            todayXp = if (isToday) (prefs[TODAY_XP] ?: 0) else 0,
            todayLessonsCount = if (isToday) (prefs[TODAY_LESSONS] ?: 0) else 0,
            claimedQuestIds = if (isToday) (prefs[CLAIMED_QUESTS] ?: emptySet()) else emptySet()
        )
    }

    suspend fun selectLanguage(langCode: String) {
        context.dataStore.edit { it[SELECTED_LANG] = langCode }
    }

    suspend fun completeLesson(lessonId: Int, earnedXp: Int) {
        val todayEpochDay = LocalDate.now().toEpochDay()

        context.dataStore.edit { prefs ->
            val currentXp = prefs[XP] ?: 0
            val currentCompleted = prefs[COMPLETED_LESSONS] ?: emptySet()
            val lastDay = prefs[LAST_ACTIVE_DAY] ?: 0L
            val currentStreak = prefs[STREAK] ?: 0
            val currentFreezes = prefs[STREAK_FREEZES] ?: 0
            val isToday = lastDay == todayEpochDay
            val missedDays = (todayEpochDay - lastDay).toInt() - 1

            val (updatedStreak, remainingFreezes) = when {
                lastDay == 0L -> 1 to currentFreezes
                isToday -> currentStreak.coerceAtLeast(1) to currentFreezes
                missedDays == 0 -> (currentStreak + 1) to currentFreezes
                missedDays > 0 && currentFreezes >= missedDays -> {
                    (currentStreak + 1) to (currentFreezes - missedDays)
                }
                else -> 1 to currentFreezes
            }

            prefs[XP] = currentXp + earnedXp
            prefs[COMPLETED_LESSONS] = currentCompleted + lessonId.toString()
            prefs[STREAK] = updatedStreak
            prefs[STREAK_FREEZES] = remainingFreezes
            prefs[LAST_ACTIVE_DAY] = todayEpochDay

            prefs[TODAY_XP] = (if (isToday) (prefs[TODAY_XP] ?: 0) else 0) + earnedXp
            prefs[TODAY_LESSONS] = (if (isToday) (prefs[TODAY_LESSONS] ?: 0) else 0) + 1
            if (!isToday) prefs[CLAIMED_QUESTS] = emptySet()
        }
    }

    suspend fun buyStreakFreeze(costXp: Int = 50): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val currentXp = prefs[XP] ?: 0
            val currentFreezes = prefs[STREAK_FREEZES] ?: 0
            if (currentXp >= costXp && currentFreezes < 2) {
                prefs[XP] = currentXp - costXp
                prefs[STREAK_FREEZES] = currentFreezes + 1
                success = true
            }
        }
        return success
    }

    suspend fun claimQuestReward(questId: String, bonusXp: Int) {
        context.dataStore.edit { prefs ->
            val claimed = prefs[CLAIMED_QUESTS] ?: emptySet()
            if (!claimed.contains(questId)) {
                prefs[CLAIMED_QUESTS] = claimed + questId
                prefs[XP] = (prefs[XP] ?: 0) + bonusXp
            }
        }
    }

    suspend fun loseHeart() {
        context.dataStore.edit { prefs ->
            val currentHearts = prefs[HEARTS] ?: 5
            if (currentHearts > 0) {
                prefs[HEARTS] = currentHearts - 1
            }
        }
    }

    suspend fun refillHearts() {
        context.dataStore.edit { it[HEARTS] = 5 }
    }
}
