package com.dev.linguafree.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.linguafree.core.SoundEffectHelper
import com.dev.linguafree.data.local.UserPreferencesManager
import com.dev.linguafree.data.local.UserProgress
import com.dev.linguafree.domain.model.LessonNode
import com.dev.linguafree.domain.model.NodeStatus
import com.dev.linguafree.domain.model.NodeType
import com.dev.linguafree.domain.model.UnitSection
import com.dev.linguafree.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val userProgress: UserProgress = UserProgress(),
    val units: List<UnitSection> = emptyList(),
    val showLanguageSheet: Boolean = false,
    val showShopSheet: Boolean = false,
    val selectedNodeForPopover: LessonNode? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val prefsManager: UserPreferencesManager,
    private val soundHelper: SoundEffectHelper
) : ViewModel() {

    private val _showLanguageSheet = MutableStateFlow(false)
    private val _showShopSheet = MutableStateFlow(false)
    private val _selectedNode = MutableStateFlow<LessonNode?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        prefsManager.userProgressFlow,
        _showLanguageSheet,
        _showShopSheet,
        _selectedNode
    ) { progress, showLang, showShop, selectedNode ->
        HomeUiState(
            userProgress = progress,
            units = buildAllUnits(progress.completedLessonIds),
            showLanguageSheet = showLang,
            showShopSheet = showShop,
            selectedNodeForPopover = selectedNode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    private fun buildAllUnits(completedIds: Set<String>): List<UnitSection> {
        val unitMeta = listOf(
            Triple(1, "Unit 1: First Steps" to "Greetings, basics & polite words", DuoOrange to DuoOrangeDark),
            Triple(2, "Unit 2: Food & Dining" to "Order meals, drinks & street food", DuoGreen to DuoGreenDark),
            Triple(3, "Unit 3: Travel & City" to "Directions, hotels & transport", DuoBlue to DuoBlueDark),
            Triple(4, "Unit 4: Daily Life" to "Family, time, weather & shopping", DuoPurple to DuoPurpleDark),
            Triple(5, "Unit 5: Conversations" to "Feelings, hobbies & emergency", DuoRed to DuoRedDark)
        )

        val allChapters = listOf(
            1 to ("Greetings" to "Hello & Goodbye"),
            2 to ("Polite Words" to "Please & Thank you"),
            3 to ("Introductions" to "Names & Origins"),
            4 to ("Unit 1 Check-In" to "Prove what you learned"),
            5 to ("Cafe & Drinks" to "Water, tea & coffee"),
            6 to ("Breakfast" to "Fruits, bread & eggs"),
            7 to ("Bonus Chest" to "Earn extra XP reward"),
            8 to ("Unit 2 Check-In" to "Restaurant & tastes"),
            9 to ("Directions" to "Left, right & straight"),
            10 to ("Transport" to "Train, bus & airport"),
            11 to ("Hotel Stay" to "Booking & room keys"),
            12 to ("Unit 3 Check-In" to "City places & travel"),
            13 to ("Family" to "Parents & siblings"),
            14 to ("Days & Time" to "Today, tomorrow & hours"),
            15 to ("Weather" to "Sunny, rain & cold"),
            16 to ("Unit 4 Check-In" to "Shopping & daily life"),
            17 to ("Emotions" to "Happy, tired & excited"),
            18 to ("Hobbies" to "Music, sports & reading"),
            19 to ("Work & Study" to "Office, school & meetings"),
            20 to ("Final Trophy" to "Master conversations")
        )

        var foundCurrent = false
        val mappedLessons = allChapters.mapIndexed { idx, (id, info) ->
            val unitNum = (idx / 4) + 1
            val posInUnit = idx % 4
            val colors = unitMeta[unitNum - 1].third
            val isCompleted = completedIds.contains(id.toString())

            val nodeType = when {
                id == 7 -> NodeType.CHEST
                posInUnit == 3 -> NodeType.TROPHY
                posInUnit == 1 -> NodeType.HEADPHONES
                posInUnit == 2 -> NodeType.STORY
                else -> NodeType.STAR
            }

            val status = when {
                isCompleted -> NodeStatus.COMPLETED
                !foundCurrent -> {
                    foundCurrent = true
                    NodeStatus.CURRENT
                }
                else -> NodeStatus.LOCKED
            }

            LessonNode(
                id = id,
                unitNumber = unitNum,
                title = info.first,
                description = info.second,
                status = status,
                nodeType = nodeType,
                themeColor = colors.first,
                shadowColor = colors.second,
                xpReward = if (posInUnit == 3) 30 else 15
            )
        }

        return unitMeta.map { (uNum, titles, colors) ->
            UnitSection(
                unitNumber = uNum,
                title = titles.first,
                subtitle = titles.second,
                bannerColor = colors.first,
                shadowColor = colors.second,
                lessons = mappedLessons.filter { it.unitNumber == uNum }
            )
        }
    }

    fun onNodeClicked(node: LessonNode) {
        _selectedNode.value = if (_selectedNode.value?.id == node.id) null else node
    }

    fun dismissPopover() { _selectedNode.value = null }
    fun toggleLanguageSheet(show: Boolean) { _showLanguageSheet.value = show }
    fun toggleShopSheet(show: Boolean) { _showShopSheet.value = show }

    fun onLanguageSelected(code: String) {
        viewModelScope.launch {
            prefsManager.selectLanguage(code)
            _showLanguageSheet.value = false
        }
    }

    fun buyStreakFreeze() {
        viewModelScope.launch {
            if (prefsManager.buyStreakFreeze(50)) {
                soundHelper.playSuccess()
            }
        }
    }

    fun refillHearts() {
        viewModelScope.launch {
            soundHelper.playSuccess()
            prefsManager.refillHearts()
        }
    }
}
