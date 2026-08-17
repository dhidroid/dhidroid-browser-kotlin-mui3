package com.dhidroid.dhidroidbrowser.ui.bookmarks

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dhidroid.dhidroidbrowser.data.database.AppDatabase
import com.dhidroid.dhidroidbrowser.data.database.BookmarkEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BookmarksViewModel(application: Application) : AndroidViewModel(application) {
    private val bookmarkDao = AppDatabase.getDatabase(application).bookmarkDao()

    private val _bookmarks = MutableStateFlow<List<BookmarkEntity>>(emptyList())
    val bookmarks: StateFlow<List<BookmarkEntity>> = _bookmarks.asStateFlow()

    init {
        viewModelScope.launch {
            bookmarkDao.getAllBookmarks().collectLatest {
                _bookmarks.value = it
            }
        }
    }

    fun addBookmark(title: String, url: String) {
        viewModelScope.launch {
            bookmarkDao.insertBookmark(BookmarkEntity(title = title, url = url))
        }
    }

    fun deleteBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            bookmarkDao.deleteBookmark(bookmark)
        }
    }
}
