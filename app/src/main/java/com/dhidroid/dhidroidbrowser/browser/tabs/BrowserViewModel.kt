package com.dhidroid.dhidroidbrowser.browser.tabs

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dhidroid.dhidroidbrowser.browser.engine.BrowserEngine
import com.dhidroid.dhidroidbrowser.browser.engine.GeckoBrowserEngine
import com.dhidroid.dhidroidbrowser.data.database.AppDatabase
import com.dhidroid.dhidroidbrowser.data.database.HistoryDao
import com.dhidroid.dhidroidbrowser.data.database.HistoryEntity
import com.dhidroid.dhidroidbrowser.data.database.TabEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val tabRepository: TabRepository
    private val browserEngine: BrowserEngine
    private val historyDao: HistoryDao

    private val _tabs = MutableStateFlow<List<BrowserTab>>(emptyList())
    val tabs: StateFlow<List<BrowserTab>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow<String?>(null)
    val activeTabId: StateFlow<String?> = _activeTabId.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        tabRepository = TabRepository(database.tabDao())
        historyDao = database.historyDao()
        browserEngine = GeckoBrowserEngine(application)

        loadTabs()
    }

    private fun loadTabs() {
        viewModelScope.launch {
            val savedTabs = tabRepository.getAllTabs().first()
            if (savedTabs.isEmpty()) {
                createNewTab("https://www.mozilla.org")
            } else {
                val restoredTabs = savedTabs.map { entity ->
                    val session = browserEngine.createSession()
                    session.loadUrl(entity.url)
                    val tab = BrowserTab(
                        id = entity.id,
                        session = session,
                        isPrivate = entity.isPrivate
                    )
                    
                    if (!tab.isPrivate) {
                        viewModelScope.launch {
                            var lastUrl = ""
                            tab.session.state.collect { state ->
                                if (!state.isLoading && state.url.isNotEmpty() && state.url != "about:blank" && state.url != lastUrl) {
                                    lastUrl = state.url
                                    historyDao.insert(HistoryEntity(url = state.url, title = state.title))
                                }
                            }
                        }
                    }
                    tab
                }
                _tabs.value = restoredTabs
                _activeTabId.value = restoredTabs.first().id
            }
        }
    }

    fun createNewTab(url: String = "about:blank", isPrivate: Boolean = false) {
        val session = browserEngine.createSession()
        if (url != "about:blank") {
            session.loadUrl(url)
        }
        val tab = BrowserTab(
            id = UUID.randomUUID().toString(),
            session = session,
            isPrivate = isPrivate
        )
        
        // Record history when page finishes loading
        if (!isPrivate) {
            viewModelScope.launch {
                var lastUrl = ""
                tab.session.state.collect { state ->
                    if (!state.isLoading && state.url.isNotEmpty() && state.url != "about:blank" && state.url != lastUrl) {
                        lastUrl = state.url
                        historyDao.insert(HistoryEntity(url = state.url, title = state.title))
                    }
                }
            }
        }

        val currentList = _tabs.value.toMutableList()
        currentList.add(tab)
        _tabs.value = currentList
        _activeTabId.value = tab.id

        saveTabs()
    }

    fun selectTab(id: String) {
        _activeTabId.value = id
        saveTabs()
    }

    fun closeTab(id: String) {
        val currentList = _tabs.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == id }
        if (index != -1) {
            val tab = currentList.removeAt(index)
            // session.stop() or clean up could happen here
            
            _tabs.value = currentList
            
            if (_activeTabId.value == id) {
                if (currentList.isNotEmpty()) {
                    val newIndex = index.coerceAtMost(currentList.lastIndex)
                    _activeTabId.value = currentList[newIndex].id
                } else {
                    createNewTab()
                }
            }
            
            viewModelScope.launch {
                tabRepository.deleteTab(id)
            }
            saveTabs()
        }
    }

    private fun saveTabs() {
        viewModelScope.launch {
            val entities = _tabs.value.mapIndexed { index, tab ->
                val state = tab.session.state.value
                TabEntity(
                    id = tab.id,
                    url = state.url.ifEmpty { "about:blank" },
                    title = state.title.ifEmpty { "New Tab" },
                    isPrivate = tab.isPrivate,
                    orderIndex = index
                )
            }
            tabRepository.insertTabs(entities)
        }
    }
}
