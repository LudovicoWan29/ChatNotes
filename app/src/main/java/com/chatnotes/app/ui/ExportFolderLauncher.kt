package com.chatnotes.app.ui

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.chatnotes.app.export.ExportRequest

@Composable
fun rememberMarkdownFolderExportLauncher(): (List<ExportRequest>) -> Unit {
    val context = LocalContext.current
    var pendingFiles by remember { mutableStateOf<List<ExportRequest>>(emptyList()) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        val files = pendingFiles
        pendingFiles = emptyList()
        if (treeUri != null) {
            writeFilesIntoTree(context, treeUri, files)
        }
    }

    return { files ->
        pendingFiles = files
        launcher.launch(null)
    }
}

private fun writeFilesIntoTree(context: Context, treeUri: Uri, files: List<ExportRequest>) {
    val parentDocumentUri = DocumentsContract.buildDocumentUriUsingTree(
        treeUri,
        DocumentsContract.getTreeDocumentId(treeUri)
    )
    files.forEach { request ->
        val fileUri = DocumentsContract.createDocument(
            context.contentResolver,
            parentDocumentUri,
            request.mimeType,
            request.fileName
        )
        fileUri?.let { uri ->
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(request.content.toByteArray())
            }
        }
    }
}
