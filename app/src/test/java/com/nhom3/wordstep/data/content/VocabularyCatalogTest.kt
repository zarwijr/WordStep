package com.nhom3.wordstep.data.content

import org.junit.Test

/** Catalog invariants run automatically by :app:testDebugUnitTest. */
class VocabularyCatalogTest {
    @Test
    fun catalogPreservesAgreedContentAndTopicIsolation() {
        val topics = VocabularyCatalog.topics
        val words = VocabularyCatalog.words
        val topicIds = setOf("food-drinks", "daily-life", "school-work")
        check(topics.size == 3 && topics.map { it.id }.toSet() == topicIds) { "Expected exactly the three agreed topics" }
        check(words.size == 30) { "Expected 30 words, got ${words.size}" }
        check(words.map { it.id }.toSet().size == words.size) { "Duplicate word IDs" }
        check(topics.all { listOf(it.titleVi, it.titleEn, it.icon).all(String::isNotBlank) }) { "Incomplete topic" }
        val idPattern = Regex("[a-z]+(?:-[a-z]+)*")
        words.forEach { word ->
            check(word.topicId in topicIds) { "Unknown topic for ${word.id}" }
            check(word.id.matches(idPattern)) { "Malformed ID: ${word.id}" }
            check(word.id == "${word.topicId}-${word.english}") { "ID must derive from topic and English word: ${word.id}" }
            check(listOf(word.english, word.vietnamese, word.exampleSentence, word.icon).all(String::isNotBlank)) {
                "Incomplete content: ${word.id}"
            }
            val exampleWord = if (word.id == "food-drinks-egg") "eggs" else word.english
            check(Regex("\\b${Regex.escape(exampleWord)}\\b", RegexOption.IGNORE_CASE).containsMatchIn(word.exampleSentence)) {
                "Example must contain its word: ${word.id}"
            }
        }
        topics.forEach { topic ->
            val selected = VocabularyCatalog.wordsForTopic(topic.id)
            check(selected.size == 10) { "Expected 10 words for ${topic.id}, got ${selected.size}" }
            check(selected.all { it.topicId == topic.id }) { "Wrong topic leaked into ${topic.id}" }
            println("PASS ${topic.id}: ${selected.size} words")
        }
        val original = VocabularyCatalog.wordsForTopic("food-drinks")
        val agreedFoodExamples = mapOf(
            "food-drinks-apple" to "This apple is very sweet.",
            "food-drinks-bread" to "Can I have some bread, please?",
            "food-drinks-rice" to "We usually eat rice for dinner.",
            "food-drinks-chicken" to "My mother is cooking chicken.",
            "food-drinks-egg" to "There are three eggs in the fridge.",
            "food-drinks-water" to "I'm thirsty. I need some water.",
            "food-drinks-milk" to "The baby is drinking milk.",
            "food-drinks-juice" to "Do you want some orange juice?",
            "food-drinks-coffee" to "She doesn't like coffee.",
            "food-drinks-tea" to "My grandfather drinks tea every morning.",
        )
        check(original.associate { it.id to it.exampleSentence } == agreedFoodExamples) {
            "Food & Drinks must preserve the team's agreed IDs and examples, including juice and plural eggs"
        }
        val expectedRemainingIds = setOf(
            "daily-life-home", "daily-life-morning", "daily-life-clock", "daily-life-family",
            "daily-life-door", "daily-life-bed", "daily-life-shirt", "daily-life-bus",
            "daily-life-park", "daily-life-sleep", "school-work-notebook", "school-work-pencil",
            "school-work-desk", "school-work-book", "school-work-teacher", "school-work-student",
            "school-work-lesson", "school-work-computer", "school-work-office", "school-work-meeting",
        )
        check(words.filter { it.topicId != "food-drinks" }.map { it.id }.toSet() == expectedRemainingIds) {
            "The remaining 20 words must preserve their handoff IDs"
        }
        println("PASS agreed Food & Drinks IDs/examples; 20 stable Daily Life/School & Work IDs")
        val other = VocabularyCatalog.wordsForTopic("daily-life")
        check(original.map { it.id }.toSet().intersect(other.map { it.id }.toSet()).isEmpty()) { "Topics overlap" }
        check(VocabularyCatalog.wordsForTopic("food-drinks") == original) { "Switching topics changed data" }
        listOf("", "unknown", "FOOD-DRINKS", "food-drinks ").forEach { id ->
            check(VocabularyCatalog.wordsForTopic(id).isEmpty()) { "Unknown ID must not fall back: '$id'" }
        }
        println("PASS 30 unique words; complete content; stable IDs; topic switching; unknown/empty IDs")
    }
}
