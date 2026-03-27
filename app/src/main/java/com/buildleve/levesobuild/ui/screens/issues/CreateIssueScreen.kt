package com.buildleve.levesobuild.ui.screens.issues

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buildleve.levesobuild.data.db.entity.Issue
import com.buildleve.levesobuild.ui.components.AppTopBar
import com.buildleve.levesobuild.ui.theme.*
import com.buildleve.levesobuild.viewmodel.IssueViewModel

@Composable
fun CreateIssueScreen(
    navController: NavController,
    vm: IssueViewModel,
    projectId: Long,
    floorId: Long
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("MEDIUM") }
    var titleError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { AppTopBar(title = "Report Issue", onBack = { navController.popBackStack() }) },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Button(
                    onClick = {
                        if (title.isBlank()) { titleError = true; return@Button }
                        val issue = Issue(
                            projectId = projectId,
                            floorId = floorId,
                            title = title.trim(),
                            description = description.trim(),
                            priority = priority
                        )
                        vm.addIssue(issue) { navController.popBackStack() }
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = title.isNotBlank()
                ) {
                    Icon(Icons.Default.ReportProblem, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Report Issue", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; titleError = false },
                label = { Text("Issue Title *") },
                modifier = Modifier.fillMaxWidth(),
                isError = titleError,
                supportingText = if (titleError) { { Text("Issue title is required") } } else null,
                leadingIcon = { Icon(Icons.Default.Warning, null) },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                placeholder = { Text("e.g. Crack in wall, Broken tile") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Description, null) },
                shape = RoundedCornerShape(12.dp),
                maxLines = 5,
                minLines = 3,
                placeholder = { Text("Describe the issue in detail...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Text("Priority", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("LOW" to PriorityLow, "MEDIUM" to PriorityMedium, "HIGH" to PriorityHigh).forEach { (p, color) ->
                    FilterChip(
                        selected = priority == p,
                        onClick = { priority = p },
                        label = { Text(p.lowercase().replaceFirstChar { it.uppercase() }) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = color.copy(alpha = 0.15f),
                            selectedLabelColor = color
                        )
                    )
                }
            }
        }
    }
}
