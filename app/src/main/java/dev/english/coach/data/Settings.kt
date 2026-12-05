package dev.english.coach.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.english.coach.ai.CoachModel

/** Private app preferences (stored only on this phone; backups are disabled in the manifest). */
class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var apiKey by mutableStateOf(prefs.getString("api_key", "") ?: "")
        private set
    var model by mutableStateOf(CoachModel.fromId(prefs.getString("model", null)))
        private set
    var newCardsPerDay by mutableStateOf(prefs.getInt("new_per_day", 10))
        private set
    var nativeLanguage by mutableStateOf(prefs.getString("native_language", "") ?: "")
        private set
    var accent by mutableStateOf(prefs.getString("accent", "en-GB") ?: "en-GB")
        private set
    var speechRate by mutableStateOf(prefs.getFloat("speech_rate", 1.0f))
        private set
    var autoSpeak by mutableStateOf(prefs.getBoolean("auto_speak", true))
        private set

    fun updateApiKey(v: String) { apiKey = v.trim(); prefs.edit().putString("api_key", apiKey).apply() }
    fun updateModel(v: CoachModel) { model = v; prefs.edit().putString("model", v.id).apply() }
    fun updateNewCardsPerDay(v: Int) { newCardsPerDay = v; prefs.edit().putInt("new_per_day", v).apply() }
    fun updateNativeLanguage(v: String) { nativeLanguage = v; prefs.edit().putString("native_language", v).apply() }
    fun updateAccent(v: String) { accent = v; prefs.edit().putString("accent", v).apply() }
    fun updateSpeechRate(v: Float) { speechRate = v; prefs.edit().putFloat("speech_rate", v).apply() }
    fun updateAutoSpeak(v: Boolean) { autoSpeak = v; prefs.edit().putBoolean("auto_speak", v).apply() }
}
