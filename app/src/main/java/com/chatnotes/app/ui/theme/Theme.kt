package com.chatnotes.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class ChatNotesColors(
    val topBar: Color,
    val bubbleOutgoing: Color,
    val bubbleIncoming: Color,
    val chatBackground: Color,
    val secondaryText: Color,
    val primaryText: Color
)

private val LocalChatNotesColors = staticCompositionLocalOf {
    ChatNotesColors(
        topBar = LightTopBar,
        bubbleOutgoing = LightBubbleOutgoing,
        bubbleIncoming = LightBubbleIncoming,
        chatBackground = LightBackground,
        secondaryText = LightSecondaryText,
        primaryText = LightPrimaryText
    )
}

val MaterialTheme.chatColors: ChatNotesColors
    @Composable
    get() = LocalChatNotesColors.current

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    background = LightBackground,
    surface = LightSurface,
    onSurface = LightOnSurface
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    background = DarkBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface
)

@Composable
fun ChatNotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val chatColors = if (darkTheme) {
        ChatNotesColors(
            topBar = DarkTopBar,
            bubbleOutgoing = DarkBubbleOutgoing,
            bubbleIncoming = DarkBubbleIncoming,
            chatBackground = DarkBackground,
            secondaryText = DarkSecondaryText,
            primaryText = DarkPrimaryText
        )
    } else {
        ChatNotesColors(
            topBar = LightTopBar,
            bubbleOutgoing = LightBubbleOutgoing,
            bubbleIncoming = LightBubbleIncoming,
            chatBackground = LightBackground,
            secondaryText = LightSecondaryText,
            primaryText = LightPrimaryText
        )
    }

    CompositionLocalProvider(LocalChatNotesColors provides chatColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ChatNotesTypography,
            content = content
        )
    }
}
