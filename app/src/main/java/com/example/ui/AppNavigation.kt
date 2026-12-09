package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.model.AdminConfig
import com.example.data.model.BookingStatus
import com.example.data.model.LegalContentCatalog
import com.example.data.model.UiState
import com.example.data.preferences.AppThemeMode
import com.example.data.repository.ConsultationRepository
import com.example.data.repository.LegalAiRepository
import com.example.print.LegalPrintHelper
import com.example.print.PrintableLegalDocument
import com.example.ui.components.AboYoussefBrandSealStrip
import com.example.ui.components.DigitalPrintPreviewDialog
import com.example.ui.components.emeraldLuxuryBackdrop
import com.example.ui.screens.AccountVerificationScreen
import com.example.ui.screens.DeveloperDashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalAiScreen
import com.example.ui.screens.LibraryAndBookingsScreen
import com.example.ui.screens.PackagesBookingScreen
import com.example.ui.theme.LocalIsDarkTheme
import com.example.viewmodel.BookingFormState
import com.example.viewmodel.ConsultationsViewModel
import com.example.viewmodel.LegalAiViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class AppTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTagName: String,
) {
  HOME(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_home"),
  PACKAGES(
      R.string.nav_packages,
      Icons.Filled.CalendarMonth,
      Icons.Outlined.CalendarMonth,
      "nav_tab_packages",
  ),
  AI_TRIAGE(
      R.string.nav_ai,
      Icons.Filled.AutoAwesome,
      Icons.Outlined.AutoAwesome,
      "nav_tab_ai",
  ),
  LIBRARY(
      R.string.nav_library,
      Icons.Filled.MenuBook,
      Icons.Outlined.MenuBook,
      "nav_tab_library",
  ),
  ACCOUNT(
      R.string.nav_account,
      Icons.Filled.AccountCircle,
      Icons.Outlined.AccountCircle,
      "nav_tab_account",
  ),
}

@Composable
fun AppNavigation(
    auth: FirebaseAuth = Firebase.auth,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onChangeThemeMode: (AppThemeMode) -> Unit = {},
) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val currentUser by
        auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    var openBookingsSegment by rememberSaveable { mutableStateOf(false) }
    var redirectNotice by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingReturnTab by rememberSaveable { mutableStateOf<AppTab?>(null) }
    var guestFormState by remember { mutableStateOf(BookingFormState()) }
    var printPreviewDocument by remember { mutableStateOf<PrintableLegalDocument?>(null) }

    val isDarkTheme = LocalIsDarkTheme.current
    val onToggleQuickTheme: () -> Unit = {
      onChangeThemeMode(if (isDarkTheme) AppThemeMode.LIGHT else AppThemeMode.DARK)
    }

    LaunchedEffect(Unit) {
      if (auth.currentUser == null) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope,
        )
      }
    }

    val user = currentUser
    if (user == null) {
      GuestDiscoveryShell(
          currentTab = currentTab,
          openBookingsSegment = openBookingsSegment,
          redirectNotice = redirectNotice,
          guestFormState = guestFormState,
          themeMode = themeMode,
          onChangeThemeMode = onChangeThemeMode,
          onToggleQuickTheme = onToggleQuickTheme,
          onOpenPrintPreview = { doc -> printPreviewDocument = doc },
          onUpdateGuestForm = { guestFormState = it },
          onTabSelected = { tab ->
            if (tab == AppTab.LIBRARY) openBookingsSegment = false
            currentTab = tab
          },
          onOpenLibrary = { openBookings ->
            openBookingsSegment = openBookings
            currentTab = AppTab.LIBRARY
          },
          onRequireAccount = { returnTab, notice ->
            pendingReturnTab = returnTab
            redirectNotice = notice
            currentTab = AppTab.ACCOUNT
          },
          onClearRedirectNotice = { redirectNotice = null },
      )
    } else {
      key(user.uid) {
        AuthenticatedShell(
            user = user,
            initialGuestDraft = guestFormState,
            currentTab = currentTab,
            openBookingsSegment = openBookingsSegment,
            redirectNotice = redirectNotice,
            pendingReturnTab = pendingReturnTab,
            themeMode = themeMode,
            onChangeThemeMode = onChangeThemeMode,
            onToggleQuickTheme = onToggleQuickTheme,
            onOpenPrintPreview = { doc -> printPreviewDocument = doc },
            onTabSelected = { tab ->
              if (tab == AppTab.LIBRARY) openBookingsSegment = false
              currentTab = tab
            },
            onOpenLibrary = { openBookings ->
              openBookingsSegment = openBookings
              currentTab = AppTab.LIBRARY
            },
            onRequireAccount = { returnTab, notice ->
              pendingReturnTab = returnTab
              redirectNotice = notice
              currentTab = AppTab.ACCOUNT
            },
            onClearRedirectNotice = { redirectNotice = null },
            onVerificationCompleted = {
              redirectNotice = null
              val target = pendingReturnTab
              if (target != null && target != AppTab.ACCOUNT) {
                currentTab = target
                pendingReturnTab = null
              }
            },
            onSignOut = {
              pendingReturnTab = null
              signOut(credentialManager = credentialManager, scope = scope) {
                currentTab = AppTab.HOME
              }
            },
        )
      }
    }

    printPreviewDocument?.let { activeDoc ->
      DigitalPrintPreviewDialog(
          document = activeDoc,
          onDismiss = { printPreviewDocument = null },
      )
    }
  }
}

