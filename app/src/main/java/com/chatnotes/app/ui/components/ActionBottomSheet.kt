package com.chatnotes.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chatnotes.app.ui.theme.chatColors

/** One entry of an [ActionBottomSheet]; [danger] draws it in the error colour. */
data class SheetAction(
    val icon: ImageVector,
    val label: String,
    val sub: String? = null,
    val danger: Boolean = false,
    val onClick: () -> Unit
)

/** Bottom-sheet menu: a bold title, then one row per action with its icon (like the web app's long-press menu). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionBottomSheet(
    title: String,
    actions: List<SheetAction>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.chatColors.primaryText,
                maxLines = 2,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            actions.forEach { action ->
                val color = if (action.danger) MaterialTheme.colorScheme.error else MaterialTheme.chatColors.primaryText
                val iconColor = if (action.danger) MaterialTheme.colorScheme.error else MaterialTheme.chatColors.secondaryText
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDismiss(); action.onClick() }
                        .padding(horizontal = 20.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = action.icon, contentDescription = null, tint = iconColor)
                    Spacer(modifier = Modifier.width(18.dp))
                    Column {
                        Text(text = action.label, color = color)
                        action.sub?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.chatColors.secondaryText
                            )
                        }
                    }
                }
            }
        }
    }
}
