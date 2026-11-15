package com.chatnotes.app

import android.app.Application
import com.chatnotes.app.data.AppDatabase
import com.chatnotes.app.repository.NotesRepository

class ChatNotesApp : Application() {

    lateinit var repository: NotesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val db = AppDatabase.getInstance(this)
        repository = NotesRepository(db.chatDao(), db.messageDao(), db.tagDao(), db.tableColumnDao(), db.folderDao(), db,
            defaultTagsSeeded = { prefs.getBoolean(KEY_TAGS_SEEDED, false) },
            markDefaultTagsSeeded = { prefs.edit().putBoolean(KEY_TAGS_SEEDED, true).apply() }
        )
    }

    private companion object {
        const val KEY_TAGS_SEEDED = "default_tags_seeded"
    }
}
