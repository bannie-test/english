package dev.english.coach.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.anthropic.models.beta.messages.BetaMessageParam
import dev.english.coach.CoachApp
import dev.english.coach.ai.CoachClient
import dev.english.coach.ai.CoachTools
import dev.english.coach.ai.Mode
import dev.english.coach.ai.Prompts
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UiMessage(val fromUser: Boolean, text: String) {
    var text by mutableStateOf(text)
}

/** One conversation with the coach in a given mode. Survives navigation. */
class ChatSession(val mode: Mode, private val app: CoachApp) {
    val messages = mutableStateListOf<UiMessage>()
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
    var draft by mutableStateOf("")

    /** Extra system context (e.g. the hidden listening script). */
    var systemExtra: String = ""

    private val history = mutableListOf<BetaMessageParam>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null

    fun send(text: String, onReply: (String) -> Unit = {}) {
        val clean = text.trim()
        if (clean.isEmpty() || busy) return
        val key = app.settings.apiKey
        if (key.isBlank()) {
            error = "Add your Claude API key in Settings first."
            return
        }
        error = null
        messages += UiMessage(true, clean)
        val reply = UiMessage(false, "")
        messages += reply
        busy = true
        val checkpoint = history.size
        history += BetaMessageParam.ofUser(clean)
        val system = Prompts.system(mode, app.repo.notes(), app.settings.nativeLanguage) + systemExtra
        val client = CoachClient(key, app.settings.model)
        job = scope.launch {
            try {
                val final = withContext(Dispatchers.IO) {
                    client.runTurn(system, history, CoachTools(app.repo)) { reply.text = it }
                }
                if (final.isBlank()) reply.text = "_(No reply)_"
                app.repo.logActivity(practice = 1)
                onReply(final)
            } catch (e: Exception) {
                // Roll back so the conversation stays valid for the next attempt.
                while (history.size > checkpoint) history.removeAt(history.lastIndex)
                messages.remove(reply)
                error = e.message ?: e.toString()
            } finally {
                busy = false
            }
        }
    }

    fun reset() {
        job?.cancel()
        history.clear()
        messages.clear()
        error = null
        busy = false
        draft = ""
    }
}
