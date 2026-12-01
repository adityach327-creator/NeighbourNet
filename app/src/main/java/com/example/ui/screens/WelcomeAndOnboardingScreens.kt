package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Shield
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
import com.example.model.ApprovalStatus
import com.example.model.UserAccount
import com.example.model.UserRole
import com.example.model.VerificationMethod
import com.example.ui.components.AboutDemoBanner
import com.example.ui.components.PrivacyNoticeCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberOfficialContainer
import com.example.ui.theme.OnAmberOfficialContainer

@Composable
fun WelcomeSignInScreen(
  demoUsers: List<UserAccount>,
  onSelectDemoAccount: (String) -> Unit,
  onRequestJoin: (String, String, VerificationMethod, String, Boolean) -> Unit,
  onOpenEmergency: () -> Unit,
) {
  var selectedMode by remember { mutableStateOf(0) } // 0 = Demo Switch / Sign In, 1 = Create Account / Request to Join
  var fullName by remember { mutableStateOf("") }
  var blockWing by remember { mutableStateOf("Greenview Residency, Block B · Wing 2") }
  var method by remember { mutableStateOf(VerificationMethod.INVITE) }
  var inviteOrNote by remember { mutableStateOf("") }
  var privacyChecked by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Card(
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column {
        Image(
          painter = painterResource(id = R.drawable.img_community_banner),
          contentDescription = "Greenview Residency Block B community courtyard",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
        )
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
            TextButton(
              onClick = onOpenEmergency,
              modifier = Modifier.testTag("welcome_emergency_button"),
            ) {
              Text("Emergency 100/101/102")
            }
          }
          Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = stringResource(R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      SegmentedButton(
        selected = selectedMode == 0,
        onClick = { selectedMode = 0 },
        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
        modifier = Modifier.testTag("tab_demo_signin"),
      ) {
        Text("Switch Demo Account")
      }
      SegmentedButton(
        selected = selectedMode == 1,
        onClick = { selectedMode = 1 },
        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
        modifier = Modifier.testTag("tab_request_join"),
      ) {
        Text("Request to Join")
      }
    }

    if (selectedMode == 0) {
      Text(
        text = stringResource(R.string.switch_demo_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Tap any resident profile below to explore verified resident, pending approval, or admin moderation flows.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      demoUsers.forEach { user ->
        val roleIcon = when {
          user.role == UserRole.ADMIN -> Icons.Filled.AdminPanelSettings
          user.status == ApprovalStatus.PENDING -> Icons.Filled.HourglassTop
          else -> Icons.Filled.Person
        }
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectDemoAccount(user.id) }
            .testTag("demo_account_${user.id}"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.size(46.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(roleIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(user.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
              Text(
                user.blockIdentifier,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                  text = user.role.label,
                  containerColor = MaterialTheme.colorScheme.secondaryContainer,
                  contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                StatusPill(
                  text = user.status.label,
                  containerColor = if (user.status == ApprovalStatus.APPROVED) {
                    MaterialTheme.colorScheme.primaryContainer
                  } else {
                    AmberOfficialContainer
                  },
                  contentColor = if (user.status == ApprovalStatus.APPROVED) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                  } else {
                    OnAmberOfficialContainer
                  },
                )
              }
            }
          }
        }
      }
    } else {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "Create Account & Request Verification",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Your Name") },
            placeholder = { Text("e.g., Priya Deshmukh") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("join_name_input"),
          )
          OutlinedTextField(
            value = blockWing,
            onValueChange = { blockWing = it },
            label = { Text("Block or Street Identifier (never exact flat no.)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("join_block_input"),
          )
          Text("Verification Method", style = MaterialTheme.typography.labelLarge)
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            VerificationMethod.entries.forEach { item ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { method = item }
                  .padding(vertical = 2.dp)
                  .testTag("verify_method_${item.name}"),
              ) {
                RadioButton(selected = method == item, onClick = { method = item })
                Text(item.label, style = MaterialTheme.typography.bodyMedium)
              }
            }
          }
          OutlinedTextField(
            value = inviteOrNote,
            onValueChange = { inviteOrNote = it },
            label = {
              Text(
                when (method) {
                  VerificationMethod.INVITE -> "Invite Code (try GREENB for instant demo approval)"
                  VerificationMethod.RWA_APPROVAL -> "Resident Committee Note"
                  VerificationMethod.ADDRESS_CHECK -> "One-time Address Check Reference"
                }
              )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("join_code_input"),
          )

          PrivacyNoticeCard(
            text = "Privacy Summary: NeighbourNet never shows your full home address or phone number to neighbours. Only block/street names appear, and masked contact is shared only after mutual consent."
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .clickable { privacyChecked = !privacyChecked }
              .testTag("privacy_summary_checkbox"),
          ) {
            Checkbox(checked = privacyChecked, onCheckedChange = { privacyChecked = it })
            Text(
              text = "I have read and accept the NeighbourNet privacy summary.",
              style = MaterialTheme.typography.bodySmall,
            )
          }

          Button(
            onClick = { onRequestJoin(fullName, blockWing, method, inviteOrNote, privacyChecked) },
            enabled = fullName.isNotBlank() && privacyChecked,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("submit_join_request"),
          ) {
            Text("Submit Join Request")
          }
        }
      }
    }

    AboutDemoBanner()
    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
fun WaitingApprovalScreen(
  user: UserAccount,
  onSwitchAccount: () -> Unit,
  onOpenEmergency: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Spacer(modifier = Modifier.height(12.dp))
    Surface(
      color = AmberOfficialContainer,
      shape = RoundedCornerShape(24.dp),
      modifier = Modifier.size(72.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Filled.HourglassTop,
          contentDescription = "Waiting for approval",
          tint = OnAmberOfficialContainer,
          modifier = Modifier.size(36.dp),
        )
      }
    }
    Text(
      text = stringResource(R.string.waiting_approval_title),
      style = MaterialTheme.typography.headlineMedium,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = "Hi ${user.name}, your request to join ${user.blockIdentifier} is waiting for review.",
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("How verification works", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
          text = "• Verification method: ${user.verificationMethod.label}\n" +
            "• Status: ${user.status.label}\n" +
            "• Why we verify: Only verified residents of Greenview Residency can read community posts or claim lost items.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    PrivacyNoticeCard(
      text = "Tip for demo testing: Switch to Admin 'Meera Nair' to approve ${user.name} in the Admin Panel, then switch back!"
    )

    Button(
      onClick = onSwitchAccount,
      modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pending_switch_account_button"),
    ) {
      Text("Switch Demo Account")
    }
    OutlinedButton(
      onClick = onOpenEmergency,
      modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pending_emergency_button"),
    ) {
      Text("View Emergency Numbers (100 / 101 / 102)")
    }
    AboutDemoBanner()
  }
}

@Composable
fun PrivacyAndRulesQuizScreen(
  userName: String,
  onCompleted: () -> Unit,
  onBack: () -> Unit,
) {
  var privacyAccepted by remember { mutableStateOf(false) }
  var q1Answer by remember { mutableStateOf<Int?>(null) }
  var q2Answer by remember { mutableStateOf<Int?>(null) }
  var q3Answer by remember { mutableStateOf<Int?>(null) }
  var showError by remember { mutableStateOf(false) }

  val allCorrect = privacyAccepted && q1Answer == 1 && q2Answer == 0 && q3Answer == 1

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Icon(Icons.Filled.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      Text(
        text = stringResource(R.string.rules_quiz_title),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
      )
    }
    Text(
      text = "Hi $userName! Before posting in Greenview Residency, please confirm our privacy summary and answer 3 quick community rule questions.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      shape = RoundedCornerShape(16.dp),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Text(stringResource(R.string.privacy_summary_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Text(
          "1. Share block or street names only — never exact flat numbers or personal phone numbers publicly.\n" +
            "2. Respect quiet hours (10:00 PM – 7:00 AM) for non-urgent messages.\n" +
            "3. Call 100 / 101 / 102 / 1091 first in real emergencies.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .clickable { privacyAccepted = !privacyAccepted }
            .testTag("quiz_privacy_checkbox"),
        ) {
          Checkbox(checked = privacyAccepted, onCheckedChange = { privacyAccepted = it })
          Text("I agree to protect neighbour privacy and follow community rules.", style = MaterialTheme.typography.bodySmall)
        }
      }
    }

    QuizQuestionCard(
      number = 1,
      question = "What location detail is safe to include in a Lost & Found post?",
      options = listOf(
        "My exact flat number and doorstep photo",
        "Rough block or street name (e.g., Block B Garden Path)",
      ),
      selected = q1Answer,
      onSelect = { q1Answer = it; showError = false },
    )

    QuizQuestionCard(
      number = 2,
      question = "Who can publish 'Official' pinned announcements?",
      options = listOf(
        "Only verified community admins",
        "Any resident who marks their post urgent",
      ),
      selected = q2Answer,
      onSelect = { q2Answer = it; showError = false },
    )

    QuizQuestionCard(
      number = 3,
      question = "When should you call 100, 101, 102, or 1091 instead of posting here?",
      options = listOf(
        "Never, NeighbourNet replaces emergency helplines",
        "Always in any active safety, medical, or fire emergency",
      ),
      selected = q3Answer,
      onSelect = { q3Answer = it; showError = false },
    )

    if (showError) {
      Text(
        text = "Please accept the privacy summary and pick the community-safe answer for all 3 questions.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
      )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
      OutlinedButton(
        onClick = onBack,
        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
      ) {
        Text("Back")
      }
      Button(
        onClick = {
          if (allCorrect) onCompleted() else showError = true
        },
        modifier = Modifier.weight(1.5f).heightIn(min = 48.dp).testTag("submit_rules_quiz"),
      ) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Finish & Enter")
      }
    }
    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun QuizQuestionCard(
  number: Int,
  question: String,
  options: List<String>,
  selected: Int?,
  onSelect: (Int) -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(16.dp),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Q$number. $question", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
      options.forEachIndexed { idx, label ->
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect(idx) }
            .padding(vertical = 2.dp)
            .testTag("quiz_q${number}_opt_$idx"),
        ) {
          RadioButton(selected = selected == idx, onClick = { onSelect(idx) })
          Text(label, style = MaterialTheme.typography.bodySmall)
        }
      }
    }
  }
}
