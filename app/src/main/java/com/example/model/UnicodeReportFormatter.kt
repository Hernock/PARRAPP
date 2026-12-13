package com.example.model

import com.example.data.SupplierWithWeighings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class UnicodeReportStyle {
  WHATSAPP_DETAILED,
  WHATSAPP_SUMMARY,
}

object UnicodeReportFormatter {

  private val ptBrLocale = Locale.forLanguageTag("pt-BR")

  fun formatSupplierReport(
    supplierData: SupplierWithWeighings,
    style: UnicodeReportStyle = UnicodeReportStyle.WHATSAPP_DETAILED,
    generatedAtMillis: Long = System.currentTimeMillis(),
  ): String {
    return when (style) {
      UnicodeReportStyle.WHATSAPP_DETAILED ->
        formatWhatsAppReport(supplierData, includeItems = true, generatedAtMillis = generatedAtMillis)
      UnicodeReportStyle.WHATSAPP_SUMMARY ->
        formatWhatsAppReport(supplierData, includeItems = false, generatedAtMillis = generatedAtMillis)
    }
  }

  private fun formatWhatsAppReport(
    supplierData: SupplierWithWeighings,
    includeItems: Boolean,
    generatedAtMillis: Long,
  ): String {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy • HH:mm", ptBrLocale)
    val timeFormat = SimpleDateFormat("HH:mm", ptBrLocale)
    val weighingsAsc = supplierData.weighings.sortedBy { it.createdAt }
    val divider = "━━━━━━━━━━━━━━━━━━━━━━"

    val netYieldPct = if (supplierData.totalGrossKg > 0.0) {
      (supplierData.totalNetKg / supplierData.totalGrossKg) * 100.0
    } else {
      0.0
    }

    val sb = StringBuilder()
    sb.appendLine("⚖️ *RELATÓRIO DE RECEBIMENTO*")
    sb.appendLine(divider)
    sb.appendLine("🏢 *Fornecedor:* ${supplierData.supplier.name}")
    sb.appendLine("📅 *Data:* ${dateFormat.format(Date(generatedAtMillis))}")
    sb.appendLine("📋 *Pesagens:* ${weighingsAsc.size}")

    if (includeItems && weighingsAsc.isNotEmpty()) {
      weighingsAsc.forEachIndexed { index, item ->
        sb.appendLine()
        val timeStr = timeFormat.format(Date(item.createdAt))
        val titleSuffix = if (item.productName.isNotBlank()) " • ${item.productName}" else ""
        sb.appendLine("*#${index + 1}$titleSuffix* _(${timeStr})_")
        sb.appendLine("├─ Peso Bruto: ${WeighingCalculator.formatKg(item.grossWeightKg)}")
        sb.appendLine(
          "├─ Tara Caixas: -${WeighingCalculator.formatKg(item.totalBoxTareKg)} _(${item.boxCount} × ${item.boxTareUnitDisplay})_"
        )
        sb.appendLine(
          "├─ Tara Embal.: -${WeighingCalculator.formatKg(item.totalPackagingTareKg)} _(${item.packagingCount} × ${item.packagingTareUnitDisplay})_"
        )
        sb.appendLine("└─ *Peso Líquido:* *${WeighingCalculator.formatKg(item.netWeightKg)}* ✅")
      }
    }

    sb.appendLine()
    sb.appendLine(divider)
    sb.appendLine("📊 *RESUMO GERAL*")
    sb.appendLine("• *Bruto Total:* ${WeighingCalculator.formatKg(supplierData.totalGrossKg)}")
    sb.appendLine("• *Taras Totais:* -${WeighingCalculator.formatKg(supplierData.totalTareKg)}")
    sb.appendLine(
      "  ▸ Caixas: ${supplierData.totalBoxes} un (-${WeighingCalculator.formatKg(supplierData.totalBoxTareKg)})"
    )
    sb.appendLine(
      "  ▸ Embalagens: ${supplierData.totalPackaging} un (-${WeighingCalculator.formatKg(supplierData.totalPackagingTareKg)})"
    )
    sb.appendLine("• *Rendimento:* ${String.format(ptBrLocale, "%.1f", netYieldPct)}%")
    sb.appendLine("✅ *LÍQUIDO FINAL: ${WeighingCalculator.formatKg(supplierData.totalNetKg)}*")
    sb.append(divider)

    return sb.toString()
  }
}
