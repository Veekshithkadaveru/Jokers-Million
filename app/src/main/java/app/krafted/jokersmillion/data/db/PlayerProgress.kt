package app.krafted.jokersmillion.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_progress")
data class PlayerProgress(
    @PrimaryKey val id: Int = 1,
    val stars: Int = 0,
    val bestScore: Int = 0,
    val maxCorrect: Int = 0,
    val attempts: Int = 0,
    val wins: Int = 0
)
