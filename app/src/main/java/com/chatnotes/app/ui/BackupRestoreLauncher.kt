package com.chatnotes.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Lets the user pick a previously-saved backup JSON file via the system
 * document picker, reads its raw text, and hands it to [onContentRead].
 */
@Composable
fun rememberBackupRestoreLauncher(onContentRead: (String) -> Unit): () -> Unit {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                onContentRead(stream.bufferedReader().readText())
            }
        }
    }

    return { launcher.launch(arrayOf("application/json")) }
}

/**
 * Like [rememberBackupRestoreLauncher], but for importing a single chat: accepts a JSON export
 * or a Markdown file. Markdown has no reliable MIME type across file managers, so any file is
 * selectable and the content is sniffed by the caller.
 */
@Composable
fun rememberChatImportLauncher(onContentRead: (String) -> Unit): () -> Unit {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                onContentRead(stream.bufferedReader().readText())
            }
        }
    }

    return { launcher.launch(arrayOf("application/json", "text/markdown", "text/plain", "application/octet-stream")) }
}
