package com.nhom3.wordstep.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TopicEntity::class,
        WordEntity::class,
        QuizAttemptEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class WordStepDatabase : RoomDatabase() {
    abstract fun wordStepDao(): WordStepDao

    companion object {
        private const val DATABASE_NAME = "wordstep.db"

        @Volatile
        private var instance: WordStepDatabase? = null

        fun getInstance(context: Context): WordStepDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WordStepDatabase::class.java,
                    DATABASE_NAME,
                ).build().also { instance = it }
            }
    }
}
