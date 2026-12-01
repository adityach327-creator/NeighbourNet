package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Post
import com.example.model.PostCategory
import com.example.model.UserAccount
import com.example.model.UserRole
import com.example.ui.components.CommunityPostBadge
import com.example.ui.components.EmergencyHelplinesCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.OfficialBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberOfficial
import com.example.ui.theme.AmberOfficialContainer
import com.example.ui.theme.OnAmberOfficialContainer

@Composable
fun HomeFeedScreen(
  activeUser: UserAccount,
  posts: List<Post>,
  onToggleSave: (String) -> Unit,
  onMarkRead: (String) -> Unit,
  onMarkAllRead: () -> Unit,
  onCreatePost: (PostCategory, String, String, Int, Boolean, Boolean) -> Unit,
  onReportPost: (Post, String) -> Unit,
) {
  var selectedCategory by remember { mutableStateOf<PostCategory?>(null) }
  var savedOnly by remember { mutableStateOf(false) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var reportingPost by remember { mutableStateOf<Post?>(null) }

  val visiblePosts = posts.filter { !it.isRemoved }
  val officialPosts = visiblePosts.filter { it.isOfficial && !it.isSponsored }
  val sponsoredPosts = visiblePosts.filter { it.isSponsored }
  val communityPosts = visiblePosts.filter { !it.isOfficial && !it.isSponsored }.filter { post ->
    val categoryOk = selectedCategory == null || post.category == selectedCategory
    val savedOk = !savedOnly || post.saved
    categoryOk && savedOk
  }
  val unreadCount = visiblePosts.count { it.unread }

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        EmergencyHelplinesCard(compact = true)
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Campaign, contentDescription = null, tint = AmberOfficial)
            Text(
              text = "Pinned Official Notices",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          if (unreadCount > 0) {
            TextButton(
              onClick = onMarkAllRead,
              modifier = Modifier.testTag("mark_all_read_button"),
            ) {
              Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Mark $unreadCount read")
            }
          }
        }
      }

      if (officialPosts.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Filled.Campaign,
            title = "No pinned announcements",
            subtitle = "Official Block B RWA updates will appear here.",
          )
        }
      } else {
        items(officialPosts, key = { it.id }) { post ->
          PostCard(
            post = post,
            onToggleSave = { onToggleSave(post.id) },
            onCardTap = { onMarkRead(post.id) },
            onReport = { reportingPost = post },
          )
        }
      }

      item {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Community Feed",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedCategory == null && !savedOnly,
            onClick = { selectedCategory = null; savedOnly = false },
            label = { Text("All") },
            modifier = Modifier.testTag("filter_cat_all"),
          )
          FilterChip(
            selected = savedOnly,
            onClick = { savedOnly = !savedOnly },
            label = { Text("Saved") },
            leadingIcon = {
              Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            modifier = Modifier.testTag("filter_cat_saved"),
          )
          PostCategory.entries.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
              label = { Text(cat.label) },
              modifier = Modifier.testTag("filter_cat_${cat.name}"),
            )
          }
        }
      }

      if (communityPosts.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Filled.Forum,
            title = "No posts in this view",
            subtitle = "Try another category filter or create a new community post.",
          )
        }
      } else {
        items(communityPosts, key = { it.id }) { post ->
          PostCard(
            post = post,
            onToggleSave = { onToggleSave(post.id) },
            onCardTap = { onMarkRead(post.id) },
            onReport = { reportingPost = post },
          )
        }
      }

      if (sponsoredPosts.isNotEmpty()) {
        item {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Local Partner Notice (Separate from Safety)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        items(sponsoredPosts, key = { it.id }) { post ->
          PostCard(
            post = post,
            onToggleSave = { onToggleSave(post.id) },
            onCardTap = { onMarkRead(post.id) },
            onReport = { reportingPost = post },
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
        .testTag("create_post_fab"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Create post")
        Text("Create Post", fontWeight = FontWeight.SemiBold)
      }
    }
  }

  if (showCreateDialog) {
    CreatePostDialog(
      isAdmin = activeUser.role == UserRole.ADMIN,
      onDismiss = { showCreateDialog = false },
      onSubmit = { cat, title, body, expiryDays, isOfficial, respectQuietHours ->
        onCreatePost(cat, title, body, expiryDays, isOfficial, respectQuietHours)
        showCreateDialog = false
      },
    )
  }

  reportingPost?.let { target ->
    ReportContentDialog(
      title = "Report Post",
      summary = target.title,
      onDismiss = { reportingPost = null },
      onSubmit = { reason ->
        onReportPost(target, reason)
        reportingPost = null
      },
    )
  }
}

@Composable
private fun PostCard(
  post: Post,
  onToggleSave: () -> Unit,
  onCardTap: () -> Unit,
  onReport: () -> Unit,
) {
  val containerColor = when {
    post.isOfficial -> AmberOfficialContainer.copy(alpha = 0.42f)
    post.isSponsored -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    else -> MaterialTheme.colorScheme.surface
  }
  val borderColor = when {
    post.isOfficial -> AmberOfficial.copy(alpha = 0.45f)
    else -> MaterialTheme.colorScheme.outline
  }

  Card(
    onClick = onCardTap,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(1.dp, borderColor),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().testTag("post_card_${post.id}"),
  ) {
    Column(
      modifier = Modifier.padding(15.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          when {
            post.isOfficial -> OfficialBadge()
            post.isSponsored -> StatusPill(
              text = stringResource(R.string.badge_sponsored),
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            else -> CommunityPostBadge()
          }
          StatusPill(
            text = post.category.label,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          if (post.unread) {
            StatusPill(
              text = "New",
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            )
          }
        }
        IconButton(
          onClick = onToggleSave,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("save_post_${post.id}"),
        ) {
          Icon(
            imageVector = if (post.saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
            contentDescription = if (post.saved) "Unsave post" else "Save post",
            tint = if (post.saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text(post.body, style = MaterialTheme.typography.bodyMedium)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${post.authorName} · ${post.authorBlock}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
              Icons.Filled.Schedule,
              contentDescription = null,
              modifier = Modifier.size(13.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Posted ${post.createdDate} · Expires ${post.expiryDate}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        if (!post.isOfficial) {
          TextButton(
            onClick = onReport,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("report_post_${post.id}"),
          ) {
            Icon(Icons.Filled.Flag, contentDescription = "Report post", modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Report")
          }
        }
      }
    }
  }
}

@Composable
fun CreatePostDialog(
  isAdmin: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (PostCategory, String, String, Int, Boolean, Boolean) -> Unit,
) {
  var category by remember { mutableStateOf(PostCategory.GENERAL) }
  var title by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }
  var expiryDays by remember { mutableStateOf(7) }
  var publishOfficial by remember { mutableStateOf(false) }
  var respectQuietHours by remember { mutableStateOf(true) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Create Post", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = if (isAdmin) {
            "As an Admin, you can publish a Community Post or pin an Official Notice."
          } else {
            "Your post will be labelled 'Community Post'. Only verified admins can publish Official notices."
          },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          PostCategory.entries.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat.label) },
            )
          }
        }
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Headline") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("create_post_title"),
        )
        OutlinedTextField(
          value = body,
          onValueChange = { body = it },
          label = { Text("Details (no exact flat numbers or phones)") },
          minLines = 3,
          modifier = Modifier.fillMaxWidth().testTag("create_post_body"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          Text("Expires in:", style = MaterialTheme.typography.labelMedium)
          listOf(2 to "2 days", 7 to "7 days", 14 to "14 days").forEach { (days, label) ->
            FilterChip(
              selected = expiryDays == days,
              onClick = { expiryDays = days },
              label = { Text(label) },
            )
          }
        }
        if (isAdmin) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = publishOfficial, onCheckedChange = { publishOfficial = it })
            Text("Pin as Official Announcement", style = MaterialTheme.typography.bodySmall)
          }
          if (publishOfficial) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Checkbox(checked = respectQuietHours, onCheckedChange = { respectQuietHours = it })
              Text("Respect quiet hours (22:00 – 07:00)", style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(category, title, body, expiryDays, publishOfficial, respectQuietHours) },
        enabled = title.isNotBlank() && body.isNotBlank(),
        modifier = Modifier.testTag("submit_create_post"),
      ) {
        Text("Publish")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}

@Composable
fun ReportContentDialog(
  title: String,
  summary: String,
  onDismiss: () -> Unit,
  onSubmit: (String) -> Unit,
) {
  var reason by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Item: $summary", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
        OutlinedTextField(
          value = reason,
          onValueChange = { reason = it },
          label = { Text("Why are you reporting this?") },
          placeholder = { Text("e.g., Shares personal phone, spam, or fake claim") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("report_reason_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(reason) },
        modifier = Modifier.testTag("confirm_report_button"),
      ) {
        Text("Send to Moderators")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}
