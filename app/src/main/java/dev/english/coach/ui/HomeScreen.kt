package dev.english.coach.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.english.coach.CoachApp
import dev.english.coach.ai.Mode
import dev.english.coach.data.Flashcard
import dev.english.coach.update.Release
import java.time.LocalTime

@Composable
fun HomeScreen(app: CoachApp, nav: NavHostController, update: Release?, onUpdate: (Release?) -> Unit) {
    var due by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var today by remember { mutableStateOf(app.repo.todayLog()) }
    var wordOfDay by remember { mutableStateOf<Flashcard?>(null) }
    LaunchedEffect(Unit) {
        due = app.repo.dueCount(app.settings.newCardsPerDay)
        streak = app.repo.streak()
        today = app.repo.todayLog()
        val cards = app.repo.cards()
        if (cards.isNotEmpty()) wordOfDay = cards[(Flashcard.today() % cards.size).toInt()]
    }
    val greeting = when (LocalTime.now().hour) { in 5..11 -> "Good morning"; in 12..17 -> "Good afternoon"; else -> "Good evening" }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(greeting, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            if (streak > 0) "🔥 $streak-day streak · ${today.reviews} reviews · ${today.practice} practice turns today"
            else "Start a streak today.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (app.settings.apiKey.isBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Add your Claude API key", fontWeight = FontWeight.Bold)
                    Text("The AI coach needs it. Flashcards work without it.")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { nav.openTab("settings") }) { Text("Open Settings") }
                }
            }
        }

        Card(Modifier.fillMaxWidth().clickable { nav.openTab("cards") }) {
            Column(Modifier.padding(16.dp)) {
                Text("Words to review", style = MaterialTheme.typography.titleMedium)
                Text("$due", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                Text(if (due == 0) "All done for today 🎉" else "Tap to start reviewing")
            }
        }

        wordOfDay?.let { w ->
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Word of the day · ${w.tag}", style = MaterialTheme.typography.labelMedium)
                    Text(w.word, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${w.partOfSpeech} — ${w.definition}")
                    if (w.note.isNotBlank()) Text(w.note, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }

        Text("Practice", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
        Mode.entries.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { m ->
                    OutlinedButton(onClick = { nav.openMode(m) }, modifier = Modifier.weight(1f).height(56.dp)) { Text(m.title) }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (update != null) {
            Button(onClick = { onUpdate(update) }, modifier = Modifier.fillMaxWidth()) { Text("Install update v${update.versionCode}") }
        }
    }
}

@Composable
fun PracticeScreen(nav: NavHostController) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Practice with your coach", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Mode.entries.forEach { m ->
            Card(Modifier.fillMaxWidth().clickable { nav.openMode(m) }) {
                Column(Modifier.padding(16.dp)) {
                    Text(m.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(m.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
