package com.example.data.model

enum class IndustryType(val displayName: String, val icon: String, val tagline: String) {
  RESTAURANT("RestaurantOS", "🍽️", "POS, Table Map, Kitchen Display & Menu Modifiers"),
  CAFE("CafeOS", "☕", "Express POS, QR Orders, Combos & Loyalty"),
  HOTEL("HotelOS", "🏨", "Front Desk, Room Status, Reservations & Guest Folios"),
  HEALTHCARE("HealthcareOS", "🩺", "Patient Records, Vitals, Doctor Queues & E-Prescriptions"),
  SALON("SalonOS", "✂️", "Stylist Booking, Chair Grid, Service Packages & Tips"),
  RETAIL("RetailOS", "🛍️", "Barcode Scan, SKU Inventory, Price Tiers & Checkout"),
  ENTERPRISE("EnterpriseOS", "💼", "Multi-Org CRM, Deal Pipelines, Payroll & Automations")
}

enum class UserRole(val title: String, val level: Int) {
  SUPER_ADMIN("Super Admin", 100),
  OWNER("Business Owner", 90),
  MANAGER("General Manager", 70),
  ACCOUNTANT("Chief Accountant", 60),
  DOCTOR("Specialist Doctor", 50),
  STYLIST("Master Stylist", 40),
  CHEF("Head Chef", 40),
  CASHIER("Point of Sale Operator", 30),
  STAFF("Staff Member", 20)
}

data class Organization(
  val id: String,
  val name: String,
  val code: String,
  val createdAt: Long = System.currentTimeMillis()
)

data class Business(
  val id: String,
  val organizationId: String,
  val name: String,
  val industry: IndustryType,
  val currency: String = "USD",
  val currencySymbol: String = "$",
  val taxPercentage: Double = 8.5,
  val logoUrl: String = "",
  val address: String = "100 World Plaza, Tech Hub",
  val phone: String = "+1 (800) 555-0199",
  val email: String = "contact@worldos.enterprise",
  val branchesCount: Int = 3
)

data class Branch(
  val id: String,
  val businessId: String,
  val name: String,
  val location: String,
  val isHeadquarters: Boolean = false,
  val phone: String = "+1 (800) 555-0101"
)

data class UserSession(
  val userId: String,
  val email: String,
  val name: String,
  val role: UserRole,
  val organizationId: String,
  val activeBusinessId: String,
  val activeBranchId: String,
  val token: String = "",
  val avatarUrl: String = "",
  val isAuthenticated: Boolean = true
)
