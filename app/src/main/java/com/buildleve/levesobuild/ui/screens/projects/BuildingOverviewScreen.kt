package com.buildleve.levesobuild.ui.screens.projects

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.buildleve.levesobuild.data.db.entity.Floor
import com.buildleve.levesobuild.data.db.entity.Project
import com.buildleve.levesobuild.reog.presentation.app.userPreferences
import com.buildleve.levesobuild.ui.components.*
import com.buildleve.levesobuild.ui.navigation.Routes
import com.buildleve.levesobuild.ui.theme.*
import com.buildleve.levesobuild.viewmodel.FloorViewModel
import com.buildleve.levesobuild.viewmodel.ProjectViewModel

@Composable
fun BuildingOverviewScreen(
    navController: NavController,
    projectVm: ProjectViewModel,
    floorVm: FloorViewModel,
    projectId: Long
) {
    val prefs = LocalContext.current.userPreferences
    LaunchedEffect(projectId) {
        floorVm.setProjectId(projectId)
        prefs.setActiveProjectId(projectId)
    }

    var project by remember { mutableStateOf<Project?>(null) }
    LaunchedEffect(projectId) {
        // We collect from the flow; use a simple workaround by getting the first value
    }
    val projects by projectVm.projects.collectAsState()
    project = projects.firstOrNull { it.id == projectId }

    val floors by floorVm.floors.collectAsState()
    val progress by projectVm.getFloorProgress(projectId).collectAsState(initial = 0f)

    Scaffold(
        topBar = {
            AppTopBar(
                title = project?.name ?: "Building Overview",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { navController.navigate(Routes.addFloor(projectId)) }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Floor")
                    }
                    IconButton(onClick = { navController.navigate(Routes.floors(projectId)) }) {
                        Icon(Icons.Default.List, contentDescription = "Floors List")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Project info header
            project?.let { proj ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Navy900, Navy800)))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(proj.buildingType, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                                Text("${proj.floorsCount} Floors", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Started", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                                Text(proj.startDate, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Overall Progress", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }

            // Quick actions row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(Icons.Default.Assignment, "Tasks") { navController.navigate(Routes.tasks(projectId)) },
                    Triple(Icons.Default.Inventory, "Materials") { navController.navigate(Routes.materials(projectId)) },
                    Triple(Icons.Default.Warning, "Issues") { navController.navigate(Routes.issues(projectId)) },
                    Triple(Icons.Default.PhotoCamera, "Photos") { navController.navigate(Routes.photos(projectId)) }
                ).forEach { (icon, label, action) ->
                    OutlinedButton(
                        onClick = action,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(8.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Building tower visualization
            if (floors.isNotEmpty()) {
                Text(
                    "Building Structure",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                BuildingTower(
                    floors = floors,
                    onFloorClick = { floor ->
                        navController.navigate(Routes.floorDetails(floor.id, projectId))
                    }
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        EmptyState(
                            icon = Icons.Default.Layers,
                            title = "No Floors Yet",
                            subtitle = "Add floors to visualize your building"
                        )
                        Button(
                            onClick = { navController.navigate(Routes.addFloor(projectId)) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Add First Floor")
                        }
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun BuildingTower(
    floors: List<Floor>,
    onFloorClick: (Floor) -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .drawBehind {
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                drawLine(
                    color = outlineColor,
                    start = Offset(size.width / 2f, 0f),
                    end = Offset(size.width / 2f, size.height),
                    strokeWidth = 2f,
                    pathEffect = dashEffect
                )
            },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Roof indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(Brush.linearGradient(listOf(Grey700, Grey600))),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Roofing, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Text("Roof", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }

        // Floor cards from top to bottom
        floors.forEach { floor ->
            FloorTowerCard(floor = floor, onClick = { onFloorClick(floor) })
        }

        // Foundation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(Brush.linearGradient(listOf(Grey800, Grey700))),
            contentAlignment = Alignment.Center
        ) {
            Text("Foundation", style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
}

@Composable
private fun FloorTowerCard(floor: Floor, onClick: () -> Unit) {
    val completedBg = listOf(Green800, Green600)
    val pendingBg = listOf(Navy800, Navy700)
    val gradient = if (floor.isCompleted) completedBg else pendingBg

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Brush.linearGradient(gradient))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${floor.level}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
                Column {
                    Text(floor.name, style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
                    if (floor.notes.isNotBlank()) {
                        Text(floor.notes, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), maxLines = 1)
                    }
                }
            }
            if (floor.isCompleted) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color.White, modifier = Modifier.size(18.dp))
            } else {
                Icon(Icons.Default.ChevronRight, contentDescription = "Enter", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            }
        }
    }
}
