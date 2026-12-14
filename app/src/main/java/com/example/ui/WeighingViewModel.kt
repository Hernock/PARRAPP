package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SavedWeighingEntity
import com.example.data.SupplierWeighingStore
import com.example.data.SupplierWithWeighings
import com.example.data.WeighingWithSupplier
import com.example.model.AppTab
import com.example.model.DateFilterPreset
import com.example.model.DateRangeHelper
import com.example.model.UnicodeReportFormatter
import com.example.model.UnicodeReportStyle
import com.example.model.WeightUnit
import com.example.model.WeighingCalculator
import com.example.model.WeighingUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeighingViewModel(
  private val repository: SupplierWeighingStore,
) : ViewModel() {

  private val _uiState = MutableStateFlow(WeighingUiState())
  val uiState: StateFlow<WeighingUiState> = _uiState.asStateFlow()

  val suppliers: StateFlow<List<SupplierWithWeighings>> =
    repository.suppliersWithWeighings.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = emptyList(),
    )

  @OptIn(ExperimentalCoroutinesApi::class)
  val allWeighings: StateFlow<List<WeighingWithSupplier>> =
    _uiState
      .map { it.historyDateStartMillis to it.historyDateEndMillis }
      .distinctUntilChanged()
      .flatMapLatest { (start, end) ->
        if (start != null && end != null) {
          repository.observeWeighingsByDateRange(startMillis = start, endMillis = end)
        } else {
          repository.allWeighingsWithSupplier
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList(),
      )

  fun onTabSelected(tab: AppTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun onHistorySearchChanged(query: String) {
    _uiState.update { it.copy(historySearchQuery = query.take(60)) }
  }

  fun onHistorySupplierFilterChanged(supplierId: Long?) {
    _uiState.update { it.copy(historySupplierFilterId = supplierId) }
  }

  fun onHistoryDatePresetSelected(preset: DateFilterPreset) {
    val range = DateRangeHelper.rangeForPreset(preset)
    _uiState.update {
      it.copy(
        historyDatePreset = preset,
        historyDateStartMillis = range?.first,
        historyDateEndMillis = range?.second,
        historyCustomDateUtcMillis = if (preset == DateFilterPreset.CUSTOM_DATE) it.historyCustomDateUtcMillis else null,
        historyCustomDateLabel = if (preset == DateFilterPreset.CUSTOM_DATE) it.historyCustomDateLabel else null,
      )
    }
  }

  fun onHistoryCustomDateSelected(utcMillis: Long) {
    val (start, end) = DateRangeHelper.rangeFromUtcDatePickerMillis(utcMillis)
    val label = DateRangeHelper.formatUtcDateLabel(utcMillis)
    _uiState.update {
      it.copy(
        historyDatePreset = DateFilterPreset.CUSTOM_DATE,
        historyDateStartMillis = start,
        historyDateEndMillis = end,
        historyCustomDateUtcMillis = utcMillis,
        historyCustomDateLabel = label,
      )
    }
  }

  fun onGrossWeightChanged(raw: String) {
    val sanitized = WeighingCalculator.sanitizeDecimalInput(raw, maxDecimals = 3)
    _uiState.update { it.copy(grossWeightInput = sanitized).withRecalculated() }
  }

  fun onBoxTareChanged(raw: String) {
    val sanitized = if (_uiState.value.boxTareUnit == WeightUnit.KG) {
      WeighingCalculator.sanitizeDecimalInput(raw, maxDecimals = 3)
    } else {
      WeighingCalculator.sanitizeIntegerInput(raw, maxDigits = 6)
    }
    _uiState.update { it.copy(boxTareInput = sanitized).withRecalculated() }
  }

  fun onBoxTareUnitChanged(unit: WeightUnit) {
    _uiState.update { state ->
      val updatedInput = if (unit == WeightUnit.GRAMS && (state.boxTareInput.contains(',') || state.boxTareInput.contains('.'))) {
        WeighingCalculator.sanitizeIntegerInput(
          state.boxTareInput.substringBefore(',').substringBefore('.'),
          maxDigits = 6,
        )
      } else {
        state.boxTareInput
      }
      state.copy(boxTareUnit = unit, boxTareInput = updatedInput).withRecalculated()
    }
  }

  fun onBoxCountChanged(raw: String) {
    val sanitized = WeighingCalculator.sanitizeIntegerInput(raw)
    _uiState.update { it.copy(boxCountInput = sanitized).withRecalculated() }
  }

  fun stepBoxCount(delta: Int) {
    _uiState.update { state ->
      val current = WeighingCalculator.parseCount(state.boxCountInput)
      val next = (current + delta).coerceIn(0, 99999)
      state.copy(boxCountInput = if (next == 0) "" else next.toString()).withRecalculated()
    }
  }

  fun onPackagingTareChanged(raw: String) {
    val sanitized = if (_uiState.value.packagingTareUnit == WeightUnit.KG) {
      WeighingCalculator.sanitizeDecimalInput(raw, maxDecimals = 3)
    } else {
      WeighingCalculator.sanitizeIntegerInput(raw, maxDigits = 6)
    }
    _uiState.update { it.copy(packagingTareInput = sanitized).withRecalculated() }
  }

  fun onPackagingTareUnitChanged(unit: WeightUnit) {
    _uiState.update { state ->
      val updatedInput = if (unit == WeightUnit.GRAMS && (state.packagingTareInput.contains(',') || state.packagingTareInput.contains('.'))) {
        WeighingCalculator.sanitizeIntegerInput(
          state.packagingTareInput.substringBefore(',').substringBefore('.'),
          maxDigits = 6,
        )
      } else {
        state.packagingTareInput
      }
      state.copy(packagingTareUnit = unit, packagingTareInput = updatedInput).withRecalculated()
    }
  }

  fun onPackagingCountChanged(raw: String) {
    val sanitized = WeighingCalculator.sanitizeIntegerInput(raw)
    _uiState.update { it.copy(packagingCountInput = sanitized).withRecalculated() }
  }

  fun stepPackagingCount(delta: Int) {
    _uiState.update { state ->
      val current = WeighingCalculator.parseCount(state.packagingCountInput)
      val next = (current + delta).coerceIn(0, 99999)
      state.copy(packagingCountInput = if (next == 0) "" else next.toString()).withRecalculated()
    }
  }

  fun onProductNameChanged(raw: String) {
    _uiState.update { it.copy(productNameInput = raw.take(60)) }
  }

  fun selectSupplier(supplierId: Long?) {
    _uiState.update { it.copy(selectedSupplierId = supplierId) }
  }

  fun clearAllInputs() {
    _uiState.update { state ->
      state.copy(
        grossWeightInput = "",
        boxTareInput = "",
        boxCountInput = "",
        packagingTareInput = "",
        packagingCountInput = "",
        productNameInput = "",
      ).withRecalculated()
    }
  }

  fun clearGrossOnly() {
    _uiState.update { it.copy(grossWeightInput = "").withRecalculated() }
  }

  fun createSupplier(name: String, onCreated: (Long) -> Unit = {}) {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return
    viewModelScope.launch {
      val supplier = repository.getOrCreateSupplier(trimmed)
      _uiState.update { it.copy(selectedSupplierId = supplier.id) }
      onCreated(supplier.id)
    }
  }

  fun saveCurrentWeighingToSupplier(
    supplierNameIfNew: String? = null,
    explicitSupplierId: Long? = null,
    onSaved: (supplierName: String) -> Unit = {},
  ) {
    val state = _uiState.value
    val calc = state.calculation
    if (!calc.hasGrossInput || calc.netWeightKg <= 0.0) return

    val boxUnitVal = WeighingCalculator.parseDecimal(state.boxTareInput) ?: 0.0
    val packUnitVal = WeighingCalculator.parseDecimal(state.packagingTareInput) ?: 0.0

    viewModelScope.launch {
      val resolvedSupplierId: Long
      val resolvedSupplierName: String

      if (!supplierNameIfNew.isNullOrBlank()) {
        val created = repository.getOrCreateSupplier(supplierNameIfNew)
        resolvedSupplierId = created.id
        resolvedSupplierName = created.name
      } else {
        val targetId = explicitSupplierId ?: state.selectedSupplierId ?: return@launch
        val existing = suppliers.value.firstOrNull { it.supplier.id == targetId } ?: return@launch
        resolvedSupplierId = existing.supplier.id
        resolvedSupplierName = existing.supplier.name
      }

      val entity = SavedWeighingEntity(
        supplierId = resolvedSupplierId,
        productName = state.productNameInput.trim(),
        grossWeightKg = calc.grossWeightKg,
        boxTareUnitDisplay = WeighingCalculator.formatUnitValue(boxUnitVal, state.boxTareUnit),
        boxCount = calc.boxCount,
        totalBoxTareKg = calc.totalBoxTareKg,
        packagingTareUnitDisplay = WeighingCalculator.formatUnitValue(packUnitVal, state.packagingTareUnit),
        packagingCount = calc.packagingCount,
        totalPackagingTareKg = calc.totalPackagingTareKg,
        totalTareKg = calc.totalTareKg,
        netWeightKg = calc.netWeightKg,
      )
      repository.saveWeighing(entity)
      _uiState.update { it.copy(selectedSupplierId = resolvedSupplierId) }
      onSaved(resolvedSupplierName)
    }
  }

  fun deleteWeighing(weighingId: Long) {
    viewModelScope.launch {
      repository.deleteWeighing(weighingId)
    }
  }

  fun clearSupplierWeighings(supplierId: Long) {
    viewModelScope.launch {
      repository.clearSupplierWeighings(supplierId)
    }
  }

  fun deleteSupplier(supplierId: Long) {
    viewModelScope.launch {
      repository.deleteSupplier(supplierId)
      _uiState.update { state ->
        state.copy(
          selectedSupplierId = if (state.selectedSupplierId == supplierId) null else state.selectedSupplierId,
          reportSupplierId = if (state.reportSupplierId == supplierId) null else state.reportSupplierId,
          historySupplierFilterId = if (state.historySupplierFilterId == supplierId) null else state.historySupplierFilterId,
        )
      }
    }
  }

  fun openUnicodeReport(supplierId: Long) {
    _uiState.update { it.copy(reportSupplierId = supplierId) }
  }

  fun closeUnicodeReport() {
    _uiState.update { it.copy(reportSupplierId = null) }
  }

  fun onReportStyleChanged(style: UnicodeReportStyle) {
    _uiState.update { it.copy(reportStyle = style) }
  }

  fun buildSingleSummaryText(supplierName: String? = null): String {
    val state = _uiState.value
    val calc = state.calculation
    val boxUnitVal = WeighingCalculator.parseDecimal(state.boxTareInput) ?: 0.0
    val packUnitVal = WeighingCalculator.parseDecimal(state.packagingTareInput) ?: 0.0

    return buildString {
      appendLine("⚖️ *RESUMO DA PESAGEM*")
      appendLine("━━━━━━━━━━━━━━━━━━━━━━")
      if (!supplierName.isNullOrBlank()) {
        appendLine("🏢 *Fornecedor:* $supplierName")
      }
      if (state.productNameInput.isNotBlank()) {
        appendLine("📦 *Produto:* ${state.productNameInput.trim()}")
      }
      appendLine("├─ Peso Bruto: ${WeighingCalculator.formatKg(calc.grossWeightKg)}")
      appendLine(
        "├─ Tara Caixas: -${WeighingCalculator.formatKg(calc.totalBoxTareKg)} _(${calc.boxCount} × ${WeighingCalculator.formatUnitValue(boxUnitVal, state.boxTareUnit)})_"
      )
      appendLine(
        "├─ Tara Embal.: -${WeighingCalculator.formatKg(calc.totalPackagingTareKg)} _(${calc.packagingCount} × ${WeighingCalculator.formatUnitValue(packUnitVal, state.packagingTareUnit)})_"
      )
      appendLine("├─ Total Taras: -${WeighingCalculator.formatKg(calc.totalTareKg)}")
      append("└─ *PESO LÍQUIDO:* *${WeighingCalculator.formatKg(calc.netWeightKg)}* ✅")
    }
  }

  fun buildSavedWeighingWhatsAppText(item: WeighingWithSupplier): String {
    val w = item.weighing
    return buildString {
      appendLine("⚖️ *REGISTRO DE PESAGEM*")
      appendLine("━━━━━━━━━━━━━━━━━━━━━━")
      appendLine("🏢 *Fornecedor:* ${item.supplier.name}")
      if (w.productName.isNotBlank()) {
        appendLine("📦 *Produto:* ${w.productName}")
      }
      appendLine("📅 *Data:* ${WeighingCalculator.formatDateTime(w.createdAt)}")
      appendLine("├─ Peso Bruto: ${WeighingCalculator.formatKg(w.grossWeightKg)}")
      appendLine(
        "├─ Tara Caixas: -${WeighingCalculator.formatKg(w.totalBoxTareKg)} _(${w.boxCount} × ${w.boxTareUnitDisplay})_"
      )
      appendLine(
        "├─ Tara Embal.: -${WeighingCalculator.formatKg(w.totalPackagingTareKg)} _(${w.packagingCount} × ${w.packagingTareUnitDisplay})_"
      )
      appendLine("├─ Total Taras: -${WeighingCalculator.formatKg(w.totalTareKg)}")
      append("└─ *PESO LÍQUIDO:* *${WeighingCalculator.formatKg(w.netWeightKg)}* ✅")
    }
  }

  fun buildSupplierUnicodeReport(supplier: SupplierWithWeighings): String {
    return UnicodeReportFormatter.formatSupplierReport(
      supplierData = supplier,
      style = _uiState.value.reportStyle,
    )
  }
}