@Composable
private fun GuestDiscoveryShell(
    currentTab: AppTab,
    openBookingsSegment: Boolean,
    redirectNotice: String?,
    guestFormState: BookingFormState,
    themeMode: AppThemeMode,
    onChangeThemeMode: (AppThemeMode) -> Unit,
    onToggleQuickTheme: () -> Unit,
    onOpenPrintPreview: (PrintableLegalDocument) -> Unit,
    onUpdateGuestForm: (BookingFormState) -> Unit,
    onTabSelected: (AppTab) -> Unit,
    onOpenLibrary: (Boolean) -> Unit,
    onRequireAccount: (returnTab: AppTab, notice: String) -> Unit,
    onClearRedirectNotice: () -> Unit,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  BackHandler(enabled = currentTab != AppTab.HOME) {
    onTabSelected(AppTab.HOME)
  }

  AdaptiveAppScaffold(
      currentTab = currentTab,
      snackbarHostState = snackbarHostState,
      onTabSelected = onTabSelected,
  ) { contentModifier ->
    when (currentTab) {
      AppTab.HOME ->
          HomeScreen(
              isSignedIn = false,
              isAccountVerified = false,
              userName = "",
              activeBookingsCount = 0,
              onToggleQuickTheme = onToggleQuickTheme,
              onPreviewOfficePrint = {
                onOpenPrintPreview(LegalPrintHelper.fromOfficeIdentity())
              },
              onNavigateToBooking = { pkgId, areaTitle ->
                val pkg = if (pkgId != null) LegalContentCatalog.findPackage(pkgId) else guestFormState.selectedPackage
                onUpdateGuestForm(
                    guestFormState.copy(
                        selectedPackage = pkg,
                        practiceAreaTitle = areaTitle ?: guestFormState.practiceAreaTitle,
                    )
                )
                onTabSelected(AppTab.PACKAGES)
              },
              onNavigateToAi = { onTabSelected(AppTab.AI_TRIAGE) },
              onNavigateToLibrary = onOpenLibrary,
              onNavigateToAccount = { onTabSelected(AppTab.ACCOUNT) },
              onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
              modifier = contentModifier,
          )
      AppTab.PACKAGES ->
          PackagesBookingScreen(
              isSignedIn = false,
              isAccountVerified = false,
              formState = guestFormState,
              onSelectPackage = { pkg ->
                onUpdateGuestForm(guestFormState.copy(selectedPackage = pkg))
              },
              onSelectPracticeArea = { area ->
                onUpdateGuestForm(guestFormState.copy(practiceAreaTitle = area))
              },
              onSelectFormat = { fmt ->
                onUpdateGuestForm(guestFormState.copy(format = fmt))
              },
              onSelectDate = { date ->
                onUpdateGuestForm(guestFormState.copy(preferredDate = date))
              },
              onSelectSlot = { slot ->
                onUpdateGuestForm(guestFormState.copy(preferredSlot = slot))
              },
              onUpdateClientName = { name ->
                val syncSigner =
                    guestFormState.signerName.isBlank() ||
                        guestFormState.signerName == guestFormState.clientName
                onUpdateGuestForm(
                    guestFormState.copy(
                        clientName = name,
                        signerName = if (syncSigner) name else guestFormState.signerName,
                    )
                )
              },
              onUpdateClientPhone = { phone ->
                onUpdateGuestForm(guestFormState.copy(clientPhone = phone))
              },
              onUpdateCaseSummary = { summary ->
                onUpdateGuestForm(guestFormState.copy(caseSummary = summary))
              },
              onUpdatePromoInput = { code ->
                onUpdateGuestForm(guestFormState.copy(promoCodeInput = code, promoMessage = null))
              },
              onApplyPromoCode = {
                val code = guestFormState.promoCodeInput.trim().uppercase()
                val pct = LegalContentCatalog.evaluatePromoDiscountPercent(code)
                onUpdateGuestForm(
                    if (pct > 0) {
                      guestFormState.copy(
                          appliedPromoCode = code,
                          discountPercent = pct,
                          promoMessage = "تم تفعيل خصم $pct% بكود $code بنجاح.",
                      )
                    } else {
                      guestFormState.copy(
                          appliedPromoCode = null,
                          discountPercent = 0,
                          promoMessage = "الكود غير صالح. جرّب MAHA10 أو EGYPT2030.",
                      )
                    }
                )
              },
              onSelectPaymentMethod = { method ->
                onUpdateGuestForm(guestFormState.copy(paymentMethod = method))
              },
              onUpdatePaymentReference = { ref ->
                onUpdateGuestForm(guestFormState.copy(paymentReference = ref))
              },
              onUpdateSignerName = { signer ->
                onUpdateGuestForm(guestFormState.copy(signerName = signer))
              },
              onUpdateSignatureVector = { vector ->
                onUpdateGuestForm(guestFormState.copy(signatureVector = vector))
              },
              onSubmitBooking = {
                onRequireAccount(
                    AppTab.PACKAGES,
                    "يرجى تسجيل الدخول واستكمال إجراءات التوثيق في صفحة حسابي لإتمام الحجز.",
                )
              },
              onClearConfirmation = {},
              onRequireAccount = { notice -> onRequireAccount(AppTab.PACKAGES, notice) },
              onViewBookings = { onOpenLibrary(true) },
              onOpenPrintPreview = onOpenPrintPreview,
              modifier = contentModifier,
          )
      AppTab.AI_TRIAGE ->
          LegalAiScreen(
              isSignedIn = false,
              isAccountVerified = false,
              viewModel = null,
              onBookRecommendedPackage = { pkgId, caseHint ->
                val pkg = LegalContentCatalog.findPackage(pkgId)
                onUpdateGuestForm(
                    guestFormState.copy(selectedPackage = pkg, caseSummary = caseHint)
                )
                onTabSelected(AppTab.PACKAGES)
              },
              onRequireAccount = { notice -> onRequireAccount(AppTab.AI_TRIAGE, notice) },
              modifier = contentModifier,
          )
      AppTab.LIBRARY ->
          LibraryAndBookingsScreen(
              isSignedIn = false,
              showBookingsInitially = openBookingsSegment,
              bookingsState = null,
              onSubmitPaymentReference = { _, _ -> },
              onUpdateClientNotes = { _, _ -> },
              onCancelBooking = {},
              onDeleteBooking = {},
              onBookFromArticle = { pkgId, areaTitle, summaryHint ->
                val pkg = LegalContentCatalog.findPackage(pkgId)
                onUpdateGuestForm(
                    guestFormState.copy(
                        selectedPackage = pkg,
                        practiceAreaTitle = areaTitle,
                        caseSummary =
                            guestFormState.caseSummary.ifBlank { summaryHint },
                    )
                )
                onTabSelected(AppTab.PACKAGES)
              },
              onGoToPackages = { onTabSelected(AppTab.PACKAGES) },
              onRequireAccount = { notice -> onRequireAccount(AppTab.LIBRARY, notice) },
              onOpenPrintPreview = onOpenPrintPreview,
              modifier = contentModifier,
          )
      AppTab.ACCOUNT ->
          AccountVerificationScreen(
              user = null,
              userProfileState = null,
              isSavingVerification = false,
              verificationError = null,
              redirectNotice = redirectNotice,
              onClearRedirectNotice = onClearRedirectNotice,
              onAuthSuccess = {},
              onSignOut = {},
              onSaveVerification = { _, _, _, _, _, _, _, _ -> },
              themeMode = themeMode,
              onChangeThemeMode = onChangeThemeMode,
              onOpenPrintPreview = onOpenPrintPreview,
              modifier = contentModifier,
          )
    }
  }
}

