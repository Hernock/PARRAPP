package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.WeightUnit
import com.example.model.WeighingCalculation
import com.example.model.WeighingCalculator
import com.example.ui.theme.BoxTareAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PackagingTareAccent

@Composable
fun GrossWeightCard(
  grossWeightInput: String,
  onGrossWeightChanged: (String) -> Unit,
  onClearGross: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current

  ElevatedCard(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.MonitorWeight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(20.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.label_gross_weight),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.helper_gross_weight),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      OutlinedTextField(
        value = grossWeightInput,
        onValueChange = onGrossWeightChanged,
        modifier = Modifier.fillMaxWidth().testTag("gross_weight_input"),
        placeholder = {
          Text(
            text = stringResource(R.string.hint_gross_weight),
            fontFamily = JetBrainsMonoFamily,
          )
        },
        textStyle = TextStyle(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 22.sp,
          color = MaterialTheme.colorScheme.onSurface,
        ),
        suffix = {
          Text(
            text = stringResource(R.string.unit_kg),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
        },
        trailingIcon = {
          if (grossWeightInput.isNotEmpty()) {
            IconButton(
              onClick = onClearGross,
              modifier = Modifier.testTag("clear_gross_button"),
            ) {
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
          keyboardType = KeyboardType.Decimal,
          imeAction = ImeAction.Next,
        ),
        keyboardActions = KeyboardActions(
          onNext = { focusManager.moveFocus(FocusDirection.Down) },
        ),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
      )
    }
  }
}

@Composable
fun TareSectionCard(
  title: String,
  icon: ImageVector,
  accentColor: Color,
  tareInput: String,
  tareHint: String,
  tareLabel: String,
  tareUnit: WeightUnit,
  countInput: String,
  countLabel: String,
  totalSectionTareKg: Double,
  tareTestTag: String,
  countTestTag: String,
  unitTagPrefix: String,
  isLastInputSection: Boolean,
  onTareChanged: (String) -> Unit,
  onUnitChanged: (WeightUnit) -> Unit,
  onCountChanged: (String) -> Unit,
  onStepCount: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current

  ElevatedCard(
    modifier = modifier.fillMaxWidth(),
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
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(20.dp),
            )
          }
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (totalSectionTareKg > 0.0) {
            accentColor.copy(alpha = 0.14f)
          } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
          },
        ) {
          Text(
            text = if (totalSectionTareKg > 0.0) {
              "-${WeighingCalculator.formatKg(totalSectionTareKg)}"
            } else {
              "0,000 kg"
            },
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = if (totalSectionTareKg > 0.0) {
              accentColor
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = tareInput,
          onValueChange = onTareChanged,
          modifier = Modifier.weight(1f).testTag(tareTestTag),
          label = { Text(tareLabel) },
          placeholder = {
            Text(text = tareHint, fontFamily = JetBrainsMonoFamily)
          },
          textStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
          ),
          suffix = {
            Text(
              text = tareUnit.label,
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          trailingIcon = {
            if (tareInput.isNotEmpty()) {
              IconButton(onClick = { onTareChanged("") }) {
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
            keyboardType = if (tareUnit == WeightUnit.KG) KeyboardType.Decimal else KeyboardType.Number,
            imeAction = ImeAction.Next,
          ),
          keyboardActions = KeyboardActions(
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
          ),
        )

        UnitTogglePill(
          selectedUnit = tareUnit,
          onUnitSelected = onUnitChanged,
          tagPrefix = unitTagPrefix,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilledTonalIconButton(
          onClick = { onStepCount(-1) },
          enabled = WeighingCalculator.parseCount(countInput) > 0,
          modifier = Modifier
            .size(48.dp)
            .testTag("${countTestTag}_decrement"),
          shape = RoundedCornerShape(12.dp),
          colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
          ),
        ) {
          Icon(
            imageVector = Icons.Rounded.Remove,
            contentDescription = stringResource(R.string.cd_decrement_qty),
          )
        }

        OutlinedTextField(
          value = countInput,
          onValueChange = onCountChanged,
          modifier = Modifier.weight(1f).testTag(countTestTag),
          label = { Text(countLabel) },
          placeholder = {
            Text(
              text = "0",
              fontFamily = JetBrainsMonoFamily,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
            )
          },
          textStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
          ),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = if (isLastInputSection) ImeAction.Done else ImeAction.Next,
          ),
          keyboardActions = KeyboardActions(
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
            onDone = { focusManager.clearFocus() },
          ),
        )

        FilledTonalIconButton(
          onClick = { onStepCount(1) },
          modifier = Modifier
            .size(48.dp)
            .testTag("${countTestTag}_increment"),
          shape = RoundedCornerShape(12.dp),
          colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = accentColor.copy(alpha = 0.16f),
            contentColor = accentColor,
          ),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.cd_increment_qty),
          )
        }
      }
    }
  }
}

