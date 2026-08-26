package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.LocalAuditLogEntity
import com.example.data.local.entity.LocalBusinessEntity
import com.example.data.local.entity.LocalInvoiceEntity
import com.example.data.local.entity.LocalNotificationEntity
import com.example.data.local.entity.LocalOrderEntity
import com.example.data.local.entity.LocalProductEntity
import com.example.data.local.entity.LocalSyncQueueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorldOsDao {

  // Businesses
  @Query("SELECT * FROM local_businesses")
  fun getAllBusinesses(): Flow<List<LocalBusinessEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBusinesses(businesses: List<LocalBusinessEntity>)

  // Products
  @Query("SELECT * FROM local_products WHERE businessId = :businessId")
  fun getProductsForBusiness(businessId: String): Flow<List<LocalProductEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProduct(product: LocalProductEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProducts(products: List<LocalProductEntity>)

  @Query("DELETE FROM local_products WHERE id = :productId")
  suspend fun deleteProduct(productId: String)

  // Orders
  @Query("SELECT * FROM local_orders WHERE businessId = :businessId ORDER BY createdAt DESC")
  fun getOrdersForBusiness(businessId: String): Flow<List<LocalOrderEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: LocalOrderEntity)

  // Invoices
  @Query("SELECT * FROM local_invoices WHERE businessId = :businessId ORDER BY createdAt DESC")
  fun getInvoicesForBusiness(businessId: String): Flow<List<LocalInvoiceEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertInvoice(invoice: LocalInvoiceEntity)

  // Notifications
  @Query("SELECT * FROM local_notifications ORDER BY timestamp DESC")
  fun getAllNotifications(): Flow<List<LocalNotificationEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertNotification(notification: LocalNotificationEntity)

  @Query("UPDATE local_notifications SET isRead = 1 WHERE id = :id")
  suspend fun markNotificationAsRead(id: String)

  // Audit Logs
  @Query("SELECT * FROM local_audit_logs ORDER BY timestamp DESC")
  fun getAuditLogs(): Flow<List<LocalAuditLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAuditLog(log: LocalAuditLogEntity)

  // Sync Queue Operations
  @Query("SELECT * FROM local_sync_queue ORDER BY timestamp ASC")
  fun getAllSyncOperations(): Flow<List<LocalSyncQueueEntity>>

  @Query("SELECT * FROM local_sync_queue WHERE status = 'PENDING' OR status = 'FAILED' ORDER BY timestamp ASC")
  suspend fun getPendingSyncOperations(): List<LocalSyncQueueEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun enqueueSyncOperation(op: LocalSyncQueueEntity)

  @Query("UPDATE local_sync_queue SET status = :status, lastError = :error, retryCount = retryCount + 1 WHERE id = :id")
  suspend fun updateSyncStatus(id: String, status: String, error: String? = null)

  @Query("DELETE FROM local_sync_queue WHERE id = :id")
  suspend fun removeSyncOperation(id: String)

  @Query("DELETE FROM local_sync_queue WHERE status = 'SYNCED'")
  suspend fun clearCompletedSyncs()
}

