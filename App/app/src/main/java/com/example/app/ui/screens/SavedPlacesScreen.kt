package com.example.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.app.data.model.Location
import com.example.app.data.model.SavedPlace
import com.example.app.viewmodel.SavedPlacesUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedPlacesScreen(
    uiState: SavedPlacesUiState,
    onLocationClick: (Location) -> Unit,
    onRemoveClick: (Int) -> Unit,
    onPinnedChange: (Int, Boolean) -> Unit,
    onNoteSave: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    var editingPlace by remember { mutableStateOf<SavedPlace?>(null) }
    var editingNote by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Saved Places",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isEmpty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No saved places yet",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.places) { place ->
                        SavedPlaceCard(
                            place = place,
                            onOpenClick = { onLocationClick(place.location) },
                            onEditNoteClick = {
                                editingPlace = place
                                editingNote = place.note
                            },
                            onPinnedClick = {
                                onPinnedChange(place.location.id, !place.isPinned)
                            },
                            onRemoveClick = {
                                onRemoveClick(place.location.id)
                            }
                        )
                    }
                }
            }
        }
    }

    if (editingPlace != null) {
        AlertDialog(
            onDismissRequest = { editingPlace = null },
            title = { Text("Edit note") },
            text = {
                OutlinedTextField(
                    value = editingNote,
                    onValueChange = { editingNote = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Note") },
                    singleLine = false
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        editingPlace?.let { place ->
                            onNoteSave(place.location.id, editingNote)
                        }
                        editingPlace = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPlace = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SavedPlaceCard(
    place: SavedPlace,
    onOpenClick: () -> Unit,
    onEditNoteClick: () -> Unit,
    onPinnedClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpenClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = place.location.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = place.location.region ?: place.location.country,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }

                Row {
                    IconButton(onClick = onPinnedClick) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Pin",
                            tint = if (place.isPinned) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            }
                        )
                    }

                    IconButton(onClick = onEditNoteClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit note")
                    }

                    IconButton(onClick = onRemoveClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove")
                    }
                }
            }

            if (place.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = place.note,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (place.cachedTemp != null) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Cached weather: ${place.cachedTemp.roundToInt()}°, ${getWeatherDescription(place.cachedWeatherCode ?: 0)}",
                    style = MaterialTheme.typography.bodySmall
                )

                if (place.cachedAt != null) {
                    Text(
                        text = "Updated: ${formatCacheTime(place.cachedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }
}

private fun formatCacheTime(timestamp: Long): String {
    val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date(timestamp))
}