package com.nexusvault.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nexusvault.app.ui.LibraryScreen
import com.nexusvault.app.ui.NotesScreen
import com.nexusvault.app.ui.SettingsScreen
import com.nexusvault.app.ui.VaultViewModel
import com.nexusvault.app.ui.theme.NexusVaultTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NexusVaultTheme {
                val vm: VaultViewModel = viewModel()
                var screen by remember { mutableStateOf("library") }
                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = screen == "library",
                                onClick = { screen = "library" },
                                icon = { Icon(Icons.Default.Menu, contentDescription = "Library") },
                                label = { Text("Library") }
                            )
                            NavigationBarItem(
                                selected = screen == "notes",
                                onClick = { screen = "notes" },
                                icon = { Icon(Icons.Default.Edit, contentDescription = "Notes") },
                                label = { Text("Notes") }
                            )
                            NavigationBarItem(
                                selected = screen == "settings",
                                onClick = { screen = "settings" },
                                icon = { Icon(Icons.Default.Settings, contentDescription = "More") },
                                label = { Text("More") }
                            )
                        }
                    }
                ) { padding ->
                    Box(Modifier.padding(padding)) {
                        when (screen) {
                            "library" -> LibraryScreen(vm)
                            "notes" -> NotesScreen(vm)
                            else -> SettingsScreen()
                        }
                    }
                }
            }
        }
    }
}
