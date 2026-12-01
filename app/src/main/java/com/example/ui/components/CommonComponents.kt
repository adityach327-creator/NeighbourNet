package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.UserAccount
import com.example.model.UserRole
import com.example.ui.theme.AmberOfficial
import com.example.ui.theme.AmberOfficialContainer
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedContainer
import com.example.ui.theme.OnAmberOfficialContainer
import com.example.ui.theme.OnEmergencyRedContainer

fun dialPhoneNumber(context: Context, number: String) {
  val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")).apply {
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  runCatching { context.startActivity(intent) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeighbourNetTopBar(
  activeUser: UserAccount?,
  onEmergencyClick: () -> Unit,
  onAdminBadgeClick: (() -> Unit)? = null,
) {
  TopAppBar(
    title = {
      Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (activeUser?.role == UserRole.ADMIN && onAdminBadgeClick != null) {
            AssistChip(
              onClick = onAdminBadgeClick,
              label = { Text("Admin", style = MaterialTheme.typography.labelSmall) },
              leadingIcon = {
                Icon(Icons.Filled.Shield, contentDescription = "Admin tools", modifier = Modifier.size(14.dp))
              },
              modifier = Modifier.height(28.dp).testTag("topbar_admin_chip"),
            )
          }
        }
        Text(
          text = stringResource(R.string.demo_community_name),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    },
    actions = {
      FilledTonalIconButton(
        onClick = onEmergencyClick,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
          containerColor = EmergencyRedContainer,
          contentColor = OnEmergencyRedContainer,
        ),
        modifier = Modifier
          .padding(end = 8.dp)
          .minimumInteractiveComponentSize()
          .testTag("header_emergency_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Emergency,
          contentDescription = "Emergency numbers",
        )
      }
    },
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = MaterialTheme.colorScheme.background,
      titleContentColor = MaterialTheme.colorScheme.onBackground,
    ),
  )
}

@Composable
fun StatusPill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  icon: ImageVector? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = containerColor,
    contentColor = contentColor,
    shape = RoundedCornerShape(999.dp),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (icon != null) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(13.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
fun OfficialBadge() {
  StatusPill(
    text = stringResource(R.string.badge_official),
    containerColor = AmberOfficialContainer,
    contentColor = OnAmberOfficialContainer,
    icon = Icons.Filled.VerifiedUser,
  )
}

@Composable
fun CommunityPostBadge() {
  StatusPill(
    text = stringResource(R.string.badge_community_post),
    containerColor = MaterialTheme.colorScheme.secondaryContainer,
    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
  )
}

@Composable
fun PrivacyNoticeCard(text: String = stringResource(R.string.privacy_contact_notice)) {
  Surface(
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Lock,
        contentDescription = "Privacy notice",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp).padding(top = 2.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
fun AboutDemoBanner(modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(14.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Info,
        contentDescription = "About this demo",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp).padding(top = 2.dp),
      )
      Text(
        text = stringResource(R.string.demo_disclaimer),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = RoundedCornerShape(18.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(24.dp).fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      }
      Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
      Text(
        subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun EmergencyHelplinesCard(
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val helplines = listOf(
    Triple(stringResource(R.string.emergency_police), "100", "Police"),
    Triple(stringResource(R.string.emergency_fire), "101", "Fire"),
    Triple(stringResource(R.string.emergency_ambulance), "102", "Ambulance"),
    Triple(stringResource(R.string.emergency_women), "1091", "Women"),
  )

  Card(
    colors = CardDefaults.cardColors(containerColor = EmergencyRedContainer.copy(alpha = 0.6f)),
    border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.35f)),
    shape = RoundedCornerShape(18.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Emergency,
          contentDescription = "Emergency",
          tint = EmergencyRed,
        )
        Text(
          text = stringResource(R.string.emergency_title),
          style = MaterialTheme.typography.titleMedium,
          color = OnEmergencyRedContainer,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        text = stringResource(R.string.emergency_note),
        style = MaterialTheme.typography.bodySmall,
        color = OnEmergencyRedContainer,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        helplines.forEach { (label, number, shortLabel) ->
          OutlinedButton(
            onClick = { dialPhoneNumber(context, number) },
            border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.4f)),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = MaterialTheme.colorScheme.surface,
              contentColor = EmergencyRed,
            ),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("emergency_dial_$number"),
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(Icons.Filled.Call, contentDescription = "Call $label", modifier = Modifier.size(13.dp))
                Text(number, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
              }
              Text(
                text = if (compact) shortLabel else label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun EmergencySheetDialog(onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.emergency_title), fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EmergencyHelplinesCard(compact = false)
        Text(
          text = "Tap any number to open your phone dialler immediately. Greenview Residency Block B security desk intercom is for non-emergency building support only.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        modifier = Modifier.testTag("close_emergency_dialog"),
      ) {
        Text(stringResource(R.string.action_close))
      }
    },
  )
}
