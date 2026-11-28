package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "test_records")
data class TestRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val subMode: String,
    val grossWpm: Int,
    val netWpm: Int,
    val accuracy: Double,
    val errors: Int,
    val wordsTyped: Int,
    val durationSeconds: Int,
    val timestampMillis: Long
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean,
    val bestWpm: Int,
    val bestAccuracy: Double,
    val attempts: Int
)

@Entity(tableName = "arcade_scores")
data class ArcadeScoreEntity(
    @PrimaryKey val gameId: String,
    val highScore: Int,
    val bestWave: Int,
    val bestWpm: Int,
    val gamesPlayed: Int
)

@Entity(tableName = "python_lesson_progress")
data class PythonLessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean,
    val typingCompleted: Boolean,
    val bestWpm: Int,
    val bestAccuracy: Double,
    val bestQuizScore: Int,
    val quizPassed: Boolean,
    val challengesSolved: Int,
    val practiceSeconds: Int,
    val attempts: Int,
    val lastUpdatedMillis: Long
)

@Dao
interface TestRecordDao {
    @Query("SELECT * FROM test_records ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<TestRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: TestRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<TestRecordEntity>)

    @Query("DELETE FROM test_records")
    suspend fun clearAll()
}

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeAll(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getById(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: LessonProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<LessonProgressEntity>)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearAll()
}

@Dao
interface ArcadeScoreDao {
    @Query("SELECT * FROM arcade_scores")
    fun observeAll(): Flow<List<ArcadeScoreEntity>>

    @Query("SELECT * FROM arcade_scores WHERE gameId = :gameId")
    suspend fun getById(gameId: String): ArcadeScoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(score: ArcadeScoreEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ArcadeScoreEntity>)

    @Query("DELETE FROM arcade_scores")
    suspend fun clearAll()
}

@Dao
interface PythonLessonProgressDao {
    @Query("SELECT * FROM python_lesson_progress")
    fun observeAll(): Flow<List<PythonLessonProgressEntity>>

    @Query("SELECT * FROM python_lesson_progress WHERE lessonId = :lessonId")
    suspend fun getById(lessonId: String): PythonLessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: PythonLessonProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PythonLessonProgressEntity>)

    @Query("DELETE FROM python_lesson_progress")
    suspend fun clearAll()
}

@Database(
    entities = [
        TestRecordEntity::class,
        LessonProgressEntity::class,
        ArcadeScoreEntity::class,
        PythonLessonProgressEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TypeNovaDatabase : RoomDatabase() {
    abstract fun testRecordDao(): TestRecordDao
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun arcadeScoreDao(): ArcadeScoreDao
    abstract fun pythonLessonProgressDao(): PythonLessonProgressDao

    companion object {
        @Volatile
        private var INSTANCE: TypeNovaDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `python_lesson_progress` (
                        `lessonId` TEXT NOT NULL,
                        `completed` INTEGER NOT NULL,
                        `typingCompleted` INTEGER NOT NULL,
                        `bestWpm` INTEGER NOT NULL,
                        `bestAccuracy` REAL NOT NULL,
                        `bestQuizScore` INTEGER NOT NULL,
                        `quizPassed` INTEGER NOT NULL,
                        `challengesSolved` INTEGER NOT NULL,
                        `practiceSeconds` INTEGER NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `lastUpdatedMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`lessonId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): TypeNovaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TypeNovaDatabase::class.java,
                    "typenova_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
