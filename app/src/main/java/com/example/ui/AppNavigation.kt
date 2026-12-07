package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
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
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.model.BookingStatus
import com.example.data.model.UiState
import com.example.data.repository.ConsultationRepository
import com.example.data.repository.LegalAiRepository
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalAiScreen
import com.example.ui.screens.LibraryAndBookingsScreen
import com.example.ui.screens.PackagesBookingScreen
import com.example.viewmodel.ConsultationsViewModel
import com.example.viewmodel.LegalAiViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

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
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    val currentUser by
        auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
      AuthGateScreen(onAuthSuccess = {})
    } else {
      key(user.uid) {
        AuthenticatedShell(user = user)
      }
    }
  }
}

@Composable
private fun AuthenticatedShell(user: FirebaseUser) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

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

  val bookingsState by consultationsViewModel.bookingsState.collectAsStateWithLifecycle()
  val formState by consultationsViewModel.formState.collectAsStateWithLifecycle()
  val actionMessage by consultationsViewModel.actionMessage.collectAsStateWithLifecycle()

  var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
  var openBookingsSegment by rememberSaveable { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(actionMessage) {
    val msg = actionMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      consultationsViewModel.clearActionMessage()
    }
  }

  val activeBookingsCount =
      (bookingsState as? UiState.Success)?.data?.count {
        BookingStatus.fromRaw(it.status) != BookingStatus.CANCELLED
      } ?: 0

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 840.dp

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          if (!useNavRail) {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars,
                tonalElevation = 8.dp,
            ) {
              AppTab.entries.forEach { tab ->
                val selected = currentTab == tab
                NavigationBarItem(
                    selected = selected,
                    onClick = {
                      if (tab == AppTab.LIBRARY) openBookingsSegment = false
                      currentTab = tab
                    },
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
                  onClick = {
                    if (tab == AppTab.LIBRARY) openBookingsSegment = false
                    currentTab = tab
                  },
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
                      ),
                  modifier = Modifier.testTag(tab.testTagName),
              )
            }
          }
        }

        val contentModifier = Modifier.weight(1f).fillMaxSize()
        when (currentTab) {
          AppTab.HOME ->
              HomeScreen(
                  userName = user.displayName.orEmpty(),
                  activeBookingsCount = activeBookingsCount,
                  onNavigateToBooking = { pkgId, areaTitle ->
                    if (pkgId != null || areaTitle != null) {
                      consultationsViewModel.prefillFromContext(pkgId, areaTitle)
                    }
                    currentTab = AppTab.PACKAGES
                  },
                  onNavigateToAi = { currentTab = AppTab.AI_TRIAGE },
                  onNavigateToLibrary = { openBookings ->
                    openBookingsSegment = openBookings
                    currentTab = AppTab.LIBRARY
                  },
                  onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                  },
                  modifier = contentModifier,
              )
          AppTab.PACKAGES ->
              PackagesBookingScreen(
                  formState = formState,
                  viewModel = consultationsViewModel,
                  onViewBookings = {
                    openBookingsSegment = true
                    currentTab = AppTab.LIBRARY
                  },
                  modifier = contentModifier,
              )
          AppTab.AI_TRIAGE ->
              LegalAiScreen(
                  viewModel = legalAiViewModel,
                  onBookRecommendedPackage = { pkgId, caseHint ->
                    consultationsViewModel.prefillFromContext(pkgId, null, caseHint)
                    currentTab = AppTab.PACKAGES
                  },
                  modifier = contentModifier,
              )
          AppTab.LIBRARY ->
              LibraryAndBookingsScreen(
                  showBookingsInitially = openBookingsSegment,
                  bookingsState = bookingsState,
                  viewModel = consultationsViewModel,
                  onBookFromArticle = { pkgId, areaTitle, summaryHint ->
                    consultationsViewModel.prefillFromContext(pkgId, areaTitle, summaryHint)
                    currentTab = AppTab.PACKAGES
                  },
                  onGoToPackages = { currentTab = AppTab.PACKAGES },
                  modifier = contentModifier,
              )
        }
      }
    }
  }
}
