package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PrivacyNoticeCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberOfficialContainer
import com.example.ui.theme.EmergencyRedContainer
import com.example.ui.theme.OnAmberOfficialContainer
import com.example.ui.theme.OnEmergencyRedContainer

@Composable
fun LostAndFoundScreen(
  activeUser: UserAccount,
  itemsList: List<LostFoundItem>,
  onCreateItem: (LostFoundKind, LostOrFound, String, String, String, String, String, Int, String, String) -> Unit,
  onSubmitClaim: (String, String) -> Unit,
  onAcceptMutual: (String) -> Unit,
  onMarkReturned: (String, String) -> Unit,
  onArchive: (String) -> Unit,
  onReportFake: (LostFoundItem, String) -> Unit,
) {
  var selectedFilter by remember { mutableStateOf("Active") }
  var showCreateDialog by remember { mutableStateOf(false) }
  var claimTarget by remember { mutableStateOf<LostFoundItem?>(null) }
  var returnTarget by remember { mutableStateOf<LostFoundItem?>(null) }
  var reportTarget by remember { mutableStateOf<LostFoundItem?>(null) }

  val filtered = itemsList.filter { item ->
    when (selectedFilter) {
      "Active" -> item.status != LostFoundStatus.ARCHIVED
      "Lost" -> item.lostOrFound == LostOrFound.LOST && item.status != LostFoundStatus.ARCHIVED
      "Found" -> item.lostOrFound == LostOrFound.FOUND && item.status != LostFoundStatus.ARCHIVED
      "Pets" -> item.kind == LostFoundKind.PET && item.status != LostFoundStatus.ARCHIVED
      "Documents" -> item.kind == LostFoundKind.DOCUMENT && item.status != LostFoundStatus.ARCHIVED
      "Archived" -> item.status == LostFoundStatus.ARCHIVED
      else -> true
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        PrivacyNoticeCard(
          text = "Privacy-first recovery: Rough block/street area only. Masked phone numbers are revealed only after a check-question claim and mutual agreement."
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf("Active", "Lost", "Found", "Pets", "Documents", "Archived").forEach { filter ->
            FilterChip(
              selected = selectedFilter == filter,
              onClick = { selectedFilter = filter },
              label = { Text(filter) },
              modifier = Modifier.testTag("lf_filter_$filter"),
            )
          }
        }
      }

      if (filtered.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Filled.Search,
            title = "No items in '$selectedFilter'",
            subtitle = "Report a lost or found item, pet, or document using the button below.",
          )
        }
      } else {
        items(filtered, key = { it.id }) { item ->
          LostFoundCard(
            item = item,
            activeUserId = activeUser.id,
            onClaim = { claimTarget = item },
            onAcceptMutual = { onAcceptMutual(item.id) },
            onReturnClick = { returnTarget = item },
            onArchive = { onArchive(item.id) },
            onReportFake = { reportTarget = item },
          )
        }
      }
    }

    FloatingActionButton(
      onClick = { showCreateDialog = true },
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(16.dp)
        .testTag("create_lf_fab"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Report lost or found")
        Text("Report Item / Pet", fontWeight = FontWeight.SemiBold)
      }
    }
  }

  if (showCreateDialog) {
    CreateLostFoundDialog(
      onDismiss = { showCreateDialog = false },
      onSubmit = { kind, lostOrFound, title, desc, color, photoKey, area, radius, q, hint ->
        onCreateItem(kind, lostOrFound, title, desc, color, photoKey, area, radius, q, hint)
        showCreateDialog = false
      },
    )
  }

  claimTarget?.let { target ->
    ClaimCheckDialog(
      item = target,
      onDismiss = { claimTarget = null },
      onSubmit = { answer ->
        onSubmitClaim(target.id, answer)
        claimTarget = null
      },
    )
  }

  returnTarget?.let { target ->
    MarkReturnedDialog(
      title = target.title,
      onDismiss = { returnTarget = null },
      onSubmit = { note ->
        onMarkReturned(target.id, note)
        returnTarget = null
      },
    )
  }

  reportTarget?.let { target ->
    ReportContentDialog(
      title = "Report Misuse or Fake Claim",
      summary = target.title,
      onDismiss = { reportTarget = null },
      onSubmit = { reason ->
        onReportFake(target, reason)
        reportTarget = null
      },
    )
  }
}

