package com.nhom3.wordstep.navigation

import com.nhom3.wordstep.data.local.WordStepSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WordFiltersTest {
    private val foodWords = WordStepSeedData.words.filter { it.topicId == "food-drinks" }

    @Test
    fun blankQuery_keepsEveryWord() {
        assertEquals(foodWords, filterWords(foodWords, ""))
        assertEquals(foodWords, filterWords(foodWords, "   "))
    }

    @Test
    fun englishQuery_matchesEnglishWord() {
        assertEquals(listOf("Apple"), filterWords(foodWords, "apple").map { it.english })
    }

    @Test
    fun vietnameseQuery_matchesMeaning() {
        assertEquals(listOf("Apple"), filterWords(foodWords, "Quả táo").map { it.english })
    }

    @Test
    fun query_ignoresCaseAndExtraSpaces() {
        assertEquals(listOf("Apple"), filterWords(foodWords, "  APPLE ").map { it.english })
        assertEquals(listOf("Apple"), filterWords(foodWords, "quả   TÁO").map { it.english })
    }

    @Test
    fun query_withoutVietnameseMarks_stillMatches() {
        assertEquals(listOf("Apple"), filterWords(foodWords, "qua tao").map { it.english })
        assertEquals("duong pho", normalizeForSearch("Đường  phố"))
    }

    @Test
    fun unknownQuery_givesNoResult() {
        assertTrue(filterWords(foodWords, "spaceship").isEmpty())
    }

    @Test
    fun filterByTopic_keepsOnlyThatTopic() {
        val all = WordStepSeedData.words
        val school = filterByTopic(all, "school-work")
        assertEquals(10, school.size)
        assertTrue(school.all { it.topicId == "school-work" })
        assertEquals(all, filterByTopic(all, null))
        assertTrue(filterByTopic(all, "unknown-topic").isEmpty())
    }

    @Test
    fun lookUpWords_blankQueryFindsNothing() {
        assertTrue(lookUpWords(WordStepSeedData.words, "   ").isEmpty())
    }

    @Test
    fun lookUpWords_putsExactThenPrefixMatchesFirst() {
        val base = WordStepSeedData.words.first()
        val words = listOf("Steam", "Teacher", "Tea").map { base.copy(id = it, english = it, vietnamese = "-") }
        assertEquals(listOf("Tea", "Teacher", "Steam"), lookUpWords(words, "tea").map { it.english })
    }
}
