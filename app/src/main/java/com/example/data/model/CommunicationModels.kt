package com.example.data.model

import java.util.UUID

/**
 * Supported communication channels in World OS.
 */
enum class CommunicationChannel(val label: String, val icon: String) {
  PHONE_CALL("Phone Call", "📞"),
  WHATSAPP("WhatsApp", "💬"),
  SMS("SMS Text", "📱"),
  EMAIL("Email", "✉️"),
  INTERNAL_NOTE("Internal Note", "📝")
}

/**
 * Standardized status for communication timeline entries.
 * Strictly adheres to truthfulness: "INITIATED" for dialer/wa.me triggers,
 * "SENT"/"DELIVERED"/"READ" only when official provider webhook reports it.
 */
enum class CommunicationStatus(val label: String) {
  INITIATED("Initiated"),
  QUEUED("Queued"),
  SENT("Sent"),
  DELIVERED("Delivered"),
  READ("Read"),
  FAILED("Failed"),
  COMPLETED("Completed"),
  SCHEDULED("Scheduled")
}

/**
 * Direction of communication.
 */
enum class CommunicationDirection {
  OUTBOUND,
  INBOUND
}

/**
 * WhatsApp Integration Mode and Cost Transparency state.
 */
enum class WhatsAppIntegrationMode(
  val displayName: String,
  val costDescription: String,
  val requiresPaidApi: Boolean
) {
  WEB_DEEP_LINK(
    displayName = "WhatsApp Web / wa.me Deep Link",
    costDescription = "Standard client-side deep linking. 100% Free - uses native app or browser without API fees.",
    requiresPaidApi = false
  ),
  OFFICIAL_BUSINESS_API(
    displayName = "Meta Official WhatsApp Business API",
    costDescription = "Server-side Cloud API. High-throughput automated messaging, subject to Meta conversation tier fees.",
    requiresPaidApi = true
  )
}

/**
 * Message template categories according to Meta Business standard.
 */
enum class TemplateCategory(val label: String) {
  UTILITY("Utility / Transactional"),
  MARKETING("Marketing & Promotions"),
  AUTHENTICATION("Authentication / OTP"),
  SERVICE_REMINDER("Service & Booking Reminder"),
  FOLLOW_UP("Customer Follow-Up")
}

/**
 * Reusable WhatsApp & Communication Message Template.
 */
data class WhatsAppMessageTemplate(
  val id: String,
  val name: String,
  val category: TemplateCategory,
  val bodyTemplate: String,
  val variables: List<String>,
  val language: String = "en_US",
  val industry: IndustryType? = null,
  val isApprovedByMeta: Boolean = true,
  val requiresConsent: Boolean = false,
  val createdBy: String = "System",
  val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Unified Timeline Record for all interactions (Calls, WhatsApp, Follow-ups, Notes).
 */
data class CommunicationTimelineEntry(
  val id: String = "comm_${UUID.randomUUID().toString().take(8)}",
  val businessId: String,
  val branchId: String = "",
  val entityType: String, // "Customer", "Lead", "Guest", "Patient", "Stylist", "Staff", "Supplier"
  val entityId: String,
  val recipientName: String,
  val recipientPhone: String,
  val recipientEmail: String = "",
  val channel: CommunicationChannel,
  val direction: CommunicationDirection = CommunicationDirection.OUTBOUND,
  val status: CommunicationStatus,
  val summary: String,
  val detailedMessage: String = "",
  val providerMessageId: String? = null,
  val providerName: String = "Native Dialer / wa.me",
  val initiatedByUserId: String = "",
  val initiatedByUserName: String = "",
  val followUpTaskId: String? = null,
  val timestamp: Long = System.currentTimeMillis()
)

/**
 * Scheduled Follow-Up Task for staff/agents.
 */
data class FollowUpTask(
  val id: String = "task_${UUID.randomUUID().toString().take(8)}",
  val businessId: String,
  val title: String,
  val entityType: String,
  val entityId: String,
  val contactName: String,
  val contactPhone: String,
  val scheduledForTimestamp: Long,
  val channel: CommunicationChannel,
  val templateId: String? = null,
  val preparedMessage: String = "",
  val isCompleted: Boolean = false,
  val assignedToStaff: String = "Front Desk",
  val createdAt: Long = System.currentTimeMillis()
)

/**
 * Contact Profile entity representing unified address book contact across industries.
 */
data class ContactProfile(
  val id: String,
  val businessId: String,
  val name: String,
  val phone: String,
  val email: String = "",
  val entityType: String, // "Customer", "Guest", "Patient", "Lead", "Staff", "Supplier"
  val industryTag: String,
  val secondaryTag: String = "",
  val lastInteractionDate: String = "Today",
  val notesCount: Int = 0,
  val ordersCount: Int = 0,
  val totalSpend: Double = 0.0
)
