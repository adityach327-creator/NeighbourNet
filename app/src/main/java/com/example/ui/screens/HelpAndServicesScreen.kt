package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PrivacyNoticeCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberOfficial
import com.example.ui.theme.AmberOfficialContainer
import com.example.ui.theme.OnAmberOfficialContainer

@Composable
fun HelpAndServicesScreen(
  activeUser: UserAccount,
  helpRequests: List<HelpRequest>,
  services: List<ServiceProvider>,
  groupBuys: List<GroupBuyOffer>,
  onCreateHelp: (HelpType, String, String, String, ChatChoice) -> Unit,
  onMatchHelp: (String) -> Unit,
  onResolveHelp: (String, Int) -> Unit,
  onAddHelpMessage: (String, String) -> Unit,
  onToggleVouchService: (String) -> Unit,
  onToggleGroupBuy: (String) -> Unit,
) {
  var selectedSubTab by remember { mutableStateOf(0) } // 0 = Requests, 1 = Offers, 2 = Services
  var showCreateHelp by remember { mutableStateOf(false) }
  var ratingTarget by remember { mutableStateOf<HelpRequest?>(null) }

  // Services filters
  var serviceQuery by remember { mutableStateOf("") }
  var selectedServiceCategory by remember { mutableStateOf("All") }

  Box(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
      TabRow(selectedTabIndex = selectedSubTab) {
        Tab(
          selected = selectedSubTab == 0,
          onClick = { selectedSubTab = 0 },
          text = { Text("Requests") },
          modifier = Modifier.testTag("help_tab_requests"),
        )
        Tab(
          selected = selectedSubTab == 1,
          onClick = { selectedSubTab = 1 },
          text = { Text("Offers") },
          modifier = Modifier.testTag("help_tab_offers"),
        )
        Tab(
          selected = selectedSubTab == 2,
          onClick = { selectedSubTab = 2 },
          text = { Text("Services") },
          modifier = Modifier.testTag("help_tab_services"),
        )
      }

      if (selectedSubTab == 0 || selectedSubTab == 1) {
        val targetType = if (selectedSubTab == 0) HelpType.REQUEST else HelpType.OFFER
        val filteredHelp = helpRequests.filter { it.type == targetType }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (filteredHelp.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Filled.Handshake,
                title = "No ${targetType.label.lowercase()}s yet",
                subtitle = "Tap + to post a neighbourhood ${targetType.label.lowercase()}.",
              )
            }
          } else {
            items(filteredHelp, key = { it.id }) { req ->
              HelpRequestCard(
                request = req,
                onMatch = { onMatchHelp(req.id) },
                onResolveClick = { ratingTarget = req },
                onSendMessage = { msg -> onAddHelpMessage(req.id, msg) },
              )
            }
          }

          item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Group, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("Neighbourhood Group Buying", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
          }

          items(groupBuys, key = { it.id }) { gb ->
            GroupBuyCard(
              offer = gb,
              isJoined = activeUser.id in gb.joinedUserIds,
              onToggleJoin = { onToggleGroupBuy(gb.id) },
            )
          }
        }
      } else {
        val categories = listOf("All") + services.map { it.category }.distinct()
        val filteredServices = services.filter { srv ->
          val catOk = selectedServiceCategory == "All" || srv.category == selectedServiceCategory
          val queryOk = serviceQuery.isBlank() ||
            srv.name.contains(serviceQuery, ignoreCase = true) ||
            srv.category.contains(serviceQuery, ignoreCase = true)
          catOk && queryOk
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            OutlinedTextField(
              value = serviceQuery,
              onValueChange = { serviceQuery = it },
              label = { Text("Search trusted local services") },
              leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("services_search_input"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              categories.forEach { cat ->
                FilterChip(
                  selected = selectedServiceCategory == cat,
                  onClick = { selectedServiceCategory = cat },
                  label = { Text(cat) },
                  modifier = Modifier.testTag("service_cat_$cat"),
                )
              }
            }
          }

          if (filteredServices.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Filled.Build,
                title = "No matching services",
                subtitle = "Clear your search or choose 'All' categories.",
              )
            }
          } else {
            items(filteredServices, key = { it.id }) { srv ->
              ServiceProviderCard(
                provider = srv,
                isVouched = activeUser.id in srv.vouchedUserIds,
                onToggleVouch = { onToggleVouchService(srv.id) },
              )
            }
          }
        }
      }
    }

    if (selectedSubTab != 2) {
      FloatingActionButton(
        onClick = { showCreateHelp = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(16.dp)
          .testTag("create_help_fab"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Filled.Add, contentDescription = "Post help")
          Text(if (selectedSubTab == 0) "New Request" else "New Offer", fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }

  if (showCreateHelp) {
    CreateHelpDialog(
      defaultType = if (selectedSubTab == 1) HelpType.OFFER else HelpType.REQUEST,
      onDismiss = { showCreateHelp = false },
      onSubmit = { type, category, title, desc, chatChoice ->
        onCreateHelp(type, category, title, desc, chatChoice)
        showCreateHelp = false
      },
    )
  }

  ratingTarget?.let { target ->
    ThankYouRatingDialog(
      title = target.title,
      onDismiss = { ratingTarget = null },
      onSubmit = { stars ->
        onResolveHelp(target.id, stars)
        ratingTarget = null
      },
    )
  }
}

@Composable
private fun HelpRequestCard(
  request: HelpRequest,
  onMatch: () -> Unit,
  onResolveClick: () -> Unit,
  onSendMessage: (String) -> Unit,
) {
  var showChat by remember { mutableStateOf(false) }
  var draftMsg by remember { mutableStateOf("") }

  val statusColors = when (request.status) {
    HelpStatus.OPEN -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    HelpStatus.MATCHED -> AmberOfficialContainer to OnAmberOfficialContainer
    HelpStatus.RESOLVED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
  }

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().testTag("help_card_${request.id}"),
  ) {
    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          StatusPill(
            text = request.status.label,
            containerColor = statusColors.first,
            contentColor = statusColors.second,
          )
          StatusPill(
            text = request.category,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StatusPill(
          text = request.chatChoice.label,
          containerColor = MaterialTheme.colorScheme.surfaceVariant,
          contentColor = MaterialTheme.colorScheme.primary,
          icon = if (request.chatChoice == ChatChoice.PRIVATE) Icons.Filled.Lock else Icons.Filled.Chat,
        )
      }

      Text(request.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text(request.description, style = MaterialTheme.typography.bodyMedium)
      Text(
        text = "${request.authorName} · ${request.authorBlock}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = if (request.matchedNeighbour != null) {
              "Matched neighbour: ${request.matchedNeighbour}"
            } else {
              "Suggested neighbour: ${request.suggestedNeighbour}"
            },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
          )
          if (request.thankYouRating != null) {
            Text(
              text = "Thank-you rating: ${"★".repeat(request.thankYouRating)} (${request.thankYouRating}/5)",
              style = MaterialTheme.typography.bodySmall,
              color = AmberOfficial,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        if (request.status == HelpStatus.OPEN) {
          OutlinedButton(
            onClick = onMatch,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("match_help_${request.id}"),
          ) {
            Text("Match Neighbour")
          }
        }
        if (request.status != HelpStatus.RESOLVED) {
          Button(
            onClick = onResolveClick,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("resolve_help_${request.id}"),
          ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Resolve")
          }
        }
        TextButton(
          onClick = { showChat = !showChat },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_chat_${request.id}"),
        ) {
          Text(if (showChat) "Hide" else "${request.chatChoice.label} (${request.messages.size})")
        }
      }

      if (showChat) {
        HorizontalDivider()
        if (request.chatChoice == ChatChoice.PRIVATE) {
          PrivacyNoticeCard("Private chat hides your phone number and stays visible only to matched neighbours.")
        }
        request.messages.forEach { msg ->
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text("${msg.senderName} (${msg.senderBlock}) · ${msg.timestamp}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
              Text(msg.body, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = draftMsg,
            onValueChange = { draftMsg = it },
            placeholder = { Text("Write a ${request.chatChoice.label.lowercase()}...") },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("help_chat_input_${request.id}"),
          )
          IconButton(
            onClick = {
              onSendMessage(draftMsg)
              draftMsg = ""
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("help_chat_send_${request.id}"),
          ) {
            Icon(Icons.Filled.Send, contentDescription = "Send message", tint = MaterialTheme.colorScheme.primary)
          }
        }
      }
    }
  }
}

@Composable
private fun GroupBuyCard(
  offer: GroupBuyOffer,
  isJoined: Boolean,
  onToggleJoin: () -> Unit,
) {
  val count = offer.joinedUserIds.size
  val progress = (count.toFloat() / offer.minQuantity.toFloat()).coerceIn(0f, 1f)
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().testTag("group_buy_${offer.id}"),
  ) {
    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(offer.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        StatusPill(
          text = offer.unitPrice,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
      Text(offer.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(8.dp),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text("$count / ${offer.minQuantity} neighbours joined", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
          Text("Pick-up: ${offer.pickupWindow}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Button(
          onClick = onToggleJoin,
          colors = if (isJoined) ButtonDefaults.outlinedButtonColors() else ButtonDefaults.buttonColors(),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("join_group_buy_${offer.id}"),
        ) {
          Text(if (isJoined) "Joined" else "Join")
        }
      }
    }
  }
}

@Composable
private fun ServiceProviderCard(
  provider: ServiceProvider,
  isVouched: Boolean,
  onToggleVouch: () -> Unit,
) {
  var showReviews by remember { mutableStateOf(false) }

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().testTag("service_card_${provider.id}"),
  ) {
    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(provider.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text("${provider.category} · ${provider.roughArea}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        StatusPill(
          text = "${provider.rating} ★",
          containerColor = AmberOfficialContainer,
          contentColor = OnAmberOfficialContainer,
          icon = Icons.Filled.Star,
        )
      }

      if (provider.verifiedByResidents) {
        StatusPill(
          text = stringResource(R.string.badge_verified_residents),
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          icon = Icons.Filled.Verified,
        )
      }

      Text(
        text = "Last verified: ${provider.lastVerifiedDate} · ${provider.vouchCount} neighbour vouches",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = onToggleVouch,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("vouch_service_${provider.id}"),
        ) {
          Icon(Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isVouched) "Vouched (${provider.vouchCount})" else "Vouch (${provider.vouchCount})")
        }
        TextButton(
          onClick = { showReviews = !showReviews },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text(if (showReviews) "Hide reviews" else "Reviews (${provider.reviews.size})")
        }
      }

      if (showReviews) {
        HorizontalDivider()
        provider.reviews.forEach { rev ->
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("${rev.reviewerName} · ${rev.rating}★ · ${rev.date}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Text(rev.comment, style = MaterialTheme.typography.bodySmall)
          }
        }
      }
    }
  }
}