@Composable
private fun UnitTogglePill(
  selectedUnit: WeightUnit,
  onUnitSelected: (WeightUnit) -> Unit,
  tagPrefix: String,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(modifier = Modifier.padding(4.dp)) {
      WeightUnit.entries.forEach { unit ->
        val selected = unit == selectedUnit
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
          onClick = { onUnitSelected(unit) },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("${tagPrefix}_unit_${unit.label}"),
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = unit.label,
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = if (selected) {
                MaterialTheme.colorScheme.onPrimary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            )
          }
        }
      }
    }
  }
}

@Composable
fun BreakdownCard(
  calculation: WeighingCalculation,
  boxTareInput: String,
  boxTareUnit: WeightUnit,
  packagingTareInput: String,
  packagingTareUnit: WeightUnit,
  onCopySummary: () -> Unit,
  onSaveToSupplier: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val boxUnitRaw = remember(boxTareInput) { WeighingCalculator.parseDecimal(boxTareInput) ?: 0.0 }
  val packUnitRaw = remember(packagingTareInput) { WeighingCalculator.parseDecimal(packagingTareInput) ?: 0.0 }

  ElevatedCard(
    modifier = modifier.fillMaxWidth().testTag("breakdown_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.ReceiptLong,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = stringResource(R.string.breakdown_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      BreakdownRow(
        label = stringResource(R.string.breakdown_gross),
        detail = null,
        value = WeighingCalculator.formatKg(calculation.grossWeightKg),
        valueColor = MaterialTheme.colorScheme.onSurface,
        dotColor = MaterialTheme.colorScheme.primary,
      )

      BreakdownRow(
        label = stringResource(R.string.breakdown_boxes_tare),
        detail = "${calculation.boxCount} × ${WeighingCalculator.formatUnitValue(boxUnitRaw, boxTareUnit)}",
        value = "- ${WeighingCalculator.formatKg(calculation.totalBoxTareKg)}",
        valueColor = BoxTareAccent,
        dotColor = BoxTareAccent,
      )

      BreakdownRow(
        label = stringResource(R.string.breakdown_packaging_tare),
        detail = "${calculation.packagingCount} × ${WeighingCalculator.formatUnitValue(packUnitRaw, packagingTareUnit)}",
        value = "- ${WeighingCalculator.formatKg(calculation.totalPackagingTareKg)}",
        valueColor = PackagingTareAccent,
        dotColor = PackagingTareAccent,
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      val tarePercentText = if (calculation.grossWeightKg > 0.0) {
        val pct = (calculation.totalTareKg / calculation.grossWeightKg) * 100.0
        "${WeighingCalculator.formatPercent(pct)} do bruto"
      } else {
        null
      }

      BreakdownRow(
        label = stringResource(R.string.breakdown_total_tare),
        detail = tarePercentText,
        value = "- ${WeighingCalculator.formatKg(calculation.totalTareKg)}",
        valueColor = MaterialTheme.colorScheme.onSurfaceVariant,
        dotColor = null,
      )

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (calculation.isNegativeNetWeight) {
          MaterialTheme.colorScheme.errorContainer
        } else {
          MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        },
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.breakdown_net_weight),
            style = MaterialTheme.typography.titleSmall,
            color = if (calculation.isNegativeNetWeight) {
              MaterialTheme.colorScheme.onErrorContainer
            } else {
              MaterialTheme.colorScheme.onPrimaryContainer
            },
          )
          Text(
            text = WeighingCalculator.formatKg(calculation.netWeightKg),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = if (calculation.isNegativeNetWeight) {
              MaterialTheme.colorScheme.error
            } else {
              MaterialTheme.colorScheme.primary
            },
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onCopySummary,
          enabled = calculation.hasGrossInput,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("copy_summary_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_copy_summary),
            maxLines = 1,
          )
        }

        Button(
          onClick = onSaveToSupplier,
          enabled = calculation.hasGrossInput && calculation.netWeightKg > 0.0,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("save_weighing_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.BookmarkAdd,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_save_weighing),
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun BreakdownRow(
  label: String,
  detail: String?,
  value: String,
  valueColor: Color,
  dotColor: Color?,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f),
    ) {
      if (dotColor != null) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(dotColor),
        )
      }
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (detail != null) {
          Text(
            text = detail,
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    Text(
      text = value,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 15.sp,
      color = valueColor,
    )
  }
}
