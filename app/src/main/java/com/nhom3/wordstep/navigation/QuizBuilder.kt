package com.nhom3.wordstep.navigation

import com.nhom3.wordstep.data.model.QuizQuestion
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.ui.quiz.createQuizQuestions
import kotlin.random.Random

/** Keeps questions stable across recreation and lets the screen handle unusable vocabulary. */
internal fun buildQuiz(words: List<Word>, seed: Int): List<QuizQuestion> =
    try {
        createQuizQuestions(words, Random(seed))
    } catch (_: IllegalArgumentException) {
        emptyList()
    }
