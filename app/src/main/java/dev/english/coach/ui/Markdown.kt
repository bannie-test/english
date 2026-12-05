package dev.english.coach.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Minimal Markdown renderer: headings, bullets, numbered lists, dividers, **bold**, *italic*, `code`. */
@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    val accent = MaterialTheme.colorScheme.primary
    SelectionContainer(modifier) {
        Column {
            text.lines().forEach { raw ->
                val line = raw.trimEnd()
                val t = line.trimStart()
                when {
                    t.isEmpty() -> Spacer(Modifier.height(6.dp))
                    t == "---" || t == "***" -> HorizontalDivider(Modifier.padding(vertical = 6.dp))
                    t.startsWith("#") -> {
                        val level = t.takeWhile { it == '#' }.length
                        Text(
                            inline(t.drop(level).trim(), accent),
                            style = if (level <= 2) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                        )
                    }
                    t.startsWith("- ") || t.startsWith("* ") || t.startsWith("• ") -> {
                        val indent = (line.length - t.length) / 2
                        Row(Modifier.padding(start = (indent * 12).dp, top = 1.dp, bottom = 1.dp)) {
                            Text("•", color = accent)
                            Spacer(Modifier.width(8.dp))
                            Text(inline(t.drop(2), accent), color = color, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Regex("^\\d+[.)] ").containsMatchIn(t) -> {
                        val num = t.substringBefore(' ')
                        Row(Modifier.padding(vertical = 1.dp)) {
                            Text(num, color = accent, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Text(inline(t.substringAfter(' '), accent), color = color, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    t.startsWith(">") -> Text(
                        inline(t.drop(1).trim(), accent), color = color, fontStyle = FontStyle.Italic,
                        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 12.dp),
                    )
                    else -> Text(inline(t, accent), color = color, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

private fun inline(s: String, accent: Color): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < s.length) {
        when {
            s.startsWith("**", i) -> {
                val end = s.indexOf("**", i + 2)
                if (end > i) { pushStyle(SpanStyle(fontWeight = FontWeight.Bold)); append(s.substring(i + 2, end)); pop(); i = end + 2 } else { append("**"); i += 2 }
            }
            s[i] == '`' -> {
                val end = s.indexOf('`', i + 1)
                if (end > i) { pushStyle(SpanStyle(fontFamily = FontFamily.Monospace, color = accent)); append(s.substring(i + 1, end)); pop(); i = end + 1 } else { append('`'); i++ }
            }
            (s[i] == '*' || s[i] == '_') && i + 1 < s.length && s[i + 1] != ' ' && (i == 0 || !s[i - 1].isLetterOrDigit()) -> {
                val end = s.indexOf(s[i], i + 1)
                if (end > i + 1) { pushStyle(SpanStyle(fontStyle = FontStyle.Italic)); append(s.substring(i + 1, end)); pop(); i = end + 1 } else { append(s[i]); i++ }
            }
            else -> { append(s[i]); i++ }
        }
    }
}