@Composable
private fun AuthenticatedShell(
    user: FirebaseUser,
    initialGuestDraft: BookingFormState,
    currentTab: AppTab,
    openBookingsSegment: Boolean,
    redirectNotice: String?,
    pendingReturnTab: AppTab?,
    themeMode: AppThemeMode,
    onChangeThemeMode: (AppThemeMode) -> Unit,
    onToggleQuickTheme: () -> Unit,
    onOpenPrintPreview: (PrintableLegalDocument) -> Unit,
    onTabSelected: (AppTab) -> Unit,
    onOpenLibrary: (Boolean) -> Unit,
    onRequireAccount: (returnTab: AppTab, notice: String) -> Unit,
    onClearRedirectNotice: () -> Unit,
    onVerificationCompleted: () -> Unit,
    onSignOut: () -> Unit,
) {
  val scope = rememberCoroutineScope()

  val consultationsViewModel: ConsultationsViewModel =
      viewModel(
          key = user.uid,
          factory =
              viewModelFactory {
                initializer {
                  val app =
                      checkNotNull(this[APPLICATION_KEY]) {
                        "APPLICATION_KEY missing from CreationExtras"
                      }
                  val databaseId = app.getString(R.string.firestore_database_id)
                  val db = FirebaseFirestore.getInstance(databaseId)
                  ConsultationsViewModel(
                      repository = ConsultationRepository(db),
                      currentUserId = user.uid,
                      initialUser = user,
                  )
                }
              },
      )

  val legalAiViewModel: LegalAiViewModel =
      viewModel(
          key = "ai_${user.uid}",
          factory =
              viewModelFactory {
                initializer { LegalAiViewModel(LegalAiRepository()) }
              },
      )

  LaunchedEffect(user.uid) {
    if (initialGuestDraft.caseSummary.isNotBlank() ||
        initialGuestDraft.selectedPackage.id != LegalContentCatalog.packages[1].id
    ) {
      consultationsViewModel.prefillFromContext(
          packageId = initialGuestDraft.selectedPackage.id,
          practiceAreaTitle = initialGuestDraft.practiceAreaTitle,
          caseHint = initialGuestDraft.caseSummary.takeIf { it.isNotBlank() },
      )
    }
    if (initialGuestDraft.signatureVector.isNotBlank()) {
      consultationsViewModel.updateSignatureVector(initialGuestDraft.signatureVector)
    }
    if (initialGuestDraft.clientPhone.isNotBlank()) {
      consultationsViewModel.updateClientPhone(initialGuestDraft.clientPhone)
    }
  }

  val isDeveloperAdmin by consultationsViewModel.isDeveloperAdmin.collectAsStateWithLifecycle()
  val userProfileState by consultationsViewModel.userProfileState.collectAsStateWithLifecycle()
  val myMemberApplicationState by
      consultationsViewModel.myMemberApplicationState.collectAsStateWithLifecycle()
  val allMemberApplicationsState by
      consultationsViewModel.allMemberApplicationsState.collectAsStateWithLifecycle()
  val bookingsState by consultationsViewModel.bookingsState.collectAsStateWithLifecycle()
  val formState by consultationsViewModel.formState.collectAsStateWithLifecycle()
  val isSavingVerification by consultationsViewModel.isSavingVerification.collectAsStateWithLifecycle()
  val verificationError by consultationsViewModel.verificationError.collectAsStateWithLifecycle()
  val isSubmittingMemberApp by consultationsViewModel.isSubmittingMemberApp.collectAsStateWithLifecycle()
  val memberAppError by consultationsViewModel.memberAppError.collectAsStateWithLifecycle()
  val reviewingMemberId by consultationsViewModel.reviewingMemberId.collectAsStateWithLifecycle()
  val actionMessage by consultationsViewModel.actionMessage.collectAsStateWithLifecycle()

  var showingDeveloperDashboard by rememberSaveable(user.uid) { mutableStateOf(false) }

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(actionMessage) {
    val msg = actionMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      consultationsViewModel.clearActionMessage()
    }
  }

  BackHandler(enabled = showingDeveloperDashboard || currentTab != AppTab.HOME) {
    if (showingDeveloperDashboard) {
      showingDeveloperDashboard = false
    } else {
      onTabSelected(AppTab.HOME)
    }
  }

  val profile = (userProfileState as? UiState.Success)?.data
  val isAccountVerified =
      profile?.accountVerified == true &&
          profile.privacyConsentAccepted &&
          profile.esignatureConsentAccepted

  val activeBookingsCount =
      (bookingsState as? UiState.Success)?.data?.count {
        BookingStatus.fromRaw(it.status) != BookingStatus.CANCELLED
      } ?: 0

  AdaptiveAppScaffold(
      currentTab = currentTab,
      snackbarHostState = snackbarHostState,
      onTabSelected = { tab ->
        showingDeveloperDashboard = false
        onTabSelected(tab)
      },
  ) { contentModifier ->
    if (showingDeveloperDashboard && isDeveloperAdmin) {
      DeveloperDashboardScreen(
          adminEmail = user.email ?: AdminConfig.PRIMARY_DEVELOPER_EMAIL,
          applicationsState = allMemberApplicationsState,
          reviewingMemberId = reviewingMemberId,
          onReviewApplication = consultationsViewModel::reviewMemberApplication,
          onOpenPrintPreview = onOpenPrintPreview,
          onBack = { showingDeveloperDashboard = false },
          modifier = contentModifier,
      )
    } else {
      when (currentTab) {
        AppTab.HOME ->
            HomeScreen(
                isSignedIn = true,
                isAccountVerified = isAccountVerified,
                userName = profile?.displayName?.ifBlank { null } ?: user.displayName.orEmpty(),
                activeBookingsCount = activeBookingsCount,
                onToggleQuickTheme = onToggleQuickTheme,
                onPreviewOfficePrint = {
                  onOpenPrintPreview(LegalPrintHelper.fromOfficeIdentity())
                },
                onNavigateToBooking = { pkgId, areaTitle ->
                  if (pkgId != null || areaTitle != null) {
                    consultationsViewModel.prefillFromContext(pkgId, areaTitle)
                  }
                  onTabSelected(AppTab.PACKAGES)
                },
                onNavigateToAi = { onTabSelected(AppTab.AI_TRIAGE) },
                onNavigateToLibrary = onOpenLibrary,
                onNavigateToAccount = { onTabSelected(AppTab.ACCOUNT) },
                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                modifier = contentModifier,
            )
        AppTab.PACKAGES ->
            PackagesBookingScreen(
                isSignedIn = true,
                isAccountVerified = isAccountVerified,
                formState = formState,
                onSelectPackage = consultationsViewModel::selectPackage,
                onSelectPracticeArea = consultationsViewModel::selectPracticeArea,
                onSelectFormat = consultationsViewModel::selectFormat,
                onSelectDate = consultationsViewModel::selectDate,
                onSelectSlot = consultationsViewModel::selectSlot,
                onUpdateClientName = consultationsViewModel::updateClientName,
                onUpdateClientPhone = consultationsViewModel::updateClientPhone,
                onUpdateCaseSummary = consultationsViewModel::updateCaseSummary,
                onUpdatePromoInput = consultationsViewModel::updatePromoInput,
                onApplyPromoCode = consultationsViewModel::applyPromoCode,
                onSelectPaymentMethod = consultationsViewModel::selectPaymentMethod,
                onUpdatePaymentReference = consultationsViewModel::updatePaymentReference,
                onUpdateSignerName = consultationsViewModel::updateSignerName,
                onUpdateSignatureVector = consultationsViewModel::updateSignatureVector,
                onSubmitBooking = consultationsViewModel::submitBooking,
                onClearConfirmation = consultationsViewModel::clearBookingConfirmation,
                onRequireAccount = { notice -> onRequireAccount(AppTab.PACKAGES, notice) },
                onViewBookings = { onOpenLibrary(true) },
                onOpenPrintPreview = onOpenPrintPreview,
                modifier = contentModifier,
            )
        AppTab.AI_TRIAGE ->
            LegalAiScreen(
                isSignedIn = true,
                isAccountVerified = isAccountVerified,
                viewModel = legalAiViewModel,
                onBookRecommendedPackage = { pkgId, caseHint ->
                  consultationsViewModel.prefillFromContext(pkgId, null, caseHint)
                  onTabSelected(AppTab.PACKAGES)
                },
                onRequireAccount = { notice -> onRequireAccount(AppTab.AI_TRIAGE, notice) },
                modifier = contentModifier,
            )
        AppTab.LIBRARY ->
            LibraryAndBookingsScreen(
                isSignedIn = true,
                showBookingsInitially = openBookingsSegment,
                bookingsState = bookingsState,
                onSubmitPaymentReference = consultationsViewModel::submitPaymentReference,
                onUpdateClientNotes = consultationsViewModel::updateClientNotes,
                onCancelBooking = consultationsViewModel::cancelBooking,
                onDeleteBooking = consultationsViewModel::deleteBooking,
                onBookFromArticle = { pkgId, areaTitle, summaryHint ->
                  consultationsViewModel.prefillFromContext(pkgId, areaTitle, summaryHint)
                  onTabSelected(AppTab.PACKAGES)
                },
                onGoToPackages = { onTabSelected(AppTab.PACKAGES) },
                onRequireAccount = { notice -> onRequireAccount(AppTab.LIBRARY, notice) },
                onOpenPrintPreview = onOpenPrintPreview,
                modifier = contentModifier,
            )
        AppTab.ACCOUNT ->
            AccountVerificationScreen(
                user = user,
                userProfileState = userProfileState,
                isSavingVerification = isSavingVerification,
                verificationError = verificationError,
                redirectNotice = redirectNotice,
                onClearRedirectNotice = onClearRedirectNotice,
                onAuthSuccess = {},
                onSignOut = onSignOut,
                onSaveVerification = { name, email, phone, gov, area, privacyOk, esignOk, sig ->
                  consultationsViewModel.saveAccountVerification(
                      displayName = name,
                      email = email,
                      phone = phone,
                      governorate = gov,
                      preferredArea = area,
                      privacyConsentAccepted = privacyOk,
                      esignatureConsentAccepted = esignOk,
                      defaultSignatureVector = sig,
                      onSuccess = {
                        if (pendingReturnTab != null) {
                          onVerificationCompleted()
                        }
                      },
                  )
                },
                isDeveloperAdmin = isDeveloperAdmin,
                myMemberApplicationState = myMemberApplicationState,
                isSubmittingMemberApp = isSubmittingMemberApp,
                memberAppError = memberAppError,
                onClearMemberAppError = consultationsViewModel::clearMemberAppError,
                onSubmitMemberApplication = consultationsViewModel::submitMemberApplication,
                onOpenDeveloperDashboard = { showingDeveloperDashboard = true },
                themeMode = themeMode,
                onChangeThemeMode = onChangeThemeMode,
                onOpenPrintPreview = onOpenPrintPreview,
                modifier = contentModifier,
            )
      }
    }
  }
}

