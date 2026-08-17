package com.dhidroid.dhidroidbrowser.browser.tabs

import com.dhidroid.dhidroidbrowser.data.database.TabDao
import com.dhidroid.dhidroidbrowser.data.database.TabEntity
import kotlinx.coroutines.flow.Flow

class TabRepository(private val tabDao: TabDao) {
    fun getAllTabs(): Flow<List<TabEntity>> = tabDao.getAllTabs()

    suspend fun insertTab(tab: TabEntity) {
        tabDao.insertTab(tab)
    }

    suspend fun insertTabs(tabs: List<TabEntity>) {
        tabDao.insertTabs(tabs)
    }

    suspend fun deleteTab(id: String) {
        tabDao.deleteTab(id)
    }
}
