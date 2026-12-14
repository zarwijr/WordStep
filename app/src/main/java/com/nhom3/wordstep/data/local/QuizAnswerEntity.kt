package com.nhom3.wordstep.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nhom3.wordstep.data.model.QuizSubmittedAnswer

@Entity(
    tableName = "quiz_answers",
    foreignKeys = [
        ForeignKey(
            entity = QuizAttemptEntity::class,
            parentColumns = ["attemptId"],
            childColumns = ["attemptId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("attemptId")],
)
data class QuizAnswerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val attemptId: String,
    val wordId: String,
    val selectedOptionId: String,
    val isCorrect: Boolean,
    val questionOrder: Int,
) {
    fun toModel(): QuizSubmittedAnswer = QuizSubmittedAnswer(
        wordId = wordId,
        selectedOptionId = selectedOptionId,
        isCorrect = isCorrect,
    )
}
