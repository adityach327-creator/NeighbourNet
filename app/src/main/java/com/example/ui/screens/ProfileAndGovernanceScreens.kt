package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneLocked
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.*
import com.example.ui.SubScreen
import com.example.ui.components.AboutDemoBanner
import com.example.ui.components.PrivacyNoticeCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberOfficialContainer
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedContainer
import com.example.ui.theme.OnAmberOfficialContainer
import com.example.ui.theme.OnEmergencyRedContainer

@Composable
fun ProfileSettingsScreen(
  activeUser: UserAccount,
  largeTextEnabled: Boolean,
  onToggleLargeText: (Boolean) -> Unit,
  onToggleQuietHours: (Boolean) -> Unit,
  onToggleMaskedContact: (Boolean) -> Unit,
  onToggleCategoryNotif: (String, Boolean) -> Unit,
  onOpenEmergency: () -> Unit,
  onOpenSubScreen: (SubScreen) -> Unit,
  onSwitchAccount: () -> Unit,
  onReportProblem: (String) -> Unit,
  onBuildExportJson: () -> String,
  onShareExportJson: () -> Unit,
  onDeleteAccount: () -> Unit,
  onResetDemo: () -> Unit,
) {
  var showReportProblem by remember { mutableStateOf(false) }
  var showDataExport by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }
  var exportedJson by remember { mutableStateOf("") }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.size(52.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(activeUser.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
              Text(activeUser.blockIdentifier, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusPill(activeUser.role.label, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
            StatusPill("Verified via ${activeUser.verificationMethod.label}", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Icons.Filled.VerifiedUser)
          }
          Text("Masked contact: ${activeUser.maskedPhone}", style = MaterialTheme.typography.bodySmall)
          OutlinedButton(
            onClick = onSwitchAccount,
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("profile_switch_account"),
          ) {
            Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Switch Demo Account")
          }
        }
      }
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Button(
          onClick = onOpenEmergency,
          colors = ButtonDefaults.buttonColors(containerColor = EmergencyRedContainer, contentColor = OnEmergencyRedContainer),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("profile_emergency_button"),
        ) {
          Icon(Icons.Filled.Emergency, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Emergency")
        }
        if (activeUser.role == UserRole.ADMIN) {
          Button(
            onClick = { onOpenSubScreen(SubScreen.AdminPanel) },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("profile_admin_button"),
          ) {
            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Admin Panel")
          }
        }
      }
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(18.dp),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Accessibility & Privacy Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          SwitchRow(
            icon = Icons.Filled.FormatSize,
            title = "Large Text Mode",
            subtitle = "Increases font size across all screens",
            checked = largeTextEnabled,
            onCheckedChange = onToggleLargeText,
            tag = "toggle_large_text",
          )
          HorizontalDivider()
          SwitchRow(
            icon = Icons.Filled.Notifications,
            title = "Quiet Hours (${activeUser.quietHoursWindow})",
            subtitle = "Hold non-urgent alerts overnight",
            checked = activeUser.quietHoursEnabled,
            onCheckedChange = onToggleQuietHours,
            tag = "toggle_quiet_hours",
          )
          HorizontalDivider()
          SwitchRow(
            icon = Icons.Filled.PhoneLocked,
            title = "Masked Contact on Mutual Match",
            subtitle = "Only share ${activeUser.maskedPhone} when both sides agree",
            checked = activeUser.shareMaskedContactOnMatch,
            onCheckedChange = onToggleMaskedContact,
            tag = "toggle_masked_contact",
          )
          HorizontalDivider()
          Text("Category Notifications", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
          activeUser.notificationPrefs.forEach { (cat, enabled) ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(cat, style = MaterialTheme.typography.bodyMedium)
              Switch(
                checked = enabled,
                onCheckedChange = { onToggleCategoryNotif(cat, it) },
                modifier = Modifier.testTag("notif_toggle_$cat"),
              )
            }
          }
        }
      }
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(18.dp),
      ) {
        Column(modifier = Modifier.padding(8.dp)) {
          ActionRow(Icons.Filled.CalendarToday, "Waste & Maintenance Calendar", "Bin collection, water tanker, lift servicing") {
            onOpenSubScreen(SubScreen.WasteCalendar)
          }
          HorizontalDivider()
          ActionRow(Icons.Filled.Lightbulb, "Suggestion Box", "Share ideas and view public RWA status") {
            onOpenSubScreen(SubScreen.SuggestionBox)
          }
          HorizontalDivider()
          ActionRow(Icons.Filled.DescriptionCompat, "Meeting Minutes Archive", "Search past Block B meetings by date or topic") {
            onOpenSubScreen(SubScreen.MeetingMinutes)
          }
          HorizontalDivider()
          ActionRow(Icons.Filled.Feedback, "Report a Problem", "Flag an app or community concern") {
            showReportProblem = true
          }
          HorizontalDivider()
          ActionRow(Icons.Filled.Download, "Download My Data (JSON)", "Export your profile, posts, and hours") {
            exportedJson = onBuildExportJson()
            showDataExport = true
          }
          HorizontalDivider()
          ActionRow(Icons.Filled.Policy, "Privacy Policy & About This Demo", "Data minimisation rules and demo disclaimer") {
            onOpenSubScreen(SubScreen.PrivacyPolicyAndDemo)
          }
          HorizontalDivider()
          ActionRow(Icons.Filled.RestartAlt, "Reset Demo Data", "Restore Greenview Residency initial sample data") {
            onResetDemo()
          }
          HorizontalDivider()
          ActionRow(Icons.Filled.DeleteForever, "Request Account Deletion", "Remove your demo profile from this device", tint = EmergencyRed) {
            showDeleteConfirm = true
          }
        }
      }
    }

    item { AboutDemoBanner() }
  }

  if (showReportProblem) {
    ReportContentDialog(
      title = "Report a Problem",
      summary = "NeighbourNet App / Block B Support",
      onDismiss = { showReportProblem = false },
      onSubmit = { reason ->
        onReportProblem(reason)
        showReportProblem = false
      },
    )
  }

  if (showDataExport) {
    AlertDialog(
      onDismissRequest = { showDataExport = false },
      title = { Text("Your Data Export (JSON)", fontWeight = FontWeight.Bold) },
      text = {
        Column(
          modifier = Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text("Below is your local NeighbourNet data:", style = MaterialTheme.typography.bodySmall)
          Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
            Text(exportedJson, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(10.dp))
          }
        }
      },
      confirmButton = {
        Button(onClick = { onShareExportJson(); showDataExport = false }, modifier = Modifier.testTag("share_json_export")) {
          Text("Share / Save JSON")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDataExport = false }) { Text(stringResource(R.string.action_close)) }
      },
    )
  }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      title = { Text("Delete Account?", fontWeight = FontWeight.Bold, color = EmergencyRed) },
      text = { Text("This removes your profile (${activeUser.name}) from local storage on this device. You can rejoin or switch demo accounts anytime.") },
      confirmButton = {
        Button(
          onClick = { showDeleteConfirm = false; onDeleteAccount() },
          colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
          modifier = Modifier.testTag("confirm_delete_account"),
        ) { Text("Delete Account") }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) { Text(stringResource(R.string.action_cancel)) }
      },
    )
  }
}

