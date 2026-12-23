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

/**
 * The words with their normalized text. Removing the marks is the slow part of a lookup, so it is
 * done once here and not again for every letter the user types.
 */
internal class WordSearchIndex(words: List<Word>) {
    internal class Entry(val word: Word, val english: String, val vietnamese: String)

    val entries = words.map { Entry(it, normalizeForSearch(it.english), normalizeForSearch(it.vietnamese)) }
}

/** Entries whose English or Vietnamese text contains [query]. */
internal fun filterWords(index: WordSearchIndex, query: String): List<WordSearchIndex.Entry> {
    val needle = normalizeForSearch(query)
    return index.entries.filter { needle in it.english || needle in it.vietnamese }
}

/**
 * Quick lookup for the search box on Home: words of every topic that match [query], with an exact
 * match first, then words that start with it, then the rest. A blank query finds nothing.
 */
internal fun lookUpWords(index: WordSearchIndex, query: String): List<Word> {
    val needle = normalizeForSearch(query)
    if (needle.isEmpty()) return emptyList()
    return filterWords(index, query).sortedBy { entry ->
        when {
            entry.english == needle || entry.vietnamese == needle -> 0
            entry.english.startsWith(needle) || entry.vietnamese.startsWith(needle) -> 1
            else -> 2
        }
    }.map { it.word }
}

/** Words of one topic; `null` means "Tất cả" and keeps every word. */
internal fun filterByTopic(words: List<Word>, topicId: String?): List<Word> =
    if (topicId == null) words else words.filter { it.topicId == topicId }
