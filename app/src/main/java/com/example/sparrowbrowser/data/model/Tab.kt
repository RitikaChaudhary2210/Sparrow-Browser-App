package com.example.sparrowbrowser.data.model

import android.graphics.Bitmap
import com.example.sparrowbrowser.util.UrlUtils
import android.os.Bundle

data class Tab(
    val id: Long,
    var url: String = "",
    var title: String = "New Tab",
    var isLoading: Boolean = false,
    var loadProgress: Int = 0,
    var hasError: Boolean = false,
    var favicon: Bitmap? = null,
    var thumbnail: Bitmap? = null,
    var scrollY: Int = 0,
    var webViewState: Bundle? = null,
    var forwardUrl: String = "",
    var forwardTitle: String = "",
    var forwardFavicon: Bitmap? = null,
    var forwardScrollY: Int = 0
) {
    val isStartPage: Boolean
        get() = url.isBlank()

    val hasForwardPage: Boolean
        get() = forwardUrl.isNotBlank()

    val displayUrl: String
        get() = if (url.isBlank()) "" else UrlUtils.getDisplayUrl(url)
}
