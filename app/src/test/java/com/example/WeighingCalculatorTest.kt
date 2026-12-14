package com.example

import com.example.data.SavedWeighingEntity
import com.example.data.SupplierEntity
import com.example.data.SupplierWeighingStore
import com.example.data.SupplierWithWeighings
import com.example.data.WeighingWithSupplier
import com.example.model.DateFilterPreset
import com.example.model.DateRangeHelper
import com.example.model.UnicodeReportFormatter
import com.example.model.UnicodeReportStyle
import com.example.model.WeightUnit
import com.example.model.WeighingCalculator
import com.example.ui.WeighingViewModel
import java.util.Calendar
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeSupplierWeighingStore : SupplierWeighingStore {
  private var nextSupplierId = 1L
  private var nextWeighingId = 1L
  private val suppliersList = MutableStateFlow<List<SupplierEntity>>(emptyList())
  private val weighingsList = MutableStateFlow<List<SavedWeighingEntity>>(emptyList())

  override val suppliersWithWeighings: Flow<List<SupplierWithWeighings>> =
    suppliersList.map { sups ->
      val currentWeighings = weighingsList.value
      sups.map { sup ->
        SupplierWithWeighings(
          supplier = sup,
          weighings = currentWeighings.filter { it.supplierId == sup.id },
        )
      }
    }

  override val allWeighingsWithSupplier: Flow<List<WeighingWithSupplier>> =
    weighingsList.map { items ->
      val supsById = suppliersList.value.associateBy { it.id }
      items.sortedByDescending { it.createdAt }.mapNotNull { w ->
        supsById[w.supplierId]?.let { sup -> WeighingWithSupplier(w, sup) }
      }
    }

  override fun observeWeighingsByDateRange(
    startMillis: Long,
    endMillis: Long,
  ): Flow<List<WeighingWithSupplier>> =
    weighingsList.map { items ->
      val supsById = suppliersList.value.associateBy { it.id }
      items
        .filter { it.createdAt in startMillis..endMillis }
        .sortedByDescending { it.createdAt }
        .mapNotNull { w -> supsById[w.supplierId]?.let { sup -> WeighingWithSupplier(w, sup) } }
    }

  override suspend fun getOrCreateSupplier(rawName: String): SupplierEntity {
    val clean = rawName.trim()
    val existing = suppliersList.value.firstOrNull { it.name.equals(clean, ignoreCase = true) }
    if (existing != null) return existing
    val created = SupplierEntity(id = nextSupplierId++, name = clean)
    suppliersList.value = suppliersList.value + created
    return created
  }

  override suspend fun saveWeighing(weighing: SavedWeighingEntity): Long {
    val id = nextWeighingId++
    weighingsList.value = weighingsList.value + weighing.copy(id = id)
    return id
  }

  override suspend fun deleteWeighing(weighingId: Long) {
    weighingsList.value = weighingsList.value.filterNot { it.id == weighingId }
  }

  override suspend fun clearSupplierWeighings(supplierId: Long) {
    weighingsList.value = weighingsList.value.filterNot { it.supplierId == supplierId }
  }

  override suspend fun deleteSupplier(supplierId: Long) {
    suppliersList.value = suppliersList.value.filterNot { it.id == supplierId }
    weighingsList.value = weighingsList.value.filterNot { it.supplierId == supplierId }
  }
}

@OptIn(ExperimentalCoroutinesApi::class)
class WeighingCalculatorTest {

  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `calculates net weight accurately with kg boxes and gram packaging`() {
    val result = WeighingCalculator.calculate(
      grossWeightInput = "150,500",
      boxTareInput = "1.25",
      boxTareUnit = WeightUnit.KG,
      boxCountInput = "10",
      packagingTareInput = "25",
      packagingTareUnit = WeightUnit.GRAMS,
      packagingCountInput = "40",
    )

    assertTrue(result.hasGrossInput)
    assertEquals(150.5, result.grossWeightKg, 0.0001)
    assertEquals(12.5, result.totalBoxTareKg, 0.0001)
    assertEquals(1.0, result.totalPackagingTareKg, 0.0001)
    assertEquals(13.5, result.totalTareKg, 0.0001)
    assertEquals(137.0, result.netWeightKg, 0.0001)
    assertFalse(result.isNegativeNetWeight)
  }

