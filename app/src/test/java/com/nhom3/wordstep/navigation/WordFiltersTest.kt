package com.nhom3.wordstep.navigation

import com.nhom3.wordstep.data.local.WordStepSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WordFiltersTest {
    private val seed = WordSearchIndex(WordStepSeedData.words)

    @Test
    fun englishQuery_matchesEnglishWord() {
        assertEquals(listOf("Apple"), lookUpWords(seed, "apple").map { it.english })
    }

    @Test
    fun vietnameseQuery_matchesMeaning() {
        assertEquals(listOf("Apple"), lookUpWords(seed, "Quả táo").map { it.english })
    }

    @Test
    fun query_ignoresCaseAndExtraSpaces() {
        assertEquals(listOf("Apple"), lookUpWords(seed, "  APPLE ").map { it.english })
        assertEquals(listOf("Apple"), lookUpWords(seed, "quả   TÁO").map { it.english })
    }

    @Test
    fun query_withoutVietnameseMarks_stillMatches() {
        assertEquals(listOf("Apple"), lookUpWords(seed, "qua tao").map { it.english })
        assertEquals("duong pho", normalizeForSearch("Đường  phố"))
    }

    @Test
    fun unknownQuery_givesNoResult() {
        assertTrue(lookUpWords(seed, "spaceship").isEmpty())
    }

    @Test
    fun filterByTopic_keepsOnlyThatTopic() {
        val all = WordStepSeedData.words
        val school = filterByTopic(all, "school-work")
        assertTrue(school.isNotEmpty())
        assertTrue(school.all { it.topicId == "school-work" })
        assertEquals(all, filterByTopic(all, null))
        assertTrue(filterByTopic(all, "unknown-topic").isEmpty())
    }

    @Test
    fun lookUpWords_blankQueryFindsNothing() {
        assertTrue(lookUpWords(seed, "   ").isEmpty())
    }

    @Test
    fun lookUpWords_putsExactThenPrefixMatchesFirst() {
        val base = WordStepSeedData.words.first()
        val words = listOf("Steam", "Teacher", "Tea").map { base.copy(id = it, english = it, vietnamese = "-") }
        assertEquals(listOf("Tea", "Teacher", "Steam"), lookUpWords(WordSearchIndex(words), "tea").map { it.english })
    }

    @Test
    fun lookUpWords_findsOneWordAmongTwentyThousand() {
        val base = WordStepSeedData.words.first()
        val many = List(20_000) { base.copy(id = "w$it", english = "word$it", vietnamese = "Nghĩa số $it") }
        val index = WordSearchIndex(many)
        assertEquals("w12345", lookUpWords(index, "nghia so 12345").single().id)
        assertEquals("w777", lookUpWords(index, "WORD777").first().id)
    }
}
