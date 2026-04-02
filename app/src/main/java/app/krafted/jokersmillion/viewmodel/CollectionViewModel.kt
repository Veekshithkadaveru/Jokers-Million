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
            progressDao.getProgressFlow().collect { progress ->
                val jesters = buildJesterList(progress)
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

    private fun buildJesterList(progress: PlayerProgress?): List<JesterInfo> {
        val p = progress ?: PlayerProgress()
        return listOf(
            JesterInfo(
                1, "Punchlines Jester", "jester_punchlines", "Survive 3 Questions",
                p.maxCorrect >= 3
            ),
            JesterInfo(
                2, "Riddles Jester", "jester_riddles", "Survive 6 Questions",
                p.maxCorrect >= 6
            ),
            JesterInfo(
                3, "Wordplay Jester", "jester_wordplay", "Survive 9 Questions",
                p.maxCorrect >= 9
            ),
            JesterInfo(
                4, "Stand-Up Jester", "jester_standup", "Survive 12 Questions",
                p.maxCorrect >= 12
            ),
            JesterInfo(
                5, "Comedy Facts Jester", "jester_comedy_facts", "Survive 15 Questions",
                p.maxCorrect >= 15
            ),
            JesterInfo(
                6, "Master Jester", "jester_master", "Win the game 3 times",
                p.wins >= 3
            ),
            JesterInfo(
                7, "Legend Jester", "jester_legend", "Win the game 10 times",
                p.wins >= 10
            )
        )
    }

    companion object {
        private const val KEY_ACKNOWLEDGED = "acknowledged_unlocks"
    }
}
