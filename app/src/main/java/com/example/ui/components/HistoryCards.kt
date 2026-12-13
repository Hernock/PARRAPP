package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SupplierWithWeighings
import com.example.data.WeighingWithSupplier
import com.example.model.DateFilterPreset
import com.example.model.WeighingCalculator
import com.example.ui.theme.BoxTareAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PackagingTareAccent
import java.util.Locale

private data class FilteredHistoryData(
  val items: List<WeighingWithSupplier>,
  val totalNetKg: Double,
  val totalGrossKg: Double,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryPane(
  allWeighings: List<WeighingWithSupplier>,
  suppliers: List<SupplierWithWeighings>,
  totalDatabaseCount: Int,
  searchQuery: String,
  selectedSupplierFilterId: Long?,
  selectedDatePreset: DateFilterPreset,
  customDateUtcMillis: Long?,
  customDateLabel: String?,
  onSearchChanged: (String) -> Unit,
  onSupplierFilterChanged: (Long?) -> Unit,
  onDatePresetSelected: (DateFilterPreset) -> Unit,
  onCustomDateSelected: (Long) -> Unit,
  onGenerateReport: (Long) -> Unit,
  onCopyWeighing: (WeighingWithSupplier) -> Unit,
  onDeleteWeighing: (Long) -> Unit,
  modifier: Modifier = Modifier,
  footer: @Composable () -> Unit = {},
) {
  var showDatePicker by remember { mutableStateOf(false) }

  val suppliersWithWeighings = remember(suppliers) {
    suppliers.filter { it.weighings.isNotEmpty() }
  }

  val filteredData = remember(allWeighings, searchQuery, selectedSupplierFilterId) {
    val locale = Locale.getDefault()
    val q = searchQuery.trim().lowercase(locale)
    val items = ArrayList<WeighingWithSupplier>(allWeighings.size)
    var netSum = 0.0
    var grossSum = 0.0
    for (item in allWeighings) {
      if (selectedSupplierFilterId != null && item.supplier.id != selectedSupplierFilterId) continue
      if (q.isNotEmpty()) {
        val matchesText =
          item.supplier.name.lowercase(locale).contains(q) ||
            item.weighing.productName.lowercase(locale).contains(q) ||
            WeighingCalculator.formatDateShort(item.weighing.createdAt).contains(q)
        if (!matchesText) continue
      }
      items.add(item)
      netSum += item.weighing.netWeightKg
      grossSum += item.weighing.grossWeightKg
    }
    FilteredHistoryData(items = items, totalNetKg = netSum, totalGrossKg = grossSum)
  }

  val filtered = filteredData.items
  val totalNetKg = filteredData.totalNetKg
  val totalGrossKg = filteredData.totalGrossKg
  val hasAnyFilterActive = selectedDatePreset != DateFilterPreset.ALL ||
    selectedSupplierFilterId != null ||
    searchQuery.isNotBlank()

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "history_header", contentType = "header") {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text = "Passagens Anteriores",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Storage,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "Banco local no aparelho • $totalDatabaseCount registro(s)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    }

    if (totalDatabaseCount > 0) {
      item(key = "history_controls", contentType = "controls") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChanged,
        modifier = Modifier.fillMaxWidth().testTag("history_search_input"),
        placeholder = { Text("Buscar fornecedor, mercadoria ou data (dd/mm)...") },
        leadingIcon = {
          Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChanged("") }) {
              Icon(
                imageVector = Icons.Rounded.Clear,
                contentDescription = stringResource(R.string.cd_clear_field),
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
      )

      // Date filter row backed by SQLite range query
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilterChip(
          selected = selectedDatePreset == DateFilterPreset.ALL,
          onClick = { onDatePresetSelected(DateFilterPreset.ALL) },
          label = { Text("Todas as datas") },
          modifier = Modifier.testTag("history_date_all"),
        )
        FilterChip(
          selected = selectedDatePreset == DateFilterPreset.TODAY,
          onClick = { onDatePresetSelected(DateFilterPreset.TODAY) },
          label = { Text("Hoje") },
          modifier = Modifier.testTag("history_date_today"),
        )
        FilterChip(
          selected = selectedDatePreset == DateFilterPreset.YESTERDAY,
          onClick = { onDatePresetSelected(DateFilterPreset.YESTERDAY) },
          label = { Text("Ontem") },
          modifier = Modifier.testTag("history_date_yesterday"),
        )
        FilterChip(
          selected = selectedDatePreset == DateFilterPreset.LAST_7_DAYS,
          onClick = { onDatePresetSelected(DateFilterPreset.LAST_7_DAYS) },
          label = { Text("Últimos 7 dias") },
          modifier = Modifier.testTag("history_date_7days"),
        )
        FilterChip(
          selected = selectedDatePreset == DateFilterPreset.CUSTOM_DATE,
          onClick = { showDatePicker = true },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.CalendarMonth,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          label = {
            Text(
              text = if (selectedDatePreset == DateFilterPreset.CUSTOM_DATE && customDateLabel != null) {
                customDateLabel
              } else {
                "Escolher data"
              }
            )
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
          modifier = Modifier.testTag("history_date_picker_chip"),
        )
      }

      if (suppliersWithWeighings.isNotEmpty()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedSupplierFilterId == null,
            onClick = { onSupplierFilterChanged(null) },
            label = { Text("Todos fornecedores") },
            modifier = Modifier.testTag("history_filter_all"),
          )
          suppliersWithWeighings.forEach { sup ->
            FilterChip(
              selected = selectedSupplierFilterId == sup.supplier.id,
              onClick = {
                onSupplierFilterChanged(
                  if (selectedSupplierFilterId == sup.supplier.id) null else sup.supplier.id
                )
              },
              label = { Text(sup.supplier.name) },
              modifier = Modifier.testTag("history_filter_${sup.supplier.id}"),
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "${filtered.size} pesagem(ns) encontrada(s)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Text(
                text = "Bruto ${WeighingCalculator.formatKg(totalGrossKg)}",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
              )
            }
            Text(
              text = WeighingCalculator.formatKg(totalNetKg),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          if (selectedSupplierFilterId != null && filtered.isNotEmpty()) {
            Button(
              onClick = { onGenerateReport(selectedSupplierFilterId) },
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("history_supplier_report_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Description,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(R.string.action_generate_report), maxLines = 1)
            }
          }
        }
      }
        }
      }
    }

    if (filtered.isEmpty()) {
      item(key = "history_empty", contentType = "empty") {
      ElevatedCard(
        modifier = Modifier.fillMaxWidth().testTag("history_empty_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(56.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(28.dp),
            )
          }
          Text(
            text = if (totalDatabaseCount == 0) {
              "Nenhuma passagem registrada"
            } else {
              "Nenhuma passagem nesta data/busca"
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = if (totalDatabaseCount == 0) {
              "As pesagens salvas na aba Balança ficam armazenadas no banco de dados local do celular para consulta a qualquer momento."
            } else {
              "Tente selecionar outra data, limpar a busca ou escolher outro fornecedor."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (hasAnyFilterActive && totalDatabaseCount > 0) {
            TextButton(
              onClick = {
                onDatePresetSelected(DateFilterPreset.ALL)
                onSupplierFilterChanged(null)
                onSearchChanged("")
              },
              modifier = Modifier.testTag("history_clear_filters_button"),
            ) {
              Text("Mostrar todas as datas")
            }
          }
        }
      }
      }
    } else {
      items(
        items = filtered,
        key = { it.weighing.id },
        contentType = { "weighing_card" },
      ) { item ->
        SavedWeighingHistoryCard(
          item = item,
          onGenerateReport = { onGenerateReport(item.supplier.id) },
          onCopyWeighing = { onCopyWeighing(item) },
          onDeleteWeighing = { onDeleteWeighing(item.weighing.id) },
        )
      }
    }

    item(key = "history_footer", contentType = "footer") {
      Column {
        footer()
        Spacer(modifier = Modifier.size(16.dp))
      }
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(
      initialSelectedDateMillis = customDateUtcMillis ?: System.currentTimeMillis(),
    )
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let(onCustomDateSelected)
            showDatePicker = false
          },
          enabled = datePickerState.selectedDateMillis != null,
          modifier = Modifier.testTag("date_picker_confirm_button"),
        ) {
          Text(stringResource(R.string.action_confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }
}

@Composable
private fun SavedWeighingHistoryCard(
  item: WeighingWithSupplier,
  onGenerateReport: () -> Unit,
  onCopyWeighing: () -> Unit,
  onDeleteWeighing: () -> Unit,
) {
  val w = item.weighing
  val formattedDateTime = remember(w.createdAt) { WeighingCalculator.formatDateTime(w.createdAt) }

  ElevatedCard(
    modifier = Modifier.fillMaxWidth().testTag("history_card_${w.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Text(
                text = item.supplier.name,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
            Text(
              text = formattedDateTime,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          if (w.productName.isNotBlank()) {
            Text(
              text = w.productName,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        IconButton(
          onClick = onDeleteWeighing,
          modifier = Modifier.testTag("history_delete_${w.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = stringResource(R.string.cd_delete_weighing),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Peso Bruto", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              text = WeighingCalculator.formatKg(w.grossWeightKg),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.SemiBold,
              style = MaterialTheme.typography.bodySmall,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Caixas (${w.boxCount} × ${w.boxTareUnitDisplay})",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "-${WeighingCalculator.formatKg(w.totalBoxTareKg)}",
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.SemiBold,
              style = MaterialTheme.typography.bodySmall,
              color = BoxTareAccent,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Embalagens (${w.packagingCount} × ${w.packagingTareUnitDisplay})",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "-${WeighingCalculator.formatKg(w.totalPackagingTareKg)}",
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.SemiBold,
              style = MaterialTheme.typography.bodySmall,
              color = PackagingTareAccent,
            )
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Peso Líquido",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = WeighingCalculator.formatKg(w.netWeightKg),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onCopyWeighing,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("history_copy_${w.id}"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Copiar", maxLines = 1)
        }

        Button(
          onClick = onGenerateReport,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("history_report_${w.id}"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Description,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_generate_report),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}
