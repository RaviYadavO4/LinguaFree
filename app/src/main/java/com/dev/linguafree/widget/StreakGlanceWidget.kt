package com.dev.linguafree.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.dev.linguafree.MainActivity
import com.dev.linguafree.data.local.UserPreferencesManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first

class StreakGlanceWidget : GlanceAppWidget() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun userPreferencesManager(): UserPreferencesManager
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val (streak, xp) = try {
            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext,
                WidgetEntryPoint::class.java
            )
            val progress = entryPoint.userPreferencesManager().userProgressFlow.first()
            progress.streak to progress.xp
        } catch (e: Exception) {
            1 to 0
        }

        provideContent {
            StreakWidgetContent(streak = streak, xp = xp)
        }
    }

    @Composable
    private fun StreakWidgetContent(streak: Int, xp: Int) {
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF1E293B))
                .cornerRadius(20.dp)
                .clickable(actionStartActivity<MainActivity>())
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🦉",
                style = TextStyle(fontSize = 32.sp)
            )

            Spacer(modifier = GlanceModifier.width(12.dp))

            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "🔥 $streak Day Streak",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFFF8500)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "💎 $xp XP • Tap to practice!",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF94A3B8)),
                        fontSize = 12.sp
                    )
                )
            }

            Box(
                modifier = GlanceModifier
                    .background(Color(0xFF00D2B8))
                    .cornerRadius(12.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PLAY",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF0F172A)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

class StreakWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StreakGlanceWidget()
}
