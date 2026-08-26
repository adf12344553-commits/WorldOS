package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_businesses")
data class LocalBusinessEntity(
  @PrimaryKey val id: String,
  val organizationId: String,
  val name: String,
  val industryName: String,
  val currencySymbol: String,
  val taxPercentage: Double,
  val logoUrl: String,
  val address: String,
  val phone: String,
  val email: String
)

@Entity(tableName = "local_products")
data class LocalProductEntity(
  @PrimaryKey val id: String,
  val businessId: String,
  val branchId: String,
  val name: String,
  val category: String,
  val sku: String,
  val barcode: String,
  val price: Double,
  val costPrice: Double,
  val stockQuantity: Int,
  val minStockThreshold: Int,
  val imageUrl: String,
  val unit: String,
  val description: String,
  val isAvailable: Boolean
)

@Entity(tableName = "local_orders")
data class LocalOrderEntity(
  @PrimaryKey val id: String,
  val orderNumber: String,
  val businessId: String,
  val branchId: String,
  val customerName: String,
  val subtotal: Double,
  val tax: Double,
  val total: Double,
  val paymentMethodName: String,
  val statusName: String,
  val tableOrRoomNumber: String,
  val createdAt: Long
)

@Entity(tableName = "local_invoices")
data class LocalInvoiceEntity(
  @PrimaryKey val id: String,
  val invoiceNumber: String,
  val businessId: String,
  val orderId: String,
  val customerName: String,
  val amountDue: Double,
  val taxAmount: Double,
  val isPaid: Boolean,
  val dueDate: Long,
  val createdAt: Long
)

@Entity(tableName = "local_audit_logs")
data class LocalAuditLogEntity(
  @PrimaryKey val id: String,
  val action: String,
  val entityType: String,
  val entityId: String,
  val performedBy: String,
  val timestamp: Long,
  val status: String,
  val details: String
)

@Entity(tableName = "local_notifications")
data class LocalNotificationEntity(
  @PrimaryKey val id: String,
  val title: String,
  val message: String,
  val type: String,
  val timestamp: Long,
  val isRead: Boolean
)

@Entity(tableName = "local_sync_queue")
data class LocalSyncQueueEntity(
  @PrimaryKey val id: String,
  val entityType: String,
  val entityId: String,
  val operation: String, // CREATE, UPDATE, DELETE
  val payloadJson: String,
  val timestamp: Long,
  val status: String, // PENDING, SYNCING, SYNCED, CONFLICT, FAILED
  val retryCount: Int = 0,
  val lastError: String? = null,
  val idempotencyKey: String
)

