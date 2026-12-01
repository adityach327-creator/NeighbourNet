package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VolunteerActivism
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
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberOfficialContainer
import com.example.ui.theme.OnAmberOfficialContainer

@Composable
fun EventsAndCommunityScreen(
  activeUser: UserAccount,
  events: List<CommunityEvent>,
  polls: List<CommunityPoll>,
  swapItems: List<SwapItem>,
  libraryBooks: List<LibraryBook>,
  issueReports: List<IssueReport>,
  volunteerLogs: List<VolunteerLogEntry>,
  onCreateEvent: (String, EventType, String, String, String, Int) -> Unit,
  onToggleRsvp: (String) -> Unit,
  onAddToCalendar: (CommunityEvent) -> Unit,
  onLogVolunteerHours: (String, Int) -> Unit,
  onVotePoll: (String, String) -> Unit,
  onToggleClaimSwap: (String) -> Unit,
  onAddSwapItem: (String, String, String) -> Unit,
  onToggleBorrowBook: (String) -> Unit,
  onAddBook: (String, String) -> Unit,
  onCreateIssue: (IssueCategory, String, String) -> Unit,
  onUpvoteIssue: (String) -> Unit,
) {
  var section by remember { mutableStateOf("Events") }
  var eventTypeFilter by remember { mutableStateOf<EventType?>(null) }
  var showCreateEvent by remember { mutableStateOf(false) }
  var showLogHours by remember { mutableStateOf(false) }
  var showAddSwap by remember { mutableStateOf(false) }
  var showAddBook by remember { mutableStateOf(false) }
  var showCreateIssue by remember { mutableStateOf(false) }

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf("Events", "Polls", "Swap & Free", "Library", "Issues", "Volunteer Log").forEach { tab ->
            FilterChip(
              selected = section == tab,
              onClick = { section = tab },
              label = { Text(tab) },
              modifier = Modifier.testTag("community_section_$tab"),
            )
          }
        }
      }

      when (section) {
        "Events" -> {
          item {
            Image(
              painter = painterResource(id = R.drawable.img_community_event),
              contentDescription = "Community gathering in Greenview Residency courtyard",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .clip(RoundedCornerShape(18.dp)),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              FilterChip(
                selected = eventTypeFilter == null,
                onClick = { eventTypeFilter = null },
                label = { Text("All Types") },
              )
              EventType.entries.forEach { t ->
                FilterChip(
                  selected = eventTypeFilter == t,
                  onClick = { eventTypeFilter = if (eventTypeFilter == t) null else t },
                  label = { Text(t.label) },
                )
              }
            }
          }

          val filteredEvents = events.filter { eventTypeFilter == null || it.type == eventTypeFilter }
          if (filteredEvents.isEmpty()) {
            item {
              EmptyStateCard(Icons.Filled.Event, "No events of this type", "Create a new community event below.")
            }
          } else {
            items(filteredEvents, key = { it.id }) { evt ->
              EventCard(
                event = evt,
                activeUserId = activeUser.id,
                onToggleRsvp = { onToggleRsvp(evt.id) },
                onAddToCalendar = { onAddToCalendar(evt) },
              )
            }
          }
        }

        "Polls" -> {
          items(polls, key = { it.id }) { poll ->
            PollCard(
              poll = poll,
              activeUserId = activeUser.id,
              onVote = { optId -> onVotePoll(poll.id, optId) },
            )
          }
        }

        "Swap & Free" -> {
          if (swapItems.isEmpty()) {
            item {
              EmptyStateCard(Icons.Filled.SwapHoriz, "No swap items yet", "Offer spare household items with a pick-up window.")
            }
          } else {
            items(swapItems, key = { it.id }) { item ->
              SwapItemCard(
                item = item,
                activeUserName = activeUser.name,
                onToggleClaim = { onToggleClaimSwap(item.id) },
              )
            }
          }
        }

        "Library" -> {
          items(libraryBooks, key = { it.id }) { book ->
            LibraryBookCard(
              book = book,
              activeUserName = activeUser.name,
              onToggleBorrow = { onToggleBorrowBook(book.id) },
            )
          }
        }

        "Issues" -> {
          items(issueReports, key = { it.id }) { issue ->
            IssueReportCard(
              issue = issue,
              upvoted = activeUser.id in issue.upvotedUserIds,
              onUpvote = { onUpvoteIssue(issue.id) },
            )
          }
        }

        "Volunteer Log" -> {
          val myHours = volunteerLogs.filter { it.userId == activeUser.id }.sumOf { it.hours }
          val totalHours = volunteerLogs.sumOf { it.hours }
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text("Community Volunteer Hours", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                  Text("Your logged hours: $myHours hrs · Block B total: $totalHours hrs", style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Filled.VolunteerActivism, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              }
            }
          }
          items(volunteerLogs, key = { it.id }) { log ->
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(log.eventTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                  Text("${log.userName} · ${log.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusPill(
                  text = "${log.hours} hrs",
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }
        }
      }
    }

    if (section != "Polls") {
      val fabLabel = when (section) {
        "Events" -> "Create Event"
        "Swap & Free" -> "Add Item"
        "Library" -> "Share Book"
        "Issues" -> "Report Issue"
        else -> "Log Hours"
      }
      FloatingActionButton(
        onClick = {
          when (section) {
            "Events" -> showCreateEvent = true
            "Swap & Free" -> showAddSwap = true
            "Library" -> showAddBook = true
            "Issues" -> showCreateIssue = true
            "Volunteer Log" -> showLogHours = true
          }
        },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(16.dp)
          .testTag("community_fab"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Filled.Add, contentDescription = fabLabel)
          Text(fabLabel, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }

  if (showCreateEvent) {
    CreateEventDialog(
      onDismiss = { showCreateEvent = false },
      onSubmit = { title, type, date, loc, desc, cap ->
        onCreateEvent(title, type, date, loc, desc, cap)
        showCreateEvent = false
      },
    )
  }

  if (showLogHours) {
    LogHoursDialog(
      onDismiss = { showLogHours = false },
      onSubmit = { title, hrs ->
        onLogVolunteerHours(title, hrs)
        showLogHours = false
      },
    )
  }

  if (showAddSwap) {
    AddSwapDialog(
      onDismiss = { showAddSwap = false },
      onSubmit = { title, mode, window ->
        onAddSwapItem(title, mode, window)
        showAddSwap = false
      },
    )
  }

  if (showAddBook) {
    AddBookDialog(
      onDismiss = { showAddBook = false },
      onSubmit = { title, author ->
        onAddBook(title, author)
        showAddBook = false
      },
    )
  }

  if (showCreateIssue) {
    CreateIssueDialog(
      onDismiss = { showCreateIssue = false },
      onSubmit = { cat, desc, area ->
        onCreateIssue(cat, desc, area)
        showCreateIssue = false
      },
    )
  }
}

@Composable
private fun EventCard(
  event: CommunityEvent,
  activeUserId: String,
  onToggleRsvp: () -> Unit,
  onAddToCalendar: () -> Unit,
) {
  val isGoing = activeUserId in event.rsvpUserIds
  val isWaitlisted = activeUserId in event.waitlistUserIds
  val isFull = event.rsvpUserIds.size >= event.capacity

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().testTag("event_card_${event.id}"),
  ) {
    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StatusPill(
          text = event.type.label,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
          text = "${event.rsvpUserIds.size}/${event.capacity} going" +
            if (event.waitlistUserIds.isNotEmpty()) " · ${event.waitlistUserIds.size} waitlist" else "",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Text(event.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text("${event.dateDisplay} · ${event.location}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
      Text(event.description, style = MaterialTheme.typography.bodyMedium)

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(
          onClick = onToggleRsvp,
          colors = if (isGoing || isWaitlisted) ButtonDefaults.outlinedButtonColors() else ButtonDefaults.buttonColors(),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("rsvp_event_${event.id}"),
        ) {
          Text(
            when {
              isGoing -> "Cancel RSVP"
              isWaitlisted -> "Leave Waitlist"
              isFull -> "Join Waitlist"
              else -> "RSVP (${event.volunteerHours}h)"
            }
          )
        }
        OutlinedButton(
          onClick = onAddToCalendar,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ics_event_${event.id}"),
        ) {
          Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Add to Calendar")
        }
      }
    }
  }
}

@Composable
private fun PollCard(
  poll: CommunityPoll,
  activeUserId: String,
  onVote: (String) -> Unit,
) {
  val selectedOption = poll.userVotes[activeUserId]
  val hasVoted = selectedOption != null
  val totalVotes = poll.options.sumOf { it.votes }.coerceAtLeast(1)

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().testTag("poll_card_${poll.id}"),
  ) {
    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Filled.HowToVote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text("Community Poll · 1 vote per resident", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
      }
      Text(poll.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

      poll.options.forEach { opt ->
        if (!hasVoted) {
          OutlinedButton(
            onClick = { onVote(opt.id) },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("vote_${poll.id}_${opt.id}"),
          ) {
            Text(opt.label)
          }
        } else {
          val pct = ((opt.votes * 100f) / totalVotes).toInt()
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(
                text = if (selectedOption == opt.id) "${opt.label} (Your vote)" else opt.label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selectedOption == opt.id) FontWeight.Bold else FontWeight.Normal,
              )
              Text("$pct% (${opt.votes})", style = MaterialTheme.typography.labelMedium)
            }
            LinearProgressIndicator(
              progress = { opt.votes.toFloat() / totalVotes.toFloat() },
              modifier = Modifier.fillMaxWidth().height(8.dp),
            )
          }
        }
      }
      Text("Closes ${poll.closesOn} · ${poll.options.sumOf { it.votes }} total votes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun SwapItemCard(
  item: SwapItem,
  activeUserName: String,
  onToggleClaim: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        StatusPill(item.mode, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        Text("${item.ownerName} · ${item.roughArea}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text("Pick-up window: ${item.pickupWindow}", style = MaterialTheme.typography.bodySmall)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        val claimedByMe = item.claimedByUserName == activeUserName
        val available = item.claimedByUserName == null
        Button(
          onClick = onToggleClaim,
          enabled = available || claimedByMe,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("claim_swap_${item.id}"),
        ) {
          Text(
            when {
              claimedByMe -> "Release Pick-up"
              available -> "Claim Pick-up"
              else -> "Reserved by ${item.claimedByUserName}"
            }
          )
        }
      }
    }
  }
}

