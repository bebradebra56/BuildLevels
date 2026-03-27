package com.buildleve.levesobuild.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.buildleve.levesobuild.reog.presentation.app.appRepository
import com.buildleve.levesobuild.reog.presentation.app.userPreferences
import com.buildleve.levesobuild.ui.screens.activity.ActivityHistoryScreen
import com.buildleve.levesobuild.ui.screens.dashboard.DashboardScreen
import com.buildleve.levesobuild.ui.screens.floors.AddFloorScreen
import com.buildleve.levesobuild.ui.screens.floors.FloorDetailsScreen
import com.buildleve.levesobuild.ui.screens.floors.FloorsScreen
import com.buildleve.levesobuild.ui.screens.issues.CreateIssueScreen
import com.buildleve.levesobuild.ui.screens.issues.IssuesScreen
import com.buildleve.levesobuild.ui.screens.materials.AddMaterialScreen
import com.buildleve.levesobuild.ui.screens.materials.MaterialsScreen
import com.buildleve.levesobuild.ui.screens.notifications.NotificationsScreen
import com.buildleve.levesobuild.ui.screens.onboarding.OnboardingScreen
import com.buildleve.levesobuild.ui.screens.photos.AddPhotoScreen
import com.buildleve.levesobuild.ui.screens.photos.PhotosScreen
import com.buildleve.levesobuild.ui.screens.profile.ProfileScreen
import com.buildleve.levesobuild.ui.screens.projects.BuildingOverviewScreen
import com.buildleve.levesobuild.ui.screens.projects.CreateProjectScreen
import com.buildleve.levesobuild.ui.screens.projects.ProjectsScreen
import com.buildleve.levesobuild.ui.screens.reports.ReportsScreen
import com.buildleve.levesobuild.ui.screens.rooms.CreateRoomScreen
import com.buildleve.levesobuild.ui.screens.rooms.RoomsScreen
import com.buildleve.levesobuild.ui.screens.schedule.ScheduleScreen
import com.buildleve.levesobuild.ui.screens.settings.SettingsScreen
import com.buildleve.levesobuild.ui.screens.splash.SplashScreen
import com.buildleve.levesobuild.ui.screens.tasks.CreateTaskScreen
import com.buildleve.levesobuild.ui.screens.tasks.TasksScreen
import com.buildleve.levesobuild.ui.screens.team.AddWorkerScreen
import com.buildleve.levesobuild.ui.screens.team.TeamScreen
import com.buildleve.levesobuild.ui.screens.tools.ToolsScreen
import com.buildleve.levesobuild.viewmodel.*

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val DASHBOARD = "dashboard"
    const val PROJECTS = "projects"
    const val CREATE_PROJECT = "create_project"
    const val BUILDING_OVERVIEW = "building_overview/{projectId}"
    const val FLOORS = "floors/{projectId}"
    const val ADD_FLOOR = "add_floor/{projectId}"
    const val FLOOR_DETAILS = "floor_details/{floorId}/{projectId}"
    const val ROOMS = "rooms/{floorId}/{projectId}"
    const val CREATE_ROOM = "create_room/{floorId}/{projectId}"
    const val TASKS = "tasks?projectId={projectId}&floorId={floorId}"
    const val CREATE_TASK = "create_task?projectId={projectId}&floorId={floorId}"
    const val MATERIALS = "materials?projectId={projectId}&floorId={floorId}"
    const val ADD_MATERIAL = "add_material?projectId={projectId}&floorId={floorId}"
    const val ISSUES = "issues?projectId={projectId}&floorId={floorId}"
    const val CREATE_ISSUE = "create_issue?projectId={projectId}&floorId={floorId}"
    const val PHOTOS = "photos?projectId={projectId}&floorId={floorId}"
    const val ADD_PHOTO = "add_photo?projectId={projectId}&floorId={floorId}"
    const val SCHEDULE = "schedule"
    const val TEAM = "team"
    const val ADD_WORKER = "add_worker"
    const val TOOLS = "tools"
    const val REPORTS = "reports"
    const val ACTIVITY = "activity"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"

    fun buildingOverview(projectId: Long) = "building_overview/$projectId"
    fun floors(projectId: Long) = "floors/$projectId"
    fun addFloor(projectId: Long) = "add_floor/$projectId"
    fun floorDetails(floorId: Long, projectId: Long) = "floor_details/$floorId/$projectId"
    fun rooms(floorId: Long, projectId: Long) = "rooms/$floorId/$projectId"
    fun createRoom(floorId: Long, projectId: Long) = "create_room/$floorId/$projectId"
    fun tasks(projectId: Long = 0, floorId: Long = 0) = "tasks?projectId=$projectId&floorId=$floorId"
    fun createTask(projectId: Long = 0, floorId: Long = 0) = "create_task?projectId=$projectId&floorId=$floorId"
    fun materials(projectId: Long = 0, floorId: Long = 0) = "materials?projectId=$projectId&floorId=$floorId"
    fun addMaterial(projectId: Long = 0, floorId: Long = 0) = "add_material?projectId=$projectId&floorId=$floorId"
    fun issues(projectId: Long = 0, floorId: Long = 0) = "issues?projectId=$projectId&floorId=$floorId"
    fun createIssue(projectId: Long = 0, floorId: Long = 0) = "create_issue?projectId=$projectId&floorId=$floorId"
    fun photos(projectId: Long = 0, floorId: Long = 0) = "photos?projectId=$projectId&floorId=$floorId"
    fun addPhoto(projectId: Long = 0, floorId: Long = 0) = "add_photo?projectId=$projectId&floorId=$floorId"
}

