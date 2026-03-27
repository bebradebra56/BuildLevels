package com.buildleve.levesobuild.viewmodel

import androidx.lifecycle.*
import com.buildleve.levesobuild.data.db.entity.*
import com.buildleve.levesobuild.data.preferences.UserPreferences
import com.buildleve.levesobuild.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ─── Project ViewModel ───────────────────────────────────────────────────────

class ProjectViewModel(private val repo: AppRepository) : ViewModel() {
    val projects = repo.getAllProjects().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val projectCount = repo.getProjectCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)

    fun addProject(project: Project, onDone: (Long) -> Unit = {}) = viewModelScope.launch {
        val id = repo.insertProject(project)
        repo.logActivity(id, "Project Created", "New project \"${project.name}\" was created")
        onDone(id)
    }

    fun deleteProject(project: Project) = viewModelScope.launch {
        repo.deleteProject(project)
        repo.logActivity(0, "Project Deleted", "Project \"${project.name}\" was deleted")
    }

    fun getFloorProgress(projectId: Long): Flow<Float> {
        val total = repo.getTotalFloorCount(projectId)
        val completed = repo.getCompletedFloorCount(projectId)
        return total.combine(completed) { t, c -> if (t == 0) 0f else c.toFloat() / t }
    }

    fun getOpenTaskCount(projectId: Long) = repo.getOpenTaskCountByProject(projectId)
}

class ProjectViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProjectViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProjectViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Floor ViewModel ─────────────────────────────────────────────────────────

class FloorViewModel(private val repo: AppRepository) : ViewModel() {
    private val _projectId = MutableStateFlow(0L)

    val floors = _projectId.flatMapLatest { pid ->
        if (pid == 0L) flowOf(emptyList()) else repo.getFloorsByProject(pid)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setProjectId(id: Long) { _projectId.value = id }

    fun addFloor(floor: Floor, onDone: () -> Unit = {}) = viewModelScope.launch {
        repo.insertFloor(floor)
        repo.logActivity(floor.projectId, "Floor Added", "Floor \"${floor.name}\" was added")
        onDone()
    }

    fun toggleComplete(floor: Floor) = viewModelScope.launch {
        val updated = floor.copy(isCompleted = !floor.isCompleted)
        repo.updateFloor(updated)
        if (updated.isCompleted) {
            repo.logActivity(floor.projectId, "Floor Completed", "Floor \"${floor.name}\" marked as complete")
        }
    }

    fun deleteFloor(floor: Floor) = viewModelScope.launch {
        repo.deleteFloor(floor)
    }
}

class FloorViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FloorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FloorViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Room ViewModel ──────────────────────────────────────────────────────────

class RoomViewModel(private val repo: AppRepository) : ViewModel() {
    private val _floorId = MutableStateFlow(0L)

    val rooms = _floorId.flatMapLatest { fid ->
        if (fid == 0L) flowOf(emptyList()) else repo.getRoomsByFloor(fid)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setFloorId(id: Long) { _floorId.value = id }

    fun addRoom(room: ConstructionRoom, onDone: () -> Unit = {}) = viewModelScope.launch {
        repo.insertRoom(room)
        repo.logActivity(room.projectId, "Room Added", "Room \"${room.name}\" was added")
        onDone()
    }

    fun deleteRoom(room: ConstructionRoom) = viewModelScope.launch {
        repo.deleteRoom(room)
    }
}

class RoomViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoomViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RoomViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Task ViewModel ──────────────────────────────────────────────────────────

class TaskViewModel(private val repo: AppRepository) : ViewModel() {
    val allTasks = repo.getAllTasks().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val openCount = repo.getOpenTaskCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)
    val completedCount = repo.getCompletedTaskCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)

