package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.WeighingCalculation
import com.example.model.WeighingCalculator
import com.example.ui.theme.BoxTareAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PackagingTareAccent
import com.example.ui.theme.ScaleDigitGreen
import com.example.ui.theme.ScaleDigitMuted
import com.example.ui.theme.ScalePanelBorder
import com.example.ui.theme.ScalePanelDark

@Composable
fun ScaleDisplayCard(
  calculation: WeighingCalculation,
  compactMode: Boolean,
  modifier: Modifier = Modifier,
) {
  val isNegative = calculation.isNegativeNetWeight
  val digitColor by animateColorAsState(
    targetValue = when {
      isNegative -> Color(0xFFFCA5A5)
      calculation.hasGrossInput -> ScaleDigitGreen
      else -> ScaleDigitMuted.copy(alpha = 0.55f)
    },
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "digitColor",
  )

  val borderColor by animateColorAsState(
    targetValue = if (isNegative) Color(0xFFEF4444) else ScalePanelBorder,
    label = "panelBorderColor",
  )

  Surface(
    modifier = modifier.fillMaxWidth().testTag("scale_result_card"),
    shape = RoundedCornerShape(20.dp),
    color = ScalePanelDark,
    border = BorderStroke(1.5.dp, borderColor),
    shadowElevation = 6.dp,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 18.dp, vertical = if (compactMode) 14.dp else 20.dp),
      verticalArrangement = Arrangement.spacedBy(if (compactMode) 10.dp else 14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Scale,
            contentDescription = stringResource(R.string.cd_scale_icon),
            tint = if (isNegative) Color(0xFFFCA5A5) else ScaleDigitGreen,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = stringResource(R.string.result_card_title).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFD1FAE5),
            letterSpacing = 1.sp,
          )
        }

        StatusPill(
          hasGrossInput = calculation.hasGrossInput,
          isNegative = isNegative,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = WeighingCalculator.formatKgNumberOnly(calculation.netWeightKg),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = if (compactMode) 34.sp else 42.sp,
              lineHeight = if (compactMode) 38.sp else 46.sp,
              color = digitColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("net_weight_value"),
            )
            Text(
              text = stringResource(R.string.unit_kg),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Medium,
              fontSize = if (compactMode) 18.sp else 20.sp,
              color = digitColor.copy(alpha = 0.85f),
              modifier = Modifier.padding(bottom = 4.dp),
            )
          }

          if (calculation.hasGrossInput) {
            Text(
              text = "Equivalente: ${WeighingCalculator.formatGrams(calculation.netWeightKg)}",
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.labelMedium,
              color = Color(0xFFA7F3D0).copy(alpha = 0.78f),
            )
          }
        }

        if (calculation.grossWeightKg > 0.0) {
          val netPercent = ((calculation.netWeightKg / calculation.grossWeightKg) * 100.0)
            .coerceIn(0.0, 100.0)
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White.copy(alpha = 0.08f),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              horizontalAlignment = Alignment.End,
            ) {
              Text(
                text = "Rendimento",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFA7F3D0).copy(alpha = 0.75f),
              )
              Text(
                text = WeighingCalculator.formatPercent(netPercent),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isNegative) Color(0xFFFCA5A5) else ScaleDigitGreen,
              )
            }
          }
        }
      }

      // Live summary formula line
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MiniMetricChip(
          label = "Bruto",
          value = WeighingCalculator.formatKg(calculation.grossWeightKg),
          dotColor = ScaleDigitGreen,
          modifier = Modifier.weight(1f),
        )
        MiniMetricChip(
          label = "Caixas",
          value = "-${WeighingCalculator.formatKg(calculation.totalBoxTareKg)}",
          dotColor = BoxTareAccent,
          modifier = Modifier.weight(1f),
        )
        MiniMetricChip(
          label = "Embal.",
          value = "-${WeighingCalculator.formatKg(calculation.totalPackagingTareKg)}",
          dotColor = PackagingTareAccent,
          modifier = Modifier.weight(1f),
        )
      }

      // Animated proportional composition bar
      WeightDistributionBar(
        netRatio = calculation.netRatio,
        boxRatio = calculation.boxTareRatio,
        packagingRatio = calculation.packagingTareRatio,
        isNegative = isNegative,
      )

      AnimatedVisibility(
        visible = isNegative,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF7F1D1D).copy(alpha = 0.85f),
          border = BorderStroke(1.dp, Color(0xFFF87171).copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth().testTag("negative_weight_warning"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.WarningAmber,
              contentDescription = null,
              tint = Color(0xFFFCA5A5),
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.result_negative_warning),
              style = MaterialTheme.typography.labelMedium,
              color = Color(0xFFFEE2E2),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StatusPill(
  hasGrossInput: Boolean,
  isNegative: Boolean,
) {
  val bgColor = when {
    isNegative -> Color(0xFF7F1D1D)
    hasGrossInput -> Color(0xFF065F46)
    else -> Color.White.copy(alpha = 0.1f)
  }
  val textColor = when {
    isNegative -> Color(0xFFFECACA)
    hasGrossInput -> Color(0xFFA7F3D0)
    else -> Color(0xFFCBD5E1)
  }
  val text = when {
    isNegative -> "Tara excedida"
    hasGrossInput -> stringResource(R.string.result_valid_status)
    else -> "Aguardando peso"
  }

  Surface(
    shape = RoundedCornerShape(50),
    color = bgColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = if (isNegative) Icons.Rounded.WarningAmber else Icons.Rounded.CheckCircle,
        contentDescription = null,
        tint = textColor,
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = textColor,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
private fun MiniMetricChip(
  label: String,
  value: String,
  dotColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(Color.White.copy(alpha = 0.06f))
      .padding(horizontal = 8.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(dotColor),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFFCBD5E1),
        maxLines = 1,
      )
    }
    Text(
      text = value,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 11.sp,
      color = Color.White,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun WeightDistributionBar(
  netRatio: Float,
  boxRatio: Float,
  packagingRatio: Float,
  isNegative: Boolean,
) {
  val animNet by animateFloatAsState(
    targetValue = netRatio,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "animNet",
  )
  val animBox by animateFloatAsState(
    targetValue = boxRatio,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "animBox",
  )
  val animPack by animateFloatAsState(
    targetValue = packagingRatio,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "animPack",
  )

  Canvas(
    modifier = Modifier
      .fillMaxWidth()
      .height(8.dp)
      .clip(RoundedCornerShape(4.dp)),
  ) {
    drawRoundRect(
      color = Color.White.copy(alpha = 0.12f),
      cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
    )
    if (isNegative) {
      drawRoundRect(
        color = Color(0xFFEF4444),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
      )
    } else {
      val totalWidth = size.width
      val netW = totalWidth * animNet
      val boxW = totalWidth * animBox
      val packW = totalWidth * animPack

      if (netW > 0f) {
        drawRect(
          color = ScaleDigitGreen,
          topLeft = Offset.Zero,
          size = Size(netW, size.height),
        )
      }
      if (boxW > 0f) {
        drawRect(
          color = BoxTareAccent,
          topLeft = Offset(netW, 0f),
          size = Size(boxW, size.height),
        )
      }
      if (packW > 0f) {
        drawRect(
          color = PackagingTareAccent,
          topLeft = Offset(netW + boxW, 0f),
          size = Size(packW, size.height),
        )
      }
    }
  }
}
