package com.chatnotes.app.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration

private val LINK_REGEX = Regex("""\[([^\[\]\n]+)]\((https?://[^)\s]+)\)|https?://[^\s<>]+""")
private val WHOLE_URL_REGEX = Regex("""https?://\S+""")
const val URL_TAG = "URL"
private const val MIN_PASTED_URL_LENGTH = 10
private const val TRAILING_PUNCTUATION = ".,;:!?)]}'\""

/** Markdown `[label](url)` links and bare http(s) URLs become tappable, underlined links. */
fun linkifiedText(text: String, linkColor: Color): AnnotatedString {
    if ("http" !in text) return AnnotatedString(text)
    val style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)
    return buildAnnotatedString {
        var last = 0
        for (match in LINK_REGEX.findAll(text)) {
            val label: String
            val url: String
            var end = match.range.last + 1
            if (match.groupValues[1].isNotEmpty()) {
                label = match.groupValues[1]
                url = match.groupValues[2]
            } else {
                var raw = match.value
                while (raw.isNotEmpty() && raw.last() in TRAILING_PUNCTUATION) raw = raw.dropLast(1)
                end = match.range.first + raw.length
                label = raw
                url = raw
            }
            append(text.substring(last, match.range.first))
            pushStringAnnotation(URL_TAG, url)
            pushStyle(style)
            append(label)
            pop()
            pop()
            last = end
        }
        append(text.substring(last))
    }
}

/** A URL that was just inserted into the text (e.g. pasted): where it sits, and the URL itself. */
data class PastedUrl(val start: Int, val end: Int, val url: String)

/** Returns the inserted chunk of [new] (relative to [old]) when it is, as a whole, an http(s) URL. */
fun detectPastedUrl(old: String, new: String): PastedUrl? {
    if (new.length - old.length < MIN_PASTED_URL_LENGTH) return null
    var prefix = 0
    val maxPrefix = minOf(old.length, new.length)
    while (prefix < maxPrefix && old[prefix] == new[prefix]) prefix++
    var suffix = 0
    val maxSuffix = old.length - prefix
    while (suffix < maxSuffix && old[old.length - 1 - suffix] == new[new.length - 1 - suffix]) suffix++
    val start = prefix
    val end = new.length - suffix
    val inserted = new.substring(start, end)
    val url = inserted.trim()
    if (!WHOLE_URL_REGEX.matches(url)) return null
    val trimmedStart = start + (inserted.length - inserted.trimStart().length)
    return PastedUrl(trimmedStart, trimmedStart + url.length, url)
}

/** Replaces the pasted URL with `[label](url)`; a blank label leaves the plain URL. */
fun applyLink(text: String, pasted: PastedUrl, label: String, url: String): String {
    val cleanLabel = label.trim().replace("[", "(").replace("]", ")")
    val cleanUrl = url.trim()
    if (pasted.end > text.length) return text
    val replacement = if (cleanLabel.isEmpty()) cleanUrl else "[$cleanLabel]($cleanUrl)"
    return text.replaceRange(pasted.start, pasted.end, replacement)
}
