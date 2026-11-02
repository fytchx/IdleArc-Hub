package com.xfytch.ialauncher

import android.app.Application
import android.webkit.WebView

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        val suffix = Application.getProcessName().substringAfter(':', "")
        if (suffix.startsWith("acct")) {
            // Must happen before any WebView is created in this process.
            // Gives each alt its own cookies, localStorage, IndexedDB and cache.
            WebView.setDataDirectorySuffix(suffix)
        } else {
            Timers.ensureChannel(this)
        }
    }
}
