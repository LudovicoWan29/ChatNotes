package com.chatnotes.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.FOLDER_EMOJI
import com.chatnotes.app.ui.theme.chatColors

@Composable
fun ChatAvatar(
    emoji: String,
    colorSeed: Int,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 48.dp,
    shape: Shape = CircleShape
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.chatColors.iconBackground),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = iconForEmoji(emoji),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

/** Folders are told apart from chats by a rounded square instead of a circle. */
@Composable
fun FolderAvatar(
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 48.dp
) {
    ChatAvatar(
        emoji = FOLDER_EMOJI,
        colorSeed = 0,
        modifier = modifier,
        size = size,
        shape = RoundedCornerShape(size * 0.25f)
    )
}
