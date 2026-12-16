package com.nhom3.wordstep.ui.quiz

import com.nhom3.wordstep.data.model.QuizOption
import com.nhom3.wordstep.data.model.QuizQuestion
import com.nhom3.wordstep.data.model.REQUIRED_QUIZ_QUESTION_COUNT
import com.nhom3.wordstep.data.model.Word
import kotlin.random.Random

/**
 * Builds a five-question multiple-choice quiz from one topic's vocabulary.
 *
 * Question prompt: English vocabulary.
 * Answer options: Vietnamese translations.
 *
 * Each question has four options:
 * - One correct answer.
 * - Three incorrect answers.
 *
 * Option IDs are derived from vocabulary IDs to ensure uniqueness.
 */
fun createQuizQuestions(
    topicWords: List<Word>,
    random: Random = Random.Default,
): List<QuizQuestion> {

    // A quiz requires at least five vocabulary words.
    if (topicWords.size < REQUIRED_QUIZ_QUESTION_COUNT) {
        return emptyList()
    }

    // All words must belong to the same topic.
    require(
        topicWords.map { it.topicId }.distinct().size == 1 &&
                topicWords.first().topicId.isNotBlank()
    ) {
        "All vocabulary words must belong to one valid topic."
    }

    // Vocabulary IDs and translations must be valid.
    require(
        topicWords.all {
            it.id.isNotBlank() &&
                    it.english.isNotBlank() &&
                    it.vietnamese.isNotBlank()
        }
    ) {
        "Vocabulary IDs and translations must not be blank."
    }

    // Each vocabulary word must have a unique ID.
    require(topicWords.map { it.id }.distinct().size == topicWords.size) {
        "Vocabulary word IDs must be unique."
    }

    // Different words must have distinguishable translations.
    require(
        topicWords.map { it.vietnamese }.distinct().size == topicWords.size
    ) {
        "Vocabulary translations must be unique."
    }

    // Randomly select five words for the quiz.
    val selectedWords = topicWords
        .shuffled(random)
        .take(REQUIRED_QUIZ_QUESTION_COUNT)

    // Generate one question for each selected word.
    return selectedWords.map { answerWord ->

        // Select three incorrect answers from the same topic.
        val distractors = topicWords
            .filterNot { it.id == answerWord.id }
            .shuffled(random)
            .take(3)

        // Combine the correct answer with three distractors.
        val options = (distractors + answerWord)
            .shuffled(random)
            .map { optionWord ->
                QuizOption(
                    optionId = optionIdFor(optionWord),
                    text = optionWord.vietnamese,
                )
            }

        // Construct the final question.
        QuizQuestion(
            wordId = answerWord.id,
            prompt = answerWord.english,
            options = options,
            correctOptionId = optionIdFor(answerWord),
        )
    }
}

/**
 * Generates a stable option ID from the vocabulary word ID.
 */
private fun optionIdFor(word: Word): String {
    return "option-${word.id}"
}
