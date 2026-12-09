package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookingStatus
import com.example.data.model.BrandAttribution
import com.example.data.model.MemberRequestStatus
import com.example.data.model.PracticeArea
import com.example.data.preferences.AppThemeMode
import com.example.security.DocumentIntegrity
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LuxuryTextStyles
import kotlinx.coroutines.delay

fun Modifier.emeraldLuxuryBackdrop(): Modifier = composed {
  val isDark = LocalIsDarkTheme.current
  val bg = MaterialTheme.colorScheme.background
  val surface = MaterialTheme.colorScheme.surface
  val elevated = MaterialTheme.colorScheme.surfaceVariant
  val goldSheen =
      MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.10f else 0.06f)
  val jadeGlow =
      MaterialTheme.colorScheme.secondary.copy(alpha = if (isDark) 0.06f else 0.05f)
  this.drawBehind {
    drawRect(
        brush =
            Brush.verticalGradient(
                colors =
                    if (isDark) {
                      listOf(surface, bg, bg)
                    } else {
                      listOf(bg, elevated.copy(alpha = 0.45f), bg)
                    },
            )
    )
    drawCircle(
        brush =
            Brush.radialGradient(
                colors =
                    listOf(
                        elevated.copy(alpha = if (isDark) 0.72f else 0.40f),
                        Color.Transparent,
                    ),
                center = Offset(size.width * 0.5f, size.height * 0.14f),
                radius = size.maxDimension * 0.72f,
            ),
        radius = size.maxDimension * 0.72f,
        center = Offset(size.width * 0.5f, size.height * 0.14f),
    )
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(goldSheen, Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.08f),
                radius = size.minDimension * 0.58f,
            ),
        radius = size.minDimension * 0.58f,
        center = Offset(size.width * 0.85f, size.height * 0.08f),
    )
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(jadeGlow, Color.Transparent),
                center = Offset(size.width * 0.12f, size.height * 0.78f),
                radius = size.minDimension * 0.55f,
            ),
        radius = size.minDimension * 0.55f,
        center = Offset(size.width * 0.12f, size.height * 0.78f),
    )
  }
}

@Composable
fun ThemeModeToggleRow(
    currentMode: AppThemeMode,
    onSelectMode: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    AppThemeMode.entries.forEach { mode ->
      val selected = currentMode == mode
      val icon =
          when (mode) {
            AppThemeMode.SYSTEM -> Icons.Filled.BrightnessAuto
            AppThemeMode.LIGHT -> Icons.Filled.LightMode
            AppThemeMode.DARK -> Icons.Filled.DarkMode
          }
      Surface(
          onClick = { onSelectMode(mode) },
          shape = RoundedCornerShape(14.dp),
          color =
              if (selected) {
                MaterialTheme.colorScheme.primaryContainer
              } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
              },
          border =
              BorderStroke(
                  width = if (selected) 1.5.dp else 1.dp,
                  color =
                      if (selected) {
                        MaterialTheme.colorScheme.primary
                      } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                      },
              ),
          modifier =
              Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("theme_mode_${mode.name.lowercase()}"),
      ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
              imageVector = icon,
              contentDescription = mode.labelAr,
              tint =
                  if (selected) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
              modifier = Modifier.size(20.dp),
          )
          Text(
              text = mode.labelAr,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color =
                  if (selected) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
          )
          Text(
              text = mode.labelEn,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun SovereignEmblemAvatar(
    size: Dp = 62.dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
  val ringBrush =
      Brush.linearGradient(
          listOf(
              MaterialTheme.colorScheme.tertiary,
              MaterialTheme.colorScheme.primary,
              MaterialTheme.colorScheme.outlineVariant,
          )
      )
  Box(
      modifier =
          modifier
              .size(size)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.background)
              .border(2.dp, ringBrush, CircleShape)
              .padding(3.dp)
              .clip(CircleShape)
              .border(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), CircleShape),
      contentAlignment = Alignment.Center,
  ) {
    Image(
        painter = painterResource(id = R.drawable.img_counselor_emerald_emblem_1796857343167),
        contentDescription = contentDescription,
        modifier = Modifier.fillMaxSize().clip(CircleShape),
        contentScale = ContentScale.Crop,
    )
  }
}

