package com.nexusvault.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MainCategoryDao {
    @Query("SELECT * FROM main_categories ORDER BY position ASC, id ASC")
    fun getAll(): Flow<List<MainCategory>>

    @Insert
    suspend fun insert(category: MainCategory): Long

    @Update
    suspend fun update(category: MainCategory)

    @Delete
    suspend fun delete(category: MainCategory)
}
