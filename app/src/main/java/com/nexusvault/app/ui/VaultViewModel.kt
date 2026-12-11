package com.nexusvault.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusvault.app.data.AppDatabase
import com.nexusvault.app.data.CollectionItem
import com.nexusvault.app.data.Genre
import com.nexusvault.app.data.MainCategory
import com.nexusvault.app.data.Note
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VaultViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val categoryDao = db.mainCategoryDao()
    private val genreDao = db.genreDao()
    private val itemDao = db.collectionItemDao()
    private val noteDao = db.noteDao()

    val categories: StateFlow<List<MainCategory>> =
        categoryDao.getAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val notes: StateFlow<List<Note>> =
        noteDao.getAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedGenreId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val genres: StateFlow<List<Genre>> = selectedCategoryId.flatMapLatest { catId ->
        if (catId == null) flowOf(emptyList()) else genreDao.getByCategory(catId)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val items: StateFlow<List<CollectionItem>> = selectedGenreId.flatMapLatest { genreId ->
        if (genreId == null) flowOf(emptyList()) else itemDao.getByGenre(genreId)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch { seedIfEmpty() }
    }

    private suspend fun seedIfEmpty() {
        if (categoryDao.getAll().first().isNotEmpty()) return
        val defaults = linkedMapOf(
            "Manhwa" to listOf("Action", "Romance", "Fantasy"),
            "Games" to listOf("Fighting", "RPG"),
            "Anime" to listOf("Action", "Isekai"),
            "Movies" to listOf("Action", "Horror")
        )
        defaults.entries.forEachIndexed { index, entry ->
            val catId = categoryDao.insert(MainCategory(name = entry.key, position = index))
            entry.value.forEachIndexed { gIndex, gName ->
                genreDao.insert(Genre(categoryId = catId, name = gName, position = gIndex))
            }
        }
    }

    fun selectCategory(id: Long?) {
        selectedCategoryId.value = id
        selectedGenreId.value = null
    }

    fun selectGenre(id: Long?) {
        selectedGenreId.value = id
    }

    fun addCategory(name: String) = viewModelScope.launch {
        categoryDao.insert(MainCategory(name = name, position = categories.value.size))
    }

    fun renameCategory(category: MainCategory, newName: String) = viewModelScope.launch {
        categoryDao.update(category.copy(name = newName))
    }

    fun deleteCategory(category: MainCategory) = viewModelScope.launch {
        categoryDao.delete(category)
        if (selectedCategoryId.value == category.id) selectCategory(null)
    }

    fun addGenre(categoryId: Long, name: String) = viewModelScope.launch {
        genreDao.insert(Genre(categoryId = categoryId, name = name, position = genres.value.size))
    }

    fun renameGenre(genre: Genre, newName: String) = viewModelScope.launch {
        genreDao.update(genre.copy(name = newName))
    }

    fun deleteGenre(genre: Genre) = viewModelScope.launch {
        genreDao.delete(genre)
        if (selectedGenreId.value == genre.id) selectGenre(null)
    }

    fun saveItem(item: CollectionItem) = viewModelScope.launch {
        if (item.id == 0L) itemDao.insert(item) else itemDao.update(item)
    }

    fun deleteItem(item: CollectionItem) = viewModelScope.launch { itemDao.delete(item) }

    fun toggleFavorite(item: CollectionItem) = viewModelScope.launch {
        itemDao.update(item.copy(favorite = !item.favorite))
    }

    fun saveNote(note: Note) = viewModelScope.launch {
        if (note.id == 0L) noteDao.insert(note) else noteDao.update(note)
    }

    fun deleteNote(note: Note) = viewModelScope.launch { noteDao.delete(note) }
}
