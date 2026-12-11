package com.nexusvault.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GenreDao {
    @Query("SELECT * FROM genres WHERE categoryId = :categoryId ORDER BY position ASC, id ASC")
    fun getByCategory(categoryId: Long): Flow<List<Genre>>

    @Insert
    suspend fun insert(genre: Genre): Long

    @Update
    suspend fun update(genre: Genre)

    @Delete
    suspend fun delete(genre: Genre)
}
