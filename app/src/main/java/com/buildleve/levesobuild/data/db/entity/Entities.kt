package com.buildleve.levesobuild.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val buildingType: String,
    val floorsCount: Int,
    val startDate: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "floors")
data class Floor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val level: Int,
    val notes: String = "",
    val isCompleted: Boolean = false
)

@Entity(tableName = "rooms")
data class ConstructionRoom(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val floorId: Long,
    val projectId: Long,
    val name: String,
    val type: String,
    val area: Float = 0f
)

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val floorId: Long = 0,
    val roomId: Long = 0,
    val title: String,
    val deadline: String,
    val priority: String = "MEDIUM",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "materials")
data class Material(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val floorId: Long = 0,
    val name: String,
    val quantity: Float,
    val unit: String,
    val supplier: String = ""
)

@Entity(tableName = "issues")
data class Issue(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val floorId: Long = 0,
    val roomId: Long = 0,
    val title: String,
    val description: String,
    val priority: String = "MEDIUM",
    val isResolved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "photos")
data class Photo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val floorId: Long = 0,
    val roomId: Long = 0,
    val uri: String,
    val category: String = "IN_PROGRESS",
    val description: String = "",
    val takenAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workers")
data class Worker(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String,
    val contact: String
)

@Entity(tableName = "tools")
data class Tool(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val count: Int = 1
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long = 0,
    val action: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "schedule_events")
data class ScheduleEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val description: String = "",
    val date: String,
    val type: String = "TASK"
)

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long = 0,
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
