package com.dev.linguafree.domain.model

import androidx.compose.ui.graphics.Color

enum class NodeStatus {
    COMPLETED, CURRENT, LOCKED
}

enum class NodeType {
    STAR, HEADPHONES, STORY, DUMBBELL, CHEST, TROPHY
}

data class LessonNode(
    val id: Int,
    val unitNumber: Int,
    val title: String,
    val description: String,
    val status: NodeStatus,
    val nodeType: NodeType,
    val themeColor: Color,
    val shadowColor: Color,
    val xpReward: Int = 15
)

data class UnitSection(
    val unitNumber: Int,
    val title: String,
    val subtitle: String,
    val bannerColor: Color,
    val shadowColor: Color,
    val lessons: List<LessonNode>
)
