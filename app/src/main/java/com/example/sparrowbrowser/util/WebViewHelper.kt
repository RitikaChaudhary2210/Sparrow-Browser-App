package com.example.sparrowbrowser.util

import android.content.Context
import android.os.Build
import android.view.ContextThemeWrapper
import android.view.View
import android.view.ViewTreeObserver
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import com.example.sparrowbrowser.R

object WebViewHelper {

    fun createBrowserWebView(context: Context): WebView {
        val themedContext = ContextThemeWrapper(context, R.style.Theme_SparrowBrowser)
        val webView = WebView(themedContext).apply {
            setBackgroundColor(android.graphics.Color.WHITE)
            isFocusable = true
            isFocusableInTouchMode = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            configureSettings(settings)
        }
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }
        return webView
    }

    fun configureWebView(webView: WebView) {
        webView.apply {
            setBackgroundColor(android.graphics.Color.WHITE)
            isFocusable = true
            isFocusableInTouchMode = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            configureSettings(settings)
        }
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }
    }

    fun configureSettings(settings: WebSettings) {
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            setSupportZoom(true)
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            cacheMode = WebSettings.LOAD_DEFAULT
            mediaPlaybackRequiresUserGesture = false
            loadsImagesAutomatically = true
            blockNetworkImage = false
            blockNetworkLoads = false
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(false)
            allowContentAccess = true
            userAgentString = buildBrowserUserAgent(userAgentString)
        }
    }

    fun buildBrowserUserAgent(defaultUserAgent: String): String {
        var userAgent = defaultUserAgent
            .replace("; wv", "")
            .replace(Regex("Version/\\d+(\\.\\d+)*\\s"), "")

        if (!userAgent.contains("Chrome/")) {
            val androidRelease = Build.VERSION.RELEASE
            userAgent =
                "Mozilla/5.0 (Linux; Android $androidRelease; Mobile) " +
                    "AppleWebKit/537.36 (KHTML, like Gecko) " +
                    "Chrome/131.0.0.0 Mobile Safari/537.36"
        }
        return userAgent
    }

    fun loadUrlWhenReady(webView: WebView, container: View, url: String) {
        fun performLoad() {
            webView.visibility = View.VISIBLE
            webView.requestLayout()
            webView.loadUrl(url)
        }

        if (container.width > 0 && container.height > 0) {
            webView.post { performLoad() }
            return
        }

        container.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                if (container.width > 0 && container.height > 0) {
                    container.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    performLoad()
                }
            }
        })
        container.visibility = View.VISIBLE
        container.requestLayout()
    }
}
