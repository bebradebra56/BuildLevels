package com.buildleve.levesobuild.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.buildleve.levesobuild.data.db.dao.*
import com.buildleve.levesobuild.data.db.entity.*

@Database(
    entities = [
        Project::class,
        Floor::class,
        ConstructionRoom::class,
        Task::class,
        Material::class,
        Issue::class,
        Photo::class,
        Worker::class,
        Tool::class,
        ActivityLog::class,
        ScheduleEvent::class,
        AppNotification::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun floorDao(): FloorDao
    abstract fun roomDao(): RoomDao
    abstract fun taskDao(): TaskDao
    abstract fun materialDao(): MaterialDao
    abstract fun issueDao(): IssueDao
    abstract fun photoDao(): PhotoDao
    abstract fun workerDao(): WorkerDao
    abstract fun toolDao(): ToolDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun scheduleEventDao(): ScheduleEventDao
    abstract fun notificationDao(): NotificationDao
}