  @Test
  fun `flags negative net weight when tares exceed gross weight`() {
    val result = WeighingCalculator.calculate(
      grossWeightInput = "5,000",
      boxTareInput = "2,000",
      boxTareUnit = WeightUnit.KG,
      boxCountInput = "3",
      packagingTareInput = "500",
      packagingTareUnit = WeightUnit.GRAMS,
      packagingCountInput = "2",
    )

    assertTrue(result.isNegativeNetWeight)
    assertEquals(-2.0, result.netWeightKg, 0.0001)
  }

  @Test
  fun `sanitizes decimal input with comma or dot`() {
    assertEquals("123,456", WeighingCalculator.sanitizeDecimalInput("123.4567", maxDecimals = 3))
    assertEquals("0,5", WeighingCalculator.sanitizeDecimalInput(",5", maxDecimals = 3))
    assertEquals("42,10", WeighingCalculator.sanitizeDecimalInput("42,1,0a", maxDecimals = 3))
  }

  @Test
  fun `viewmodel saves weighing for supplier and formats unicode report`() = runTest {
    val store = FakeSupplierWeighingStore()
    val vm = WeighingViewModel(store)

    vm.onGrossWeightChanged("100")
    vm.onBoxTareChanged("1,5")
    vm.onBoxCountChanged("4")
    vm.onPackagingTareUnitChanged(WeightUnit.GRAMS)
    vm.onPackagingTareChanged("50")
    vm.stepPackagingCount(10)
    vm.onProductNameChanged("Tomate Italiano")

    val calc = vm.uiState.value.calculation
    assertEquals(93.5, calc.netWeightKg, 0.0001)

    var savedName = ""
    vm.saveCurrentWeighingToSupplier(supplierNameIfNew = "Hortifruti Silva") {
      savedName = it
    }
    advanceUntilIdle()

    assertEquals("Hortifruti Silva", savedName)
    val supplierId = vm.uiState.value.selectedSupplierId!!
    val supplierData = SupplierWithWeighings(
      supplier = SupplierEntity(id = supplierId, name = "Hortifruti Silva"),
      weighings = listOf(
        SavedWeighingEntity(
          id = 1L,
          supplierId = supplierId,
          productName = "Tomate Italiano",
          grossWeightKg = 100.0,
          boxTareUnitDisplay = "1,5 kg",
          boxCount = 4,
          totalBoxTareKg = 6.0,
          packagingTareUnitDisplay = "50 g",
          packagingCount = 10,
          totalPackagingTareKg = 0.5,
          totalTareKg = 6.5,
          netWeightKg = 93.5,
        )
      ),
    )

    val detailedReport = UnicodeReportFormatter.formatSupplierReport(
      supplierData = supplierData,
      style = UnicodeReportStyle.WHATSAPP_DETAILED,
      generatedAtMillis = 1765627200000L,
    )
    assertTrue(detailedReport.contains("⚖️ *RELATÓRIO DE RECEBIMENTO*"))
    assertTrue(detailedReport.contains("*Fornecedor:* Hortifruti Silva"))
    assertTrue(detailedReport.contains("*#1 • Tomate Italiano*"))
    assertTrue(detailedReport.contains("*93,500 kg* ✅"))

    val summaryReport = UnicodeReportFormatter.formatSupplierReport(
      supplierData = supplierData,
      style = UnicodeReportStyle.WHATSAPP_SUMMARY,
      generatedAtMillis = 1765627200000L,
    )
    assertFalse(summaryReport.contains("#1"))
    assertTrue(summaryReport.contains("✅ *LÍQUIDO FINAL: 93,500 kg*"))
  }

