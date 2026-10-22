package com.chatnotes.app.ui

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Hands raw text off to Android's share sheet (any app that accepts plain
 * text - messaging apps, email, etc.) rather than saving a file.
 */
@Composable
fun rememberShareTextLauncher(): (String) -> Unit {
    val context = LocalContext.current
    return { content ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(sendIntent, null))
    }
}