private val Icons.Filled.DescriptionCompat: ImageVector
  get() = Icons.Filled.Article

@Composable
private fun SwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(tag))
  }
}

@Composable
private fun ActionRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 12.dp)
      .minimumInteractiveComponentSize(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(icon, contentDescription = null, tint = tint)
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
fun WasteCalendarSubScreen(
  items: List<MaintenanceScheduleItem>,
  onBack: () -> Unit,
) {
  SubScreenScaffold(title = "Waste & Maintenance Calendar", onBack = onBack) {
    items.forEach { item ->
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text("${item.cadence} · ${item.area}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
          Text(item.details, style = MaterialTheme.typography.bodySmall)
        }
      }
    }
  }
}

@Composable
fun SuggestionBoxSubScreen(
  suggestions: List<SuggestionItem>,
  onSubmitSuggestion: (String) -> Unit,
  onBack: () -> Unit,
) {
  var draft by remember { mutableStateOf("") }
  SubScreenScaffold(title = "Community Suggestion Box", onBack = onBack) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      shape = RoundedCornerShape(16.dp),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          label = { Text("Share a suggestion for Block B") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("suggestion_input"),
        )
        Button(
          onClick = { onSubmitSuggestion(draft); draft = "" },
          enabled = draft.isNotBlank(),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("submit_suggestion"),
        ) { Text("Submit Suggestion") }
      }
    }
    suggestions.forEach { sug ->
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${sug.authorName} · ${sug.date}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            StatusPill(
              text = sug.status.label,
              containerColor = if (sug.status == SuggestionStatus.PLANNED) AmberOfficialContainer else MaterialTheme.colorScheme.primaryContainer,
              contentColor = if (sug.status == SuggestionStatus.PLANNED) OnAmberOfficialContainer else MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          Text(sug.message, style = MaterialTheme.typography.bodyMedium)
        }
      }
    }
  }
}

@Composable
fun MeetingMinutesSubScreen(
  minutes: List<MeetingMinute>,
  onBack: () -> Unit,
) {
  var query by remember { mutableStateOf("") }
  val filtered = minutes.filter {
    query.isBlank() ||
      it.title.contains(query, ignoreCase = true) ||
      it.topic.contains(query, ignoreCase = true) ||
      it.date.contains(query, ignoreCase = true)
  }

  SubScreenScaffold(title = "Meeting Minutes Archive", onBack = onBack) {
    OutlinedTextField(
      value = query,
      onValueChange = { query = it },
      label = { Text("Search by date or topic (e.g., Water, Oct)") },
      leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("minutes_search_input"),
    )
    filtered.forEach { m ->
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StatusPill(m.topic, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
            Text(m.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Text(m.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(m.summary, style = MaterialTheme.typography.bodySmall)
          m.actionItems.forEach { item ->
            Text("• $item", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }
  }
}

@Composable
fun PrivacyPolicySubScreen(onBack: () -> Unit) {
  SubScreenScaffold(title = "Privacy Policy & Demo Info", onBack = onBack) {
    AboutDemoBanner()
    PrivacyNoticeCard("1. Block or Street Only: Exact flat or door numbers are never displayed.\n2. Masked Contact: Phone numbers stay hidden and are shown in masked form (+91 ••••• XXXX) only after mutual agreement.\n3. No Gate Control or Payments: NeighbourNet never processes money or gate security passes.\n4. Official vs Community: Only verified admins can publish Official announcements.\n5. Local Storage Only: In this prototype, all data lives locally on your device.")
  }
}

@Composable
fun SubScreenScaffold(
  title: String,
  onBack: () -> Unit,
  content: @Composable ColumnScope.() -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize().testTag("subscreen_back")) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
      }
      Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      content = content,
    )
  }
}
