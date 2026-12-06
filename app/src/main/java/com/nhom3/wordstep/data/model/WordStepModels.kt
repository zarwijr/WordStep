package com.nhom3.wordstep.data.model

data class Topic(
    val id: String,
    val titleVi: String,
    val titleEn: String,
    val icon: String = "",
)

data class Word(
    val id: String,
    val topicId: String,
    val english: String,
    val vietnamese: String,
    val exampleSentence: String,
    val exampleVi: String = "",
    val icon: String = "",
)

data class QuizOption(
    val optionId: String,
    val text: String,
)

data class QuizQuestion(
    val wordId: String,
    val prompt: String,
    val options: List<QuizOption>,
    val correctOptionId: String,
)

data class QuizSubmission(
    val topicId: String,
    val answers: List<QuizSubmittedAnswer>,
)

data class QuizSubmittedAnswer(
    val wordId: String,
    val selectedOptionId: String,
    val isCorrect: Boolean,
)

data class QuizAttemptResult(
    val attemptId: String,
    val topicId: String,
    val correctCount: Int,
    val totalQuestions: Int,
    val wrongWordIds: List<String>,
    val completedAt: Long,
)

data class QuizAttemptSummary(
    val attemptId: String,
    val topicId: String,
    val correctCount: Int,
    val totalQuestions: Int,
    val completedAt: Long,
)

fun summarizeQuizSubmission(
    submission: QuizSubmission,
    attemptId: String,
    completedAt: Long = System.currentTimeMillis(),
): QuizAttemptResult {
    val wrongWordIds = submission.answers
        .filterNot { it.isCorrect }
        .map { it.wordId }
    return QuizAttemptResult(
        attemptId = attemptId,
        topicId = submission.topicId,
        correctCount = submission.answers.count { it.isCorrect },
        totalQuestions = submission.answers.size,
        wrongWordIds = wrongWordIds,
        completedAt = completedAt,
    )
}
