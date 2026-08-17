package com.dhidroid.dhidroidbrowser.browser.tabs

import com.dhidroid.dhidroidbrowser.browser.engine.BrowserSession

data class BrowserTab(
    val id: String,
    val session: BrowserSession,
    val isPrivate: Boolean = false
)
