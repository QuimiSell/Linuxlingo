package com.linuxlingo.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AltRoute
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Troubleshoot
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector
import com.linuxlingo.app.data.CourseData

/** Iconografía única del curso: sustituye a los emojis, que cambian según el fabricante. */
fun levelIcon(levelId: String): ImageVector = when (levelId) {
    CourseData.LEVEL_BASIC -> Icons.Default.Terminal
    CourseData.LEVEL_INTERMEDIATE -> Icons.Default.Code
    CourseData.LEVEL_ADVANCED -> Icons.Default.RocketLaunch
    CourseData.LEVEL_EXPERT -> Icons.Default.Security
    else -> Icons.Default.School
}

fun unitIcon(unitId: String): ImageVector = when (unitId) {
    "basic_intro" -> Icons.Default.Terminal
    "basic_filesystem" -> Icons.Default.Explore
    "basic_file_ops" -> Icons.Default.Folder
    "basic_file_view" -> Icons.Default.Description
    "basic_permissions" -> Icons.Default.Lock
    "basic_network", "adv_network", "master_network" -> Icons.Default.Lan
    "basic_processes" -> Icons.Default.Speed
    "basic_packages" -> Icons.Default.Inventory2
    "basic_docs" -> Icons.AutoMirrored.Filled.MenuBook
    "basic_hardware" -> Icons.Default.Memory
    "basic_shell_env" -> Icons.Default.DataObject
    "basic_nano", "inter_editors" -> Icons.Default.EditNote
    "basic_io", "inter_pipes" -> Icons.AutoMirrored.Filled.AltRoute
    "basic_filters" -> Icons.Default.FilterAlt
    "basic_archive", "inter_compress" -> Icons.Default.Archive
    "inter_search" -> Icons.Default.Search
    "inter_users" -> Icons.Default.AdminPanelSettings
    "adv_bash" -> Icons.Default.Code
    "adv_systemd" -> Icons.Default.SettingsSuggest
    "adv_security", "expert_sec" -> Icons.Default.Security
    "adv_docker", "master_containers" -> Icons.Default.ViewInAr
    "adv_logs" -> Icons.Default.Schedule
    "expert_k8s" -> Icons.Default.Cloud
    "expert_ansible" -> Icons.Default.SmartToy
    "master_kernel" -> Icons.Default.AccountTree
    "master_tracing" -> Icons.Default.Troubleshoot
    "master_memory" -> Icons.Default.Memory
    else -> if (unitId.endsWith("checkpoint") || unitId.endsWith("capstone")) Icons.Default.EmojiEvents else Icons.Default.Terminal
}

fun missionIcon(missionId: String): ImageVector = when (missionId) {
    "mission_nginx_lock" -> Icons.Default.Dns
    "mission_disk_full" -> Icons.Default.Storage
    "mission_rogue_miner" -> Icons.Default.Speed
    "mission_shadow_permissions" -> Icons.Default.Security
    "mission_deploy_script" -> Icons.Default.RocketLaunch
    else -> Icons.Default.Troubleshoot
}

fun achievementIcon(id: String): ImageVector = when {
    id.startsWith("streak") -> Icons.Default.LocalFireDepartment
    id.startsWith("level") -> Icons.Default.Star
    id.startsWith("commands") -> Icons.Default.Terminal
    id.startsWith("checkpoint") -> Icons.Default.School
    id.startsWith("mission") -> Icons.Default.Troubleshoot
    id == "daily_goal" -> Icons.Default.TaskAlt
    id == "first_lesson" -> Icons.Default.Bolt
    id == "perfect_5" || id == "crowns_10" -> Icons.Default.WorkspacePremium
    else -> Icons.Default.EmojiEvents
}
