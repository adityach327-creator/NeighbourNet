package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ApprovalStatus
import com.example.model.MainTab
import com.example.model.UserRole
import com.example.ui.NeighbourNetViewModel
import com.example.ui.SubScreen
import com.example.ui.components.EmergencySheetDialog
import com.example.ui.components.NeighbourNetTopBar
import com.example.ui.screens.*
import com.example.ui.theme.NeighbourNetTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      NeighbourNetApp()
    }
  }
}

private data class NavDestination(
  val tab: MainTab,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

@Composable
fun NeighbourNetApp(viewModel: NeighbourNetViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.consumeSnackbar()
    }
  }

  val activeUser = uiState.activeUser
  val navItems = remember {
    listOf(
      NavDestination(MainTab.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
      NavDestination(MainTab.HELP, "Help", Icons.Filled.Handshake, Icons.Outlined.Handshake),
      NavDestination(MainTab.LOST_FOUND, "Lost & Found", Icons.Filled.ManageSearch, Icons.Outlined.ManageSearch),
      NavDestination(MainTab.EVENTS, "Events", Icons.Filled.Event, Icons.Outlined.Event),
      NavDestination(MainTab.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
    )
  }

  if (uiState.subScreen != SubScreen.None) {
    BackHandler { viewModel.closeSubScreen() }
  } else if (activeUser != null && activeUser.status == ApprovalStatus.APPROVED && uiState.currentTab != MainTab.HOME) {
    BackHandler { viewModel.selectTab(MainTab.HOME) }
  }

  NeighbourNetTheme(largeText = uiState.snapshot.largeTextEnabled) {
    Surface(
      color = MaterialTheme.colorScheme.background,
      modifier = Modifier.fillMaxSize(),
    ) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        when {
          activeUser == null -> {
            Scaffold(
              snackbarHost = { SnackbarHost(snackbarHostState) },
              contentWindowInsets = WindowInsets.safeDrawing,
            ) { innerPadding ->
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(innerPadding),
                contentAlignment = Alignment.TopCenter,
              ) {
                Box(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp)) {
                  WelcomeSignInScreen(
                    demoUsers = uiState.snapshot.users,
                    onSelectDemoAccount = viewModel::switchDemoAccount,
                    onRequestJoin = viewModel::requestToJoin,
                    onOpenEmergency = { viewModel.setEmergencySheetVisible(true) },
                  )
                }
              }
            }
          }

          activeUser.status != ApprovalStatus.APPROVED -> {
            Scaffold(
              snackbarHost = { SnackbarHost(snackbarHostState) },
              topBar = {
                NeighbourNetTopBar(
                  activeUser = activeUser,
                  onEmergencyClick = { viewModel.setEmergencySheetVisible(true) },
                )
              },
              contentWindowInsets = WindowInsets.safeDrawing,
            ) { innerPadding ->
              Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.TopCenter,
              ) {
                Box(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp)) {
                  WaitingApprovalScreen(
                    user = activeUser,
                    onSwitchAccount = viewModel::signOutToWelcome,
                    onOpenEmergency = { viewModel.setEmergencySheetVisible(true) },
                  )
                }
              }
            }
          }

          uiState.subScreen == SubScreen.PrivacyAndRulesQuiz -> {
            Scaffold(
              snackbarHost = { SnackbarHost(snackbarHostState) },
              topBar = {
                NeighbourNetTopBar(
                  activeUser = activeUser,
                  onEmergencyClick = { viewModel.setEmergencySheetVisible(true) },
                )
              },
              contentWindowInsets = WindowInsets.safeDrawing,
            ) { innerPadding ->
              Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.TopCenter,
              ) {
                Box(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp)) {
                  PrivacyAndRulesQuizScreen(
                    userName = activeUser.name,
                    onCompleted = viewModel::completePrivacyAndQuiz,
                    onBack = viewModel::closeSubScreen,
                  )
                }
              }
            }
          }

          else -> {
            val showBottomBar = !isWideScreen && uiState.subScreen == SubScreen.None

            Row(modifier = Modifier.fillMaxSize()) {
              if (isWideScreen && uiState.subScreen == SubScreen.None) {
                NavigationRail(
                  modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                  Spacer(modifier = Modifier.height(12.dp))
                  navItems.forEach { dest ->
                    val selected = uiState.currentTab == dest.tab
                    NavigationRailItem(
                      selected = selected,
                      onClick = { viewModel.selectTab(dest.tab) },
                      icon = {
                        Icon(
                          if (selected) dest.selectedIcon else dest.unselectedIcon,
                          contentDescription = dest.label,
                        )
                      },
                      label = { Text(dest.label) },
                      modifier = Modifier.testTag("nav_${dest.tab.name}"),
                    )
                  }
                }
              }

              Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                  NeighbourNetTopBar(
                    activeUser = activeUser,
                    onEmergencyClick = { viewModel.setEmergencySheetVisible(true) },
                    onAdminBadgeClick = if (activeUser.role == UserRole.ADMIN) {
                      { viewModel.openSubScreen(SubScreen.AdminPanel) }
                    } else null,
                  )
                },
                bottomBar = {
                  if (showBottomBar) {
                    NavigationBar(
                      windowInsets = WindowInsets.navigationBars,
                    ) {
                      navItems.forEach { dest ->
                        val selected = uiState.currentTab == dest.tab
                        NavigationBarItem(
                          selected = selected,
                          onClick = { viewModel.selectTab(dest.tab) },
                          icon = {
                            Icon(
                              if (selected) dest.selectedIcon else dest.unselectedIcon,
                              contentDescription = dest.label,
                            )
                          },
                          label = {
                            Text(
                              text = dest.label,
                              maxLines = 1,
                              style = MaterialTheme.typography.labelSmall,
                            )
                          },
                          modifier = Modifier.testTag("nav_${dest.tab.name}"),
                        )
                      }
                    }
                  }
                },
                contentWindowInsets = WindowInsets.safeDrawing,
              ) { innerPadding ->
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                  contentAlignment = Alignment.TopCenter,
                ) {
                  Box(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
                    when (uiState.subScreen) {
                      SubScreen.AdminPanel -> {
                        AdminDashboardScreen(
                          activeUser = activeUser,
                          moderationReports = uiState.snapshot.moderationReports,
                          pendingUsers = uiState.snapshot.users.filter { it.status == ApprovalStatus.PENDING },
                          adminLogs = uiState.snapshot.adminLogs,
                          onModerateReport = viewModel::moderateReport,
                          onPublishOfficial = { cat, title, body, quietHours ->
                            viewModel.createPost(cat, title, body, 7, publishAsOfficial = true, respectQuietHours = quietHours)
                          },
                          onDecideJoinRequest = viewModel::decideJoinRequest,
                          onBack = viewModel::closeSubScreen,
                        )
                      }

                      SubScreen.WasteCalendar -> {
                        WasteCalendarSubScreen(
                          items = uiState.snapshot.maintenanceCalendar,
                          onBack = viewModel::closeSubScreen,
                        )
                      }

                      SubScreen.SuggestionBox -> {
                        SuggestionBoxSubScreen(
                          suggestions = uiState.snapshot.suggestions,
                          onSubmitSuggestion = viewModel::submitSuggestion,
                          onBack = viewModel::closeSubScreen,
                        )
                      }

                      SubScreen.MeetingMinutes -> {
                        MeetingMinutesSubScreen(
                          minutes = uiState.snapshot.meetingMinutes,
                          onBack = viewModel::closeSubScreen,
                        )
                      }

                      SubScreen.PrivacyPolicyAndDemo -> {
                        PrivacyPolicySubScreen(onBack = viewModel::closeSubScreen)
                      }

                      SubScreen.PrivacyAndRulesQuiz,
                      SubScreen.None -> {
                        when (uiState.currentTab) {
                          MainTab.HOME -> {
                            HomeFeedScreen(
                              activeUser = activeUser,
                              posts = uiState.snapshot.posts,
                              onToggleSave = viewModel::toggleSavePost,
                              onMarkRead = viewModel::markPostRead,
                              onMarkAllRead = viewModel::markAllPostsRead,
                              onCreatePost = viewModel::createPost,
                              onReportPost = { post, reason ->
                                viewModel.reportContent("Post", post.id, post.title, reason)
                              },
                            )
                          }

                          MainTab.HELP -> {
                            HelpAndServicesScreen(
                              activeUser = activeUser,
                              helpRequests = uiState.snapshot.helpRequests,
                              services = uiState.snapshot.serviceProviders,
                              groupBuys = uiState.snapshot.groupBuys,
                              onCreateHelp = viewModel::createHelpRequest,
                              onMatchHelp = viewModel::matchHelpRequest,
                              onResolveHelp = viewModel::resolveHelpRequest,
                              onAddHelpMessage = viewModel::addHelpMessage,
                              onToggleVouchService = viewModel::toggleVouchService,
                              onToggleGroupBuy = viewModel::toggleGroupBuy,
                            )
                          }

                          MainTab.LOST_FOUND -> {
                            LostAndFoundScreen(
                              activeUser = activeUser,
                              itemsList = uiState.snapshot.lostFoundItems,
                              onCreateItem = viewModel::createLostFound,
                              onSubmitClaim = viewModel::submitLostFoundClaim,
                              onAcceptMutual = viewModel::acceptMutualClaim,
                              onMarkReturned = viewModel::markLostFoundReturned,
                              onArchive = viewModel::archiveLostFound,
                              onReportFake = { item, reason ->
                                viewModel.reportContent("Lost & Found Claim", item.id, item.title, reason)
                              },
                            )
                          }

                          MainTab.EVENTS -> {
                            EventsAndCommunityScreen(
                              activeUser = activeUser,
                              events = uiState.snapshot.events,
                              polls = uiState.snapshot.polls,
                              swapItems = uiState.snapshot.swapItems,
                              libraryBooks = uiState.snapshot.libraryBooks,
                              issueReports = uiState.snapshot.issueReports,
                              volunteerLogs = uiState.snapshot.volunteerLogs,
                              onCreateEvent = viewModel::createEvent,
                              onToggleRsvp = viewModel::toggleRsvpOrWaitlist,
                              onAddToCalendar = viewModel::exportEventIcs,
                              onLogVolunteerHours = viewModel::logVolunteerHours,
                              onVotePoll = viewModel::voteInPoll,
                              onToggleClaimSwap = viewModel::toggleClaimSwapItem,
                              onAddSwapItem = viewModel::addSwapItem,
                              onToggleBorrowBook = viewModel::toggleBorrowBook,
                              onAddBook = viewModel::addLibraryBook,
                              onCreateIssue = viewModel::createIssueReport,
                              onUpvoteIssue = viewModel::toggleUpvoteIssue,
                            )
                          }

                          MainTab.PROFILE -> {
                            ProfileSettingsScreen(
                              activeUser = activeUser,
                              largeTextEnabled = uiState.snapshot.largeTextEnabled,
                              onToggleLargeText = viewModel::setLargeText,
                              onToggleQuietHours = viewModel::toggleQuietHours,
                              onToggleMaskedContact = viewModel::toggleShareMaskedContact,
                              onToggleCategoryNotif = viewModel::toggleCategoryNotification,
                              onOpenEmergency = { viewModel.setEmergencySheetVisible(true) },
                              onOpenSubScreen = viewModel::openSubScreen,
                              onSwitchAccount = viewModel::signOutToWelcome,
                              onReportProblem = { reason ->
                                viewModel.reportContent("App / Support", activeUser.id, "Problem report from ${activeUser.name}", reason)
                              },
                              onBuildExportJson = viewModel::buildCurrentUserExportJson,
                              onShareExportJson = viewModel::shareCurrentUserDataJson,
                              onDeleteAccount = viewModel::deleteCurrentAccount,
                              onResetDemo = viewModel::resetAllDemoData,
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        if (uiState.showEmergencySheet) {
          EmergencySheetDialog(onDismiss = { viewModel.setEmergencySheetVisible(false) })
        }
      }
    }
  }
}
