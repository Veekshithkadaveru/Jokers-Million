package app.krafted.jokersmillion.data.db

import androidx.room.Entity

@Entity(tableName = "player_progress", primaryKeys = ["category"])
data class PlayerProgress(
    val category: String,
    val stars: Int = 0,          // 0–3, never decremented
    val bestScore: Int = 0,
    val attempts: Int = 0
)
