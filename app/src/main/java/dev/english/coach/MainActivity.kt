package dev.english.coach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.english.coach.ui.CoachRoot
import dev.english.coach.ui.CoachTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as CoachApp
        setContent { CoachTheme { CoachRoot(app) } }
    }
}