    private val _filterId = MutableStateFlow(0L to "project")
    val filteredTasks = _filterId.flatMapLatest { (id, type) ->
        when {
            id == 0L -> repo.getAllTasks()
            type == "floor" -> repo.getTasksByFloor(id)
            else -> repo.getTasksByProject(id)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun filterByProject(projectId: Long) { _filterId.value = projectId to "project" }
    fun filterByFloor(floorId: Long) { _filterId.value = floorId to "floor" }
    fun clearFilter() { _filterId.value = 0L to "project" }

    fun addTask(task: Task, onDone: () -> Unit = {}) = viewModelScope.launch {
        repo.insertTask(task)
        repo.logActivity(task.projectId, "Task Added", "Task \"${task.title}\" was added")
        onDone()
    }

    fun toggleComplete(task: Task) = viewModelScope.launch {
        val updated = task.copy(isCompleted = !task.isCompleted)
        repo.updateTask(updated)
        if (updated.isCompleted) {
            repo.logActivity(task.projectId, "Task Completed", "Task \"${task.title}\" was completed")
        }
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        repo.deleteTask(task)
    }
}

class TaskViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Material ViewModel ──────────────────────────────────────────────────────

class MaterialViewModel(private val repo: AppRepository) : ViewModel() {
    val allMaterials = repo.getAllMaterials().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val materialCount = repo.getMaterialCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)

    private val _filterId = MutableStateFlow(0L to "project")
    val filteredMaterials = _filterId.flatMapLatest { (id, type) ->
        when {
            id == 0L -> repo.getAllMaterials()
            type == "floor" -> repo.getMaterialsByFloor(id)
            else -> repo.getMaterialsByProject(id)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun filterByProject(projectId: Long) { _filterId.value = projectId to "project" }
    fun filterByFloor(floorId: Long) { _filterId.value = floorId to "floor" }
    fun clearFilter() { _filterId.value = 0L to "project" }

    fun addMaterial(material: Material, onDone: () -> Unit = {}) = viewModelScope.launch {
        repo.insertMaterial(material)
        repo.logActivity(material.projectId, "Material Added", "Material \"${material.name}\" was added")
        onDone()
    }

    fun deleteMaterial(material: Material) = viewModelScope.launch {
        repo.deleteMaterial(material)
    }
}

class MaterialViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MaterialViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MaterialViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Issue ViewModel ─────────────────────────────────────────────────────────

class IssueViewModel(private val repo: AppRepository) : ViewModel() {
    val allIssues = repo.getAllIssues().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val openCount = repo.getOpenIssueCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)
    val resolvedCount = repo.getResolvedIssueCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)

    private val _filterId = MutableStateFlow(0L to "project")
    val filteredIssues = _filterId.flatMapLatest { (id, type) ->
        when {
            id == 0L -> repo.getAllIssues()
            type == "floor" -> repo.getIssuesByFloor(id)
            else -> repo.getIssuesByProject(id)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun filterByProject(projectId: Long) { _filterId.value = projectId to "project" }
    fun filterByFloor(floorId: Long) { _filterId.value = floorId to "floor" }
    fun clearFilter() { _filterId.value = 0L to "project" }

    fun addIssue(issue: Issue, onDone: () -> Unit = {}) = viewModelScope.launch {
        repo.insertIssue(issue)
        repo.logActivity(issue.projectId, "Issue Reported", "Issue \"${issue.title}\" was reported")
        onDone()
    }

    fun toggleResolved(issue: Issue) = viewModelScope.launch {
        val updated = issue.copy(isResolved = !issue.isResolved)
        repo.updateIssue(updated)
        if (updated.isResolved) {
            repo.logActivity(issue.projectId, "Issue Resolved", "Issue \"${issue.title}\" was resolved")
        }
    }

    fun deleteIssue(issue: Issue) = viewModelScope.launch {
        repo.deleteIssue(issue)
    }
}

class IssueViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(IssueViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return IssueViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Photo ViewModel ─────────────────────────────────────────────────────────

class PhotoViewModel(private val repo: AppRepository) : ViewModel() {
    val allPhotos = repo.getAllPhotos().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val photoCount = repo.getPhotoCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)
    val recentPhotos = repo.getRecentPhotos().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _filterId = MutableStateFlow(0L to "project")
    val filteredPhotos = _filterId.flatMapLatest { (id, type) ->
        when {
            id == 0L -> repo.getAllPhotos()
            type == "floor" -> repo.getPhotosByFloor(id)
            else -> repo.getPhotosByProject(id)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun filterByProject(projectId: Long) { _filterId.value = projectId to "project" }
    fun filterByFloor(floorId: Long) { _filterId.value = floorId to "floor" }
    fun clearFilter() { _filterId.value = 0L to "project" }

    fun addPhoto(photo: Photo, onDone: () -> Unit = {}) = viewModelScope.launch {
        repo.insertPhoto(photo)
        repo.logActivity(photo.projectId, "Photo Added", "A new photo was uploaded")
        onDone()
    }

    fun deletePhoto(photo: Photo) = viewModelScope.launch {
        repo.deletePhoto(photo)
    }
}

class PhotoViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PhotoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PhotoViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Team ViewModel ──────────────────────────────────────────────────────────

class TeamViewModel(private val repo: AppRepository) : ViewModel() {
    val workers = repo.getAllWorkers().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val workerCount = repo.getWorkerCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)

    fun addWorker(worker: Worker, onDone: () -> Unit = {}) = viewModelScope.launch {
        repo.insertWorker(worker)
        repo.logActivity(0, "Worker Added", "${worker.name} (${worker.role}) joined the team")
        onDone()
    }

    fun deleteWorker(worker: Worker) = viewModelScope.launch {
        repo.deleteWorker(worker)
    }
}

class TeamViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TeamViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TeamViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Tool ViewModel ──────────────────────────────────────────────────────────

class ToolViewModel(private val repo: AppRepository) : ViewModel() {
    val tools = repo.getAllTools().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addTool(tool: Tool, onDone: () -> Unit = {}) = viewModelScope.launch {
        repo.insertTool(tool)
        onDone()
    }

    fun deleteTool(tool: Tool) = viewModelScope.launch {
        repo.deleteTool(tool)
    }

    fun updateCount(tool: Tool, newCount: Int) = viewModelScope.launch {
        repo.updateTool(tool.copy(count = newCount.coerceAtLeast(0)))
    }
}

class ToolViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ToolViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ToolViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Schedule ViewModel ──────────────────────────────────────────────────────

class ScheduleViewModel(private val repo: AppRepository) : ViewModel() {
    val allEvents = repo.getAllScheduleEvents().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun getEventsByDate(date: String) = repo.getScheduleEventsByDate(date)

    fun addEvent(event: ScheduleEvent, onDone: () -> Unit = {}) = viewModelScope.launch {
        repo.insertScheduleEvent(event)
        repo.logActivity(event.projectId, "Event Scheduled", "\"${event.title}\" scheduled for ${event.date}")
        onDone()
    }

    fun deleteEvent(event: ScheduleEvent) = viewModelScope.launch {
        repo.deleteScheduleEvent(event)
    }
}

class ScheduleViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScheduleViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScheduleViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Activity ViewModel ──────────────────────────────────────────────────────

class ActivityViewModel(private val repo: AppRepository) : ViewModel() {
    val logs = repo.getAllActivityLogs().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val recentLogs = repo.getRecentActivityLogs().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}

class ActivityViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ActivityViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ActivityViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Notification ViewModel ──────────────────────────────────────────────────

class NotificationViewModel(private val repo: AppRepository) : ViewModel() {
    val notifications = repo.getAllNotifications().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val unreadCount = repo.getUnreadNotificationCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)

    fun markAllRead() = viewModelScope.launch {
        repo.markAllNotificationsRead()
    }

    fun addNotification(notification: AppNotification) = viewModelScope.launch {
        repo.insertNotification(notification)
    }
}

class NotificationViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotificationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NotificationViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

// ─── Settings ViewModel ──────────────────────────────────────────────────────

class SettingsViewModel(
    private val repo: AppRepository,
    private val prefs: UserPreferences
) : ViewModel() {
    val theme = prefs.theme.stateIn(viewModelScope, SharingStarted.Lazily, "SYSTEM")
    val units = prefs.units.stateIn(viewModelScope, SharingStarted.Lazily, "METRIC")
    val notificationsEnabled = prefs.notificationsEnabled.stateIn(viewModelScope, SharingStarted.Lazily, true)
    val userName = prefs.userName.stateIn(viewModelScope, SharingStarted.Lazily, "")
    val userEmail = prefs.userEmail.stateIn(viewModelScope, SharingStarted.Lazily, "")
    val projectCount = repo.getProjectCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)
    val workerCount = repo.getWorkerCount().stateIn(viewModelScope, SharingStarted.Lazily, 0)

    fun setTheme(t: String) = viewModelScope.launch { prefs.setTheme(t) }
    fun setUnits(u: String) = viewModelScope.launch { prefs.setUnits(u) }
    fun setNotifications(e: Boolean) = viewModelScope.launch { prefs.setNotificationsEnabled(e) }
    fun setUserName(n: String) = viewModelScope.launch { prefs.setUserName(n) }
    fun setUserEmail(e: String) = viewModelScope.launch { prefs.setUserEmail(e) }
}

class SettingsViewModelFactory(
    private val repo: AppRepository,
    private val prefs: UserPreferences
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repo, prefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
