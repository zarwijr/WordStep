package com.nhom3.wordstep.data.content

import com.nhom3.wordstep.data.local.WordStepSeedData

/** Seed content owned by P2. Map to P5's shared models when integrating Room. */
data class TopicContent(
    val id: String,
    val titleVi: String,
    val titleEn: String,
    val icon: String,
)

/** Not a Room entity or a replacement for the shared Word model. IDs must stay stable. */
data class WordContent(
    val id: String,
    val topicId: String,
    val english: String,
    val vietnamese: String,
    val exampleSentence: String,
    val icon: String,
)

/** The seed vocabulary in the form the topic screens use; [WordStepSeedData] is the only source. */
object VocabularyCatalog {
    val topics: List<TopicContent> by lazy {
        WordStepSeedData.topics.map { TopicContent(it.id, it.titleVi, it.titleEn, it.icon) }
    }

    val words: List<WordContent> by lazy {
        WordStepSeedData.words.map {
            WordContent(it.id, it.topicId, it.english, it.vietnamese, it.exampleSentence, it.icon)
        }
    }

    /** Unknown IDs deliberately return no content; never fall back to another topic. */
    fun wordsForTopic(topicId: String): List<WordContent> = words.filter { it.topicId == topicId }
}
