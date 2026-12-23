package com.nhom3.wordstep.data

import com.nhom3.wordstep.data.local.WordStepSeedData
import com.nhom3.wordstep.data.local.parseWords
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class WordStepSeedDataTest {
    private val header = "id\ttopicId\tenglish\tvietnamese\texampleSentence\texampleVi\ticon"

    @Test
    fun shippedTables_haveUniqueIds_andKnownTopics() {
        val words = WordStepSeedData.words
        val topicIds = WordStepSeedData.topics.map { it.id }
        assertEquals(words.size, words.map { it.id }.distinct().size)
        assertTrue(words.all { it.topicId in topicIds })
    }

    @Test
    fun newLine_becomesAWord_andWindowsLineEndsAreAccepted() {
        val word = parseWords("$header\r\ntravel-map\ttravel\tMap\tBản đồ\tI need a map.\t\t🗺️\r\n").single()
        assertEquals("travel-map", word.id)
        assertEquals("Bản đồ", word.vietnamese)
        assertEquals("", word.exampleVi)
        assertEquals("🗺️", word.icon)
    }

    @Test
    fun rowWithMissingColumn_failsWithItsLineNumber() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            parseWords("$header\ntravel-map\ttravel\tMap")
        }
        assertTrue(error.message.orEmpty().startsWith("Line 2"))
    }
}
