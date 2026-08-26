package com.example.data.model

data class InventoryStockItem(
  val id: String,
  val productId: String,
  val productName: String,
  val sku: String,
  val batchNumber: String,
  val currentQuantity: Int,
  val minThreshold: Int,
  val unitCost: Double,
  val warehouseLocation: String = "Main Hub Bay A4",
  val supplierName: String = "Apex Supply Partners",
  val lastRestocked: Long = System.currentTimeMillis()
) {
  val isLowStock: Boolean get() = currentQuantity <= minThreshold
}

data class StockMovement(
  val id: String,
  val productName: String,
  val changeAmount: Int, // +50 or -5
  val reason: String, // "PO Restock", "POS Sale", "Damaged Waste", "Transfer"
  val timestamp: Long = System.currentTimeMillis(),
  val performedBy: String = "Staff Member"
)

data class StaffMember(
  val id: String,
  val name: String,
  val email: String,
  val role: UserRole,
  val department: String,
  val phone: String,
  val isClockedIn: Boolean = true,
  val salaryMonthly: Double = 4500.0,
  val avatarUrl: String = ""
)

data class Customer(
  val id: String,
  val name: String,
  val email: String,
  val phone: String,
  val totalSpend: Double,
  val ordersCount: Int,
  val loyaltyTier: String = "Gold Elite",
  val loyaltyPoints: Int = 850,
  val lastVisitDate: String = "Yesterday",
  val tags: List<String> = listOf("VIP", "Frequent Buyer", "B2B")
)

data class NotificationItem(
  val id: String,
  val title: String,
  val message: String,
  val type: String, // "AI", "ORDER", "SECURITY", "INVENTORY", "PAYMENT"
  val timestamp: Long = System.currentTimeMillis(),
  val isRead: Boolean = false
)

data class AutomationRule(
  val id: String,
  val name: String,
  val triggerEvent: String,
  val condition: String,
  val actionToPerform: String,
  val isEnabled: Boolean = true,
  val executionCount: Int = 142
)

data class AuditLogEntry(
  val id: String,
  val action: String,
  val entityType: String,
  val entityId: String,
  val performedBy: String,
  val timestamp: Long = System.currentTimeMillis(),
  val status: String = "SUCCESS",
  val details: String = ""
)

data class AiInsight(
  val id: String,
  val category: String, // "REVENUE", "INVENTORY", "ANOMALY", "CUSTOMER", "OPPORTUNITY"
  val title: String,
  val summary: String,
  val whyItMatters: String,
  val recommendation: String,
  val impactScore: String = "+14.2% Estimated ROI",
  val actionButtonLabel: String = "Apply Recommendation",
  val timestamp: Long = System.currentTimeMillis()
)
