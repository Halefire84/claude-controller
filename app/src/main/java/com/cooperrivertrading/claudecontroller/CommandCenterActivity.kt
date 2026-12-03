package com.cooperrivertrading.claudecontroller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val CRTCBlack = Color(0xFF101210)
private val CRTCSurface = Color(0xFF1B201C)
private val CRTCLime = Color(0xFFB7F34A)
private val CRTCText = Color(0xFFF3F5F1)
private val CRTCMuted = Color(0xFFA8B0A5)

class CommandCenterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = CRTCLime,
                    onPrimary = CRTCBlack,
                    background = CRTCBlack,
                    surface = CRTCSurface,
                    onSurface = CRTCText,
                    secondary = CRTCLime
                )
            ) {
                Surface(Modifier.fillMaxSize(), color = CRTCBlack) {
                    CommandCenterApp()
                }
            }
        }
    }
}

private val destinations = listOf(
    "Home", "Work", "Factory", "AI", "Sites", "Team", "More"
)

@Composable
private fun CommandCenterApp() {
    var selected by remember { mutableIntStateOf(0) }
    var showConnection by remember { mutableStateOf(false) }
    Scaffold(
        containerColor = CRTCBlack,
        bottomBar = {
            NavigationBar(containerColor = CRTCSurface) {
                destinations.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Text(label.take(1), fontWeight = FontWeight.Bold) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        if (showConnection) {
            ConnectionSetup(
                modifier = Modifier.padding(padding),
                onBack = { showConnection = false }
            )
        } else {
            when (selected) {
                0 -> HomeScreen(Modifier.padding(padding), onConnect = { showConnection = true })
                1 -> ModuleScreen("Work Desk", "Projects, assigned tasks, deadlines, files and activity.")
                2 -> ModuleScreen("Factory Control", "Worker pools, queues, runbooks, schedules, approvals and execution history.")
                3 -> ModuleScreen("AI Workbench", "Local and approved cloud providers, task routing, prompts and usage.")
                4 -> ModuleScreen("Website Studio", "Site projects, page content, previews, quality checks and publishing gates.")
                5 -> ModuleScreen("Employee Portal", "Invitations, assigned work, onboarding, training and team permissions.")
                else -> MoreScreen()
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, onConnect: () -> Unit) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("CRTC", color = CRTCLime, fontWeight = FontWeight.Black)
            Text("COMMAND CENTER", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("One workspace. Your whole operation.", color = CRTCMuted)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = CRTCSurface)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Backend connection", fontWeight = FontWeight.Bold)
                    Text("Not connected", color = CRTCLime)
                    Text(
                        "This build contains the native app shell. Live sign-in, employee data and pipeline actions activate after the authenticated CRTC gateway is deployed.",
                        color = CRTCMuted
                    )
                    Button(onClick = onConnect) { Text("Connection settings") }
                }
            }
        }
        item { Text("WORKSPACES", color = CRTCLime, fontWeight = FontWeight.Bold) }
        items(listOf(
            "Work Desk" to "Projects, tasks and handoffs",
            "Factory" to "Pipelines, workers and runbooks",
            "AI Workbench" to "Local-first model routing",
            "Website Studio" to "Build, review and publish sites",
            "Employee Portal" to "Assigned work and training",
            "Research & Products" to "Research, roadmap and releases"
        )) { (title, subtitle) ->
            Card(colors = CardDefaults.cardColors(containerColor = CRTCSurface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(title, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, color = CRTCMuted)
                }
            }
        }
    }
}

@Composable
private fun ModuleScreen(title: String, description: String) {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("CRTC COMMAND CENTER", color = CRTCLime, fontWeight = FontWeight.Bold)
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(description, color = CRTCMuted)
        Card(colors = CardDefaults.cardColors(containerColor = CRTCSurface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Module foundation", fontWeight = FontWeight.Bold)
                Text("Navigation and module entry are in place. Live records and controls require the secured backend API; this screen does not simulate successful operations.", color = CRTCMuted)
            }
        }
    }
}

@Composable
private fun MoreScreen() {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("MORE", color = CRTCLime, fontWeight = FontWeight.Bold) }
        items(listOf(
            "CRM & Sales", "Communications", "Documents & Knowledge",
            "Finance & Admin", "Research & Product Lab", "App & Release Studio",
            "Integrations", "Analytics & Reports", "Security & Audit", "Settings & Help"
        )) { label ->
            Card(colors = CardDefaults.cardColors(containerColor = CRTCSurface)) {
                Text(label, Modifier.fillMaxWidth().padding(16.dp), fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun ConnectionSetup(modifier: Modifier = Modifier, onBack: () -> Unit) {
    var gateway by remember { mutableStateOf("https://") }
    Column(
        modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("SECURE CONNECTION", color = CRTCLime, fontWeight = FontWeight.Bold)
        Text("Connect to CRTC", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("The app will connect to one authenticated gateway. Employees will not need API keys, SSH access or separate MCP setup.", color = CRTCMuted)
        OutlinedTextField(
            value = gateway,
            onValueChange = { gateway = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("CRTC gateway URL") },
            singleLine = true
        )
        Text("Sign-in is intentionally not enabled until the server-side identity and session API is deployed. No password or provider key is stored by this screen.", color = CRTCMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = onBack) { Text("Back") }
        }
    }
}
