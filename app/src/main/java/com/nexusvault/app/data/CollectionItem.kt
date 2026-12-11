package com.nexusvault.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "collection_items",
    foreignKeys = [ForeignKey(
        entity = Genre::class,
        parentColumns = ["id"],
        childColumns = ["genreId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class CollectionItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val genreId: Long,
    val title: String,
    val description: String = "",
    val status: String = "",
    val currentChapter: Int? = null,
    val totalChapter: Int? = null,
    val rating: Int? = null,
    val tier: String = "",
    val favorite: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
