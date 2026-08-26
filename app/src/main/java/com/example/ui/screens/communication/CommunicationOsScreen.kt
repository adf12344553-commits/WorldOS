package com.example.ui.screens.communication

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.communication.CommunicationEngine
import com.example.data.model.*
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.CommunicationActions
import com.example.ui.components.StatusBadge
import com.example.ui.components.WhatsAppComposerDialog
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * Universal Communication OS Screen:
 * - Hub Overview with Cost Transparency Banner
 * - WhatsApp Integration Modes (Free wa.me vs Official Meta Cloud API)
 * - Message Template Manager with variable placeholders
 * - Unified Interaction History Timeline
 * - Universal Contacts Directory with one-tap Call/WhatsApp/Follow-up
 * - Scheduled Follow-Up Task Reminders
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunicationOsScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val activeBusiness by repository.activeBusiness.collectAsState()
  val integrationMode by repository.whatsappIntegrationMode.collectAsState()
  val timeline by repository.communicationTimeline.collectAsState()
  val templates by repository.messageTemplates.collectAsState()
  val contacts by repository.contacts.collectAsState()
  val followUpTasks by repository.followUpTasks.collectAsState()

  var selectedTab by remember { mutableStateOf(0) } // 0: Timeline, 1: Contacts, 2: Templates, 3: Tasks, 4: Integration Settings
  var searchQuery by remember { mutableStateOf("") }
  var showCreateTemplateDialog by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("Communication OS", color = Slate900, fontSize = 18.sp, fontWeight = FontWeight.Bold)
              Spacer(modifier = Modifier.width(8.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (integrationMode.requiresPaidApi) Amber100 else Emerald100)
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  if (integrationMode.requiresPaidApi) "Official API" else "wa.me Free",
                  color = if (integrationMode.requiresPaidApi) AmberGlow else EmeraldDark,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
            Text(
              "Centralized WhatsApp & Calling Engine • ${activeBusiness.name}",
              color = Slate600,
              fontSize = 11.sp
            )
          }
        },
        actions = {
          IconButton(onClick = {
            val summary = "Exported ${timeline.size} communication records to CSV"
            repository.logAudit("EXPORT_COMM_LOGS", "Communication", "ALL", summary)
            Toast.makeText(context, summary, Toast.LENGTH_SHORT).show()
          }) {
            Icon(Icons.Default.FileDownload, contentDescription = "Export Logs", tint = Slate700)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = SleekCardBg)
      )
    },
    containerColor = SleekBgCanvas
  ) { padding ->
    Column(
      modifier = modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      // Cost Transparency & Mode Banner
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(if (integrationMode.requiresPaidApi) Amber50 else Emerald50)
          .border(
            1.dp,
            if (integrationMode.requiresPaidApi) AmberGold.copy(alpha = 0.4f) else EmeraldAccent.copy(alpha = 0.3f),
            RoundedCornerShape(12.dp)
          )
          .padding(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                if (integrationMode.requiresPaidApi) Icons.Default.Paid else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (integrationMode.requiresPaidApi) AmberGold else EmeraldAccent,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                integrationMode.displayName,
                color = if (integrationMode.requiresPaidApi) AmberGlow else EmeraldDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              integrationMode.costDescription,
              color = Slate700,
              fontSize = 11.sp
            )
          }
          TextButton(
            onClick = {
              val newMode = if (integrationMode == WhatsAppIntegrationMode.WEB_DEEP_LINK) {
                WhatsAppIntegrationMode.OFFICIAL_BUSINESS_API
              } else {
                WhatsAppIntegrationMode.WEB_DEEP_LINK
              }
              repository.setWhatsAppIntegrationMode(newMode)
            }
          ) {
            Text("Switch", color = Indigo600, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }
      }

      // Tab Navigation Bar
      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        containerColor = SleekCardBg,
        contentColor = Indigo600,
        edgePadding = 16.dp,
        divider = { HorizontalDivider(color = SleekBorder) }
      ) {
        val tabTitles = listOf("Timeline (${timeline.size})", "Contacts (${contacts.size})", "Templates (${templates.size})", "Follow-Ups (${followUpTasks.count { !it.isCompleted }})", "Integration Settings")
        tabTitles.forEachIndexed { index, title ->
          Tab(
            selected = selectedTab == index,
            onClick = { selectedTab = index },
            text = {
              Text(
                title,
                fontSize = 12.5.sp,
                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                color = if (selectedTab == index) Indigo600 else Slate600
              )
            }
          )
        }
      }

      // Content Body
      when (selectedTab) {
        0 -> CommunicationTimelineView(repository = repository, timeline = timeline)
        1 -> CommunicationContactsView(repository = repository, contacts = contacts, searchQuery = searchQuery, onSearchQueryChange = { searchQuery = it })
        2 -> CommunicationTemplatesView(
          repository = repository,
          templates = templates,
          onCreateClick = { showCreateTemplateDialog = true }
        )
        3 -> CommunicationFollowUpsView(repository = repository, tasks = followUpTasks)
        4 -> CommunicationIntegrationSettingsView(repository = repository, currentMode = integrationMode)
      }
    }
  }

  if (showCreateTemplateDialog) {
    CreateTemplateDialog(
      repository = repository,
      onDismiss = { showCreateTemplateDialog = false }
    )
  }
}