@Composable
private fun LibraryBookCard(
  book: LibraryBook,
  activeUserName: String,
  onToggleBorrow: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
          Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text("by ${book.author} · Shared by ${book.ownerName} (${book.roughArea})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
      if (book.checkedOutBy != null) {
        Text(
          "Checked out by ${book.checkedOutBy} (${book.checkoutDate}) · Return by ${book.returnDueDate}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      } else {
        Text("Available in Block B lending shelf", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
      }
      val borrowedByMe = book.checkedOutBy == activeUserName
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        OutlinedButton(
          onClick = onToggleBorrow,
          enabled = book.checkedOutBy == null || borrowedByMe,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("borrow_book_${book.id}"),
        ) {
          Text(
            when {
              borrowedByMe -> "Return Book"
              book.checkedOutBy == null -> "Borrow (14 days)"
              else -> "Checked Out"
            }
          )
        }
      }
    }
  }
}

@Composable
private fun IssueReportCard(
  issue: IssueReport,
  upvoted: Boolean,
  onUpvote: () -> Unit,
) {
  val statusStyle = when (issue.status) {
    IssueStatus.REPORTED -> AmberOfficialContainer to OnAmberOfficialContainer
    IssueStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    IssueStatus.RESOLVED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
  }
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        StatusPill(issue.category.label, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, Icons.Filled.ReportProblem)
        StatusPill(issue.status.label, statusStyle.first, statusStyle.second)
      }
      Text(issue.description, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("${issue.roughArea} · ${issue.reportedDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(
          onClick = onUpvote,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("upvote_issue_${issue.id}"),
        ) {
          Icon(Icons.Filled.ThumbUp, contentDescription = "Upvote issue", modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (upvoted) "+1 (${issue.upvotedUserIds.size})" else "Vote +1 (${issue.upvotedUserIds.size})")
        }
      }
    }
  }
}