@Composable
private fun CreateHelpDialog(
  defaultType: HelpType,
  onDismiss: () -> Unit,
  onSubmit: (HelpType, String, String, String, ChatChoice) -> Unit,
) {
  var type by remember { mutableStateOf(defaultType) }
  var category by remember { mutableStateOf("Repairs") }
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var chatChoice by remember { mutableStateOf(ChatChoice.PRIVATE) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Post Help ${type.label}", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          HelpType.entries.forEachIndexed { idx, item ->
            SegmentedButton(
              selected = type == item,
              onClick = { type = item },
              shape = SegmentedButtonDefaults.itemShape(idx, 2),
            ) { Text(item.label) }
          }
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("Repairs", "Elderly Support", "Tutoring", "Errands", "Tools").forEach { cat ->
            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
          }
        }
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Short title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("create_help_title"),
        )
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("How can neighbours help?") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("create_help_desc"),
        )
        Text("Reply preference", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ChatChoice.entries.forEach { choice ->
            FilterChip(
              selected = chatChoice == choice,
              onClick = { chatChoice = choice },
              label = { Text(choice.label) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(type, category, title, description, chatChoice) },
        enabled = title.isNotBlank() && description.isNotBlank(),
        modifier = Modifier.testTag("submit_create_help"),
      ) { Text("Post") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}

@Composable
private fun ThankYouRatingDialog(
  title: String,
  onDismiss: () -> Unit,
  onSubmit: (Int) -> Unit,
) {
  var stars by remember { mutableStateOf(5) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Close & Say Thank You", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Mark '$title' as resolved and share a thank-you rating:", style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          (1..5).forEach { value ->
            IconButton(
              onClick = { stars = value },
              modifier = Modifier
                .clickable { stars = value }
                .minimumInteractiveComponentSize()
                .testTag("rating_star_$value"),
            ) {
              Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "$value stars",
                tint = if (value <= stars) AmberOfficial else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(30.dp),
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(stars) },
        modifier = Modifier.testTag("confirm_thank_you_rating"),
      ) { Text("Resolve ($stars★)") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}
