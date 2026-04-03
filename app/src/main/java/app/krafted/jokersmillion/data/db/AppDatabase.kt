package app.krafted.jokersmillion.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [QuestionEntity::class, PlayerProgress::class, ScoreRecord::class, GameRecord::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun playerProgressDao(): PlayerProgressDao
    abstract fun scoreRecordDao(): ScoreRecordDao
    abstract fun gameRecordDao(): GameRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `questions_new` (
                        `id` INTEGER NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        `question` TEXT NOT NULL,
                        `option0` TEXT NOT NULL,
                        `option1` TEXT NOT NULL,
                        `option2` TEXT NOT NULL,
                        `option3` TEXT NOT NULL,
                        `correctIndex` INTEGER NOT NULL,
                        `funFact` TEXT NOT NULL,
                        `timeLimit` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT INTO `questions_new` (
                        `id`,
                        `difficulty`,
                        `question`,
                        `option0`,
                        `option1`,
                        `option2`,
                        `option3`,
                        `correctIndex`,
                        `funFact`,
                        `timeLimit`
                    )
                    SELECT
                        `id`,
                        `difficulty`,
                        `question`,
                        `option0`,
                        `option1`,
                        `option2`,
                        `option3`,
                        `correctIndex`,
                        `funFact`,
                        `timeLimit`
                    FROM `questions`
                    """.trimIndent()
                )
                database.execSQL("DROP TABLE `questions`")
                database.execSQL("ALTER TABLE `questions_new` RENAME TO `questions`")

                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `score_records_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `score` INTEGER NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `playerName` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT INTO `score_records_new` (
                        `id`,
                        `score`,
                        `correctCount`,
                        `playerName`,
                        `timestamp`
                    )
                    SELECT
                        `id`,
                        `score`,
                        `correctCount`,
                        `playerName`,
                        `timestamp`
                    FROM `score_records`
                    """.trimIndent()
                )
                database.execSQL("DROP TABLE `score_records`")
                database.execSQL("ALTER TABLE `score_records_new` RENAME TO `score_records`")

                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `player_progress_new` (
                        `id` INTEGER NOT NULL,
                        `stars` INTEGER NOT NULL,
                        `bestScore` INTEGER NOT NULL,
                        `maxCorrect` INTEGER NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `wins` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT INTO `player_progress_new` (
                        `id`,
                        `stars`,
                        `bestScore`,
                        `maxCorrect`,
                        `attempts`,
                        `wins`
                    )
                    SELECT
                        1,
                        COALESCE(SUM(`stars`), 0),
                        COALESCE(MAX(`bestScore`), 0),
                        0,
                        COALESCE(SUM(`attempts`), 0),
                        0
                    FROM `player_progress`
                    """.trimIndent()
                )
                database.execSQL("DROP TABLE `player_progress`")
                database.execSQL("ALTER TABLE `player_progress_new` RENAME TO `player_progress`")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("DROP TABLE IF EXISTS `game_records`")
                database.execSQL(
                    """
                    CREATE TABLE `game_records` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `setId` INTEGER NOT NULL,
                        `setTitle` TEXT NOT NULL,
                        `rungReached` INTEGER NOT NULL,
                        `prizeWon` INTEGER NOT NULL,
                        `walkedAway` INTEGER NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jokers_million_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
