package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookingStatus
import com.example.data.model.ConsultationBooking
import com.example.data.model.ConsultationFormat
import com.example.data.model.LegalArticle
import com.example.data.model.LegalContentCatalog
import com.example.data.model.PaymentMethod
import com.example.data.model.UiState
import com.example.print.LegalPrintHelper
import com.example.print.PrintableLegalDocument
import com.example.ui.components.AboYoussefCopyrightCard
import com.example.ui.components.GoldGlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.SignaturePreviewBox
import com.example.ui.components.StatusPill

@Composable
fun LibraryAndBookingsScreen(
    isSignedIn: Boolean,
    showBookingsInitially: Boolean,
    bookingsState: UiState<List<ConsultationBooking>>?,
    onSubmitPaymentReference: (bookingId: String, ref: String) -> Unit,
    onUpdateClientNotes: (bookingId: String, notes: String) -> Unit,
    onCancelBooking: (bookingId: String) -> Unit,
    onDeleteBooking: (bookingId: String) -> Unit,
    onBookFromArticle: (packageId: String, areaTitle: String, summaryHint: String) -> Unit,
    onGoToPackages: () -> Unit,
    onRequireAccount: (String) -> Unit,
    onOpenPrintPreview: (PrintableLegalDocument) -> Unit = {},
    modifier: Modifier = Modifier,
) {
  var showingBookings by remember(showBookingsInitially) { mutableStateOf(showBookingsInitially) }
  var selectedCategory by remember { mutableStateOf("all") }

  var paymentDialogBooking by remember { mutableStateOf<ConsultationBooking?>(null) }
  var paymentRefInput by remember { mutableStateOf("") }

  var notesDialogBooking by remember { mutableStateOf<ConsultationBooking?>(null) }
  var notesInput by remember { mutableStateOf("") }

  var cancelDialogBooking by remember { mutableStateOf<ConsultationBooking?>(null) }

  val filteredArticles =
      remember(selectedCategory) {
        if (selectedCategory == "all") {
          LegalContentCatalog.articles
        } else {
          LegalContentCatalog.articles.filter { it.categoryId == selectedCategory }
        }
      }

  val bookingsCount = (bookingsState as? UiState.Success)?.data?.size ?: 0

  Box(
      modifier = modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
  ) {
    Column(modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()) {
      // Top Segmented Switch
      SingleChoiceSegmentedButtonRow(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
      ) {
        SegmentedButton(
            selected = !showingBookings,
            onClick = { showingBookings = false },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            colors =
                SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.primary,
                ),
            modifier = Modifier.testTag("tab_library_segment"),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.MenuBook,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("المكتبة القانونية")
          }
        }
        SegmentedButton(
            selected = showingBookings,
            onClick = { showingBookings = true },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            colors =
                SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.primary,
                ),
            modifier = Modifier.testTag("tab_bookings_segment"),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.ReceiptLong,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isSignedIn) "حجوزاتي ($bookingsCount)" else "حجوزاتي")
          }
        }
      }

      if (!showingBookings) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            SectionTitleRow(
                title = "المكتبة القانونية المصرية",
                subtitle = "أدلة عملية لفهم حقوقك قبل اتخاذ أي إجراء قانوني",
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              item {
                FilterChip(
                    selected = selectedCategory == "all",
                    onClick = { selectedCategory = "all" },
                    label = { Text("الكل") },
                )
              }
              items(LegalContentCatalog.practiceAreas) { area ->
                FilterChip(
                    selected = selectedCategory == area.id,
                    onClick = { selectedCategory = area.id },
                    label = { Text(area.titleAr) },
                )
              }
            }
          }

          items(filteredArticles, key = { it.id }) { article ->
            ExpandableArticleCard(
                article = article,
                onConsultClick = {
                  val areaTitle =
                      LegalContentCatalog.practiceAreas
                          .firstOrNull { it.id == article.categoryId }
                          ?.titleAr
                          ?: LegalContentCatalog.practiceAreas.first().titleAr
                  onBookFromArticle(
                      article.recommendedPackageId,
                      areaTitle,
                      "استفسار بخصوص: ${article.titleAr}",
                  )
                },
            )
          }

          item { AboYoussefCopyrightCard() }

          item { Spacer(modifier = Modifier.height(16.dp)) }
        }
      } else if (!isSignedIn || bookingsState == null) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
          GoldGlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                  imageVector = Icons.Filled.Lock,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(24.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                  text = "سجل الحجوزات والمستندات الموثقة",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text =
                    "لعرض حجوزاتك السابقة وإيصالات السداد وتوقيعاتك الإلكترونية المختومة بالوقت الفعلي، يرجى تسجيل الدخول بحساب Google عبر صفحة حسابي.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
            GoldPrimaryButton(
                text = "الدخول لعرض حجوزاتي",
                onClick = {
                  onRequireAccount("سجّل الدخول بحساب Google لعرض سجل حجوزاتك ومستنداتك الموقّعة.")
                },
                icon = Icons.Filled.VerifiedUser,
                testTagName = "bookings_require_account_button",
            )
          }
        }
      } else {
        when (bookingsState) {
          UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
          }
          is UiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
              GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "تعذر تحميل سجل الحجوزات",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = bookingsState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
          is UiState.Success -> {
            val bookings = bookingsState.data
            if (bookings.isEmpty()) {
              Box(
                  modifier = Modifier.fillMaxSize().padding(24.dp),
                  contentAlignment = Alignment.Center,
              ) {
                GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                  Image(
                      painter = painterResource(id = R.drawable.img_legal_seal_emerald_1796857343409),
                      contentDescription = null,
                      modifier =
                          Modifier.fillMaxWidth()
                              .height(150.dp)
                              .clip(RoundedCornerShape(16.dp)),
                      contentScale = ContentScale.Crop,
                  )
                  Spacer(modifier = Modifier.height(14.dp))
                  Text(
                      text = "لا توجد حجوزات مسجلة حتى الآن",
                      style = MaterialTheme.typography.titleLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                      text =
                          "احجز أول استشارة قانونية لك مع مستشارة مها عماد إبراهيم وتابع حالة السداد والتوقيع الإلكتروني هنا مباشرة.",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.height(16.dp))
                  GoldPrimaryButton(
                      text = "استعراض الباقات والحجز",
                      onClick = onGoToPackages,
                      icon = Icons.AutoMirrored.Filled.ArrowForward,
                      testTagName = "empty_bookings_cta",
                  )
                }
              }
            } else {
              LazyColumn(
                  modifier = Modifier.fillMaxSize(),
                  contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                  verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                items(bookings, key = { it.id }) { booking ->
                  BookingRecordCard(
                      booking = booking,
                      onAddPaymentRef = {
                        paymentRefInput = booking.paymentReference.orEmpty()
                        paymentDialogBooking = booking
                      },
                      onEditNotes = {
                        notesInput = booking.clientNotes.orEmpty()
                        notesDialogBooking = booking
                      },
                      onRequestCancel = { cancelDialogBooking = booking },
                      onPrintPreview = {
                        onOpenPrintPreview(LegalPrintHelper.fromBooking(booking))
                      },
                      onDelete = { onDeleteBooking(booking.id) },
                  )
                }
                item { AboYoussefCopyrightCard() }
                item { Spacer(modifier = Modifier.height(16.dp)) }
              }
            }
          }
        }
      }
    }
  }

  // Submit Payment Reference Dialog
  paymentDialogBooking?.let { booking ->
    AlertDialog(
        onDismissRequest = { paymentDialogBooking = null },
        title = { Text("تأكيد مرجع السداد") },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text =
                    "أدخل رقم عملية التحويل عبر ${PaymentMethod.fromRaw(booking.paymentMethod).labelAr} للمبلغ ${booking.finalPriceEgp} ج.م:",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedTextField(
                value = paymentRefInput,
                onValueChange = { paymentRefInput = it },
                label = { Text("رقم المرجع / العملية") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
          }
        },
        confirmButton = {
          TextButton(
              onClick = {
                onSubmitPaymentReference(booking.id, paymentRefInput)
                paymentDialogBooking = null
              }
          ) {
            Text("إرسال للمراجعة")
          }
        },
        dismissButton = {
          TextButton(onClick = { paymentDialogBooking = null }) { Text("إلغاء") }
        },
    )
  }

  // Edit Client Notes Dialog
  notesDialogBooking?.let { booking ->
    AlertDialog(
        onDismissRequest = { notesDialogBooking = null },
        title = { Text("ملاحظات إضافية للمستشارة") },
        text = {
          OutlinedTextField(
              value = notesInput,
              onValueChange = { notesInput = it },
              label = { Text("أضف تفاصيل أو مستندات ستُحضرها") },
              minLines = 3,
              maxLines = 5,
              modifier = Modifier.fillMaxWidth(),
          )
        },
        confirmButton = {
          TextButton(
              onClick = {
                onUpdateClientNotes(booking.id, notesInput)
                notesDialogBooking = null
              }
          ) {
            Text("حفظ")
          }
        },
        dismissButton = {
          TextButton(onClick = { notesDialogBooking = null }) { Text("إلغاء") }
        },
    )
  }

  // Cancel Confirmation Dialog
  cancelDialogBooking?.let { booking ->
    AlertDialog(
        onDismissRequest = { cancelDialogBooking = null },
        title = { Text("إلغاء موعد الاستشارة") },
        text = { Text("هل أنت متأكد من رغبتك في إلغاء حجز \"${booking.packageTitle}\"؟") },
        confirmButton = {
          TextButton(
              onClick = {
                onCancelBooking(booking.id)
                cancelDialogBooking = null
              }
          ) {
            Text("تأكيد الإلغاء", color = MaterialTheme.colorScheme.error)
          }
        },
        dismissButton = {
          TextButton(onClick = { cancelDialogBooking = null }) { Text("تراجع") }
        },
    )
  }
}

