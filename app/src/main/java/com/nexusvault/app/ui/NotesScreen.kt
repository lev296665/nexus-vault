package com.nexusvault.app.ui

import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nexusvault.app.data.Note

@Composable
fun NotesScreen(vm: VaultViewModel) {
    val notes by vm.notes.collectAsState()
    var editing by remember { mutableStateOf<Note?>(null) }
    var isNew by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Note?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Notes") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { isNew = true; editing = Note(title = "") }) {
                Icon(Icons.Default.Add, contentDescription = "Add Note")
            }
        }
    ) { padding ->
        if (notes.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No notes yet. Tap + to add one.", color = Color.Gray)
            }
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
                items(notes) { note: Note ->
                    Card(
                        onClick = { isNew = false; editing = note },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(note.title + if (note.pinned) " \ud83d\udccc" else "", fontWeight = FontWeight.Bold)
                            if (note.body.isNotBlank()) {
                                Text(note.body.take(140), color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    val cur = editing
    if (cur != null) {
        var title by remember(cur) { mutableStateOf(cur.title) }
        var body by remember(cur) { mutableStateOf(cur.body) }
        var pinned by remember(cur) { mutableStateOf(cur.pinned) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (isNew) "Add Note" else "Edit Note") },
            text = {
                Column {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Body") })
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                        Text("Pinned")
                    }
                }
            },
            confirmButton = {
                Row {
                    if (!isNew) TextButton(onClick = { deleteTarget = cur; editing = null }) { Text("Delete", color = Color.Red) }
                    TextButton(onClick = {
                        if (title.isNotBlank()) {
                            vm.saveNote(cur.copy(title = title.trim(), body = body, pinned = pinned, updatedAt = System.currentTimeMillis()))
                            editing = null
                        }
                    }) { Text("Save") }
                }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }

    val del = deleteTarget
    if (del != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete note?") },
            confirmButton = {
                TextButton(onClick = { vm.deleteNote(del); deleteTarget = null }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}
