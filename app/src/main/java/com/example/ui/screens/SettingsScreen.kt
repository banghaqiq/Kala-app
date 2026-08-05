package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.OverdueRed
import com.example.ui.theme.toColor
import com.example.ui.viewmodel.ScheduleViewModel
import com.example.ui.translation.TranslationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ScheduleViewModel,
    modifier: Modifier = Modifier
) {
    val accentColorHex by viewModel.accentColor.collectAsState()
    val overdueBehavior by viewModel.overdueBehavior.collectAsState()
    val defaultSound by viewModel.defaultSound.collectAsState()
    val language by viewModel.languagePreference.collectAsState()

    val context = LocalContext.current
    val primaryColor = remember(accentColorHex) { accentColorHex.toColor() }

    var showClearDatabaseConfirmation by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(TranslationHelper.translate("settings", language), fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("settings_screen_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Group 1: PREFERENCES
            item {
                Text(
                    text = TranslationHelper.translate("preferences", language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Row 1: Overdue Behavior
                        SettingsItem(
                            icon = Icons.Default.Update,
                            iconContainerColor = primaryColor,
                            title = TranslationHelper.translate("overdue_behavior", language),
                            value = overdueBehavior,
                            onClick = {
                                val nextBehavior = if (overdueBehavior == "Auto-carry over") "Remain on date" else "Auto-carry over"
                                viewModel.updateOverdueBehavior(nextBehavior)
                                Toast.makeText(context, "${TranslationHelper.translate("overdue_behavior", language)}: $nextBehavior", Toast.LENGTH_SHORT).show()
                            }
                        )

                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                        // Row 2: Default Sound
                        SettingsItem(
                            icon = Icons.Default.VolumeUp,
                            iconContainerColor = MaterialTheme.colorScheme.secondary,
                            title = TranslationHelper.translate("default_sound", language),
                            value = defaultSound,
                            onClick = {
                                val nextSound = when (defaultSound) {
                                    "Chime" -> "Ping"
                                    "Ping" -> "Marimba"
                                    else -> "Chime"
                                }
                                viewModel.updateDefaultSound(nextSound)
                                Toast.makeText(context, "${TranslationHelper.translate("default_sound", language)}: $nextSound", Toast.LENGTH_SHORT).show()
                            }
                        )

                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                        // Row 3: Language
                        SettingsItem(
                            icon = Icons.Default.Language,
                            iconContainerColor = Color(0xFF5856D6),
                            title = TranslationHelper.translate("language", language),
                            value = language,
                            onClick = {
                                val nextLanguage = if (language == "Bahasa Indonesia") "English" else "Bahasa Indonesia"
                                viewModel.updateLanguage(nextLanguage)
                                Toast.makeText(context, "${TranslationHelper.translate("change_language", nextLanguage)}: $nextLanguage", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            // Group 2: DATA & PRIVACY
            item {
                Text(
                    text = TranslationHelper.translate("data_privacy", language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Export Backup Data
                        SettingsItemWithDescription(
                            icon = Icons.Default.Share,
                            iconContainerColor = Color(0xFF34C759),
                            title = TranslationHelper.translate("export_backup", language),
                            description = TranslationHelper.translate("export_backup_desc", language),
                            onClick = {
                                Toast.makeText(context, TranslationHelper.translate("backup_exported", language), Toast.LENGTH_LONG).show()
                            }
                        )

                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                        // Import Data
                        SettingsItemWithDescription(
                            icon = Icons.Default.Upload,
                            iconContainerColor = Color(0xFFFF9500),
                            title = TranslationHelper.translate("import_data", language),
                            description = TranslationHelper.translate("import_data_desc", language),
                            onClick = {
                                Toast.makeText(context, TranslationHelper.translate("backup_imported", language), Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                }
            }

            // Group 3: APP INFO
            item {
                Text(
                    text = TranslationHelper.translate("app_info", language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Version
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(TranslationHelper.translate("version", language), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("v1.2.0", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                        // Storage
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(TranslationHelper.translate("storage", language), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("24 MB used", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                        // Clear Database
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showClearDatabaseConfirmation = true }
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                TranslationHelper.translate("clear_database", language),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = OverdueRed,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Database Reset Confirmation
        if (showClearDatabaseConfirmation) {
            AlertDialog(
                onDismissRequest = { showClearDatabaseConfirmation = false },
                title = { Text(TranslationHelper.translate("reset_database", language), fontWeight = FontWeight.Bold) },
                text = { Text(TranslationHelper.translate("reset_database_confirm", language)) },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.clearDatabase()
                            showClearDatabaseConfirmation = false
                            Toast.makeText(context, TranslationHelper.translate("database_cleared", language), Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OverdueRed),
                        modifier = Modifier.testTag("reset_database_confirm_button")
                    ) {
                        Text(TranslationHelper.translate("reset", language), color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDatabaseConfirmation = false }) {
                        Text(TranslationHelper.translate("cancel", language), color = primaryColor)
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    iconContainerColor: Color,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(title, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f))
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun SettingsItemWithDescription(
    icon: ImageVector,
    iconContainerColor: Color,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(title, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f))
            }
        }

        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(18.dp)
        )
    }
}
