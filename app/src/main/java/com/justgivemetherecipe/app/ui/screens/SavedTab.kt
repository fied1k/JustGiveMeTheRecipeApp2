package com.justgivemetherecipe.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Arrangement
import com.justgivemetherecipe.app.model.RecipeData
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SavedTab(
    savedRecipes: StateFlow<List<RecipeData>>,
    onLoadRecipe: (RecipeData) -> Unit,
    onDeleteRecipe: (RecipeData) -> Unit,
    onRenameRecipe: (RecipeData, String) -> Unit,
    onMoveRecipe: (RecipeData, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val recipes by savedRecipes.collectAsState()
    
    // Derived folders list
    val folders = recipes.map { it.folder }.distinct().sorted()

    if (recipes.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No saved recipes.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(modifier = modifier.fillMaxSize().padding(16.dp)) {
            folders.forEach { folder ->
                val folderRecipes = recipes.filter { it.folder == folder }
                
                item {
                    Text(
                        text = folder,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }
                
                items(folderRecipes) { recipe ->
                    RecipeListItem(
                        recipe = recipe,
                        folders = folders,
                        onLoadRecipe = onLoadRecipe,
                        onDeleteRecipe = onDeleteRecipe,
                        onRenameRecipe = onRenameRecipe,
                        onMoveRecipe = onMoveRecipe
                    )
                }
            }
        }
    }
}

@Composable
fun RecipeListItem(
    recipe: RecipeData,
    folders: List<String>,
    onLoadRecipe: (RecipeData) -> Unit,
    onDeleteRecipe: (RecipeData) -> Unit,
    onRenameRecipe: (RecipeData, String) -> Unit,
    onMoveRecipe: (RecipeData, String) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showMoveDialog by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clickable { onLoadRecipe(recipe) }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (recipe.metaLine.isNotBlank()) {
                    Text(
                        text = recipe.metaLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Options"
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Rename") },
                        onClick = { showMenu = false; showRenameDialog = true },
                        leadingIcon = { Icon(Icons.Rounded.Edit, null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Move to Folder") },
                        onClick = { showMenu = false; showMoveDialog = true },
                        leadingIcon = { Icon(Icons.Rounded.Folder, null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = { showMenu = false; onDeleteRecipe(recipe) },
                        leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = MaterialTheme.colorScheme.error) }
                    )
                }
            }
        }
    }
    
    if (showRenameDialog) {
        var newTitle by remember { mutableStateOf(recipe.title) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Recipe") },
            text = {
                TextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameRecipe(recipe, newTitle)
                    showRenameDialog = false 
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }
    
    if (showMoveDialog) {
        var newFolder by remember { mutableStateOf("") }
        var isCreatingNew by remember { mutableStateOf(false) }
        
        AlertDialog(
            onDismissRequest = { showMoveDialog = false },
            title = { Text("Move Recipe") },
            text = {
                Column {
                    Text("Select a folder or create a new one:", modifier = Modifier.padding(bottom = 8.dp))
                    if (!isCreatingNew) {
                        folders.forEach { f ->
                            TextButton(
                                onClick = { onMoveRecipe(recipe, f); showMoveDialog = false },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(f) }
                        }
                        TextButton(
                            onClick = { isCreatingNew = true },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("+ New Folder") }
                    } else {
                        TextField(
                            value = newFolder,
                            onValueChange = { newFolder = it },
                            placeholder = { Text("Folder Name") },
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                if (isCreatingNew) {
                    TextButton(onClick = {
                        if (newFolder.isNotBlank()) {
                            onMoveRecipe(recipe, newFolder.trim())
                        }
                        showMoveDialog = false 
                    }) { Text("Create & Move") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showMoveDialog = false }) { Text("Cancel") }
            }
        )
    }
}
