package com.dhidroid.dhidroidbrowser.browser.engine

import kotlinx.coroutines.flow.StateFlow

interface BrowserEngine {
    fun createSession(): BrowserSession
}

interface BrowserSession {
    val state: StateFlow<BrowserSessionState>
    fun loadUrl(url: String)
    fun reload()
    fun goBack()
    fun goForward()
    fun stopLoading()
}

data class BrowserSessionState(
    val url: String = "",
    val title: String = "",
    val progress: Int = 0,
    val isLoading: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val faviconUrl: String? = null,
    val thumbnailPath: String? = null
)
