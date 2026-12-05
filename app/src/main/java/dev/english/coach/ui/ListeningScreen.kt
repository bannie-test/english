package dev.english.coach.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.english.coach.CoachApp
import dev.english.coach.ai.CoachClient
import dev.english.coach.ai.Exercises
import dev.english.coach.ai.ListeningExercise
import dev.english.coach.ai.Mode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Listening state survives navigation while the app is alive. */
private object ListeningState {
    var exercise by mutableStateOf<ListeningExercise?>(null)
    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var topic by mutableStateOf("")
    var kind by mutableStateOf(KINDS[0])
    var length by mutableStateOf(LENGTHS[1])
    var showScript by mutableStateOf(false)
    var rate by mutableStateOf(1.0f)
}

private val KINDS = listOf("podcast monologue", "university lecture excerpt", "radio news report", "personal anecdote", "TED-style talk")
private val LENGTHS = listOf("about 150 words (1 min)", "about 350 words (2–3 min)", "about 550 words (4 min)")

@Composable
fun ListeningScreen(app: CoachApp, onBack: () -> Unit) {
    val session = app.sessions.getValue(Mode.LISTENING)
    val scope = rememberCoroutineScope()
    val s = ListeningState

    fun generate() {
        if (app.settings.apiKey.isBlank()) { s.error = "Add your Claude API key in Settings first."; return }
        s.loading = true
        s.error = null
        app.speaker.stop()
        scope.launch {
            try {
                val ex = withContext(Dispatchers.IO) {
                    Exercises.listening(CoachClient(app.settings.apiKey, app.settings.model), s.topic, s.kind, s.length)
                }
                session.reset()
                session.systemExtra = Exercises.listeningContext(ex)
                s.exercise = ex
                s.showScript = false
                s.rate = app.settings.speechRate
                app.speaker.speak(ex.script, app.settings.accent, s.rate)
            } catch (e: Exception) {
                s.error = e.message
            } finally {
                s.loading = false
            }
        }
    }

    ChatScreen(app, session, onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val ex = s.exercise
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (ex == null) "New listening exercise" else "Another exercise", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = s.topic, onValueChange = { s.topic = it },
                        label = { Text("Topic (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    )
                    ChipRow(KINDS, s.kind) { s.kind = it }
                    ChipRow(LENGTHS, s.length) { s.length = it }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = { generate() }, enabled = !s.loading) { Text("Generate & play") }
                        if (s.loading) CircularProgressIndicator(Modifier.padding(start = 12.dp).size(24.dp))
                    }
                    s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }

            if (ex != null) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(ex.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (app.speaker.speaking) {
                                OutlinedButton(onClick = { app.speaker.stop() }) { Icon(AppIcons.Stop, null); Text(" Stop") }
                            } else {
                                Button(onClick = { app.speaker.speak(ex.script, app.settings.accent, s.rate) }) {
                                    Icon(Icons.Filled.PlayArrow, null); Text(" Play")
                                }
                            }
                            TextButton(onClick = { app.speaker.speak(ex.dictation, app.settings.accent, (s.rate * 0.85f)) }) {
                                Text("Dictation clip")
                            }
                        }
                        Text("Speed ${"%.2f".format(s.rate)}×", style = MaterialTheme.typography.labelMedium)
                        Slider(value = s.rate, onValueChange = { s.rate = it }, valueRange = 0.6f..1.4f, steps = 7)
                        SectionTitle("Questions")
                        ex.questions.forEachIndexed { i, q -> Text("${i + 1}. $q") }
                        Text(
                            "Dictation: play the clip and type exactly what you hear.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = { s.showScript = !s.showScript }) {
                            Text(if (s.showScript) "Hide transcript" else "Show transcript")
                        }
                        if (s.showScript) MarkdownText(ex.script)
                        Text(
                            "Type your answers below (e.g. \"1. … 2. … Dictation: …\").",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ChipRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { o -> FilterChip(selected = o == selected, onClick = { onSelect(o) }, label = { Text(o) }) }
    }
}
