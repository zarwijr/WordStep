package com.nhom3.wordstep.ui.flashcard

import org.junit.Assert.assertEquals
import org.junit.Test

class FlashcardNavigationTest {

    @Test
    fun nextCardIndex_atLastCard_staysAtLastIndex() {
        val result = nextCardIndex(currentIndex = 9, totalCount = 10)
        assertEquals(9, result)
    }

    @Test
    fun nextCardIndex_inMiddle_incrementsByOne() {
        val result = nextCardIndex(currentIndex = 2, totalCount = 10)
        assertEquals(3, result)
    }

    @Test
    fun previousCardIndex_atFirstCard_staysAtZero() {
        val result = previousCardIndex(currentIndex = 0)
        assertEquals(0, result)
    }

    @Test
    fun nextCardIndex_whenEmptyList_returnsZero() {
        val result = nextCardIndex(currentIndex = 0, totalCount = 0)
        assertEquals(0, result)
    }
}