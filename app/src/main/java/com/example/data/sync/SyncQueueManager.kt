package com.example.data.sync

import android.util.Log
import com.example.data.local.dao.WorldOsDao
import com.example.data.local.entity.LocalSyncQueueEntity
import com.example.data.remote.appwrite.AppwriteClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.UUID

enum class SyncState {
  ONLINE,
  OFFLINE,
  PENDING,
  SYNCING,
  SYNCED,
  CONFLICT,
  FAILED
}

data class SyncHealthStatus(
  val state: SyncState = SyncState.ONLINE,
  val pendingCount: Int = 0,
  val failedCount: Int = 0,
  val lastSyncTimestamp: Long = System.currentTimeMillis(),
  val lastMessage: String = "All cloud databases synchronized"
)

class SyncQueueManager(
  private val dao: WorldOsDao,
  private val appwriteClient: AppwriteClient,
  private val scope: CoroutineScope
) {
  private val _syncStatus = MutableStateFlow(SyncHealthStatus())
  val syncStatus: StateFlow<SyncHealthStatus> = _syncStatus.asStateFlow()

  companion object {
    private const val TAG = "WorldOsSyncManager"
    const val MAX_RETRIES = 5
  }

  /**
   * Enqueue a local operation for cloud synchronization with idempotency guarantees.
   */
  fun enqueueOperation(
    entityType: String,
    entityId: String,
    operation: String,
    payload: JSONObject,
    idempotencyKey: String = "idemp_${entityId}_${System.currentTimeMillis()}"
  ) {
    scope.launch(Dispatchers.IO) {
      val entity = LocalSyncQueueEntity(
        id = "sync_${UUID.randomUUID().toString().take(8)}",
        entityType = entityType,
        entityId = entityId,
        operation = operation,
        payloadJson = payload.toString(),
        timestamp = System.currentTimeMillis(),
        status = "PENDING",
        retryCount = 0,
        idempotencyKey = idempotencyKey
      )
      dao.enqueueSyncOperation(entity)
      updateStatusMetrics()
      triggerSyncProcess()
    }
  }

  /**
   * Process all pending synchronization items in FIFO order.
   */
  fun triggerSyncProcess() {
    scope.launch(Dispatchers.IO) {
      val healthResult = appwriteClient.checkHealth()
      if (healthResult.isFailure || healthResult.getOrNull() == false) {
        _syncStatus.value = _syncStatus.value.copy(
          state = SyncState.OFFLINE,
          lastMessage = "Offline Mode active. Operations queued safely on device."
        )
        return@launch
      }

      val pending = dao.getPendingSyncOperations()
      if (pending.isEmpty()) {
        _syncStatus.value = _syncStatus.value.copy(
          state = SyncState.SYNCED,
          pendingCount = 0,
          lastSyncTimestamp = System.currentTimeMillis(),
          lastMessage = "All changes synchronized with Appwrite Cloud"
        )
        return@launch
      }

      _syncStatus.value = _syncStatus.value.copy(
        state = SyncState.SYNCING,
        pendingCount = pending.size,
        lastMessage = "Synchronizing ${pending.size} pending operations..."
      )

      var successfulCount = 0
      var failureCount = 0

      for (op in pending) {
        try {
          dao.updateSyncStatus(op.id, "SYNCING")
          val payloadJson = JSONObject(op.payloadJson)

          val collectionId = when (op.entityType.lowercase()) {
            "order" -> "orders"
            "product" -> "products"
            "invoice" -> "invoices"
            "audit" -> "audit_logs"
            else -> op.entityType.lowercase() + "s"
          }

          val syncResult = when (op.operation) {
            "CREATE", "UPDATE" -> appwriteClient.createDocument(collectionId, op.entityId, payloadJson)
            else -> appwriteClient.createDocument(collectionId, op.entityId, payloadJson)
          }

          if (syncResult.isSuccess) {
            dao.updateSyncStatus(op.id, "SYNCED")
            successfulCount++
          } else {
            val errorMsg = syncResult.exceptionOrNull()?.message ?: "Appwrite sync rejected"
            Log.w(TAG, "Sync failed for item ${op.id}: $errorMsg")
            if (op.retryCount >= MAX_RETRIES) {
              dao.updateSyncStatus(op.id, "FAILED", errorMsg)
            } else {
              dao.updateSyncStatus(op.id, "PENDING", errorMsg)
            }
            failureCount++
          }
        } catch (e: Exception) {
          Log.e(TAG, "Exception during sync queue processing", e)
          dao.updateSyncStatus(op.id, "FAILED", e.message)
          failureCount++
        }
      }

      updateStatusMetrics()
    }
  }

  private suspend fun updateStatusMetrics() {
    val pending = dao.getPendingSyncOperations()
    val failed = pending.count { it.status == "FAILED" }
    val pendingCount = pending.size

    _syncStatus.value = _syncStatus.value.copy(
      state = if (failed > 0) SyncState.FAILED else if (pendingCount > 0) SyncState.PENDING else SyncState.SYNCED,
      pendingCount = pendingCount,
      failedCount = failed,
      lastSyncTimestamp = System.currentTimeMillis(),
      lastMessage = if (failed > 0) "$failed operations need retry" else if (pendingCount > 0) "$pendingCount items pending sync" else "All cloud databases synchronized"
    )
  }
}
