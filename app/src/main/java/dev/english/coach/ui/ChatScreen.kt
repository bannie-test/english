package dev.english.coach.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import dev.english.coach.CoachApp
import dev.english.coach.ai.Mode
import dev.english.coach.speech.Listener

private fun starters(mode: Mode): List<Pair<String, String>> = when (mode) {
    Mode.COACH -> listOf(
        "Quiz me on my words" to "Use get_study_words and quiz me on 5 of my deck words: give a sentence with a gap or a definition, one at a time, and wait for my answer.",
        "Near-synonyms" to "Teach me the differences between a set of near-synonyms advanced learners often confuse (pick a set I probably haven't studied). Give examples and a mini quiz.",
        "Idioms for work" to "Teach me 6 natural idioms or phrasal verbs for meetings and negotiations, with realistic examples. Save the best ones to my deck.",
        "Hidden meanings" to "Show me 5 everyday English words with a second meaning most learners miss. Quiz me after.",
        "Sound more native" to "Give me 8 phrases that make spoken English sound more natural and less textbook-like, with when to use each.",
    )
    Mode.WRITING -> listOf(
        "Essay task" to "Give me a C1–C2 argumentative essay task.",
        "Formal email" to "Give me a C1 formal email or letter task with a realistic situation.",
        "Report / proposal" to "Give me a report or proposal writing task at C1–C2 level.",
        "Paraphrase drill" to "Give me 5 sentences to paraphrase in a more sophisticated way. Then check my versions.",
        "Use my words" to "Use get_study_words and give me a short writing task that requires me to use 5 of those words.",
    )
    Mode.READING -> listOf(
        "Economist-style article" to "Give me an Economist-style article on a surprising topic.",
        "Literary fiction" to "Give me a literary fiction excerpt with rich descriptive language.",
        "Science feature" to "Give me a science feature article for an educated general reader.",
        "Opinion column" to "Give me an opinion column with strong rhetoric and irony.",
        "Text with my words" to "Use get_study_words and write a text that naturally uses 6 of those words, then ask questions.",
    )
    Mode.SPEAKING -> listOf(
        "Casual chat" to "Let's have a casual conversation. Start by asking me something interesting.",
        "Debate" to "Let's debate a controversial topic. You pick the topic and take the opposite side to me.",
        "Job interview" to "Interview me for a senior job in my field. Ask one question at a time.",
        "IELTS Part 3" to "Act as an IELTS speaking examiner doing Part 3 discussion questions on an abstract topic.",
        "Tell a story" to "Ask me to tell a story about a challenge I've faced, and push me with follow-up questions.",
    )
    Mode.LISTENING -> emptyList()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(app: CoachApp, session: ChatSession, onBack: () -> Unit, header: (@Composable () -> Unit)? = null) {
    val mode = session.mode
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val listener = remember { Listener(context) }
    DisposableEffect(Unit) { onDispose { listener.stop(); app.speaker.stop() } }

    val speakReply: (String) -> Unit = { reply ->
        if (mode == Mode.SPEAKING && app.settings.autoSpeak) {
            app.speaker.speak(reply.substringBefore("\n---").substringBefore("---"), app.settings.accent, app.settings.speechRate)
        }
    }
    val send: (String) -> Unit = { text -> session.send(text, onReply = speakReply); session.draft = "" }

    val startListening = {
        app.speaker.stop()
        listener.start(app.settings.accent, onResult = { send(it) }, onError = { session.error = it })
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startListening() else session.error = "Microphone permission is needed for speaking practice."
    }

    LaunchedEffect(session.messages.size, session.messages.lastOrNull()?.text?.length) {
        if (session.messages.isNotEmpty()) listState.animateScrollToItem(session.messages.lastIndex + if (header != null) 1 else 0)
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        TopAppBar(
            title = { Text(mode.title) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            actions = {
                if (app.speaker.speaking) IconButton(onClick = { app.speaker.stop() }) { Icon(AppIcons.Stop, "Stop speaking") }
                IconButton(onClick = { session.reset() }) { Icon(Icons.Filled.Refresh, "New conversation") }
            },
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (header != null) item { header() }
            if (session.messages.isEmpty() && header == null) {
                item {
                    Column(Modifier.padding(8.dp)) {
                        Text(mode.subtitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            when (mode) {
                                Mode.WRITING -> "Paste your writing for detailed feedback, or pick a task below."
                                Mode.SPEAKING -> "Tap the mic and speak. Your coach replies out loud and gives short feedback on what you said."
                                Mode.READING -> "Pick a text type. Answer the questions, then get your words saved."
                                else -> "Ask anything, or try a suggestion. Say \"save that word\" to add it to your deck."
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            items(session.messages) { m -> Bubble(app, m, mode) }
            if (session.busy && session.messages.lastOrNull()?.text.isNullOrEmpty()) {
                item { CircularProgressIndicator(Modifier.padding(8.dp).size(24.dp)) }
            }
        }

        session.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
        }

        val chips = starters(mode)
        if (chips.isNotEmpty() && !session.busy) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) { chips.forEach { (label, prompt) -> AssistChip(onClick = { send(prompt) }, label = { Text(label) }) } }
        }

        if (listener.listening) {
            Text(
                listener.partial.ifBlank { "Listening…" },
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = session.draft,
                onValueChange = { session.draft = it },
                modifier = Modifier.weight(1f).heightIn(max = if (mode == Mode.WRITING) 260.dp else 160.dp),
                placeholder = { Text(if (mode == Mode.WRITING) "Paste or write your text…" else "Message your coach…") },
                minLines = if (mode == Mode.WRITING) 3 else 1,
            )
            if (mode == Mode.SPEAKING || mode == Mode.COACH) {
                IconButton(onClick = {
                    if (listener.listening) listener.stop()
                    else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startListening()
                    else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                }) {
                    Icon(if (listener.listening) AppIcons.Stop else AppIcons.Mic, "Speak", tint = MaterialTheme.colorScheme.primary)
                }
            }
            FilledIconButton(
                onClick = { send(session.draft) },
                enabled = !session.busy && session.draft.isNotBlank(),
                colors = IconButtonDefaults.filledIconButtonColors(),
            ) { Icon(Icons.AutoMirrored.Filled.Send, "Send") }
        }
    }
}

@Composable
private fun Bubble(app: CoachApp, m: UiMessage, mode: Mode) {
    val shape = RoundedCornerShape(16.dp)
    Box(Modifier.fillMaxWidth(), contentAlignment = if (m.fromUser) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(
            Modifier
                .widthIn(max = if (m.fromUser) 320.dp else 600.dp)
                .background(
                    if (m.fromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape,
                )
                .padding(12.dp)
        ) {
            if (m.fromUser) {
                Text(m.text, color = MaterialTheme.colorScheme.onPrimaryContainer)
            } else {
                MarkdownText(m.text)
                if (m.text.isNotBlank()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        IconButton(onClick = {
                            val toSpeak = if (mode == Mode.SPEAKING) m.text.substringBefore("---") else m.text
                            app.speaker.speak(toSpeak, app.settings.accent, app.settings.speechRate)
                        }, modifier = Modifier.size(32.dp)) {
                            Icon(AppIcons.VolumeUp, "Read aloud", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
    Spacer(Modifier.padding(2.dp))
}
