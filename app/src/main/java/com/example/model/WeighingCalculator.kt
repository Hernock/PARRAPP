package com.example.model

import androidx.compose.runtime.Immutable
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

enum class WeightUnit(val label: String, val toKgFactor: Double) {
  KG(label = "kg", toKgFactor = 1.0),
  GRAMS(label = "g", toKgFactor = 0.001),
}

enum class AppTab {
  CALCULATOR,
  HISTORY,
  SUPPLIERS,
}

enum class DateFilterPreset {
  ALL,
  TODAY,
  YESTERDAY,
  LAST_7_DAYS,
  CUSTOM_DATE,
}

@Immutable
data class WeighingCalculation(
  val grossWeightKg: Double,
  val hasGrossInput: Boolean,
  val boxTarePerUnitKg: Double,
  val boxCount: Int,
  val totalBoxTareKg: Double,
  val packagingTarePerUnitKg: Double,
  val packagingCount: Int,
  val totalPackagingTareKg: Double,
  val totalTareKg: Double,
  val netWeightKg: Double,
  val isNegativeNetWeight: Boolean,
  val netRatio: Float,
  val boxTareRatio: Float,
  val packagingTareRatio: Float,
)

@Immutable
data class WeighingUiState(
  val activeTab: AppTab = AppTab.CALCULATOR,
  val grossWeightInput: String = "",
  val boxTareInput: String = "",
  val boxTareUnit: WeightUnit = WeightUnit.KG,
  val boxCountInput: String = "",
  val packagingTareInput: String = "",
  val packagingTareUnit: WeightUnit = WeightUnit.GRAMS,
  val packagingCountInput: String = "",
  val productNameInput: String = "",
  val selectedSupplierId: Long? = null,
  val reportSupplierId: Long? = null,
  val reportStyle: UnicodeReportStyle = UnicodeReportStyle.WHATSAPP_DETAILED,
  val historySearchQuery: String = "",
  val historySupplierFilterId: Long? = null,
  val historyDatePreset: DateFilterPreset = DateFilterPreset.ALL,
  val historyDateStartMillis: Long? = null,
  val historyDateEndMillis: Long? = null,
  val historyCustomDateUtcMillis: Long? = null,
  val historyCustomDateLabel: String? = null,
  val calculation: WeighingCalculation = WeighingCalculator.calculate(
    grossWeightInput = grossWeightInput,
    boxTareInput = boxTareInput,
    boxTareUnit = boxTareUnit,
    boxCountInput = boxCountInput,
    packagingTareInput = packagingTareInput,
    packagingTareUnit = packagingTareUnit,
    packagingCountInput = packagingCountInput,
  ),
) {
  fun withRecalculated(): WeighingUiState = copy(
    calculation = WeighingCalculator.calculate(
      grossWeightInput = grossWeightInput,
      boxTareInput = boxTareInput,
      boxTareUnit = boxTareUnit,
      boxCountInput = boxCountInput,
      packagingTareInput = packagingTareInput,
      packagingTareUnit = packagingTareUnit,
      packagingCountInput = packagingCountInput,
    )
  )

  val hasAnyInput: Boolean
    get() =
      grossWeightInput.isNotEmpty() ||
        boxTareInput.isNotEmpty() ||
        boxCountInput.isNotEmpty() ||
        packagingTareInput.isNotEmpty() ||
        packagingCountInput.isNotEmpty() ||
        productNameInput.isNotEmpty()
}

object WeighingCalculator {

  private val ptBrLocale = Locale.forLanguageTag("pt-BR")

  private val ptBrSymbols = DecimalFormatSymbols(ptBrLocale).apply {
    decimalSeparator = ','
    groupingSeparator = '.'
  }

  private val kgThreeDecimals = object : ThreadLocal<DecimalFormat>() {
    override fun initialValue(): DecimalFormat = DecimalFormat("#,##0.000", ptBrSymbols)
  }

  private val compactDecimal = object : ThreadLocal<DecimalFormat>() {
    override fun initialValue(): DecimalFormat = DecimalFormat("#,##0.###", ptBrSymbols)
  }

  private val percentOneDecimal = object : ThreadLocal<DecimalFormat>() {
    override fun initialValue(): DecimalFormat = DecimalFormat("0.0", ptBrSymbols)
  }

