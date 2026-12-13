package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [SupplierEntity::class, SavedWeighingEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun weighingDao(): WeighingDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          "CREATE INDEX IF NOT EXISTS `index_saved_weighings_createdAt` ON `saved_weighings` (`createdAt`)"
        )
      }
    }

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "peso_liquido_db",
        )
          .addMigrations(MIGRATION_1_2)
          .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
