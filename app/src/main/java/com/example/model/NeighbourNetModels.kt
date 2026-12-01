package com.example.model

enum class VerificationMethod(val label: String) {
  INVITE("Invite Code"),
  RWA_APPROVAL("RWA Approval"),
  ADDRESS_CHECK("One-time Address Check"),
}

enum class ApprovalStatus(val label: String) {
  PENDING("Pending"),
  APPROVED("Approved"),
  DECLINED("Declined"),
}

enum class UserRole(val label: String) {
  RESIDENT("Resident"),
  MODERATOR("Moderator"),
  ADMIN("Admin & Moderator"),
}

enum class PostCategory(val label: String) {
  WATER("Water"),
  POWER("Power"),
  REPAIRS("Repairs"),
  SAFETY("Safety"),
  EVENTS("Events"),
  GENERAL("General"),
  BUY_SELL("Buy & Sell"),
}

enum class HelpType(val label: String) {
  REQUEST("Request"),
  OFFER("Offer"),
}

enum class HelpStatus(val label: String) {
  OPEN("Open"),
  MATCHED("Matched"),
  RESOLVED("Resolved"),
}

enum class ChatChoice(val label: String) {
  PRIVATE("Private chat"),
  PUBLIC("Public reply"),
}

enum class LostFoundKind(val label: String) {
  ITEM("Item"),
  PET("Pet"),
  DOCUMENT("Document"),
}

enum class LostOrFound(val label: String) {
  LOST("Lost"),
  FOUND("Found"),
}

enum class LostFoundStatus(val label: String) {
  OPEN("Open"),
  CLAIM_PENDING("Claim Pending"),
  RETURNED("Returned"),
  ARCHIVED("Archived"),
}

enum class EventType(val label: String) {
  FESTIVAL("Festival"),
  CLEANUP_DRIVE("Clean-up Drive"),
  BOOK_EXCHANGE("Book Exchange"),
  WORKSHOP("Workshop"),
  MEETING("Meeting"),
  VOLUNTEERING("Volunteering"),
}

enum class IssueCategory(val label: String) {
  BIN("Bin"),
  STREETLIGHT("Streetlight"),
  POTHOLE("Pothole"),
  BLOCKED_ROAD("Blocked Road"),
}

enum class IssueStatus(val label: String) {
  REPORTED("Reported"),
  IN_PROGRESS("In Progress"),
  RESOLVED("Resolved"),
}

enum class ModerationStatus(val label: String) {
  PENDING("Pending"),
  APPROVED("Approved"),
  REMOVED("Removed"),
  WARNED("Warned"),
}

enum class SuggestionStatus(val label: String) {
  UNDER_REVIEW("Under Review"),
  PLANNED("Planned"),
  COMPLETED("Completed"),
}

enum class MainTab(val label: String) {
  HOME("Home"),
  HELP("Help"),
  LOST_FOUND("Lost & Found"),
  EVENTS("Events"),
  PROFILE("Profile"),
}

data class UserAccount(
  val id: String,
  val name: String,
  val blockIdentifier: String,
  val verificationMethod: VerificationMethod,
  val status: ApprovalStatus,
  val role: UserRole,
  val maskedPhone: String,
  val shareMaskedContactOnMatch: Boolean = true,
  val quietHoursEnabled: Boolean = true,
  val quietHoursWindow: String = "22:00 - 07:00",
  val notificationPrefs: Map<String, Boolean> = defaultNotificationPrefs(),
  val privacyAccepted: Boolean = false,
  val rulesQuizPassed: Boolean = false,
)

fun defaultNotificationPrefs(): Map<String, Boolean> = mapOf(
  "Water" to true,
  "Power" to true,
  "Repairs" to true,
  "Safety" to true,
  "Events" to true,
  "General" to false,
  "Buy & Sell" to false,
  "Lost & Found" to true,
)

data class Post(
  val id: String,
  val authorId: String,
  val authorName: String,
  val authorBlock: String,
  val category: PostCategory,
  val title: String,
  val body: String,
  val createdDate: String,
  val expiryDate: String,
  val isOfficial: Boolean,
  val unread: Boolean,
  val saved: Boolean,
  val quietHoursRespected: Boolean = true,
  val isRemoved: Boolean = false,
  val isSponsored: Boolean = false,
)

data class HelpMessage(
  val id: String,
  val senderName: String,
  val senderBlock: String,
  val body: String,
  val timestamp: String,
  val isPrivate: Boolean,
)

data class HelpRequest(
  val id: String,
  val type: HelpType,
  val authorId: String,
  val authorName: String,
  val authorBlock: String,
  val category: String,
  val title: String,
  val description: String,
  val status: HelpStatus,
  val suggestedNeighbour: String,
  val matchedNeighbour: String? = null,
  val thankYouRating: Int? = null,
  val chatChoice: ChatChoice = ChatChoice.PRIVATE,
  val messages: List<HelpMessage> = emptyList(),
)

