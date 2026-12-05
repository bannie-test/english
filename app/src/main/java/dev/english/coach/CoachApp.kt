package dev.english.coach

import android.app.Application
import dev.english.coach.ai.Mode
import dev.english.coach.data.Repository
import dev.english.coach.data.Settings
import dev.english.coach.speech.Speaker
import dev.english.coach.ui.ChatSession

class CoachApp : Application() {
    lateinit var repo: Repository
        private set
    lateinit var settings: Settings
        private set
    lateinit var speaker: Speaker
        private set

    /** One conversation per practice mode, kept while the app is alive. */
    val sessions: Map<Mode, ChatSession> by lazy { Mode.entries.associateWith { ChatSession(it, this) } }

    override fun onCreate() {
        super.onCreate()
        repo = Repository(filesDir)
        settings = Settings(this)
        speaker = Speaker(this)
    }
}
