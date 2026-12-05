package dev.english.coach.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.english.coach.CoachApp
import dev.english.coach.ai.CoachClient
import dev.english.coach.ai.Exercises
import dev.english.coach.ai.Mode
import dev.english.coach.data.Flashcard
import dev.english.coach.data.Grade
import dev.english.coach.data.Srs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CardsScreen(app: CoachApp, nav: NavHostController) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = tab) {
            listOf("Review", "My deck", "New words").forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
            }
        }
        when (tab) {
            0 -> ReviewTab(app, nav)
            1 -> DeckTab(app, nav)
            else -> GenerateTab(app)
        }
    }
}

private fun askCoach(app: CoachApp, nav: NavHostController, card: Flashcard) {
    val session = app.sessions.getValue(Mode.COACH)
    session.send(
        "Teach me the word \"${card.word}\" (${card.partOfSpeech}) in depth: all its important senses, " +
            "especially any I might overlook, register, collocations, word family, and 4 natural examples. " +
            "Then give me 3 gap-fill sentences to test myself."
    )
    nav.openMode(Mode.COACH)
}

@Composable
private fun ReviewTab(app: CoachApp, nav: NavHostController) {
    val queue = remember { mutableStateListOf<Flashcard>().apply { addAll(app.repo.reviewQueue(app.settings.newCardsPerDay)) } }
    var revealed by remember { mutableStateOf(false) }
    var done by remember { mutableIntStateOf(0) }
    val card = queue.firstOrNull()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("${queue.size} left · $done reviewed", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (card == null) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎉", style = MaterialTheme.typography.displayMedium)
                    Text("Nothing due right now.", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Come back tomorrow, raise \"new words per day\" in Settings, or add new words in the New words tab.",
                        textAlign = TextAlign.Center,
                    )
                }
            }
            return@Column
        }

        Card(
            Modifier.fillMaxWidth().heightIn(min = 280.dp).animateContentSize().clickable { revealed = true },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        (if (card.isNew) "NEW · " else "") + card.tag,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { app.speaker.speak(card.word, app.settings.accent, 0.9f) }) {
                        Icon(AppIcons.VolumeUp, "Pronounce")
                    }
                }
                Text(card.word, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Text(card.partOfSpeech, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!revealed) {
                    Spacer(Modifier.height(24.dp))
                    Text(
                        "Think: what does it mean? Can you use it in a sentence?\nTap to reveal.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(card.definition, style = MaterialTheme.typography.titleMedium)
                    if (card.example.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("“${card.example}”", fontStyle = FontStyle.Italic, modifier = Modifier.weight(1f))
                            IconButton(onClick = { app.speaker.speak(card.example, app.settings.accent, app.settings.speechRate) }) {
                                Icon(AppIcons.VolumeUp, "Read example", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    if (card.note.isNotBlank()) {
                        Text("💡 ${card.note}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        if (revealed) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Grade.entries.forEach { g ->
                    val colors = when (g) {
                        Grade.AGAIN -> ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        Grade.GOOD -> ButtonDefaults.buttonColors()
                        else -> ButtonDefaults.filledTonalButtonColors()
                    }
                    Button(
                        onClick = {
                            app.repo.introduce(card, g)
                            queue.removeAt(0)
                            if (g == Grade.AGAIN) {
                                // Show it again later in this session.
                                app.repo.cards().firstOrNull { it.id == card.id }?.let { queue.add(minOf(3, queue.size), it) }
                            }
                            done++
                            revealed = false
                        },
                        colors = colors,
                        modifier = Modifier.weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(g.name.lowercase().replaceFirstChar { it.uppercase() })
                            Text(Srs.preview(card, g), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            OutlinedButton(onClick = { askCoach(app, nav, card) }, modifier = Modifier.fillMaxWidth()) {
                Text("Ask the coach about \"${card.word}\"")
            }
        } else {
            FilledTonalButton(onClick = { revealed = true }, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Show answer") }
        }
    }
}

@Composable
private fun DeckTab(app: CoachApp, nav: NavHostController) {
    var query by remember { mutableStateOf("") }
    var version by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf<String?>(null) }
    var adding by remember { mutableStateOf(false) }
    val cards = remember(version, query) {
        app.repo.cards().filter {
            query.isBlank() || it.word.contains(query, true) || it.definition.contains(query, true) || it.tag.contains(query, true)
        }
    }
    val today = Flashcard.today()

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                label = { Text("Search ${app.repo.cards().size} words") }, modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { adding = true }) { Icon(Icons.Filled.Add, "Add word") }
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            items(cards, key = { it.id }) { c ->
                Card(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { expanded = if (expanded == c.id) null else c.id },
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(c.word, fontWeight = FontWeight.Bold)
                                Text(
                                    "${c.tag} · " + when {
                                        c.isNew -> "new"
                                        c.due <= today -> "due"
                                        else -> "in ${c.due - today}d"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { app.speaker.speak(c.word, app.settings.accent, 0.9f) }) { Icon(AppIcons.VolumeUp, "Pronounce") }
                        }
                        if (expanded == c.id) {
                            Text("${c.partOfSpeech} — ${c.definition}")
                            if (c.example.isNotBlank()) Text("“${c.example}”", fontStyle = FontStyle.Italic)
                            if (c.note.isNotBlank()) Text("💡 ${c.note}", color = MaterialTheme.colorScheme.primary)
                            Row {
                                TextButton(onClick = { askCoach(app, nav, c) }) { Text("Ask coach") }
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { app.repo.delete(c); version++ }) { Icon(Icons.Filled.Delete, "Delete") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (adding) AddWordDialog(app, onDismiss = { adding = false }, onAdded = { version++; adding = false })
}

@Composable
private fun AddWordDialog(app: CoachApp, onDismiss: () -> Unit, onAdded: () -> Unit) {
    var word by remember { mutableStateOf("") }
    var definition by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a word") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(word, { word = it }, label = { Text("Word or phrase") }, singleLine = true)
                OutlinedTextField(definition, { definition = it }, label = { Text("Meaning (leave empty for AI)") })
                OutlinedTextField(example, { example = it }, label = { Text("Example (optional)") })
                if (loading) CircularProgressIndicator(Modifier.size(24.dp))
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = word.isNotBlank() && !loading, onClick = {
                if (definition.isNotBlank()) {
                    app.repo.addCards(listOf(Flashcard.new(word.trim(), "", definition.trim(), example.trim(), "", "Mine")))
                    onAdded()
                } else if (app.settings.apiKey.isBlank()) {
                    error = "Add an API key in Settings to let the AI fill this in."
                } else {
                    loading = true
                    scope.launch {
                        try {
                            val cards = withContext(Dispatchers.IO) {
                                Exercises.cardPack(
                                    CoachClient(app.settings.apiKey, app.settings.model), 1,
                                    "exactly this word or phrase: \"${word.trim()}\"" + (if (example.isNotBlank()) " as used in: \"$example\"" else ""),
                                    "the given word — if it has an overlooked meaning, explain that in the note", emptyList(),
                                )
                            }
                            if (app.repo.addCards(cards.map { it.copy(tag = "Mine") }).isEmpty()) error = "Already in your deck." else onAdded()
                        } catch (e: Exception) {
                            error = e.message
                        } finally {
                            loading = false
                        }
                    }
                }
            }) { Text(if (definition.isBlank()) "Add with AI" else "Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

private val PACK_KINDS = listOf(
    "common words with overlooked or surprising meanings",
    "C1 vocabulary",
    "C2 vocabulary",
    "advanced idioms and phrasal verbs",
    "academic and professional vocabulary",
    "commonly confused words (false friends, near-synonyms)",
)

@Composable
private fun GenerateTab(app: CoachApp) {
    var kind by rememberSaveable { mutableStateOf(PACK_KINDS[0]) }
    var theme by rememberSaveable { mutableStateOf("") }
    var count by rememberSaveable { mutableStateOf(10f) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val preview = remember { mutableStateListOf<Flashcard>() }
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Let the AI pick new words for you", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        ChipRow(PACK_KINDS, kind) { kind = it }
        OutlinedTextField(theme, { theme = it }, label = { Text("Theme (optional) — e.g. business, emotions, law") }, modifier = Modifier.fillMaxWidth())
        Text("${count.toInt()} words")
        Slider(value = count, onValueChange = { count = it }, valueRange = 5f..20f, steps = 14)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(enabled = !loading, onClick = {
                if (app.settings.apiKey.isBlank()) { error = "Add your Claude API key in Settings first."; return@Button }
                loading = true
                error = null
                scope.launch {
                    try {
                        val cards = withContext(Dispatchers.IO) {
                            Exercises.cardPack(
                                CoachClient(app.settings.apiKey, app.settings.model), count.toInt(), theme, kind,
                                app.repo.cards().map { it.word },
                            )
                        }
                        preview.clear()
                        preview.addAll(cards)
                    } catch (e: Exception) {
                        error = e.message
                    } finally {
                        loading = false
                    }
                }
            }) { Text("Generate") }
            if (loading) CircularProgressIndicator(Modifier.padding(start = 12.dp).size(24.dp))
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (preview.isNotEmpty()) {
            Button(onClick = {
                val added = app.repo.addCards(preview.toList())
                error = "Added ${added.size} new word(s) to your deck."
                preview.clear()
            }, modifier = Modifier.fillMaxWidth()) { Text("Add all ${preview.size} to my deck") }
            preview.toList().forEach { c ->
                Card(Modifier.fillMaxWidth()) {
                    Box {
                        Column(Modifier.padding(12.dp)) {
                            Text("${c.word}  ·  ${c.partOfSpeech}", fontWeight = FontWeight.Bold)
                            Text(c.definition)
                            if (c.example.isNotBlank()) Text("“${c.example}”", fontStyle = FontStyle.Italic)
                            if (c.note.isNotBlank()) Text("💡 ${c.note}", color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { preview.remove(c) }, modifier = Modifier.align(Alignment.TopEnd)) {
                            Icon(Icons.Filled.Delete, "Remove")
                        }
                    }
                }
            }
        }
    }
}
