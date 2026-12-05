package dev.english.coach.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.english.coach.CoachApp
import dev.english.coach.ai.Mode
import dev.english.coach.update.Release
import dev.english.coach.update.Updater
import kotlinx.coroutines.launch

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "Home", Icons.Filled.Home),
    Tab("cards", "Words", AppIcons.Cards),
    Tab("practice", "Practice", AppIcons.School),
    Tab("settings", "Settings", Icons.Filled.Settings),
)

fun NavHostController.openTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

fun NavHostController.openMode(mode: Mode) =
    navigate(if (mode == Mode.LISTENING) "listening" else "chat/${mode.name}")

@Composable
fun CoachRoot(app: CoachApp) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination?.route
    var update by remember { mutableStateOf<Release?>(null) }

    LaunchedEffect(Unit) {
        update = runCatching { Updater.latest() }.getOrNull()?.takeIf { Updater.isNewer(it) }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = current == tab.route,
                        onClick = { nav.openTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { HomeScreen(app, nav, update) { update = it } }
            composable("cards") { CardsScreen(app, nav) }
            composable("practice") { PracticeScreen(nav) }
            composable("chat/{mode}") { back ->
                val mode = Mode.valueOf(back.arguments?.getString("mode") ?: Mode.COACH.name)
                ChatScreen(app, app.sessions.getValue(mode), onBack = { nav.popBackStack() })
            }
            composable("listening") { ListeningScreen(app, onBack = { nav.popBackStack() }) }
            composable("settings") { SettingsScreen(app) { update = it } }
        }
    }

    update?.let { r -> UpdateDialog(r, onDismiss = { update = null }) }
}

@Composable
fun UpdateDialog(release: Release, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var progress by remember { mutableStateOf<Float?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = { if (progress == null) onDismiss() },
        title = { Text("Update available") },
        text = {
            androidx.compose.foundation.layout.Column {
                Text("Version ${release.versionCode} is ready.")
                if (release.notes.isNotBlank()) Text(release.notes.take(400), modifier = Modifier.padding(top = 8.dp))
                progress?.let { LinearProgressIndicator(progress = { it }, modifier = Modifier.padding(top = 12.dp)) }
                error?.let { Text(it, modifier = Modifier.padding(top = 8.dp)) }
            }
        },
        confirmButton = {
            TextButton(enabled = progress == null, onClick = {
                scope.launch {
                    try {
                        progress = 0f
                        val apk = Updater.download(context, release) { progress = it }
                        progress = null
                        if (!Updater.install(context, apk)) {
                            error = "Allow \"Install unknown apps\" for English Coach, then tap Update again."
                        }
                    } catch (e: Exception) {
                        progress = null
                        error = e.message
                    }
                }
            }) { Text("Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = progress == null) { Text("Later") } },
    )
}

