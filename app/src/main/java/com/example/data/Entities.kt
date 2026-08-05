package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: String,
    val iconName: String,
    val displayOrder: Int,
    val isActive: Boolean = true
)

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val startDate: String, // YYYY-MM-DD
    val startTime: String, // hh:mm a (e.g., "09:00 AM")
    val endDate: String,   // YYYY-MM-DD
    val endTime: String,   // hh:mm a (e.g., "10:00 AM")
    val isAllDay: Boolean = false,
    val categoryId: String,
    val isCompleted: Boolean = false,
    val isRepeating: Boolean = false,
    val repeatType: String = "None", // None, Daily, Weekly, Custom
    val reminderMinutes: Int = 15,
    val notes: String = "",
    val isAlarm: Boolean = false
)

@Entity(tableName = "preferences")
data class PreferenceEntity(
    @PrimaryKey val key: String,
    val value: String
)
