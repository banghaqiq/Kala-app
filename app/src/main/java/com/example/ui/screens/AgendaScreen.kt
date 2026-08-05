package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.CalendarDay
import com.example.data.CategoryEntity
import com.example.data.ScheduleEntity
import com.example.ui.theme.toColor
import com.example.ui.viewmodel.ScheduleViewModel
import com.example.ui.translation.TranslationHelper
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AgendaScreen(
    viewModel: ScheduleViewModel,
    onAddTaskClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedFilter by viewModel.selectedCategoryFilter.collectAsState()
    val calendarDays by viewModel.calendarDays.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val schedules by viewModel.schedulesForSelectedDate.collectAsState()
    val allSchedules by viewModel.allSchedules.collectAsState()
    val accentColorHex by viewModel.accentColor.collectAsState()
    val language by viewModel.languagePreference.collectAsState()

    var showDailyTasksModal by remember { mutableStateOf(false) }
    var modalDate by remember { mutableStateOf("") }

    val modalSchedules = remember(modalDate, allSchedules) {
        allSchedules.filter { it.startDate == modalDate }
    }

    val displayMonthYear = remember(selectedDate) {
        try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(selectedDate)
            if (date != null) {
                SimpleDateFormat("MMMM yyyy", Locale.US).format(date)
            } else "January 2024"
        } catch (e: Exception) {
            "January 2024"
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AgendaHeader(
                title = displayMonthYear,
                accentColorHex = accentColorHex,
                onAddClick = onAddTaskClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("agenda_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Calendar Strip Section
            item {
                CalendarStrip(
                    days = calendarDays,
                    selectedDate = selectedDate,
                    onDayClick = { day ->
                        viewModel.selectDate(day.fullDate)
                        modalDate = day.fullDate
                        showDailyTasksModal = true
                    },
                    accentColorHex = accentColorHex
                )
            }

            // Category Filter Section
            item {
                CategoryFilters(
                    categories = categories,
                    selectedFilter = selectedFilter,
                    onFilterSelect = { viewModel.selectCategoryFilter(it) },
                    accentColorHex = accentColorHex
                )
            }

            // Task List Header
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = TranslationHelper.translate("todays_schedule", language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            // Tasks List
            if (schedules.isEmpty()) {
                item {
                    EmptyStateCard(
                        onAddClick = onAddTaskClick,
                        accentColorHex = accentColorHex,
                        language = language
                    )
                }
            } else {
                items(schedules, key = { it.id }) { schedule ->
                    val category = categories.find { it.id == schedule.categoryId }
                    TaskCard(
                        schedule = schedule,
                        category = category,
                        onCompletedToggle = { viewModel.toggleScheduleCompleted(schedule) },
                        onDeleteClick = { viewModel.deleteSchedule(schedule) },
                        language = language
                    )
                }

                // Add task for evening quick button
                item {
                    AddEveningTaskButton(
                        onAddClick = onAddTaskClick,
                        accentColorHex = accentColorHex,
                        language = language
                    )
                }
            }
        }
    }

    if (showDailyTasksModal) {
        DailyTasksModal(
            date = modalDate,
            schedules = modalSchedules,
            categories = categories,
            accentColorHex = accentColorHex,
            language = language,
            onCompletedToggle = { viewModel.toggleScheduleCompleted(it) },
            onDeleteClick = { viewModel.deleteSchedule(it) },
            onDismiss = { showDailyTasksModal = false }
        )
    }
}

@Composable
fun AgendaHeader(
    title: String,
    accentColorHex: String,
    onAddClick: () -> Unit
) {
    val primaryColor = remember(accentColorHex) { accentColorHex.toColor() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(1.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Halo, selamat datang kembali",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
            Text(
                text = "Ulil Albab",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }

        IconButton(
            onClick = onAddClick,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(primaryColor)
                .testTag("add_task_header_button")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Schedule",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun CalendarStrip(
    days: List<CalendarDay>,
    selectedDate: String,
    onDayClick: (CalendarDay) -> Unit,
    accentColorHex: String
) {
    val primaryColor = remember(accentColorHex) { accentColorHex.toColor() }
    val listState = rememberLazyListState()

    // Scroll to the selected date index when the list is populated or selectedDate changes
    LaunchedEffect(selectedDate, days) {
        val index = days.indexOfFirst { it.fullDate == selectedDate }
        if (index >= 0) {
            val centerOffset = 3 // approx offset to center the selected card
            val scrollIndex = (index - centerOffset).coerceAtLeast(0)
            listState.animateScrollToItem(scrollIndex)
        }
    }

    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items(days) { day ->
            val isSelected = day.fullDate == selectedDate
            val animatedBgColor by animateColorAsState(
                targetValue = if (isSelected) primaryColor.copy(alpha = 0.15f) else Color.Transparent,
                label = "day_bg"
            )
            val animatedBorderColor by animateColorAsState(
                targetValue = if (isSelected) primaryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                label = "day_border"
            )

            Card(
                modifier = Modifier
                    .width(46.dp)
                    .height(68.dp)
                    .clickable { onDayClick(day) }
                    .testTag("calendar_day_${day.dayOfMonth}"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, animatedBorderColor),
                colors = CardDefaults.cardColors(containerColor = animatedBgColor)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = day.dayOfWeek.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = day.dayOfMonth,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) primaryColor else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryFilters(
    categories: List<CategoryEntity>,
    selectedFilter: String,
    onFilterSelect: (String) -> Unit,
    accentColorHex: String
) {
    val primaryColor = remember(accentColorHex) { accentColorHex.toColor() }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            val isSelected = selectedFilter == "All"
            FilterChip(
                selected = isSelected,
                onClick = { onFilterSelect("All") },
                label = { Text("All") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = primaryColor,
                    selectedLabelColor = Color.White
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    selectedBorderColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("filter_chip_all")
            )
        }

        items(categories, key = { it.id }) { cat ->
            val isSelected = selectedFilter == cat.id
            val catColor = remember(cat.colorHex) { cat.colorHex.toColor() }

            FilterChip(
                selected = isSelected,
                onClick = { onFilterSelect(cat.id) },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color.White else catColor)
                        )
                        Text(cat.name)
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = catColor,
                    selectedLabelColor = Color.White,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    selectedBorderColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("filter_chip_${cat.id}")
            )
        }
    }
}

@Composable
fun TaskCard(
    schedule: ScheduleEntity,
    category: CategoryEntity?,
    onCompletedToggle: () -> Unit,
    onDeleteClick: () -> Unit,
    language: String
) {
    val catColor = remember(category?.colorHex) { category?.colorHex?.toColor() ?: Color.Gray }
    val animatedOpacity by animateFloatAsState(
        targetValue = if (schedule.isCompleted) 0.65f else 1f,
        label = "card_opacity"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(animatedOpacity)
            .testTag("task_card_${schedule.id}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Time & Overdue Badge Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${schedule.startTime} - ${schedule.endTime}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (schedule.isRepeating) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Recurring",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    // Simple "Overdue" detection if uncompleted and is overdue (example checks: if title has Overdue or just showing placeholder)
                    val isMockOverdue = schedule.title == "Morning Sync" && !schedule.isCompleted
                    if (isMockOverdue) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = TranslationHelper.translate("overdue", language),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                // Title
                Text(
                    text = schedule.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (schedule.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )

                // Notes / Description
                if (schedule.notes.isNotEmpty()) {
                    Text(
                        text = schedule.notes,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                        maxLines = 2
                    )
                }

                // Category Tag
                category?.let { cat ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(catColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(catColor)
                        )
                        Text(
                            text = cat.name.uppercase(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // Right Actions Column: Checkbox and Delete
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Circular Checkbox
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            if (schedule.isCompleted) MaterialTheme.colorScheme.primary
                            else Color.Transparent
                        )
                        .border(
                            2.dp,
                            if (schedule.isCompleted) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            CircleShape
                        )
                        .clickable { onCompletedToggle() }
                        .testTag("task_checkbox_${schedule.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (schedule.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Task",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    onAddClick: () -> Unit,
    accentColorHex: String,
    language: String
) {
    val primaryColor = remember(accentColorHex) { accentColorHex.toColor() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onAddClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = TranslationHelper.translate("no_tasks", language),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = TranslationHelper.translate("add_first_schedule", language),
                fontSize = 14.sp,
                color = primaryColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun AddEveningTaskButton(
    onAddClick: () -> Unit,
    accentColorHex: String,
    language: String
) {
    val primaryColor = remember(accentColorHex) { accentColorHex.toColor() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(
                BorderStroke(1.dp, primaryColor.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable { onAddClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = primaryColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = TranslationHelper.translate("add_evening_task", language),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = primaryColor
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyTasksModal(
    date: String,
    schedules: List<ScheduleEntity>,
    categories: List<CategoryEntity>,
    accentColorHex: String,
    language: String,
    onCompletedToggle: (ScheduleEntity) -> Unit,
    onDeleteClick: (ScheduleEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val primaryColor = remember(accentColorHex) { accentColorHex.toColor() }
    val coroutineScope = rememberCoroutineScope()
    var animateTrigger by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animateTrigger = true
    }

    val animateDismiss: () -> Unit = {
        coroutineScope.launch {
            animateTrigger = false
            kotlinx.coroutines.delay(280)
            onDismiss()
        }
    }

    val formattedDate = remember(date) {
        try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
            if (parsed != null) {
                SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US).format(parsed)
            } else date
        } catch (e: Exception) {
            date
        }
    }

    Dialog(
        onDismissRequest = animateDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = animateDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = animateTrigger,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(durationMillis = 350)
                ) + fadeIn(animationSpec = tween(durationMillis = 350)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(durationMillis = 300)
                ) + fadeOut(animationSpec = tween(durationMillis = 300))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(enabled = false, onClick = {})
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    // Drag Handle
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 10.dp, bottom = 4.dp)
                            .size(width = 40.dp, height = 5.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f))
                    )

                    // Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Agenda Hari Ini",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        IconButton(onClick = animateDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Date
                    Text(
                        text = formattedDate,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryColor,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
                    )

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))

                    // Tasks Scroll List
                    if (schedules.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Tidak ada agenda untuk hari ini",
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(schedules, key = { it.id }) { schedule ->
                                val category = categories.find { it.id == schedule.categoryId }
                                TaskCard(
                                    schedule = schedule,
                                    category = category,
                                    onCompletedToggle = { onCompletedToggle(schedule) },
                                    onDeleteClick = { onDeleteClick(schedule) },
                                    language = language
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
