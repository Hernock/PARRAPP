package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WeighingDao {
  @Transaction
  @Query("SELECT * FROM suppliers ORDER BY name COLLATE NOCASE ASC")
  fun observeSuppliersWithWeighings(): Flow<List<SupplierWithWeighings>>

  @Transaction
  @Query("SELECT * FROM saved_weighings ORDER BY createdAt DESC")
  fun observeAllWeighingsWithSupplier(): Flow<List<WeighingWithSupplier>>

  @Transaction
  @Query(
    "SELECT * FROM saved_weighings WHERE createdAt >= :startMillis AND createdAt <= :endMillis ORDER BY createdAt DESC"
  )
  fun observeWeighingsByDateRange(
    startMillis: Long,
    endMillis: Long,
  ): Flow<List<WeighingWithSupplier>>

  @Query("SELECT * FROM suppliers WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
  suspend fun findSupplierByName(name: String): SupplierEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertSupplier(supplier: SupplierEntity): Long

  @Query("DELETE FROM suppliers WHERE id = :supplierId")
  suspend fun deleteSupplierById(supplierId: Long)

  @Insert
  suspend fun insertWeighing(weighing: SavedWeighingEntity): Long

  @Query("DELETE FROM saved_weighings WHERE id = :weighingId")
  suspend fun deleteWeighingById(weighingId: Long)

  @Query("DELETE FROM saved_weighings WHERE supplierId = :supplierId")
  suspend fun clearWeighingsForSupplier(supplierId: Long)
}
