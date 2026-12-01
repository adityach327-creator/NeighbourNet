package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.LocalStorageRepository
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed class SubScreen {
  data object None : SubScreen()
  data object PrivacyAndRulesQuiz : SubScreen()
  data object AdminPanel : SubScreen()
  data object WasteCalendar : SubScreen()
  data object SuggestionBox : SubScreen()
  data object MeetingMinutes : SubScreen()
  data object PrivacyPolicyAndDemo : SubScreen()
}

data class NeighbourNetUiState(
  val snapshot: AppSnapshot,
  val currentTab: MainTab = MainTab.HOME,
  val subScreen: SubScreen = SubScreen.None,
  val showEmergencySheet: Boolean = false,
  val snackbarMessage: String? = null,
) {
  val activeUser: UserAccount?
    get() = snapshot.users.firstOrNull { it.id == snapshot.activeUserId }
}

class NeighbourNetViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = LocalStorageRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(
    NeighbourNetUiState(snapshot = repo.loadSnapshot())
  )
  val uiState: StateFlow<NeighbourNetUiState> = _uiState.asStateFlow()

  private fun nowDisplay(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
    return sdf.format(Date())
  }

  private fun todayShort(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    return sdf.format(Date())
  }

  private fun mutateSnapshot(
    message: String? = null,
    transform: (AppSnapshot) -> AppSnapshot,
  ) {
    _uiState.update { current ->
      val updated = transform(current.snapshot)
      repo.saveSnapshot(updated)
      current.copy(
        snapshot = updated,
        snackbarMessage = message ?: current.snackbarMessage,
      )
    }
  }

  fun consumeSnackbar() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  fun selectTab(tab: MainTab) {
    _uiState.update { it.copy(currentTab = tab, subScreen = SubScreen.None) }
  }

  fun openSubScreen(screen: SubScreen) {
    _uiState.update { it.copy(subScreen = screen) }
  }

  fun closeSubScreen() {
    _uiState.update { it.copy(subScreen = SubScreen.None) }
  }

  fun setEmergencySheetVisible(visible: Boolean) {
    _uiState.update { it.copy(showEmergencySheet = visible) }
  }

  // --- Auth / Demo Switching / Onboarding ---

  fun switchDemoAccount(userId: String) {
    val user = _uiState.value.snapshot.users.firstOrNull { it.id == userId } ?: return
    mutateSnapshot(message = "Signed in as ${user.name}") { snap ->
      snap.copy(activeUserId = user.id)
    }
    _uiState.update {
      it.copy(
        currentTab = MainTab.HOME,
        subScreen = if (user.status == ApprovalStatus.APPROVED && (!user.privacyAccepted || !user.rulesQuizPassed)) {
          SubScreen.PrivacyAndRulesQuiz
        } else {
          SubScreen.None
        },
      )
    }
  }

  fun signOutToWelcome() {
    mutateSnapshot { snap -> snap.copy(activeUserId = null) }
    _uiState.update { it.copy(currentTab = MainTab.HOME, subScreen = SubScreen.None) }
  }

  fun requestToJoin(
    name: String,
    blockIdentifier: String,
    method: VerificationMethod,
    inviteOrNote: String,
    privacyAccepted: Boolean,
  ) {
    val cleanName = name.trim()
    val cleanBlock = blockIdentifier.trim().ifEmpty { "Greenview Residency, Block B" }
    if (cleanName.isEmpty() || !privacyAccepted) return

    // Invite code "GREENB" auto-approves for demo convenience if entered, otherwise pending RWA approval
    val autoApprove = method == VerificationMethod.INVITE &&
      inviteOrNote.trim().equals("GREENB", ignoreCase = true)

    val newUser = UserAccount(
      id = "user_${UUID.randomUUID().toString().take(8)}",
      name = cleanName,
      blockIdentifier = cleanBlock,
      verificationMethod = method,
      status = if (autoApprove) ApprovalStatus.APPROVED else ApprovalStatus.PENDING,
      role = UserRole.RESIDENT,
      maskedPhone = "+91 ••••• ${(1000..9999).random()}",
      privacyAccepted = true,
      rulesQuizPassed = false,
    )

    mutateSnapshot(
      message = if (autoApprove) {
        "Invite verified! Complete the quick rules check to start posting."
      } else {
        "Join request sent to Block B RWA for review."
      }
    ) { snap ->
      snap.copy(
        users = snap.users + newUser,
        activeUserId = newUser.id,
      )
    }

    _uiState.update {
      it.copy(
        subScreen = if (autoApprove) SubScreen.PrivacyAndRulesQuiz else SubScreen.None
      )
    }
  }

  fun completePrivacyAndQuiz() {
    val activeId = _uiState.value.activeUser?.id ?: return
    mutateSnapshot(message = "Community rules check passed. Welcome to Greenview Residency!") { snap ->
      snap.copy(
        users = snap.users.map { u ->
          if (u.id == activeId) u.copy(privacyAccepted = true, rulesQuizPassed = true) else u
        }
      )
    }
    _uiState.update { it.copy(subScreen = SubScreen.None) }
  }

  // --- Home Posts ---

  fun toggleSavePost(postId: String) {
    mutateSnapshot { snap ->
      snap.copy(
        posts = snap.posts.map { p ->
          if (p.id == postId) p.copy(saved = !p.saved, unread = false) else p
        }
      )
    }
  }

  fun markPostRead(postId: String) {
    mutateSnapshot { snap ->
      snap.copy(
        posts = snap.posts.map { p -> if (p.id == postId) p.copy(unread = false) else p }
      )
    }
  }

  fun markAllPostsRead() {
    mutateSnapshot(message = "All posts marked as read") { snap ->
      snap.copy(posts = snap.posts.map { it.copy(unread = false) })
    }
  }

  fun createPost(
    category: PostCategory,
    title: String,
    body: String,
    expiryDays: Int,
    publishAsOfficial: Boolean,
    respectQuietHours: Boolean,
  ) {
    val user = _uiState.value.activeUser ?: return
    if (user.status != ApprovalStatus.APPROVED) return
    if (!user.rulesQuizPassed || !user.privacyAccepted) {
      _uiState.update { it.copy(subScreen = SubScreen.PrivacyAndRulesQuiz) }
      return
    }
    // Enforce rule: ONLY admins can publish official announcements
    val isOfficial = publishAsOfficial && user.role == UserRole.ADMIN
    val expiryLabel = if (expiryDays <= 2) "26 Nov 2026" else if (expiryDays <= 7) "01 Dec 2026" else "08 Dec 2026"
    val newPost = Post(
      id = "post_${UUID.randomUUID().toString().take(8)}",
      authorId = user.id,
      authorName = user.name,
      authorBlock = if (isOfficial) "Block B RWA" else user.blockIdentifier.substringAfter("· ").ifBlank { "Block B" },
      category = category,
      title = title.trim(),
      body = body.trim(),
      createdDate = todayShort(),
      expiryDate = expiryLabel,
      isOfficial = isOfficial,
      unread = false,
      saved = false,
      quietHoursRespected = respectQuietHours,
    )

    mutateSnapshot(
      message = if (isOfficial) "Official announcement pinned at top" else "Community post published"
    ) { snap ->
      val updatedLogs = if (isOfficial) {
        listOf(
          AdminLogEntry(
            id = "log_${UUID.randomUUID().toString().take(8)}",
            adminName = user.name,
            action = "Published official announcement: ${newPost.title} (Quiet hours respected: $respectQuietHours)",
            timestamp = nowDisplay(),
          )
        ) + snap.adminLogs
      } else snap.adminLogs
      snap.copy(
        posts = listOf(newPost) + snap.posts,
        adminLogs = updatedLogs,
      )
    }
  }

  fun reportContent(targetType: String, targetId: String, summary: String, reason: String) {
    val user = _uiState.value.activeUser ?: return
    val report = ModerationReport(
      id = "mod_${UUID.randomUUID().toString().take(8)}",
      targetType = targetType,
      targetId = targetId,
      targetSummary = summary,
      reason = reason.ifBlank { "Reported by resident for review" },
      reportedBy = user.name,
      createdAt = nowDisplay(),
      status = ModerationStatus.PENDING,
    )
    mutateSnapshot(message = "Report sent to Block B moderators") { snap ->
      snap.copy(moderationReports = listOf(report) + snap.moderationReports)
    }
  }

  // --- Help & Services ---

  fun createHelpRequest(
    type: HelpType,
    category: String,
    title: String,
    description: String,
    chatChoice: ChatChoice,
  ) {
    val user = _uiState.value.activeUser ?: return
    val suggested = if (user.name.contains("Asha")) "Meera Nair (Block B · Wing 1)" else "Asha Rao (Block B · Wing 2)"
    val item = HelpRequest(
      id = "help_${UUID.randomUUID().toString().take(8)}",
      type = type,
      authorId = user.id,
      authorName = user.name,
      authorBlock = user.blockIdentifier.substringAfter("· ").ifBlank { "Block B" },
      category = category,
      title = title.trim(),
      description = description.trim(),
      status = HelpStatus.OPEN,
      suggestedNeighbour = suggested,
      chatChoice = chatChoice,
    )
    mutateSnapshot(message = "${type.label} posted") { snap ->
      snap.copy(helpRequests = listOf(item) + snap.helpRequests)
    }
  }

  fun matchHelpRequest(requestId: String, neighbourName: String? = null) {
    val user = _uiState.value.activeUser ?: return
    mutateSnapshot(message = "Neighbour matched") { snap ->
      snap.copy(
        helpRequests = snap.helpRequests.map { req ->
          if (req.id == requestId) {
            req.copy(
              status = HelpStatus.MATCHED,
              matchedNeighbour = neighbourName ?: req.suggestedNeighbour,
            )
          } else req
        }
      )
    }
  }

  fun resolveHelpRequest(requestId: String, rating: Int) {
    mutateSnapshot(message = "Marked resolved · Thank-you rating ($rating★) saved") { snap ->
      snap.copy(
        helpRequests = snap.helpRequests.map { req ->
          if (req.id == requestId) {
            req.copy(status = HelpStatus.RESOLVED, thankYouRating = rating)
          } else req
        }
      )
    }
  }

  fun addHelpMessage(requestId: String, messageBody: String) {
    val user = _uiState.value.activeUser ?: return
    if (messageBody.isBlank()) return
    mutateSnapshot { snap ->
      snap.copy(
        helpRequests = snap.helpRequests.map { req ->
          if (req.id == requestId) {
            val newMsg = HelpMessage(
              id = "hm_${UUID.randomUUID().toString().take(8)}",
              senderName = user.name,
              senderBlock = user.blockIdentifier.substringAfter("· ").ifBlank { "Block B" },
              body = messageBody.trim(),
              timestamp = "Just now",
              isPrivate = req.chatChoice == ChatChoice.PRIVATE,
            )
            req.copy(messages = req.messages + newMsg)
          } else req
        }
      )
    }
  }

  fun toggleVouchService(serviceId: String) {
    val userId = _uiState.value.activeUser?.id ?: return
    mutateSnapshot { snap ->
      snap.copy(
        serviceProviders = snap.serviceProviders.map { srv ->
          if (srv.id == serviceId) {
            val already = userId in srv.vouchedUserIds
            srv.copy(
              vouchCount = if (already) srv.vouchCount - 1 else srv.vouchCount + 1,
              vouchedUserIds = if (already) srv.vouchedUserIds - userId else srv.vouchedUserIds + userId,
              lastVerifiedDate = todayShort(),
            )
          } else srv
        }
      )
    }
  }

  fun toggleGroupBuy(offerId: String) {
    val userId = _uiState.value.activeUser?.id ?: return
    mutateSnapshot { snap ->
      snap.copy(
        groupBuys = snap.groupBuys.map { gb ->
          if (gb.id == offerId) {
            val joined = userId in gb.joinedUserIds
            gb.copy(
              joinedUserIds = if (joined) gb.joinedUserIds - userId else gb.joinedUserIds + userId
            )
          } else gb
        }
      )
    }
  }

  // --- Lost & Found ---

  fun createLostFound(
    kind: LostFoundKind,
    lostOrFound: LostOrFound,
    title: String,
    description: String,
    colorNote: String,
    photoKey: String,
    roughArea: String,
    radiusMeters: Int,
    checkQuestion: String,
    expectedAnswerHint: String,
  ) {
    val user = _uiState.value.activeUser ?: return
    val reachCount = if (radiusMeters <= 500) 14 else 28
    val item = LostFoundItem(
      id = "lf_${UUID.randomUUID().toString().take(8)}",
      kind = kind,
      lostOrFound = lostOrFound,
      title = title.trim(),
      description = description.trim(),
      colorNote = colorNote.trim(),
      photoKey = photoKey,
      roughArea = roughArea.trim().ifEmpty { "Greenview Residency · Block B" },
      alertRadiusMeters = radiusMeters,
      alertReachCount = reachCount,
      status = LostFoundStatus.OPEN,
      posterId = user.id,
      posterName = user.name,
      posterMaskedPhone = user.maskedPhone,
      checkQuestion = checkQuestion.trim().ifEmpty { "Describe a unique mark or detail" },
      expectedAnswerHint = expectedAnswerHint.trim(),
    )
    mutateSnapshot(
      message = "Alert sent to $reachCount residents within ${if (radiusMeters == 1000) "1 km" else "$radiusMeters m"}"
    ) { snap ->
      snap.copy(lostFoundItems = listOf(item) + snap.lostFoundItems)
    }
  }

  fun submitLostFoundClaim(itemId: String, answer: String) {
    val user = _uiState.value.activeUser ?: return
    if (answer.isBlank()) return
    mutateSnapshot(message = "Claim submitted. Waiting for both sides to confirm contact sharing.") { snap ->
      snap.copy(
        lostFoundItems = snap.lostFoundItems.map { item ->
          if (item.id == itemId) {
            item.copy(
              status = LostFoundStatus.CLAIM_PENDING,
              claimantId = user.id,
              claimantName = user.name,
              claimantAnswer = answer.trim(),
              claimantMaskedPhone = user.maskedPhone,
              mutualAgreement = false,
            )
          } else item
        }
      )
    }
  }

  fun acceptMutualClaim(itemId: String) {
    mutateSnapshot(message = "Both sides agreed. Masked contacts are now visible.") { snap ->
      snap.copy(
        lostFoundItems = snap.lostFoundItems.map { item ->
          if (item.id == itemId) {
            item.copy(mutualAgreement = true)
          } else item
        }
      )
    }
  }

  fun markLostFoundReturned(itemId: String, thankYouNote: String) {
    mutateSnapshot(message = "Marked as returned. Thank you for helping your neighbour!") { snap ->
      snap.copy(
        lostFoundItems = snap.lostFoundItems.map { item ->
          if (item.id == itemId) {
            item.copy(
              status = LostFoundStatus.RETURNED,
              thankYouNote = thankYouNote.trim().ifEmpty { "Thank you so much for returning this safely!" },
            )
          } else item
        }
      )
    }
  }

  fun archiveLostFound(itemId: String) {
    mutateSnapshot(message = "Post archived") { snap ->
      snap.copy(
        lostFoundItems = snap.lostFoundItems.map { item ->
          if (item.id == itemId) item.copy(status = LostFoundStatus.ARCHIVED) else item
        }
      )
    }
  }

  // --- Events & Community ---

  fun createEvent(
    title: String,
    type: EventType,
    dateDisplay: String,
    location: String,
    description: String,
    capacity: Int,
  ) {
    val user = _uiState.value.activeUser ?: return
    val newEvent = CommunityEvent(
      id = "evt_${UUID.randomUUID().toString().take(8)}",
      title = title.trim(),
      type = type,
      dateDisplay = dateDisplay.trim().ifEmpty { "Next Sunday · 10:00 AM" },
      startIsoUtc = "20261206T043000Z",
      endIsoUtc = "20261206T063000Z",
      location = location.trim().ifEmpty { "Block B Courtyard" },
      description = description.trim(),
      capacity = capacity.coerceAtLeast(2),
      rsvpUserIds = listOf(user.id),
      waitlistUserIds = emptyList(),
      volunteerHours = if (type == EventType.VOLUNTEERING || type == EventType.CLEANUP_DRIVE) 2 else 1,
    )
    mutateSnapshot(message = "Community event created") { snap ->
      snap.copy(events = listOf(newEvent) + snap.events)
    }
  }

  fun toggleRsvpOrWaitlist(eventId: String) {
    val user = _uiState.value.activeUser ?: return
    mutateSnapshot { snap ->
      snap.copy(
        events = snap.events.map { evt ->
          if (evt.id != eventId) evt
          else when {
            user.id in evt.rsvpUserIds -> {
              val remaining = evt.rsvpUserIds - user.id
              val promoted = evt.waitlistUserIds.firstOrNull()
              evt.copy(
                rsvpUserIds = if (promoted != null) remaining + promoted else remaining,
                waitlistUserIds = if (promoted != null) evt.waitlistUserIds.drop(1) else evt.waitlistUserIds,
              )
            }
            user.id in evt.waitlistUserIds -> evt.copy(waitlistUserIds = evt.waitlistUserIds - user.id)
            evt.rsvpUserIds.size < evt.capacity -> evt.copy(rsvpUserIds = evt.rsvpUserIds + user.id)
            else -> evt.copy(waitlistUserIds = evt.waitlistUserIds + user.id)
          }
        }
      )
    }
  }

  fun exportEventIcs(event: CommunityEvent) {
    repo.exportEventToCalendar(event).onFailure {
      _uiState.update { it.copy(snackbarMessage = "Calendar export prepared for ${event.title}") }
    }
  }

  fun logVolunteerHours(eventTitle: String, hours: Int) {
    val user = _uiState.value.activeUser ?: return
    val entry = VolunteerLogEntry(
      id = "vol_${UUID.randomUUID().toString().take(8)}",
      userId = user.id,
      userName = user.name,
      eventTitle = eventTitle.trim(),
      hours = hours.coerceIn(1, 12),
      date = todayShort(),
    )
    mutateSnapshot(message = "Logged ${entry.hours} volunteer hour(s)") { snap ->
      snap.copy(volunteerLogs = listOf(entry) + snap.volunteerLogs)
    }
  }

  fun voteInPoll(pollId: String, optionId: String) {
    val userId = _uiState.value.activeUser?.id ?: return
    mutateSnapshot(message = "Vote recorded (1 vote per resident)") { snap ->
      snap.copy(
        polls = snap.polls.map { poll ->
          if (poll.id != pollId || userId in poll.userVotes) poll
          else poll.copy(
            options = poll.options.map { opt ->
              if (opt.id == optionId) opt.copy(votes = opt.votes + 1) else opt
            },
            userVotes = poll.userVotes + (userId to optionId),
          )
        }
      )
    }
  }

  fun toggleClaimSwapItem(itemId: String) {
    val user = _uiState.value.activeUser ?: return
    mutateSnapshot { snap ->
      snap.copy(
        swapItems = snap.swapItems.map { item ->
          if (item.id != itemId) item
          else if (item.claimedByUserName == user.name) item.copy(claimedByUserName = null)
          else if (item.claimedByUserName == null) item.copy(claimedByUserName = user.name)
          else item
        }
      )
    }
  }

  fun addSwapItem(title: String, mode: String, pickupWindow: String) {
    val user = _uiState.value.activeUser ?: return
    val item = SwapItem(
      id = "swap_${UUID.randomUUID().toString().take(8)}",
      title = title.trim(),
      mode = mode,
      ownerName = user.name,
      roughArea = user.blockIdentifier.substringAfter("· ").ifBlank { "Block B" },
      pickupWindow = pickupWindow.trim().ifEmpty { "Evening 6:00 PM – 8:00 PM" },
    )
    mutateSnapshot(message = "Added to Free & Swap board") { snap ->
      snap.copy(swapItems = listOf(item) + snap.swapItems)
    }
  }

  fun toggleBorrowBook(bookId: String) {
    val user = _uiState.value.activeUser ?: return
    mutateSnapshot { snap ->
      snap.copy(
        libraryBooks = snap.libraryBooks.map { book ->
          if (book.id != bookId) book
          else if (book.checkedOutBy == null) {
            book.copy(
              checkedOutBy = user.name,
              checkoutDate = todayShort(),
              returnDueDate = "08 Dec 2026",
            )
          } else if (book.checkedOutBy == user.name) {
            book.copy(checkedOutBy = null, checkoutDate = null, returnDueDate = null)
          } else book
        }
      )
    }
  }

  fun addLibraryBook(title: String, author: String) {
    val user = _uiState.value.activeUser ?: return
    val book = LibraryBook(
      id = "book_${UUID.randomUUID().toString().take(8)}",
      title = title.trim(),
      author = author.trim(),
      ownerName = user.name,
      roughArea = user.blockIdentifier.substringAfter("· ").ifBlank { "Block B" },
    )
    mutateSnapshot(message = "Book added to Lending Library") { snap ->
      snap.copy(libraryBooks = listOf(book) + snap.libraryBooks)
    }
  }

  fun createIssueReport(category: IssueCategory, description: String, roughArea: String) {
    val userId = _uiState.value.activeUser?.id ?: return
    val issue = IssueReport(
      id = "iss_${UUID.randomUUID().toString().take(8)}",
      category = category,
      description = description.trim(),
      roughArea = roughArea.trim().ifEmpty { "Block B Common Area" },
      status = IssueStatus.REPORTED,
      upvotedUserIds = listOf(userId),
      reportedDate = todayShort(),
    )
    mutateSnapshot(message = "Issue reported to Block B maintenance") { snap ->
      snap.copy(issueReports = listOf(issue) + snap.issueReports)
    }
  }

  fun toggleUpvoteIssue(issueId: String) {
    val userId = _uiState.value.activeUser?.id ?: return
    mutateSnapshot { snap ->
      snap.copy(
        issueReports = snap.issueReports.map { issue ->
          if (issue.id != issueId) issue
          else {
            val voted = userId in issue.upvotedUserIds
            issue.copy(
              upvotedUserIds = if (voted) issue.upvotedUserIds - userId else issue.upvotedUserIds + userId
            )
          }
        }
      )
    }
  }

  // --- Profile, Preferences & Governance ---

  fun setLargeText(enabled: Boolean) {
    mutateSnapshot { snap -> snap.copy(largeTextEnabled = enabled) }
  }

  fun toggleQuietHours(enabled: Boolean) {
    val userId = _uiState.value.activeUser?.id ?: return
    mutateSnapshot { snap ->
      snap.copy(
        users = snap.users.map { u ->
          if (u.id == userId) u.copy(quietHoursEnabled = enabled) else u
        }
      )
    }
  }

  fun toggleShareMaskedContact(enabled: Boolean) {
    val userId = _uiState.value.activeUser?.id ?: return
    mutateSnapshot { snap ->
      snap.copy(
        users = snap.users.map { u ->
          if (u.id == userId) u.copy(shareMaskedContactOnMatch = enabled) else u
        }
      )
    }
  }

  fun toggleCategoryNotification(category: String, enabled: Boolean) {
    val userId = _uiState.value.activeUser?.id ?: return
    mutateSnapshot { snap ->
      snap.copy(
        users = snap.users.map { u ->
          if (u.id == userId) {
            u.copy(notificationPrefs = u.notificationPrefs + (category to enabled))
          } else u
        }
      )
    }
  }

  fun submitSuggestion(message: String) {
    val user = _uiState.value.activeUser ?: return
    if (message.isBlank()) return
    val sug = SuggestionItem(
      id = "sug_${UUID.randomUUID().toString().take(8)}",
      authorName = user.name,
      message = message.trim(),
      status = SuggestionStatus.UNDER_REVIEW,
      date = todayShort(),
    )
    mutateSnapshot(message = "Suggestion submitted to RWA box") { snap ->
      snap.copy(suggestions = listOf(sug) + snap.suggestions)
    }
  }

  fun buildCurrentUserExportJson(): String {
    val user = _uiState.value.activeUser ?: return "{}"
    return repo.buildUserDataJson(user, _uiState.value.snapshot)
  }

  fun shareCurrentUserDataJson() {
    val user = _uiState.value.activeUser ?: return
    repo.shareUserDataJson(user, _uiState.value.snapshot).onFailure {
      _uiState.update { it.copy(snackbarMessage = "JSON export ready in preview.") }
    }
  }

  fun deleteCurrentAccount() {
    val active = _uiState.value.activeUser ?: return
    mutateSnapshot(message = "Account data removed from this device") { snap ->
      snap.copy(
        users = snap.users.filterNot { it.id == active.id },
        activeUserId = null,
      )
    }
    _uiState.update { it.copy(currentTab = MainTab.HOME, subScreen = SubScreen.None) }
  }

  fun resetAllDemoData() {
    val fresh = repo.resetToDemoData()
    _uiState.update {
      it.copy(
        snapshot = fresh,
        currentTab = MainTab.HOME,
        subScreen = SubScreen.None,
        snackbarMessage = "Demo reset to Greenview Residency defaults",
      )
    }
  }

  // --- Admin Actions (enforced ADMIN role) ---

  fun moderateReport(reportId: String, resolution: ModerationStatus) {
    val admin = _uiState.value.activeUser ?: return
    if (admin.role != UserRole.ADMIN) return
    val report = _uiState.value.snapshot.moderationReports.firstOrNull { it.id == reportId } ?: return

    mutateSnapshot(message = "Moderation action recorded: ${resolution.label}") { snap ->
      val updatedPosts = if (resolution == ModerationStatus.REMOVED && report.targetType == "Post") {
        snap.posts.map { p -> if (p.id == report.targetId) p.copy(isRemoved = true) else p }
      } else snap.posts

      val updatedLostFound = if (resolution == ModerationStatus.REMOVED && report.targetType == "Lost & Found Claim") {
        snap.lostFoundItems.map { item ->
          if (item.id == report.targetId) {
            item.copy(
              status = LostFoundStatus.OPEN,
              claimantId = null,
              claimantName = null,
              claimantAnswer = null,
              claimantMaskedPhone = null,
              mutualAgreement = false,
            )
          } else item
        }
      } else snap.lostFoundItems

      val logEntry = AdminLogEntry(
        id = "log_${UUID.randomUUID().toString().take(8)}",
        adminName = admin.name,
        action = "${resolution.label} report on ${report.targetType}: ${report.targetSummary}",
        timestamp = nowDisplay(),
      )

      snap.copy(
        posts = updatedPosts,
        lostFoundItems = updatedLostFound,
        moderationReports = snap.moderationReports.map { r ->
          if (r.id == reportId) r.copy(status = resolution) else r
        },
        adminLogs = listOf(logEntry) + snap.adminLogs,
      )
    }
  }

  fun decideJoinRequest(userId: String, approve: Boolean) {
    val admin = _uiState.value.activeUser ?: return
    if (admin.role != UserRole.ADMIN) return
    val target = _uiState.value.snapshot.users.firstOrNull { it.id == userId } ?: return
    val newStatus = if (approve) ApprovalStatus.APPROVED else ApprovalStatus.DECLINED

    mutateSnapshot(message = "${target.name} ${newStatus.label.lowercase()}") { snap ->
      val logEntry = AdminLogEntry(
        id = "log_${UUID.randomUUID().toString().take(8)}",
        adminName = admin.name,
        action = "${if (approve) "Approved" else "Declined"} join request for ${target.name} (${target.verificationMethod.label})",
        timestamp = nowDisplay(),
      )
      snap.copy(
        users = snap.users.map { u -> if (u.id == userId) u.copy(status = newStatus) else u },
        adminLogs = listOf(logEntry) + snap.adminLogs,
      )
    }
  }
}
