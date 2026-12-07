package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingStatus
import com.example.data.model.PracticeArea

@Composable
fun GoldGlassCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
  val shape = RoundedCornerShape(22.dp)
  val borderBrush =
      if (highlighted) {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.tertiary,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )
        )
      } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
            )
        )
      }

  val containerColor =
      if (highlighted) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f)
      } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
      }

  Surface(
      modifier =
          modifier
              .clip(shape)
              .then(
                  if (onClick != null) {
                    Modifier.minimumInteractiveComponentSize().clickable(onClick = onClick)
                  } else {
                    Modifier
                  }
              ),
      shape = shape,
      color = containerColor,
      border = BorderStroke(if (highlighted) 1.25.dp else 1.dp, borderBrush),
      tonalElevation = if (highlighted) 6.dp else 2.dp,
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTagName: String? = null,
) {
  val gradient =
      Brush.horizontalGradient(
          colors =
              if (enabled) {
                listOf(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.tertiary,
                )
              } else {
                listOf(
                    MaterialTheme.colorScheme.outline,
                    MaterialTheme.colorScheme.outline,
                )
              }
      )

  Button(
      onClick = onClick,
      enabled = enabled,
      modifier =
          modifier
              .heightIn(min = 52.dp)
              .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier),
      shape = RoundedCornerShape(16.dp),
      colors =
          ButtonDefaults.buttonColors(
              containerColor = Color.Transparent,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              disabledContainerColor = Color.Transparent,
              disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
      contentPadding = PaddingValues(0.dp),
  ) {
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(min = 52.dp)
                .background(brush = gradient, shape = RoundedCornerShape(16.dp))
                .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
      Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
      ) {
        if (icon != null) {
          Icon(
              imageVector = icon,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
fun StatusPill(status: BookingStatus, modifier: Modifier = Modifier) {
  val (bgColor, fgColor) =
      when (status) {
        BookingStatus.CONFIRMED ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.secondary
        BookingStatus.UNDER_REVIEW ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.tertiary
        BookingStatus.PENDING_PAYMENT ->
            MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.primary
        BookingStatus.CANCELLED ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
      }

  Surface(
      modifier = modifier,
      shape = RoundedCornerShape(50),
      color = bgColor,
      border = BorderStroke(1.dp, fgColor.copy(alpha = 0.4f)),
  ) {
    Text(
        text = status.labelAr,
        style = MaterialTheme.typography.labelMedium,
        color = fgColor,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
    )
  }
}

@Composable
fun SectionTitleRow(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
  Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    if (actionLabel != null && onActionClick != null) {
      Surface(
          onClick = onActionClick,
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
          modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
              text = actionLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = actionLabel,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeAreaDetailSheet(
    area: PracticeArea,
    onDismiss: () -> Unit,
    onBookArea: (PracticeArea) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
      onDismissRequest = onDismiss,
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.onSurface,
  ) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(46.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.Gavel,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
              text = area.titleAr,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
              text = area.subtitleAr,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
      ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
              imageVector = Icons.Filled.Verified,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
              text = "المرجعية التشريعية: ${area.highlightLawAr}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.tertiary,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline)

      Text(
          text = "الخدمات التي نقدمها في هذا التخصص:",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
      )

      area.servicesAr.forEach { service ->
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.padding(top = 2.dp).size(18.dp),
          )
          Text(
              text = service,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      GoldPrimaryButton(
          text = "احجز استشارة في هذا التخصص",
          onClick = { onBookArea(area) },
          modifier = Modifier.fillMaxWidth(),
          icon = Icons.AutoMirrored.Filled.ArrowForward,
          testTagName = "sheet_book_area_button",
      )

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}
