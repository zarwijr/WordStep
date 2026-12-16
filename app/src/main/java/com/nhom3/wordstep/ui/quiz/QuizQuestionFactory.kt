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
 * Duplicate translations are represented by one answer choice so that a
 * question never contains duplicate visible options.
 *
 * Option IDs are derived from the vocabulary ID of the representative word
 * for each distinct translation.
 */
fun createQuizQuestions(
    topicWords: List<Word>,
    random: Random = Random.Default,
): List<QuizQuestion> {

    // A quiz requires at least five vocabulary words.
    if (topicWords.size < REQUIRED_QUIZ_QUESTION_COUNT) {
        return emptyList()
    }

    // All words must belong to the same valid topic.
    require(
        topicWords.map { it.topicId }.distinct().size == 1 &&
                topicWords.first().topicId.isNotBlank()
    ) {
        "All vocabulary words must belong to one valid topic."
    }

    // Vocabulary IDs and displayed text must be valid.
    require(
        topicWords.all {
            it.id.isNotBlank() &&
                    it.english.isNotBlank() &&
                    it.vietnamese.isNotBlank()
        }
    ) {
        "Vocabulary IDs, English words, and Vietnamese translations must not be blank."
    }

    // Each vocabulary word must have a unique ID.
    require(topicWords.map { it.id }.distinct().size == topicWords.size) {
        "Vocabulary word IDs must be unique."
    }

    // Sort first so the representative for each translation is stable.
    val words = topicWords.sortedBy { it.id }

    // Keep one representative word per distinct Vietnamese translation.
    // This allows duplicate meanings without showing duplicate answer choices.
    val distinctMeanings = words.distinctBy { it.vietnamese }

    // Four distinct meanings are required to create four answer choices.
    if (distinctMeanings.size < 4) {
        return emptyList()
    }

    // Randomly select five vocabulary words for the quiz.
    val selectedWords = words
        .shuffled(random)
        .take(REQUIRED_QUIZ_QUESTION_COUNT)

    // Generate one question for each selected vocabulary word.
    return selectedWords.map { answerWord ->

        // Select three incorrect choices with distinct Vietnamese meanings.
        val distractors = distinctMeanings
            .filterNot { it.vietnamese == answerWord.vietnamese }
            .shuffled(random)
            .take(3)

        // Use the representative word for the correct meaning as well.
        val correctMeaningWord = distinctMeanings
            .first { it.vietnamese == answerWord.vietnamese }

        // Combine the correct meaning and distractors, then shuffle the options.
        val optionWords = (distractors + correctMeaningWord).shuffled(random)

        val options = optionWords.map { optionWord ->
            QuizOption(
                optionId = optionIdFor(optionWord),
                text = optionWord.vietnamese,
            )
        }

        QuizQuestion(
            wordId = answerWord.id,
            prompt = answerWord.english,
            options = options,
            correctOptionId = optionIdFor(correctMeaningWord),
        )
    }
}

/** Generates a stable option ID from the representative vocabulary word ID. */
private fun optionIdFor(word: Word): String {
    return "option-${word.id}"
}