@Composable
private fun CreateEventDialog(
  onDismiss: () -> Unit,
  onSubmit: (String, EventType, String, String, String, Int) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var type by remember { mutableStateOf(EventType.WORKSHOP) }
  var dateDisplay by remember { mutableStateOf("Sun, 06 Dec · 10:00 AM") }
  var location by remember { mutableStateOf("Block B Gazebo") }
  var desc by remember { mutableStateOf("") }
  var capacityText by remember { mutableStateOf("15") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Create Community Event", fontWeight = FontWeight.Bold) },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          EventType.entries.forEach { t ->
            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.label) })
          }
        }
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event title") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("create_event_title"))
        OutlinedTextField(value = dateDisplay, onValueChange = { dateDisplay = it }, label = { Text("Date & time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Common area location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth().testTag("create_event_desc"))
        OutlinedTextField(value = capacityText, onValueChange = { capacityText = it.filter(Char::isDigit) }, label = { Text("Capacity") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(title, type, dateDisplay, location, desc, capacityText.toIntOrNull() ?: 15) },
        enabled = title.isNotBlank() && desc.isNotBlank(),
        modifier = Modifier.testTag("submit_create_event"),
      ) { Text("Publish Event") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
  )
}

@Composable
private fun LogHoursDialog(onDismiss: () -> Unit, onSubmit: (String, Int) -> Unit) {
  var title by remember { mutableStateOf("") }
  var hours by remember { mutableStateOf("2") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Log Volunteer Hours", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Activity or Event") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = hours, onValueChange = { hours = it.filter(Char::isDigit) }, label = { Text("Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = {
      Button(onClick = { onSubmit(title, hours.toIntOrNull() ?: 1) }, enabled = title.isNotBlank()) { Text("Save Hours") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
  )
}

@Composable
private fun AddSwapDialog(onDismiss: () -> Unit, onSubmit: (String, String, String) -> Unit) {
  var title by remember { mutableStateOf("") }
  var mode by remember { mutableStateOf("Free") }
  var window by remember { mutableStateOf("Today 6:00 PM – 8:00 PM") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Post to Free & Swap Board", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(selected = mode == "Free", onClick = { mode = "Free" }, label = { Text("Free") })
          FilterChip(selected = mode == "Swap", onClick = { mode = "Swap" }, label = { Text("Swap") })
        }
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Item title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = window, onValueChange = { window = it }, label = { Text("Pick-up window") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = { Button(onClick = { onSubmit(title, mode, window) }, enabled = title.isNotBlank()) { Text("Add Item") } },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
  )
}

@Composable
private fun AddBookDialog(onDismiss: () -> Unit, onSubmit: (String, String) -> Unit) {
  var title by remember { mutableStateOf("") }
  var author by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Share Book in Library", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Book title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = { Button(onClick = { onSubmit(title, author) }, enabled = title.isNotBlank() && author.isNotBlank()) { Text("Share Book") } },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
  )
}

@Composable
private fun CreateIssueDialog(onDismiss: () -> Unit, onSubmit: (IssueCategory, String, String) -> Unit) {
  var category by remember { mutableStateOf(IssueCategory.STREETLIGHT) }
  var desc by remember { mutableStateOf("") }
  var area by remember { mutableStateOf("Block B Common Path") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Report Civic / Society Issue", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          IssueCategory.entries.forEach { c ->
            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
          }
        }
        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Issue details") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Rough location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = { Button(onClick = { onSubmit(category, desc, area) }, enabled = desc.isNotBlank()) { Text("Submit Issue") } },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
  )
}
