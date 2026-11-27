package com.chatnotes.app.ui.about

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chatnotes.app.BuildConfig

private const val SOURCE_URL = "https://github.com/LudovicoWan29/ChatNotes"
private const val ISSUES_URL = "$SOURCE_URL/issues"
private const val SUPPORT_EMAIL = "ludo.wan.dev@gmail.com"
private const val LICENSE_NAME = "GNU GPL v3.0 only"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onShowIntro: () -> Unit = {},
    onOpenLicense: () -> Unit = {},
    onOpenLibraries: () -> Unit = {}
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var showReportDialog by remember { mutableStateOf(false) }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report a problem", fontWeight = FontWeight.Bold) },
            text = { Text("How would you like to report it?") },
            confirmButton = {
                TextButton(onClick = {
                    showReportDialog = false
                    uriHandler.openUri(ISSUES_URL)
                }) { Text("GitHub issues", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showReportDialog = false
                    val body = buildString {
                        appendLine()
                        appendLine()
                        appendLine("---")
                        appendLine("App: Chat Notes v${BuildConfig.VERSION_NAME}")
                        append("Device: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})")
                    }
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                        putExtra(Intent.EXTRA_SUBJECT, "Chat Notes: problem report")
                        putExtra(Intent.EXTRA_TEXT, body)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "No email app found", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Email", fontWeight = FontWeight.Bold) }
            }
        )
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AboutTopBar(title = "About Chat Notes", onBack = onBack, scrollBehavior = scrollBehavior) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            GroupHeader("Basic info")
            GroupCard {
                InfoDetailRow(title = "App name", value = "Chat Notes")
                RowDivider()
                InfoDetailRow(title = "Version", value = "v${BuildConfig.VERSION_NAME}")
                RowDivider()
                InfoDetailRow(title = "License", value = LICENSE_NAME)
                RowDivider()
                InfoDetailRow(
                    title = "Source code",
                    value = SOURCE_URL.removePrefix("https://"),
                    onClick = { uriHandler.openUri(SOURCE_URL) }
                )
            }

            GroupHeader("Links")
            GroupCard(bottomPadding = 32) {
                LinkRow(Icons.Default.Code, "View on GitHub") { uriHandler.openUri(SOURCE_URL) }
                RowDivider()
                LinkRow(Icons.Default.BugReport, "Report a problem") { showReportDialog = true }
                RowDivider()
                LinkRow(Icons.Default.Description, "App License", onOpenLicense)
                RowDivider()
                LinkRow(Icons.Default.Info, "Open-source libraries", onOpenLibraries)
                RowDivider()
                LinkRow(Icons.Default.PlayCircle, "Show the intro again", onShowIntro)
            }
        }
    }
}
