package com.example.data

import com.example.model.*

object SampleData {
  fun createInitialSnapshot(): AppSnapshot {
    val asha = UserAccount(
      id = "user_asha",
      name = "Asha Rao",
      blockIdentifier = "Greenview Residency, Block B · Wing 2",
      verificationMethod = VerificationMethod.INVITE,
      status = ApprovalStatus.APPROVED,
      role = UserRole.RESIDENT,
      maskedPhone = "+91 ••••• 4321",
      shareMaskedContactOnMatch = true,
      quietHoursEnabled = true,
      quietHoursWindow = "22:00 - 07:00",
      privacyAccepted = true,
      rulesQuizPassed = true,
    )

    val vikram = UserAccount(
      id = "user_vikram",
      name = "Vikram Shah",
      blockIdentifier = "Greenview Residency, Block B · Wing 4",
      verificationMethod = VerificationMethod.RWA_APPROVAL,
      status = ApprovalStatus.PENDING,
      role = UserRole.RESIDENT,
      maskedPhone = "+91 ••••• 7810",
      shareMaskedContactOnMatch = true,
      quietHoursEnabled = true,
      quietHoursWindow = "22:00 - 07:00",
      privacyAccepted = true,
      rulesQuizPassed = false,
    )

    val meera = UserAccount(
      id = "user_meera",
      name = "Meera Nair",
      blockIdentifier = "Greenview Residency, Block B · Wing 1",
      verificationMethod = VerificationMethod.RWA_APPROVAL,
      status = ApprovalStatus.APPROVED,
      role = UserRole.ADMIN,
      maskedPhone = "+91 ••••• 9054",
      shareMaskedContactOnMatch = true,
      quietHoursEnabled = true,
      quietHoursWindow = "22:00 - 07:00",
      privacyAccepted = true,
      rulesQuizPassed = true,
    )

    val posts = listOf(
      Post(
        id = "post_1",
        authorId = "user_meera",
        authorName = "Meera Nair",
        authorBlock = "Block B RWA",
        category = PostCategory.WATER,
        title = "Overhead Tank Cleaning · Block B",
        body = "Quarterly overhead water tank cleaning is scheduled tomorrow from 10:00 AM to 1:30 PM. Please store drinking and utility water in advance. Regular supply resumes by 2:00 PM.",
        createdDate = "24 Nov 2026",
        expiryDate = "26 Nov 2026",
        isOfficial = true,
        unread = true,
        saved = true,
        quietHoursRespected = true,
      ),
      Post(
        id = "post_2",
        authorId = "user_meera",
        authorName = "Meera Nair",
        authorBlock = "Block B RWA",
        category = PostCategory.POWER,
        title = "DG Backup Load Test · 11:00 AM",
        body = "A 15-minute generator backup load test will take place on Friday morning at 11:00 AM. Brief 30-second changeover flickers may occur in common corridors and lifts.",
        createdDate = "23 Nov 2026",
        expiryDate = "28 Nov 2026",
        isOfficial = true,
        unread = false,
        saved = false,
        quietHoursRespected = true,
      ),
      Post(
        id = "post_3",
        authorId = "user_asha",
        authorName = "Asha Rao",
        authorBlock = "Block B · Wing 2",
        category = PostCategory.SAFETY,
        title = "Wet Floor Near Basement Ramp",
        body = "There is mild rainwater seepage near the Block B north basement ramp after evening showers. Please walk and ride slowly until the housekeeping team places mats.",
        createdDate = "24 Nov 2026",
        expiryDate = "26 Nov 2026",
        isOfficial = false,
        unread = true,
        saved = false,
      ),
      Post(
        id = "post_4",
        authorId = "user_rohan",
        authorName = "Rohan Kulkarni",
        authorBlock = "Block B · Wing 3",
        category = PostCategory.EVENTS,
        title = "Morning Walk & Birdwatching Group",
        body = "A few of us meet near the neem courtyard at 6:45 AM on Saturdays for a quiet 40-minute walk. All ages welcome—just bring water and comfortable shoes.",
        createdDate = "22 Nov 2026",
        expiryDate = "30 Nov 2026",
        isOfficial = false,
        unread = true,
        saved = false,
      ),
      Post(
        id = "post_5",
        authorId = "user_ananya",
        authorName = "Ananya Iyer",
        authorBlock = "Block B · Wing 1",
        category = PostCategory.BUY_SELL,
        title = "Spare Study Lamp & Wooden Book Rack",
        body = "Giving away a warm-light desk lamp and selling a sturdy 3-shelf pine book rack (Rs. 900) as we are rearranging our study. Pick-up from Block B lobby.",
        createdDate = "21 Nov 2026",
        expiryDate = "29 Nov 2026",
        isOfficial = false,
        unread = false,
        saved = true,
      ),
      Post(
        id = "post_6",
        authorId = "user_sponsor",
        authorName = "GreenLeaf Organic Dairy",
        authorBlock = "Local Partner · 400 m away",
        category = PostCategory.GENERAL,
        title = "Morning Farm Milk Subscription Trial",
        body = "Glass-bottle A2 milk delivered before 7:00 AM to Greenview Residency collection crates. Separate from resident posts and never shown alongside safety alerts.",
        createdDate = "22 Nov 2026",
        expiryDate = "05 Dec 2026",
        isOfficial = false,
        unread = false,
        saved = false,
        isSponsored = true,
      ),
    )

    val helpRequests = listOf(
      HelpRequest(
        id = "help_1",
        type = HelpType.REQUEST,
        authorId = "user_asha",
        authorName = "Asha Rao",
        authorBlock = "Block B · Wing 2",
        category = "Repairs",
        title = "Need 10-foot stepladder for 20 minutes",
        description = "Need to replace a ceiling LED driver in our hallway. Happy to collect from Block B lobby and return cleanly the same evening.",
        status = HelpStatus.OPEN,
        suggestedNeighbour = "Rohan Kulkarni (Block B · Wing 3)",
        chatChoice = ChatChoice.PRIVATE,
        messages = listOf(
          HelpMessage(
            id = "hm_1",
            senderName = "Rohan Kulkarni",
            senderBlock = "Block B · Wing 3",
            body = "Hi Asha, I have an aluminium 8-step ladder you can borrow after 6 PM.",
            timestamp = "Today, 5:15 PM",
            isPrivate = true,
          )
        ),
      ),
      HelpRequest(
        id = "help_2",
        type = HelpType.REQUEST,
        authorId = "user_ananya",
        authorName = "Ananya Iyer",
        authorBlock = "Block B · Wing 1",
        category = "Elderly Support",
        title = "Pharmacy pick-up from Main Road Apollo",
        description = "Looking for anyone heading towards Main Road before 8 PM who could pick up a pre-paid prescription envelope for my parents.",
        status = HelpStatus.MATCHED,
        suggestedNeighbour = "Meera Nair (Block B · Wing 1)",
        matchedNeighbour = "Meera Nair (Block B · Wing 1)",
        chatChoice = ChatChoice.PRIVATE,
        messages = listOf(
          HelpMessage(
            id = "hm_2",
            senderName = "Meera Nair",
            senderBlock = "Block B · Wing 1",
            body = "I am passing Main Road at 6:45 PM. Please share the order number in private chat.",
            timestamp = "Today, 4:40 PM",
            isPrivate = true,
          )
        ),
      ),
      HelpRequest(
        id = "help_3",
        type = HelpType.OFFER,
        authorId = "user_karthik",
        authorName = "Karthik Menon",
        authorBlock = "Block B · Wing 4",
        category = "Tutoring",
        title = "Weekend Class 9–10 Maths Doubt Clearing",
        description = "Offering free 1-hour Sunday morning maths help in the community reading room for students preparing for term exams.",
        status = HelpStatus.OPEN,
        suggestedNeighbour = "Asha Rao (Block B · Wing 2)",
        chatChoice = ChatChoice.PUBLIC,
      ),
    )

    val services = listOf(
      ServiceProvider(
        id = "srv_1",
        name = "Ramesh Electricals",
        category = "Electrician",
        rating = 4.8,
        reviews = listOf(
          ServiceReview("sr_1", "Asha Rao", "Fixed MCB trip quickly and explained the wiring issue clearly.", 5, "18 Nov 2026"),
          ServiceReview("sr_2", "Rohan Kulkarni", "Punctual and fair pricing for ceiling fan capacitor change.", 5, "05 Nov 2026"),
        ),
        vouchCount = 24,
        vouchedUserIds = listOf("user_asha", "user_meera"),
        lastVerifiedDate = "18 Nov 2026",
        verifiedByResidents = true,
        roughArea = "Within 500 m · Main Gate Lane",
      ),
      ServiceProvider(
        id = "srv_2",
        name = "Suresh Plumbing Works",
        category = "Plumber",
        rating = 4.6,
        reviews = listOf(
          ServiceReview("sr_3", "Meera Nair", "Repaired kitchen sink trap without mess.", 5, "14 Nov 2026"),
        ),
        vouchCount = 19,
        vouchedUserIds = listOf("user_meera"),
        lastVerifiedDate = "14 Nov 2026",
        verifiedByResidents = true,
        roughArea = "Within 1 km · Market Road",
      ),
      ServiceProvider(
        id = "srv_3",
        name = "Kavita Sharma",
        category = "Tutor",
        rating = 4.9,
        reviews = listOf(
          ServiceReview("sr_4", "Ananya Iyer", "Patient Science and Maths coaching for Class 8.", 5, "10 Nov 2026"),
        ),
        vouchCount = 15,
        vouchedUserIds = emptyList(),
        lastVerifiedDate = "10 Nov 2026",
        verifiedByResidents = true,
        roughArea = "Greenview Residency · Block A",
      ),
      ServiceProvider(
        id = "srv_4",
        name = "Lakshmi Home Care",
        category = "Cleaner",
        rating = 4.7,
        reviews = listOf(
          ServiceReview("sr_5", "Asha Rao", "Reliable deep kitchen and balcony cleaning team.", 5, "02 Nov 2026"),
        ),
        vouchCount = 12,
        vouchedUserIds = emptyList(),
        lastVerifiedDate = "02 Nov 2026",
        verifiedByResidents = true,
        roughArea = "Within 1 km · East Street",
      ),
    )

    val groupBuys = listOf(
      GroupBuyOffer(
        id = "gb_1",
        title = "Cold-Pressed Groundnut Oil (5L Tin)",
        description = "Direct from Tumkur farmers cooperative. Saves Rs. 180 per tin when 15 families join.",
        unitPrice = "Rs. 920 / 5L",
        joinedUserIds = listOf("user_meera", "user_asha", "u3", "u4", "u5", "u6", "u7", "u8", "u9", "u10", "u11", "u12"),
        minQuantity = 15,
        pickupWindow = "Saturday 5:00 PM – 7:00 PM · Block B Gazebo",
      ),
      GroupBuyOffer(
        id = "gb_2",
        title = "RO Water Purifier Annual Filter Kit",
        description = "Bulk order of genuine sediment + carbon cartridges with optional technician visit.",
        unitPrice = "Rs. 650 / kit",
        joinedUserIds = listOf("user_meera", "u3", "u4", "u5", "u6"),
        minQuantity = 10,
        pickupWindow = "Sunday 10:00 AM – 12:00 PM · Lobby Desk",
      ),
    )

    val lostFound = listOf(
      LostFoundItem(
        id = "lf_1",
        kind = LostFoundKind.PET,
        lostOrFound = LostOrFound.LOST,
        title = "Ginger Tabby Cat 'Milo'",
        description = "Friendly indoor cat slipped out during morning milk delivery. Wearing a soft teal collar with a small brass bell.",
        colorNote = "Orange & cream striped tabby",
        photoKey = "cat",
        roughArea = "Greenview Residency · Block B Garden Path",
        alertRadiusMeters = 500,
        alertReachCount = 14,
        status = LostFoundStatus.OPEN,
        posterId = "user_ananya",
        posterName = "Ananya Iyer",
        posterMaskedPhone = "+91 ••••• 6192",
        checkQuestion = "What small symbol is engraved on the back of Milo's collar tag?",
        expectedAnswerHint = "moon",
      ),
      LostFoundItem(
        id = "lf_2",
        kind = LostFoundKind.ITEM,
        lostOrFound = LostOrFound.FOUND,
        title = "Apartment Key + Blue RFID Fob",
        description = "Found on the stone bench near the children's play area around 5:30 PM. Attached to a woven teal cloth tag.",
        colorNote = "Silver key, blue fob, teal tag",
        photoKey = "keys",
        roughArea = "Block B Play Courtyard",
        alertRadiusMeters = 500,
        alertReachCount = 14,
        status = LostFoundStatus.CLAIM_PENDING,
        posterId = "user_meera",
        posterName = "Meera Nair",
        posterMaskedPhone = "+91 ••••• 9054",
        checkQuestion = "Which two letters are written inside the cloth key tag?",
        expectedAnswerHint = "BR",
        claimantId = "user_asha",
        claimantName = "Asha Rao",
        claimantAnswer = "Initials BR in black marker",
        claimantMaskedPhone = "+91 ••••• 4321",
        mutualAgreement = false,
      ),
      LostFoundItem(
        id = "lf_3",
        kind = LostFoundKind.DOCUMENT,
        lostOrFound = LostOrFound.FOUND,
        title = "Blue Zip Document Folder",
        description = "Found near the Block B letterboxes. Contains laminated vaccination booklet (masked details kept safe with RWA desk).",
        photoKey = "none",
        roughArea = "Block B Ground Lobby",
        alertRadiusMeters = 1000,
        alertReachCount = 28,
        status = LostFoundStatus.OPEN,
        posterId = "user_meera",
        posterName = "Meera Nair",
        posterMaskedPhone = "+91 ••••• 9054",
        checkQuestion = "What clinic name is printed on the folder sticker?",
        expectedAnswerHint = "City Care",
      ),
    )

    val events = listOf(
      CommunityEvent(
        id = "evt_1",
        title = "Courtyard Clean-up & Sapling Drive",
        type = EventType.CLEANUP_DRIVE,
        dateDisplay = "Sat, 28 Nov · 7:30 AM – 9:30 AM",
        startIsoUtc = "20261128T020000Z",
        endIsoUtc = "20261128T040000Z",
        location = "Block B Neem Courtyard",
        description = "Join neighbours to tidy the garden perimeter, segregate dry leaf compost, and plant 12 native flowering saplings. Gloves and tools provided.",
        capacity = 20,
        rsvpUserIds = listOf("user_meera", "user_asha", "u3", "u4", "u5"),
        waitlistUserIds = emptyList(),
        volunteerHours = 2,
      ),
      CommunityEvent(
        id = "evt_2",
        title = "Sunday Book & Toy Exchange",
        type = EventType.BOOK_EXCHANGE,
        dateDisplay = "Sun, 29 Nov · 10:30 AM – 1:00 PM",
        startIsoUtc = "20261129T050000Z",
        endIsoUtc = "20261129T073000Z",
        location = "Community Reading Gazebo",
        description = "Bring gently read fiction, children's books, or board games to swap with neighbours. Filter coffee served in reusable cups.",
        capacity = 4,
        rsvpUserIds = listOf("user_meera", "u3", "u4", "u5"),
        waitlistUserIds = emptyList(),
        volunteerHours = 2,
      ),
      CommunityEvent(
        id = "evt_3",
        title = "Block B Quarterly Resident Meeting",
        type = EventType.MEETING,
        dateDisplay = "Wed, 02 Dec · 7:00 PM – 8:15 PM",
        startIsoUtc = "20261202T133000Z",
        endIsoUtc = "20261202T144500Z",
        location = "Multipurpose Hall · Ground Floor",
        description = "Agenda: solar corridor lighting quote, rainwater harvesting pit desilting, and waste segregation updates.",
        capacity = 40,
        rsvpUserIds = listOf("user_meera", "user_asha"),
        waitlistUserIds = emptyList(),
        volunteerHours = 1,
      ),
    )

    val polls = listOf(
      CommunityPoll(
        id = "poll_1",
        question = "Which weekend slot works best for the Monthly Terrace Stargazing & Tea evening?",
        options = listOf(
          PollOption("opt_1", "Saturday 6:30 PM – 8:00 PM", 18),
          PollOption("opt_2", "Sunday 6:00 PM – 7:30 PM", 12),
          PollOption("opt_3", "Alternate Friday evenings", 5),
        ),
        userVotes = emptyMap(),
        closesOn = "30 Nov 2026",
      ),
      CommunityPoll(
        id = "poll_2",
        question = "Where should we install the extra bicycle rack in Block B?",
        options = listOf(
          PollOption("opt_a", "Near North Basement Pillar 4", 14),
          PollOption("opt_b", "Beside Badminton Court Gate", 9),
        ),
        userVotes = mapOf("user_meera" to "opt_a"),
        closesOn = "03 Dec 2026",
      ),
    )

    val swapItems = listOf(
      SwapItem(
        id = "swap_1",
        title = "Terracotta Flower Pots (Set of 4)",
        mode = "Free",
        ownerName = "Asha Rao",
        roughArea = "Block B · Wing 2",
        pickupWindow = "Weekdays 6:00 PM – 7:30 PM",
      ),
      SwapItem(
        id = "swap_2",
        title = "Badminton Racket Pair + Shuttle Tube",
        mode = "Swap",
        ownerName = "Rohan Kulkarni",
        roughArea = "Block B · Wing 3",
        pickupWindow = "Saturday 9:00 AM – 11:00 AM",
      ),
    )

    val libraryBooks = listOf(
      LibraryBook(
        id = "book_1",
        title = "Malgudi Days",
        author = "R. K. Narayan",
        ownerName = "Meera Nair",
        roughArea = "Block B · Wing 1",
        checkedOutBy = null,
      ),
      LibraryBook(
        id = "book_2",
        title = "The Hidden Life of Trees",
        author = "Peter Wohlleben",
        ownerName = "Asha Rao",
        roughArea = "Block B · Wing 2",
        checkedOutBy = "Ananya Iyer",
        checkoutDate = "19 Nov 2026",
        returnDueDate = "03 Dec 2026",
      ),
      LibraryBook(
        id = "book_3",
        title = "Latitudes of Longing",
        author = "Shubhangi Swarup",
        ownerName = "Karthik Menon",
        roughArea = "Block B · Wing 4",
        checkedOutBy = null,
      ),
    )

    val issueReports = listOf(
      IssueReport(
        id = "iss_1",
        category = IssueCategory.STREETLIGHT,
        description = "LED pole near Block B Park Corner flickers after 9:00 PM.",
        roughArea = "Park Corner Path",
        status = IssueStatus.IN_PROGRESS,
        upvotedUserIds = listOf("user_asha", "user_meera", "u3", "u4"),
        reportedDate = "22 Nov 2026",
      ),
      IssueReport(
        id = "iss_2",
        category = IssueCategory.BIN,
        description = "Dry-waste green bin lid hinge is loose near Wing 3 chute.",
        roughArea = "Wing 3 Collection Bay",
        status = IssueStatus.REPORTED,
        upvotedUserIds = listOf("user_meera", "u5"),
        reportedDate = "24 Nov 2026",
      ),
      IssueReport(
        id = "iss_3",
        category = IssueCategory.POTHOLE,
        description = "Small paver sinkage near East Exit speed breaker repaired by maintenance.",
        roughArea = "East Exit Lane",
        status = IssueStatus.RESOLVED,
        upvotedUserIds = listOf("user_asha", "u3", "u4", "u6", "u7"),
        reportedDate = "15 Nov 2026",
      ),
    )

    val moderationReports = listOf(
      ModerationReport(
        id = "mod_1",
        targetType = "Post",
        targetId = "post_5",
        targetSummary = "Buy & Sell post checked for contact privacy compliance",
        reason = "Automated privacy reminder: verify no flat number or personal phone in body.",
        reportedBy = "Resident Flag",
        createdAt = "23 Nov 2026, 6:10 PM",
        status = ModerationStatus.PENDING,
      )
    )

    val adminLogs = listOf(
      AdminLogEntry(
        id = "log_1",
        adminName = "Meera Nair",
        action = "Published official announcement: Overhead Tank Cleaning · Block B",
        timestamp = "24 Nov 2026, 09:15 AM",
      ),
      AdminLogEntry(
        id = "log_2",
        adminName = "Meera Nair",
        action = "Verified resident join request for Asha Rao via Invite Code",
        timestamp = "20 Nov 2026, 06:40 PM",
      ),
    )

    val suggestions = listOf(
      SuggestionItem(
        id = "sug_1",
        authorName = "Asha Rao",
        message = "Add a covered e-waste drop-off box beside the Sunday newspaper bin.",
        status = SuggestionStatus.PLANNED,
        date = "18 Nov 2026",
      ),
      SuggestionItem(
        id = "sug_2",
        authorName = "Rohan Kulkarni",
        message = "Install convex safety mirrors at the basement ramp blind turn.",
        status = SuggestionStatus.COMPLETED,
        date = "04 Nov 2026",
      ),
    )

    val meetingMinutes = listOf(
      MeetingMinute(
        id = "min_1",
        title = "October Block B General Body & Water Audit",
        date = "25 Oct 2026",
        topic = "Water & Solar",
        summary = "Reviewed rainwater harvesting percolation pit maintenance and approved LED motion sensors for Block B stairwells.",
        actionItems = listOf(
          "Clean rainwater filter mesh before 15 Nov",
          "Collect vendor quotes for stairwell timer switches",
        ),
      ),
      MeetingMinute(
        id = "min_2",
        title = "September Safety & Senior Support Review",
        date = "14 Sep 2026",
        topic = "Safety & Emergency",
        summary = "Updated emergency helpline boards in all lift lobbies and confirmed quiet hours (10 PM – 7 AM) for non-urgent notices.",
        actionItems = listOf(
          "Place emergency helpline cards near Lift 1 and Lift 2",
          "Run fire extinguisher pressure check on 1st of every month",
        ),
      ),
    )

    val maintenanceCalendar = listOf(
      MaintenanceScheduleItem("cal_1", "Wet Waste Collection", "Daily · 7:45 AM – 8:30 AM", "All Wings · Doorstep Crates", "Use green compostable bin; keep lids latched."),
      MaintenanceScheduleItem("cal_2", "Dry & Recyclable Waste", "Tue, Thu, Sat · 9:00 AM", "Wing Collection Bays", "Clean & dry cardboard, glass, and plastics."),
      MaintenanceScheduleItem("cal_3", "Water Tanker Top-up (Backup)", "Wed & Sun · 11:00 AM (if needed)", "Sump Inlet · North Yard", "Scheduled only when borewell level dips below 40%."),
      MaintenanceScheduleItem("cal_4", "Lift Preventive Servicing", "1st Thursday · 10:30 AM – 12:00 PM", "Block B Passenger & Service Lifts", "One lift remains active while the other is inspected."),
      MaintenanceScheduleItem("cal_5", "Corridor & Stairwell Deep Wash", "Every Saturday · 2:00 PM – 4:00 PM", "Floors 1 to 6", "Caution cones placed on wet landings."),
    )

    val volunteerLogs = listOf(
      VolunteerLogEntry("vol_1", "user_asha", "Asha Rao", "Neem Courtyard Compost Pit Setup", 3, "12 Nov 2026"),
      VolunteerLogEntry("vol_2", "user_meera", "Meera Nair", "Senior Citizen Digital Safety Clinic", 2, "08 Nov 2026"),
    )

    return AppSnapshot(
      users = listOf(asha, vikram, meera),
      activeUserId = null,
      largeTextEnabled = false,
      posts = posts,
      helpRequests = helpRequests,
      serviceProviders = services,
      groupBuys = groupBuys,
      lostFoundItems = lostFound,
      events = events,
      polls = polls,
      swapItems = swapItems,
      libraryBooks = libraryBooks,
      issueReports = issueReports,
      moderationReports = moderationReports,
      adminLogs = adminLogs,
      suggestions = suggestions,
      meetingMinutes = meetingMinutes,
      maintenanceCalendar = maintenanceCalendar,
      volunteerLogs = volunteerLogs,
    )
  }
}
