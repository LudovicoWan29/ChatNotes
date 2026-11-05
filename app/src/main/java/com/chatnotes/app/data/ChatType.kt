package com.chatnotes.app.data

import com.chatnotes.app.BuildConfig

object ChatType {
    const val NOTE = "NOTE"
    const val CHECKLIST = "CHECKLIST"
    const val TABLE = "TABLE"

    /** Tables are hidden in release builds until a future release; debug builds still have them. */
    val TABLES_ENABLED: Boolean = BuildConfig.DEBUG
}
