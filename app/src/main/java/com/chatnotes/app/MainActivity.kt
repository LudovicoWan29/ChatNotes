package com.chatnotes.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.chatnotes.app.navigation.ChatNotesNavHost
import com.chatnotes.app.ui.theme.ChatNotesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as ChatNotesApp).repository

        setContent {
            ChatNotesTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ChatNotesNavHost(repository = repository)
                }
            }
        }
    }
}