  private val dateShortFormat = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd/MM/yyyy", ptBrLocale)
  }

  private val dateTimeFormat = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd/MM/yyyy • HH:mm", ptBrLocale)
  }

  private val dayTimeFormat = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd/MM • HH:mm", ptBrLocale)
  }

  fun parseDecimal(raw: String): Double? {
    val normalized = raw.trim().replace(',', '.')
    if (normalized.isEmpty() || normalized == ".") return null
    val parsed = normalized.toDoubleOrNull() ?: return null
    return if (parsed.isFinite() && parsed >= 0.0) parsed else null
  }

  fun parseCount(raw: String): Int {
    val digits = raw.trim()
    if (digits.isEmpty()) return 0
    return digits.toIntOrNull()?.coerceAtLeast(0) ?: 0
  }

  fun sanitizeDecimalInput(input: String, maxDecimals: Int = 3): String {
    val cleaned = StringBuilder()
    var hasSeparator = false
    var decimalCount = 0

    for (ch in input) {
      when {
        ch.isDigit() -> {
          if (hasSeparator) {
            if (decimalCount < maxDecimals) {
              cleaned.append(ch)
              decimalCount++
            }
          } else if (cleaned.length < 7) {
            cleaned.append(ch)
          }
        }
        (ch == '.' || ch == ',') && !hasSeparator -> {
          if (cleaned.isEmpty()) {
            cleaned.append('0')
          }
          cleaned.append(',')
          hasSeparator = true
        }
      }
    }
    return cleaned.toString()
  }

  fun sanitizeIntegerInput(input: String, maxDigits: Int = 5): String {
    val digits = input.filter { it.isDigit() }.take(maxDigits)
    return digits.trimStart('0').ifEmpty { if (digits.isNotEmpty()) "0" else "" }
  }

  fun calculate(
    grossWeightInput: String,
    boxTareInput: String,
    boxTareUnit: WeightUnit,
    boxCountInput: String,
    packagingTareInput: String,
    packagingTareUnit: WeightUnit,
    packagingCountInput: String,
  ): WeighingCalculation {
    val parsedGross = parseDecimal(grossWeightInput)
    val grossKg = parsedGross ?: 0.0

    val boxTarePerUnitRaw = parseDecimal(boxTareInput) ?: 0.0
    val boxTarePerUnitKg = boxTarePerUnitRaw * boxTareUnit.toKgFactor
    val boxCount = parseCount(boxCountInput)
    val totalBoxTareKg = boxTarePerUnitKg * boxCount

    val packagingTarePerUnitRaw = parseDecimal(packagingTareInput) ?: 0.0
    val packagingTarePerUnitKg = packagingTarePerUnitRaw * packagingTareUnit.toKgFactor
    val packagingCount = parseCount(packagingCountInput)
    val totalPackagingTareKg = packagingTarePerUnitKg * packagingCount

    val totalTareKg = totalBoxTareKg + totalPackagingTareKg
    val netWeightKg = grossKg - totalTareKg
    val isNegative = parsedGross != null && netWeightKg < -0.00001

    val (netRatio, boxRatio, packagingRatio) =
      if (grossKg > 0.0 && netWeightKg >= 0.0) {
        val net = (netWeightKg / grossKg).toFloat().coerceIn(0f, 1f)
        val box = (totalBoxTareKg / grossKg).toFloat().coerceIn(0f, 1f)
        val pack = (totalPackagingTareKg / grossKg).toFloat().coerceIn(0f, 1f)
        Triple(net, box, pack)
      } else if (grossKg > 0.0) {
        val totalParts = totalBoxTareKg + totalPackagingTareKg
        if (totalParts > 0.0) {
          Triple(
            0f,
            (totalBoxTareKg / totalParts).toFloat().coerceIn(0f, 1f),
            (totalPackagingTareKg / totalParts).toFloat().coerceIn(0f, 1f),
          )
        } else {
          Triple(0f, 0f, 0f)
        }
      } else {
        Triple(0f, 0f, 0f)
      }

    return WeighingCalculation(
      grossWeightKg = grossKg,
      hasGrossInput = parsedGross != null,
      boxTarePerUnitKg = boxTarePerUnitKg,
      boxCount = boxCount,
      totalBoxTareKg = totalBoxTareKg,
      packagingTarePerUnitKg = packagingTarePerUnitKg,
      packagingCount = packagingCount,
      totalPackagingTareKg = totalPackagingTareKg,
      totalTareKg = totalTareKg,
      netWeightKg = if (abs(netWeightKg) < 0.00001) 0.0 else netWeightKg,
      isNegativeNetWeight = isNegative,
      netRatio = netRatio,
      boxTareRatio = boxRatio,
      packagingTareRatio = packagingRatio,
    )
  }

  fun formatKg(valueKg: Double): String {
    val safeValue = if (abs(valueKg) < 0.00001) 0.0 else valueKg
    return "${kgThreeDecimals.get()!!.format(safeValue)} kg"
  }

  fun formatKgNumberOnly(valueKg: Double): String {
    val safeValue = if (abs(valueKg) < 0.00001) 0.0 else valueKg
    return kgThreeDecimals.get()!!.format(safeValue)
  }

  fun formatGrams(valueKg: Double): String {
    val grams = valueKg * 1000.0
    val safeGrams = if (abs(grams) < 0.01) 0.0 else grams
    return "${compactDecimal.get()!!.format(safeGrams)} g"
  }

  fun formatPercent(percent: Double): String {
    val safe = if (abs(percent) < 0.05) 0.0 else percent
    return "${percentOneDecimal.get()!!.format(safe)}%"
  }

  fun formatDateShort(millis: Long): String = dateShortFormat.get()!!.format(Date(millis))

  fun formatDateTime(millis: Long): String = dateTimeFormat.get()!!.format(Date(millis))

  fun formatDayTime(millis: Long): String = dayTimeFormat.get()!!.format(Date(millis))

  fun formatUnitValue(valueRaw: Double, unit: WeightUnit): String {
    val safe = if (abs(valueRaw) < 0.00001) 0.0 else valueRaw
    return "${compactDecimal.get()!!.format(safe)} ${unit.label}"
  }

  fun parseUnitDisplay(display: String): Pair<String, WeightUnit> {
    val trimmed = display.trim()
    val unit = if (trimmed.endsWith(" g", ignoreCase = true) || trimmed == "g") {
      WeightUnit.GRAMS
    } else {
      WeightUnit.KG
    }
    val numericPart = trimmed
      .removeSuffix("kg")
      .removeSuffix("g")
      .trim()
      .replace(".", "")
    val parsed = parseDecimal(numericPart)
    val inputText = if (parsed == null || parsed == 0.0) "" else numericPart
    return inputText to unit
  }
}

