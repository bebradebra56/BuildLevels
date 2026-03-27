package com.buildleve.levesobuild.ui.screens.issues

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buildleve.levesobuild.data.db.entity.Issue
import com.buildleve.levesobuild.ui.components.*
import com.buildleve.levesobuild.ui.navigation.Routes
import com.buildleve.levesobuild.ui.theme.*
import com.buildleve.levesobuild.viewmodel.IssueViewModel

@Composable
fun IssuesScreen(
    navController: NavController,
    vm: IssueViewModel,
    projectId: Long,
    floorId: Long
) {
    LaunchedEffect(projectId, floorId) {
        when {
            floorId != 0L -> vm.filterByFloor(floorId)
            projectId != 0L -> vm.filterByProject(projectId)
            else -> vm.clearFilter()
        }
    }

    val issues by vm.filteredIssues.collectAsState()
    val openCount by vm.openCount.collectAsState()
    val resolvedCount by vm.resolvedCount.collectAsState()
    var filter by remember { mutableStateOf("ALL") }

    val filtered = when (filter) {
        "OPEN" -> issues.filter { !it.isResolved }
        "RESOLVED" -> issues.filter { it.isResolved }
        else -> issues
    }

    Scaffold(
        topBar = { AppTopBar(title = "Issues", onBack = { navController.popBackStack() }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Routes.createIssue(projectId, floorId)) },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Report Issue") },
                containerColor = PriorityHigh,
                contentColor = Color.White
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("Open", "$openCount", Icons.Default.Warning, PriorityHigh, Modifier.weight(1f))
                StatCard("Resolved", "$resolvedCount", Icons.Default.CheckCircle, Green600, Modifier.weight(1f))
                StatCard("Total", "${issues.size}", Icons.Default.BugReport, Navy800, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "OPEN", "RESOLVED").forEach { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f.lowercase().replaceFirstChar { it.uppercase() }) })
                }
            }
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(Icons.Default.BugReport, "No Issues", "Report issues to track construction problems")
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered) { issue ->
                        IssueCard(issue, onToggle = { vm.toggleResolved(issue) }, onDelete = { vm.deleteIssue(issue) })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun IssueCard(issue: Issue, onToggle: () -> Unit, onDelete: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    val borderColor = if (issue.isResolved) Green600 else when (issue.priority.uppercase()) {
        "HIGH" -> PriorityHigh
        "LOW" -> PriorityLow
        else -> PriorityMedium
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (issue.isResolved) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(borderColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (issue.isResolved) Icons.Default.CheckCircle else Icons.Default.Warning,
                    null,
                    tint = borderColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(issue.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (issue.description.isNotBlank()) {
                    Text(issue.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    PriorityBadge(issue.priority)
                    StatusBadge(if (issue.isResolved) "Resolved" else "Open", issue.isResolved)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Box {
                    IconButton(onClick = { showMenu = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.MoreVert, null, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(if (issue.isResolved) "Reopen" else "Mark Resolved") },
                            onClick = { showMenu = false; onToggle() },
                            leadingIcon = { Icon(Icons.Default.CheckCircle, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = { showMenu = false; onDelete() },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }
                        )
                    }
                }
            }
        }
    }
}
