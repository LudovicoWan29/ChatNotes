package com.chatnotes.app.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.chatnotes.app.ui.theme.chatColors
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Predefined tag colors (Material 500-800 shades). */
val TAG_COLOR_PALETTE: List<Int> = listOf(
    0xFFF44336, 0xFFE91E63, 0xFF9C27B0, 0xFF673AB7, 0xFF3F51B5, 0xFF2196F3,
    0xFF039BE5, 0xFF0097A7, 0xFF00897B, 0xFF43A047, 0xFF689F38, 0xFF9E9D24,
    0xFFFBC02D, 0xFFFFA000, 0xFFFB8C00, 0xFFFF5722, 0xFF795548, 0xFF607D8B
).map { it.toInt() }

/** "Palette" / "Custom" color picker. [onPick] receives the chosen ARGB color. */
@Composable
fun ColorPickerDialog(initialColor: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    var color by remember { mutableIntStateOf(initialColor) }
    var tab by remember { mutableIntStateOf(if (initialColor in TAG_COLOR_PALETTE) 0 else 1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Color", fontWeight = FontWeight.Medium) },
        text = {
            Column {
                TabRow(selectedTabIndex = tab, containerColor = Color.Transparent) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Palette") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Custom") })
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (tab == 0) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(48.dp),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(220.dp)
                    ) {
                        items(TAG_COLOR_PALETTE) { c ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(c), CircleShape)
                                    .clickable { color = c },
                                contentAlignment = Alignment.Center
                            ) {
                                if (c == color) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = if (Color(c).luminance() > 0.5f) Color.Black else Color.White
                                    )
                                }
                            }
                        }
                    }
                } else {
                    CustomColorPicker(color = color, onColorChange = { color = it })
                }
            }
        },
        confirmButton = { DialogConfirmButton(onClick = { onPick(color) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

private fun hexOf(argb: Int) = (argb and 0xFFFFFF).toString(16).padStart(6, '0').uppercase()

/** Hue ring with a saturation/value square inside, plus a hex field. */
@Composable
private fun CustomColorPicker(color: Int, onColorChange: (Int) -> Unit) {
    val initial = remember { FloatArray(3).also { AndroidColor.colorToHSV(color, it) } }
    var hue by remember { mutableFloatStateOf(initial[0]) }
    var sat by remember { mutableFloatStateOf(initial[1]) }
    var value by remember { mutableFloatStateOf(initial[2]) }
    var hex by remember { mutableStateOf(hexOf(color)) }

    fun emit() {
        val c = AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))
        hex = hexOf(c)
        onColorChange(c)
    }

    val ringSize = 230.dp
    val stroke = 22.dp
    val squareSize = 130.dp

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(ringSize)) {
            Canvas(
                modifier = Modifier
                    .size(ringSize)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            fun update(p: Offset) {
                                val c = Offset(size.width / 2f, size.height / 2f)
                                val deg = Math.toDegrees(atan2((p.y - c.y).toDouble(), (p.x - c.x).toDouble())).toFloat()
                                hue = (deg + 360f) % 360f
                                emit()
                            }
                            update(down.position)
                            drag(down.id) { change -> update(change.position); change.consume() }
                        }
                    }
            ) {
                val strokePx = stroke.toPx()
                val radius = size.minDimension / 2f - strokePx / 2f
                val colors = (0..12).map { Color(AndroidColor.HSVToColor(floatArrayOf(it * 30f, 1f, 1f))) }
                drawCircle(
                    brush = Brush.sweepGradient(colors, center),
                    radius = radius,
                    style = Stroke(width = strokePx)
                )
                val rad = Math.toRadians(hue.toDouble())
                val thumb = Offset(center.x + radius * cos(rad).toFloat(), center.y + radius * sin(rad).toFloat())
                drawCircle(Color.White, radius = strokePx / 2f + 2f, center = thumb, style = Stroke(width = 4f))
                drawCircle(
                    Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f))),
                    radius = strokePx / 2f - 1f,
                    center = thumb
                )
            }
            Canvas(
                modifier = Modifier
                    .size(squareSize)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            fun update(p: Offset) {
                                sat = (p.x / size.width).coerceIn(0f, 1f)
                                value = 1f - (p.y / size.height).coerceIn(0f, 1f)
                                emit()
                            }
                            update(down.position)
                            drag(down.id) { change -> update(change.position); change.consume() }
                        }
                    }
            ) {
                val pure = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                drawRect(Brush.horizontalGradient(listOf(Color.White, pure)), size = size)
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)), size = size)
                val t = Offset(sat * size.width, (1f - value) * size.height)
                drawCircle(Color.White, radius = 9f, center = t, style = Stroke(width = 4f))
                drawCircle(Color.Black, radius = 11f, center = t, style = Stroke(width = 1.5f))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))), CircleShape)
                    .border(1.dp, MaterialTheme.chatColors.secondaryText, CircleShape)
            )
            Spacer(modifier = Modifier.width(16.dp))
            OutlinedTextField(
                value = hex,
                onValueChange = { input ->
                    val clean = input.filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }.take(6).uppercase()
                    hex = clean
                    if (clean.length == 6) {
                        val c = (0xFF000000 or clean.toLong(16)).toInt()
                        val hsv = FloatArray(3).also { AndroidColor.colorToHSV(c, it) }
                        hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                        onColorChange(c)
                    }
                },
                prefix = { Text("#") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.weight(1f)
            )
        }
    }
}
