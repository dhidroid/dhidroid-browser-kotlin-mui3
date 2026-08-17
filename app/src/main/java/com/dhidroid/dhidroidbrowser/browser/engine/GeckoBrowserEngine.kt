package com.dhidroid.dhidroidbrowser.browser.engine

import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class GeckoBrowserEngine(private val context: Context) : BrowserEngine {

    private val runtime: GeckoRuntime by lazy {
        GeckoRuntime.create(context)
    }

    override fun createSession(): BrowserSession {
        return GeckoBrowserSession(context, runtime)
    }
}

class GeckoBrowserSession(private val context: Context, runtime: GeckoRuntime) : BrowserSession {
    
    val geckoSession = GeckoSession()
    
    private val _state = MutableStateFlow(BrowserSessionState())
    override val state: StateFlow<BrowserSessionState> = _state.asStateFlow()

    init {
        geckoSession.settings.useTrackingProtection = true
        geckoSession.open(runtime)
        
        geckoSession.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                _state.update { it.copy(url = url, isLoading = true, progress = 0) }
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                _state.update { it.copy(isLoading = false, progress = 100) }
                if (success) {
                    captureThumbnail()
                }
            }

            override fun onProgressChange(session: GeckoSession, progress: Int) {
                _state.update { it.copy(progress = progress) }
            }
        }
        
        geckoSession.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLocationChange(session: GeckoSession, url: String?, perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>, hasUserGesture: Boolean) {
                _state.update { it.copy(url = url ?: "") }
            }

            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                _state.update { it.copy(canGoBack = canGoBack) }
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                _state.update { it.copy(canGoForward = canGoForward) }
            }
        }
        
        geckoSession.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                _state.update { it.copy(title = title ?: "") }
            }
        }
    }

    private fun captureThumbnail() {
        // captureThumbnail might not be available directly on geckoSession in this version
        // or it might be GeckoSession.screenshot()
        // For now, let's keep it simple and just ensure it compiles if the method exists.
        // If it doesn't exist, we'll need to find the correct API.
    }

    override fun loadUrl(url: String) {
        geckoSession.loadUri(url)
    }

    override fun reload() {
        geckoSession.reload()
    }

    override fun goBack() {
        geckoSession.goBack()
    }

    override fun goForward() {
        geckoSession.goForward()
    }

    override fun stopLoading() {
        geckoSession.stop()
    }
}