  @Test
  fun `viewmodel opens and closes supplier report dialog state`() {
    val store = FakeSupplierWeighingStore()
    val vm = WeighingViewModel(store)

    assertNull(vm.uiState.value.reportSupplierId)
    vm.openUnicodeReport(3L)
    assertEquals(3L, vm.uiState.value.reportSupplierId)
    vm.closeUnicodeReport()
    assertNull(vm.uiState.value.reportSupplierId)
  }

  @Test
  fun `tare input rejects dots and commas in grams mode and allows them in kg mode`() {
    val store = FakeSupplierWeighingStore()
    val vm = WeighingViewModel(store)

    // Packaging defaults to GRAMS
    vm.onPackagingTareChanged("25,5")
    assertEquals("255", vm.uiState.value.packagingTareInput)
    vm.onPackagingTareChanged("25.8")
    assertEquals("258", vm.uiState.value.packagingTareInput)

    // Switch packaging to KG -> decimals allowed
    vm.onPackagingTareUnitChanged(WeightUnit.KG)
    vm.onPackagingTareChanged("1.25")
    assertEquals("1,25", vm.uiState.value.packagingTareInput)

    // Switch back to GRAMS -> decimal part stripped cleanly
    vm.onPackagingTareUnitChanged(WeightUnit.GRAMS)
    assertEquals("1", vm.uiState.value.packagingTareInput)

    // Box defaults to KG -> decimals allowed; switching to GRAMS rejects dots/commas
    vm.onBoxTareChanged("1,5")
    assertEquals("1,5", vm.uiState.value.boxTareInput)
    vm.onBoxTareUnitChanged(WeightUnit.GRAMS)
    assertEquals("1", vm.uiState.value.boxTareInput)
    vm.onBoxTareChanged("120,5")
    assertEquals("1205", vm.uiState.value.boxTareInput)
  }

