package com.nhom3.wordstep.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nhom3.wordstep.data.model.Word

@Entity(
    tableName = "words",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("topicId")],
)
data class WordEntity(
    @PrimaryKey
    val id: String,
    val topicId: String,
    val english: String,
    val vietnamese: String,
    val exampleSentence: String,
    val exampleVi: String,
    val icon: String,
    val sortOrder: Int,
) {
    fun toModel(): Word = Word(
        id = id,
        topicId = topicId,
        english = english,
        vietnamese = vietnamese,
        exampleSentence = exampleSentence,
        exampleVi = exampleVi,
        icon = icon,
    )
}
