package com.buildleve.levesobuild.ui.screens.floors

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buildleve.levesobuild.data.db.entity.Floor
import com.buildleve.levesobuild.ui.components.*
import com.buildleve.levesobuild.ui.navigation.Routes
import com.buildleve.levesobuild.ui.theme.*
import com.buildleve.levesobuild.viewmodel.*

@Composable
fun FloorDetailsScreen(
    navController: NavController,
    floorVm: FloorViewModel,
    taskVm: TaskViewModel,
    materialVm: MaterialViewModel,
    issueVm: IssueViewModel,
    photoVm: PhotoViewModel,
    roomVm: RoomViewModel,
    floorId: Long,
    projectId: Long
) {
    LaunchedEffect(floorId) {
        floorVm.setProjectId(projectId)
        roomVm.setFloorId(floorId)
        taskVm.filterByFloor(floorId)
        materialVm.filterByFloor(floorId)
        issueVm.filterByFloor(floorId)
        photoVm.filterByFloor(floorId)
    }

    val floors by floorVm.floors.collectAsState()
    val floor = floors.firstOrNull { it.id == floorId }
    val rooms by roomVm.rooms.collectAsState()
    val tasks by taskVm.filteredTasks.collectAsState()
    val materials by materialVm.filteredMaterials.collectAsState()
    val issues by issueVm.filteredIssues.collectAsState()
    val photos by photoVm.filteredPhotos.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(
                title = floor?.name ?: "Floor Details",
                onBack = { navController.popBackStack() },
                actions = {
                    floor?.let { f ->
                        IconButton(onClick = { floorVm.toggleComplete(f) }) {
                            Icon(
                                if (f.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = "Toggle complete",
                                tint = if (f.isCompleted) Green600 else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Floor Header
            floor?.let { f ->
                item {
                    FloorHeader(f)
                }
            }

            // Section tiles
            item {
                Text(
                    "Sections",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item {
                FloorSectionsGrid(
                    sections = listOf(
                        FloorSection("Rooms", rooms.size, Icons.Default.MeetingRoom, Navy800) {
                            navController.navigate(Routes.rooms(floorId, projectId))
                        },
                        FloorSection("Tasks", tasks.size, Icons.Default.Assignment, Orange700) {
                            navController.navigate(Routes.tasks(projectId, floorId))
                        },
                        FloorSection("Materials", materials.size, Icons.Default.Inventory, PriorityMedium) {
                            navController.navigate(Routes.materials(projectId, floorId))
                        },
                        FloorSection("Issues", issues.count { !it.isResolved }, Icons.Default.Warning, PriorityHigh) {
                            navController.navigate(Routes.issues(projectId, floorId))
                        },
                        FloorSection("Photos", photos.size, Icons.Default.PhotoCamera, Green600) {
                            navController.navigate(Routes.photos(projectId, floorId))
                        }
                    )
                )
            }

            // Rooms preview
            if (rooms.isNotEmpty()) {
                item {
                    SectionRow(title = "Rooms", onSeeAll = { navController.navigate(Routes.rooms(floorId, projectId)) })
                }
                items(rooms.take(3)) { room ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Navy800.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = Navy800, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("${room.type} · ${room.area}m²", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Tasks preview
            if (tasks.isNotEmpty()) {
                item {
                    SectionRow(title = "Tasks (${tasks.count { !it.isCompleted }} open)", onSeeAll = { navController.navigate(Routes.tasks(projectId, floorId)) })
                }
                items(tasks.take(3)) { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { taskVm.toggleComplete(task) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (task.isCompleted) Green600 else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(task.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        PriorityBadge(task.priority)
                    }
                }
            }
        }
    }
}

data class FloorSection(val title: String, val count: Int, val icon: ImageVector, val color: Color, val onClick: () -> Unit)

@Composable
private fun FloorSectionsGrid(sections: List<FloorSection>) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        val rows = sections.chunked(3)
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { section ->
                    SectionTile(section = section, modifier = Modifier.weight(1f))
                }
                if (row.size < 3) {
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SectionTile(section: FloorSection, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable(onClick = section.onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(section.color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(section.icon, contentDescription = null, tint = section.color, modifier = Modifier.size(18.dp))
            }
            Text(
                "${section.count}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = section.color
            )
            Text(section.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FloorHeader(floor: Floor) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    if (floor.isCompleted) listOf(Green800, Green600) else listOf(Navy900, Navy800)
                )
            )
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Level ${floor.level}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                Text(floor.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                if (floor.notes.isNotBlank()) {
                    Text(floor.notes, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                }
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (floor.isCompleted) Icons.Default.CheckCircle else Icons.Default.Layers,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionRow(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        TextButton(onClick = onSeeAll) { Text("See All", style = MaterialTheme.typography.labelSmall) }
    }
}
