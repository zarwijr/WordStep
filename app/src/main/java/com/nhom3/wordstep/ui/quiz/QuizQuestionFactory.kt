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
 * Each question has four distinct answer choices:
 * - One correct Vietnamese meaning.
 * - Three incorrect Vietnamese meanings.
 *
 * Different vocabulary words may share the same Vietnamese translation.
 * Duplicate translations are represented by one answer choice.
 *
 * Option IDs use the existing A, B, C, D convention.
 */
fun createQuizQuestions(
    topicWords: List<Word>,
    random: Random = Random.Default,
): List<QuizQuestion> {

    if (topicWords.size < REQUIRED_QUIZ_QUESTION_COUNT) {
        return emptyList()
    }

    require(
        topicWords.map { it.topicId }.distinct().size == 1 &&
                topicWords.first().topicId.isNotBlank()
    ) {
        "All vocabulary words must belong to one valid topic."
    }

    require(
        topicWords.all {
            it.id.isNotBlank() &&
                    it.english.isNotBlank() &&
                    it.vietnamese.isNotBlank()
        }
    ) {
        "Vocabulary IDs, English words, and Vietnamese translations must not be blank."
    }

    require(topicWords.map { it.id }.distinct().size == topicWords.size) {
        "Vocabulary word IDs must be unique."
    }

    val words = topicWords.sortedBy { it.id }

    // Keep one representative word per distinct Vietnamese translation.
    val distinctMeanings = words.distinctBy { it.vietnamese }

    // Four distinct meanings are required for four answer choices.
    if (distinctMeanings.size < 4) {
        return emptyList()
    }

    val selectedWords = words
        .shuffled(random)
        .take(REQUIRED_QUIZ_QUESTION_COUNT)

    return selectedWords.map { answerWord ->

        val distractors = distinctMeanings
            .filterNot { it.vietnamese == answerWord.vietnamese }
            .shuffled(random)
            .take(3)

        val correctMeaningWord = distinctMeanings
            .first { it.vietnamese == answerWord.vietnamese }

        val optionWords = (distractors + correctMeaningWord)
            .shuffled(random)

        // Preserve the existing A, B, C, D option ID convention.
        val options = optionWords.mapIndexed { index, optionWord ->
            QuizOption(
                optionId = listOf("A", "B", "C", "D")[index],
                text = optionWord.vietnamese,
            )
        }

        QuizQuestion(
            wordId = answerWord.id,
            prompt = answerWord.english,
            options = options,
            correctOptionId = options.first {
                it.text == correctMeaningWord.vietnamese
            }.optionId,
        )
    }
}
