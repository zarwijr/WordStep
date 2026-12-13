package com.nhom3.wordstep.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordStepDao {
    @Query("SELECT * FROM topics ORDER BY displayOrder ASC")
    fun observeTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM words WHERE topicId = :topicId ORDER BY sortOrder ASC")
    fun observeWordsByTopic(topicId: String): Flow<List<WordEntity>>

    @Query("SELECT * FROM words ORDER BY sortOrder ASC")
    fun observeAllWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE id IN (:wordIds)")
    suspend fun getWordsByIds(wordIds: List<String>): List<WordEntity>

    @Query("SELECT id FROM words WHERE topicId = :topicId")
    suspend fun getWordIdsByTopic(topicId: String): List<String>

    @Query("SELECT EXISTS(SELECT 1 FROM topics WHERE id = :topicId)")
    suspend fun topicExists(topicId: String): Boolean

    @Query("SELECT COUNT(*) FROM topics")
    suspend fun countTopics(): Int

    @Query("SELECT COUNT(*) FROM words")
    suspend fun countWords(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM quiz_attempts WHERE attemptId = :attemptId LIMIT 1")
    suspend fun getQuizAttemptById(attemptId: String): QuizAttemptEntity?

    @Query("SELECT * FROM quiz_attempts ORDER BY completedAt DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>
}
