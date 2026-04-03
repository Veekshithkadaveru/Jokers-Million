package app.krafted.jokersmillion.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_records")
data class GameRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val setId: Int,
    val setTitle: String,
    val rungReached: Int,
    val prizeWon: Long,
    val walkedAway: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
