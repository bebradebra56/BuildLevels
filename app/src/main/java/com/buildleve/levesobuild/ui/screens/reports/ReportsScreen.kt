package com.buildleve.levesobuild.ui.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buildleve.levesobuild.ui.components.AppTopBar
import com.buildleve.levesobuild.ui.theme.*
import com.buildleve.levesobuild.viewmodel.*

@Composable
fun ReportsScreen(
    navController: NavController,
    projectVm: ProjectViewModel,
    taskVm: TaskViewModel,
    issueVm: IssueViewModel,
    photoVm: PhotoViewModel,
    materialVm: MaterialViewModel,
    teamVm: TeamViewModel
) {
    val projectCount by projectVm.projectCount.collectAsState()
    val openTasks by taskVm.openCount.collectAsState()
    val doneTasks by taskVm.completedCount.collectAsState()
    val openIssues by issueVm.openCount.collectAsState()
    val resolvedIssues by issueVm.resolvedCount.collectAsState()
    val photoCount by photoVm.photoCount.collectAsState()
    val materialCount by materialVm.materialCount.collectAsState()
    val workerCount by teamVm.workerCount.collectAsState()
    val allTasks by taskVm.allTasks.collectAsState()
    val allIssues by issueVm.allIssues.collectAsState()
    val allProjects by projectVm.projects.collectAsState()

    val totalTasks = openTasks + doneTasks
    val taskProgress = if (totalTasks > 0) doneTasks.toFloat() / totalTasks else 0f
    val totalIssues = openIssues + resolvedIssues
    val issueProgress = if (totalIssues > 0) resolvedIssues.toFloat() / totalIssues else 0f

    Scaffold(
        topBar = { AppTopBar(title = "Reports & Analytics", onBack = { navController.popBackStack() }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero summary
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Navy900, Navy800)))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Project Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            SummaryItem("Projects", "$projectCount", Color.White)
                            SummaryDivider()
                            SummaryItem("Workers", "$workerCount", Color.White)
                            SummaryDivider()
                            SummaryItem("Photos", "$photoCount", Color.White)
                            SummaryDivider()
                            SummaryItem("Materials", "$materialCount", Color.White)
                        }
                    }
                }
            }

            // Task progress
            item {
                ReportCard(title = "Tasks Progress", icon = Icons.Default.Assignment, accentColor = Orange700) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MetricItem("Total", "$totalTasks", MaterialTheme.colorScheme.onSurface)
                            MetricItem("Open", "$openTasks", Orange700)
                            MetricItem("Completed", "$doneTasks", Green600)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Completion rate", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${(taskProgress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Green600)
                            }
                            LinearProgressIndicator(
                                progress = { taskProgress },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = Green600,
                                trackColor = Green200
                            )
                        }
                        // Priority breakdown
                        if (allTasks.isNotEmpty()) {
                            val high = allTasks.count { it.priority == "HIGH" }
                            val medium = allTasks.count { it.priority == "MEDIUM" }
                            val low = allTasks.count { it.priority == "LOW" }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PriorityBar("High", high, totalTasks, PriorityHigh, Modifier.weight(1f))
                                PriorityBar("Medium", medium, totalTasks, PriorityMedium, Modifier.weight(1f))
                                PriorityBar("Low", low, totalTasks, PriorityLow, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Issues progress
            item {
                ReportCard(title = "Issues Tracking", icon = Icons.Default.BugReport, accentColor = PriorityHigh) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MetricItem("Total", "$totalIssues", MaterialTheme.colorScheme.onSurface)
                            MetricItem("Open", "$openIssues", PriorityHigh)
                            MetricItem("Resolved", "$resolvedIssues", Green600)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Resolution rate", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${(issueProgress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Green600)
                            }
                            LinearProgressIndicator(
                                progress = { issueProgress },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = Green600,
                                trackColor = Green200
                            )
                        }
                    }
                }
            }

            // Projects breakdown
            if (allProjects.isNotEmpty()) {
                item {
                    ReportCard(title = "Projects Status", icon = Icons.Default.Business, accentColor = Navy800) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            allProjects.forEach { project ->
                                val projectTasks = allTasks.filter { it.projectId == project.id }
                                val projectDone = projectTasks.count { it.isCompleted }
                                val projectTotal = projectTasks.size
                                val progress = if (projectTotal > 0) projectDone.toFloat() / projectTotal else 0f

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(project.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        Text("$projectDone/$projectTotal tasks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(2.5.dp)),
                                        color = Navy800,
                                        trackColor = Navy200
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Issues by project
            if (allIssues.isNotEmpty() && allProjects.isNotEmpty()) {
                item {
                    ReportCard(title = "Issues by Project", icon = Icons.Default.Warning, accentColor = PriorityHigh) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            allProjects.forEach { project ->
                                val pIssues = allIssues.filter { it.projectId == project.id }
                                if (pIssues.isNotEmpty()) {
                                    val open = pIssues.count { !it.isResolved }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(project.name, style = MaterialTheme.typography.bodySmall)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (open > 0) {
                                                Badge(containerColor = PriorityHigh.copy(alpha = 0.15f)) {
                                                    Text("$open open", color = PriorityHigh, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                            Badge(containerColor = Green200) {
                                                Text("${pIssues.count { it.isResolved }} resolved", color = Green800, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), thickness = 0.5.dp)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ReportCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = accentColor, modifier = Modifier.size(18.dp))
                }
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            content()
        }
    }
}

@Composable
private fun SummaryItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = color.copy(alpha = 0.7f))
    }
}

@Composable
private fun SummaryDivider() {
    Box(modifier = Modifier.width(1.dp).height(36.dp).background(Color.White.copy(alpha = 0.3f)))
}

@Composable
private fun MetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PriorityBar(label: String, count: Int, total: Int, color: Color, modifier: Modifier = Modifier) {
    val pct = if (total > 0) count.toFloat() / total else 0f
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            Text("$count", style = MaterialTheme.typography.labelSmall)
        }
        LinearProgressIndicator(
            progress = { pct },
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.15f)
        )
    }
}
