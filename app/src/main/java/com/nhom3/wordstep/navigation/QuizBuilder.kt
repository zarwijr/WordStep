package com.nhom3.wordstep.navigation

import com.nhom3.wordstep.data.model.QuizOption
import com.nhom3.wordstep.data.model.QuizQuestion
import com.nhom3.wordstep.data.model.REQUIRED_QUIZ_QUESTION_COUNT
import com.nhom3.wordstep.data.model.Word
import kotlin.random.Random

private val OPTION_IDS = listOf("A", "B", "C", "D")

/**
 * Temporary question generator so the flow can run end to end; P4's factory can replace it.
 * The same words and seed give the same quiz, so answers kept across recreation still match.
 * Returns an empty list when the topic cannot fill a quiz.
 */
internal fun buildQuiz(words: List<Word>, seed: Int): List<QuizQuestion> {
    val pool = words.sortedBy { it.id }
    val meanings = pool.map { it.vietnamese }.distinct()
    if (pool.size < REQUIRED_QUIZ_QUESTION_COUNT || meanings.size < OPTION_IDS.size) return emptyList()

    val random = Random(seed)
    return pool.shuffled(random).take(REQUIRED_QUIZ_QUESTION_COUNT).map { word ->
        val wrong = meanings.filter { it != word.vietnamese }.shuffled(random).take(OPTION_IDS.size - 1)
        val options = (wrong + word.vietnamese).shuffled(random)
            .mapIndexed { index, text -> QuizOption(OPTION_IDS[index], text) }
        QuizQuestion(
            wordId = word.id,
            prompt = word.english,
            options = options,
            correctOptionId = options.first { it.text == word.vietnamese }.optionId,
        )
    }
}
