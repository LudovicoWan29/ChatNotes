package com.chatnotes.app.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import com.chatnotes.app.util.URL_TAG

/**
 * Text whose links open on tap. Taps elsewhere, and long presses anywhere (even on a link), are
 * forwarded so the surrounding bubble keeps its own behavior (thread, context menu).
 */
@Composable
fun LinkText(
    text: AnnotatedString,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    textDecoration: TextDecoration? = null,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {}
) {
    val uriHandler = LocalUriHandler.current
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = text,
        style = style,
        color = color,
        textDecoration = textDecoration,
        onTextLayout = { layout = it },
        modifier = modifier.pointerInput(text) {
            detectTapGestures(
                onLongPress = { onLongClick() },
                onTap = { pos ->
                    val offset = layout?.getOffsetForPosition(pos)
                    val url = offset?.let { text.getStringAnnotations(URL_TAG, it, it).firstOrNull()?.item }
                    if (url != null) {
                        runCatching { uriHandler.openUri(url) }
                    } else {
                        onClick()
                    }
                }
            )
        }
    )
}
