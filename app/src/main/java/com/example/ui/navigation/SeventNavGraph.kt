package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.components.AiFloatingSparkleButton
import com.example.ui.components.AiSearchFullScreenOverlay
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.AnimatedSplashOverlay
import com.example.ui.screens.BusinessFormScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.GlobalChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OfferDetailScreen
import com.example.ui.screens.OfferFormScreen
import com.example.ui.screens.ProfileEditScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.RequestDetailScreen
import com.example.ui.screens.SubmitRequestScreen
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.viewmodel.ActivitySegment
import com.example.ui.viewmodel.ActivityViewModel
import com.example.ui.viewmodel.AuthSessionState
import com.example.ui.viewmodel.BusinessFormViewModel
import com.example.ui.viewmodel.ExploreViewModel
import com.example.ui.viewmodel.GlobalChatViewModel
import com.example.ui.viewmodel.OfferDetailViewModel
import com.example.ui.viewmodel.OfferFormViewModel
import com.example.ui.viewmodel.ProfileViewModel
import com.example.ui.viewmodel.RequestDetailViewModel
import com.example.ui.viewmodel.SessionViewModel
import com.example.ui.viewmodel.SubmitRequestViewModel
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable data object LoginRoute
@Serializable data object RegisterRoute
@Serializable data object HomeRoute
@Serializable data object ExploreRoute
@Serializable data object GlobalChatRoute
@Serializable data object ActivityRoute
@Serializable data object ProfileRoute
@Serializable data class OfferDetailRoute(val offerId: String)
@Serializable data class OfferFormRoute(val offerId: String? = null)
@Serializable data class BusinessFormRoute(val businessId: String? = null)
@Serializable data object ProfileEditRoute
@Serializable data class SubmitRequestRoute(val offerId: String)
@Serializable data class RequestDetailRoute(val requestId: String)

private data class BottomNavTab(
  val label: String,
  val route: Any,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun SeventApp(
  sessionViewModel: SessionViewModel = viewModel(),
  exploreViewModel: ExploreViewModel = viewModel(),
  activityViewModel: ActivityViewModel = viewModel(),
  profileViewModel: ProfileViewModel = viewModel(),
  globalChatViewModel: GlobalChatViewModel = viewModel(),
) {
  val authState by sessionViewModel.uiState.collectAsStateWithLifecycle()
  var minSplashElapsed by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    delay(1100L)
    minSplashElapsed = true
  }

  Box(modifier = Modifier.fillMaxSize()) {
    when (val session = authState.sessionState) {
      AuthSessionState.Initializing -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        )
      }
      AuthSessionState.Unauthenticated -> {
        AuthNavHost(
          sessionViewModel = sessionViewModel,
        )
      }
      is AuthSessionState.Authenticated -> {
        val appContext = LocalContext.current.applicationContext
        LaunchedEffect(session.userId) {
          exploreViewModel.loadOffers()
          activityViewModel.loadRequests(appContext = appContext, notifyDiffs = false)
          activityViewModel.startRealtime(appContext)
          profileViewModel.loadAll()
          globalChatViewModel.loadInitial()
          globalChatViewModel.startRealtime()
        }
        DisposableEffect(session.userId) {
          onDispose {
            activityViewModel.stopRealtime()
            globalChatViewModel.stopRealtime()
          }
        }

        MainAuthenticatedNavHost(
          userEmail = session.email,
          sessionViewModel = sessionViewModel,
          exploreViewModel = exploreViewModel,
          activityViewModel = activityViewModel,
          profileViewModel = profileViewModel,
          globalChatViewModel = globalChatViewModel,
        )
      }
    }

    AnimatedSplashOverlay(
      visible = !minSplashElapsed || authState.sessionState is AuthSessionState.Initializing,
    )
  }
}

