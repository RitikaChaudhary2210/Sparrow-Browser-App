package com.example.sparrowbrowser

import android.app.Application
import android.os.Build
import android.webkit.WebView
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SparrowApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val processName = getProcessName()
            if (processName != null && processName != packageName) {
                WebView.setDataDirectorySuffix(processName.substringAfterLast(':'))
            }
        }
    }
}
