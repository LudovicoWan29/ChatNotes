package com.chatnotes.app.backup

import com.chatnotes.app.data.ChatType

/**
 * Best-effort parser for the Markdown produced by MarkdownExporter (also tolerates plain
 * hand-written Markdown). Layout it understands:
 *  - `# Title` - the chat title
 *  - `### text`, `- text`, `- [x] text` or a plain paragraph - a top-level message
 *  - the same bullets indented by two spaces per level - a thread under the previous message
 *  - a line ending in two spaces continues onto the next line (the exporter's line break)
 *  - blank lines and `---` separators are ignored
 * Tables are not supported.
 */
object MarkdownImporter {
    private val titleLine = Regex("""^#\s+(.*)$""")
    private val checkboxLine = Regex("""^(\s*)[-*+] \[([ xX])](?:\s+(.*))?$""")
    private val bulletLine = Regex("""^(\s*)[-*+]\s+(.*)$""")
    private val headingLine = Regex("""^#{2,6}\s+(.*)$""")
    private val separatorLine = Regex("""^\s*([-*_])(\s*\1){2,}\s*$""")

    private class Node(var text: String, val checked: Boolean?) {
        val children = mutableListOf<Node>()
    }

    /** Returns null when the text holds no messages. */
    fun parse(markdown: String, fallbackTitle: String, colorSeed: Int, now: Long): BackupChat? {
        var title: String? = null
        val roots = mutableListOf<Node>()
        val path = mutableListOf<Node>() // path[d] is the latest node at depth d
        var continues = false

        fun add(depth: Int, text: String, checked: Boolean?) {
            val node = Node(text.trim(), checked)
            val d = depth.coerceIn(0, path.size)
            if (d == 0) roots += node else path[d - 1].children += node
            while (path.size > d) path.removeAt(path.lastIndex)
            path += node
        }

        for (line in markdown.lineSequence()) {
            val expanded = line.replace("\t", "  ")
            if (expanded.isBlank() || separatorLine.matches(expanded)) {
                continues = false
                continue
            }
            val ends = expanded.endsWith("  ")
            val checkbox = checkboxLine.matchEntire(expanded)
            val bullet = bulletLine.matchEntire(expanded)
            val heading = headingLine.matchEntire(expanded)
            val titleMatch = titleLine.matchEntire(expanded)
            when {
                titleMatch != null && title == null && roots.isEmpty() -> title = titleMatch.groupValues[1].trim()
                checkbox != null -> add(
                    checkbox.groupValues[1].length / 2,
                    checkbox.groupValues[3],
                    checkbox.groupValues[2].isNotBlank()
                )
                bullet != null -> add(bullet.groupValues[1].length / 2, bullet.groupValues[2], null)
                heading != null -> add(0, heading.groupValues[1], null)
                continues && path.isNotEmpty() -> path.last().text += "\n" + expanded.trim()
                else -> add(0, expanded, null)
            }
            continues = ends
        }

        if (roots.isEmpty()) return null
        return buildChat(
            title = title?.takeIf { it.isNotBlank() } ?: fallbackTitle,
            emoji = "📝",
            colorSeed = colorSeed,
            nodes = roots,
            now = now
        )
    }

    private fun buildChat(title: String, emoji: String, colorSeed: Int, nodes: List<Node>, now: Long): BackupChat {
        val isChecklist = nodes.all { it.checked != null }
        return BackupChat(
            title = title,
            emoji = emoji,
            colorSeed = colorSeed,
            createdAt = now,
            pinned = false,
            type = if (isChecklist) ChatType.CHECKLIST else ChatType.NOTE,
            messages = nodes.map { node ->
                BackupMessage(
                    text = node.text,
                    createdAt = now,
                    editedAt = null,
                    checked = isChecklist && node.checked == true,
                    thread = node.children.takeIf { it.isNotEmpty() }?.let {
                        buildChat(node.text.substringBefore('\n'), emoji, colorSeed, it, now)
                    }
                )
            }
        )
    }
}
