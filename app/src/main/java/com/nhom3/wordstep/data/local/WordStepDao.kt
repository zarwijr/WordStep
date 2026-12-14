package com.nhom3.wordstep.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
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

    @Upsert
    suspend fun upsertTopics(topics: List<TopicEntity>)

    @Upsert
    suspend fun upsertWords(words: List<WordEntity>)

    @Transaction
    suspend fun seedCatalog(topics: List<TopicEntity>, words: List<WordEntity>) {
        upsertTopics(topics)
        upsertWords(words)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAnswers(answers: List<QuizAnswerEntity>)

    @Transaction
    suspend fun insertQuizAttemptWithAnswers(
        attempt: QuizAttemptEntity,
        answers: List<QuizAnswerEntity>,
    ) {
        insertQuizAttempt(attempt)
        insertQuizAnswers(answers)
    }

    @Query("SELECT * FROM quiz_attempts WHERE attemptId = :attemptId LIMIT 1")
    suspend fun getQuizAttemptById(attemptId: String): QuizAttemptEntity?

    @Query("SELECT * FROM quiz_answers WHERE attemptId = :attemptId ORDER BY questionOrder ASC")
    suspend fun getQuizAnswersByAttemptId(attemptId: String): List<QuizAnswerEntity>

    @Query("SELECT * FROM quiz_attempts ORDER BY completedAt DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>
}