data class ServiceReview(
  val id: String,
  val reviewerName: String,
  val comment: String,
  val rating: Int,
  val date: String,
)

data class ServiceProvider(
  val id: String,
  val name: String,
  val category: String,
  val rating: Double,
  val reviews: List<ServiceReview>,
  val vouchCount: Int,
  val vouchedUserIds: List<String>,
  val lastVerifiedDate: String,
  val verifiedByResidents: Boolean,
  val roughArea: String,
)

data class GroupBuyOffer(
  val id: String,
  val title: String,
  val description: String,
  val unitPrice: String,
  val joinedUserIds: List<String>,
  val minQuantity: Int,
  val pickupWindow: String,
)

data class LostFoundItem(
  val id: String,
  val kind: LostFoundKind,
  val lostOrFound: LostOrFound,
  val title: String,
  val description: String,
  val colorNote: String = "",
  val photoKey: String = "none",
  val roughArea: String,
  val alertRadiusMeters: Int,
  val alertReachCount: Int,
  val status: LostFoundStatus,
  val posterId: String,
  val posterName: String,
  val posterMaskedPhone: String,
  val checkQuestion: String,
  val expectedAnswerHint: String,
  val claimantId: String? = null,
  val claimantName: String? = null,
  val claimantAnswer: String? = null,
  val claimantMaskedPhone: String? = null,
  val mutualAgreement: Boolean = false,
  val thankYouNote: String? = null,
)

data class CommunityEvent(
  val id: String,
  val title: String,
  val type: EventType,
  val dateDisplay: String,
  val startIsoUtc: String,
  val endIsoUtc: String,
  val location: String,
  val description: String,
  val capacity: Int,
  val rsvpUserIds: List<String>,
  val waitlistUserIds: List<String>,
  val volunteerHours: Int,
)

data class PollOption(
  val id: String,
  val label: String,
  val votes: Int,
)

data class CommunityPoll(
  val id: String,
  val question: String,
  val options: List<PollOption>,
  val userVotes: Map<String, String>,
  val closesOn: String,
)

data class SwapItem(
  val id: String,
  val title: String,
  val mode: String, // "Free" or "Swap"
  val ownerName: String,
  val roughArea: String,
  val pickupWindow: String,
  val claimedByUserName: String? = null,
)

data class LibraryBook(
  val id: String,
  val title: String,
  val author: String,
  val ownerName: String,
  val roughArea: String,
  val checkedOutBy: String? = null,
  val checkoutDate: String? = null,
  val returnDueDate: String? = null,
)

data class IssueReport(
  val id: String,
  val category: IssueCategory,
  val description: String,
  val roughArea: String,
  val status: IssueStatus,
  val upvotedUserIds: List<String>,
  val reportedDate: String,
)

data class ModerationReport(
  val id: String,
  val targetType: String, // "Post", "Lost & Found Claim", "Help Request"
  val targetId: String,
  val targetSummary: String,
  val reason: String,
  val reportedBy: String,
  val createdAt: String,
  val status: ModerationStatus,
)

data class AdminLogEntry(
  val id: String,
  val adminName: String,
  val action: String,
  val timestamp: String,
)

data class SuggestionItem(
  val id: String,
  val authorName: String,
  val message: String,
  val status: SuggestionStatus,
  val date: String,
)

data class MeetingMinute(
  val id: String,
  val title: String,
  val date: String,
  val topic: String,
  val summary: String,
  val actionItems: List<String>,
)

data class MaintenanceScheduleItem(
  val id: String,
  val title: String,
  val cadence: String,
  val area: String,
  val details: String,
)

data class VolunteerLogEntry(
  val id: String,
  val userId: String,
  val userName: String,
  val eventTitle: String,
  val hours: Int,
  val date: String,
)

data class AppSnapshot(
  val users: List<UserAccount>,
  val activeUserId: String?,
  val largeTextEnabled: Boolean = false,
  val posts: List<Post>,
  val helpRequests: List<HelpRequest>,
  val serviceProviders: List<ServiceProvider>,
  val groupBuys: List<GroupBuyOffer>,
  val lostFoundItems: List<LostFoundItem>,
  val events: List<CommunityEvent>,
  val polls: List<CommunityPoll>,
  val swapItems: List<SwapItem>,
  val libraryBooks: List<LibraryBook>,
  val issueReports: List<IssueReport>,
  val moderationReports: List<ModerationReport>,
  val adminLogs: List<AdminLogEntry>,
  val suggestions: List<SuggestionItem>,
  val meetingMinutes: List<MeetingMinute>,
  val maintenanceCalendar: List<MaintenanceScheduleItem>,
  val volunteerLogs: List<VolunteerLogEntry>,
)
