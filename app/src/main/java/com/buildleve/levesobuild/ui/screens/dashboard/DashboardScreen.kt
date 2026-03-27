package com.buildleve.levesobuild.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.buildleve.levesobuild.data.db.entity.ActivityLog
import com.buildleve.levesobuild.data.db.entity.Photo
import com.buildleve.levesobuild.data.db.entity.Project
import com.buildleve.levesobuild.reog.presentation.app.userPreferences
import com.buildleve.levesobuild.ui.components.*
import com.buildleve.levesobuild.ui.navigation.Routes
import com.buildleve.levesobuild.ui.theme.*
import com.buildleve.levesobuild.viewmodel.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    navController: NavController,
    projectVm: ProjectViewModel,
    taskVm: TaskViewModel,
    photoVm: PhotoViewModel,
    activityVm: ActivityViewModel
) {
    val projects by projectVm.projects.collectAsState()
    val openTasks by taskVm.openCount.collectAsState()
    val recentPhotos by photoVm.recentPhotos.collectAsState()
    val recentLogs by activityVm.recentLogs.collectAsState()
    val prefs = LocalContext.current.userPreferences
    val activeProjectId by prefs.activeProjectId.collectAsState(initial = 0L)
    val activeProject = projects.firstOrNull { it.id == activeProjectId } ?: projects.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Hero header
        item {
            DashboardHeader(
                projectCount = projects.size,
                onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                onProfileClick = { navController.navigate(Routes.PROFILE) }
            )
        }

        // Stats row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "Projects",
                    value = "${projects.size}",
                    icon = Icons.Default.Business,
                    tint = Navy800,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Open Tasks",
                    value = "$openTasks",
                    icon = Icons.Default.Assignment,
                    tint = Orange700,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Photos",
                    value = "${recentPhotos.size}+",
                    icon = Icons.Default.PhotoCamera,
                    tint = Green600,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick actions
        item {
            QuickActionsRow(navController = navController)
        }

        // Active project
        if (activeProject != null) {
            item {
                ActiveProjectCard(project = activeProject, navController = navController, projectVm = projectVm)
            }
        } else {
            item {
                NoProjectCard(navController = navController)
            }
        }

        // Recent photos
        if (recentPhotos.isNotEmpty()) {
            item {
                SectionHeader(title = "Recent Photos", onSeeAll = { navController.navigate(Routes.photos()) })
            }
            item {
                RecentPhotosRow(photos = recentPhotos, navController = navController)
            }
        }

        // Activity feed
        if (recentLogs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recent Activity",
                    onSeeAll = { navController.navigate(Routes.ACTIVITY) }
                )
            }
            items(recentLogs.take(5)) { log ->
                ActivityLogItem(log)
            }
        }

        // Bottom spacer
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun DashboardHeader(
    projectCount: Int,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(Navy900, Navy800)))
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "BuildLevels",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onNotificationsClick) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
                    }
                    IconButton(onClick = onProfileClick) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "$projectCount active project${if (projectCount != 1) "s" else ""}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun QuickActionsRow(navController: NavController) {
    val actions = listOf(
        Triple(Icons.Default.Add, "New Project", Routes.CREATE_PROJECT),
        Triple(Icons.Default.Assignment, "Tasks", Routes.tasks()),
        Triple(Icons.Default.Warning, "Issues", Routes.issues()),
        Triple(Icons.Default.BarChart, "Reports", Routes.REPORTS)
    )
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text("Quick Actions", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            actions.forEach { (icon, label, route) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { navController.navigate(route) }
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun ActiveProjectCard(
    project: Project,
    navController: NavController,
    projectVm: ProjectViewModel
) {
    val progress by projectVm.getFloorProgress(project.id).collectAsState(initial = 0f)
    val openTasks by projectVm.getOpenTaskCount(project.id).collectAsState(initial = 0)

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        SectionHeader(title = "Active Project", onSeeAll = { navController.navigate(Routes.PROJECTS) })
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate(Routes.buildingOverview(project.id)) },
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(project.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(project.buildingType, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Navy800.copy(alpha = 0.1f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("${project.floorsCount} floors", style = MaterialTheme.typography.labelSmall, color = Navy800)
                    }
                }
                ProgressRow(label = "Floor Progress", progress = progress)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    IconTextRow(Icons.Default.Assignment, "$openTasks open tasks")
                    IconTextRow(Icons.Default.Domain, "${project.floorsCount} floors")
                    IconTextRow(Icons.Default.CalendarToday, project.startDate)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { navController.navigate(Routes.floors(project.id)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Floors")
                    }
                    Button(
                        onClick = { navController.navigate(Routes.buildingOverview(project.id)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Overview")
                    }
                }
            }
        }
    }
}

@Composable
private fun NoProjectCard(navController: NavController) {
    Column(modifier = Modifier.padding(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(Icons.Default.Business, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                Text("No active projects", style = MaterialTheme.typography.titleMedium)
                Text("Create your first project to start tracking construction progress", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(
                    onClick = { navController.navigate(Routes.CREATE_PROJECT) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Create Project")
                }
            }
        }
    }
}

@Composable
private fun RecentPhotosRow(photos: List<Photo>, navController: NavController) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(bottom = 8.dp)
    ) {
        items(photos) { photo ->
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { navController.navigate(Routes.photos()) }
            ) {
                AsyncImage(
                    model = photo.uri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        item {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { navController.navigate(Routes.photos()) },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    Text("See All", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun ActivityLogItem(log: ActivityLog) {
    val icon: ImageVector = when (log.action) {
        "Task Completed", "Issue Resolved" -> Icons.Default.CheckCircle
        "Task Added" -> Icons.Default.Add
        "Floor Completed", "Floor Added" -> Icons.Default.Layers
        "Issue Reported" -> Icons.Default.Warning
        "Photo Added" -> Icons.Default.PhotoCamera
        "Project Created" -> Icons.Default.Business
        "Worker Added" -> Icons.Default.PersonAdd
        else -> Icons.Default.Info
    }
    val iconColor: Color = when (log.action) {
        "Task Completed", "Issue Resolved", "Floor Completed" -> Green600
        "Issue Reported" -> PriorityHigh
        "Photo Added", "Floor Added", "Task Added" -> Navy800
        "Worker Added" -> PriorityMedium
        "Project Created" -> Navy800
        else -> Grey600
    }
    val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(log.action, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Text(log.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            fmt.format(Date(log.timestamp)),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionHeader(title: String, onSeeAll: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll) {
                Text("See All", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
