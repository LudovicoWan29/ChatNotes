package com.chatnotes.app

import android.app.Application
import com.chatnotes.app.data.AppDatabase
import com.chatnotes.app.repository.NotesRepository

class ChatNotesApp : Application() {

    lateinit var repository: NotesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getInstance(this)
        repository = NotesRepository(db.chatDao(), db.messageDao(), db.tagDao(), db.tableColumnDao(), db.folderDao(), db)
    }
}