object DateRangeHelper {

  private val ptBrLocale = Locale.forLanguageTag("pt-BR")

  fun rangeForPreset(
    preset: DateFilterPreset,
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): Pair<Long, Long>? {
    return when (preset) {
      DateFilterPreset.ALL -> null
      DateFilterPreset.TODAY -> {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        dayBounds(
          year = cal.get(Calendar.YEAR),
          month = cal.get(Calendar.MONTH),
          dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
          timeZone = timeZone,
        )
      }
      DateFilterPreset.YESTERDAY -> {
        val cal = Calendar.getInstance(timeZone).apply {
          timeInMillis = nowMillis
          add(Calendar.DAY_OF_YEAR, -1)
        }
        dayBounds(
          year = cal.get(Calendar.YEAR),
          month = cal.get(Calendar.MONTH),
          dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
          timeZone = timeZone,
        )
      }
      DateFilterPreset.LAST_7_DAYS -> {
        val startCal = Calendar.getInstance(timeZone).apply {
          timeInMillis = nowMillis
          add(Calendar.DAY_OF_YEAR, -6)
          set(Calendar.HOUR_OF_DAY, 0)
          set(Calendar.MINUTE, 0)
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
        }
        val endCal = Calendar.getInstance(timeZone).apply {
          timeInMillis = nowMillis
          set(Calendar.HOUR_OF_DAY, 23)
          set(Calendar.MINUTE, 59)
          set(Calendar.SECOND, 59)
          set(Calendar.MILLISECOND, 999)
        }
        startCal.timeInMillis to endCal.timeInMillis
      }
      DateFilterPreset.CUSTOM_DATE -> null
    }
  }

  fun rangeFromUtcDatePickerMillis(
    utcMillis: Long,
    localTimeZone: TimeZone = TimeZone.getDefault(),
  ): Pair<Long, Long> {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      timeInMillis = utcMillis
    }
    return dayBounds(
      year = utcCal.get(Calendar.YEAR),
      month = utcCal.get(Calendar.MONTH),
      dayOfMonth = utcCal.get(Calendar.DAY_OF_MONTH),
      timeZone = localTimeZone,
    )
  }

  fun formatUtcDateLabel(utcMillis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", ptBrLocale).apply {
      timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(utcMillis))
  }

  private fun dayBounds(
    year: Int,
    month: Int,
    dayOfMonth: Int,
    timeZone: TimeZone,
  ): Pair<Long, Long> {
    val start = Calendar.getInstance(timeZone).apply {
      set(year, month, dayOfMonth, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val end = Calendar.getInstance(timeZone).apply {
      set(year, month, dayOfMonth, 23, 59, 59)
      set(Calendar.MILLISECOND, 999)
    }
    return start.timeInMillis to end.timeInMillis
  }
}
