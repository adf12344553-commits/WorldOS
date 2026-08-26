package com.example.data.communication

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.IndustryType
import com.example.data.model.TemplateCategory
import com.example.data.model.WhatsAppMessageTemplate
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Universal Communication & WhatsApp Engine for World OS.
 * Provides deep-link builders, system intent dispatchers, parameter interpolation, and default templates.
 */
object CommunicationEngine {

  /**
   * Cleans and sanitizes phone numbers into international format for tel: and wa.me.
   * Strips spaces, hyphens, and parentheses.
   */
  fun cleanInternationalPhone(rawPhone: String): String {
    val digitsOnly = rawPhone.replace(Regex("[^0-9+]"), "")
    return if (digitsOnly.startsWith("+")) {
      digitsOnly
    } else if (digitsOnly.length == 10) {
      // Default fallback prefix for 10 digit US/India format
      "+1$digitsOnly"
    } else {
      "+$digitsOnly"
    }
  }

  /**
   * Generates a compliant wa.me deep link URL with URL-encoded pre-filled message.
   */
  fun buildWhatsAppUrl(phoneNumber: String, prefilledText: String = ""): String {
    val cleanNumber = cleanInternationalPhone(phoneNumber).replace("+", "")
    return if (prefilledText.isNotBlank()) {
      val encoded = URLEncoder.encode(prefilledText, StandardCharsets.UTF_8.name())
      "https://wa.me/$cleanNumber?text=$encoded"
    } else {
      "https://wa.me/$cleanNumber"
    }
  }

  /**
   * Launches native phone dialer with tel: URI.
   * Truthful: Never claims a call took place, only initiates the system intent.
   */
  fun launchNativeDialer(context: Context, rawPhone: String): Boolean {
    return try {
      val cleanPhone = cleanInternationalPhone(rawPhone)
      val intent = Intent(Intent.ACTION_DIAL).apply {
        data = Uri.parse("tel:$cleanPhone")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (e: Exception) {
      false
    }
  }

  /**
   * Launches WhatsApp via wa.me URL or direct WhatsApp package intent.
   */
  fun launchWhatsApp(context: Context, rawPhone: String, messageText: String = ""): Boolean {
    return try {
      val url = buildWhatsAppUrl(rawPhone, messageText)
      val intent = Intent(Intent.ACTION_VIEW).apply {
        data = Uri.parse(url)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (e: Exception) {
      false
    }
  }

  /**
   * Launches default SMS client with pre-filled body.
   */
  fun launchSms(context: Context, rawPhone: String, messageText: String = ""): Boolean {
    return try {
      val cleanPhone = cleanInternationalPhone(rawPhone)
      val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("smsto:$cleanPhone")
        putExtra("sms_body", messageText)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (e: Exception) {
      false
    }
  }

  /**
   * Launches native Email composer.
   */
  fun launchEmail(context: Context, emailAddress: String, subject: String = "", body: String = ""): Boolean {
    return try {
      val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:$emailAddress")
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (e: Exception) {
      false
    }
  }

  /**
   * Interpolates template variables {{variable}} with dynamic context values.
   */
  fun renderTemplate(
    templateBody: String,
    variables: Map<String, String>
  ): String {
    var result = templateBody
    for ((key, value) in variables) {
      result = result.replace("{{$key}}", value)
    }
    return result
  }

  /**
   * Built-in standard templates across all World OS industries.
   */
  val defaultTemplates: List<WhatsAppMessageTemplate> = listOf(
    WhatsAppMessageTemplate(
      id = "tpl_order_ready",
      name = "Order Ready Notification",
      category = TemplateCategory.UTILITY,
      bodyTemplate = "Hello {{customerName}}, your order {{orderNumber}} at {{businessName}} is now prepared and ready for pickup/dining! Total: {{amount}}. Thank you!",
      variables = listOf("customerName", "orderNumber", "businessName", "amount"),
      industry = IndustryType.RESTAURANT
    ),
    WhatsAppMessageTemplate(
      id = "tpl_hotel_booking",
      name = "Hotel & Resort Confirmation",
      category = TemplateCategory.SERVICE_REMINDER,
      bodyTemplate = "Dear {{guestName}}, your reservation {{bookingNumber}} at {{businessName}} is confirmed for {{date}}. Your suite is being prepared. View folio & details: {{paymentLink}}",
      variables = listOf("guestName", "bookingNumber", "businessName", "date", "paymentLink"),
      industry = IndustryType.HOTEL
    ),
    WhatsAppMessageTemplate(
      id = "tpl_healthcare_appointment",
      name = "Clinic Appointment Reminder",
      category = TemplateCategory.SERVICE_REMINDER,
      bodyTemplate = "Hello {{customerName}}, this is a reminder for your upcoming clinical consultation with {{doctorName}} on {{date}} at {{time}} at {{businessName}}. Please arrive 10 min prior.",
      variables = listOf("customerName", "doctorName", "date", "time", "businessName"),
      industry = IndustryType.HEALTHCARE
    ),
    WhatsAppMessageTemplate(
      id = "tpl_salon_booking",
      name = "Salon & Spa Appointment",
      category = TemplateCategory.SERVICE_REMINDER,
      bodyTemplate = "Hello {{customerName}}, your styling appointment for {{serviceName}} is confirmed for {{date}} at {{time}} with {{stylistName}} at {{businessName}}.",
      variables = listOf("customerName", "serviceName", "date", "time", "stylistName", "businessName"),
      industry = IndustryType.SALON
    ),
    WhatsAppMessageTemplate(
      id = "tpl_invoice_ready",
      name = "Tax Invoice & Payment Link",
      category = TemplateCategory.UTILITY,
      bodyTemplate = "Dear {{customerName}}, your tax invoice {{invoiceNumber}} for amount {{amount}} from {{businessName}} is ready. Pay online or download PDF: {{paymentLink}}",
      variables = listOf("customerName", "invoiceNumber", "amount", "businessName", "paymentLink"),
      industry = IndustryType.ENTERPRISE
    ),
    WhatsAppMessageTemplate(
      id = "tpl_lead_followup",
      name = "Sales Lead Follow-Up",
      category = TemplateCategory.FOLLOW_UP,
      bodyTemplate = "Hi {{customerName}}, thank you for expressing interest in {{businessName}}. I would love to answer any questions regarding proposal {{orderNumber}}. What time works best for a quick chat?",
      variables = listOf("customerName", "businessName", "orderNumber"),
      industry = IndustryType.ENTERPRISE
    ),
    WhatsAppMessageTemplate(
      id = "tpl_payment_reminder",
      name = "Overdue Payment Notice",
      category = TemplateCategory.UTILITY,
      bodyTemplate = "Urgent Notice: Invoice {{invoiceNumber}} for {{amount}} due to {{businessName}} is outstanding. Kindly settle the balance via {{paymentLink}} to avoid service interruption.",
      variables = listOf("customerName", "invoiceNumber", "amount", "businessName", "paymentLink"),
      industry = null
    ),
    WhatsAppMessageTemplate(
      id = "tpl_loyalty_promo",
      name = "VIP Customer Promotion (Consent Required)",
      category = TemplateCategory.MARKETING,
      bodyTemplate = "Exclusive for {{customerName}}: Enjoy 20% off your next visit to {{businessName}} this weekend! Show code VIP20 at checkout. Reply STOP to opt out.",
      variables = listOf("customerName", "businessName"),
      industry = IndustryType.RETAIL,
      requiresConsent = true
    )
  )
}
