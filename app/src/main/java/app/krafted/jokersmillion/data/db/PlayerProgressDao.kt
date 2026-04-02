package app.krafted.jokersmillion.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: PlayerProgress)

    @Query("SELECT * FROM player_progress WHERE id = 1")
    suspend fun getProgress(): PlayerProgress?

    @Query("SELECT * FROM player_progress WHERE id = 1")
    fun getProgressFlow(): Flow<PlayerProgress?>
}
