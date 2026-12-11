package com.nexusvault.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "main_categories")
data class MainCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val position: Int = 0
)
