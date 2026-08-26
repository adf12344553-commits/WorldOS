package com.example.data.model

data class Product(
  val id: String,
  val businessId: String,
  val branchId: String,
  val name: String,
  val category: String,
  val sku: String,
  val barcode: String = "",
  val price: Double,
  val costPrice: Double = 0.0,
  val stockQuantity: Int,
  val minStockThreshold: Int = 10,
  val imageUrl: String = "",
  val unit: String = "pcs",
  val description: String = "",
  val isAvailable: Boolean = true,
  val rating: Double = 4.8
)

data class CartItem(
  val product: Product,
  val quantity: Int = 1,
  val selectedModifiers: List<String> = emptyList(),
  val specialInstructions: String = ""
) {
  val subtotal: Double get() = product.price * quantity
}

enum class OrderStatus(val label: String) {
  PENDING("Pending"),
  PREPARING("In Progress"),
  READY("Ready"),
  COMPLETED("Completed"),
  CANCELLED("Cancelled")
}

enum class PaymentMethod(val label: String, val icon: String) {
  CASH("Cash", "💵"),
  CARD("Credit/Debit Card", "💳"),
  UPI("UPI / Instant QR", "⚡"),
  BANK_TRANSFER("Wire / Bank Transfer", "🏦"),
  WALLET("Enterprise Wallet", "👛")
}

data class Order(
  val id: String,
  val orderNumber: String,
  val businessId: String,
  val branchId: String,
  val customerName: String,
  val customerPhone: String = "",
  val items: List<CartItem>,
  val subtotal: Double,
  val tax: Double,
  val discount: Double = 0.0,
  val total: Double,
  val paymentMethod: PaymentMethod,
  val status: OrderStatus,
  val tableOrRoomNumber: String = "",
  val createdAt: Long = System.currentTimeMillis()
)

data class Invoice(
  val id: String,
  val invoiceNumber: String,
  val businessId: String,
  val orderId: String,
  val customerName: String,
  val customerEmail: String = "",
  val amountDue: Double,
  val taxAmount: Double,
  val isPaid: Boolean,
  val paymentDate: Long? = null,
  val dueDate: Long = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000),
  val itemsSummary: String = "",
  val createdAt: Long = System.currentTimeMillis()
)
