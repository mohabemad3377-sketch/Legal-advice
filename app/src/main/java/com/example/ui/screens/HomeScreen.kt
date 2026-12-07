package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ConsultationPackage
import com.example.data.model.LegalArticle
import com.example.data.model.LegalContentCatalog
import com.example.data.model.PracticeArea
import com.example.data.model.PracticeIcon
import com.example.ui.components.GoldGlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PracticeAreaDetailSheet
import com.example.ui.components.SectionTitleRow

@Composable
fun HomeScreen(
    userName: String,
    activeBookingsCount: Int,
    onNavigateToBooking: (packageId: String?, areaTitle: String?) -> Unit,
    onNavigateToAi: () -> Unit,
    onNavigateToLibrary: (openBookings: Boolean) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var selectedPracticeArea by remember { mutableStateOf<PracticeArea?>(null) }
  val featuredPackage = remember { LegalContentCatalog.packages.first { it.featured } }
  val previewArticles = remember { LegalContentCatalog.articles.take(2) }

  Box(
      modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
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
                text = "مرحباً، ${userName.ifBlank { "عميلنا العزيز" }}",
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
            if (activeBookingsCount > 0) {
              Surface(
                  onClick = { onNavigateToLibrary(true) },
                  shape = RoundedCornerShape(50),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  border =
                      BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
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
            IconButton(
                onClick = onSignOut,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("sign_out_button"),
            ) {
              Icon(
                  imageVector = Icons.AutoMirrored.Filled.Logout,
                  contentDescription = "تسجيل الخروج",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Executive Sovereign Hero Card
      item {
        GoldGlassCard(
            highlighted = true,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(190.dp)) {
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
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.15f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                )
                            )
                        )
            )
            Row(
                modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
              Image(
                  painter = painterResource(id = R.drawable.img_app_icon_emblem_1796680573888),
                  contentDescription = null,
                  modifier = Modifier.size(54.dp).clip(CircleShape),
                  contentScale = ContentScale.Crop,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                    text = "مستشارة",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "مها عماد إبراهيم",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Maha Emad Ibrahim",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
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
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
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
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Balance,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                )
              }
            }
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
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
                imageVector = Icons.Filled.LocalOffer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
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

      // 4 Egyptian Practice Areas
      item {
        SectionTitleRow(
            title = "التخصصات القانونية المصرية",
            subtitle = "اضغط على أي تخصص لاستعراض الخدمات والحجز",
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

      // Cairo Office Branches & Direct Contact
      item {
        SectionTitleRow(
            title = "فروع المكتب والتواصل المباشر",
            subtitle = "${LegalContentCatalog.OFFICE_BRAND_NAME} — القاهرة",
        )
        Spacer(modifier = Modifier.height(10.dp))
        GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
          LegalContentCatalog.officeBranches.forEachIndexed { index, (branchTitle, address) ->
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                  imageVector = Icons.Filled.LocationOn,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(top = 2.dp).size(20.dp),
              )
              Column {
                Text(
                    text = branchTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
            if (index < LegalContentCatalog.officeBranches.lastIndex) {
              Spacer(modifier = Modifier.height(10.dp))
            }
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
                  context.startActivity(intent)
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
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
                  context.startActivity(intent)
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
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
        }
      }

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
      onClick = onClick,
      modifier = Modifier.fillMaxWidth().testTag("practice_area_${area.id}"),
  ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(50.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
              imageVector = icon,
              contentDescription = area.titleAr,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(26.dp),
          )
        }
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
            text = area.titleAr,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = area.subtitleAr,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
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
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = pkg.summaryAr,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(10.dp))
    pkg.featuresAr.forEach { feature ->
      Row(
          modifier = Modifier.padding(vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = feature,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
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
      Icon(
          imageVector = Icons.Filled.MenuBook,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
          text = "${article.categoryTitleAr} • ${article.readTimeAr}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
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
