package app.krafted.jokersmillion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.krafted.jokersmillion.data.db.PlayerProgressDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val globalStars: Int = 0,
    val bestScore: Int = 0,
    val attempts: Int = 0
)

class HomeViewModel(
    private val progressDao: PlayerProgressDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadState()
    }

    fun loadState() {
        viewModelScope.launch {
            progressDao.getProgressFlow().collect { progress ->
                _uiState.update {
                    it.copy(
                        globalStars = progress?.stars ?: 0,
                        bestScore = progress?.bestScore ?: 0,
                        attempts = progress?.attempts ?: 0
                    )
                }
            }
        }
    }
}
