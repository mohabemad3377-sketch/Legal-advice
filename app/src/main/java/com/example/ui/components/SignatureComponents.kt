package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.model.BrandAttribution
import com.example.security.DocumentIntegrity
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LuxuryTextStyles
import com.google.firebase.Timestamp
import java.util.Locale

private const val MAX_VECTOR_CHARS = 3800

fun parseSignatureVector(vector: String): List<List<Offset>> {
  if (vector.isBlank()) return emptyList()
  return vector
      .split('|')
      .mapNotNull { strokeStr ->
        val points =
            strokeStr.split(';').mapNotNull { pointStr ->
              val parts = pointStr.split(',')
              if (parts.size != 2) return@mapNotNull null
              val x = parts[0].toFloatOrNull()?.coerceIn(0f, 1f) ?: return@mapNotNull null
              val y = parts[1].toFloatOrNull()?.coerceIn(0f, 1f) ?: return@mapNotNull null
              Offset(x, y)
            }
        points.takeIf { it.isNotEmpty() }
      }
}

fun serializeStrokes(strokes: List<List<Offset>>): String {
  if (strokes.isEmpty()) return ""
  var step = 1
  while (step <= 6) {
    val serialized =
        strokes
            .mapNotNull { stroke ->
              if (stroke.isEmpty()) return@mapNotNull null
              val sampled =
                  if (step == 1 || stroke.size <= 4) {
                    stroke
                  } else {
                    stroke.filterIndexed { idx, _ -> idx % step == 0 || idx == stroke.lastIndex }
                  }
              sampled.joinToString(separator = ";") { pt ->
                String.format(Locale.US, "%.3f,%.3f", pt.x.coerceIn(0f, 1f), pt.y.coerceIn(0f, 1f))
              }
            }
            .joinToString(separator = "|")
    if (serialized.length <= MAX_VECTOR_CHARS) return serialized
    step++
  }
  return strokes
      .joinToString(separator = "|") { stroke ->
        val first = stroke.first()
        val last = stroke.last()
        String.format(
            Locale.US,
            "%.3f,%.3f;%.3f,%.3f",
            first.x.coerceIn(0f, 1f),
            first.y.coerceIn(0f, 1f),
            last.x.coerceIn(0f, 1f),
            last.y.coerceIn(0f, 1f),
        )
      }
      .take(MAX_VECTOR_CHARS)
}