data class BottomNavItem(val route: String, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

val bottomNavItems = listOf(
    BottomNavItem(Routes.DASHBOARD, "Home", Icons.Default.Home, Icons.Filled.Home),
    BottomNavItem(Routes.PROJECTS, "Projects", Icons.Default.Business, Icons.Filled.Business),
    BottomNavItem(Routes.SCHEDULE, "Schedule", Icons.Default.CalendarMonth, Icons.Filled.CalendarMonth),
    BottomNavItem(Routes.TEAM, "Team", Icons.Default.Group, Icons.Filled.Group),
    BottomNavItem(Routes.SETTINGS, "Settings", Icons.Default.Settings, Icons.Filled.Settings),
)

val bottomNavRoutes = bottomNavItems.map { it.route }.toSet()

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val repo = context.appRepository
    val prefs = context.userPreferences

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomNav = currentRoute in bottomNavRoutes ||
            currentRoute == Routes.TOOLS ||
            currentRoute == Routes.REPORTS ||
            currentRoute == Routes.ACTIVITY ||
            currentRoute == Routes.NOTIFICATIONS ||
            currentRoute == Routes.PROFILE

    val projectVmFactory = remember { ProjectViewModelFactory(repo) }
    val floorVmFactory = remember { FloorViewModelFactory(repo) }
    val roomVmFactory = remember { RoomViewModelFactory(repo) }
    val taskVmFactory = remember { TaskViewModelFactory(repo) }
    val materialVmFactory = remember { MaterialViewModelFactory(repo) }
    val issueVmFactory = remember { IssueViewModelFactory(repo) }
    val photoVmFactory = remember { PhotoViewModelFactory(repo) }
    val teamVmFactory = remember { TeamViewModelFactory(repo) }
    val toolVmFactory = remember { ToolViewModelFactory(repo) }
    val scheduleVmFactory = remember { ScheduleViewModelFactory(repo) }
    val activityVmFactory = remember { ActivityViewModelFactory(repo) }
    val notifVmFactory = remember { NotificationViewModelFactory(repo) }
    val settingsVmFactory = remember { SettingsViewModelFactory(repo, prefs) }

    val projectVm: ProjectViewModel = viewModel(factory = projectVmFactory)
    val floorVm: FloorViewModel = viewModel(factory = floorVmFactory)
    val roomVm: RoomViewModel = viewModel(factory = roomVmFactory)
    val taskVm: TaskViewModel = viewModel(factory = taskVmFactory)
    val materialVm: MaterialViewModel = viewModel(factory = materialVmFactory)
    val issueVm: IssueViewModel = viewModel(factory = issueVmFactory)
    val photoVm: PhotoViewModel = viewModel(factory = photoVmFactory)
    val teamVm: TeamViewModel = viewModel(factory = teamVmFactory)
    val toolVm: ToolViewModel = viewModel(factory = toolVmFactory)
    val scheduleVm: ScheduleViewModel = viewModel(factory = scheduleVmFactory)
    val activityVm: ActivityViewModel = viewModel(factory = activityVmFactory)
    val notifVm: NotificationViewModel = viewModel(factory = notifVmFactory)
    val settingsVm: SettingsViewModel = viewModel(factory = settingsVmFactory)

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Routes.DASHBOARD) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(if (selected) item.selectedIcon else item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() + slideInHorizontally { it / 6 } },
            exitTransition = { fadeOut() + slideOutHorizontally { -it / 6 } },
            popEnterTransition = { fadeIn() + slideInHorizontally { -it / 6 } },
            popExitTransition = { fadeOut() + slideOutHorizontally { it / 6 } }
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onNavigate = { route -> navController.navigate(route) { popUpTo(Routes.SPLASH) { inclusive = true } } },
                    prefs = prefs
                )
            }
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    onDone = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    },
                    prefs = prefs
                )
            }
            composable(Routes.DASHBOARD) {
                DashboardScreen(navController, projectVm, taskVm, photoVm, activityVm)
            }
            composable(Routes.PROJECTS) {
                ProjectsScreen(navController, projectVm)
            }
            composable(Routes.CREATE_PROJECT) {
                CreateProjectScreen(navController, projectVm)
            }
            composable(Routes.BUILDING_OVERVIEW, arguments = listOf(navArgument("projectId") { type = NavType.LongType })) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                BuildingOverviewScreen(navController, projectVm, floorVm, pid)
            }
            composable(Routes.FLOORS, arguments = listOf(navArgument("projectId") { type = NavType.LongType })) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                FloorsScreen(navController, floorVm, pid)
            }
            composable(Routes.ADD_FLOOR, arguments = listOf(navArgument("projectId") { type = NavType.LongType })) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                AddFloorScreen(navController, floorVm, pid)
            }
            composable(
                Routes.FLOOR_DETAILS,
                arguments = listOf(
                    navArgument("floorId") { type = NavType.LongType },
                    navArgument("projectId") { type = NavType.LongType }
                )
            ) { entry ->
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                FloorDetailsScreen(navController, floorVm, taskVm, materialVm, issueVm, photoVm, roomVm, fid, pid)
            }
            composable(
                Routes.ROOMS,
                arguments = listOf(
                    navArgument("floorId") { type = NavType.LongType },
                    navArgument("projectId") { type = NavType.LongType }
                )
            ) { entry ->
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                RoomsScreen(navController, roomVm, fid, pid)
            }
            composable(
                Routes.CREATE_ROOM,
                arguments = listOf(
                    navArgument("floorId") { type = NavType.LongType },
                    navArgument("projectId") { type = NavType.LongType }
                )
            ) { entry ->
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                CreateRoomScreen(navController, roomVm, fid, pid)
            }
            composable(
                Routes.TASKS,
                arguments = listOf(
                    navArgument("projectId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("floorId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                TasksScreen(navController, taskVm, pid, fid)
            }
            composable(
                Routes.CREATE_TASK,
                arguments = listOf(
                    navArgument("projectId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("floorId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                CreateTaskScreen(navController, taskVm, projectVm, pid, fid)
            }
            composable(
                Routes.MATERIALS,
                arguments = listOf(
                    navArgument("projectId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("floorId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                MaterialsScreen(navController, materialVm, pid, fid)
            }
            composable(
                Routes.ADD_MATERIAL,
                arguments = listOf(
                    navArgument("projectId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("floorId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                AddMaterialScreen(navController, materialVm, pid, fid)
            }
            composable(
                Routes.ISSUES,
                arguments = listOf(
                    navArgument("projectId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("floorId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                IssuesScreen(navController, issueVm, pid, fid)
            }
            composable(
                Routes.CREATE_ISSUE,
                arguments = listOf(
                    navArgument("projectId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("floorId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                CreateIssueScreen(navController, issueVm, pid, fid)
            }
            composable(
                Routes.PHOTOS,
                arguments = listOf(
                    navArgument("projectId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("floorId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                PhotosScreen(navController, photoVm, pid, fid)
            }
            composable(
                Routes.ADD_PHOTO,
                arguments = listOf(
                    navArgument("projectId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("floorId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                val pid = entry.arguments?.getLong("projectId") ?: 0L
                val fid = entry.arguments?.getLong("floorId") ?: 0L
                AddPhotoScreen(navController, photoVm, pid, fid)
            }
            composable(Routes.SCHEDULE) {
                ScheduleScreen(navController, scheduleVm, projectVm)
            }
            composable(Routes.TEAM) {
                TeamScreen(navController, teamVm)
            }
            composable(Routes.ADD_WORKER) {
                AddWorkerScreen(navController, teamVm)
            }
            composable(Routes.TOOLS) {
                ToolsScreen(navController, toolVm)
            }
            composable(Routes.REPORTS) {
                ReportsScreen(navController, projectVm, taskVm, issueVm, photoVm, materialVm, teamVm)
            }
            composable(Routes.ACTIVITY) {
                ActivityHistoryScreen(navController, activityVm)
            }
            composable(Routes.NOTIFICATIONS) {
                NotificationsScreen(navController, notifVm)
            }
            composable(Routes.PROFILE) {
                ProfileScreen(navController, settingsVm)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(navController, settingsVm)
            }
        }
    }
}
