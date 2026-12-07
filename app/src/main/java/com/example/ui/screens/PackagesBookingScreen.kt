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
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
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
import com.example.ui.components.GoldGlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionTitleRow
import com.example.viewmodel.BookingFormState
import com.example.viewmodel.ConsultationsViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PackagesBookingScreen(
    formState: BookingFormState,
    viewModel: ConsultationsViewModel,
    onViewBookings: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            subtitle = "اختر الباقة المناسبة ثم أكمل بيانات الحجز والسداد",
        )
      }

      // Confirmation Receipt Banner if created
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
                    text = "تم تسجيل حجز الاستشارة بنجاح",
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
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              GoldPrimaryButton(
                  text = "عرض حجوزاتي",
                  onClick = {
                    viewModel.clearBookingConfirmation()
                    onViewBookings()
                  },
                  modifier = Modifier.weight(1f),
                  icon = Icons.Filled.ReceiptLong,
                  testTagName = "receipt_view_bookings_button",
              )
              OutlinedButton(
                  onClick = { viewModel.clearBookingConfirmation() },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Text("حجز جديد")
              }
            }
          }
        }
      }

      // Selectable Package Cards
      items(LegalContentCatalog.packages, key = { it.id }) { pkg ->
        PackageSelectableCard(
            pkg = pkg,
            selected = pkg.id == formState.selectedPackage.id,
            onSelect = { viewModel.selectPackage(pkg) },
        )
      }

      // Guided Booking Form
      item {
        SectionTitleRow(
            title = "تفاصيل حجز الاستشارة",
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
                  onClick = { viewModel.selectPracticeArea(area.titleAr) },
                  label = { Text(area.titleAr, style = MaterialTheme.typography.labelMedium) },
                  colors =
                      FilterChipDefaults.filterChipColors(
                          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                          selectedLabelColor = MaterialTheme.colorScheme.primary,
                      ),
              )
            }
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
                  onClick = { viewModel.selectFormat(fmt) },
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
                  onClick = { viewModel.selectDate(date) },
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
                  onClick = { viewModel.selectSlot(slot) },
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
              onValueChange = viewModel::updateClientName,
              label = { Text("الاسم الكامل") },
              singleLine = true,
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth().testTag("booking_name_input"),
          )
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
              value = formState.clientPhone,
              onValueChange = viewModel::updateClientPhone,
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
              onValueChange = viewModel::updateCaseSummary,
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
                onValueChange = viewModel::updatePromoInput,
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
                onClick = viewModel::applyPromoCode,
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

          // Payment Methods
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
                  onClick = { viewModel.selectPaymentMethod(method) },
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
              onValueChange = viewModel::updatePaymentReference,
              label = { Text("رقم مرجع التحويل (اختياري الآن)") },
              placeholder = { Text("يمكنك إضافته لاحقاً من شاشة حجوزاتي") },
              singleLine = true,
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth().testTag("payment_reference_input"),
          )

          Spacer(modifier = Modifier.height(16.dp))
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
          } else {
            GoldPrimaryButton(
                text = "تأكيد وحجز الاستشارة الآن",
                onClick = viewModel::submitBooking,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Filled.CheckCircle,
                testTagName = "submit_booking_button",
            )
          }
        }
      }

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
          Spacer(modifier = Modifier.height(6.dp))
        }
        Text(
            text = pkg.titleAr,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = pkg.durationAr,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
              text = "مختارة",
              style = MaterialTheme.typography.labelMedium,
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
    Spacer(modifier = Modifier.height(8.dp))
    pkg.featuresAr.forEach { feature ->
      Text(
          text = "• $feature",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(vertical = 2.dp),
      )
    }
  }
}
