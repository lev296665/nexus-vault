package com.nexusvault.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusvault.app.data.CollectionItem
import com.nexusvault.app.data.Genre
import com.nexusvault.app.data.MainCategory

@Composable
fun LibraryScreen(vm: VaultViewModel) {
    val categories by vm.categories.collectAsState()
    val genres by vm.genres.collectAsState()
    val libraryItems by vm.items.collectAsState()
    val selectedCatId by vm.selectedCategoryId.collectAsState()
    val selectedGenreId by vm.selectedGenreId.collectAsState()

    LaunchedEffect(categories) {
        if (selectedCatId == null && categories.isNotEmpty()) vm.selectCategory(categories.first().id)
    }

    var showAddCatDialog by remember { mutableStateOf(false) }
    var showAddGenreDialog by remember { mutableStateOf(false) }
    var editCategory by remember { mutableStateOf<MainCategory?>(null) }
    var editGenre by remember { mutableStateOf<Genre?>(null) }
    var showFabMenu by remember { mutableStateOf(false) }
    var showItemDialog by remember { mutableStateOf<CollectionItem?>(null) }
    var showItemDialogIsNew by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Pair<String, Any>?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Library") }) },
        floatingActionButton = {
            Box {
                FloatingActionButton(onClick = { showFabMenu = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
                DropdownMenu(expanded = showFabMenu, onDismissRequest = { showFabMenu = false }) {
                    DropdownMenuItem(text = { Text("Add Main Category") }, onClick = {
                        showFabMenu = false; editCategory = null; showAddCatDialog = true
                    })
                    if (selectedCatId != null) DropdownMenuItem(text = { Text("Add Genre") }, onClick = {
                        showFabMenu = false; editGenre = null; showAddGenreDialog = true
                    })
                    if (selectedGenreId != null) DropdownMenuItem(text = { Text("Add Collection Item") }, onClick = {
                        showFabMenu = false
                        showItemDialogIsNew = true
                        showItemDialog = CollectionItem(genreId = selectedGenreId!!, title = "")
                    })
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (categories.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Add a main category to get started.", color = Color.Gray)
                }
            } else {
                val tabIndex = categories.indexOfFirst { it.id == selectedCatId }.let { if (it < 0) 0 else it }
                ScrollableTabRow(selectedTabIndex = tabIndex) {
                    categories.forEach { cat ->
                        Tab(
                            selected = cat.id == selectedCatId,
                            onClick = { vm.selectCategory(cat.id) },
                            text = { Text(cat.name) }
                        )
                    }
                }
                Row(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                    val cur = categories.find { it.id == selectedCatId }
                    if (cur != null) {
                        TextButton(onClick = { editCategory = cur; showAddCatDialog = true }) {
                            Text("Rename / delete \"${cur.name}\"")
                        }
                    }
                }
                LazyRow(
                    Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(genres) { g: Genre ->
                        FilterChip(
                            selected = g.id == selectedGenreId,
                            onClick = { vm.selectGenre(g.id) },
                            label = { Text(g.name) },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Delete genre",
                                    modifier = Modifier.clickable { deleteTarget = "genre" to g }
                                )
                            }
                        )
                    }
                }
                if (selectedGenreId == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Add a genre to this category.", color = Color.Gray)
                    }
                } else if (libraryItems.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No items yet. Tap + to add one.", color = Color.Gray)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(110.dp),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(libraryItems) { item: CollectionItem ->
                            ItemCard(
                                item = item,
                                onClick = { showItemDialogIsNew = false; showItemDialog = item },
                                onFavToggle = { vm.toggleFavorite(item) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddCatDialog) {
        NameDialog(
            title = if (editCategory == null) "Add Main Category" else "Rename Category",
            initial = editCategory?.name ?: "",
            showDelete = editCategory != null,
            onDismiss = { showAddCatDialog = false },
            onDelete = { deleteTarget = "category" to editCategory!!; showAddCatDialog = false },
            onConfirm = { name ->
                if (editCategory == null) vm.addCategory(name) else vm.renameCategory(editCategory!!, name)
                showAddCatDialog = false
            }
        )
    }
    if (showAddGenreDialog) {
        NameDialog(
            title = if (editGenre == null) "Add Genre" else "Rename Genre",
            initial = editGenre?.name ?: "",
            showDelete = editGenre != null,
            onDismiss = { showAddGenreDialog = false },
            onDelete = { deleteTarget = "genre" to editGenre!!; showAddGenreDialog = false },
            onConfirm = { name ->
                if (editGenre == null) {
                    val cid = selectedCatId
                    if (cid != null) vm.addGenre(cid, name)
                } else {
                    vm.renameGenre(editGenre!!, name)
                }
                showAddGenreDialog = false
            }
        )
    }
    val curItem = showItemDialog
    if (curItem != null) {
        ItemEditDialog(
            item = curItem,
            isNew = showItemDialogIsNew,
            onDismiss = { showItemDialog = null },
            onDelete = { deleteTarget = "item" to curItem; showItemDialog = null },
            onSave = { updated -> vm.saveItem(updated); showItemDialog = null }
        )
    }
    val dt = deleteTarget
    if (dt != null) {
        val (kind, target) = dt
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete") },
            text = { Text("Delete this $kind and everything inside it?") },
            confirmButton = {
                TextButton(onClick = {
                    when (kind) {
                        "category" -> vm.deleteCategory(target as MainCategory)
                        "genre" -> vm.deleteGenre(target as Genre)
                        "item" -> vm.deleteItem(target as CollectionItem)
                    }
                    deleteTarget = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun ItemCard(item: CollectionItem, onClick: () -> Unit, onFavToggle: () -> Unit) {
    val hue = ((item.title.hashCode() % 360) + 360) % 360
    val bg = Color.hsv(hue.toFloat(), 0.35f, 0.35f)
    Column(Modifier.clickable { onClick() }) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(10.dp))
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                item.title.take(2).uppercase(),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            if (item.tier.isNotBlank()) {
                Text(
                    item.tier,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .background(Color.Red, RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
            Icon(
                if (item.favorite) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = "Favorite",
                tint = Color.Yellow,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .clickable { onFavToggle() }
            )
        }
        Text(item.title, maxLines = 2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        val subtitle = listOfNotNull(
            item.status.takeIf { it.isNotBlank() },
            item.currentChapter?.let { c -> "Ch.$c" + (item.totalChapter?.let { t -> "/$t" } ?: "") }
        ).joinToString(" \u00b7 ")
        if (subtitle.isNotBlank()) {
            Text(subtitle, fontSize = 10.sp, color = Color.Gray)
        }
    }
}

@Composable
fun NameDialog(
    title: String,
    initial: String,
    showDelete: Boolean,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Name") }) },
        confirmButton = {
            Row {
                if (showDelete) TextButton(onClick = onDelete) { Text("Delete", color = Color.Red) }
                TextButton(onClick = { if (text.isNotBlank()) onConfirm(text.trim()) }) { Text("Save") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ItemEditDialog(
    item: CollectionItem,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onSave: (CollectionItem) -> Unit
) {
    var title by remember { mutableStateOf(item.title) }
    var description by remember { mutableStateOf(item.description) }
    var status by remember { mutableStateOf(item.status) }
    var current by remember { mutableStateOf(item.currentChapter?.toString() ?: "") }
    var total by remember { mutableStateOf(item.totalChapter?.toString() ?: "") }
    var rating by remember { mutableStateOf(item.rating?.toString() ?: "") }
    var tier by remember { mutableStateOf(item.tier) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Collection Item" else "Edit Item") },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Status") })
                Spacer(Modifier.height(6.dp))
                Row {
                    OutlinedTextField(value = current, onValueChange = { current = it }, label = { Text("Current Ch.") }, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(6.dp))
                    OutlinedTextField(value = total, onValueChange = { total = it }, label = { Text("Total Ch.") }, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row {
                    OutlinedTextField(value = rating, onValueChange = { rating = it }, label = { Text("Rating 1-10") }, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(6.dp))
                    OutlinedTextField(value = tier, onValueChange = { tier = it.uppercase().take(1) }, label = { Text("Tier S-D") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Row {
                if (!isNew) TextButton(onClick = onDelete) { Text("Delete", color = Color.Red) }
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            item.copy(
                                title = title.trim(),
                                description = description,
                                status = status,
                                currentChapter = current.toIntOrNull(),
                                totalChapter = total.toIntOrNull(),
                                rating = rating.toIntOrNull(),
                                tier = tier,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    }
                }) { Text("Save") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
