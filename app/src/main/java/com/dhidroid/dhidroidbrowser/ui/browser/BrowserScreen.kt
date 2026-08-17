package com.dhidroid.dhidroidbrowser.ui.browser

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.dhidroid.dhidroidbrowser.browser.engine.GeckoBrowserSession
import com.dhidroid.dhidroidbrowser.browser.tabs.BrowserViewModel
import com.dhidroid.dhidroidbrowser.ui.components.BrowserToolbar
import org.mozilla.geckoview.GeckoView

@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    onAddBookmark: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTabId by viewModel.activeTabId.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val activeTab = tabs.find { it.id == activeTabId }

    Column(modifier = modifier.fillMaxSize()) {
        if (activeTab != null) {
            val session = activeTab.session
            val state by session.state.collectAsState()

            BrowserToolbar(
                state = state,
                onUrlSubmitted = { session.loadUrl(it) },
                onGoBack = { session.goBack() },
                onGoForward = { session.goForward() },
                onReload = { session.reload() },
                onStopLoading = { session.stopLoading() },
                onAddBookmark = onAddBookmark
            )

            AndroidView(
                factory = { ctx ->
                    GeckoView(ctx).apply {
                        if (session is GeckoBrowserSession) {
                            setSession(session.geckoSession)
                        }
                    }
                },
                update = { geckoView ->
                    if (session is GeckoBrowserSession) {
                        geckoView.setSession(session.geckoSession)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
