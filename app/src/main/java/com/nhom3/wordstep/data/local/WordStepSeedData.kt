package com.nhom3.wordstep.data.local

import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word

/**
 * The vocabulary shipped with the app, read once from the tables in `src/main/resources/vocabulary`.
 *
 * To add a word, add one line to `words.tsv`; to add a topic, add one line to `topics.tsv`. No
 * Kotlin code changes. A table is used because a Kotlin list of thousands of words would pass the
 * JVM limit of 64 KB for one method.
 *
 * The first read parses the files, so do it off the main thread.
 */
object WordStepSeedData {
    val topics: List<Topic> by lazy { parseTopics(readTable("topics.tsv")) }
    val words: List<Word> by lazy { parseWords(readTable("words.tsv")) }

    private fun readTable(name: String): String {
        val stream = checkNotNull(WordStepSeedData::class.java.getResourceAsStream("/vocabulary/$name")) {
            "Missing vocabulary file: $name"
        }
        return stream.use { it.readBytes().toString(Charsets.UTF_8) }
    }
}

internal fun parseTopics(table: String): List<Topic> =
    parseRows(table, listOf("id", "titleVi", "titleEn", "icon")) { (id, titleVi, titleEn, icon) ->
        Topic(id = id, titleVi = titleVi, titleEn = titleEn, icon = icon)
    }

internal fun parseWords(table: String): List<Word> =
    parseRows(
        table,
        listOf("id", "topicId", "english", "vietnamese", "exampleSentence", "exampleVi", "icon"),
    ) { cells ->
        Word(
            id = cells[0],
            topicId = cells[1],
            english = cells[2],
            vietnamese = cells[3],
            exampleSentence = cells[4],
            exampleVi = cells[5],
            icon = cells[6],
        )
    }

/** Tab-separated rows under a header line. A wrong row fails with its line number. */
private fun <T> parseRows(table: String, columns: List<String>, toItem: (List<String>) -> T): List<T> {
    val lines = table.removePrefix("\uFEFF").lines()
    require(lines.first().split('\t') == columns) { "Line 1 must be the header: $columns" }
    return lines.withIndex().drop(1).filter { it.value.isNotBlank() }.map { (index, line) ->
        val cells = line.split('\t').map { it.trim() }
        require(cells.size == columns.size) {
            "Line ${index + 1} has ${cells.size} columns, expected ${columns.size}: $line"
        }
        toItem(cells)
    }
}
