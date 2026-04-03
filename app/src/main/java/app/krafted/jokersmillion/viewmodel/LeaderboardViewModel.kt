package app.krafted.jokersmillion.viewmodel

import androidx.lifecycle.ViewModel
import app.krafted.jokersmillion.data.db.ScoreRecord
import app.krafted.jokersmillion.data.db.ScoreRecordDao
import kotlinx.coroutines.flow.Flow

class LeaderboardViewModel(dao: ScoreRecordDao) : ViewModel() {
    val scores: Flow<List<ScoreRecord>> = dao.getTopScores()
}