@Composable
fun SignaturePadCanvas(
    signatureVector: String,
    onSignatureChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "التوقيع الإلكتروني الحي",
    subtitle: String = "ارسم توقيعك بإصبعك داخل الإطار لاعتماد المستند بختم زمني غير قابل للتعديل",
    testTagPrefix: String = "signature",
) {
  val isDark = LocalIsDarkTheme.current
  val strokes = remember { mutableStateListOf<List<Offset>>() }
  var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
  var canvasSize by remember { mutableStateOf(IntSize.Zero) }
  val liveCairoTime = rememberLiveCairoDateTime()
  val textMeasurer = rememberTextMeasurer()

  LaunchedEffect(signatureVector) {
    val currentSerialized = serializeStrokes(strokes)
    if (signatureVector.isBlank() && strokes.isNotEmpty()) {
      strokes.clear()
      activeStroke = emptyList()
    } else if (signatureVector.isNotBlank() && strokes.isEmpty() && currentSerialized != signatureVector) {
      strokes.addAll(parseSignatureVector(signatureVector))
    }
  }

  val inkPrimary =
      if (isDark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
  val inkHighlight =
      if (isDark) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
  val guideColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
  val watermarkColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.07f else 0.08f)
  val cornerGold = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
  val watermarkStyle = LuxuryTextStyles.EngravedSealBadge.copy(color = watermarkColor)
  val isValidSignature = signatureVector.trim().length >= 10

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        LuxuryIconBadge(
            icon = Icons.Filled.Draw,
            size = 34.dp,
            iconSize = 18.dp,
            accentSecondary = isValidSignature,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
      }

      Surface(
          shape = RoundedCornerShape(50),
          color =
              if (isValidSignature) {
                MaterialTheme.colorScheme.secondaryContainer
              } else {
                MaterialTheme.colorScheme.surfaceVariant
              },
          border =
              BorderStroke(
                  1.dp,
                  if (isValidSignature) {
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                  } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                  },
              ),
      ) {
        Text(
            text = if (isValidSignature) "تم التقاط التوقيع" else "بانتظار التوقيع",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color =
                if (isValidSignature) {
                  MaterialTheme.colorScheme.secondary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }

    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color =
            if (isDark) {
              MaterialTheme.colorScheme.background.copy(alpha = 0.88f)
            } else {
              MaterialTheme.colorScheme.surface
            },
        border =
            BorderStroke(
                width = if (isValidSignature) 1.5.dp else 1.2.dp,
                color =
                    if (isValidSignature) {
                      MaterialTheme.colorScheme.secondary.copy(alpha = 0.82f)
                    } else {
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    },
            ),
        modifier = Modifier.fillMaxWidth().height(190.dp),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier =
                Modifier.fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(Unit) {
                      awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        val w = canvasSize.width.coerceAtLeast(1).toFloat()
                        val h = canvasSize.height.coerceAtLeast(1).toFloat()
                        val startPoint =
                            Offset((down.position.x / w).coerceIn(0f, 1f), (down.position.y / h).coerceIn(0f, 1f))
                        val points = mutableListOf(startPoint)
                        activeStroke = points.toList()

                        while (true) {
                          val event = awaitPointerEvent()
                          val change = event.changes.firstOrNull { it.id == down.id } ?: break
                          if (!change.pressed) {
                            change.consume()
                            break
                          }
                          change.consume()
                          val nextPoint =
                              Offset(
                                  (change.position.x / w).coerceIn(0f, 1f),
                                  (change.position.y / h).coerceIn(0f, 1f),
                              )
                          val last = points.last()
                          val distSq =
                              (nextPoint.x - last.x) * (nextPoint.x - last.x) +
                                  (nextPoint.y - last.y) * (nextPoint.y - last.y)
                          if (distSq > 0.00008f) {
                            points.add(nextPoint)
                            activeStroke = points.toList()
                          }
                        }

                        if (points.size == 1) {
                          points.add(
                              Offset(
                                  (points.first().x + 0.005f).coerceIn(0f, 1f),
                                  points.first().y,
                              )
                          )
                        }
                        strokes.add(points.toList())
                        activeStroke = emptyList()
                        onSignatureChanged(serializeStrokes(strokes))
                      }
                    }
                    .testTag("${testTagPrefix}_pad_canvas"),
        ) {
          val watermarkLayout = textMeasurer.measure(BrandAttribution.BRAND_NAME, style = watermarkStyle)
          rotate(-12f, pivot = Offset(size.width * 0.5f, size.height * 0.45f)) {
            drawText(
                textLayoutResult = watermarkLayout,
                topLeft = Offset((size.width - watermarkLayout.size.width) * 0.5f, size.height * 0.38f),
            )
          }

          val pad = 10.dp.toPx()
          val tick = 10.dp.toPx()
          val tickStroke = 1.3.dp.toPx()
          drawLine(cornerGold, Offset(pad, pad), Offset(pad + tick, pad), tickStroke, StrokeCap.Round)
          drawLine(cornerGold, Offset(pad, pad), Offset(pad, pad + tick), tickStroke, StrokeCap.Round)
          drawLine(cornerGold, Offset(size.width - pad - tick, pad), Offset(size.width - pad, pad), tickStroke, StrokeCap.Round)
          drawLine(cornerGold, Offset(size.width - pad, pad), Offset(size.width - pad, pad + tick), tickStroke, StrokeCap.Round)

          val baselineY = size.height * 0.75f
          drawLine(
              color = guideColor,
              start = Offset(size.width * 0.08f, baselineY),
              end = Offset(size.width * 0.92f, baselineY),
              strokeWidth = 2f,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
          )
          drawCircle(
              color = inkPrimary.copy(alpha = 0.65f),
              radius = 3.dp.toPx(),
              center = Offset(size.width * 0.92f, baselineY),
          )

          drawSignatureInkStrokes(
              strokes = strokes + listOfNotNull(activeStroke.takeIf { it.isNotEmpty() }),
              primaryColor = inkPrimary,
              highlightColor = inkHighlight,
          )
        }

        if (strokes.isEmpty() && activeStroke.isEmpty()) {
          Column(
              modifier = Modifier.align(Alignment.Center),
              horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
                text = "وقّع بإصبعك هنا بوضوح",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Draw your legal signature above the guide line",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
            )
          }
        }

        Row(
            modifier =
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
              text = BrandAttribution.BRAND_NAME,
              style = LuxuryTextStyles.EngravedSealBadge,
              color = MaterialTheme.colorScheme.primary,
          )
          Text(
              text = liveCairoTime,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
          onClick = {
            if (strokes.isNotEmpty()) {
              strokes.removeAt(strokes.lastIndex)
              onSignatureChanged(serializeStrokes(strokes))
            }
          },
          enabled = strokes.isNotEmpty(),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("${testTagPrefix}_undo_button"),
      ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Undo,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("تراجع خطوة", style = MaterialTheme.typography.labelMedium)
      }

      OutlinedButton(
          onClick = {
            strokes.clear()
            activeStroke = emptyList()
            onSignatureChanged("")
          },
          enabled = strokes.isNotEmpty(),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("${testTagPrefix}_clear_button"),
      ) {
        Icon(
            imageVector = Icons.Filled.CleaningServices,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("مسح التوقيع", style = MaterialTheme.typography.labelMedium)
      }
    }
  }
}