@Composable
fun LuxuryIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    accentSecondary: Boolean = false,
    contentDescription: String? = null,
) {
  val isDark = LocalIsDarkTheme.current
  val container =
      if (accentSecondary) {
        MaterialTheme.colorScheme.secondaryContainer
      } else {
        MaterialTheme.colorScheme.primaryContainer
      }
  val tint =
      if (accentSecondary) {
        MaterialTheme.colorScheme.secondary
      } else {
        MaterialTheme.colorScheme.primary
      }
  val borderColor = tint.copy(alpha = if (isDark) 0.5f else 0.38f)

  Surface(
      shape = RoundedCornerShape(14.dp),
      color = container.copy(alpha = 0.94f),
      border = BorderStroke(1.dp, borderColor),
      modifier = modifier.size(size),
  ) {
    Box(
        modifier =
            Modifier.fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(tint.copy(alpha = if (isDark) 0.16f else 0.10f), Color.Transparent)
                    )
                ),
        contentAlignment = Alignment.Center,
    ) {
      Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = tint,
          modifier = Modifier.size(iconSize),
      )
    }
  }
}

@Composable
fun GoldGlassCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
  val isDark = LocalIsDarkTheme.current
  val shape = RoundedCornerShape(22.dp)
  val borderBrush =
      if (highlighted) {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
            )
        )
      } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.45f else 0.5f),
                MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.7f else 0.85f),
            )
        )
      }

  val containerColor =
      if (isDark) {
        if (highlighted) {
          MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.96f)
        } else {
          MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        }
      } else {
        if (highlighted) {
          MaterialTheme.colorScheme.surface
        } else {
          MaterialTheme.colorScheme.surface.copy(alpha = 0.98f)
        }
      }

  val cornerGold = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.58f else 0.65f)
  val dotGold = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)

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
      border = BorderStroke(if (highlighted) 1.4.dp else 1.dp, borderBrush),
      tonalElevation = if (isDark) (if (highlighted) 6.dp else 2.dp) else (if (highlighted) 3.dp else 1.dp),
      shadowElevation = if (isDark) 0.dp else (if (highlighted) 4.dp else 2.dp),
  ) {
    Column(
        modifier =
            Modifier.then(
                    if (highlighted) {
                      Modifier.drawWithContent {
                        drawContent()
                        val inset = 9.dp.toPx()
                        val arm = 13.dp.toPx()
                        val stroke = 1.4.dp.toPx()
                        val dotRadius = 1.8.dp.toPx()
                        // Top-left arabesque bracket
                        drawLine(cornerGold, Offset(inset, inset + arm), Offset(inset, inset), stroke, StrokeCap.Round)
                        drawLine(cornerGold, Offset(inset, inset), Offset(inset + arm, inset), stroke, StrokeCap.Round)
                        drawCircle(dotGold, radius = dotRadius, center = Offset(inset + 3.dp.toPx(), inset + 3.dp.toPx()))
                        // Top-right arabesque bracket
                        drawLine(cornerGold, Offset(size.width - inset - arm, inset), Offset(size.width - inset, inset), stroke, StrokeCap.Round)
                        drawLine(cornerGold, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), stroke, StrokeCap.Round)
                        drawCircle(dotGold, radius = dotRadius, center = Offset(size.width - inset - 3.dp.toPx(), inset + 3.dp.toPx()))
                        // Bottom-left arabesque bracket
                        drawLine(cornerGold, Offset(inset, size.height - inset - arm), Offset(inset, size.height - inset), stroke, StrokeCap.Round)
                        drawLine(cornerGold, Offset(inset, size.height - inset), Offset(inset + arm, size.height - inset), stroke, StrokeCap.Round)
                        drawCircle(dotGold, radius = dotRadius, center = Offset(inset + 3.dp.toPx(), size.height - inset - 3.dp.toPx()))
                        // Bottom-right arabesque bracket
                        drawLine(cornerGold, Offset(size.width - inset - arm, size.height - inset), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
                        drawLine(cornerGold, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - arm), stroke, StrokeCap.Round)
                        drawCircle(dotGold, radius = dotRadius, center = Offset(size.width - inset - 3.dp.toPx(), size.height - inset - 3.dp.toPx()))
                      }
                    } else {
                      Modifier
                    }
                )
                .padding(contentPadding),
        content = content,
    )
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
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        BookingStatus.PENDING_PAYMENT ->
            MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.primary
        BookingStatus.CANCELLED ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
      }

  Surface(
      modifier = modifier,
      shape = RoundedCornerShape(50),
      color = bgColor,
      border = BorderStroke(1.dp, fgColor.copy(alpha = 0.5f)),
  ) {
    Text(
        text = status.labelAr,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = fgColor,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
    )
  }
}

