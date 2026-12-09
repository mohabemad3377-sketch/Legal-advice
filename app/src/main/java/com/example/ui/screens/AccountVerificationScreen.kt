package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.data.model.LegalContentCatalog
import com.example.data.model.MemberApplication
import com.example.data.model.MemberRequestStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.preferences.AppThemeMode
import com.example.print.LegalPrintHelper
import com.example.print.PrintableLegalDocument
import com.example.security.DocumentIntegrity
import com.example.security.IdImageHelper
import com.example.ui.components.AboYoussefCopyrightCard
import com.example.ui.components.BilingualLanguageBadge
import com.example.ui.components.GoldGlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.MemberStatusPill
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.SignaturePadCanvas
import com.example.ui.components.SovereignEmblemAvatar
import com.example.ui.components.ThemeModeToggleRow
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountVerificationScreen(
    user: FirebaseUser?,
    userProfileState: UiState<UserProfile?>?,
    isSavingVerification: Boolean,
    verificationError: String?,
    redirectNotice: String?,
    onClearRedirectNotice: () -> Unit,
    onAuthSuccess: () -> Unit,
    onSignOut: () -> Unit,
    onSaveVerification: (
        displayName: String,
        email: String,
        phone: String,
        governorate: String,
        preferredArea: String,
        privacyConsentAccepted: Boolean,
        esignatureConsentAccepted: Boolean,
        defaultSignatureVector: String,
    ) -> Unit,
    isDeveloperAdmin: Boolean = false,
    myMemberApplicationState: UiState<MemberApplication?>? = null,
    isSubmittingMemberApp: Boolean = false,
    memberAppError: String? = null,
    onClearMemberAppError: () -> Unit = {},
    onSubmitMemberApplication: (
        fullName: String,
        email: String,
        phone: String,
        nationalIdNumber: String,
        governorate: String,
        preferredService: String,
        idFrontBase64: String,
        idBackBase64: String,
        notes: String?,
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onOpenDeveloperDashboard: () -> Unit = {},
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onChangeThemeMode: (AppThemeMode) -> Unit = {},
    onOpenPrintPreview: (PrintableLegalDocument) -> Unit = {},
    modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var authLoading by remember { mutableStateOf(false) }
  var authError by remember { mutableStateOf<String?>(null) }

  var notificationGranted by remember {
    mutableStateOf(
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
    )
  }
  val notificationLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationGranted = granted
      }

  val profile = (userProfileState as? UiState.Success)?.data
  val myMemberApp = (myMemberApplicationState as? UiState.Success)?.data
  var nameInput by remember(user?.uid) { mutableStateOf(user?.displayName.orEmpty()) }
  var phoneInput by remember(user?.uid) { mutableStateOf("") }
  var governorateInput by
      remember(user?.uid) { mutableStateOf(LegalContentCatalog.egyptGovernorates.first()) }
  var preferredAreaInput by
      remember(user?.uid) { mutableStateOf(LegalContentCatalog.practiceAreas.first().titleAr) }
  var privacyConsent by remember(user?.uid) { mutableStateOf(false) }
  var esignConsent by remember(user?.uid) { mutableStateOf(false) }
  var defaultSigVector by remember(user?.uid) { mutableStateOf("") }
  var hydratedFromProfile by remember(user?.uid) { mutableStateOf(false) }

  // Member National ID onboarding inputs
  var nationalIdInput by remember(user?.uid) { mutableStateOf("") }
  var memberNotesInput by remember(user?.uid) { mutableStateOf("") }
  var idFrontBase64 by remember(user?.uid) { mutableStateOf("") }
  var idBackBase64 by remember(user?.uid) { mutableStateOf("") }
  var encodingFront by remember { mutableStateOf(false) }
  var encodingBack by remember { mutableStateOf(false) }
  var localMemberError by remember { mutableStateOf<String?>(null) }
  var hydratedMemberApp by remember(user?.uid) { mutableStateOf(false) }

  val frontPickerLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
          encodingFront = true
          localMemberError = null
          onClearMemberAppError()
          scope.launch {
            IdImageHelper.encodeIdPhotoToBase64(context, uri)
                .onSuccess { encoded -> idFrontBase64 = encoded }
                .onFailure { err ->
                  localMemberError = err.localizedMessage ?: "تعذر معالجة صورة وجه البطاقة."
                }
            encodingFront = false
          }
        }
      }

  val backPickerLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
          encodingBack = true
          localMemberError = null
          onClearMemberAppError()
          scope.launch {
            IdImageHelper.encodeIdPhotoToBase64(context, uri)
                .onSuccess { encoded -> idBackBase64 = encoded }
                .onFailure { err ->
                  localMemberError = err.localizedMessage ?: "تعذر معالجة صورة ظهر البطاقة."
                }
            encodingBack = false
          }
        }
      }

  LaunchedEffect(profile) {
    if (profile != null && !hydratedFromProfile) {
      if (profile.displayName.isNotBlank()) nameInput = profile.displayName
      if (profile.phone.isNotBlank()) phoneInput = profile.phone
      if (profile.governorate.isNotBlank()) governorateInput = profile.governorate
      if (profile.preferredArea.isNotBlank()) preferredAreaInput = profile.preferredArea
      privacyConsent = profile.privacyConsentAccepted
      esignConsent = profile.esignatureConsentAccepted
      if (profile.defaultSignatureVector.isNotBlank()) {
        defaultSigVector = profile.defaultSignatureVector
      }
      hydratedFromProfile = true
    }
  }

  LaunchedEffect(myMemberApp) {
    if (myMemberApp != null && !hydratedMemberApp) {
      if (myMemberApp.nationalIdNumber.isNotBlank()) {
        nationalIdInput = myMemberApp.nationalIdNumber
      }
      if (!myMemberApp.notes.isNullOrBlank()) {
        memberNotesInput = myMemberApp.notes
      }
      if (idFrontBase64.isBlank() && myMemberApp.idFrontBase64.isNotBlank()) {
        idFrontBase64 = myMemberApp.idFrontBase64
      }
      if (idBackBase64.isBlank() && myMemberApp.idBackBase64.isNotBlank()) {
        idBackBase64 = myMemberApp.idBackBase64
      }
      hydratedMemberApp = true
    }
  }

  Box(
      modifier = modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        SectionTitleRow(
            title = "الحساب والتوثيق والخصوصية",
            subtitle = "تأمين ملفاتك القانونية وتفعيل التوقيع الإلكتروني الموثق",
        )
      }

      if (!redirectNotice.isNullOrBlank()) {
        item {
          Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
              modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = redirectNotice,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
              }
              OutlinedButton(
                  onClick = onClearRedirectNotice,
                  modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Text("فهمت", style = MaterialTheme.typography.labelSmall)
              }
            }
          }
        }
      }

      // Theme Mode Selector Card (Accessible for both Guests & Signed-in Users)
      item {
        GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            LuxuryIconBadge(icon = Icons.Filled.Palette, size = 40.dp, iconSize = 20.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                  text = "مظهر التطبيق والوضوح (فاتح / غامق)",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                  text = "تنسيق لوني عالي التباين لوضوح النصوص والخطوط والتوقيع",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          ThemeModeToggleRow(
              currentMode = themeMode,
              onSelectMode = onChangeThemeMode,
          )
        }
      }

      if (user == null) {
        // Guest Account Entry Card
        item {
          GoldGlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              SovereignEmblemAvatar(size = 58.dp)
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تصفح حر — وتوثيق آمن قبل الحجز",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "بوابة الموكلين — ${LegalContentCatalog.OFFICE_BRAND_NAME}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text =
                    "يمكنك استكشاف جميع التخصصات، الباقات، الأسعار، والمكتبة القانونية بحرية تامة. وعند رغبتك في حجز استشارة مدفوعة أو استخدام المستشار الذكي أو توثيق ملفك، سجّل الدخول السريع بحساب Google لحفظ ملفك بخصوصية وأمان.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                SecurityChecklistRow(
                    icon = Icons.Filled.Lock,
                    text = "تشفير كامل وعزل تام لملفات كل موكل وفق قواعد السرية المهنية",
                )
                SecurityChecklistRow(
                    icon = Icons.Filled.VerifiedUser,
                    text = "توقيع إلكتروني حي وبصمة SHA-256 مع ختم زمني حقيقي ضد التلاعب",
                )
                SecurityChecklistRow(
                    icon = Icons.Filled.PrivacyTip,
                    text = "مصادقة Google الرسمية عبر Android Credential Manager بدون كلمات مرور معرضة للسرقة",
                )
              }
            }

            AnimatedVisibility(visible = !authError.isNullOrBlank()) {
              Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.errorContainer,
                  modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
              ) {
                Text(
                    text = authError.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val buttonGradient =
                Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.tertiary,
                    )
                )
            Button(
                onClick = {
                  authLoading = true
                  authError = null
                  onGoogleSignInClicked(
                      context = context,
                      credentialManager = credentialManager,
                      onAuthSuccess = {
                        authLoading = false
                        onAuthSuccess()
                      },
                      onAuthError = { msg ->
                        authLoading = false
                        authError = msg
                      },
                      scope = scope,
                      onAuthCancelled = { authLoading = false },
                  )
                },
                enabled = !authLoading,
                modifier =
                    Modifier.fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("google_sign_in_button"),
                shape = RoundedCornerShape(16.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                contentPadding = PaddingValues(0.dp),
            ) {
              Box(
                  modifier =
                      Modifier.fillMaxWidth()
                          .heightIn(min = 56.dp)
                          .background(buttonGradient, RoundedCornerShape(16.dp))
                          .padding(horizontal = 20.dp),
                  contentAlignment = Alignment.Center,
              ) {
                if (authLoading) {
                  CircularProgressIndicator(
                      modifier = Modifier.size(24.dp),
                      color = MaterialTheme.colorScheme.onPrimary,
                      strokeWidth = 2.5.dp,
                  )
                } else {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.auth_google_button),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.auth_disclaimer),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        // Authenticated Identity Header Card
        val isFullyVerified =
            profile?.accountVerified == true &&
                profile.privacyConsentAccepted &&
                profile.esignatureConsentAccepted

        item {
          GoldGlassCard(highlighted = isFullyVerified, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                      text = profile?.displayName?.ifBlank { null } ?: user.displayName ?: "عميلنا العزيز",
                      style = MaterialTheme.typography.titleLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                      text = user.email.orEmpty(),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              IconButton(
                  onClick = onSignOut,
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("account_sign_out_button"),
              ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "تسجيل الخروج",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color =
                    if (isFullyVerified) {
                      MaterialTheme.colorScheme.secondaryContainer
                    } else {
                      MaterialTheme.colorScheme.primaryContainer
                    },
                border =
                    BorderStroke(
                        1.dp,
                        if (isFullyVerified) {
                          MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                        } else {
                          MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        },
                    ),
            ) {
              Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                    imageVector =
                        if (isFullyVerified) Icons.Filled.CheckCircle else Icons.Filled.Security,
                    contentDescription = null,
                    tint =
                        if (isFullyVerified) {
                          MaterialTheme.colorScheme.secondary
                        } else {
                          MaterialTheme.colorScheme.primary
                        },
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text =
                        if (isFullyVerified) {
                          "حساب موثّق ومكتمل الإجراءات القانونية"
                        } else {
                          "مطلوب استكمال التوثيق والموافقات قبل حجز الخدمات"
                        },
                    style = MaterialTheme.typography.labelLarge,
                    color =
                        if (isFullyVerified) {
                          MaterialTheme.colorScheme.secondary
                        } else {
                          MaterialTheme.colorScheme.primary
                        },
                )
              }
            }
          }
        }

        // Exclusive Developer Control Panel Entry (Visible only to authorized admin)
        if (isDeveloperAdmin) {
          item {
            GoldGlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                LuxuryIconBadge(
                    icon = Icons.Filled.AdminPanelSettings,
                    size = 46.dp,
                    iconSize = 24.dp,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                      text = stringResource(R.string.developer_panel_title),
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                      text =
                          "مراجعة طلبات انضمام الأعضاء الجدد ومعاينة صور الهوية الوطنية والاعتماد الفوري.",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Spacer(modifier = Modifier.height(12.dp))
              GoldPrimaryButton(
                  text = "فتح لوحة تحكم المطورين",
                  onClick = onOpenDeveloperDashboard,
                  icon = Icons.Filled.AdminPanelSettings,
                  testTagName = "open_developer_panel_button",
              )
            }
          }
        }

        // Verification Profile Form & Consents & Permissions
        item {
          val fieldColors =
              OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                  focusedLabelColor = MaterialTheme.colorScheme.primary,
              )

          GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "1. استكمال بيانات الموكل القانونية",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("الاسم الرباعي القانوني") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().testTag("account_name_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = phoneInput,
                onValueChange = { phoneInput = it },
                label = { Text("رقم الهاتف / الواتساب (مصر)") },
                placeholder = { Text("مثال: 01012345678") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().testTag("account_phone_input"),
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "المحافظة",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              LegalContentCatalog.egyptGovernorates.forEach { gov ->
                FilterChip(
                    selected = governorateInput == gov,
                    onClick = { governorateInput = gov },
                    label = { Text(gov, style = MaterialTheme.typography.labelSmall) },
                    colors =
                        FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "التخصص القانوني محل الاهتمام",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              LegalContentCatalog.practiceAreas.forEach { area ->
                FilterChip(
                    selected = preferredAreaInput == area.titleAr,
                    onClick = { preferredAreaInput = area.titleAr },
                    label = { Text(area.titleAr, style = MaterialTheme.typography.labelSmall) },
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(14.dp))

            // 2. Consents & Permissions
            Text(
                text = "2. الإقرارات والأذونات المطلوبة",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))

            ConsentCheckboxRow(
                checked = privacyConsent,
                onCheckedChange = { privacyConsent = it },
                title = "أوافق على سياسة الخصوصية وسرية بيانات الموكلين",
                subtitle =
                    "تُحفظ بياناتك وقضاياك وفق أعلى معايير السرية المهنية وقانون حماية البيانات الشخصية المصري رقم 151 لسنة 2020.",
                testTagName = "privacy_consent_checkbox",
            )

            Spacer(modifier = Modifier.height(8.dp))

            ConsentCheckboxRow(
                checked = esignConsent,
                onCheckedChange = { esignConsent = it },
                title = "أقر باعتماد التوقيع الإلكتروني والتوثيق الزمني الفعلي",
                subtitle =
                    "يتم ربط كل طلب استشارة بتوقيعك الإلكتروني وبصمة رقمية SHA-256 ووقت وتاريخ الخادم الفعلي لمنع أي تلاعب أو تعديل لاحق.",
                testTagName = "esign_consent_checkbox",
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Android Runtime Notification Permission
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                      imageVector = Icons.Filled.NotificationsActive,
                      contentDescription = null,
                      tint =
                          if (notificationGranted) {
                            MaterialTheme.colorScheme.secondary
                          } else {
                            MaterialTheme.colorScheme.primary
                          },
                      modifier = Modifier.size(22.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(
                        text = "إشعارات تأكيد المواعيد وحالة الدفع",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text =
                            if (notificationGranted) {
                              "الإذن مفعّل لتنبيهك بتحديثات الجلسات"
                            } else {
                              "يُوصى بتفعيل الإشعارات لمتابعة تأكيد الموعد"
                            },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationGranted) {
                  OutlinedButton(
                      onClick = {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                      },
                      modifier =
                          Modifier.minimumInteractiveComponentSize()
                              .testTag("grant_notifications_button"),
                  ) {
                    Text("تفعيل", style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(14.dp))

            // 3. Saved E-Signature Pad
            SignaturePadCanvas(
                signatureVector = defaultSigVector,
                onSignatureChanged = { defaultSigVector = it },
                title = "3. نموذج توقيعك الإلكتروني المحفوظ (اختياري هنا)",
                subtitle =
                    "ارسم توقيعك مرة واحدة لحفظه واستخدامه تلقائياً في حجوزاتك القادمة (أو وقّع لكل استشارة على حدة).",
                testTagPrefix = "account_signature",
            )

            AnimatedVisibility(visible = !verificationError.isNullOrBlank()) {
              Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.errorContainer,
                  modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
              ) {
                Text(
                    text = verificationError.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isSavingVerification) {
              Box(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
              }
            } else {
              GoldPrimaryButton(
                  text = "حفظ وتوثيق الحساب والإجراءات",
                  onClick = {
                    onSaveVerification(
                        nameInput,
                        user.email.orEmpty(),
                        phoneInput,
                        governorateInput,
                        preferredAreaInput,
                        privacyConsent,
                        esignConsent,
                        defaultSigVector,
                    )
                  },
                  icon = Icons.Filled.VerifiedUser,
                  testTagName = "save_verification_button",
              )
            }
          }
        }

        // 4. Member Onboarding & National ID Review Submission
        item {
          val appStatus = myMemberApp?.let { MemberRequestStatus.fromRaw(it.status) }
          val canEditSubmission =
              myMemberApp == null || appStatus == MemberRequestStatus.REJECTED

          val fieldColors =
              OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                  focusedLabelColor = MaterialTheme.colorScheme.primary,
              )

          GoldGlassCard(
              highlighted = appStatus == MemberRequestStatus.APPROVED,
              modifier = Modifier.fillMaxWidth(),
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
                Icon(
                    imageVector = Icons.Filled.Badge,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                      text = "4. ${stringResource(R.string.member_onboarding_title)}",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                      text = "National ID Onboarding & Admin Approval",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.tertiary,
                  )
                }
              }
              BilingualLanguageBadge()
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (myMemberApp != null && appStatus != null) {
              MemberStatusPill(status = appStatus)
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                  text =
                      "وقت الإرسال: ${DocumentIntegrity.formatCairoTimestamp(myMemberApp.submittedAt)}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                  text =
                      "بصمة الملف SHA-256: ${DocumentIntegrity.shortHashBadge(myMemberApp.documentHash)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
              )
              if (!myMemberApp.reviewNotes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                      text = "ملاحظة المطور / المراجع: ${myMemberApp.reviewNotes}",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.padding(10.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(12.dp))
            } else {
              Text(
                  text =
                      "أرفق بياناتك والرقم القومي وصورتي وجه وظهر البطاقة الوطنية لعرضها في لوحة تحكم المطورين واعتماد عضويتك رسمياً.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(12.dp))
            }

            if (canEditSubmission) {
              OutlinedTextField(
                  value = nationalIdInput,
                  onValueChange = { raw ->
                    val digitsOnly = raw.filter { it.isDigit() }.take(14)
                    nationalIdInput = digitsOnly
                    localMemberError = null
                    onClearMemberAppError()
                  },
                  label = { Text("الرقم القومي المصري (14 رقم)") },
                  placeholder = { Text("مثال: 29501010101234") },
                  supportingText = { Text("${nationalIdInput.length} / 14 رقم") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = fieldColors,
                  modifier = Modifier.fillMaxWidth().testTag("member_national_id_input"),
              )

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                  value = memberNotesInput,
                  onValueChange = { memberNotesInput = it },
                  label = { Text("ملاحظات إضافية لطلب العضوية (اختياري)") },
                  minLines = 2,
                  maxLines = 3,
                  colors = fieldColors,
                  modifier = Modifier.fillMaxWidth().testTag("member_notes_input"),
              )

              Spacer(modifier = Modifier.height(14.dp))
              Text(
                  text = "صور بطاقة الرقم القومي (بدون أذونات تخزين — منتقي الصور الآمن)",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(8.dp))

              Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                IdUploadPickerCard(
                    title = "وجه البطاقة • Front ID",
                    base64 = idFrontBase64,
                    isEncoding = encodingFront,
                    onPickClick = {
                      frontPickerLauncher.launch(
                          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                      )
                    },
                    testTagName = "pick_id_front_button",
                    modifier = Modifier.weight(1f),
                )
                IdUploadPickerCard(
                    title = "ظهر البطاقة • Back ID",
                    base64 = idBackBase64,
                    isEncoding = encodingBack,
                    onPickClick = {
                      backPickerLauncher.launch(
                          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                      )
                    },
                    testTagName = "pick_id_back_button",
                    modifier = Modifier.weight(1f),
                )
              }

              val displayedMemberError = localMemberError ?: memberAppError
              AnimatedVisibility(visible = !displayedMemberError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                ) {
                  Text(
                      text = displayedMemberError.orEmpty(),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onErrorContainer,
                      modifier = Modifier.padding(12.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              if (isSubmittingMemberApp) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                  CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
              } else {
                GoldPrimaryButton(
                    text =
                        if (appStatus == MemberRequestStatus.REJECTED) {
                          "إعادة إرسال الطلب وصور الهوية للمراجعة"
                        } else {
                          "إرسال طلب العضوية وصور الهوية"
                        },
                    onClick = {
                      val cleanName = nameInput.trim()
                      val cleanPhone = phoneInput.trim()
                      val cleanNid = nationalIdInput.trim()
                      when {
                        cleanName.length < 2 ->
                            localMemberError = "يرجى كتابة الاسم الرباعي في الحقل أعلاه."
                        cleanPhone.length < 8 ->
                            localMemberError = "يرجى إدخال رقم الهاتف المصري الصحيح أعلاه."
                        cleanNid.length != 14 || !cleanNid.all { it.isDigit() } ->
                            localMemberError = "الرقم القومي المصري يجب أن يتكون من 14 رقماً."
                        idFrontBase64.isBlank() ->
                            localMemberError = "يرجى اختيار صورة واضحة لوجه البطاقة الشخصية."
                        idBackBase64.isBlank() ->
                            localMemberError = "يرجى اختيار صورة واضحة لظهر البطاقة الشخصية."
                        else -> {
                          localMemberError = null
                          onSubmitMemberApplication(
                              cleanName,
                              user.email.orEmpty(),
                              cleanPhone,
                              cleanNid,
                              governorateInput,
                              preferredAreaInput,
                              idFrontBase64,
                              idBackBase64,
                              memberNotesInput.trim().takeIf { it.isNotEmpty() },
                          )
                        }
                      }
                    },
                    icon = Icons.Filled.Badge,
                    testTagName = "submit_member_request_button",
                )
              }
            } else if (myMemberApp != null) {
              // Read-only view of submitted National ID thumbnails while pending/approved
              Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                IdReadOnlyPreviewTile(
                    title = "وجه البطاقة • Front",
                    base64 = myMemberApp.idFrontBase64,
                    modifier = Modifier.weight(1f),
                )
                IdReadOnlyPreviewTile(
                    title = "ظهر البطاقة • Back",
                    base64 = myMemberApp.idBackBase64,
                    modifier = Modifier.weight(1f),
                )
              }
            }

            if (myMemberApp != null) {
              Spacer(modifier = Modifier.height(12.dp))
              OutlinedButton(
                  onClick = {
                    onOpenPrintPreview(LegalPrintHelper.fromMemberApplication(myMemberApp))
                  },
                  modifier =
                      Modifier.fillMaxWidth()
                          .minimumInteractiveComponentSize()
                          .testTag("print_preview_my_member_button"),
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
                    text = "معاينة وطباعة وثيقة طلب العضوية الملونة",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
              }
            }
          }
        }
      }

      item { AboYoussefCopyrightCard() }

      item { Spacer(modifier = Modifier.height(14.dp)) }
    }
  }
}

@Composable
private fun IdUploadPickerCard(
    title: String,
    base64: String,
    isEncoding: Boolean,
    onPickClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
) {
  val bitmap = remember(base64) { IdImageHelper.decodeBase64ToImageBitmap(base64) }
  Surface(
      modifier =
          modifier
              .clip(RoundedCornerShape(14.dp))
              .minimumInteractiveComponentSize()
              .clickable(enabled = !isEncoding, onClick = onPickClick)
              .testTag(testTagName),
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceVariant,
      border =
          BorderStroke(
              1.dp,
              if (bitmap != null) {
                MaterialTheme.colorScheme.secondary
              } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
              },
          ),
  ) {
    Column(
        modifier = Modifier.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
          modifier =
              Modifier.fillMaxWidth()
                  .aspectRatio(1.55f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(MaterialTheme.colorScheme.background),
          contentAlignment = Alignment.Center,
      ) {
        when {
          isEncoding -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
          bitmap != null ->
              Image(
                  bitmap = bitmap,
                  contentDescription = title,
                  modifier = Modifier.fillMaxSize(),
                  contentScale = ContentScale.Crop,
              )
          else ->
              Icon(
                  imageVector = Icons.Filled.AddPhotoAlternate,
                  contentDescription = title,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(30.dp),
              )
        }
      }
      Text(
          text = if (bitmap != null) "تغيير: $title" else title,
          style = MaterialTheme.typography.labelSmall,
          color =
              if (bitmap != null) {
                MaterialTheme.colorScheme.secondary
              } else {
                MaterialTheme.colorScheme.onSurface
              },
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun IdReadOnlyPreviewTile(
    title: String,
    base64: String,
    modifier: Modifier = Modifier,
) {
  val bitmap = remember(base64) { IdImageHelper.decodeBase64ToImageBitmap(base64) }
  Surface(
      modifier = modifier,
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
              contentDescription = title,
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
          )
        }
      }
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
private fun SecurityChecklistRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
  Row(
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 2.dp).size(16.dp),
    )
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun ConsentCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    subtitle: String,
    testTagName: String,
) {
  Surface(
      shape = RoundedCornerShape(14.dp),
      color =
          if (checked) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
          } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
          },
      border =
          BorderStroke(
              1.dp,
              if (checked) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
              } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
              },
          ),
      modifier =
          Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .minimumInteractiveComponentSize()
              .clickable { onCheckedChange(!checked) }
              .testTag(testTagName),
  ) {
    Row(
        modifier = Modifier.padding(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
      Checkbox(
          checked = checked,
          onCheckedChange = onCheckedChange,
          colors =
              CheckboxDefaults.colors(
                  checkedColor = MaterialTheme.colorScheme.secondary,
                  checkmarkColor = MaterialTheme.colorScheme.onSecondary,
              ),
      )
      Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
