package com.buildleve.levesobuild.ui.screens.photos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.buildleve.levesobuild.data.db.entity.Photo
import com.buildleve.levesobuild.ui.components.*
import com.buildleve.levesobuild.ui.navigation.Routes
import com.buildleve.levesobuild.ui.theme.Green600
import com.buildleve.levesobuild.ui.theme.Navy800
import com.buildleve.levesobuild.ui.theme.PriorityMedium
import com.buildleve.levesobuild.viewmodel.PhotoViewModel

@Composable
fun PhotosScreen(
    navController: NavController,
    vm: PhotoViewModel,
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

    val photos by vm.filteredPhotos.collectAsState()
    var categoryFilter by remember { mutableStateOf("ALL") }

    val filtered = if (categoryFilter == "ALL") photos else photos.filter { it.category == categoryFilter }

    Scaffold(
        topBar = { AppTopBar(title = "Photos", onBack = { navController.popBackStack() }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Routes.addPhoto(projectId, floorId)) },
                icon = { Icon(Icons.Default.CameraAlt, null) },
                text = { Text("Add Photo") },
                containerColor = MaterialTheme.colorScheme.primary,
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
            // Category filter
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL" to "All", "BEFORE" to "Before", "IN_PROGRESS" to "In Progress", "COMPLETED" to "Completed").forEach { (cat, label) ->
                    val color = when (cat) {
                        "BEFORE" -> Navy800
                        "IN_PROGRESS" -> PriorityMedium
                        "COMPLETED" -> Green600
                        else -> MaterialTheme.colorScheme.primary
                    }
                    FilterChip(
                        selected = categoryFilter == cat,
                        onClick = { categoryFilter = cat },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = color.copy(alpha = 0.15f),
                            selectedLabelColor = color
                        )
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(Icons.Default.PhotoCamera, "No Photos", "Document construction progress with photos")
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered) { photo ->
                        PhotoGridItem(photo, onDelete = { vm.deletePhoto(photo) })
                    }
                    item(span = { GridItemSpan(3) }) { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun PhotoGridItem(photo: Photo, onDelete: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        AsyncImage(
            model = photo.uri,
            contentDescription = photo.description.ifBlank { "Photo" },
            modifier = Modifier.fillMaxSize().clickable { showMenu = true },
            contentScale = ContentScale.Crop
        )
        // Category badge
        val catColor = when (photo.category) {
            "BEFORE" -> Navy800
            "COMPLETED" -> Green600
            else -> PriorityMedium
        }
        val catLabel = when (photo.category) {
            "BEFORE" -> "Before"
            "COMPLETED" -> "Done"
            else -> "WIP"
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(catColor.copy(alpha = 0.85f))
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text(catLabel, style = MaterialTheme.typography.labelSmall, color = Color.White)
        }

        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            DropdownMenuItem(
                text = { Text("Delete") },
                onClick = { showMenu = false; onDelete() },
                leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }
            )
        }
    }
}