@Composable
fun MemberStatusPill(status: MemberRequestStatus, modifier: Modifier = Modifier) {
  val (bgColor, fgColor) =
      when (status) {
        MemberRequestStatus.APPROVED ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.secondary
        MemberRequestStatus.PENDING_REVIEW ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        MemberRequestStatus.REJECTED ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
      }

  Surface(
      modifier = modifier,
      shape = RoundedCornerShape(50),
      color = bgColor,
      border = BorderStroke(1.dp, fgColor.copy(alpha = 0.5f)),
  ) {
    Text(
        text = "${status.labelAr} • ${status.labelEn}",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = fgColor,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
    )
  }
}

@Composable
fun BilingualLanguageBadge(modifier: Modifier = Modifier) {
  Surface(
      modifier = modifier,
      shape = RoundedCornerShape(50),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
  ) {
    Text(
        text = "AR | EN",
        style = LuxuryTextStyles.EngravedSealBadge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun rememberLiveCairoDateTime(): String {
  val liveText by
      produceState(initialValue = DocumentIntegrity.currentCairoDateTimeFormatted()) {
        while (true) {
          value = DocumentIntegrity.currentCairoDateTimeFormatted()
          delay(15_000L)
        }
      }
  return liveText
}

@Composable
fun AboYoussefBrandSealStrip(modifier: Modifier = Modifier) {
  val liveCairoTime = rememberLiveCairoDateTime()
  Surface(
      modifier = modifier.fillMaxWidth().testTag("brand_attribution_strip"),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
      border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
      shape = RoundedCornerShape(14.dp),
  ) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
            imageVector = Icons.Filled.VerifiedUser,
            contentDescription = BrandAttribution.BRAND_NAME,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "© ${BrandAttribution.BRAND_NAME}",
            style = LuxuryTextStyles.EngravedSealBadge,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(13.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = liveCairoTime,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun AboYoussefCopyrightCard(modifier: Modifier = Modifier) {
  val liveCairoTime = rememberLiveCairoDateTime()
  GoldGlassCard(
      highlighted = false,
      contentPadding = PaddingValues(14.dp),
      modifier = modifier.fillMaxWidth().testTag("brand_copyright_card"),
  ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        LuxuryIconBadge(
            icon = Icons.Filled.Fingerprint,
            size = 34.dp,
            iconSize = 18.dp,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = BrandAttribution.BRAND_NAME,
            style = LuxuryTextStyles.EngravedLatinDisplay,
            color = MaterialTheme.colorScheme.primary,
        )
      }
      Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.secondaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
      ) {
        Text(
            text = "توثيق زمني معتمد",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = BrandAttribution.COPYRIGHT_NOTICE_AR,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
        text = BrandAttribution.COPYRIGHT_NOTICE_EN,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "الوقت والتاريخ الفعلي: $liveCairoTime",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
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
    Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
          modifier =
              Modifier.width(3.5.dp)
                  .height(if (!subtitle.isNullOrBlank()) 38.dp else 24.dp)
                  .clip(RoundedCornerShape(50))
                  .background(
                      Brush.verticalGradient(
                          listOf(
                              MaterialTheme.colorScheme.primary,
                              MaterialTheme.colorScheme.outlineVariant,
                          )
                      )
                  )
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column {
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
    }
    if (actionLabel != null && onActionClick != null) {
      Surface(
          onClick = onActionClick,
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
          modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
              text = actionLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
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
        modifier =
            Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        LuxuryIconBadge(icon = Icons.Filled.Gavel, size = 48.dp, iconSize = 24.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
              text = area.titleAr,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
              text = area.titleEn,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
              text = "${area.subtitleAr}\n${area.subtitleEn}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
      ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
          Icon(
              imageVector = Icons.Filled.Verified,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(top = 2.dp).size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
                text = area.highlightLawAr,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = area.highlightLawEn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline)

      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
            text = "الخدمات المتاحة (Services):",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        BilingualLanguageBadge()
      }

      area.services.forEach { service ->
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 2.dp).size(18.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                  text = service.titleAr,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                  text = service.titleEn,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      GoldPrimaryButton(
          text = "احجز استشارة • Book Consultation",
          onClick = { onBookArea(area) },
          modifier = Modifier.fillMaxWidth(),
          icon = Icons.AutoMirrored.Filled.ArrowForward,
          testTagName = "sheet_book_area_button",
      )

      AboYoussefBrandSealStrip()

      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}
