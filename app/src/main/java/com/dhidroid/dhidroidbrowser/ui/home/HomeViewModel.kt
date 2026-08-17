package com.dhidroid.dhidroidbrowser.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dhidroid.dhidroidbrowser.data.database.AppDatabase
import com.dhidroid.dhidroidbrowser.data.database.HistoryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeShortcut(
    val title: String,
    val url: String,
    val iconRes: Int? = null,
    val backgroundColor: Long? = null
)

data class Article(
    val title: String,
    val source: String,
    val imageUrl: String,
    val url: String
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val historyDao = database.historyDao()

    private val _recentHistory = MutableStateFlow<List<HistoryEntity>>(emptyList())
    val recentHistory: StateFlow<List<HistoryEntity>> = _recentHistory.asStateFlow()

    private val _jumpBackIn = MutableStateFlow<HistoryEntity?>(null)
    val jumpBackIn: StateFlow<HistoryEntity?> = _jumpBackIn.asStateFlow()

    private val _shortcuts = MutableStateFlow<List<HomeShortcut>>(
        listOf(
            HomeShortcut("YouTube", "https://www.youtube.com"),
            HomeShortcut("Wikipedia", "https://www.wikipedia.org"),
            HomeShortcut("Pinterest", "https://www.pinterest.com"),
            HomeShortcut("GitHub", "https://www.github.com"),
            HomeShortcut("Reddit", "https://www.reddit.com"),
            HomeShortcut("Facebook", "https://www.facebook.com")
        )
    )
    val shortcuts: StateFlow<List<HomeShortcut>> = _shortcuts.asStateFlow()

    private val _articles = MutableStateFlow<List<Article>>(
        listOf(
            Article("Figma for Sketch", "Medium", "https://picsum.photos/seed/figma/400/200", "https://www.medium.com"),
            Article("Design Trends 2026", "DesignMilk", "https://picsum.photos/seed/trends/400/200", "https://www.designmilk.com")
        )
    )
    val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    init {
        loadRecentHistory()
    }

    private fun loadRecentHistory() {
        viewModelScope.launch {
            historyDao.getRecentHistory(10).collect { history ->
                _recentHistory.value = history
                _jumpBackIn.value = history.firstOrNull()
            }
        }
    }
}
