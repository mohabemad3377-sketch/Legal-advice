package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ConsultationFormat
import com.example.data.model.ConsultationPackage
import com.example.data.model.LegalContentCatalog
import com.example.data.model.PaymentMethod
import com.example.print.LegalPrintHelper
import com.example.print.PrintableLegalDocument
import com.example.ui.components.AboYoussefCopyrightCard
import com.example.ui.components.BilingualLanguageBadge
import com.example.ui.components.GoldGlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.SignaturePadCanvas
import com.example.ui.components.SignaturePreviewBox
import com.example.viewmodel.BookingFormState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PackagesBookingScreen(
    isSignedIn: Boolean,
    isAccountVerified: Boolean,
    formState: BookingFormState,
    onSelectPackage: (ConsultationPackage) -> Unit,
    onSelectPracticeArea: (String) -> Unit,
    onSelectFormat: (ConsultationFormat) -> Unit,
    onSelectDate: (String) -> Unit,
    onSelectSlot: (String) -> Unit,
    onUpdateClientName: (String) -> Unit,
    onUpdateClientPhone: (String) -> Unit,
    onUpdateCaseSummary: (String) -> Unit,
    onUpdatePromoInput: (String) -> Unit,
    onApplyPromoCode: () -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onUpdatePaymentReference: (String) -> Unit,
    onUpdateSignerName: (String) -> Unit,
    onUpdateSignatureVector: (String) -> Unit,
    onSubmitBooking: () -> Unit,
    onClearConfirmation: () -> Unit,
    onRequireAccount: (String) -> Unit,
    onViewBookings: () -> Unit,
    onOpenPrintPreview: (PrintableLegalDocument) -> Unit = {},
    modifier: Modifier = Modifier,
) {
  val readyToSubmit = isSignedIn && isAccountVerified

  Box(
      modifier = modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      item {
        SectionTitleRow(
            title = "باقات الاستشارات المدفوعة",
            subtitle = "استكشف الباقات والأسعار، وأكمل التوقيع الإلكتروني لتوثيق حجزك",
        )
      }

      // Confirmation Receipt Banner with Tamper-Evident Signature Seal
      if (!formState.createdBookingId.isNullOrBlank()) {
        item {
          GoldGlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(28.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                    text = "تم تسجيل وتوقيع حجز الاستشارة بنجاح",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = "رقم الإيصال المرجعي: ${formState.createdBookingId.take(10).uppercase()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text =
                    "سيتواصل مكتب مستشارة مها عماد إبراهيم معك لتأكيد الموعد (${formState.preferredDate} • ${formState.preferredSlot}).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (formState.createdSignatureVector.isNotBlank() &&
                !formState.createdBookingHash.isNullOrBlank()
            ) {
              Spacer(modifier = Modifier.height(12.dp))
              SignaturePreviewBox(
                  signerName = formState.signerName.ifBlank { formState.clientName },
                  signatureVector = formState.createdSignatureVector,
                  documentHash = formState.createdBookingHash,
                  signedAt = null,
              )
            }

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = {
                  onOpenPrintPreview(
                      LegalPrintHelper.fromCreatedReceipt(
                          form = formState,
                          bookingId = formState.createdBookingId,
                          docHash = formState.createdBookingHash.orEmpty(),
                      )
                  )
                },
                modifier =
                    Modifier.fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("print_preview_receipt_button"),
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
                  text = "معاينة السند قبل الطباعة الرقمية الملونة",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.secondary,
              )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              GoldPrimaryButton(
                  text = "عرض حجوزاتي",
                  onClick = {
                    onClearConfirmation()
                    onViewBookings()
                  },
                  modifier = Modifier.weight(1f),
                  icon = Icons.Filled.ReceiptLong,
                  testTagName = "receipt_view_bookings_button",
              )
              OutlinedButton(
                  onClick = onClearConfirmation,
                  modifier = Modifier.minimumInteractiveComponentSize(),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Text("حجز جديد")
              }
            }
          }
        }
      }

      // Selectable Package Cards (Always open for discovery)
      items(LegalContentCatalog.packages, key = { it.id }) { pkg ->
        PackageSelectableCard(
            pkg = pkg,
            selected = pkg.id == formState.selectedPackage.id,
            onSelect = { onSelectPackage(pkg) },
        )
      }

      // Guided Booking Form
      item {
        SectionTitleRow(
            title = "تفاصيل حجز الاستشارة والتوقيع",
            subtitle = "الباقة المختارة: ${formState.selectedPackage.titleAr}",
        )
      }

      item {
        GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
          // 1. Practice Area Selection
          Text(
              text = "1. التخصص القانوني",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(8.dp))
          FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            LegalContentCatalog.practiceAreas.forEach { area ->
              val selected = formState.practiceAreaTitle == area.titleAr
              FilterChip(
                  selected = selected,
                  onClick = { onSelectPracticeArea(area.titleAr) },
                  label = { Text(area.titleAr, style = MaterialTheme.typography.labelMedium) },
                  colors =
                      FilterChipDefaults.filterChipColors(
                          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                          selectedLabelColor = MaterialTheme.colorScheme.primary,
                      ),
              )
            }
          }
          LegalContentCatalog.practiceAreas
              .firstOrNull { it.titleAr == formState.practiceAreaTitle }
              ?.let { activeArea ->
                Text(
                    text = activeArea.titleEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
              }

          Spacer(modifier = Modifier.height(16.dp))

          // 2. Consultation Channel
          Text(
              text = "2. صيغة الاستشارة",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(8.dp))
          FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ConsultationFormat.entries.forEach { fmt ->
              FilterChip(
                  selected = formState.format == fmt,
                  onClick = { onSelectFormat(fmt) },
                  label = { Text(fmt.labelAr, style = MaterialTheme.typography.labelMedium) },
                  colors =
                      FilterChipDefaults.filterChipColors(
                          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                          selectedLabelColor = MaterialTheme.colorScheme.primary,
                      ),
              )
            }
          }
          Text(
              text = formState.format.detailAr,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Spacer(modifier = Modifier.height(16.dp))

          // 3. Preferred Date & Time
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.CalendarToday,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "3. اليوم والوقت المفضل",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            LegalContentCatalog.availableDates.forEach { date ->
              FilterChip(
                  selected = formState.preferredDate == date,
                  onClick = { onSelectDate(date) },
                  label = { Text(date, style = MaterialTheme.typography.labelMedium) },
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "المواعيد المتاحة:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            LegalContentCatalog.availableSlots.forEach { slot ->
              FilterChip(
                  selected = formState.preferredSlot == slot,
                  onClick = { onSelectSlot(slot) },
                  label = { Text(slot, style = MaterialTheme.typography.labelMedium) },
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // 4. Client Information & Case Summary
          Text(
              text = "4. بيانات التواصل وملخص الموضوع",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(10.dp))

          val fieldColors =
              OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                  focusedLabelColor = MaterialTheme.colorScheme.primary,
              )

          OutlinedTextField(
              value = formState.clientName,
              onValueChange = onUpdateClientName,
              label = { Text("الاسم الكامل") },
              singleLine = true,
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth().testTag("booking_name_input"),
          )
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
              value = formState.clientPhone,
              onValueChange = onUpdateClientPhone,
              label = { Text("رقم الهاتف / الواتساب (مصر)") },
              placeholder = { Text("مثال: 01012345678") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth().testTag("booking_phone_input"),
          )
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
              value = formState.caseSummary,
              onValueChange = onUpdateCaseSummary,
              label = { Text("ملخص موجز للاستشارة أو القضية") },
              placeholder = { Text("اكتب تفاصيل مختصرة لمساعدة المستشارة على التحضير...") },
              minLines = 3,
              maxLines = 6,
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth().testTag("booking_summary_input"),
          )

          Spacer(modifier = Modifier.height(16.dp))

          // 5. Promo Code & Revenue Summary
          Text(
              text = "5. كود الخصم ووسيلة السداد",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
                value = formState.promoCodeInput,
                onValueChange = onUpdatePromoInput,
                label = { Text("كود الخصم (مثل MAHA10)") },
                singleLine = true,
                leadingIcon = {
                  Icon(
                      imageVector = Icons.Filled.LocalOffer,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                  )
                },
                colors = fieldColors,
                modifier = Modifier.weight(1f).testTag("promo_code_input"),
            )
            OutlinedButton(
                onClick = onApplyPromoCode,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("apply_promo_button"),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            ) {
              Text("تطبيق", color = MaterialTheme.colorScheme.primary)
            }
          }

          AnimatedVisibility(visible = !formState.promoMessage.isNullOrBlank()) {
            Text(
                text = formState.promoMessage.orEmpty(),
                style = MaterialTheme.typography.labelLarge,
                color =
                    if (formState.discountPercent > 0) {
                      MaterialTheme.colorScheme.secondary
                    } else {
                      MaterialTheme.colorScheme.error
                    },
                modifier = Modifier.padding(top = 6.dp),
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Payments,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "وسيلة الدفع المفضلة:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            PaymentMethod.entries.forEach { method ->
              FilterChip(
                  selected = formState.paymentMethod == method,
                  onClick = { onSelectPaymentMethod(method) },
                  label = { Text(method.labelAr, style = MaterialTheme.typography.labelMedium) },
              )
            }
          }
          Text(
              text = formState.paymentMethod.instructionAr,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
              value = formState.paymentReference,
              onValueChange = onUpdatePaymentReference,
              label = { Text("رقم مرجع التحويل (اختياري الآن)") },
              placeholder = { Text("يمكنك إضافته لاحقاً من شاشة حجوزاتي") },
              singleLine = true,
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth().testTag("payment_reference_input"),
          )

          Spacer(modifier = Modifier.height(16.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outline)
          Spacer(modifier = Modifier.height(14.dp))

          // 6. Tamper-Proof E-Signature & Server Timestamp Lock
          Text(
              text = "6. التوقيع الإلكتروني والختم الزمني غير القابل للتعديل",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(8.dp))

          OutlinedTextField(
              value = formState.signerName,
              onValueChange = onUpdateSignerName,
              label = { Text("اسم الموقّع القانوني") },
              singleLine = true,
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth().testTag("booking_signer_input"),
          )

          Spacer(modifier = Modifier.height(10.dp))

          SignaturePadCanvas(
              signatureVector = formState.signatureVector,
              onSignatureChanged = onUpdateSignatureVector,
              title = "توقيعك الإلكتروني لاعتماد المستند",
              subtitle =
                  "يُختم التوقيع تلقائياً بالوقت والتاريخ الفعلي من الخادم وبصمة SHA-256 لمنع التلاعب.",
              testTagPrefix = "booking_signature",
          )

          Spacer(modifier = Modifier.height(14.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outline)
          Spacer(modifier = Modifier.height(12.dp))

          // Net Price Breakdown
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("قيمة الباقة", style = MaterialTheme.typography.bodyLarge)
            Text("${formState.selectedPackage.priceEgp} ج.م", style = MaterialTheme.typography.bodyLarge)
          }
          if (formState.discountAmountEgp > 0L) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                  "الخصم (${formState.discountPercent}%)",
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.secondary,
              )
              Text(
                  "- ${formState.discountAmountEgp} ج.م",
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.secondary,
              )
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
                "الإجمالي المستحق",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                "${formState.finalPriceEgp} جنيه مصري",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
          }

          if (!readyToSubmit) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.Top,
              ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 2.dp).size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text =
                        if (!isSignedIn) {
                          "لاختبار الخدمة وتوثيق حجزك بتوقيعك الإلكتروني ووقت الخادم الفعلي، سيتم نقلك إلى صفحة حسابي لتسجيل الدخول واستكمال الموافقات اللازمة."
                        } else {
                          "حسابك متصل الآن — يلزم استكمال الموافقة على سياسة الخصوصية والتوقيع الإلكتروني في صفحة حسابي قبل اعتماد الحجز."
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          if (!formState.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                  text = formState.errorMessage,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(12.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          if (formState.isSubmitting) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
          } else if (readyToSubmit) {
            GoldPrimaryButton(
                text = "اعتماد التوقيع وحجز الاستشارة الآن",
                onClick = onSubmitBooking,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Filled.CheckCircle,
                testTagName = "submit_booking_button",
            )
          } else {
            GoldPrimaryButton(
                text =
                    if (!isSignedIn) {
                      "الانتقال لحسابي لإتمام الدخول والتوثيق"
                    } else {
                      "استكمال إجراءات التوثيق قبل الحجز"
                    },
                onClick = {
                  onRequireAccount(
                      if (!isSignedIn) {
                        "يلزم تسجيل الدخول السريع واستكمال الموافقات قبل إرسال حجز الاستشارة."
                      } else {
                        "أكمل بياناتك والموافقة على الخصوصية والتوقيع الإلكتروني ثم عُد لإتمام الحجز."
                      }
                  )
                },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Filled.VerifiedUser,
                testTagName = "booking_require_account_button",
            )
          }
        }
      }

      item { AboYoussefCopyrightCard() }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun PackageSelectableCard(
    pkg: ConsultationPackage,
    selected: Boolean,
    onSelect: () -> Unit,
) {
  GoldGlassCard(
      highlighted = selected,
      onClick = onSelect,
      modifier = Modifier.fillMaxWidth().testTag("package_card_${pkg.id}"),
  ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          if (!pkg.badgeAr.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(50),
                color =
                    if (selected) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.primaryContainer
                    },
            ) {
              Text(
                  text = pkg.badgeAr,
                  style = MaterialTheme.typography.labelSmall,
                  color =
                      if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                      } else {
                        MaterialTheme.colorScheme.primary
                      },
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
          BilingualLanguageBadge()
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = pkg.titleAr,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "${pkg.titleEn} • ${pkg.durationAr} (${pkg.durationEn})",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
            text = "${pkg.priceEgp} ج.م",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        if (selected) {
          Text(
              text = "مختارة • Selected",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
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
    Spacer(modifier = Modifier.height(8.dp))
    pkg.features.forEach { feature ->
      Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
            text = "• ${feature.titleAr}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "  ${feature.titleEn}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.tertiary,
        )
      }
    }
  }
}
