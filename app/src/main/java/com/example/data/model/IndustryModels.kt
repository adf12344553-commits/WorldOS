package com.example.data.model

// Restaurant & Cafe OS Models
enum class TableStatus(val label: String) {
  AVAILABLE("Available"),
  OCCUPIED("Occupied"),
  RESERVED("Reserved"),
  BILLING("Billing Requested"),
  CLEANING("Cleaning Needed")
}

data class DiningTable(
  val id: String,
  val tableNumber: String,
  val capacity: Int,
  val floorSection: String,
  val status: TableStatus,
  val currentOrderId: String? = null,
  val currentBillTotal: Double = 0.0,
  val waiterName: String = "Server Alex"
)

data class KitchenTicket(
  val id: String,
  val orderNumber: String,
  val tableOrRoom: String,
  val items: List<String>,
  val timestamp: Long,
  val status: String = "Cooking", // Cooking, Plated, Served
  val priority: String = "Normal" // Urgent, Normal, VIP
)

// Hotel & Resort OS Models
enum class RoomStatus(val label: String) {
  AVAILABLE("Available"),
  RESERVED("Reserved"),
  OCCUPIED("Occupied"),
  CLEANING("Housekeeping"),
  MAINTENANCE("Maintenance")
}

data class HotelRoom(
  val id: String,
  val roomNumber: String,
  val type: String, // Presidential Suite, Deluxe Ocean, Executive King
  val floor: Int,
  val ratePerNight: Double,
  val status: RoomStatus,
  val currentGuestName: String = "",
  val checkInDate: String = "",
  val checkOutDate: String = "",
  val amenities: List<String> = listOf("WiFi 6E", "Smart MiniBar", "Balcony Jacuzzi")
)

// Healthcare & Clinic OS Models
data class PatientRecord(
  val id: String,
  val name: String,
  val age: Int,
  val gender: String,
  val bloodGroup: String,
  val contactPhone: String,
  val doctorAssigned: String,
  val lastVisitDate: String,
  val diagnosis: String,
  val prescriptionSummary: String,
  val vitals: String = "BP: 120/80, SpO2: 99%, Pulse: 72 bpm"
)

// Salon & Spa OS Models
data class SalonBooking(
  val id: String,
  val clientName: String,
  val serviceName: String,
  val stylistName: String,
  val chairNumber: String,
  val scheduledTime: String,
  val price: Double,
  val isCompleted: Boolean = false
)

// Enterprise & Business CRM Models
data class CrmDeal(
  val id: String,
  val companyName: String,
  val contactPerson: String,
  val dealValue: Double,
  val stage: String, // "Lead", "Meeting", "Proposal", "Negotiation", "Won", "Lost"
  val probability: Int = 75,
  val ownerName: String = "Enterprise Rep"
)
