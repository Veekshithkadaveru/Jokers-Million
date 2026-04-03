package app.krafted.jokersmillion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.krafted.jokersmillion.data.db.PlayerProgress
import app.krafted.jokersmillion.data.db.PlayerProgressDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CollectionViewModel(dao: PlayerProgressDao) : ViewModel() {
    val progress: StateFlow<PlayerProgress> = dao.getProgressFlow()
        .map { it ?: PlayerProgress() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProgress())
}
