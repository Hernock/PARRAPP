package com.example.data

import androidx.compose.runtime.Immutable
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Immutable
@Entity(tableName = "suppliers")
data class SupplierEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "saved_weighings",
  foreignKeys = [
    ForeignKey(
      entity = SupplierEntity::class,
      parentColumns = ["id"],
      childColumns = ["supplierId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [
    Index(value = ["supplierId"]),
    Index(value = ["createdAt"]),
  ],
)
@Immutable
data class SavedWeighingEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val supplierId: Long,
  val productName: String = "",
  val grossWeightKg: Double,
  val boxTareUnitDisplay: String,
  val boxCount: Int,
  val totalBoxTareKg: Double,
  val packagingTareUnitDisplay: String,
  val packagingCount: Int,
  val totalPackagingTareKg: Double,
  val totalTareKg: Double,
  val netWeightKg: Double,
  val createdAt: Long = System.currentTimeMillis(),
)

@Immutable
data class SupplierWithWeighings(
  @Embedded val supplier: SupplierEntity,
  @Relation(
    parentColumn = "id",
    entityColumn = "supplierId",
  )
  val weighings: List<SavedWeighingEntity>,
) {
  val sortedWeighings: List<SavedWeighingEntity>
    get() = weighings.sortedByDescending { it.createdAt }

  val totalNetKg: Double
    get() = weighings.sumOf { it.netWeightKg }

  val totalGrossKg: Double
    get() = weighings.sumOf { it.grossWeightKg }

  val totalTareKg: Double
    get() = weighings.sumOf { it.totalTareKg }

  val totalBoxTareKg: Double
    get() = weighings.sumOf { it.totalBoxTareKg }

  val totalPackagingTareKg: Double
    get() = weighings.sumOf { it.totalPackagingTareKg }

  val totalBoxes: Int
    get() = weighings.sumOf { it.boxCount }

  val totalPackaging: Int
    get() = weighings.sumOf { it.packagingCount }
}

@Immutable
data class WeighingWithSupplier(
  @Embedded val weighing: SavedWeighingEntity,
  @Relation(
    parentColumn = "supplierId",
    entityColumn = "id",
  )
  val supplier: SupplierEntity,
)