@Composable
private fun AdaptiveAppScaffold(
    currentTab: AppTab,
    snackbarHostState: SnackbarHostState,
    onTabSelected: (AppTab) -> Unit,
    content: @Composable (Modifier) -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 840.dp

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          if (!useNavRail) {
            Column {
              HorizontalDivider(
                  thickness = 0.85.dp,
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f),
              )
              NavigationBar(
                  containerColor = MaterialTheme.colorScheme.surface,
                  windowInsets = WindowInsets.navigationBars,
                  tonalElevation = 8.dp,
              ) {
                AppTab.entries.forEach { tab ->
                  val selected = currentTab == tab
                  NavigationBarItem(
                      selected = selected,
                      onClick = { onTabSelected(tab) },
                      icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.titleRes),
                        )
                      },
                      label = {
                        Text(
                            text = stringResource(tab.titleRes),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall,
                        )
                      },
                      colors =
                          NavigationBarItemDefaults.colors(
                              selectedIconColor = MaterialTheme.colorScheme.primary,
                              selectedTextColor = MaterialTheme.colorScheme.primary,
                              indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                          ),
                      modifier = Modifier.testTag(tab.testTagName),
                  )
                }
              }
            }
          }
        },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
          ) {
            AppTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationRailItem(
                  selected = selected,
                  onClick = { onTabSelected(tab) },
                  icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = stringResource(tab.titleRes),
                    )
                  },
                  label = {
                    Text(
                        text = stringResource(tab.titleRes),
                        style = MaterialTheme.typography.labelSmall,
                    )
                  },
                  colors =
                      NavigationRailItemDefaults.colors(
                          selectedIconColor = MaterialTheme.colorScheme.primary,
                          selectedTextColor = MaterialTheme.colorScheme.primary,
                          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      ),
                  modifier = Modifier.testTag(tab.testTagName),
              )
            }
          }
        }

        Column(modifier = Modifier.weight(1f).fillMaxSize().emeraldLuxuryBackdrop()) {
          AboYoussefBrandSealStrip(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
          )
          content(Modifier.weight(1f).fillMaxSize())
        }
      }
    }
  }
}
