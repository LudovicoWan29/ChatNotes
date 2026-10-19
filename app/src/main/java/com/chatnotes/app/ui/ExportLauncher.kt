package com.chatnotes.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.chatnotes.app.export.ExportRequest

/**
 * Lets the user pick where to save a generated markdown file via the system
 * document picker (Storage Access Framework) - no storage permissions and no
 * network access needed, keeping the app fully offline.
 */
@Composable
fun rememberMarkdownExportLauncher(): (ExportRequest) -> Unit {
    val context = LocalContext.current
    var pendingContent by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        val content = pendingContent
        pendingContent = null
        if (uri != null && content != null) {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray())
            }
        }
    }

    return { request ->
        pendingContent = request.content
        launcher.launch(request.fileName)
    }
}
