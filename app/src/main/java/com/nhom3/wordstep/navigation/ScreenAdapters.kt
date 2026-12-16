package com.nhom3.wordstep.navigation

import com.nhom3.wordstep.data.content.TopicContent
import com.nhom3.wordstep.data.content.WordContent
import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.ui.quiz.QuizReviewWord

/** P1 glue: maps the shared P5 models to what each feature screen currently accepts. */
internal fun Topic.toContent() = TopicContent(id, titleVi, titleEn, icon)

internal fun Word.toContent() = WordContent(id, topicId, english, vietnamese, exampleSentence, icon)

internal fun Word.toReviewWord() = QuizReviewWord(id, english, vietnamese)
