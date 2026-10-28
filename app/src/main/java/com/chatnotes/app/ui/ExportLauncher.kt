package com.chatnotes.app.ui

import android.net.Uri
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
 * Lets the user pick where to save a generated file (Markdown, plain text, or
 * a JSON backup) via the system document picker (Storage Access Framework) -
 * no storage permissions and no network access needed, keeping the app fully
 * offline.
 *
 * Note: ActivityResultContracts.CreateDocument bakes its MIME type in at
 * registration time, not per-call. Using a single launcher with a mismatched
 * generic MIME type (e.g. "text/plain" for a ".md" file) makes the system
 * "Save As" picker force-append the MIME's canonical extension, producing
 * double extensions like ".md.txt". So we register one launcher per MIME type
 * and pick the matching one per request instead.
 */
@Composable
fun rememberFileExportLauncher(): (ExportRequest) -> Unit {
    val context = LocalContext.current
    var pendingContent by remember { mutableStateOf<String?>(null) }

    val writeContent: (Uri?) -> Unit = { uri ->
        val content = pendingContent
        pendingContent = null
        if (uri != null && content != null) {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray())
            }
        }
    }

    val markdownLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri -> writeContent(uri) }

    val plainTextLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri -> writeContent(uri) }

    val jsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> writeContent(uri) }

    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> writeContent(uri) }

    return { request ->
        pendingContent = request.content
        val launcher = when (request.mimeType) {
            "text/markdown" -> markdownLauncher
            "application/json" -> jsonLauncher
            "text/csv" -> csvLauncher
            else -> plainTextLauncher
        }
        launcher.launch(request.fileName)
    }
}
