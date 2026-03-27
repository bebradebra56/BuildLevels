package com.buildleve.levesobuild.data.repository

import com.buildleve.levesobuild.data.db.AppDatabase
import com.buildleve.levesobuild.data.db.entity.*
import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {

    // Projects
    fun getAllProjects(): Flow<List<Project>> = db.projectDao().getAllProjects()
    suspend fun insertProject(project: Project): Long = db.projectDao().insert(project)
    suspend fun updateProject(project: Project) = db.projectDao().update(project)
    suspend fun deleteProject(project: Project) = db.projectDao().delete(project)
    suspend fun getProjectById(id: Long): Project? = db.projectDao().getById(id)
    fun getProjectCount(): Flow<Int> = db.projectDao().getCount()

    // Floors
    fun getFloorsByProject(projectId: Long): Flow<List<Floor>> = db.floorDao().getByProject(projectId)
    suspend fun insertFloor(floor: Floor): Long = db.floorDao().insert(floor)
    suspend fun updateFloor(floor: Floor) = db.floorDao().update(floor)
    suspend fun deleteFloor(floor: Floor) = db.floorDao().delete(floor)
    suspend fun getFloorById(id: Long): Floor? = db.floorDao().getById(id)
    fun getCompletedFloorCount(projectId: Long): Flow<Int> = db.floorDao().getCompletedCount(projectId)
    fun getTotalFloorCount(projectId: Long): Flow<Int> = db.floorDao().getTotalCount(projectId)

    // Rooms
    fun getRoomsByFloor(floorId: Long): Flow<List<ConstructionRoom>> = db.roomDao().getByFloor(floorId)
    fun getRoomsByProject(projectId: Long): Flow<List<ConstructionRoom>> = db.roomDao().getByProject(projectId)
    suspend fun insertRoom(room: ConstructionRoom): Long = db.roomDao().insert(room)
    suspend fun updateRoom(room: ConstructionRoom) = db.roomDao().update(room)
    suspend fun deleteRoom(room: ConstructionRoom) = db.roomDao().delete(room)
    suspend fun getRoomById(id: Long): ConstructionRoom? = db.roomDao().getById(id)

    // Tasks
    fun getAllTasks(): Flow<List<Task>> = db.taskDao().getAll()
    fun getTasksByProject(projectId: Long): Flow<List<Task>> = db.taskDao().getByProject(projectId)
    fun getTasksByFloor(floorId: Long): Flow<List<Task>> = db.taskDao().getByFloor(floorId)
    suspend fun insertTask(task: Task): Long = db.taskDao().insert(task)
    suspend fun updateTask(task: Task) = db.taskDao().update(task)
    suspend fun deleteTask(task: Task) = db.taskDao().delete(task)
    fun getOpenTaskCount(): Flow<Int> = db.taskDao().getOpenCount()
    fun getCompletedTaskCount(): Flow<Int> = db.taskDao().getCompletedCount()
    fun getOpenTaskCountByProject(projectId: Long): Flow<Int> = db.taskDao().getOpenCountByProject(projectId)

    // Materials
    fun getAllMaterials(): Flow<List<Material>> = db.materialDao().getAll()
    fun getMaterialsByProject(projectId: Long): Flow<List<Material>> = db.materialDao().getByProject(projectId)
    fun getMaterialsByFloor(floorId: Long): Flow<List<Material>> = db.materialDao().getByFloor(floorId)
    suspend fun insertMaterial(material: Material): Long = db.materialDao().insert(material)
    suspend fun updateMaterial(material: Material) = db.materialDao().update(material)
    suspend fun deleteMaterial(material: Material) = db.materialDao().delete(material)
    fun getMaterialCount(): Flow<Int> = db.materialDao().getCount()

    // Issues
    fun getAllIssues(): Flow<List<Issue>> = db.issueDao().getAll()
    fun getIssuesByProject(projectId: Long): Flow<List<Issue>> = db.issueDao().getByProject(projectId)
    fun getIssuesByFloor(floorId: Long): Flow<List<Issue>> = db.issueDao().getByFloor(floorId)
    suspend fun insertIssue(issue: Issue): Long = db.issueDao().insert(issue)
    suspend fun updateIssue(issue: Issue) = db.issueDao().update(issue)
    suspend fun deleteIssue(issue: Issue) = db.issueDao().delete(issue)
    fun getOpenIssueCount(): Flow<Int> = db.issueDao().getOpenCount()
    fun getResolvedIssueCount(): Flow<Int> = db.issueDao().getResolvedCount()

    // Photos
    fun getAllPhotos(): Flow<List<Photo>> = db.photoDao().getAll()
    fun getPhotosByProject(projectId: Long): Flow<List<Photo>> = db.photoDao().getByProject(projectId)
    fun getPhotosByFloor(floorId: Long): Flow<List<Photo>> = db.photoDao().getByFloor(floorId)
    suspend fun insertPhoto(photo: Photo): Long = db.photoDao().insert(photo)
    suspend fun updatePhoto(photo: Photo) = db.photoDao().update(photo)
    suspend fun deletePhoto(photo: Photo) = db.photoDao().delete(photo)
    fun getPhotoCount(): Flow<Int> = db.photoDao().getCount()
    fun getRecentPhotos(): Flow<List<Photo>> = db.photoDao().getRecent()

    // Workers
    fun getAllWorkers(): Flow<List<Worker>> = db.workerDao().getAll()
    suspend fun insertWorker(worker: Worker): Long = db.workerDao().insert(worker)
    suspend fun updateWorker(worker: Worker) = db.workerDao().update(worker)
    suspend fun deleteWorker(worker: Worker) = db.workerDao().delete(worker)
    fun getWorkerCount(): Flow<Int> = db.workerDao().getCount()

    // Tools
    fun getAllTools(): Flow<List<Tool>> = db.toolDao().getAll()
    suspend fun insertTool(tool: Tool): Long = db.toolDao().insert(tool)
    suspend fun updateTool(tool: Tool) = db.toolDao().update(tool)
    suspend fun deleteTool(tool: Tool) = db.toolDao().delete(tool)
    suspend fun getToolCount(): Int = db.toolDao().getCount()

    // Activity Logs
    fun getAllActivityLogs(): Flow<List<ActivityLog>> = db.activityLogDao().getAll()
    fun getRecentActivityLogs(): Flow<List<ActivityLog>> = db.activityLogDao().getRecent()
    suspend fun logActivity(projectId: Long = 0, action: String, description: String) {
        db.activityLogDao().insert(ActivityLog(projectId = projectId, action = action, description = description))
    }

    // Schedule Events
    fun getAllScheduleEvents(): Flow<List<ScheduleEvent>> = db.scheduleEventDao().getAll()
    fun getScheduleEventsByProject(projectId: Long): Flow<List<ScheduleEvent>> = db.scheduleEventDao().getByProject(projectId)
    fun getScheduleEventsByDate(date: String): Flow<List<ScheduleEvent>> = db.scheduleEventDao().getByDate(date)
    suspend fun insertScheduleEvent(event: ScheduleEvent): Long = db.scheduleEventDao().insert(event)
    suspend fun updateScheduleEvent(event: ScheduleEvent) = db.scheduleEventDao().update(event)
    suspend fun deleteScheduleEvent(event: ScheduleEvent) = db.scheduleEventDao().delete(event)

    // Notifications
    fun getAllNotifications(): Flow<List<AppNotification>> = db.notificationDao().getAll()
    fun getUnreadNotificationCount(): Flow<Int> = db.notificationDao().getUnreadCount()
    suspend fun insertNotification(notification: AppNotification): Long = db.notificationDao().insert(notification)
    suspend fun markAllNotificationsRead() = db.notificationDao().markAllRead()

    suspend fun initializeDefaultTools() {
        if (getToolCount() == 0) {
            val defaultTools = listOf(
                Tool(name = "Hammer", category = "Hand Tools"),
                Tool(name = "Screwdriver Set", category = "Hand Tools"),
                Tool(name = "Measuring Tape", category = "Measurement"),
                Tool(name = "Level", category = "Measurement"),
                Tool(name = "Drill", category = "Power Tools"),
                Tool(name = "Circular Saw", category = "Power Tools"),
                Tool(name = "Angle Grinder", category = "Power Tools"),
                Tool(name = "Concrete Mixer", category = "Heavy Equipment"),
                Tool(name = "Scaffolding", category = "Safety"),
                Tool(name = "Ladder", category = "Safety"),
                Tool(name = "Safety Helmet", category = "Safety Gear"),
                Tool(name = "Work Gloves", category = "Safety Gear"),
                Tool(name = "Welding Machine", category = "Power Tools"),
                Tool(name = "Tile Cutter", category = "Power Tools"),
                Tool(name = "Paintbrush Set", category = "Finishing"),
                Tool(name = "Paint Roller", category = "Finishing"),
                Tool(name = "Plumbing Wrench", category = "Plumbing"),
                Tool(name = "Pipe Cutter", category = "Plumbing"),
                Tool(name = "Wire Stripper", category = "Electrical"),
                Tool(name = "Multimeter", category = "Electrical")
            )
            defaultTools.forEach { insertTool(it) }
        }
    }
}
