package com.chatnotes.app

import android.os.Bundle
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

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
                    when (introStage) {
                        1 -> IntroScreen(onStartDemo = { introStage = 2 }, onSkip = finishIntro)
                        2 -> DemoScreen(onFinish = finishIntro)
                    }
                }
            }
        }
    }
}
