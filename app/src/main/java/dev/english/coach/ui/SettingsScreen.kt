package dev.english.coach.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import dev.english.coach.BuildConfig
import dev.english.coach.CoachApp
import dev.english.coach.ai.CoachModel
import dev.english.coach.update.Release
import dev.english.coach.update.Updater
import kotlinx.coroutines.launch

private val ACCENTS = listOf("en-GB" to "British", "en-US" to "American", "en-AU" to "Australian", "en-IN" to "Indian")

@Composable
fun SettingsScreen(app: CoachApp, onUpdateFound: (Release) -> Unit) {
    val s = app.settings
    val scope = rememberCoroutineScope()
    var keyDraft by remember { mutableStateOf(s.apiKey) }
    var showKey by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf<String?>(null) }
    var notesVersion by remember { mutableIntStateOf(0) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitle("Claude API key")
        Text(
            "Stored only on this phone. Create one at console.anthropic.com → API keys. Usage is billed to your Anthropic account.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = keyDraft, onValueChange = { keyDraft = it }, singleLine = true,
            label = { Text("sk-ant-…") }, modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
        )
        Row {
            Button(onClick = { s.updateApiKey(keyDraft) }, enabled = keyDraft.trim() != s.apiKey) { Text("Save key") }
            TextButton(onClick = { showKey = !showKey }) { Text(if (showKey) "Hide" else "Show") }
        }

        HorizontalDivider()
        SectionTitle("Model")
        CoachModel.entries.forEach { m ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = s.model == m, onClick = { s.updateModel(m) })
                Text(m.label)
            }
        }

        HorizontalDivider()
        SectionTitle("Flashcards")
        Text("New words per day: ${s.newCardsPerDay}")
        Slider(value = s.newCardsPerDay.toFloat(), onValueChange = { s.updateNewCardsPerDay(it.toInt()) }, valueRange = 0f..40f, steps = 39)

        HorizontalDivider()
        SectionTitle("Voice")
        ChipRow(ACCENTS.map { it.second }, ACCENTS.first { it.first == s.accent }.second) { label ->
            s.updateAccent(ACCENTS.first { it.second == label }.first)
        }
        Text("Speech rate: ${"%.2f".format(s.speechRate)}×")
        Slider(value = s.speechRate, onValueChange = { s.updateSpeechRate(it) }, valueRange = 0.6f..1.4f, steps = 7)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Speak replies in Speaking mode", modifier = Modifier.weight(1f))
            Switch(checked = s.autoSpeak, onCheckedChange = { s.updateAutoSpeak(it) })
        }
        OutlinedButton(onClick = { app.speaker.speak("Notwithstanding the weather, the meeting went ahead as planned.", s.accent, s.speechRate) }) {
            Text("Test voice")
        }
        Text(
            "More voices: Android Settings → Text-to-speech → install voice data (Google Speech Services gives the best quality).",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        HorizontalDivider()
        SectionTitle("About you")
        OutlinedTextField(
            value = s.nativeLanguage, onValueChange = { s.updateNativeLanguage(it) }, singleLine = true,
            label = { Text("Native language (optional)") }, modifier = Modifier.fillMaxWidth(),
        )
        Text("What the coach remembers about you:", style = MaterialTheme.typography.labelLarge)
        val notes = remember(notesVersion) { app.repo.notes() }
        if (notes.isEmpty()) Text("Nothing yet — the coach saves notes about recurring mistakes as you practise.", style = MaterialTheme.typography.bodySmall)
        notes.forEachIndexed { i, n ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("• $n", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                IconButton(onClick = { app.repo.deleteNote(i); notesVersion++ }) { Icon(Icons.Filled.Delete, "Delete note") }
            }
        }

        HorizontalDivider()
        SectionTitle("App version ${BuildConfig.VERSION_NAME}")
        Button(onClick = {
            updateStatus = "Checking…"
            scope.launch {
                val r = runCatching { Updater.latest() }.getOrNull()
                updateStatus = when {
                    r == null -> "Couldn't reach GitHub releases."
                    Updater.isNewer(r) -> { onUpdateFound(r); "Update v${r.versionCode} found." }
                    else -> "You're on the latest version."
                }
            }
        }) { Text("Check for updates") }
        updateStatus?.let { Text(it) }
    }
}
