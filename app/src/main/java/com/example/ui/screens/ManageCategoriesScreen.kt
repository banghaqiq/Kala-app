package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CategoryEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.ScheduleViewModel

import com.example.ui.translation.TranslationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCategoriesScreen(
    viewModel: ScheduleViewModel,
    modifier: Modifier = Modifier
) {
    val categories by viewModel.categories.collectAsState()
    val themeMode by viewModel.themePreference.collectAsState()
    val accentColorHex by viewModel.accentColor.collectAsState()
    val language by viewModel.languagePreference.collectAsState()

    var showAddCategoryDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(TranslationHelper.translate("categories", language), fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(
                        onClick = { showAddCategoryDialog = true },
                        modifier = Modifier.testTag("add_category_header_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Category")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("manage_categories_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Section 1: Active Lists
            item {
                Text(
                    text = TranslationHelper.translate("active_lists", language),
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
                        categories.forEachIndexed { index, cat ->
                            CategoryRow(
                                category = cat,
                                onMoveUp = { viewModel.reorderCategory(cat, true) },
                                onMoveDown = { viewModel.reorderCategory(cat, false) },
                                onDelete = { viewModel.deleteCategory(cat) }
                            )

                            if (index < categories.size - 1) {
                                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                            }
                        }
                    }
                }
            }

            // Section 2: Appearance
            item {
                Text(
                    text = TranslationHelper.translate("appearance", language),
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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Theme Segmented Selector
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                TranslationHelper.translate("theme_mode", language),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                                    .padding(2.dp)
                            ) {
                                val themes = listOf("System", "Light", "Dark")
                                themes.forEach { theme ->
                                    val isSelected = themeMode == theme
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.surface
                                                else Color.Transparent
                                            )
                                            .clickable { viewModel.updateTheme(theme) }
                                            .padding(vertical = 8.dp)
                                            .testTag("theme_selector_$theme"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = theme,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                        // Accent Color Palette
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                TranslationHelper.translate("primary_accent", language),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                val accentColors = listOf(
                                    "#006a65", // Teal
                                    "#0058bc", // Blue
                                    "#8a2bb9", // Purple
                                    "#ff8c00", // Orange
                                    "#7201a2"  // Violet
                                )

                                accentColors.forEach { hex ->
                                    val isSelected = accentColorHex.lowercase() == hex.lowercase()
                                    val color = hex.toColor()

                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width = 2.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.onSurface
                                                        else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable { viewModel.updateAccentColor(hex) }
                                            .testTag("accent_color_$hex")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Category dialog
        if (showAddCategoryDialog) {
            AddCategoryDialog(
                accentColorHex = accentColorHex,
                language = language,
                onDismiss = { showAddCategoryDialog = false },
                onAdd = { name, colorHex ->
                    viewModel.addCategory(name, colorHex, "folder")
                    showAddCategoryDialog = false
                }
            )
        }
    }
}

@Composable
fun CategoryRow(
    category: CategoryEntity,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    val catColor = remember(category.colorHex) { category.colorHex.toColor() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon container with pastel background
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(catColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getCategoryIcon(category.iconName),
                    contentDescription = category.name,
                    tint = catColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = category.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Reordering buttons
            IconButton(onClick = onMoveUp, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Move Up",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
            IconButton(onClick = onMoveDown, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Move Down",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
            // Delete button (Prevent deleting core Work/Personal/Fitness if desired, but here we allow general delete)
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Category",
                    tint = OverdueRed.copy(alpha = 0.8f)
                )
            }
        }
    }
}

fun getCategoryIcon(iconName: String): ImageVector {
    return when (iconName.lowercase()) {
        "work" -> Icons.Default.Work
        "person" -> Icons.Default.Person
        "favorite" -> Icons.Default.Favorite
        "fitness" -> Icons.Default.Favorite
        else -> Icons.Default.Folder
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCategoryDialog(
    accentColorHex: String,
    language: String,
    onDismiss: () -> Unit,
    onAdd: (name: String, colorHex: String) -> Unit
) {
    val primaryColor = remember(accentColorHex) { accentColorHex.toColor() }

    var categoryName by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf("#3b82f6") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(TranslationHelper.translate("create_category", language), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = categoryName,
                    onValueChange = { categoryName = it },
                    label = { Text(TranslationHelper.translate("category_name", language)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        focusedLabelColor = primaryColor
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_category_name_input")
                )

                // Simple Color picker options
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(TranslationHelper.translate("select_color", language), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val colors = listOf("#3b82f6", "#a855f7", "#10b981", "#ef4444", "#f59e0b")
                        colors.forEach { hex ->
                            val isSelected = selectedColorHex == hex
                            val color = hex.toColor()

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = 2.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface
                                                else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorHex = hex }
                                    .testTag("add_category_color_$hex")
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (categoryName.isNotBlank()) onAdd(categoryName, selectedColorHex) },
                enabled = categoryName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                modifier = Modifier.testTag("add_category_confirm_button")
            ) {
                Text(TranslationHelper.translate("add", language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(TranslationHelper.translate("cancel", language), color = primaryColor)
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
