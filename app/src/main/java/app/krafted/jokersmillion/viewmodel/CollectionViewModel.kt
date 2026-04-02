package app.krafted.jokersmillion.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.krafted.jokersmillion.data.db.PlayerProgress
import app.krafted.jokersmillion.data.db.PlayerProgressDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JesterInfo(
    val id: Int,
    val name: String,
    val drawableName: String,
    val unlockDescription: String,
    val isUnlocked: Boolean = false
)

data class CollectionUiState(
    val jesters: List<JesterInfo> = emptyList(),
    val unlockedCount: Int = 0,
    val totalCount: Int = 7,
    val newlyUnlockedIds: Set<Int> = emptySet()
)

class CollectionViewModel(
    private val progressDao: PlayerProgressDao,
    private val prefs: SharedPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectionUiState())
    val uiState: StateFlow<CollectionUiState> = _uiState.asStateFlow()

    private val acknowledgedIds: MutableSet<Int> =
        prefs.getStringSet(KEY_ACKNOWLEDGED, emptySet())!!
            .mapTo(mutableSetOf()) { it.toInt() }

    init {
        loadCollection()
    }

    private fun loadCollection() {
        viewModelScope.launch {
            progressDao.getAllProgress().collect { progressList ->
                val jesters = buildJesterList(progressList)
                val newlyUnlocked = jesters
                    .filter { it.isUnlocked && it.id !in acknowledgedIds }
                    .map { it.id }
                    .toSet()
                _uiState.update {
                    it.copy(
                        jesters = jesters,
                        unlockedCount = jesters.count { j -> j.isUnlocked },
                        newlyUnlockedIds = newlyUnlocked
                    )
                }
            }
        }
    }

    fun acknowledgeUnlock(id: Int) {
        acknowledgedIds.add(id)
        prefs.edit()
            .putStringSet(KEY_ACKNOWLEDGED, acknowledgedIds.map { it.toString() }.toSet())
            .apply()
        _uiState.update { it.copy(newlyUnlockedIds = it.newlyUnlockedIds - id) }
    }

    private fun buildJesterList(progressList: List<PlayerProgress>): List<JesterInfo> {
        val stars = progressList.associate { it.category to it.stars }
        val totalAttempts = progressList.sumOf { it.attempts }
        val allThreeStars = Category.entries.all { cat -> (stars[cat.name] ?: 0) >= 3 }
        return listOf(
            JesterInfo(
                1, "Punchlines Jester", "jester_punchlines", "Earn any star in Punchlines",
                (stars["PUNCHLINES"] ?: 0) >= 1
            ),
            JesterInfo(
                2, "Riddles Jester", "jester_riddles", "Earn any star in Riddles",
                (stars["RIDDLES"] ?: 0) >= 1
            ),
            JesterInfo(
                3, "Wordplay Jester", "jester_wordplay", "Earn any star in Wordplay",
                (stars["WORDPLAY"] ?: 0) >= 1
            ),
            JesterInfo(
                4, "Stand-Up Jester", "jester_standup", "Earn any star in Stand-Up",
                (stars["STANDUP"] ?: 0) >= 1
            ),
            JesterInfo(
                5, "Comedy Facts Jester", "jester_comedy_facts", "Earn any star in Comedy Facts",
                (stars["COMEDY_FACTS"] ?: 0) >= 1
            ),
            JesterInfo(
                6, "Master Jester", "jester_master", "Earn 3★ in all categories",
                allThreeStars
            ),
            JesterInfo(
                7,
                "Legend Jester",
                "jester_legend",
                "Earn 3★ in all categories and complete 10 sessions",
                allThreeStars && totalAttempts >= 10
            )
        )
    }

    companion object {
        private const val KEY_ACKNOWLEDGED = "acknowledged_unlocks"
    }
}
