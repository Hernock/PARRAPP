package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.SupplierWithWeighings
import com.example.model.UnicodeReportStyle
import com.example.model.WeighingCalculator
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ScaleDigitGreen
import com.example.ui.theme.ScalePanelBorder
import com.example.ui.theme.ScalePanelDark

@Composable
fun SupplierSelectorCard(
  suppliers: List<SupplierWithWeighings>,
  selectedSupplierId: Long?,
  productNameInput: String,
  onProductNameChanged: (String) -> Unit,
  onSelectSupplier: (Long?) -> Unit,
  onCreateNewSupplierClick: () -> Unit,
  onOpenReportForSupplier: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedSupplier = suppliers.firstOrNull { it.supplier.id == selectedSupplierId }

  ElevatedCard(
    modifier = modifier.fillMaxWidth().testTag("supplier_selector_card"),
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
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Storefront,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.size(20.dp),
            )
          }
          Column {
            Text(
              text = stringResource(R.string.section_supplier_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = selectedSupplier?.let {
                "${it.weighings.size} pesagem(ns) • ${WeighingCalculator.formatKg(it.totalNetKg)}"
              } ?: stringResource(R.string.supplier_none_selected),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (selectedSupplier != null && selectedSupplier.weighings.isNotEmpty()) {
          TextButton(
            onClick = { onOpenReportForSupplier(selectedSupplier.supplier.id) },
            modifier = Modifier.testTag("quick_open_report_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Description,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Relatório")
          }
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilterChip(
          selected = false,
          onClick = onCreateNewSupplierClick,
          label = { Text(stringResource(R.string.action_new_supplier)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          modifier = Modifier.testTag("chip_new_supplier"),
        )

        suppliers.forEach { item ->
          val isSelected = item.supplier.id == selectedSupplierId
          FilterChip(
            selected = isSelected,
            onClick = {
              onSelectSupplier(if (isSelected) null else item.supplier.id)
            },
            label = {
              Text(
                text = if (item.weighings.isNotEmpty()) {
                  "${item.supplier.name} (${item.weighings.size})"
                } else {
                  item.supplier.name
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            modifier = Modifier.testTag("chip_supplier_${item.supplier.id}"),
          )
        }
      }

      OutlinedTextField(
        value = productNameInput,
        onValueChange = onProductNameChanged,
        modifier = Modifier.fillMaxWidth().testTag("product_name_input"),
        label = { Text(stringResource(R.string.label_product_optional)) },
        placeholder = { Text(stringResource(R.string.hint_product_optional)) },
        trailingIcon = {
          if (productNameInput.isNotEmpty()) {
            IconButton(onClick = { onProductNameChanged("") }) {
              Icon(
                imageVector = Icons.Rounded.Clear,
                contentDescription = stringResource(R.string.cd_clear_field),
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(
          capitalization = KeyboardCapitalization.Words,
          imeAction = ImeAction.Next,
        ),
      )
    }
  }
}

@Composable
fun SuppliersListPane(
  suppliers: List<SupplierWithWeighings>,
  onAddNewSupplierClick: () -> Unit,
  onGenerateReport: (Long) -> Unit,
  onDeleteWeighing: (Long) -> Unit,
  onClearSupplierWeighings: (Long) -> Unit,
  onDeleteSupplier: (Long) -> Unit,
  modifier: Modifier = Modifier,
  footer: @Composable () -> Unit = {},
) {
  var pendingDeleteSupplier by remember { mutableStateOf<SupplierWithWeighings?>(null) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "suppliers_header", contentType = "header") {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
        Text(
          text = "Fornecedores Salvos",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "${suppliers.size} fornecedor(es) cadastrado(s)",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Button(
        onClick = onAddNewSupplierClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("add_supplier_button"),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = stringResource(R.string.action_new_supplier),
          style = MaterialTheme.typography.labelMedium,
          maxLines = 1,
        )
      }
    }
    }

    if (suppliers.isEmpty()) {
      item(key = "suppliers_empty", contentType = "empty") {
      ElevatedCard(
        modifier = Modifier.fillMaxWidth().testTag("suppliers_empty_card"),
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
              imageVector = Icons.Rounded.Business,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(28.dp),
            )
          }
          Text(
            text = stringResource(R.string.suppliers_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.suppliers_empty_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      }
    } else {
      items(
        items = suppliers,
        key = { it.supplier.id },
        contentType = { "supplier_card" },
      ) { supplierData ->
        SupplierDetailCard(
          supplierData = supplierData,
          onGenerateReport = { onGenerateReport(supplierData.supplier.id) },
          onDeleteWeighing = onDeleteWeighing,
          onClearWeighings = { onClearSupplierWeighings(supplierData.supplier.id) },
          onRequestDeleteSupplier = { pendingDeleteSupplier = supplierData },
        )
      }
    }

    item(key = "suppliers_footer", contentType = "footer") {
      Column {
        footer()
        Spacer(modifier = Modifier.size(16.dp))
      }
    }
  }

  pendingDeleteSupplier?.let { target ->
    AlertDialog(
      onDismissRequest = { pendingDeleteSupplier = null },
      title = { Text("Excluir fornecedor?") },
      text = {
        Text(
          "Remover \"${target.supplier.name}\" e todas as ${target.weighings.size} pesagem(ns) salvas?"
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteSupplier(target.supplier.id)
            pendingDeleteSupplier = null
          },
          modifier = Modifier.testTag("confirm_delete_supplier_button"),
        ) {
          Text("Excluir", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteSupplier = null }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    )
  }
}

@Composable
private fun SupplierDetailCard(
  supplierData: SupplierWithWeighings,
  onGenerateReport: () -> Unit,
  onDeleteWeighing: (Long) -> Unit,
  onClearWeighings: () -> Unit,
  onRequestDeleteSupplier: () -> Unit,
) {
  var expanded by remember { mutableStateOf(true) }
  val sortedWeighings = remember(supplierData.weighings, expanded) {
    if (expanded) supplierData.sortedWeighings else emptyList()
  }
  val summaryStats = remember(supplierData.weighings) {
    var boxes = 0
    var packs = 0
    var gross = 0.0
    var tare = 0.0
    var net = 0.0
    for (w in supplierData.weighings) {
      boxes += w.boxCount
      packs += w.packagingCount
      gross += w.grossWeightKg
      tare += w.totalTareKg
      net += w.netWeightKg
    }
    Triple(boxes to packs, gross to tare, net)
  }
  val totalBoxes = summaryStats.first.first
  val totalPackaging = summaryStats.first.second
  val totalGrossKg = summaryStats.second.first
  val totalTareKg = summaryStats.second.second
  val totalNetKg = summaryStats.third

  ElevatedCard(
    modifier = Modifier.fillMaxWidth().testTag("supplier_card_${supplierData.supplier.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = supplierData.supplier.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${supplierData.weighings.size} pesagem(ns) • $totalBoxes cx • $totalPackaging emb",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = onRequestDeleteSupplier,
          modifier = Modifier.testTag("delete_supplier_${supplierData.supplier.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = stringResource(R.string.cd_delete_supplier),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (supplierData.weighings.isNotEmpty()) {
          IconButton(onClick = { expanded = !expanded }) {
            Icon(
              imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = stringResource(R.string.cd_expand_supplier),
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Líquido Acumulado",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = "Bruto ${WeighingCalculator.formatKg(totalGrossKg)} • Taras -${WeighingCalculator.formatKg(totalTareKg)}",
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
      }

      if (supplierData.weighings.isEmpty()) {
        Text(
          text = stringResource(R.string.supplier_no_weighings),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onGenerateReport,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("generate_report_${supplierData.supplier.id}"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Description,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.action_generate_report))
          }

          OutlinedButton(
            onClick = onClearWeighings,
            modifier = Modifier.minimumInteractiveComponentSize(),
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(text = "Zerar")
          }
        }

        AnimatedVisibility(visible = expanded) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            sortedWeighings.forEachIndexed { idx, item ->
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    val label = if (item.productName.isNotBlank()) {
                      item.productName
                    } else {
                      "Pesagem #${sortedWeighings.size - idx}"
                    }
                    Text(
                      text = "$label • ${WeighingCalculator.formatDayTime(item.createdAt)}",
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "Bruto ${WeighingCalculator.formatKg(item.grossWeightKg)} • ${item.boxCount} cx (${item.boxTareUnitDisplay}) • ${item.packagingCount} emb (${item.packagingTareUnitDisplay})",
                      fontFamily = JetBrainsMonoFamily,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Text(
                    text = WeighingCalculator.formatKg(item.netWeightKg),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 6.dp),
                  )
                  IconButton(
                    onClick = { onDeleteWeighing(item.id) },
                    modifier = Modifier.testTag("delete_weighing_${item.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.DeleteOutline,
                      contentDescription = stringResource(R.string.cd_delete_weighing),
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SupplierNameDialog(
  title: String,
  confirmLabel: String,
  existingSuppliers: List<SupplierWithWeighings>,
  showExistingPicker: Boolean,
  onDismiss: () -> Unit,
  onSelectExisting: (Long) -> Unit,
  onConfirmNewName: (String) -> Unit,
) {
  var name by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (showExistingPicker && existingSuppliers.isNotEmpty()) {
          Text(
            text = "Escolha um fornecedor cadastrado:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Column(
            modifier = Modifier.heightIn(max = 180.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            existingSuppliers.forEach { supplierItem ->
              OutlinedButton(
                onClick = { onSelectExisting(supplierItem.supplier.id) },
                modifier = Modifier.fillMaxWidth().testTag("pick_supplier_${supplierItem.supplier.id}"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(supplierItem.supplier.name)
                  Text(
                    text = "${supplierItem.weighings.size} pes.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
          HorizontalDivider()
          Text(
            text = "Ou cadastre um novo fornecedor:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        OutlinedTextField(
          value = name,
          onValueChange = { name = it.take(50) },
          modifier = Modifier.fillMaxWidth().testTag("dialog_supplier_name_input"),
          label = { Text(stringResource(R.string.label_supplier_name)) },
          placeholder = { Text(stringResource(R.string.hint_supplier_name)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
          ),
          keyboardActions = KeyboardActions(
            onDone = {
              if (name.trim().isNotEmpty()) onConfirmNewName(name.trim())
            },
          ),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirmNewName(name.trim()) },
        enabled = name.trim().isNotEmpty(),
        modifier = Modifier.testTag("dialog_supplier_confirm_button"),
      ) {
        Text(confirmLabel)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.action_cancel))
      }
    },
  )
}

@Composable
fun UnicodeReportDialog(
  supplierName: String,
  reportText: String,
  reportStyle: UnicodeReportStyle,
  onStyleChanged: (UnicodeReportStyle) -> Unit,
  onCopyReport: (String) -> Unit,
  onShareReport: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 24.dp)
        .testTag("unicode_report_dialog"),
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.report_dialog_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = supplierName,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Clear,
              contentDescription = stringResource(R.string.action_close),
            )
          }
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = reportStyle == UnicodeReportStyle.WHATSAPP_DETAILED,
            onClick = { onStyleChanged(UnicodeReportStyle.WHATSAPP_DETAILED) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.testTag("report_style_detailed"),
          ) {
            Text(stringResource(R.string.report_style_detailed), maxLines = 1)
          }
          SegmentedButton(
            selected = reportStyle == UnicodeReportStyle.WHATSAPP_SUMMARY,
            onClick = { onStyleChanged(UnicodeReportStyle.WHATSAPP_SUMMARY) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.testTag("report_style_summary"),
          ) {
            Text(stringResource(R.string.report_style_summary), maxLines = 1)
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ScalePanelDark,
          border = BorderStroke(1.dp, ScalePanelBorder),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 180.dp, max = 360.dp),
        ) {
          Box(
            modifier = Modifier
              .verticalScroll(rememberScrollState())
              .horizontalScroll(rememberScrollState())
              .padding(14.dp),
          ) {
            Text(
              text = reportText,
              fontFamily = JetBrainsMonoFamily,
              fontSize = 12.sp,
              lineHeight = 18.sp,
              color = ScaleDigitGreen,
              modifier = Modifier.testTag("unicode_report_text"),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = { onShareReport(reportText) },
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("share_report_button"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Share,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("WhatsApp", maxLines = 1)
          }

          Button(
            onClick = { onCopyReport(reportText) },
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("copy_report_button"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_copy_report), maxLines = 1)
          }
        }
      }
    }
  }
}