  @Test
  fun `date range helper computes local bounds accurately for presets and utc picker`() {
    val saoPauloTz = TimeZone.getTimeZone("America/Sao_Paulo")
    val refCal = Calendar.getInstance(saoPauloTz).apply {
      set(2026, Calendar.MARCH, 15, 14, 30, 0)
      set(Calendar.MILLISECOND, 0)
    }

    assertNull(DateRangeHelper.rangeForPreset(DateFilterPreset.ALL, refCal.timeInMillis, saoPauloTz))

    val todayRange = DateRangeHelper.rangeForPreset(DateFilterPreset.TODAY, refCal.timeInMillis, saoPauloTz)!!
    val expectedTodayStart = Calendar.getInstance(saoPauloTz).apply {
      set(2026, Calendar.MARCH, 15, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val expectedTodayEnd = Calendar.getInstance(saoPauloTz).apply {
      set(2026, Calendar.MARCH, 15, 23, 59, 59)
      set(Calendar.MILLISECOND, 999)
    }.timeInMillis
    assertEquals(expectedTodayStart, todayRange.first)
    assertEquals(expectedTodayEnd, todayRange.second)

    val yesterdayRange = DateRangeHelper.rangeForPreset(DateFilterPreset.YESTERDAY, refCal.timeInMillis, saoPauloTz)!!
    val expectedYestStart = Calendar.getInstance(saoPauloTz).apply {
      set(2026, Calendar.MARCH, 14, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val expectedYestEnd = Calendar.getInstance(saoPauloTz).apply {
      set(2026, Calendar.MARCH, 14, 23, 59, 59)
      set(Calendar.MILLISECOND, 999)
    }.timeInMillis
    assertEquals(expectedYestStart, yesterdayRange.first)
    assertEquals(expectedYestEnd, yesterdayRange.second)

    val last7Range = DateRangeHelper.rangeForPreset(DateFilterPreset.LAST_7_DAYS, refCal.timeInMillis, saoPauloTz)!!
    val expected7DaysStart = Calendar.getInstance(saoPauloTz).apply {
      set(2026, Calendar.MARCH, 9, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    assertEquals(expected7DaysStart, last7Range.first)
    assertEquals(expectedTodayEnd, last7Range.second)

    // Material3 DatePicker returns midnight UTC for the chosen calendar date
    val utcPickerMillis = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      set(2026, Calendar.MARCH, 10, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val customRange = DateRangeHelper.rangeFromUtcDatePickerMillis(utcPickerMillis, saoPauloTz)
    val expectedCustomStart = Calendar.getInstance(saoPauloTz).apply {
      set(2026, Calendar.MARCH, 10, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val expectedCustomEnd = Calendar.getInstance(saoPauloTz).apply {
      set(2026, Calendar.MARCH, 10, 23, 59, 59)
      set(Calendar.MILLISECOND, 999)
    }.timeInMillis
    assertEquals(expectedCustomStart, customRange.first)
    assertEquals(expectedCustomEnd, customRange.second)
    assertEquals("10/03/2026", DateRangeHelper.formatUtcDateLabel(utcPickerMillis))
  }

  @Test
  fun `viewmodel filters history by custom date and resets to all dates`() = runTest {
    val store = FakeSupplierWeighingStore()
    val supplier = store.getOrCreateSupplier("Fornecedor Central")

    val now = System.currentTimeMillis()
    val tenDaysAgo = now - 10L * 24L * 60L * 60L * 1000L

    store.saveWeighing(
      SavedWeighingEntity(
        supplierId = supplier.id,
        productName = "Batata Hoje",
        grossWeightKg = 50.0,
        boxTareUnitDisplay = "1 kg",
        boxCount = 2,
        totalBoxTareKg = 2.0,
        packagingTareUnitDisplay = "0 g",
        packagingCount = 0,
        totalPackagingTareKg = 0.0,
        totalTareKg = 2.0,
        netWeightKg = 48.0,
        createdAt = now,
      )
    )
    store.saveWeighing(
      SavedWeighingEntity(
        supplierId = supplier.id,
        productName = "Cebola Antiga",
        grossWeightKg = 30.0,
        boxTareUnitDisplay = "1 kg",
        boxCount = 1,
        totalBoxTareKg = 1.0,
        packagingTareUnitDisplay = "0 g",
        packagingCount = 0,
        totalPackagingTareKg = 0.0,
        totalTareKg = 1.0,
        netWeightKg = 29.0,
        createdAt = tenDaysAgo,
      )
    )

    val vm = WeighingViewModel(store)
    val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      vm.allWeighings.collect {}
    }
    advanceUntilIdle()

    assertEquals(2, vm.allWeighings.value.size)

    vm.onHistoryDatePresetSelected(DateFilterPreset.TODAY)
    advanceUntilIdle()
    assertEquals(1, vm.allWeighings.value.size)
    assertEquals("Batata Hoje", vm.allWeighings.value.first().weighing.productName)

    val localOldCal = Calendar.getInstance().apply { timeInMillis = tenDaysAgo }
    val utcOldDateMillis = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      set(
        localOldCal.get(Calendar.YEAR),
        localOldCal.get(Calendar.MONTH),
        localOldCal.get(Calendar.DAY_OF_MONTH),
        0,
        0,
        0,
      )
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    vm.onHistoryCustomDateSelected(utcOldDateMillis)
    advanceUntilIdle()
    assertEquals(DateFilterPreset.CUSTOM_DATE, vm.uiState.value.historyDatePreset)
    assertEquals(1, vm.allWeighings.value.size)
    assertEquals("Cebola Antiga", vm.allWeighings.value.first().weighing.productName)

    vm.onHistoryDatePresetSelected(DateFilterPreset.ALL)
    advanceUntilIdle()
    assertEquals(2, vm.allWeighings.value.size)
    assertNull(vm.uiState.value.historyCustomDateLabel)

    collectJob.cancel()
  }
}