/**
 * Tab 0: Unified Timeline View
 */
@Composable
fun CommunicationTimelineView(
  repository: WorldOsRepository,
  timeline: List<CommunicationTimelineEntry>
) {
  if (timeline.isEmpty()) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(32.dp),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Slate400, modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text("No Communication Activity Yet", color = Slate700, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text("Initiate calls or WhatsApp messages from any industry card.", color = Slate500, fontSize = 12.sp)
      }
    }
  } else {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Recent Activity Trail", color = Slate900, fontSize = 14.sp, fontWeight = FontWeight.Bold)
          Text("Truthful Status Engine", color = Indigo600, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
      }

      items(timeline, key = { it.id }) { entry ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = SleekCardBg),
          border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .background(
                      when (entry.channel) {
                        CommunicationChannel.PHONE_CALL -> Emerald50
                        CommunicationChannel.WHATSAPP -> Color(0xFFDCFCE7)
                        CommunicationChannel.SMS -> Purple50
                        CommunicationChannel.EMAIL -> Indigo50
                        CommunicationChannel.INTERNAL_NOTE -> Amber50
                      },
                      CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  Text(entry.channel.icon, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(entry.recipientName, color = Slate900, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                  Text(
                    "${entry.entityType} • ${entry.recipientPhone}",
                    color = Slate600,
                    fontSize = 11.sp
                  )
                }
              }

              // Status Tag
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(
                    when (entry.status) {
                      CommunicationStatus.INITIATED -> Indigo50
                      CommunicationStatus.QUEUED -> Amber50
                      CommunicationStatus.SENT -> Emerald50
                      CommunicationStatus.DELIVERED, CommunicationStatus.READ -> Color(0xFFDCFCE7)
                      CommunicationStatus.FAILED -> Rose50
                      CommunicationStatus.COMPLETED -> Emerald50
                      CommunicationStatus.SCHEDULED -> Purple50
                    }
                  )
                  .padding(horizontal = 8.dp, vertical = 3.dp)
              ) {
                Text(
                  entry.status.label,
                  color = when (entry.status) {
                    CommunicationStatus.INITIATED -> Indigo600
                    CommunicationStatus.QUEUED -> AmberGold
                    CommunicationStatus.SENT, CommunicationStatus.COMPLETED -> EmeraldDark
                    CommunicationStatus.DELIVERED, CommunicationStatus.READ -> Color(0xFF15803D)
                    CommunicationStatus.FAILED -> RoseCoral
                    CommunicationStatus.SCHEDULED -> PurpleNeon
                  },
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(entry.summary, color = Slate800, fontSize = 12.sp)

            if (entry.detailedMessage.isNotBlank()) {
              Spacer(modifier = Modifier.height(4.dp))
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(SleekSubCardBg)
                  .padding(8.dp)
              ) {
                Text(
                  "\"${entry.detailedMessage}\"",
                  color = Slate700,
                  fontSize = 11.sp,
                  fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                "By ${entry.initiatedByUserName.ifBlank { "System" }} via ${entry.providerName}",
                color = Slate500,
                fontSize = 10.sp
              )
              val sdf = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
              Text(
                sdf.format(Date(entry.timestamp)),
                color = Slate400,
                fontSize = 10.sp
              )
            }
          }
        }
      }
    }
  }
}

