package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BrandAttribution
import com.example.data.model.ConsultationPackage
import com.example.data.model.LegalArticle
import com.example.data.model.LegalContentCatalog
import com.example.data.model.PracticeArea
import com.example.data.model.PracticeIcon
import com.example.security.DocumentIntegrity
import com.example.ui.components.AboYoussefCopyrightCard
import com.example.ui.components.BilingualLanguageBadge
import com.example.ui.components.GoldGlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.PracticeAreaDetailSheet
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.SovereignEmblemAvatar
import com.example.ui.components.emeraldLuxuryBackdrop
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LuxuryTextStyles

@Composable
fun HomeScreen(
    isSignedIn: Boolean,
    isAccountVerified: Boolean,
    userName: String,
    activeBookingsCount: Int,
    onToggleQuickTheme: () -> Unit = {},
    onPreviewOfficePrint: () -> Unit = {},
    onNavigateToBooking: (packageId: String?, areaTitle: String?) -> Unit,
    onNavigateToAi: () -> Unit,
    onNavigateToLibrary: (openBookings: Boolean) -> Unit,
    onNavigateToAccount: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val isDarkTheme = LocalIsDarkTheme.current
  var selectedPracticeArea by remember { mutableStateOf<PracticeArea?>(null) }
  val featuredPackage = remember { LegalContentCatalog.packages.first { it.featured } }
  val previewArticles = remember { LegalContentCatalog.articles.take(2) }

  Box(
      modifier = modifier.fillMaxSize().emeraldLuxuryBackdrop(),
      contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // Top Client Bar
      item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
                text =
                    if (isSignedIn) {
                      "مرحباً، ${userName.ifBlank { "عميلنا العزيز" }}"
                    } else {
                      "مرحباً، ضيفنا الكريم"
                    },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = LegalContentCatalog.OFFICE_BRAND_NAME,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
                onClick = onToggleQuickTheme,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border =
                    BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.52f),
                    ),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("theme_quick_toggle_button"),
            ) {
              Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription =
                        if (isDarkTheme) "التبديل إلى الوضع الفاتح" else "التبديل إلى الوضع الغامق",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (isDarkTheme) "فاتح" else "غامق",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            if (isSignedIn && activeBookingsCount > 0) {
              Surface(
                  onClick = { onNavigateToLibrary(true) },
                  shape = RoundedCornerShape(50),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  border =
                      BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)),
                  modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Text(
                    text = "$activeBookingsCount حجز نشط",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
              }
            }

            Surface(
                onClick = onNavigateToAccount,
                shape = RoundedCornerShape(50),
                color =
                    if (isAccountVerified) {
                      MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f)
                    } else {
                      MaterialTheme.colorScheme.primaryContainer
                    },
                border =
                    BorderStroke(
                        1.dp,
                        if (isAccountVerified) {
                          MaterialTheme.colorScheme.secondary.copy(alpha = 0.58f)
                        } else {
                          MaterialTheme.colorScheme.primary.copy(alpha = 0.58f)
                        },
                    ),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("home_account_pill"),
            ) {
              Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                    imageVector =
                        if (isAccountVerified) Icons.Filled.VerifiedUser else Icons.Filled.AccountCircle,
                    contentDescription = "حسابي",
                    tint =
                        if (isAccountVerified) {
                          MaterialTheme.colorScheme.secondary
                        } else {
                          MaterialTheme.colorScheme.primary
                        },
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text =
                        when {
                          !isSignedIn -> "دخول سريع"
                          isAccountVerified -> "حساب موثّق"
                          else -> "أكمل التوثيق"
                        },
                    style = MaterialTheme.typography.labelMedium,
                    color =
                        if (isAccountVerified) {
                          MaterialTheme.colorScheme.secondary
                        } else {
                          MaterialTheme.colorScheme.primary
                        },
                )
              }
            }
          }
        }
      }

      // Executive Sovereign Hero Card harmonized with Royal Emerald & Gold Crest
      item {
        GoldGlassCard(
            highlighted = true,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(206.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_cairo_chamber_1796680575334),
                contentDescription = stringResource(R.string.counselor_full_title),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.34f else 0.18f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.80f else 0.86f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                                )
                            )
                        )
            )
            Row(
                modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
              SovereignEmblemAvatar(size = 66.dp)
              Spacer(modifier = Modifier.width(14.dp))
              Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "مستشارة",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "مها عماد إبراهيم",
                    style = LuxuryTextStyles.CalligraphicCounselorName,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "MAHA EMAD IBRAHIM",
                    style = LuxuryTextStyles.EngravedLatinDisplay,
                    color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
                text =
                    "استشارات قانونية متخصصة في قوانين جمهورية مصر العربية — صياغة محكمة، تمثيل قانوني راقٍ، وحماية استباقية لحقوقك واستثماراتك.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              GoldPrimaryButton(
                  text = "احجز استشارتك الآن",
                  onClick = { onNavigateToBooking(null, null) },
                  modifier = Modifier.weight(1f),
                  icon = Icons.Filled.CalendarMonth,
                  testTagName = "home_book_now_button",
              )
            }
          }
        }
      }

      // Quick Conversion Funnel Row (AI Triage vs Express Booking)
      item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          GoldGlassCard(
              onClick = onNavigateToAi,
              modifier = Modifier.weight(1f).testTag("home_ai_triage_card"),
          ) {
            LuxuryIconBadge(icon = Icons.Filled.AutoAwesome, size = 44.dp, iconSize = 22.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "المستشار الذكي",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "اشرح قضيتك واحصل على التوجيه والباقة المناسبة فوراً",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
          }

          GoldGlassCard(
              onClick = { onNavigateToBooking("express_30", null) },
              modifier = Modifier.weight(1f).testTag("home_express_card"),
          ) {
            LuxuryIconBadge(
                icon = Icons.Filled.Balance,
                size = 44.dp,
                iconSize = 22.dp,
                accentSecondary = true,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "استشارة فورية",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "رد خلال ساعتين • تبدأ من 650 ج.م شاملة التقييم",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      // Marketing Promo Banner
      item {
        Surface(
            onClick = { onNavigateToBooking(featuredPackage.id, null) },
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.58f)),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
          ) {
            LuxuryIconBadge(icon = Icons.Filled.LocalOffer, size = 40.dp, iconSize = 20.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                  text = "عرض إطلاق المنصة القانونية",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.tertiary,
              )
              Text(
                  text = "استخدم كود MAHA10 لخصم 10% أو EGYPT2030 لخصم 15% عند الحجز",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Bilingual Egyptian Legal Practice Areas
      item {
        SectionTitleRow(
            title = "التخصصات القانونية المعتمدة",
            subtitle = "Egyptian Legal Advisory (AR | EN) — اضغط لاستعراض الخدمات والحجز",
        )
      }

      items(LegalContentCatalog.practiceAreas, key = { it.id }) { area ->
        PracticeAreaCard(area = area, onClick = { selectedPracticeArea = area })
      }

      // Featured Package Spotlight
      item {
        SectionTitleRow(
            title = "الباقة الأكثر طلباً",
            actionLabel = "كل الباقات",
            onActionClick = { onNavigateToBooking(null, null) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        FeaturedPackageCard(
            pkg = featuredPackage,
            onBookClick = { onNavigateToBooking(featuredPackage.id, null) },
        )
      }

      // Marketing Legal Articles Preview
      item {
        SectionTitleRow(
            title = "من المكتبة القانونية",
            subtitle = "أدلة قانونية مبسطة لحماية حقوقك في مصر",
            actionLabel = "المزيد",
            onActionClick = { onNavigateToLibrary(false) },
        )
      }

      items(previewArticles, key = { it.id }) { article ->
        HomeArticlePreviewCard(
            article = article,
            onClick = { onNavigateToLibrary(false) },
        )
      }

      // Sovereign Counselor Official Identity Card (Beautified edition of official folder cover)
      item {
        SectionTitleRow(
            title = "البيانات الأساسية والمقر الرئيسي المعتمد",
            subtitle = "${LegalContentCatalog.OFFICE_BRAND_NAME} — القاهرة",
        )
        Spacer(modifier = Modifier.height(10.dp))
        GoldGlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
          Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            SovereignEmblemAvatar(
                size = 80.dp,
                contentDescription = LegalContentCatalog.COUNSELOR_NAME_AR,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "مستشارة",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "مها عماد إبراهيم",
                style = LuxuryTextStyles.CalligraphicCounselorName,
                color = MaterialTheme.colorScheme.tertiary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "MAHA EMAD IBRAHIM",
                style = LuxuryTextStyles.EngravedLatinDisplay,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = LegalContentCatalog.COUNSELOR_TITLE_AR,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
          }

          Spacer(modifier = Modifier.height(14.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
          Spacer(modifier = Modifier.height(14.dp))

          LegalContentCatalog.officeBranches.forEach { (branchTitle, address) ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalAlignment = Alignment.Top,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                LuxuryIconBadge(
                    icon = Icons.Filled.LocationOn,
                    size = 38.dp,
                    iconSize = 20.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                      text = branchTitle,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.tertiary,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                      text = address,
                      style = MaterialTheme.typography.bodyLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                IconButton(
                    onClick = {
                      clipboardManager.setText(AnnotatedString(address))
                      onShowMessage("تم نسخ عنوان مكتب القاهرة المعتمد بنجاح")
                    },
                    modifier =
                        Modifier.minimumInteractiveComponentSize().testTag("copy_address_button"),
                ) {
                  Icon(
                      imageVector = Icons.Filled.ContentCopy,
                      contentDescription = "نسخ العنوان",
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            LuxuryIconBadge(
                icon = Icons.Filled.Schedule,
                size = 34.dp,
                iconSize = 18.dp,
                accentSecondary = true,
            )
            Text(
                text = LegalContentCatalog.OFFICE_HOURS_AR,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Spacer(modifier = Modifier.height(14.dp))
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
                onClick = {
                  val intent =
                      Intent(
                          Intent.ACTION_VIEW,
                          Uri.parse("https://wa.me/${LegalContentCatalog.WHATSAPP_E164}"),
                      )
                  DocumentIntegrity.launchExternalSafely(context, intent) {
                    onShowMessage(
                        "رقم واتساب المكتب: ${LegalContentCatalog.WHATSAPP_DISPLAY} (لا يوجد متصفح أو واتساب مثبت)"
                    )
                  }
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(14.dp),
            ) {
              Icon(
                  imageVector = Icons.Filled.Chat,
                  contentDescription = "واتساب",
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                  text = "واتساب ${LegalContentCatalog.WHATSAPP_DISPLAY}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.secondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
              )
            }

            OutlinedButton(
                onClick = {
                  val intent =
                      Intent(
                          Intent.ACTION_DIAL,
                          Uri.parse("tel:${LegalContentCatalog.PHONE_DISPLAY}"),
                      )
                  DocumentIntegrity.launchExternalSafely(context, intent) {
                    onShowMessage(
                        "هاتف المكتب المباشر: ${LegalContentCatalog.PHONE_DISPLAY}"
                    )
                  }
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(14.dp),
            ) {
              Icon(
                  imageVector = Icons.Filled.Call,
                  contentDescription = "اتصال",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                  text = "اتصال ${LegalContentCatalog.PHONE_DISPLAY}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          OutlinedButton(
              onClick = {
                val cardText =
                    "${LegalContentCatalog.COUNSELOR_NAME_AR} (${LegalContentCatalog.COUNSELOR_NAME_EN})\n" +
                        "${LegalContentCatalog.COUNSELOR_TITLE_AR}\n" +
                        "العنوان: ${LegalContentCatalog.OFFICE_ADDRESS_AR}\n" +
                        "واتساب: ${LegalContentCatalog.WHATSAPP_DISPLAY}\n" +
                        "هاتف: ${LegalContentCatalog.PHONE_DISPLAY}\n" +
                        "© ${BrandAttribution.BRAND_NAME}"
                val shareIntent =
                    Intent(Intent.ACTION_SEND).apply {
                      type = "text/plain"
                      putExtra(Intent.EXTRA_SUBJECT, LegalContentCatalog.OFFICE_BRAND_NAME)
                      putExtra(Intent.EXTRA_TEXT, cardText)
                    }
                DocumentIntegrity.launchExternalSafely(
                    context,
                    Intent.createChooser(shareIntent, "مشاركة بيانات مكتب مستشارة مها عماد إبراهيم"),
                ) {
                  clipboardManager.setText(AnnotatedString(cardText))
                  onShowMessage("تم نسخ بطاقة بيانات المكتب للمشاركة")
                }
              },
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("share_office_card_button"),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
              shape = RoundedCornerShape(14.dp),
          ) {
            Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = "مشاركة بطاقة المكتب",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "مشاركة بطاقة التواصل الرسمية للمستشارة",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          GoldPrimaryButton(
              text = "معاينة قبل الطباعة الرقمية الملونة",
              onClick = onPreviewOfficePrint,
              icon = Icons.Filled.Print,
              modifier = Modifier.fillMaxWidth(),
              testTagName = "print_preview_office_card_button",
          )
        }
      }

      item { AboYoussefCopyrightCard() }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }

  selectedPracticeArea?.let { area ->
    PracticeAreaDetailSheet(
        area = area,
        onDismiss = { selectedPracticeArea = null },
        onBookArea = { chosen ->
          selectedPracticeArea = null
          onNavigateToBooking(chosen.recommendedPackageId, chosen.titleAr)
        },
    )
  }
}

@Composable
private fun PracticeAreaCard(area: PracticeArea, onClick: () -> Unit) {
  val icon =
      when (area.icon) {
        PracticeIcon.FAMILY -> Icons.Filled.FamilyRestroom
        PracticeIcon.REAL_ESTATE -> Icons.Filled.Apartment
        PracticeIcon.CORPORATE -> Icons.Filled.BusinessCenter
        PracticeIcon.GENERAL -> Icons.Filled.Balance
      }

  GoldGlassCard(
      highlighted = false,
      onClick = onClick,
      modifier = Modifier.fillMaxWidth().testTag("practice_area_${area.id}"),
  ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
      LuxuryIconBadge(
          icon = icon,
          size = 52.dp,
          iconSize = 26.dp,
          contentDescription = "${area.titleAr} - ${area.titleEn}",
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
              text = area.titleAr,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(6.dp))
          BilingualLanguageBadge()
        }
        Text(
            text = area.titleEn,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = area.subtitleAr,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = area.subtitleEn,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        area.services.take(2).forEach { svc ->
          Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
              modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
          ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
              Text(
                  text = "• ${svc.titleAr}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
              )
              Text(
                  text = svc.titleEn,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.tertiary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.width(6.dp))
      Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(top = 12.dp).size(20.dp),
      )
    }
  }
}

@Composable
private fun FeaturedPackageCard(pkg: ConsultationPackage, onBookClick: () -> Unit) {
  GoldGlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        if (!pkg.badgeAr.isNullOrBlank()) {
          Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primary,
          ) {
            Text(
                text = pkg.badgeAr,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
          }
        }
        BilingualLanguageBadge()
      }
      Text(
          text = "${pkg.priceEgp} ج.م",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.primary,
      )
    }
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = "${pkg.titleAr} (${pkg.durationAr})",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
        text = "${pkg.titleEn} • ${pkg.durationEn}",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = pkg.summaryAr,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = pkg.summaryEn,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
    )
    Spacer(modifier = Modifier.height(10.dp))
    pkg.features.forEach { feature ->
      Row(
          modifier = Modifier.padding(vertical = 3.dp),
          verticalAlignment = Alignment.Top,
      ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(top = 2.dp).size(16.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
              text = feature.titleAr,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
              text = feature.titleEn,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.tertiary,
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(14.dp))
    GoldPrimaryButton(
        text = "احجز ${pkg.titleAr}",
        onClick = onBookClick,
        modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun HomeArticlePreviewCard(article: LegalArticle, onClick: () -> Unit) {
  GoldGlassCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      LuxuryIconBadge(icon = Icons.Filled.MenuBook, size = 34.dp, iconSize = 18.dp)
      Spacer(modifier = Modifier.width(10.dp))
      Text(
          text = "${article.categoryTitleAr} • ${article.readTimeAr}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = article.titleAr,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = article.summaryAr,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
  }
}
