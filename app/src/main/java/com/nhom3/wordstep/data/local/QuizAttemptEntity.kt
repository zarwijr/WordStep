package com.nhom3.wordstep.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nhom3.wordstep.data.model.QuizAttemptResult
import com.nhom3.wordstep.data.model.QuizAttemptSummary

@Entity(
    tableName = "quiz_attempts",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("topicId"), Index("completedAt")],
)
data class QuizAttemptEntity(
    @PrimaryKey
    val attemptId: String,
    val topicId: String,
    val correctCount: Int,
    val totalQuestions: Int,
    val wrongWordIdsCsv: String,
    val completedAt: Long,
) {
    fun toResult(): QuizAttemptResult = QuizAttemptResult(
        attemptId = attemptId,
        topicId = topicId,
        correctCount = correctCount,
        totalQuestions = totalQuestions,
        wrongWordIds = if (wrongWordIdsCsv.isBlank()) {
            emptyList()
        } else {
            wrongWordIdsCsv.split(",").filter { it.isNotBlank() }
        },
        completedAt = completedAt,
    )

    fun toSummary(): QuizAttemptSummary = QuizAttemptSummary(
        attemptId = attemptId,
        topicId = topicId,
        correctCount = correctCount,
        totalQuestions = totalQuestions,
        completedAt = completedAt,
    )
}
