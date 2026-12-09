package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.BrandAttribution
import com.example.data.model.LegalContentCatalog
import com.example.print.LegalPrintHelper
import com.example.print.PrintColorProfile
import com.example.print.PrintableLegalDocument
import com.example.security.DocumentIntegrity
import com.example.ui.theme.LuxuryTextStyles
import com.example.ui.theme.PrintAntiqueGold
import com.example.ui.theme.PrintBodyInk
import com.example.ui.theme.PrintMutedInk
import com.example.ui.theme.PrintPaperIvory
import com.example.ui.theme.PrintRoyalEmerald

@Composable
fun DigitalPrintPreviewDialog(
    document: PrintableLegalDocument,
    onDismiss: () -> Unit,
    onPrintFeedback: (String) -> Unit = {},
) {
  val context = LocalContext.current
  val liveCairoTime = rememberLiveCairoDateTime()
  var selectedColorProfile by remember { mutableStateOf(PrintColorProfile.ROYAL_EMERALD_GOLD) }
  var printStatusMessage by remember { mutableStateOf<String?>(null) }

  Dialog(
      onDismissRequest = onDismiss,
      properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
        modifier = Modifier.fillMaxSize().padding(12.dp).testTag("print_preview_dialog"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Preview Studio Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            LuxuryIconBadge(
                icon = Icons.Filled.Print,
                size = 42.dp,
                iconSize = 22.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                  text = "معاينة قبل الطباعة الرقمية الملونة",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                  text = "تنسيق A4 ملون بالتوقيع الإلكتروني والوقت والتاريخ الفعلي",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          IconButton(
              onClick = onDismiss,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("close_print_preview_button"),
          ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "إغلاق المعاينة",
                tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        // Color Profile Selector Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
              imageVector = Icons.Filled.Palette,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
          )
          PrintColorProfile.entries.forEach { profile ->
            val selected = selectedColorProfile == profile
            Surface(
                onClick = { selectedColorProfile = profile },
                shape = RoundedCornerShape(50),
                color =
                    if (selected) {
                      MaterialTheme.colorScheme.primaryContainer
                    } else {
                      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    },
                border =
                    BorderStroke(
                        1.dp,
                        if (selected) {
                          MaterialTheme.colorScheme.primary
                        } else {
                          MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        },
                    ),
                modifier =
                    Modifier.weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("print_profile_${profile.name.lowercase()}"),
            ) {
              Text(
                  text = profile.labelAr,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  color =
                      if (selected) {
                        MaterialTheme.colorScheme.primary
                      } else {
                        MaterialTheme.colorScheme.onSurface
                      },
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Scrollable A4 Colored Stationery Preview Canvas
        Box(
            modifier =
                Modifier.weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
          A4StationeryPreviewSheet(
              document = document,
              colorProfile = selectedColorProfile,
              liveCairoTime = liveCairoTime,
              modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
          )
        }

        if (!printStatusMessage.isNullOrBlank()) {
          Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
              shape = RoundedCornerShape(12.dp),
          ) {
            Text(
                text = printStatusMessage.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(10.dp),
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        // Sticky Print Execution Footer
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedButton(
              onClick = onDismiss,
              modifier = Modifier.minimumInteractiveComponentSize(),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Text("إغلاق", style = MaterialTheme.typography.labelLarge)
          }
          GoldPrimaryButton(
              text = "طباعة رقمية ملونة / حفظ PDF",
              onClick = {
                LegalPrintHelper.printDocument(context, document, selectedColorProfile)
                    .onSuccess {
                      val msg = "تم فتح واجهة الطباعة الرقمية الملونة بنجاح."
                      printStatusMessage = msg
                      onPrintFeedback(msg)
                    }
                    .onFailure { err ->
                      val msg = err.localizedMessage ?: "تعذر بدء الطباعة."
                      printStatusMessage = msg
                      onPrintFeedback(msg)
                    }
              },
              modifier = Modifier.weight(1f),
              icon = Icons.Filled.Print,
              testTagName = "execute_color_print_button",
          )
        }
      }
    }
  }
}

@Composable
private fun A4StationeryPreviewSheet(
    document: PrintableLegalDocument,
    colorProfile: PrintColorProfile,
    liveCairoTime: String,
    modifier: Modifier = Modifier,
) {
  val isRoyal = colorProfile == PrintColorProfile.ROYAL_EMERALD_GOLD
  val paperColor = if (isRoyal) PrintPaperIvory else Color.White
  val headerBg = if (isRoyal) PrintRoyalEmerald else Color(0xFFE7F2EE)
  val headerTitleColor = if (isRoyal) Color(0xFFF6DF96) else PrintRoyalEmerald
  val headerSubColor = if (isRoyal) Color.White else PrintAntiqueGold
  val headerMetaColor = if (isRoyal) Color(0xFFD5EAE3) else PrintMutedInk
  val tableStripe = Color(0xFFF4F1E8)
  val highlightRowBg = Color(0xFFE5F2ED)

  Surface(
      modifier = modifier,
      shape = RoundedCornerShape(14.dp),
      color = paperColor,
      shadowElevation = 6.dp,
      border = BorderStroke(2.dp, PrintAntiqueGold),
  ) {
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .padding(5.dp)
                .border(0.9.dp, PrintRoyalEmerald.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                .drawWithContent {
                  drawContent()
                  val inset = 8.dp.toPx()
                  val arm = 12.dp.toPx()
                  val stroke = 1.4.dp.toPx()
                  drawLine(PrintAntiqueGold, Offset(inset, inset + arm), Offset(inset, inset), stroke, StrokeCap.Round)
                  drawLine(PrintAntiqueGold, Offset(inset, inset), Offset(inset + arm, inset), stroke, StrokeCap.Round)
                  drawLine(PrintAntiqueGold, Offset(size.width - inset - arm, inset), Offset(size.width - inset, inset), stroke, StrokeCap.Round)
                  drawLine(PrintAntiqueGold, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), stroke, StrokeCap.Round)
                  drawLine(PrintAntiqueGold, Offset(inset, size.height - inset - arm), Offset(inset, size.height - inset), stroke, StrokeCap.Round)
                  drawLine(PrintAntiqueGold, Offset(inset, size.height - inset), Offset(inset + arm, size.height - inset), stroke, StrokeCap.Round)
                  drawLine(PrintAntiqueGold, Offset(size.width - inset - arm, size.height - inset), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
                  drawLine(PrintAntiqueGold, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - arm), stroke, StrokeCap.Round)
                }
                .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Colored Letterhead Banner
      Surface(
          shape = RoundedCornerShape(12.dp),
          color = headerBg,
          border = BorderStroke(1.2.dp, PrintAntiqueGold),
          modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
              modifier =
                  Modifier.size(62.dp)
                      .clip(CircleShape)
                      .border(2.dp, PrintAntiqueGold, CircleShape),
          ) {
            Image(
                painter = painterResource(id = R.drawable.img_counselor_emerald_emblem_1796857343167),
                contentDescription = LegalContentCatalog.COUNSELOR_NAME_AR,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = LegalContentCatalog.COUNSELOR_NAME_AR,
                style = LuxuryTextStyles.CalligraphicTitleSmall,
                color = headerTitleColor,
            )
            Text(
                text = LegalContentCatalog.COUNSELOR_NAME_EN.uppercase(),
                style = LuxuryTextStyles.EngravedSealBadge,
                color = headerSubColor,
            )
            Text(
                text = LegalContentCatalog.OFFICE_ADDRESS_AR,
                style = MaterialTheme.typography.labelSmall,
                color = headerMetaColor,
            )
            Text(
                text = "واتساب: ${LegalContentCatalog.WHATSAPP_DISPLAY}  •  هاتف: ${LegalContentCatalog.PHONE_DISPLAY}",
                style = MaterialTheme.typography.labelSmall,
                color = headerTitleColor,
            )
          }
        }
      }

      // Document Title + Live Print Timestamp + Status Pill
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
              text = document.titleAr,
              style = MaterialTheme.typography.titleLarge,
              color = PrintRoyalEmerald,
          )
          Text(
              text = "${document.titleEn} • ${document.documentRef}",
              style = LuxuryTextStyles.EngravedSealBadge,
              color = PrintAntiqueGold,
          )
          Spacer(modifier = Modifier.height(3.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = PrintRoyalEmerald,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "تاريخ ووقت المعاينة والطباعة: $liveCairoTime",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = PrintBodyInk,
            )
          }
        }

        if (!document.statusBadgeAr.isNullOrBlank()) {
          Surface(
              shape = RoundedCornerShape(50),
              color = highlightRowBg,
              border = BorderStroke(1.dp, PrintRoyalEmerald),
          ) {
            Text(
                text = document.statusBadgeAr,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = PrintRoyalEmerald,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      HorizontalDivider(color = PrintAntiqueGold.copy(alpha = 0.75f))

      // Formal Document Data Table
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        document.fields.forEachIndexed { idx, field ->
          val rowColor =
              when {
                field.emphasize -> highlightRowBg
                idx % 2 == 0 -> tableStripe
                else -> Color.Transparent
              }
          Row(
              modifier =
                  Modifier.fillMaxWidth()
                      .background(rowColor, RoundedCornerShape(6.dp))
                      .padding(horizontal = 10.dp, vertical = 7.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
                text = field.labelAr,
                style = MaterialTheme.typography.labelMedium,
                color = PrintMutedInk,
                modifier = Modifier.weight(0.42f),
            )
            Text(
                text = field.value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (field.emphasize) FontWeight.Bold else FontWeight.Medium,
                color = if (field.emphasize) PrintRoyalEmerald else PrintBodyInk,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.58f),
            )
          }
        }
      }

      if (!document.summaryNoteAr.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = tableStripe,
            border = BorderStroke(0.75.dp, PrintAntiqueGold.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
              text = document.summaryNoteAr,
              style = MaterialTheme.typography.bodyMedium,
              color = PrintBodyInk,
              modifier = Modifier.padding(10.dp),
          )
        }
      }

      // Official E-Signature + Timestamp + Anti-Tamper Block
      Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (isRoyal) highlightRowBg else tableStripe,
          border = BorderStroke(1.2.dp, PrintAntiqueGold),
          modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                  imageVector = Icons.Filled.VerifiedUser,
                  contentDescription = null,
                  tint = PrintRoyalEmerald,
                  modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                  text = "التوقيع الإلكتروني الرسمي والختم الزمني",
                  style = MaterialTheme.typography.labelLarge,
                  color = PrintRoyalEmerald,
              )
            }
            Icon(
                imageVector = Icons.Filled.Fingerprint,
                contentDescription = null,
                tint = PrintAntiqueGold,
                modifier = Modifier.size(18.dp),
            )
          }

          val strokes = remember(document.signatureVector) { parseSignatureVector(document.signatureVector) }
          Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color.White,
              border = BorderStroke(1.dp, PrintAntiqueGold.copy(alpha = 0.65f)),
              modifier = Modifier.fillMaxWidth().height(84.dp),
          ) {
            if (strokes.isNotEmpty()) {
              Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val y = size.height * 0.78f
                drawLine(
                    color = Color(0xFFC8C1AE),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                )
                strokes.forEach { stroke ->
                  if (stroke.size >= 2) {
                    val path = Path()
                    val first = stroke.first()
                    path.moveTo(first.x * size.width, first.y * size.height)
                    for (i in 1 until stroke.size) {
                      val prev = stroke[i - 1]
                      val curr = stroke[i]
                      path.quadraticTo(
                          prev.x * size.width,
                          prev.y * size.height,
                          ((prev.x + curr.x) * 0.5f) * size.width,
                          ((prev.y + curr.y) * 0.5f) * size.height,
                      )
                    }
                    val last = stroke.last()
                    path.lineTo(last.x * size.width, last.y * size.height)
                    drawPath(
                        path = path,
                        color = PrintRoyalEmerald,
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                  }
                }
              }
            } else {
              Box(contentAlignment = Alignment.Center) {
                Text(
                    text = document.signerName,
                    style = LuxuryTextStyles.CalligraphicTitleSmall,
                    color = PrintRoyalEmerald,
                )
              }
            }
          }

          Text(
              text = "الموقّع المعتمد: ${document.signerName}",
              style = MaterialTheme.typography.labelLarge,
              color = PrintBodyInk,
          )
          Text(
              text = "ختم الوقت والتاريخ الفعلي: ${DocumentIntegrity.formatCairoTimestamp(document.signedAt)}",
              style = MaterialTheme.typography.labelSmall,
              color = PrintRoyalEmerald,
          )
          Text(
              text = "بصمة التوثيق SHA-256: ${DocumentIntegrity.shortHashBadge(document.documentHash)}",
              style = MaterialTheme.typography.labelSmall,
              color = PrintAntiqueGold,
          )
          HorizontalDivider(color = PrintAntiqueGold.copy(alpha = 0.4f))
          Text(
              text = "© ${BrandAttribution.BRAND_NAME} — ${BrandAttribution.COPYRIGHT_NOTICE_AR}",
              style = MaterialTheme.typography.labelSmall,
              color = PrintMutedInk,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}