@Composable
private fun ExpandableArticleCard(
    article: LegalArticle,
    onConsultClick: () -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  GoldGlassCard(
      onClick = { expanded = !expanded },
      modifier = Modifier.fillMaxWidth().testTag("article_card_${article.id}"),
  ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Text(
            text = "${article.categoryTitleAr} • ${article.readTimeAr}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
      Icon(
          imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = if (expanded) "طي المقال" else "قراءة المقال",
          tint = MaterialTheme.colorScheme.primary,
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = article.titleAr,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = article.summaryAr,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    AnimatedVisibility(visible = expanded) {
      Column(
          modifier = Modifier.padding(top = 12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Text(
            text = "أبرز النقاط القانونية:",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        article.keyPointsAr.forEach { point ->
          Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 2.dp).size(16.dp),
            )
            Text(
                text = point,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
        GoldPrimaryButton(
            text = "استشر مستشارة مها في هذا الموضوع",
            onClick = onConsultClick,
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            testTagName = "article_cta_${article.id}",
        )
      }
    }
  }
}

@Composable
private fun BookingRecordCard(
    booking: ConsultationBooking,
    onAddPaymentRef: () -> Unit,
    onEditNotes: () -> Unit,
    onRequestCancel: () -> Unit,
    onPrintPreview: () -> Unit,
    onDelete: () -> Unit,
) {
  val status = BookingStatus.fromRaw(booking.status)
  val format = ConsultationFormat.fromRaw(booking.format)
  val paymentMethod = PaymentMethod.fromRaw(booking.paymentMethod)
  val isEditable =
      status == BookingStatus.PENDING_PAYMENT || status == BookingStatus.UNDER_REVIEW

  GoldGlassCard(
      highlighted = isEditable,
      modifier = Modifier.fillMaxWidth().testTag("booking_card_${booking.id}"),
  ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
      StatusPill(status = status)
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "${booking.finalPriceEgp} ج.م",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        IconButton(
            onClick = onDelete,
            modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "حذف السجل",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = booking.packageTitle,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
        text = "${booking.practiceArea} • ${format.labelAr}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.tertiary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "الموعد: ${booking.preferredDate} — ${booking.preferredSlot}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
        text =
            "السداد: ${paymentMethod.labelAr}" +
                if (!booking.paymentReference.isNullOrBlank()) {
                  " (مرجع: ${booking.paymentReference})"
                } else {
                  ""
                },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (booking.signatureVector.isNotBlank()) {
      Spacer(modifier = Modifier.height(10.dp))
      SignaturePreviewBox(
          signerName = booking.signerName.ifBlank { booking.clientName },
          signatureVector = booking.signatureVector,
          documentHash = booking.documentHash,
          signedAt = booking.signedAt ?: booking.createdAt,
      )
    }

    if (!booking.clientNotes.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(8.dp))
      Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
            text = "ملاحظتك: ${booking.clientNotes}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(10.dp),
        )
      }
    }

    if (isEditable) {
      Spacer(modifier = Modifier.height(12.dp))
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
            onClick = onAddPaymentRef,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        ) {
          Icon(
              imageVector = Icons.Filled.Payments,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("مرجع السداد", style = MaterialTheme.typography.labelMedium)
        }
        OutlinedButton(
            onClick = onEditNotes,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Icon(
              imageVector = Icons.Filled.EditNote,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("ملاحظة", style = MaterialTheme.typography.labelMedium)
        }
        IconButton(
            onClick = onRequestCancel,
            modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
              imageVector = Icons.Filled.Cancel,
              contentDescription = "إلغاء الحجز",
              tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
    OutlinedButton(
        onClick = onPrintPreview,
        modifier =
            Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("booking_print_preview_${booking.id}"),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary),
        shape = RoundedCornerShape(14.dp),
    ) {
      Icon(
          imageVector = Icons.Filled.Print,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
          text = "معاينة السند قبل الطباعة الملونة",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.secondary,
      )
    }
  }
}
