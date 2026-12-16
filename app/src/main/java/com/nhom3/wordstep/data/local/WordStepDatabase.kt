package com.nhom3.wordstep.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TopicEntity::class,
        WordEntity::class,
        QuizAttemptEntity::class,
        QuizAnswerEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class WordStepDatabase : RoomDatabase() {
    abstract fun wordStepDao(): WordStepDao

    companion object {
        private const val DATABASE_NAME = "wordstep.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quiz_answers` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `attemptId` TEXT NOT NULL,
                        `wordId` TEXT NOT NULL,
                        `selectedOptionId` TEXT NOT NULL,
                        `isCorrect` INTEGER NOT NULL,
                        `questionOrder` INTEGER NOT NULL,
                        FOREIGN KEY(`attemptId`) REFERENCES `quiz_attempts`(`attemptId`) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_quiz_answers_attemptId` ON `quiz_answers` (`attemptId`)",
                )
            }
        }

        @Volatile
        private var instance: WordStepDatabase? = null

        fun getInstance(context: Context): WordStepDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WordStepDatabase::class.java,
                    DATABASE_NAME,
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}