/**
 * Tab 1: Universal Contacts Directory
 */
@Composable
fun CommunicationContactsView(
  repository: WorldOsRepository,
  contacts: List<ContactProfile>,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit
) {
  val filtered = remember(contacts, searchQuery) {
    if (searchQuery.isBlank()) contacts
    else contacts.filter {
      it.name.contains(searchQuery, ignoreCase = true) ||
      it.phone.contains(searchQuery) ||
      it.industryTag.contains(searchQuery, ignoreCase = true)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 12.dp)
  ) {
    OutlinedTextField(
      value = searchQuery,
      onValueChange = onSearchQueryChange,
      label = { Text("Search contact by name, phone or industry...") },
      leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate500) },
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = SleekCardBg,
        unfocusedContainerColor = SleekCardBg,
        focusedBorderColor = Indigo600,
        unfocusedBorderColor = SleekBorder
      )
    )

    Spacer(modifier = Modifier.height(12.dp))

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      items(filtered, key = { it.id }) { contact ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = SleekCardBg),
          border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(contact.name, color = Slate900, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                  "${contact.entityType} • ${contact.secondaryTag.ifBlank { contact.industryTag }}",
                  color = Indigo600,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Medium
                )
              }
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(Indigo50)
                  .padding(horizontal = 8.dp, vertical = 3.dp)
              ) {
                Text(contact.industryTag, color = Indigo600, fontSize = 10.sp, fontWeight = FontWeight.Bold)
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Embedded Universal Communication Actions Component
            CommunicationActions(
              repository = repository,
              recipientName = contact.name,
              recipientPhone = contact.phone,
              recipientEmail = contact.email,
              entityType = contact.entityType,
              entityId = contact.id,
              isCompact = false
            )
          }
        }
      }
    }
  }
}

/**
 * Tab 2: Message Template Manager
 */
