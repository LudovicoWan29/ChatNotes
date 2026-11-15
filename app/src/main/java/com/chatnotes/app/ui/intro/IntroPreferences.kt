package com.chatnotes.app.ui.intro

import android.content.Context

class IntroPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("intro_prefs", Context.MODE_PRIVATE)

    fun isSeen(): Boolean = prefs.getBoolean(KEY_SEEN, false)

    fun markSeen() {
        prefs.edit().putBoolean(KEY_SEEN, true).apply()
    }

    private companion object {
        const val KEY_SEEN = "intro_seen"
    }
}
