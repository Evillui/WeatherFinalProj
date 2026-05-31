package com.example.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.app.data.preferences.DefaultTab
import com.example.app.data.preferences.TemperatureUnit
import com.example.app.data.preferences.ThemeMode
import com.example.app.viewmodel.SettingsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onTemperatureUnitChange: (TemperatureUnit) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onShowWindChange: (Boolean) -> Unit,
    onDefaultTabChange: (DefaultTab) -> Unit,
    onCacheTtlChange: (Int) -> Unit,
    onBackgroundRefreshChange: (Boolean) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Settings",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSection(title = "Temperature Unit") {
                ChipsRow {
                    FilterChip(
                        selected = uiState.temperatureUnit == TemperatureUnit.CELSIUS,
                        onClick = { onTemperatureUnitChange(TemperatureUnit.CELSIUS) },
                        label = { Text("Celsius") }
                    )
                    FilterChip(
                        selected = uiState.temperatureUnit == TemperatureUnit.FAHRENHEIT,
                        onClick = { onTemperatureUnitChange(TemperatureUnit.FAHRENHEIT) },
                        label = { Text("Fahrenheit") }
                    )
                }
            }

            SettingsSection(title = "Theme") {
                ChipsRow {
                    FilterChip(
                        selected = uiState.themeMode == ThemeMode.SYSTEM,
                        onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
                        label = { Text("System") }
                    )
                    FilterChip(
                        selected = uiState.themeMode == ThemeMode.LIGHT,
                        onClick = { onThemeModeChange(ThemeMode.LIGHT) },
                        label = { Text("Light") }
                    )
                    FilterChip(
                        selected = uiState.themeMode == ThemeMode.DARK,
                        onClick = { onThemeModeChange(ThemeMode.DARK) },
                        label = { Text("Dark") }
                    )
                }
            }

            SettingsSection(title = "Display") {
                SwitchRow(
                    title = "Show wind",
                    checked = uiState.showWind,
                    onCheckedChange = onShowWindChange
                )
            }

            SettingsSection(title = "Default Tab") {
                ChipsRow {
                    FilterChip(
                        selected = uiState.defaultTab == DefaultTab.ALL,
                        onClick = { onDefaultTabChange(DefaultTab.ALL) },
                        label = { Text("All") }
                    )
                    FilterChip(
                        selected = uiState.defaultTab == DefaultTab.FAVORITES,
                        onClick = { onDefaultTabChange(DefaultTab.FAVORITES) },
                        label = { Text("Favorites") }
                    )
                    FilterChip(
                        selected = uiState.defaultTab == DefaultTab.RECENT,
                        onClick = { onDefaultTabChange(DefaultTab.RECENT) },
                        label = { Text("Recent") }
                    )
                    FilterChip(
                        selected = uiState.defaultTab == DefaultTab.SAVED,
                        onClick = { onDefaultTabChange(DefaultTab.SAVED) },
                        label = { Text("Saved") }
                    )
                }
            }

            SettingsSection(title = "Cache TTL") {
                ChipsRow {
                    FilterChip(
                        selected = uiState.cacheTtlHours == 1,
                        onClick = { onCacheTtlChange(1) },
                        label = { Text("1h") }
                    )
                    FilterChip(
                        selected = uiState.cacheTtlHours == 3,
                        onClick = { onCacheTtlChange(3) },
                        label = { Text("3h") }
                    )
                    FilterChip(
                        selected = uiState.cacheTtlHours == 6,
                        onClick = { onCacheTtlChange(6) },
                        label = { Text("6h") }
                    )
                }
            }

            SettingsSection(title = "Background Refresh") {
                SwitchRow(
                    title = "Enable background refresh",
                    checked = uiState.backgroundRefreshEnabled,
                    onCheckedChange = onBackgroundRefreshChange
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            content()
        }
    }
}

@Composable
private fun ChipsRow(
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        content()
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}