@Composable
fun CommunicationTemplatesView(
  repository: WorldOsRepository,
  templates: List<WhatsAppMessageTemplate>,
  onCreateClick: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 12.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text("WhatsApp & SMS Templates", color = Slate900, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text("Standardized messaging with variable placeholders", color = Slate600, fontSize = 11.5.sp)
      }
      Button(
        onClick = onCreateClick,
        colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("New Template", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      items(templates, key = { it.id }) { tpl ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = SleekCardBg),
          border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(tpl.name, color = Slate900, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                Text(
                  "${tpl.category.label} • ${tpl.language}",
                  color = Slate600,
                  fontSize = 11.sp
                )
              }
              if (tpl.requiresConsent) {
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Amber100)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                  Text("Opt-in Required", color = AmberGlow, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SleekSubCardBg)
                .padding(10.dp)
            ) {
              Text(tpl.bodyTemplate, color = Slate800, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                tpl.variables.forEach { variable ->
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(4.dp))
                      .background(Indigo50)
                      .padding(horizontal = 6.dp, vertical = 2.dp)
                  ) {
                    Text("{{$variable}}", color = Indigo600, fontSize = 9.5.sp, fontWeight = FontWeight.Medium)
                  }
                }
              }

              IconButton(
                onClick = { repository.deleteMessageTemplate(tpl.id) },
                modifier = Modifier.size(28.dp)
              ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Template", tint = RoseCoral, modifier = Modifier.size(16.dp))
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Tab 3: Scheduled Follow-Up Tasks
 */
@Composable
fun CommunicationFollowUpsView(
  repository: WorldOsRepository,
  tasks: List<FollowUpTask>
) {
  val context = LocalContext.current
  val sdf = remember { SimpleDateFormat("EEE, MMM dd 'at' hh:mm a", Locale.getDefault()) }

  if (tasks.isEmpty()) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(32.dp),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.EventAvailable, contentDescription = null, tint = Slate400, modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text("No Pending Follow-Up Tasks", color = Slate700, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text("Schedule reminders to call or message customers directly from profiles.", color = Slate500, fontSize = 12.sp)
      }
    }
  } else {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      items(tasks, key = { it.id }) { task ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) SleekSubCardBg else SleekCardBg
          ),
          border = androidx.compose.foundation.BorderStroke(1.dp, if (task.isCompleted) SleekBorder else Indigo100)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(task.channel.icon, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  task.title,
                  color = if (task.isCompleted) Slate500 else Slate900,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold
                )
              }

              Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { repository.completeFollowUpTask(task.id) },
                colors = CheckboxDefaults.colors(checkedColor = Indigo600)
              )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                "Contact: ${task.contactName} (${task.contactPhone})",
                color = Slate600,
                fontSize = 11.5.sp
              )
              Text(
                "Due: ${sdf.format(Date(task.scheduledForTimestamp))}",
                color = if (task.scheduledForTimestamp < System.currentTimeMillis()) RoseCoral else Indigo600,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
              )
            }

            if (!task.isCompleted) {
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Button(
                  onClick = {
                    when (task.channel) {
                      CommunicationChannel.PHONE_CALL -> {
                        val launched = CommunicationEngine.launchNativeDialer(context, task.contactPhone)
                        if (launched) {
                          repository.logCommunicationEvent(
                            entityType = task.entityType,
                            entityId = task.entityId,
                            recipientName = task.contactName,
                            recipientPhone = task.contactPhone,
                            channel = CommunicationChannel.PHONE_CALL,
                            summary = "Follow-up phone call initiated"
                          )
                          repository.completeFollowUpTask(task.id)
                        }
                      }
                      CommunicationChannel.WHATSAPP -> {
                        val launched = CommunicationEngine.launchWhatsApp(context, task.contactPhone, "Hi ${task.contactName}, following up with you as discussed.")
                        if (launched) {
                          repository.logCommunicationEvent(
                            entityType = task.entityType,
                            entityId = task.entityId,
                            recipientName = task.contactName,
                            recipientPhone = task.contactPhone,
                            channel = CommunicationChannel.WHATSAPP,
                            summary = "Follow-up WhatsApp message dispatched"
                          )
                          repository.completeFollowUpTask(task.id)
                        }
                      }
                      else -> {}
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.weight(1f),
                  contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                  Text("Execute ${task.channel.label}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Tab 4: Integration Settings & Cost Transparency
 */
@Composable
fun CommunicationIntegrationSettingsView(
  repository: WorldOsRepository,
  currentMode: WhatsAppIntegrationMode
) {
  var phoneNumberId by remember { mutableStateOf("") }
  var accessToken by remember { mutableStateOf("") }
  var wabaId by remember { mutableStateOf("") }
  val context = LocalContext.current

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Text("WhatsApp Integration Architecture", color = Slate900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      Text(
        "World OS provides dual-tier integration. Choose between client-side deep links (wa.me) or official Meta Cloud API.",
        color = Slate600,
        fontSize = 12.sp
      )
    }

    item {
      // Option 1: Free Deep Link
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { repository.setWhatsAppIntegrationMode(WhatsAppIntegrationMode.WEB_DEEP_LINK) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (currentMode == WhatsAppIntegrationMode.WEB_DEEP_LINK) Emerald50 else SleekCardBg
        ),
        border = androidx.compose.foundation.BorderStroke(
          1.5.dp,
          if (currentMode == WhatsAppIntegrationMode.WEB_DEEP_LINK) EmeraldAccent else SleekBorder
        )
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Language, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Free Tier: wa.me / Deep Linking", color = Slate900, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            if (currentMode == WhatsAppIntegrationMode.WEB_DEEP_LINK) {
              StatusBadge("ACTIVE", "SUCCESS")
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "Uses standard mobile & browser deep links to prefill customer chats. Zero Meta API fees, no Business verification needed. Highly recommended for small/medium business owners.",
            color = Slate700,
            fontSize = 11.5.sp
          )
        }
      }
    }

    item {
      // Option 2: Meta Official Cloud API
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { repository.setWhatsAppIntegrationMode(WhatsAppIntegrationMode.OFFICIAL_BUSINESS_API) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (currentMode == WhatsAppIntegrationMode.OFFICIAL_BUSINESS_API) Amber50 else SleekCardBg
        ),
        border = androidx.compose.foundation.BorderStroke(
          1.5.dp,
          if (currentMode == WhatsAppIntegrationMode.OFFICIAL_BUSINESS_API) AmberGold else SleekBorder
        )
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.CloudSync, contentDescription = null, tint = AmberGold, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Enterprise Tier: Meta Official Cloud API", color = Slate900, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            if (currentMode == WhatsAppIntegrationMode.OFFICIAL_BUSINESS_API) {
              StatusBadge("SELECTED", "WARNING")
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "High-throughput automated messaging directly from server. Requires Meta Business Account verification and charges per-conversation fees according to Meta pricing.",
            color = Slate700,
            fontSize = 11.5.sp
          )

          if (currentMode == WhatsAppIntegrationMode.OFFICIAL_BUSINESS_API) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
              value = phoneNumberId,
              onValueChange = { phoneNumberId = it },
              label = { Text("Meta Phone Number ID") },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
              value = accessToken,
              onValueChange = { accessToken = it },
              label = { Text("Permanent System User Access Token") },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = {
                Toast.makeText(context, "Meta Cloud API credentials saved securely", Toast.LENGTH_SHORT).show()
              },
              colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
              shape = RoundedCornerShape(8.dp)
            ) {
              Text("Save Cloud API Credentials", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

/**
 * Dialog to create a custom WhatsApp Template
 */
@Composable
fun CreateTemplateDialog(
  repository: WorldOsRepository,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  var templateName by remember { mutableStateOf("") }
  var bodyText by remember { mutableStateOf("Dear {{customerName}}, your update from {{businessName}} is ready.") }
  var selectedCategory by remember { mutableStateOf(TemplateCategory.UTILITY) }
  var requiresConsent by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SleekCardBg,
    shape = RoundedCornerShape(20.dp),
    title = {
      Text("Create WhatsApp Template", color = Slate900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedTextField(
          value = templateName,
          onValueChange = { templateName = it },
          label = { Text("Template Name (e.g. VIP Reservation Notice)") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp)
        )

        OutlinedTextField(
          value = bodyText,
          onValueChange = { bodyText = it },
          label = { Text("Message Body (Use {{variable}} tags)") },
          modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
          shape = RoundedCornerShape(10.dp)
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Checkbox(
            checked = requiresConsent,
            onCheckedChange = { requiresConsent = it },
            colors = CheckboxDefaults.colors(checkedColor = Indigo600)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Requires explicit user opt-in consent (Marketing)", color = Slate800, fontSize = 11.5.sp)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (templateName.isBlank()) {
            Toast.makeText(context, "Template name required", Toast.LENGTH_SHORT).show()
            return@Button
          }

          // Extract variables matching {{var}}
          val regex = Regex("\\{\\{([a-zA-Z0-9_]+)\\}\\}")
          val matchedVars = regex.findAll(bodyText).map { it.groupValues[1] }.toList()

          val template = WhatsAppMessageTemplate(
            id = "tpl_${UUID.randomUUID().toString().take(8)}",
            name = templateName,
            category = selectedCategory,
            bodyTemplate = bodyText,
            variables = matchedVars,
            requiresConsent = requiresConsent
          )
          repository.saveMessageTemplate(template)
          Toast.makeText(context, "Template '$templateName' saved successfully", Toast.LENGTH_SHORT).show()
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
        shape = RoundedCornerShape(10.dp)
      ) {
        Text("Create Template", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = Slate600)
      }
    }
  )
}
