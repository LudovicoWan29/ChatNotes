package com.chatnotes.app.ui.intro

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chatnotes.app.ui.theme.chatColors

/** First-launch welcome. [onStartDemo] opens the guided demo; [onSkip] closes the intro. */
@Composable
fun IntroScreen(onStartDemo: () -> Unit, onSkip: () -> Unit) {
    BackHandler(onBack = onSkip)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onSkip) { Text("Skip", color = MaterialTheme.chatColors.secondaryText) }
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Buy flowers for Sunday", "Idea: a weekend trip to the lake", "Call the dentist").forEach {
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.chatColors.bubbleOutgoing,
                                RoundedCornerShape(12.dp, 2.dp, 12.dp, 12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(it, color = MaterialTheme.chatColors.primaryText, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Notes, as a chat with yourself",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.chatColors.primaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Every note is a conversation: write a line, send it, and it becomes a message. " +
                    "Everything stays on your device.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.chatColors.secondaryText,
                textAlign = TextAlign.Center
            )
        }

        StepDots(current = 0, modifier = Modifier.align(Alignment.CenterHorizontally))
        Button(
            onClick = onStartDemo,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.chatColors.primary,
                contentColor = Color.White
            )
        ) { Text("See how it works") }
    }
}