@Composable
private fun AuthNavHost(sessionViewModel: SessionViewModel) {
  val navController = rememberNavController()
  val authState by sessionViewModel.uiState.collectAsStateWithLifecycle()

  NavHost(
    navController = navController,
    startDestination = LoginRoute,
  ) {
    composable<LoginRoute> {
      LoginScreen(
        uiState = authState,
        onLogin = { email, password -> sessionViewModel.signIn(email, password) },
        onNavigateToRegister = { navController.navigate(RegisterRoute) },
        onClearMessages = { sessionViewModel.clearMessages() },
      )
    }
    composable<RegisterRoute> {
      RegisterScreen(
        uiState = authState,
        onRegister = { fullName, email, password, accountType ->
          sessionViewModel.signUp(
            fullName = fullName,
            email = email,
            password = password,
            accountType = accountType,
            onNeedsEmailConfirmation = {
              navController.popBackStack()
            },
          )
        },
        onBackToLogin = { navController.popBackStack() },
        onClearMessages = { sessionViewModel.clearMessages() },
      )
    }
  }
}

@Composable
private fun MainAuthenticatedNavHost(
  userEmail: String?,
  sessionViewModel: SessionViewModel,
  exploreViewModel: ExploreViewModel,
  activityViewModel: ActivityViewModel,
  profileViewModel: ProfileViewModel,
  globalChatViewModel: GlobalChatViewModel,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = backStackEntry?.destination

  val authState by sessionViewModel.uiState.collectAsStateWithLifecycle()
  val exploreState by exploreViewModel.uiState.collectAsStateWithLifecycle()
  val activityState by activityViewModel.uiState.collectAsStateWithLifecycle()
  val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
  val globalChatState by globalChatViewModel.uiState.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  var showAiOverlay by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(exploreState.actionError) {
    val msg = exploreState.actionError
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      exploreViewModel.clearActionError()
    }
  }

  LaunchedEffect(profileState.actionMessage) {
    val msg = profileState.actionMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      profileViewModel.clearMessages()
    }
  }

  LaunchedEffect(globalChatState.actionError) {
    val msg = globalChatState.actionError
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      globalChatViewModel.clearActionError()
    }
  }

  val tabs = remember {
    listOf(
      BottomNavTab(
        label = "Beranda",
        route = HomeRoute,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_beranda",
      ),
      BottomNavTab(
        label = "Jelajah",
        route = ExploreRoute,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_tab_jelajah",
      ),
      BottomNavTab(
        label = "Chat",
        route = GlobalChatRoute,
        selectedIcon = Icons.Filled.Forum,
        unselectedIcon = Icons.Outlined.Forum,
        testTag = "nav_tab_chat",
      ),
      BottomNavTab(
        label = "Aktivitas",
        route = ActivityRoute,
        selectedIcon = Icons.Filled.Assignment,
        unselectedIcon = Icons.Outlined.Assignment,
        testTag = "nav_tab_aktivitas",
      ),
      BottomNavTab(
        label = "Profil",
        route = ProfileRoute,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_tab_profil",
      ),
    )
  }

  val showBottomBar =
    currentDestination?.hasRoute<HomeRoute>() == true ||
      currentDestination?.hasRoute<ExploreRoute>() == true ||
      currentDestination?.hasRoute<GlobalChatRoute>() == true ||
      currentDestination?.hasRoute<ActivityRoute>() == true ||
      currentDestination?.hasRoute<ProfileRoute>() == true

  fun navigateToTab(route: Any) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  if (showAiOverlay) {
    AiSearchFullScreenOverlay(
      uiState = exploreState,
      onNlQueryChange = exploreViewModel::updateNlQueryInput,
      onRunAiSearch = exploreViewModel::runAiNlSearch,
      onClearAiSearch = exploreViewModel::clearAiSearch,
      onApplyAndClose = {
        showAiOverlay = false
        if (currentDestination?.hasRoute<ExploreRoute>() != true) {
          navigateToTab(ExploreRoute)
        }
      },
      onOfferClick = { offerId ->
        showAiOverlay = false
        navController.navigate(OfferDetailRoute(offerId))
      },
      onToggleFavorite = { offerId -> exploreViewModel.toggleFavorite(offerId) },
      onDismiss = { showAiOverlay = false },
    )
  }

  Scaffold(
    containerColor = AppBackground,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    floatingActionButton = {
      if (showBottomBar && currentDestination?.hasRoute<GlobalChatRoute>() != true) {
        AiFloatingSparkleButton(
          onClick = { showAiOverlay = true },
        )
      }
    },
    bottomBar = {
      if (showBottomBar) {
        Column {
          HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
          NavigationBar(
            containerColor = SurfaceCard,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars,
          ) {
            tabs.forEach { tab ->
              val selected =
                when (tab.route) {
                  is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                  is ExploreRoute -> currentDestination?.hasRoute<ExploreRoute>() == true
                  is GlobalChatRoute -> currentDestination?.hasRoute<GlobalChatRoute>() == true
                  is ActivityRoute -> currentDestination?.hasRoute<ActivityRoute>() == true
                  is ProfileRoute -> currentDestination?.hasRoute<ProfileRoute>() == true
                  else -> false
                }
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                    modifier = Modifier.size(20.dp),
                  )
                },
                label = {
                  Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = BrandBlue,
                  selectedTextColor = BrandBlue,
                  indicatorColor = BrandBlueSoft,
                  unselectedIconColor = TextMuted,
                  unselectedTextColor = TextMuted,
                ),
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }
      }
    },
  ) { innerPadding ->
    NavHost(
      navController = navController,
      startDestination = HomeRoute,
      modifier = Modifier.padding(innerPadding),
    ) {
      composable<HomeRoute> {
        HomeScreen(
          profile = profileState.profile ?: authState.currentProfile,
          exploreState = exploreState,
          onSearchClick = { navigateToTab(ExploreRoute) },
          onCategoryClick = { category ->
            exploreViewModel.setCategoryDirect(category)
            navigateToTab(ExploreRoute)
          },
          onCreateOfferClick = { navController.navigate(OfferFormRoute(null)) },
          onCreateBusinessClick = { navController.navigate(BusinessFormRoute(null)) },
          onOfferClick = { offerId -> navController.navigate(OfferDetailRoute(offerId)) },
          onToggleFavorite = { offerId -> exploreViewModel.toggleFavorite(offerId) },
          onSeeAllOffers = { navigateToTab(ExploreRoute) },
          onRetry = { exploreViewModel.loadOffers() },
        )
      }

      composable<ExploreRoute> {
        ExploreScreen(
          uiState = exploreState,
          onOpenAiOverlay = { showAiOverlay = true },
          onClearAiSearch = exploreViewModel::clearAiSearch,
          onSearchQueryChange = exploreViewModel::updateSearchQuery,
          onIndustryQueryChange = exploreViewModel::updateIndustryQuery,
          onSelectIndustryPreset = exploreViewModel::selectIndustryPreset,
          onExecutePostgrestSearch = { exploreViewModel.executePostgrestSearch(debounceMs = 0L, forceFetch = true) },
          onCityFilterChange = exploreViewModel::updateCityFilter,
          onSelectCityChip = exploreViewModel::selectCityChip,
          onSelectCategory = exploreViewModel::selectCategory,
          onSelectServiceMode = exploreViewModel::selectServiceMode,
          onSelectPricingType = exploreViewModel::selectPricingType,
          onToggleOnlyFavorites = exploreViewModel::toggleOnlyFavorites,
          onClearFilters = exploreViewModel::clearFilters,
          onOfferClick = { offerId -> navController.navigate(OfferDetailRoute(offerId)) },
          onToggleFavorite = { offerId -> exploreViewModel.toggleFavorite(offerId) },
          onRefresh = { exploreViewModel.loadOffers() },
        )
      }

      composable<GlobalChatRoute> {
        GlobalChatScreen(
          uiState = globalChatState,
          onMessageInputChange = globalChatViewModel::onMessageInputChanged,
          onTriggerMention = globalChatViewModel::insertMentionTrigger,
          onSelectMention = globalChatViewModel::selectMention,
          onDismissMention = globalChatViewModel::dismissMentionSuggestions,
          onUploadFile = globalChatViewModel::uploadAttachment,
          onClearAttachment = globalChatViewModel::clearPendingAttachment,
          onSendMessage = globalChatViewModel::sendMessage,
          onRefresh = { globalChatViewModel.loadInitial() },
          onSilentRefresh = globalChatViewModel::refreshSilently,
        )
      }

      composable<ActivityRoute> {
        ActivityScreen(
          uiState = activityState,
          onSelectSegment = activityViewModel::selectSegment,
          onSelectStatusFilter = activityViewModel::selectStatusFilter,
          onRequestClick = { requestId -> navController.navigate(RequestDetailRoute(requestId)) },
          onExploreClick = { navigateToTab(ExploreRoute) },
          onRefresh = { activityViewModel.loadRequests() },
        )
      }

      composable<ProfileRoute> {
        ProfileScreen(
          uiState = profileState,
          userEmail = userEmail,
          onRefresh = { profileViewModel.loadAll() },
          onEditProfile = { navController.navigate(ProfileEditRoute) },
          onCreateBusiness = { navController.navigate(BusinessFormRoute(null)) },
          onEditBusiness = { bizId -> navController.navigate(BusinessFormRoute(bizId)) },
          onCreateOffer = { navController.navigate(OfferFormRoute(null)) },
          onEditOffer = { offerId -> navController.navigate(OfferFormRoute(offerId)) },
          onToggleOfferActive = { offerId, next ->
            profileViewModel.toggleOfferActive(offerId, next)
            exploreViewModel.loadOffers()
          },
          onSignOut = { sessionViewModel.signOut() },
        )
      }

      composable<OfferDetailRoute> { entry ->
        val route = entry.toRoute<OfferDetailRoute>()
        val vm: OfferDetailViewModel = viewModel(key = "offer_detail_${route.offerId}")
        val detailState by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(route.offerId) {
          vm.load(route.offerId)
        }

        OfferDetailScreen(
          uiState = detailState,
          onBack = { navController.popBackStack() },
          onRetry = { vm.load(route.offerId) },
          onToggleFavorite = {
            vm.toggleFavorite()
            exploreViewModel.loadOffers()
          },
          onApplyPartnership = { offerId ->
            navController.navigate(SubmitRequestRoute(offerId))
          },
          onEditOffer = { offerId ->
            navController.navigate(OfferFormRoute(offerId))
          },
        )
      }

      composable<OfferFormRoute> { entry ->
        val route = entry.toRoute<OfferFormRoute>()
        val vm: OfferFormViewModel = viewModel(key = "offer_form_${route.offerId ?: "new"}")
        val formState by vm.uiState.collectAsStateWithLifecycle()
        val appContext = LocalContext.current.applicationContext

        LaunchedEffect(route.offerId) {
          vm.loadForEdit(route.offerId)
        }

        OfferFormScreen(
          offerId = route.offerId,
          uiState = formState,
          onBack = { navController.popBackStack() },
          onPickPhoto = { uri, onUploaded ->
            vm.uploadOfferImage(appContext, uri, onUploaded)
          },
          onRefineDescriptionWithAi = { title, category, mode, pricing, city, notes, onStream ->
            vm.refineDescriptionWithAi(title, category, mode, pricing, city, notes, onStream)
          },
          onSave = { title, category, description, serviceArea, city, province, serviceMode, pricingType, priceInput, priceUnit, imageUrl, isActive ->
            vm.saveOffer(
              offerId = route.offerId,
              title = title,
              category = category,
              description = description,
              serviceArea = serviceArea,
              city = city,
              province = province,
              serviceMode = serviceMode,
              pricingType = pricingType,
              priceInput = priceInput,
              priceUnit = priceUnit,
              imageUrl = imageUrl,
              isActive = isActive,
              onSuccess = {
                exploreViewModel.loadOffers()
                profileViewModel.loadAll()
                navController.popBackStack()
              },
            )
          },
        )
      }

      composable<BusinessFormRoute> { entry ->
        val route = entry.toRoute<BusinessFormRoute>()
        val vm: BusinessFormViewModel = viewModel(key = "biz_form_${route.businessId ?: "new"}")
        val formState by vm.uiState.collectAsStateWithLifecycle()
        val appContext = LocalContext.current.applicationContext

        LaunchedEffect(route.businessId) {
          vm.loadForEdit(route.businessId)
        }

        BusinessFormScreen(
          businessId = route.businessId,
          uiState = formState,
          onBack = { navController.popBackStack() },
          onPickLogo = { uri, onUploaded ->
            vm.uploadBusinessLogo(appContext, uri, onUploaded)
          },
          onSave = { name, category, description, address, city, province, logoUrl, isActive ->
            vm.saveBusiness(
              businessId = route.businessId,
              name = name,
              category = category,
              description = description,
              address = address,
              city = city,
              province = province,
              logoUrl = logoUrl,
              isActive = isActive,
              onSuccess = {
                profileViewModel.loadAll()
                navController.popBackStack()
              },
            )
          },
        )
      }

      composable<ProfileEditRoute> {
        val appContext = LocalContext.current.applicationContext
        ProfileEditScreen(
          uiState = profileState,
          onBack = { navController.popBackStack() },
          onPickAvatar = { uri, onUploaded ->
            profileViewModel.uploadAvatar(appContext, uri, onUploaded)
          },
          onSave = { fullName, accountType, bio, city, province, avatarUrl ->
            profileViewModel.updateProfile(
              fullName = fullName,
              accountType = accountType,
              bio = bio,
              city = city,
              province = province,
              avatarUrl = avatarUrl,
              onSuccess = {
                sessionViewModel.refreshProfile()
                navController.popBackStack()
              },
            )
          },
        )
      }

      composable<SubmitRequestRoute> { entry ->
        val route = entry.toRoute<SubmitRequestRoute>()
        val vm: SubmitRequestViewModel = viewModel(key = "submit_req_${route.offerId}")
        val submitState by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(route.offerId) {
          vm.load(route.offerId)
        }

        SubmitRequestScreen(
          uiState = submitState,
          onBack = { navController.popBackStack() },
          onSelectBusiness = vm::selectBusiness,
          onCreateBusinessClick = { navController.navigate(BusinessFormRoute(null)) },
          onGenerateDraftWithAi = vm::generatePitchDraftWithAi,
          onSubmit = { message ->
            vm.submit(route.offerId, message) { createdRequestId ->
              activityViewModel.selectSegment(ActivitySegment.SENT)
              activityViewModel.loadRequests()
              navController.navigate(RequestDetailRoute(createdRequestId)) {
                popUpTo(OfferDetailRoute(route.offerId)) {
                  inclusive = false
                }
              }
            }
          },
          onRetry = { vm.load(route.offerId) },
        )
      }

      composable<RequestDetailRoute> { entry ->
        val route = entry.toRoute<RequestDetailRoute>()
        val vm: RequestDetailViewModel = viewModel(key = "req_detail_${route.requestId}")
        val reqState by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(route.requestId) {
          vm.load(route.requestId)
          vm.startRealtime(route.requestId)
        }
        DisposableEffect(route.requestId) {
          onDispose {
            vm.stopRealtime()
          }
        }

        RequestDetailScreen(
          uiState = reqState,
          onBack = { navController.popBackStack() },
          onRefresh = { vm.load(route.requestId) },
          onUpdateStatus = { nextStatus ->
            vm.updateStatus(route.requestId, nextStatus)
            activityViewModel.loadRequests()
          },
          onSendMessage = { content, onSent ->
            vm.sendMessage(route.requestId, content, onSent)
          },
          onClearActionMessage = vm::clearActionMessage,
        )
      }
    }
  }
}
