package com.chatnotes.app.ui.about

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chatnotes.app.ui.theme.chatColors

private data class LibraryCredit(
    val name: String,
    val author: String,
    val url: String,
    val license: String
)

private val USED_LIBRARIES = listOf(
    LibraryCredit(
        name = "swipe",
        author = "Saket Narayan",
        url = "https://github.com/saket/swipe",
        license = "Apache License 2.0"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit, onShowIntro: () -> Unit = {}) {
    val uriHandler = LocalUriHandler.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.chatColors.topBar,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Chat Notes", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Offline chat-style notes to yourself.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.chatColors.secondaryText
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Show the intro again",
                color = MaterialTheme.chatColors.primary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable { onShowIntro() }
                    .padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text("Open-source libraries used", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            USED_LIBRARIES.forEach { credit ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { uriHandler.openUri(credit.url) }
                        .padding(vertical = 8.dp)
                ) {
                    Text(credit.name, fontWeight = FontWeight.Medium)
                    Text(
                        text = "by ${credit.author} — ${credit.license}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.chatColors.secondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Thanks to the maintainers of these projects for making them freely available.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.chatColors.secondaryText
            )
        }
    }
}
