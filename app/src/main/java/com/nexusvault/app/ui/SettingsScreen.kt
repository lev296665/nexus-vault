package com.nexusvault.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen() {
    Scaffold(topBar = { TopAppBar(title = { Text("More") }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Nexus Vault", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text("Version 1.0 - core Library (3-level categories) + Notes, stored locally with Room.")
            Spacer(Modifier.height(16.dp))
            Text("Not yet in this build:", style = MaterialTheme.typography.titleSmall)
            Text("- Updates / History / Browse tabs")
            Text("- Chapter reader (CBZ/ZIP)")
            Text("- Cover images")
            Text("- Backup export/import, drag-to-reorder")
        }
    }
}
