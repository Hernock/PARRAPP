package com.example.data

import kotlinx.coroutines.flow.Flow

interface SupplierWeighingStore {
  val suppliersWithWeighings: Flow<List<SupplierWithWeighings>>
  val allWeighingsWithSupplier: Flow<List<WeighingWithSupplier>>

  fun observeWeighingsByDateRange(
    startMillis: Long,
    endMillis: Long,
  ): Flow<List<WeighingWithSupplier>>

  suspend fun getOrCreateSupplier(rawName: String): SupplierEntity

  suspend fun saveWeighing(weighing: SavedWeighingEntity): Long

  suspend fun deleteWeighing(weighingId: Long)

  suspend fun clearSupplierWeighings(supplierId: Long)

  suspend fun deleteSupplier(supplierId: Long)
}

class WeighingRepository(private val dao: WeighingDao) : SupplierWeighingStore {

  override val suppliersWithWeighings: Flow<List<SupplierWithWeighings>> =
    dao.observeSuppliersWithWeighings()

  override val allWeighingsWithSupplier: Flow<List<WeighingWithSupplier>> =
    dao.observeAllWeighingsWithSupplier()

  override fun observeWeighingsByDateRange(
    startMillis: Long,
    endMillis: Long,
  ): Flow<List<WeighingWithSupplier>> =
    dao.observeWeighingsByDateRange(startMillis = startMillis, endMillis = endMillis)

  override suspend fun getOrCreateSupplier(rawName: String): SupplierEntity {
    val cleanName = rawName.trim()
    require(cleanName.isNotEmpty()) { "Nome do fornecedor não pode estar vazio." }
    val existing = dao.findSupplierByName(cleanName)
    if (existing != null) return existing
    val id = dao.insertSupplier(SupplierEntity(name = cleanName))
    return SupplierEntity(id = id, name = cleanName)
  }

  override suspend fun saveWeighing(weighing: SavedWeighingEntity): Long {
    return dao.insertWeighing(weighing)
  }

  override suspend fun deleteWeighing(weighingId: Long) {
    dao.deleteWeighingById(weighingId)
  }

  override suspend fun clearSupplierWeighings(supplierId: Long) {
    dao.clearWeighingsForSupplier(supplierId)
  }

  override suspend fun deleteSupplier(supplierId: Long) {
    dao.deleteSupplierById(supplierId)
  }
}
