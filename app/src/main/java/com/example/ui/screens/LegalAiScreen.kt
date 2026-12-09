package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AiChatMessage
import com.example.data.model.LegalContentCatalog
import com.example.ui.components.AboYoussefCopyrightCard
import com.example.ui.components.GoldGlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryIconBadge
import com.example.viewmodel.LegalAiViewModel

@Composable
fun LegalAiScreen(
    isSignedIn: Boolean,
    isAccountVerified: Boolean,
    viewModel: LegalAiViewModel?,
    onBookRecommendedPackage: (packageId: String, caseHint: String) -> Unit,
    onRequireAccount: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
  val readyForService = isSignedIn && isAccountVerified && viewModel != null

  if (!readyForService) {
    GuestLegalAiPreviewScreen(
        isSignedIn = isSignedIn,
        onRequireAccount = onRequireAccount,
        modifier = modifier,
    )
    return
  }

  val activeViewModel = viewModel
  val messages by activeViewModel.messages.collectAsStateWithLifecycle()
  val isGenerating by activeViewModel.isGenerating.collectAsStateWithLifecycle()
  val errorMessage by activeViewModel.errorMessage.collectAsStateWithLifecycle()

  var promptInput by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  Box(
      modifier = modifier.fillMaxSize().imePadding(),
      contentAlignment = Alignment.TopCenter,
  ) {
    Column(modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()) {
      // Header + Disclaimer Banner
      Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        AiHeaderRow()
        AiDisclaimerCard()

        // Quick Egyptian Legal Prompts
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(LegalContentCatalog.quickAiPrompts) { suggestion ->
            Surface(
                onClick = {
                  if (!isGenerating) {
                    activeViewModel.sendMessage(suggestion)
                  }
                },
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border =
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text(
                  text = suggestion,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
              )
            }
          }
        }
      }

      // Chat Messages List
      LazyColumn(
          state = listState,
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(messages, key = { it.id }) { msg ->
          AiChatBubble(
              message = msg,
              onBookPackage = { pkgId ->
                val lastUserQuery = messages.lastOrNull { it.fromUser }?.text.orEmpty()
                onBookRecommendedPackage(pkgId, lastUserQuery)
              },
          )
        }
      }

      if (!errorMessage.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
        ) {
          Text(
              text = errorMessage.orEmpty(),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(12.dp),
          )
        }
      }

      // Bottom Input Bar
      Surface(
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
              value = promptInput,
              onValueChange = { promptInput = it },
              placeholder = { Text("اكتب سؤالك أو تفاصيل مشكلتك القانونية...") },
              maxLines = 3,
              enabled = !isGenerating,
              colors =
                  OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = MaterialTheme.colorScheme.primary,
                      unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                  ),
              modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
          )

          Surface(
              shape = RoundedCornerShape(16.dp),
              color =
                  if (promptInput.isNotBlank() && !isGenerating) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.surfaceVariant
                  },
              modifier = Modifier.size(52.dp),
          ) {
            if (isGenerating) {
              Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp,
                )
              }
            } else {
              IconButton(
                  onClick = {
                    val text = promptInput.trim()
                    if (text.isNotEmpty()) {
                      promptInput = ""
                      activeViewModel.sendMessage(text)
                    }
                  },
                  enabled = promptInput.isNotBlank(),
                  modifier = Modifier.fillMaxSize().testTag("ai_send_button"),
              ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "إرسال",
                    tint =
                        if (promptInput.isNotBlank()) {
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
  }
}

@Composable
private fun GuestLegalAiPreviewScreen(
    isSignedIn: Boolean,
    onRequireAccount: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
  Box(
      modifier = modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item { AiHeaderRow() }
      item { AiDisclaimerCard() }

      item {
        GoldGlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "معاينة خدمة المستشار الذكي",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
              text =
                  "يقوم المستشار الذكي بتصنيف استفسارك وفق القانون المصري وترشيح الباقة الأنسب لك قبل الحجز. لحماية خصوصية استشاراتك، يرجى تسجيل الدخول وتوثيق حسابك أولاً.",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(14.dp))
          GoldPrimaryButton(
              text =
                  if (!isSignedIn) {
                    "الدخول وتفعيل المستشار الذكي"
                  } else {
                    "استكمال التوثيق لتشغيل المستشار الذكي"
                  },
              onClick = {
                onRequireAccount(
                    if (!isSignedIn) {
                      "يرجى تسجيل الدخول السريع واستكمال الموافقات لاستخدام المستشار القانوني الذكي."
                    } else {
                      "أكمل توثيق حسابك وإقرارات الخصوصية لتفعيل خدمة المستشار القانوني الذكي."
                    }
                )
              },
              icon = Icons.Filled.VerifiedUser,
              testTagName = "ai_require_account_button",
          )
        }
      }

      item {
        Text(
            text = "نماذج استفسارات يغطيها المستشار الذكي:",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
      }

      items(LegalContentCatalog.quickAiPrompts) { suggestion ->
        GoldGlassCard(
            onClick = {
              onRequireAccount("سجّل دخولك ووثّق حسابك لبدء المحادثة حول: $suggestion")
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
                text = suggestion,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      item { AboYoussefCopyrightCard() }
    }
  }
}

@Composable
private fun AiHeaderRow() {
  Row(verticalAlignment = Alignment.CenterVertically) {
    LuxuryIconBadge(
        icon = Icons.Filled.AutoAwesome,
        size = 44.dp,
        iconSize = 22.dp,
    )
    Spacer(modifier = Modifier.width(10.dp))
    Column {
      Text(
          text = "المستشار القانوني الذكي",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
          text = "تصنيف أولي للقضايا وفق قوانين جمهورية مصر العربية",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun AiDisclaimerCard() {
  Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
          imageVector = Icons.Filled.Info,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
          text = stringResource(R.string.ai_disclaimer),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun AiChatBubble(
    message: AiChatMessage,
    onBookPackage: (String) -> Unit,
) {
  if (message.fromUser) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
      Surface(
          shape = RoundedCornerShape(18.dp, 4.dp, 18.dp, 18.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
          modifier = Modifier.widthIn(max = 340.dp),
      ) {
        Text(
            text = message.text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(14.dp),
        )
      }
    }
  } else {
    GoldGlassCard(
        highlighted = !message.streaming && message.recommendedPackageId != null,
        modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text =
                if (message.streaming) {
                  "جارٍ صياغة التوجيه القانوني..."
                } else {
                  "التوجيه المبدئي — مكتب مستشارة مها عماد"
                },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
          text = message.text.ifBlank { "..." },
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
      )

      val pkgId = message.recommendedPackageId
      if (!message.streaming && !pkgId.isNullOrBlank()) {
        val pkg = LegalContentCatalog.findPackage(pkgId)
        Spacer(modifier = Modifier.height(14.dp))
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                    )
                    .padding(12.dp)
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                  text = "الباقة المقترحة: ${pkg.titleAr}",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.weight(1f),
              )
              Text(
                  text = "${pkg.priceEgp} ج.م",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
              )
            }
            GoldPrimaryButton(
                text = "احجز هذه الباقة مع مستشارة مها",
                onClick = { onBookPackage(pkg.id) },
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                testTagName = "ai_convert_booking_button",
            )
          }
        }
      }
    }
  }
}
