package com.chatnotes.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.chatnotes.app.ui.components.DialogConfirmButton
import com.chatnotes.app.ui.theme.AvatarPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.chatnotes.app.navigation.ChatNotesNavHost
import com.chatnotes.app.ui.intro.DemoScreen
import com.chatnotes.app.ui.intro.IntroPreferences
import com.chatnotes.app.ui.intro.IntroScreen
import com.chatnotes.app.ui.theme.ChatNotesTheme
import com.chatnotes.app.ui.theme.ThemePreferences

class MainActivity : ComponentActivity() {
    /** Text of a JSON file opened with this app, waiting for the user to confirm the import. */
    private var incomingFile by mutableStateOf<String?>(null)

    private fun handleIncoming(intent: Intent?) {
        val uri: Uri = when (intent?.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> if (Build.VERSION.SDK_INT >= 33) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            else -> null
        } ?: return
        lifecycleScope.launch {
            val text = withContext(Dispatchers.IO) {
                try {
                    contentResolver.openInputStream(uri)?.use { it.bufferedReader().readText() }
                } catch (e: Exception) {
                    null
                }
            }
            if (text == null) {
                Toast.makeText(this@MainActivity, "Couldn't read that file", Toast.LENGTH_SHORT).show()
            } else {
                incomingFile = text
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncoming(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) handleIncoming(intent)

        val repository = (application as ChatNotesApp).repository
        val themePreferences = ThemePreferences(this)
        val introPreferences = IntroPreferences(this)

        setContent {
            val systemDarkTheme = isSystemInDarkTheme()
            var isDarkTheme by remember {
                mutableStateOf(themePreferences.isDarkMode(systemDefault = systemDarkTheme))
            }

            // 0 = none, 1 = welcome, 2 = guided demo
            var introStage by rememberSaveable { mutableStateOf(if (introPreferences.isSeen()) 0 else 1) }

            ChatNotesTheme(darkTheme = isDarkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ChatNotesNavHost(
                        onShowIntro = { introStage = 1 },
                        repository = repository,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            isDarkTheme = !isDarkTheme
                            themePreferences.setDarkMode(isDarkTheme)
                        }
                    )
                    val finishIntro = {
                        introPreferences.markSeen()
                        introStage = 0
                    }
                    incomingFile?.let { content ->
                        AlertDialog(
                            onDismissRequest = { incomingFile = null },
                            title = { Text("Import this file?") },
                            text = { Text("Its notes are added to your chats. Chats that already exist with the same name and type are skipped.") },
                            confirmButton = {
                                DialogConfirmButton(onClick = {
                                    incomingFile = null
                                    lifecycleScope.launch {
                                        val msg = try {
                                            val r = repository.importChatContent(content, Random.nextInt(AvatarPalette.size))
                                            "Imported ${r.imported} chat${if (r.imported == 1) "" else "s"}" +
                                                if (r.skipped > 0) ", skipped ${r.skipped}" else ""
                                        } catch (e: Exception) {
                                            "Couldn't read that file"
                                        }
                                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }) { Text("Import") }
                            },
                            dismissButton = { TextButton(onClick = { incomingFile = null }) { Text("Cancel") } }
                        )
                    }
                    when (introStage) {
                        1 -> IntroScreen(onStartDemo = { introStage = 2 }, onSkip = finishIntro)
                        2 -> DemoScreen(onBack = { introStage = 1 }, onFinish = finishIntro)
                    }
                }
            }
        }
    }
}
