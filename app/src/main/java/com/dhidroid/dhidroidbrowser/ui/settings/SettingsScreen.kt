package com.dhidroid.dhidroidbrowser.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showColorDialog by remember { mutableStateOf(false) }
    var showWallpaperDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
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
        ) {
            ListItem(
                headlineContent = { Text("Theme Color") },
                supportingContent = { Text("Choose a custom theme color") },
                modifier = Modifier.clickable { showColorDialog = true }
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("Wallpaper") },
                supportingContent = { Text("Choose a wallpaper for the home screen") },
                modifier = Modifier.clickable { showWallpaperDialog = true }
            )
        }

        if (showColorDialog) {
            AlertDialog(
                onDismissRequest = { showColorDialog = false },
                title = { Text("Select Theme Color") },
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val colors = listOf(Color.Red, Color.Green, Color.Blue, Color.Magenta, Color(0xFF6750A4) /* Default M3 */)
                        colors.forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable {
                                        SettingsHelper.setThemeColor(context, color.toArgb())
                                        showColorDialog = false
                                        // A real app might restart or trigger a state change for the theme
                                    }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        SettingsHelper.setThemeColor(context, 0) // Reset
                        showColorDialog = false
                    }) {
                        Text("Reset Default")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showColorDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showWallpaperDialog) {
            AlertDialog(
                onDismissRequest = { showWallpaperDialog = false },
                title = { Text("Select Wallpaper") },
                text = {
                    Text("In a real app, this would open an image picker. For now, it will clear the wallpaper.")
                },
                confirmButton = {
                    TextButton(onClick = {
                        SettingsHelper.setWallpaper(context, 0) // Clear
                        showWallpaperDialog = false
                    }) {
                        Text("Clear Wallpaper")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWallpaperDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
