package com.buildleve.levesobuild.data.db.dao

import androidx.room.*
import com.buildleve.levesobuild.data.db.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(project: Project): Long

    @Update
    suspend fun update(project: Project)

    @Delete
    suspend fun delete(project: Project)

    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    fun getAllProjects(): Flow<List<Project>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getById(id: Long): Project?

    @Query("SELECT COUNT(*) FROM projects")
    fun getCount(): Flow<Int>
}

@Dao
interface FloorDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(floor: Floor): Long

    @Update
    suspend fun update(floor: Floor)

    @Delete
    suspend fun delete(floor: Floor)

    @Query("SELECT * FROM floors WHERE projectId = :projectId ORDER BY level DESC")
    fun getByProject(projectId: Long): Flow<List<Floor>>

    @Query("SELECT * FROM floors WHERE id = :id")
    suspend fun getById(id: Long): Floor?

    @Query("SELECT COUNT(*) FROM floors WHERE projectId = :projectId AND isCompleted = 1")
    fun getCompletedCount(projectId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM floors WHERE projectId = :projectId")
    fun getTotalCount(projectId: Long): Flow<Int>
}

@Dao
interface RoomDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(room: ConstructionRoom): Long

    @Update
    suspend fun update(room: ConstructionRoom)

    @Delete
    suspend fun delete(room: ConstructionRoom)

    @Query("SELECT * FROM rooms WHERE floorId = :floorId ORDER BY name ASC")
    fun getByFloor(floorId: Long): Flow<List<ConstructionRoom>>

    @Query("SELECT * FROM rooms WHERE projectId = :projectId ORDER BY name ASC")
    fun getByProject(projectId: Long): Flow<List<ConstructionRoom>>

    @Query("SELECT * FROM rooms WHERE id = :id")
    suspend fun getById(id: Long): ConstructionRoom?
}

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getByProject(projectId: Long): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE floorId = :floorId ORDER BY createdAt DESC")
    fun getByFloor(floorId: Long): Flow<List<Task>>

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 0")
    fun getOpenCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1")
    fun getCompletedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE projectId = :projectId AND isCompleted = 0")
    fun getOpenCountByProject(projectId: Long): Flow<Int>
}

@Dao
interface MaterialDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(material: Material): Long

    @Update
    suspend fun update(material: Material)

    @Delete
    suspend fun delete(material: Material)

    @Query("SELECT * FROM materials ORDER BY name ASC")
    fun getAll(): Flow<List<Material>>

    @Query("SELECT * FROM materials WHERE projectId = :projectId ORDER BY name ASC")
    fun getByProject(projectId: Long): Flow<List<Material>>

    @Query("SELECT * FROM materials WHERE floorId = :floorId ORDER BY name ASC")
    fun getByFloor(floorId: Long): Flow<List<Material>>

    @Query("SELECT COUNT(*) FROM materials")
    fun getCount(): Flow<Int>
}

@Dao
interface IssueDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(issue: Issue): Long

    @Update
    suspend fun update(issue: Issue)

    @Delete
    suspend fun delete(issue: Issue)

    @Query("SELECT * FROM issues ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Issue>>

    @Query("SELECT * FROM issues WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getByProject(projectId: Long): Flow<List<Issue>>

    @Query("SELECT * FROM issues WHERE floorId = :floorId ORDER BY createdAt DESC")
    fun getByFloor(floorId: Long): Flow<List<Issue>>

    @Query("SELECT COUNT(*) FROM issues WHERE isResolved = 0")
    fun getOpenCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM issues WHERE isResolved = 1")
    fun getResolvedCount(): Flow<Int>
}

@Dao
interface PhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: Photo): Long

    @Update
    suspend fun update(photo: Photo)

    @Delete
    suspend fun delete(photo: Photo)

    @Query("SELECT * FROM photos ORDER BY takenAt DESC")
    fun getAll(): Flow<List<Photo>>

    @Query("SELECT * FROM photos WHERE projectId = :projectId ORDER BY takenAt DESC")
    fun getByProject(projectId: Long): Flow<List<Photo>>

    @Query("SELECT * FROM photos WHERE floorId = :floorId ORDER BY takenAt DESC")
    fun getByFloor(floorId: Long): Flow<List<Photo>>

    @Query("SELECT COUNT(*) FROM photos")
    fun getCount(): Flow<Int>

    @Query("SELECT * FROM photos ORDER BY takenAt DESC LIMIT 6")
    fun getRecent(): Flow<List<Photo>>
}

@Dao
interface WorkerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(worker: Worker): Long

    @Update
    suspend fun update(worker: Worker)

    @Delete
    suspend fun delete(worker: Worker)

    @Query("SELECT * FROM workers ORDER BY name ASC")
    fun getAll(): Flow<List<Worker>>

    @Query("SELECT COUNT(*) FROM workers")
    fun getCount(): Flow<Int>
}

@Dao
interface ToolDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tool: Tool): Long

    @Update
    suspend fun update(tool: Tool)

    @Delete
    suspend fun delete(tool: Tool)

    @Query("SELECT * FROM tools ORDER BY category ASC, name ASC")
    fun getAll(): Flow<List<Tool>>

    @Query("SELECT COUNT(*) FROM tools")
    suspend fun getCount(): Int
}

@Dao
interface ActivityLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ActivityLog): Long

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun getAll(): Flow<List<ActivityLog>>

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 20")
    fun getRecent(): Flow<List<ActivityLog>>
}

@Dao
interface ScheduleEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: ScheduleEvent): Long

    @Update
    suspend fun update(event: ScheduleEvent)

    @Delete
    suspend fun delete(event: ScheduleEvent)

    @Query("SELECT * FROM schedule_events ORDER BY date ASC")
    fun getAll(): Flow<List<ScheduleEvent>>

    @Query("SELECT * FROM schedule_events WHERE projectId = :projectId ORDER BY date ASC")
    fun getByProject(projectId: Long): Flow<List<ScheduleEvent>>

    @Query("SELECT * FROM schedule_events WHERE date = :date ORDER BY title ASC")
    fun getByDate(date: String): Flow<List<ScheduleEvent>>
}

@Dao
interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: AppNotification): Long

    @Update
    suspend fun update(notification: AppNotification)

    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun getAll(): Flow<List<AppNotification>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()
}