@Composable
fun SignaturePreviewBox(
    signerName: String,
    signatureVector: String,
    documentHash: String,
    signedAt: Timestamp?,
    modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val strokes = remember(signatureVector) { parseSignatureVector(signatureVector) }
  val inkPrimary =
      if (isDark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
  val inkHighlight =
      if (isDark) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
  val guideColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

  Surface(
      shape = RoundedCornerShape(18.dp),
      color =
          if (isDark) {
            MaterialTheme.colorScheme.background.copy(alpha = 0.8f)
          } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
          },
      border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
      modifier = modifier.fillMaxWidth(),
  ) {
    Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
          Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.secondaryContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)),
              modifier = Modifier.size(28.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                  imageVector = Icons.Filled.VerifiedUser,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(15.dp),
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
              text = "موقّع إلكترونياً: $signerName",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.secondary,
          )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        ) {
          Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "مختوم ضد التعديل",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "SEALED",
                style = LuxuryTextStyles.EngravedSealBadge,
                color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      if (strokes.isNotEmpty()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().height(84.dp),
        ) {
          Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val y = size.height * 0.78f
            drawLine(
                color = guideColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
            )
            drawSignatureInkStrokes(
                strokes = strokes,
                primaryColor = inkPrimary,
                highlightColor = inkHighlight,
                strokeWidthPx = 4.6f,
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "ختم الوقت الفعلي: ${DocumentIntegrity.formatCairoTimestamp(signedAt)}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
      }

      if (documentHash.isNotBlank()) {
        Text(
            text = "بصمة التوثيق SHA-256: ${DocumentIntegrity.shortHashBadge(documentHash)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
      }

      Text(
          text = "محمي بحقوق التوثيق والتوزيع الإلكتروني • ${BrandAttribution.BRAND_NAME}",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.secondary,
      )
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSignatureInkStrokes(
    strokes: List<List<Offset>>,
    primaryColor: Color,
    highlightColor: Color,
    strokeWidthPx: Float = 5.8f,
) {
  val metallicBrush =
      Brush.linearGradient(
          colors = listOf(primaryColor, highlightColor, primaryColor),
          start = Offset.Zero,
          end = Offset(size.width, size.height),
      )
  val glowColor = primaryColor.copy(alpha = 0.22f)

  strokes.forEach { stroke ->
    if (stroke.size >= 2) {
      val path = Path()
      val first = stroke.first()
      path.moveTo(first.x * size.width, first.y * size.height)
      for (i in 1 until stroke.size) {
        val prev = stroke[i - 1]
        val curr = stroke[i]
        val midX = ((prev.x + curr.x) * 0.5f) * size.width
        val midY = ((prev.y + curr.y) * 0.5f) * size.height
        path.quadraticTo(prev.x * size.width, prev.y * size.height, midX, midY)
      }
      val last = stroke.last()
      path.lineTo(last.x * size.width, last.y * size.height)
      drawPath(
          path = path,
          color = glowColor,
          style = Stroke(width = strokeWidthPx * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
      drawPath(
          path = path,
          brush = metallicBrush,
          style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    }
  }
}
