package com.buildleve.levesobuild.ui.screens.activity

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buildleve.levesobuild.data.db.entity.ActivityLog
import com.buildleve.levesobuild.ui.components.AppTopBar
import com.buildleve.levesobuild.ui.components.EmptyState
import com.buildleve.levesobuild.ui.theme.*
import com.buildleve.levesobuild.viewmodel.ActivityViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ActivityHistoryScreen(navController: NavController, vm: ActivityViewModel) {
    val logs by vm.logs.collectAsState()

    Scaffold(
        topBar = { AppTopBar(title = "Activity History", onBack = { navController.popBackStack() }) }
    ) { padding ->
        if (logs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Default.History, "No Activity Yet", "Actions you perform will appear here")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Group by date
                val grouped = logs.groupBy { log ->
                    val cal = Calendar.getInstance().apply { timeInMillis = log.timestamp }
                    val today = Calendar.getInstance()
                    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
                    when {
                        cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> "Today"
                        cal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                                cal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) -> "Yesterday"
                        else -> SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date(log.timestamp))
                    }
                }

                grouped.forEach { (date, dayLogs) ->
                    item {
                        Text(
                            date,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(dayLogs) { log ->
                        ActivityItem(log)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityItem(log: ActivityLog) {
    val iconAndColor: Pair<ImageVector, Color> = when (log.action) {
        "Task Completed" -> Pair(Icons.Default.CheckCircle, Green600)
        "Task Added" -> Pair(Icons.Default.Add, Navy800)
        "Floor Completed" -> Pair(Icons.Default.Layers, Green600)
        "Floor Added" -> Pair(Icons.Default.Layers, Navy800)
        "Issue Reported" -> Pair(Icons.Default.Warning, PriorityHigh)
        "Issue Resolved" -> Pair(Icons.Default.CheckCircle, Green600)
        "Photo Added" -> Pair(Icons.Default.PhotoCamera, Navy600)
        "Project Created" -> Pair(Icons.Default.Business, Navy800)
        "Worker Added" -> Pair(Icons.Default.PersonAdd, PriorityMedium)
        "Event Scheduled" -> Pair(Icons.Default.CalendarToday, PriorityMedium)
        "Material Added" -> Pair(Icons.Default.Inventory, PriorityMedium)
        else -> Pair(Icons.Default.Info, Grey600)
    }
    val icon = iconAndColor.first
    val color = iconAndColor.second

    val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(log.action, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(log.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            timeFmt.format(Date(log.timestamp)),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
