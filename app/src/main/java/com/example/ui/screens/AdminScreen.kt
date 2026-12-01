package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberOfficialContainer
import com.example.ui.theme.EmergencyRedContainer
import com.example.ui.theme.OnAmberOfficialContainer
import com.example.ui.theme.OnEmergencyRedContainer

@Composable
fun AdminDashboardScreen(
  activeUser: UserAccount,
  moderationReports: List<ModerationReport>,
  pendingUsers: List<UserAccount>,
  adminLogs: List<AdminLogEntry>,
  onModerateReport: (String, ModerationStatus) -> Unit,
  onPublishOfficial: (PostCategory, String, String, Boolean) -> Unit,
  onDecideJoinRequest: (String, Boolean) -> Unit,
  onBack: () -> Unit,
) {
  if (activeUser.role != UserRole.ADMIN) {
    SubScreenScaffold(title = "Restricted", onBack = onBack) {
      EmptyStateCard(
        icon = Icons.Filled.Gavel,
        title = "Admin role required",
        subtitle = "Only verified community admins can access moderation tools.",
      )
    }
    return
  }

  var adminTab by remember { mutableStateOf(0) } // 0 = Queue, 1 = Official Post, 2 = Join Requests, 3 = Public Log

  SubScreenScaffold(title = "Admin & Moderation", onBack = onBack) {
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val pendingQueueCount = moderationReports.count { it.status == ModerationStatus.PENDING }
      FilterChip(
        selected = adminTab == 0,
        onClick = { adminTab = 0 },
        label = { Text("Moderation ($pendingQueueCount)") },
        modifier = Modifier.testTag("admin_tab_queue"),
      )
      FilterChip(
        selected = adminTab == 1,
        onClick = { adminTab = 1 },
        label = { Text("Official Notice") },
        modifier = Modifier.testTag("admin_tab_official"),
      )
      FilterChip(
        selected = adminTab == 2,
        onClick = { adminTab = 2 },
        label = { Text("Join Requests (${pendingUsers.size})") },
        modifier = Modifier.testTag("admin_tab_joins"),
      )
      FilterChip(
        selected = adminTab == 3,
        onClick = { adminTab = 3 },
        label = { Text("Public Admin Log") },
        modifier = Modifier.testTag("admin_tab_log"),
      )
    }

    when (adminTab) {
      0 -> {
        if (moderationReports.isEmpty()) {
          EmptyStateCard(Icons.Filled.Gavel, "Queue is clear", "No reported posts or fake claims waiting.")
        } else {
          moderationReports.forEach { report ->
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("mod_report_${report.id}"),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  StatusPill(report.targetType, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                  StatusPill(
                    text = report.status.label,
                    containerColor = if (report.status == ModerationStatus.PENDING) AmberOfficialContainer else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (report.status == ModerationStatus.PENDING) OnAmberOfficialContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
                Text(report.targetSummary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("Reason: ${report.reason}", style = MaterialTheme.typography.bodySmall)
                Text("Flagged by ${report.reportedBy} · ${report.createdAt}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                if (report.status == ModerationStatus.PENDING) {
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                      onClick = { onModerateReport(report.id, ModerationStatus.APPROVED) },
                      modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("mod_approve_${report.id}"),
                    ) { Text("Approve") }
                    OutlinedButton(
                      onClick = { onModerateReport(report.id, ModerationStatus.WARNED) },
                      modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("mod_warn_${report.id}"),
                    ) {
                      Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Warn")
                    }
                    Button(
                      onClick = { onModerateReport(report.id, ModerationStatus.REMOVED) },
                      colors = ButtonDefaults.buttonColors(containerColor = EmergencyRedContainer, contentColor = OnEmergencyRedContainer),
                      modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("mod_remove_${report.id}"),
                    ) { Text("Remove") }
                  }
                }
              }
            }
          }
        }
      }

      1 -> {
        var category by remember { mutableStateOf(PostCategory.WATER) }
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var respectQuietHours by remember { mutableStateOf(true) }

        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          shape = RoundedCornerShape(16.dp),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("Publish Official Announcement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf(PostCategory.WATER, PostCategory.POWER, PostCategory.REPAIRS, PostCategory.EVENTS, PostCategory.SAFETY).forEach { cat ->
                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
              }
            }
            OutlinedTextField(
              value = title,
              onValueChange = { title = it },
              label = { Text("Announcement title") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("admin_official_title"),
            )
            OutlinedTextField(
              value = body,
              onValueChange = { body = it },
              label = { Text("Official message") },
              minLines = 3,
              modifier = Modifier.fillMaxWidth().testTag("admin_official_body"),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Checkbox(checked = respectQuietHours, onCheckedChange = { respectQuietHours = it })
              Text("Respect quiet hours (hold alerts 22:00 – 07:00 unless urgent safety)", style = MaterialTheme.typography.bodySmall)
            }
            Button(
              onClick = {
                onPublishOfficial(category, title, body, respectQuietHours)
                title = ""
                body = ""
              },
              enabled = title.isNotBlank() && body.isNotBlank(),
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("publish_official_button"),
            ) {
              Text("Pin Official Announcement")
            }
          }
        }
      }

      2 -> {
        if (pendingUsers.isEmpty()) {
          EmptyStateCard(Icons.Filled.PersonAdd, "No pending join requests", "All resident verification requests have been reviewed.")
        } else {
          pendingUsers.forEach { req ->
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("join_req_${req.id}"),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(req.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${req.blockIdentifier} · Method: ${req.verificationMethod.label}", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Button(
                    onClick = { onDecideJoinRequest(req.id, true) },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("approve_join_${req.id}"),
                  ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Approve")
                  }
                  OutlinedButton(
                    onClick = { onDecideJoinRequest(req.id, false) },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("decline_join_${req.id}"),
                  ) {
                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Decline")
                  }
                }
              }
            }
          }
        }
      }

      3 -> {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Text("Public Admin Transparency Log", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        adminLogs.forEach { log ->
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(log.action, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
              Text("By ${log.adminName} · ${log.timestamp}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(16.dp))
  }
}
