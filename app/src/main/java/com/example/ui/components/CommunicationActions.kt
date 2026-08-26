package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.communication.CommunicationEngine
import com.example.data.model.CommunicationChannel
import com.example.data.repository.WorldOsRepository
import com.example.ui.theme.*

/**
 * Enterprise Reusable Unified Communication Action Bar & Modal for World OS.
 * Used consistently across RestaurantOS, CafeOS, HotelOS, ClinicOS, SalonOS, RetailOS, and EnterpriseOS.
 * Provides One-Tap Call, WhatsApp, SMS, Email, Copy, Follow-up scheduling, and Truthful Timeline Logging.
 */
@Composable
fun CommunicationActions(
  repository: WorldOsRepository,
  recipientName: String,
  recipientPhone: String,
  recipientEmail: String = "",
  entityType: String, // "Customer", "Guest", "Patient", "Lead", "Stylist", "Staff", "Supplier"
  entityId: String,
  prefilledMessage: String = "",
  modifier: Modifier = Modifier,
  isCompact: Boolean = false
) {
  val context = LocalContext.current
  var showWhatsAppModal by remember { mutableStateOf(false) }
  var showFollowUpModal by remember { mutableStateOf(false) }

  if (isCompact) {
    // Compact icon row for lists, table items, and cards
    Row(
      modifier = modifier,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Call Button (Native dialer trigger)
      IconButton(
        onClick = {
          if (recipientPhone.isBlank()) {
            Toast.makeText(context, "No phone number available", Toast.LENGTH_SHORT).show()
            return@IconButton
          }
          val launched = CommunicationEngine.launchNativeDialer(context, recipientPhone)
          if (launched) {
            repository.logCommunicationEvent(
              entityType = entityType,
              entityId = entityId,
              recipientName = recipientName,
              recipientPhone = recipientPhone,
              channel = CommunicationChannel.PHONE_CALL,
              summary = "Phone call dialer initiated for $recipientName"
            )
            Toast.makeText(context, "Opening Phone Dialer for $recipientName", Toast.LENGTH_SHORT).show()
          }
        },
        modifier = Modifier
          .size(36.dp)
          .background(Emerald50, RoundedCornerShape(8.dp))
          .border(1.dp, EmeraldAccent.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
      ) {
        Icon(
          imageVector = Icons.Default.Call,
          contentDescription = "Call $recipientName",
          tint = EmeraldAccent,
          modifier = Modifier.size(16.dp)
        )
      }

      // WhatsApp Button
      IconButton(
        onClick = {
          if (recipientPhone.isBlank()) {
            Toast.makeText(context, "No phone number available for WhatsApp", Toast.LENGTH_SHORT).show()
            return@IconButton
          }
          showWhatsAppModal = true
        },
        modifier = Modifier
          .size(36.dp)
          .background(Color(0xFFDCFCE7), RoundedCornerShape(8.dp))
          .border(1.dp, Color(0xFF22C55E).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
      ) {
        Icon(
          imageVector = Icons.Default.Chat,
          contentDescription = "WhatsApp $recipientName",
          tint = Color(0xFF16A34A),
          modifier = Modifier.size(16.dp)
        )
      }

      // Copy Number Button
      IconButton(
        onClick = {
          if (recipientPhone.isNotBlank()) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Phone Number", recipientPhone)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Copied $recipientPhone to clipboard", Toast.LENGTH_SHORT).show()
          }
        },
        modifier = Modifier
          .size(36.dp)
          .background(Slate100, RoundedCornerShape(8.dp))
          .border(1.dp, SleekBorder, RoundedCornerShape(8.dp))
      ) {
        Icon(
          imageVector = Icons.Default.ContentCopy,
          contentDescription = "Copy phone number",
          tint = Slate700,
          modifier = Modifier.size(16.dp)
        )
      }
    }
  } else {
    // Full Action Card with labeled buttons
    Card(
      modifier = modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = SleekSubCardBg),
      border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder)
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ConnectWithoutContact, contentDescription = null, tint = Indigo600, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("COMMUNICATION OS", color = Indigo600, fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
          Text(
            text = if (recipientPhone.isNotBlank()) recipientPhone else "No Phone Listed",
            color = Slate600,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          // Call Button
          Button(
            onClick = {
              if (recipientPhone.isNotBlank()) {
                val launched = CommunicationEngine.launchNativeDialer(context, recipientPhone)
                if (launched) {
                  repository.logCommunicationEvent(
                    entityType = entityType,
                    entityId = entityId,
                    recipientName = recipientName,
                    recipientPhone = recipientPhone,
                    channel = CommunicationChannel.PHONE_CALL,
                    summary = "Native dialer initiated"
                  )
                }
              } else {
                Toast.makeText(context, "No phone number", Toast.LENGTH_SHORT).show()
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp)
          ) {
            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Call", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }

          // WhatsApp Button
          Button(
            onClick = {
              if (recipientPhone.isNotBlank()) {
                showWhatsAppModal = true
              } else {
                Toast.makeText(context, "No phone number", Toast.LENGTH_SHORT).show()
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp)
          ) {
            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }

          // Follow-up Task Button
          OutlinedButton(
            onClick = { showFollowUpModal = true },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Indigo600),
            border = androidx.compose.foundation.BorderStroke(1.dp, Indigo600.copy(alpha = 0.5f)),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp)
          ) {
            Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Follow-up", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }

  // Pre-fill & Template WhatsApp Modal
  if (showWhatsAppModal) {
    WhatsAppComposerDialog(
      repository = repository,
      recipientName = recipientName,
      recipientPhone = recipientPhone,
      entityType = entityType,
      entityId = entityId,
      initialMessage = prefilledMessage,
      onDismiss = { showWhatsAppModal = false }
    )
  }

  // Schedule Follow-Up Modal
  if (showFollowUpModal) {
    ScheduleFollowUpDialog(
      repository = repository,
      recipientName = recipientName,
      recipientPhone = recipientPhone,
      entityType = entityType,
      entityId = entityId,
      onDismiss = { showFollowUpModal = false }
    )
  }
}

/**
 * Interactive WhatsApp Message Composer with Templates & Cost Mode Preview
 */
@Composable
fun WhatsAppComposerDialog(
  repository: WorldOsRepository,
  recipientName: String,
  recipientPhone: String,
  entityType: String,
  entityId: String,
  initialMessage: String,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val templates by repository.messageTemplates.collectAsState()
  val activeBusiness by repository.activeBusiness.collectAsState()
  val integrationMode by repository.whatsappIntegrationMode.collectAsState()

  var messageText by remember {
    mutableStateOf(
      if (initialMessage.isNotBlank()) initialMessage
      else "Hello $recipientName, this is ${activeBusiness.name}. We are reaching out regarding your $entityType profile."
    )
  }
  var selectedTemplateId by remember { mutableStateOf<String?>(null) }
  var isPreviewMode by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SleekCardBg,
    shape = RoundedCornerShape(20.dp),
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text("WhatsApp Message Composer", color = Slate900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
          Text("To: $recipientName ($recipientPhone)", color = Slate600, fontSize = 12.sp)
        }
        StatusBadge("wa.me Ready", "SUCCESS")
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 420.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Cost Transparency & Integration Mode Card
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (integrationMode.requiresPaidApi) Amber50 else Emerald50)
            .border(1.dp, if (integrationMode.requiresPaidApi) AmberGold.copy(alpha = 0.4f) else EmeraldAccent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(10.dp)
        ) {
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                if (integrationMode.requiresPaidApi) Icons.Default.Paid else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (integrationMode.requiresPaidApi) AmberGold else EmeraldAccent,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = integrationMode.displayName,
                color = if (integrationMode.requiresPaidApi) AmberGlow else EmeraldDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = integrationMode.costDescription,
              color = Slate700,
              fontSize = 10.5.sp
            )
          }
        }

        // Template Quick Selector
        Text("Quick Templates", color = Slate800, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          templates.take(3).forEach { tpl ->
            val isSel = selectedTemplateId == tpl.id
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  selectedTemplateId = tpl.id
                  val rendered = CommunicationEngine.renderTemplate(
                    tpl.bodyTemplate,
                    mapOf(
                      "customerName" to recipientName,
                      "guestName" to recipientName,
                      "businessName" to activeBusiness.name,
                      "orderNumber" to "ORD-8821",
                      "amount" to "${activeBusiness.currencySymbol}145.00",
                      "date" to "Aug 28",
                      "time" to "03:00 PM",
                      "invoiceNumber" to "INV-9021",
                      "bookingNumber" to "RES-302",
                      "paymentLink" to "https://pay.worldos.io/inv/9021",
                      "doctorName" to "Dr. Jonathan Hayes",
                      "stylistName" to "Jacques",
                      "serviceName" to "Executive Styling"
                    )
                  )
                  messageText = rendered
                }
                .background(if (isSel) Indigo50 else SleekSubCardBg)
                .border(1.dp, if (isSel) Indigo600 else SleekBorder, RoundedCornerShape(8.dp))
                .padding(8.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = tpl.name.take(14) + "...",
                color = if (isSel) Indigo600 else Slate700,
                fontSize = 10.sp,
                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
              )
            }
          }
        }

        // Message Text Area
        OutlinedTextField(
          value = messageText,
          onValueChange = { messageText = it },
          label = { Text("Message Body (Pre-filled for WhatsApp)") },
          modifier = Modifier
            .fillMaxWidth()
            .height(130.dp),
          shape = RoundedCornerShape(10.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Indigo600,
            unfocusedBorderColor = SleekBorder,
            focusedContainerColor = SleekInputBg,
            unfocusedContainerColor = SleekInputBg
          )
        )

        // URL Deep-link Preview
        val previewUrl = remember(recipientPhone, messageText) {
          CommunicationEngine.buildWhatsAppUrl(recipientPhone, messageText)
        }
        Text(
          text = "Deep-link: $previewUrl",
          color = Slate400,
          fontSize = 9.5.sp,
          maxLines = 1
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val launched = CommunicationEngine.launchWhatsApp(context, recipientPhone, messageText)
          if (launched) {
            repository.logCommunicationEvent(
              entityType = entityType,
              entityId = entityId,
              recipientName = recipientName,
              recipientPhone = recipientPhone,
              channel = CommunicationChannel.WHATSAPP,
              summary = "WhatsApp message dispatched via wa.me",
              detailedMessage = messageText
            )
            Toast.makeText(context, "Opening WhatsApp...", Toast.LENGTH_SHORT).show()
          }
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
        shape = RoundedCornerShape(10.dp)
      ) {
        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Send via WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = Slate600)
      }
    }
  )
}

