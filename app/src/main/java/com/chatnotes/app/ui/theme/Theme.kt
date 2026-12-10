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
    val primaryText: Color,
    val placeholder: Color,
    val iconBackground: Color,
    val avatarIcon: Color,
    val primary: Color
)

private val LocalChatNotesColors = staticCompositionLocalOf {
    ChatNotesColors(
        topBar = LightTopBar,
        bubbleOutgoing = LightBubbleOutgoing,
        bubbleIncoming = LightBubbleIncoming,
        chatBackground = LightBackground,
        secondaryText = LightSecondaryText,
        primaryText = LightPrimaryText,
        placeholder = LightPlaceholder,
        iconBackground = LightIconBackground,
        avatarIcon = LightAvatarIcon,
        primary = LightPrimary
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
    onSurface = LightOnSurface,
    onSurfaceVariant = LightOnSurfaceVariant
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    background = DarkBackground,
    surface = DarkSurface,
    onSurfaceVariant = DarkOnSurfaceVariant,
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
            primaryText = DarkPrimaryText,
            placeholder = DarkPlaceholder,
            iconBackground = DarkIconBackground,
            avatarIcon = DarkAvatarIcon,
            primary = DarkPrimary
        )
    } else {
        ChatNotesColors(
            topBar = LightTopBar,
            bubbleOutgoing = LightBubbleOutgoing,
            bubbleIncoming = LightBubbleIncoming,
            chatBackground = LightBackground,
            secondaryText = LightSecondaryText,
            primaryText = LightPrimaryText,
            placeholder = LightPlaceholder,
            iconBackground = LightIconBackground,
            avatarIcon = LightAvatarIcon,
            primary = LightPrimary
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
