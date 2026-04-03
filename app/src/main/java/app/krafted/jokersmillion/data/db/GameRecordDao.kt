package app.krafted.jokersmillion.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameRecordDao {
    @Insert
    suspend fun insert(record: GameRecord): Long

    @Query("SELECT * FROM game_records ORDER BY prizeWon DESC LIMIT 20")
    fun getTopByPrize(): Flow<List<GameRecord>>

    @Query("SELECT * FROM game_records ORDER BY timestamp DESC LIMIT 50")
    fun getRecentGames(): Flow<List<GameRecord>>

    @Query("SELECT COUNT(*) FROM game_records WHERE rungReached >= 15")
    suspend fun countWins(): Int

    @Query("SELECT COUNT(*) FROM game_records")
    suspend fun countGames(): Int

    @Query("SELECT MAX(rungReached) FROM game_records")
    suspend fun maxRungReached(): Int?
}
