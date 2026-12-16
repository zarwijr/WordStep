package com.nhom3.wordstep.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nhom3.wordstep.data.model.Topic

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey
    val id: String,
    val titleVi: String,
    val titleEn: String,
    val icon: String,
    val displayOrder: Int,
) {
    fun toModel(): Topic = Topic(
        id = id,
        titleVi = titleVi,
        titleEn = titleEn,
        icon = icon,
    )
}
