package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ScheduleRepository(
    private val categoryDao: CategoryDao,
    private val scheduleDao: ScheduleDao,
    private val preferenceDao: PreferenceDao
) {
    val allCategories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
    val allSchedules: Flow<List<ScheduleEntity>> = scheduleDao.getAllSchedules()

    fun getSchedulesByDate(date: String): Flow<List<ScheduleEntity>> {
        return scheduleDao.getSchedulesByDate(date)
    }

    suspend fun insertCategory(category: CategoryEntity) {
        categoryDao.insertCategory(category)
    }

    suspend fun updateCategory(category: CategoryEntity) {
        categoryDao.updateCategory(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        categoryDao.deleteCategory(category)
    }

    suspend fun deleteCategoryById(id: String) {
        categoryDao.deleteCategoryById(id)
    }

    suspend fun insertSchedule(schedule: ScheduleEntity): Long {
        return scheduleDao.insertSchedule(schedule)
    }

    suspend fun updateSchedule(schedule: ScheduleEntity) {
        scheduleDao.updateSchedule(schedule)
    }

    suspend fun deleteSchedule(schedule: ScheduleEntity) {
        scheduleDao.deleteSchedule(schedule)
    }

    suspend fun deleteScheduleById(id: Int) {
        scheduleDao.deleteScheduleById(id)
    }

    suspend fun clearAllSchedules() {
        scheduleDao.clearAllSchedules()
    }

    // Preferences Operations
    fun getThemePreference(): Flow<PreferenceEntity?> {
        return preferenceDao.getPreference("theme_mode")
    }

    suspend fun saveThemePreference(themeMode: String) {
        preferenceDao.insertPreference(PreferenceEntity("theme_mode", themeMode))
    }

    fun getAccentColorPreference(): Flow<PreferenceEntity?> {
        return preferenceDao.getPreference("accent_color")
    }

    suspend fun saveAccentColorPreference(colorHex: String) {
        preferenceDao.insertPreference(PreferenceEntity("accent_color", colorHex))
    }

    fun getOverdueBehaviorPreference(): Flow<PreferenceEntity?> {
        return preferenceDao.getPreference("overdue_behavior")
    }

    suspend fun saveOverdueBehaviorPreference(behavior: String) {
        preferenceDao.insertPreference(PreferenceEntity("overdue_behavior", behavior))
    }

    fun getDefaultSoundPreference(): Flow<PreferenceEntity?> {
        return preferenceDao.getPreference("default_sound")
    }

    suspend fun saveDefaultSoundPreference(sound: String) {
        preferenceDao.insertPreference(PreferenceEntity("default_sound", sound))
    }

    fun getLanguagePreference(): Flow<PreferenceEntity?> {
        return preferenceDao.getPreference("language_mode")
    }

    suspend fun saveLanguagePreference(language: String) {
        preferenceDao.insertPreference(PreferenceEntity("language_mode", language))
    }

    // Prepopulate default categories and some beautiful tasks
    suspend fun prepopulateIfNeeded() {
        val categories = categoryDao.getAllCategories().firstOrNull()
        if (categories.isNullOrEmpty()) {
            val defaultCategories = listOf(
                CategoryEntity("work", "Work", "#3b82f6", "work", 0),
                CategoryEntity("personal", "Personal", "#a855f7", "person", 1),
                CategoryEntity("fitness", "Fitness", "#10b981", "favorite", 2)
            )
            categoryDao.insertCategories(defaultCategories)

            // Populate some tasks for today
            val todayDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
            
            val task1 = ScheduleEntity(
                title = "Morning Sync",
                startDate = todayDateStr,
                startTime = "09:00 AM",
                endDate = todayDateStr,
                endTime = "10:00 AM",
                categoryId = "work",
                isCompleted = false,
                notes = "Daily standup meeting with the development team."
            )

            val task2 = ScheduleEntity(
                title = "Gym Session",
                startDate = todayDateStr,
                startTime = "12:30 PM",
                endDate = todayDateStr,
                endTime = "01:30 PM",
                categoryId = "fitness",
                isCompleted = true,
                isRepeating = true,
                repeatType = "Daily",
                notes = "Cardio and strength training session."
            )

            val task3 = ScheduleEntity(
                title = "Grocery Shopping",
                startDate = todayDateStr,
                startTime = "05:00 PM",
                endDate = todayDateStr,
                endTime = "06:00 PM",
                categoryId = "personal",
                isCompleted = false,
                notes = "Buy vegetables, milk, eggs, and coffee beans."
            )

            scheduleDao.insertSchedule(task1)
            scheduleDao.insertSchedule(task2)
            scheduleDao.insertSchedule(task3)

            // Save default configurations
            saveThemePreference("System")
            saveAccentColorPreference("#0058bc") // San Francisco Blue
            saveOverdueBehaviorPreference("Auto-carry over")
            saveDefaultSoundPreference("Chime")
            saveLanguagePreference("Bahasa Indonesia")
        }
    }
}