@Composable
private fun LostFoundCard(
  item: LostFoundItem,
  activeUserId: String,
  onClaim: () -> Unit,
  onAcceptMutual: () -> Unit,
  onReturnClick: () -> Unit,
  onArchive: () -> Unit,
  onReportFake: () -> Unit,
) {
  val statusColors = when (item.status) {
    LostFoundStatus.OPEN -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    LostFoundStatus.CLAIM_PENDING -> AmberOfficialContainer to OnAmberOfficialContainer
    LostFoundStatus.RETURNED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    LostFoundStatus.ARCHIVED -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
  }

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().testTag("lf_card_${item.id}"),
  ) {
    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      if (item.photoKey == "cat" || item.photoKey == "keys") {
        Image(
          painter = painterResource(
            id = if (item.photoKey == "cat") R.drawable.img_lost_cat else R.drawable.img_lost_keys
          ),
          contentDescription = item.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(14.dp)),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          StatusPill(
            text = item.lostOrFound.label,
            containerColor = if (item.lostOrFound == LostOrFound.LOST) EmergencyRedContainer else MaterialTheme.colorScheme.primaryContainer,
            contentColor = if (item.lostOrFound == LostOrFound.LOST) OnEmergencyRedContainer else MaterialTheme.colorScheme.onPrimaryContainer,
          )
          StatusPill(
            text = item.kind.label,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = when (item.kind) {
              LostFoundKind.PET -> Icons.Filled.Pets
              LostFoundKind.DOCUMENT -> Icons.Filled.Description
              LostFoundKind.ITEM -> Icons.Filled.Inventory2
            },
          )
          StatusPill(
            text = item.status.label,
            containerColor = statusColors.first,
            contentColor = statusColors.second,
          )
        }
      }

      Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text(item.description, style = MaterialTheme.typography.bodyMedium)

      if (item.colorNote.isNotBlank()) {
        Text("Colour / markings: ${item.colorNote}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
      }

      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
        Text("Rough area: ${item.roughArea}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
        val radiusText = if (item.alertRadiusMeters == 1000) "1 km" else "${item.alertRadiusMeters} m"
        Text("Alert sent to ${item.alertReachCount} residents within $radiusText", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      if (item.status == LostFoundStatus.CLAIM_PENDING) {
        Surface(
          color = AmberOfficialContainer.copy(alpha = 0.5f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Claim Pending Verification", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text("Check question: ${item.checkQuestion}", style = MaterialTheme.typography.bodySmall)
            Text("Claimant (${item.claimantName ?: "Resident"}): \"${item.claimantAnswer ?: ""}\"", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)

            if (!item.mutualAgreement) {
              PrivacyNoticeCard(
                text = "Privacy check: Masked contact (+91 ••••• XXXX) will be shown to both sides only after you accept this claim."
              )
              Button(
                onClick = onAcceptMutual,
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("accept_mutual_${item.id}"),
              ) {
                Text("Agree & Share Masked Contact")
              }
            } else {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Text(
                  text = "Mutual agreement confirmed · Poster: ${item.posterMaskedPhone} · Claimant: ${item.claimantMaskedPhone ?: "+91 ••••• 4321"}",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }

      if (!item.thankYouNote.isNullOrBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Thank-you note: \"${item.thankYouNote}\"",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(10.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (item.status == LostFoundStatus.OPEN) {
          Button(
            onClick = onClaim,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("claim_lf_${item.id}"),
          ) {
            Text(if (item.lostOrFound == LostOrFound.FOUND) "Claim Item" else "I Found This")
          }
        }
        if (item.status == LostFoundStatus.OPEN || item.status == LostFoundStatus.CLAIM_PENDING) {
          OutlinedButton(
            onClick = onReturnClick,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("return_lf_${item.id}"),
          ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Mark Returned")
          }
        }
        if (item.status == LostFoundStatus.RETURNED) {
          OutlinedButton(
            onClick = onArchive,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("archive_lf_${item.id}"),
          ) {
            Icon(Icons.Filled.Archive, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Archive")
          }
        }
        if (item.status != LostFoundStatus.ARCHIVED) {
          TextButton(
            onClick = onReportFake,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("report_lf_${item.id}"),
          ) {
            Icon(Icons.Filled.Flag, contentDescription = "Report fake claim or misuse", modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Flag")
          }
        }
      }
    }
  }
}

@Composable
private fun CreateLostFoundDialog(
  onDismiss: () -> Unit,
  onSubmit: (LostFoundKind, LostOrFound, String, String, String, String, String, Int, String, String) -> Unit,
) {
  var kind by remember { mutableStateOf(LostFoundKind.ITEM) }
  var lostOrFound by remember { mutableStateOf(LostOrFound.LOST) }
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var colorNote by remember { mutableStateOf("") }
  var photoKey by remember { mutableStateOf("none") }
  var roughArea by remember { mutableStateOf("Block B Courtyard") }
  var radiusMeters by remember { mutableStateOf(500) }
  var checkQuestion by remember { mutableStateOf("") }
  var hint by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Report Lost or Found", fontWeight = FontWeight.Bold) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          LostOrFound.entries.forEachIndexed { idx, item ->
            SegmentedButton(
              selected = lostOrFound == item,
              onClick = { lostOrFound = item },
              shape = SegmentedButtonDefaults.itemShape(idx, 2),
            ) { Text(item.label) }
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          LostFoundKind.entries.forEach { k ->
            FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(k.label) })
          }
        }
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Title (e.g., Brown leather wallet)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("create_lf_title"),
        )
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Description") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("create_lf_desc"),
        )
        OutlinedTextField(
          value = colorNote,
          onValueChange = { colorNote = it },
          label = { Text(if (kind == LostFoundKind.PET) "Pet colour & collar" else "Colour / identifying mark") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Photo placeholder", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("none" to "Icon only", "cat" to "Pet photo", "keys" to "Keys photo").forEach { (key, label) ->
            FilterChip(selected = photoKey == key, onClick = { photoKey = key }, label = { Text(label) })
          }
        }
        OutlinedTextField(
          value = roughArea,
          onValueChange = { roughArea = it },
          label = { Text("Rough area (Block or street only)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Alert radius", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(selected = radiusMeters == 500, onClick = { radiusMeters = 500 }, label = { Text("500 m (~14 neighbours)") })
          FilterChip(selected = radiusMeters == 1000, onClick = { radiusMeters = 1000 }, label = { Text("1 km (~28 neighbours)") })
        }
        OutlinedTextField(
          value = checkQuestion,
          onValueChange = { checkQuestion = it },
          label = { Text("Verification check question for claimants") },
          placeholder = { Text("e.g., What sticker is inside the case?") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("create_lf_question"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSubmit(kind, lostOrFound, title, description, colorNote, photoKey, roughArea, radiusMeters, checkQuestion, hint)
        },
        enabled = title.isNotBlank() && description.isNotBlank(),
        modifier = Modifier.testTag("submit_create_lf"),
      ) { Text("Send Alert") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}

@Composable
private fun ClaimCheckDialog(
  item: LostFoundItem,
  onDismiss: () -> Unit,
  onSubmit: (String) -> Unit,
) {
  var answer by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Verify Ownership / Match", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PrivacyNoticeCard("Your answer is shared with ${item.posterName}. Masked contact is revealed only when both sides agree.")
        Text("Question: ${item.checkQuestion}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
          value = answer,
          onValueChange = { answer = it },
          label = { Text("Your answer") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("claim_answer_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(answer) },
        enabled = answer.isNotBlank(),
        modifier = Modifier.testTag("submit_claim_button"),
      ) { Text("Submit Claim") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}

@Composable
private fun MarkReturnedDialog(
  title: String,
  onDismiss: () -> Unit,
  onSubmit: (String) -> Unit,
) {
  var note by remember { mutableStateOf("Thank you for returning this safely!") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Mark as Returned", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Closing '$title'. Leave a short thank-you note for your neighbour:", style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Thank-you note") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("return_thank_you_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(note) },
        modifier = Modifier.testTag("confirm_mark_returned"),
      ) { Text("Mark Returned") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}
