package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.MemberApplication
import com.example.data.model.MemberRequestStatus
import com.example.data.model.UiState
import com.example.print.LegalPrintHelper
import com.example.print.PrintableLegalDocument
import com.example.security.DocumentIntegrity
import com.example.security.IdImageHelper
import com.example.ui.components.AboYoussefCopyrightCard
import com.example.ui.components.GoldGlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.MemberStatusPill
import com.example.ui.components.emeraldLuxuryBackdrop

private enum class AdminQueueFilter(val labelAr: String) {
  ALL("الكل"),
  PENDING("قيد المراجعة"),
  APPROVED("مقبول"),
  REJECTED("مرفوض"),
}

private data class ZoomedIdPhoto(
    val title: String,
    val bitmap: ImageBitmap,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeveloperDashboardScreen(
    adminEmail: String,
    applicationsState: UiState<List<MemberApplication>>,
    reviewingMemberId: String?,
    onReviewApplication: (targetUserId: String, approve: Boolean, reviewNotes: String) -> Unit,
    onOpenPrintPreview: (PrintableLegalDocument) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  var selectedFilter by remember { mutableStateOf(AdminQueueFilter.ALL) }
  var zoomedPhoto by remember { mutableStateOf<ZoomedIdPhoto?>(null) }

  val applications = (applicationsState as? UiState.Success)?.data.orEmpty()
  val pendingCount =
      applications.count {
        MemberRequestStatus.fromRaw(it.status) == MemberRequestStatus.PENDING_REVIEW
      }
  val approvedCount =
      applications.count {
        MemberRequestStatus.fromRaw(it.status) == MemberRequestStatus.APPROVED
      }
  val rejectedCount =
      applications.count {
        MemberRequestStatus.fromRaw(it.status) == MemberRequestStatus.REJECTED
      }

  val filteredApplications =
      remember(applications, selectedFilter) {
        when (selectedFilter) {
          AdminQueueFilter.ALL -> applications
          AdminQueueFilter.PENDING ->
              applications.filter {
                MemberRequestStatus.fromRaw(it.status) == MemberRequestStatus.PENDING_REVIEW
              }
          AdminQueueFilter.APPROVED ->
              applications.filter {
                MemberRequestStatus.fromRaw(it.status) == MemberRequestStatus.APPROVED
              }
          AdminQueueFilter.REJECTED ->
              applications.filter {
                MemberRequestStatus.fromRaw(it.status) == MemberRequestStatus.REJECTED
              }
        }
      }

  Box(
      modifier = modifier.fillMaxSize().emeraldLuxuryBackdrop(),
      contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 900.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Top Executive Header with Back Button
      item {
        GoldGlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
          Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
                onClick = onBack,
                modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("dev_panel_back_button"),
            ) {
              Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "رجوع",
                  tint = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(modifier = Modifier.width(6.dp))
            LuxuryIconBadge(
                icon = Icons.Filled.AdminPanelSettings,
                size = 44.dp,
                iconSize = 22.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                  text = stringResource(R.string.developer_panel_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                  text = "مراجعة طلبات الأعضاء والهوية الوطنية • $adminEmail",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // KPI Summary Strip
      item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KpiStatTile(
              title = "الإجمالي",
              count = applications.size,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
          )
          KpiStatTile(
              title = "قيد المراجعة",
              count = pendingCount,
              color = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.weight(1f),
          )
          KpiStatTile(
              title = "مقبول",
              count = approvedCount,
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.weight(1f),
          )
          KpiStatTile(
              title = "مرفوض",
              count = rejectedCount,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.weight(1f),
          )
        }
      }

      // Status Filter Chips
      item {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          AdminQueueFilter.entries.forEach { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { selectedFilter = filter },
                label = { Text(filter.labelAr, style = MaterialTheme.typography.labelMedium) },
                colors =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                modifier = Modifier.testTag("dev_filter_${filter.name.lowercase()}"),
            )
          }
        }
      }

      when (applicationsState) {
        is UiState.Loading -> {
          item {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
          }
        }
        is UiState.Error -> {
          item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
              Text(
                  text = applicationsState.message,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
        is UiState.Success -> {
          if (filteredApplications.isEmpty()) {
            item {
              GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                      imageVector = Icons.Filled.Badge,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(38.dp),
                  )
                  Text(
                      text = "لا توجد طلبات انضمام في هذا التصنيف حالياً",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                      text =
                          "عند إرسال أي عضو جديد لبياناته وصور الهوية الوطنية من تبويب حسابي، سيظهر الطلب هنا فوراً للمراجعة والاعتماد.",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          } else {
            items(filteredApplications, key = { it.userId }) { app ->
              MemberApplicationReviewCard(
                  application = app,
                  isReviewing = reviewingMemberId == app.userId,
                  anyReviewBusy = reviewingMemberId != null,
                  onZoomPhoto = { title, bmp -> zoomedPhoto = ZoomedIdPhoto(title, bmp) },
                  onPrintPreview = {
                    onOpenPrintPreview(LegalPrintHelper.fromMemberApplication(app))
                  },
                  onApprove = { notes -> onReviewApplication(app.userId, true, notes) },
                  onReject = { notes -> onReviewApplication(app.userId, false, notes) },
              )
            }
          }
        }
      }

      item { AboYoussefCopyrightCard() }

      item { Spacer(modifier = Modifier.height(14.dp)) }
    }
  }

  zoomedPhoto?.let { activePhoto ->
    Dialog(
        onDismissRequest = { zoomedPhoto = null },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
                text = activePhoto.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            IconButton(
                onClick = { zoomedPhoto = null },
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "إغلاق المعاينة",
                  tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
          Image(
              bitmap = activePhoto.bitmap,
              contentDescription = activePhoto.title,
              modifier =
                  Modifier.fillMaxWidth()
                      .aspectRatio(1.55f)
                      .clip(RoundedCornerShape(14.dp))
                      .background(MaterialTheme.colorScheme.surfaceVariant),
              contentScale = ContentScale.Fit,
          )
        }
      }
    }
  }
}

@Composable
private fun KpiStatTile(
    title: String,
    count: Int,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
  Surface(
      modifier = modifier,
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
  ) {
    Column(
        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
          text = count.toString(),
          style = MaterialTheme.typography.titleLarge,
          color = color,
          fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
          text = title,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun MemberApplicationReviewCard(
    application: MemberApplication,
    isReviewing: Boolean,
    anyReviewBusy: Boolean,
    onZoomPhoto: (title: String, bitmap: ImageBitmap) -> Unit,
    onPrintPreview: () -> Unit,
    onApprove: (notes: String) -> Unit,
    onReject: (notes: String) -> Unit,
) {
  val status = MemberRequestStatus.fromRaw(application.status)
  val frontBitmap =
      remember(application.idFrontBase64) {
        IdImageHelper.decodeBase64ToImageBitmap(application.idFrontBase64)
      }
  val backBitmap =
      remember(application.idBackBase64) {
        IdImageHelper.decodeBase64ToImageBitmap(application.idBackBase64)
      }

  var reviewNotesInput by
      remember(application.userId, application.status) {
        mutableStateOf(application.reviewNotes.orEmpty())
      }
  var noteValidationError by remember { mutableStateOf<String?>(null) }

  GoldGlassCard(
      highlighted = status == MemberRequestStatus.PENDING_REVIEW,
      modifier = Modifier.fillMaxWidth().testTag("member_card_${application.userId}"),
  ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
            text = application.fullName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = application.email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      MemberStatusPill(status = status)
    }

    Spacer(modifier = Modifier.height(12.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    Spacer(modifier = Modifier.height(10.dp))

    InfoLineRow("الرقم القومي:", application.nationalIdNumber)
    InfoLineRow("رقم الهاتف:", application.phone)
    InfoLineRow("المحافظة:", application.governorate)
    InfoLineRow("الخدمة المطلوبة:", application.preferredService)
    InfoLineRow("تاريخ الإرسال:", DocumentIntegrity.formatCairoTimestamp(application.submittedAt))
    if (!application.notes.isNullOrBlank()) {
      InfoLineRow("ملاحظات المتقدم:", application.notes)
    }

    Spacer(modifier = Modifier.height(8.dp))
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
            imageVector = Icons.Filled.Fingerprint,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "SHA-256: ${DocumentIntegrity.shortHashBadge(application.documentHash)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))
    Text(
        text = "صور الهوية الوطنية (اضغط للتكبير) • National ID Photos",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      IdPhotoThumbnailTile(
          label = "وجه البطاقة • Front",
          bitmap = frontBitmap,
          onClick = {
            if (frontBitmap != null) {
              onZoomPhoto("وجه الهوية الوطنية — ${application.fullName}", frontBitmap)
            }
          },
          modifier = Modifier.weight(1f),
      )
      IdPhotoThumbnailTile(
          label = "ظهر البطاقة • Back",
          bitmap = backBitmap,
          onClick = {
            if (backBitmap != null) {
              onZoomPhoto("ظهر الهوية الوطنية — ${application.fullName}", backBitmap)
            }
          },
          modifier = Modifier.weight(1f),
      )
    }

    if (!application.reviewerEmail.isNullOrBlank() && application.reviewedAt != null) {
      Spacer(modifier = Modifier.height(12.dp))
      Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
              text = "آخر مراجعة بواسطة: ${application.reviewerEmail}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.tertiary,
          )
          Text(
              text = DocumentIntegrity.formatCairoTimestamp(application.reviewedAt),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (!application.reviewNotes.isNullOrBlank()) {
            Text(
                text = "ملاحظة المراجع: ${application.reviewNotes}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    OutlinedTextField(
        value = reviewNotesInput,
        onValueChange = {
          reviewNotesInput = it
          noteValidationError = null
        },
        label = { Text("ملاحظات المراجع (إلزامية عند الرفض)") },
        placeholder = { Text("مثال: تم التحقق من البطاقة بنجاح / يرجى إعادة تصوير الظهر بوضوح") },
        minLines = 2,
        maxLines = 3,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
            ),
        modifier = Modifier.fillMaxWidth(),
    )

    if (!noteValidationError.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
          text = noteValidationError.orEmpty(),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.error,
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    if (isReviewing) {
      Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
    } else {
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        GoldPrimaryButton(
            text =
                if (status == MemberRequestStatus.APPROVED) {
                  "تحديث الاعتماد"
                } else {
                  "قبول وتفعيل العضوية"
                },
            onClick = {
              noteValidationError = null
              onApprove(
                  reviewNotesInput.trim().ifBlank {
                    "تمت مراجعة الهوية الوطنية واعتماد العضوية بنجاح."
                  }
              )
            },
            enabled = !anyReviewBusy,
            icon = Icons.Filled.CheckCircle,
            modifier = Modifier.weight(1.2f),
            testTagName = "approve_member_${application.userId}",
        )

        OutlinedButton(
            onClick = {
              val clean = reviewNotesInput.trim()
              if (clean.length < 3) {
                noteValidationError = "يرجى كتابة سبب الرفض ليظهر للعضو ويتمكن من التعديل."
              } else {
                noteValidationError = null
                onReject(clean)
              }
            },
            enabled = !anyReviewBusy,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
            colors =
                ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
            shape = RoundedCornerShape(16.dp),
            modifier =
                Modifier.weight(0.9f)
                    .height(52.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("reject_member_${application.userId}"),
        ) {
          Icon(
              imageVector = Icons.Filled.VerifiedUser,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
              text = "رفض الطلب",
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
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
                .testTag("print_member_${application.userId}"),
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
          text = "معاينة وطباعة ملف المتقدم الملون",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.secondary,
      )
    }
  }
}

@Composable
private fun InfoLineRow(label: String, value: String) {
  Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.Top,
  ) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun IdPhotoThumbnailTile(
    label: String,
    bitmap: ImageBitmap?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Surface(
      modifier =
          modifier
              .clip(RoundedCornerShape(14.dp))
              .clickable(enabled = bitmap != null, onClick = onClick),
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceVariant,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Box(
          modifier =
              Modifier.fillMaxWidth()
                  .aspectRatio(1.55f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(MaterialTheme.colorScheme.background),
          contentAlignment = Alignment.Center,
      ) {
        if (bitmap != null) {
          Image(
              bitmap = bitmap,
              contentDescription = label,
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
          )
          Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
              modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
          ) {
            Icon(
                imageVector = Icons.Filled.ZoomIn,
                contentDescription = "تكبير",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(4.dp).size(16.dp),
            )
          }
        } else {
          Text(
              text = "غير متاحة",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
