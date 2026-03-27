package com.buildleve.levesobuild.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buildleve.levesobuild.ui.components.AppTopBar
import com.buildleve.levesobuild.ui.navigation.Routes
import com.buildleve.levesobuild.ui.theme.*
import com.buildleve.levesobuild.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(navController: NavController, vm: SettingsViewModel) {
    val theme by vm.theme.collectAsState()
    val units by vm.units.collectAsState()
    val notificationsEnabled by vm.notificationsEnabled.collectAsState()

    var themeExpanded by remember { mutableStateOf(false) }
    var unitsExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Scaffold(
        topBar = { AppTopBar(title = "Settings") }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Account section
            item {
                SettingsSectionHeader("Account")
                SettingsNavItem(
                    icon = Icons.Default.Person,
                    title = "Profile",
                    subtitle = "Edit your name and email",
                    iconColor = Navy800,
                    onClick = { navController.navigate(Routes.PROFILE) }
                )
            }

            // Appearance section
            item {
                SettingsSectionHeader("Appearance")
                // Theme setting
                SettingsItem(icon = Icons.Default.Palette, title = "Theme", iconColor = MaterialTheme.colorScheme.tertiary) {
                    Box {
                        OutlinedButton(
                            onClick = { themeExpanded = true },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(theme.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = themeExpanded, onDismissRequest = { themeExpanded = false }) {
                            listOf("LIGHT", "DARK", "SYSTEM").forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t.lowercase().replaceFirstChar { it.uppercase() }) },
                                    onClick = { vm.setTheme(t); themeExpanded = false },
                                    leadingIcon = {
                                        Icon(
                                            when (t) {
                                                "LIGHT" -> Icons.Default.LightMode
                                                "DARK" -> Icons.Default.DarkMode
                                                else -> Icons.Default.Brightness4
                                            },
                                            null
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Measurement section
            item {
                SettingsSectionHeader("Measurement")
                SettingsItem(icon = Icons.Default.Straighten, title = "Units", iconColor = PriorityMedium) {
                    Box {
                        OutlinedButton(
                            onClick = { unitsExpanded = true },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(units, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = unitsExpanded, onDismissRequest = { unitsExpanded = false }) {
                            listOf("METRIC" to "Metric (m, kg)", "IMPERIAL" to "Imperial (ft, lb)").forEach { (value, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = { vm.setUnits(value); unitsExpanded = false }
                                )
                            }
                        }
                    }
                }
            }

            // Data & Navigation section
            item {
                SettingsSectionHeader("Navigation")
                SettingsNavItem(
                    icon = Icons.Default.BarChart,
                    title = "Reports",
                    subtitle = "View project analytics",
                    iconColor = Green600,
                    onClick = { navController.navigate(Routes.REPORTS) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsNavItem(
                    icon = Icons.Default.History,
                    title = "Activity History",
                    subtitle = "View all recent actions",
                    iconColor = Navy800,
                    onClick = { navController.navigate(Routes.ACTIVITY) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsNavItem(
                    icon = Icons.Default.Build,
                    title = "Tools Reference",
                    subtitle = "Manage construction tools",
                    iconColor = PriorityMedium,
                    onClick = { navController.navigate(Routes.TOOLS) }
                )
            }

            // About
            item {
                SettingsSectionHeader("About")
                SettingsNavItem(
                    icon = Icons.Default.Policy,
                    title = "Privacy Policy",
                    subtitle = "Tap to read",
                    iconColor = Navy800,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://buiildlevels.com/privacy-policy.html"))
                        context.startActivity(intent)
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("BuildLevels", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("Version 1.0.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Construction project management app", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    iconColor: androidx.compose.ui.graphics.Color,
    subtitle: String? = null,
    trailing: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            trailing()
        }
    }
}

@Composable
private fun SettingsNavItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
    }
}
