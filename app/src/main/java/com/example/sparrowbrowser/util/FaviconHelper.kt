package com.example.sparrowbrowser.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.net.URL

object FaviconHelper {

    fun faviconUrl(domain: String): String {
        return "https://www.google.com/s2/favicons?domain=$domain&sz=32"
    }

    fun loadFromDomain(domain: String, callback: (Bitmap?) -> Unit) {
        Thread {
            val bitmap = try {
                URL(faviconUrl(domain)).openStream().use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } catch (_: Exception) {
                null
            }
            callback(bitmap)
        }.start()
    }
}
