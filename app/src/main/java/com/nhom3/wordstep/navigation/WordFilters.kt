package com.nhom3.wordstep.navigation

import com.nhom3.wordstep.data.model.Word
import java.text.Normalizer
import java.util.Locale

/**
 * Pure filters used by [LearningViewModel]. They have no Android or coroutine code, so they are
 * unit-tested directly in `WordFiltersTest`.
 */

private val combiningMarks = Regex("\\p{Mn}+")
private val whitespace = Regex("\\s+")

/**
 * Lowercases, trims, collapses inner spaces and removes Vietnamese diacritics, so "  CA  phe "
 * and "cà phê" compare equal. `đ` has no decomposed form, so it is mapped to `d` by hand.
 */
internal fun normalizeForSearch(text: String): String {
    val collapsed = text.trim().replace(whitespace, " ").lowercase(Locale.ROOT)
    return Normalizer.normalize(collapsed, Normalizer.Form.NFD)
        .replace(combiningMarks, "")
        .replace('đ', 'd')
}

/** Words whose English or Vietnamese text contains [query]; a blank query keeps every word. */
internal fun filterWords(words: List<Word>, query: String): List<Word> {
    val needle = normalizeForSearch(query)
    if (needle.isEmpty()) return words
    return words.filter { word ->
        normalizeForSearch(word.english).contains(needle) ||
            normalizeForSearch(word.vietnamese).contains(needle)
    }
}

/**
 * Quick lookup for the search box on Home: words of every topic that match [query], with an exact
 * match first, then words that start with it, then the rest. A blank query finds nothing.
 */
internal fun lookUpWords(words: List<Word>, query: String): List<Word> {
    val needle = normalizeForSearch(query)
    if (needle.isEmpty()) return emptyList()
    return filterWords(words, query).sortedBy { word ->
        val texts = listOf(normalizeForSearch(word.english), normalizeForSearch(word.vietnamese))
        when {
            needle in texts -> 0
            texts.any { it.startsWith(needle) } -> 1
            else -> 2
        }
    }
}

/** Words of one topic; `null` means "Tất cả" and keeps every word. */
internal fun filterByTopic(words: List<Word>, topicId: String?): List<Word> =
    if (topicId == null) words else words.filter { it.topicId == topicId }