/**
 * Dialog for scheduling follow-up tasks (e.g. Call after 1 day, WhatsApp reminder).
 */
@Composable
fun ScheduleFollowUpDialog(
  repository: WorldOsRepository,
  recipientName: String,
  recipientPhone: String,
  entityType: String,
  entityId: String,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  var selectedChannel by remember { mutableStateOf(CommunicationChannel.PHONE_CALL) }
  var taskTitle by remember { mutableStateOf("Follow-up with $recipientName regarding $entityType requirements") }
  var selectedDaysAhead by remember { mutableStateOf(1) } // 1 day, 2 days, 7 days

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SleekCardBg,
    shape = RoundedCornerShape(20.dp),
    title = {
      Text("Schedule Follow-Up Task", color = Slate900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text("Select Channel", color = Slate800, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          listOf(
            CommunicationChannel.PHONE_CALL to "Call",
            CommunicationChannel.WHATSAPP to "WhatsApp",
            CommunicationChannel.EMAIL to "Email"
          ).forEach { (channel, label) ->
            val isSel = selectedChannel == channel
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .clickable { selectedChannel = channel }
                .background(if (isSel) Indigo50 else SleekSubCardBg)
                .border(1.dp, if (isSel) Indigo600 else SleekBorder, RoundedCornerShape(8.dp))
                .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "${channel.icon} $label",
                color = if (isSel) Indigo600 else Slate700,
                fontSize = 11.sp,
                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text("Timing", color = Slate800, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          listOf(1 to "Tomorrow (+1d)", 2 to "In 2 Days", 7 to "In 1 Week").forEach { (days, lbl) ->
            val isSel = selectedDaysAhead == days
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .clickable { selectedDaysAhead = days }
                .background(if (isSel) Indigo50 else SleekSubCardBg)
                .border(1.dp, if (isSel) Indigo600 else SleekBorder, RoundedCornerShape(8.dp))
                .padding(vertical = 6.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = lbl,
                color = if (isSel) Indigo600 else Slate700,
                fontSize = 10.5.sp,
                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
          value = taskTitle,
          onValueChange = { taskTitle = it },
          label = { Text("Task Description") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp)
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val targetTime = System.currentTimeMillis() + (selectedDaysAhead.toLong() * 24 * 60 * 60 * 1000)
          repository.scheduleFollowUpTask(
            entityType = entityType,
            entityId = entityId,
            contactName = recipientName,
            contactPhone = recipientPhone,
            title = taskTitle,
            channel = selectedChannel,
            scheduledTimestamp = targetTime
          )
          Toast.makeText(context, "Follow-up task scheduled for $recipientName", Toast.LENGTH_SHORT).show()
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
        shape = RoundedCornerShape(10.dp)
      ) {
        Text("Save Task", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = Slate600)
      }
    }
  )
}
