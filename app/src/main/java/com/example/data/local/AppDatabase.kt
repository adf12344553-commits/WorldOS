package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.WorldOsDao
import com.example.data.local.entity.LocalAuditLogEntity
import com.example.data.local.entity.LocalBusinessEntity
import com.example.data.local.entity.LocalInvoiceEntity
import com.example.data.local.entity.LocalNotificationEntity
import com.example.data.local.entity.LocalOrderEntity
import com.example.data.local.entity.LocalProductEntity
import com.example.data.local.entity.LocalSyncQueueEntity

@Database(
  entities = [
    LocalBusinessEntity::class,
    LocalProductEntity::class,
    LocalOrderEntity::class,
    LocalInvoiceEntity::class,
    LocalAuditLogEntity::class,
    LocalNotificationEntity::class,
    LocalSyncQueueEntity::class
  ],
  version = 1,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun worldOsDao(): WorldOsDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "world_os_enterprise.db"
        )
          .fallbackToDestructiveMigration()
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
