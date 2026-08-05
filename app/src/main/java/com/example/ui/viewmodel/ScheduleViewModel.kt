package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ScheduleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScheduleRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ScheduleRepository(
            database.categoryDao(),
            database.scheduleDao(),
            database.preferenceDao()
        )
        // Initialize prepopulation in background
        viewModelScope.launch {
            repository.prepopulateIfNeeded()
        }
    }

    // Calendar States
    private val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val todayStr = sdfDate.format(Calendar.getInstance().time)

    private val _selectedDate = MutableStateFlow(todayStr)
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    // Week Dates for the Calendar Strip (7 days around selected or current date)
    private val _calendarDays = MutableStateFlow<List<CalendarDay>>(emptyList())
    val calendarDays: StateFlow<List<CalendarDay>> = _calendarDays.asStateFlow()

    // Flows from Repository
    val categories: StateFlow<List<CategoryEntity>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSchedules: StateFlow<List<ScheduleEntity>> = repository.allSchedules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Theme & Styling States
    val themePreference: StateFlow<String> = repository.getThemePreference()
        .map { it?.value ?: "System" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "System")

    val accentColor: StateFlow<String> = repository.getAccentColorPreference()
        .map { it?.value ?: "#0058bc" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "#0058bc")

    val overdueBehavior: StateFlow<String> = repository.getOverdueBehaviorPreference()
        .map { it?.value ?: "Auto-carry over" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Auto-carry over")

    val defaultSound: StateFlow<String> = repository.getDefaultSoundPreference()
        .map { it?.value ?: "Chime" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Chime")

    val languagePreference: StateFlow<String> = repository.getLanguagePreference()
        .map { it?.value ?: "Bahasa Indonesia" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Bahasa Indonesia")

    // Filtered Schedules for UI
    val schedulesForSelectedDate: StateFlow<List<ScheduleEntity>> = combine(
        selectedDate,
        selectedCategoryFilter,
        repository.allSchedules
    ) { date, filter, allSchedules ->
        allSchedules.filter { it.startDate == date }.let { list ->
            if (filter == "All") list else list.filter { it.categoryId == filter }
        }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        generateCalendarStrip()
    }

    private fun generateCalendarStrip() {
        val list = mutableListOf<CalendarDay>()
        val cal = Calendar.getInstance()
        // Generate from 30 days ago to 30 days from now
        cal.add(Calendar.DAY_OF_MONTH, -30)

        val dayFormat = SimpleDateFormat("EEE", Locale.US)
        val numFormat = SimpleDateFormat("d", Locale.getDefault())

        for (i in 0 until 61) {
            val dateStr = sdfDate.format(cal.time)
            list.add(
                CalendarDay(
                    dayOfWeek = dayFormat.format(cal.time),
                    dayOfMonth = numFormat.format(cal.time),
                    fullDate = dateStr
                )
            )
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        _calendarDays.value = list
    }

    fun selectDate(dateStr: String) {
        _selectedDate.value = dateStr
    }

    fun selectCategoryFilter(filter: String) {
        _selectedCategoryFilter.value = filter
    }

    // CRUD Schedule operations
    fun addSchedule(
        title: String,
        startDate: String,
        startTime: String,
        endDate: String,
        endTime: String,
        isAllDay: Boolean,
        categoryId: String,
        isRepeating: Boolean = false,
        repeatType: String = "None",
        reminderMinutes: Int = 15,
        notes: String = "",
        isAlarm: Boolean = false
    ) {
        viewModelScope.launch {
            val insertedId = repository.insertSchedule(
                ScheduleEntity(
                    title = title,
                    startDate = startDate,
                    startTime = startTime,
                    endDate = endDate,
                    endTime = endTime,
                    isAllDay = isAllDay,
                    categoryId = categoryId,
                    isCompleted = false,
                    isRepeating = isRepeating,
                    repeatType = repeatType,
                    reminderMinutes = reminderMinutes,
                    notes = notes,
                    isAlarm = isAlarm
                )
            ).toInt()

            if (!isAllDay && reminderMinutes >= 0) {
                try {
                    val dateTimeStr = "$startDate $startTime"
                    val sdf = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US)
                    val scheduledTimeMs = sdf.parse(dateTimeStr)?.time ?: 0L
                    val executionTimeMs = scheduledTimeMs - (reminderMinutes * 60 * 1000)
                    if (executionTimeMs > System.currentTimeMillis()) {
                        com.example.notification.NotificationService.getInstance(getApplication()).scheduleTaskNotification(
                            taskId = insertedId,
                            title = title,
                            body = if (notes.isNotEmpty()) notes else "Schedule starts in $reminderMinutes minutes",
                            scheduledTimeMs = executionTimeMs,
                            isAlarm = isAlarm
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun toggleScheduleCompleted(schedule: ScheduleEntity) {
        viewModelScope.launch {
            val newCompleted = !schedule.isCompleted
            repository.updateSchedule(schedule.copy(isCompleted = newCompleted))
            
            val notificationService = com.example.notification.NotificationService.getInstance(getApplication())
            if (newCompleted) {
                notificationService.cancelNotification(schedule.id)
            } else {
                if (!schedule.isAllDay && schedule.reminderMinutes >= 0) {
                    try {
                        val dateTimeStr = "${schedule.startDate} ${schedule.startTime}"
                        val sdf = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US)
                        val scheduledTimeMs = sdf.parse(dateTimeStr)?.time ?: 0L
                        val executionTimeMs = scheduledTimeMs - (schedule.reminderMinutes * 60 * 1000)
                        if (executionTimeMs > System.currentTimeMillis()) {
                            notificationService.scheduleTaskNotification(
                                taskId = schedule.id,
                                title = schedule.title,
                                body = if (schedule.notes.isNotEmpty()) schedule.notes else "Schedule starts in ${schedule.reminderMinutes} minutes",
                                scheduledTimeMs = executionTimeMs,
                                isAlarm = schedule.isAlarm
                            )
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    fun deleteSchedule(schedule: ScheduleEntity) {
        viewModelScope.launch {
            repository.deleteSchedule(schedule)
            com.example.notification.NotificationService.getInstance(getApplication()).cancelNotification(schedule.id)
        }
    }

    // CRUD Category operations
    fun addCategory(name: String, colorHex: String, iconName: String) {
        viewModelScope.launch {
            val nextOrder = (categories.value.maxOfOrNull { it.displayOrder } ?: -1) + 1
            repository.insertCategory(
                CategoryEntity(
                    id = name.lowercase().replace(" ", "_"),
                    name = name,
                    colorHex = colorHex,
                    iconName = iconName,
                    displayOrder = nextOrder
                )
            )
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    fun reorderCategory(category: CategoryEntity, moveUp: Boolean) {
        viewModelScope.launch {
            val list = categories.value.toMutableList()
            val index = list.indexOfFirst { it.id == category.id }
            if (index == -1) return@launch

            if (moveUp && index > 0) {
                val temp = list[index]
                list[index] = list[index - 1]
                list[index - 1] = temp
            } else if (!moveUp && index < list.size - 1) {
                val temp = list[index]
                list[index] = list[index + 1]
                list[index + 1] = temp
            }

            // Save new order
            list.forEachIndexed { i, cat ->
                repository.updateCategory(cat.copy(displayOrder = i))
            }
        }
    }

    // Preferences Actions
    fun updateTheme(themeMode: String) {
        viewModelScope.launch {
            repository.saveThemePreference(themeMode)
        }
    }

    fun updateAccentColor(colorHex: String) {
        viewModelScope.launch {
            repository.saveAccentColorPreference(colorHex)
        }
    }

    fun updateOverdueBehavior(behavior: String) {
        viewModelScope.launch {
            repository.saveOverdueBehaviorPreference(behavior)
        }
    }

    fun updateDefaultSound(sound: String) {
        viewModelScope.launch {
            repository.saveDefaultSoundPreference(sound)
        }
    }

    fun updateLanguage(language: String) {
        viewModelScope.launch {
            repository.saveLanguagePreference(language)
        }
    }

    fun clearDatabase() {
        viewModelScope.launch {
            repository.clearAllSchedules()
            // Re-populate with defaults
            repository.prepopulateIfNeeded()
        }
    }
}

data class CalendarDay(
    val dayOfWeek: String,  // Mon, Tue, etc.
    val dayOfMonth: String, // 15, 16, etc.
    val fullDate: String    // YYYY-MM-DD
)
