package com.example

import android.os.Bundle
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firestore.AdminRepository
import com.example.data.firestore.LastChanceRepository
import com.example.data.firestore.LocalNotificationHelper
import com.example.data.firestore.attemptAutoSignIn
import com.example.data.firestore.authStateFlow
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LeaderboardAndWinnersScreen
import com.example.ui.screens.MyTournamentsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingProfileScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TournamentDetailScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.state.AdminViewModel
import com.example.ui.state.MainViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LastChanceTheme
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object Routes {
    const val HOME = "home"
    const val TOURNAMENTS = "tournaments"
    const val MY_TOURNAMENTS = "my_tournaments"
    const val LEADERBOARD = "leaderboard"
    const val WINNERS_HISTORY = "winners_history"
    const val PROFILE = "profile"
    const val NOTIFICATIONS = "notifications"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val TOURNAMENT_DETAIL = "tournament_detail/{tournamentId}"

    fun tournamentDetail(tournamentId: String): String = "tournament_detail/$tournamentId"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val PrimaryDestinations = listOf(
    NavDestination(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(Routes.TOURNAMENTS, "Arena", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports, "nav_tournaments"),
    NavDestination(Routes.MY_TOURNAMENTS, "Matches", Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber, "nav_my_matches"),
    NavDestination(Routes.LEADERBOARD, "Ranks", Icons.Rounded.Leaderboard, Icons.Outlined.Leaderboard, "nav_leaderboard"),
    NavDestination(Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        LocalNotificationHelper.ensureChannel(this)
        setContent {
            LastChanceTheme {
                LastChanceRootApp()
            }
        }
    }
}

@Composable
fun LastChanceRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSplash by rememberSaveable { mutableStateOf(true) }
    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope,
        )
    }

    AnimatedContent(
        targetState = when {
            showSplash -> "splash"
            currentUser == null -> "auth"
            else -> "main_${currentUser!!.uid}"
        },
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "root_state",
    ) { target ->
        when {
            target == "splash" -> {
                SplashScreen(onFinished = { showSplash = false })
            }
            currentUser == null -> {
                AuthScreen(onAuthSuccess = {})
            }
            else -> {
                val uid = currentUser!!.uid
                key(uid) {
                    AuthenticatedArenaShell(currentUserId = uid)
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedArenaShell(currentUserId: String) {
    val context = LocalContext.current
    val mainViewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MainViewModel(LastChanceRepository(db), currentUserId)
            }
        },
    )

    val profileState by mainViewModel.userProfileState.collectAsStateWithLifecycle()
    val isAdmin by mainViewModel.isAdminState.collectAsStateWithLifecycle()
    val tournamentsState by mainViewModel.tournamentsState.collectAsStateWithLifecycle()
    val registrationsState by mainViewModel.registrationsState.collectAsStateWithLifecycle()
    val roomDetailsByTournament by mainViewModel.approvedRoomDetailsState.collectAsStateWithLifecycle()
    val matchResultsState by mainViewModel.matchResultsState.collectAsStateWithLifecycle()
    val leaderboardState by mainViewModel.leaderboardAggregatesState.collectAsStateWithLifecycle()
    val announcementsState by mainViewModel.announcementsState.collectAsStateWithLifecycle()
    val notificationsState by mainViewModel.notificationsState.collectAsStateWithLifecycle()
    val unreadCount by mainViewModel.unreadNotificationCount.collectAsStateWithLifecycle()

    val isBusy by mainViewModel.isBusy.collectAsStateWithLifecycle()
    val actionMessage by mainViewModel.actionMessage.collectAsStateWithLifecycle()
    val actionError by mainViewModel.actionError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    val seenNotificationIds = remember(currentUserId) { mutableSetOf<String>() }

    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            mainViewModel.clearFeedback()
        }
    }
    LaunchedEffect(actionError) {
        actionError?.let {
            snackbarHostState.showSnackbar(it)
            mainViewModel.clearFeedback()
        }
    }

    // Trigger local notification alerts for newly arriving unread items while app is active
    LaunchedEffect(notificationsState) {
        val list = (notificationsState as? UiState.Success)?.data ?: return@LaunchedEffect
        if (seenNotificationIds.isEmpty()) {
            seenNotificationIds.addAll(list.map { it.id })
        } else {
            val freshUnread = list.filter { !it.read && it.id !in seenNotificationIds }
            freshUnread.forEach { notif ->
                seenNotificationIds.add(notif.id)
                LocalNotificationHelper.showSystemAlert(
                    context = context,
                    notificationId = notif.id.hashCode(),
                    title = notif.title,
                    message = notif.message,
                )
            }
        }
    }

    // Check onboarding profile completion
    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack),
                contentAlignment = Alignment.Center,
            ) {
                LoadingStateBox("Loading your Last Chance profile...")
            }
            return
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                ErrorBannerCard(message = pState.message)
            }
            return
        }
        is UiState.Success -> {
            val profile = pState.data
            if (profile != null && !profile.hasCompletedEsportsProfile) {
                OnboardingProfileScreen(
                    profile = profile,
                    isBusy = isBusy,
                    errorMessage = actionError,
                    onSaveProfile = { display, ign, uid, bio ->
                        mainViewModel.savePlayerProfile(display, ign, uid, bio)
                    },
                )
                return
            }
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showNavChrome = currentRoute in PrimaryDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CarbonSurface,
                        contentColor = PureWhite,
                        actionColor = CrimsonPrimary,
                    )
                }
            },
            bottomBar = {
                if (showNavChrome && !isWideScreen) {
                    NavigationBar(
                        containerColor = CarbonSurface,
                        contentColor = PureWhite,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        PrimaryDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PureWhite,
                                    selectedTextColor = PureWhite,
                                    indicatorColor = CrimsonContainer,
                                    unselectedIconColor = MutedSteel,
                                    unselectedTextColor = MutedSteel,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showNavChrome && isWideScreen) {
                    NavigationRail(
                        containerColor = CarbonSurface,
                        contentColor = PureWhite,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        PrimaryDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PureWhite,
                                    selectedTextColor = PureWhite,
                                    indicatorColor = CrimsonContainer,
                                    unselectedIconColor = MutedSteel,
                                    unselectedTextColor = MutedSteel,
                                ),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp),
                    ) {
                        composable(Routes.HOME) {
                            HomeDashboardScreen(
                                profile = profile,
                                tournamentsState = tournamentsState,
                                registrationsState = registrationsState,
                                announcementsState = announcementsState,
                                unreadNotifications = unreadCount,
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenTournaments = { navigateTopLevel(Routes.TOURNAMENTS) },
                                onOpenMyTournaments = { navigateTopLevel(Routes.MY_TOURNAMENTS) },
                                onOpenLeaderboard = { navigateTopLevel(Routes.LEADERBOARD) },
                                onOpenWinnersHistory = { navController.navigate(Routes.WINNERS_HISTORY) },
                                onSelectTournament = { tour ->
                                    navController.navigate(Routes.tournamentDetail(tour.id))
                                },
                            )
                        }

                        composable(Routes.TOURNAMENTS) {
                            TournamentsScreen(
                                tournamentsState = tournamentsState,
                                registrationsState = registrationsState,
                                onSelectTournament = { tour ->
                                    navController.navigate(Routes.tournamentDetail(tour.id))
                                },
                            )
                        }

                        composable(
                            route = Routes.TOURNAMENT_DETAIL,
                            arguments = listOf(navArgument("tournamentId") { type = NavType.StringType }),
                        ) { entry ->
                            val tid = entry.arguments?.getString("tournamentId").orEmpty()
                            val tournament = (tournamentsState as? UiState.Success)?.data
                                ?.firstOrNull { it.id == tid }
                            val reg = (registrationsState as? UiState.Success)?.data
                                ?.firstOrNull { it.tournamentId == tid }

                            if (tournament == null) {
                                Box(
                                    modifier = Modifier.fillMaxSize().padding(16.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    EmptyStateCard(
                                        title = "Tournament Unavailable",
                                        subtitle = "This tournament may have been removed or updated.",
                                        actionLabel = "Go Back",
                                        onAction = { navController.popBackStack() },
                                    )
                                }
                            } else {
                                TournamentDetailScreen(
                                    tournament = tournament,
                                    existingRegistration = reg,
                                    profile = profile,
                                    isBusy = isBusy,
                                    errorMessage = actionError,
                                    onBack = { navController.popBackStack() },
                                    onGoToMyTournaments = { navigateTopLevel(Routes.MY_TOURNAMENTS) },
                                    onRegister = { ign, ffUid, team, partner ->
                                        mainViewModel.registerForTournament(
                                            tournament = tournament,
                                            inGameName = ign,
                                            freeFireUid = ffUid,
                                            teamName = team,
                                            partnerInfo = partner,
                                        )
                                    },
                                )
                            }
                        }

                        composable(Routes.MY_TOURNAMENTS) {
                            MyTournamentsScreen(
                                registrationsState = registrationsState,
                                tournamentsState = tournamentsState,
                                roomDetailsByTournament = roomDetailsByTournament,
                                onBrowseTournaments = { navigateTopLevel(Routes.TOURNAMENTS) },
                                onWithdrawRegistration = { reg ->
                                    mainViewModel.withdrawRegistration(reg)
                                },
                                onOpenTournament = { tour ->
                                    navController.navigate(Routes.tournamentDetail(tour.id))
                                },
                                onCopiedNotice = { msg ->
                                    snackbarScope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                },
                            )
                        }

                        composable(Routes.LEADERBOARD) {
                            LeaderboardAndWinnersScreen(
                                initialTab = 0,
                                profile = profile,
                                leaderboardState = leaderboardState,
                                matchResultsState = matchResultsState,
                                tournamentsState = tournamentsState,
                            )
                        }

                        composable(Routes.WINNERS_HISTORY) {
                            LeaderboardAndWinnersScreen(
                                initialTab = 1,
                                profile = profile,
                                leaderboardState = leaderboardState,
                                matchResultsState = matchResultsState,
                                tournamentsState = tournamentsState,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notificationsState = notificationsState,
                                onBack = { navController.popBackStack() },
                                onMarkRead = { id -> mainViewModel.markNotificationRead(id) },
                                onMarkAllRead = { mainViewModel.markAllNotificationsRead() },
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                profile = profile,
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                actionError = actionError,
                                onSaveProfile = { display, ign, uid, bio ->
                                    mainViewModel.savePlayerProfile(display, ign, uid, bio)
                                },
                                onVerifyOrganizerAccess = {
                                    mainViewModel.verifyOrganizerAccess(
                                        onSuccess = {
                                            navController.navigate(Routes.ADMIN_DASHBOARD)
                                        },
                                    )
                                },
                                onOpenAdminDashboard = {
                                    if (isAdmin) {
                                        navController.navigate(Routes.ADMIN_DASHBOARD)
                                    }
                                },
                                onSignedOut = {},
                            )
                        }

                        composable(Routes.ADMIN_DASHBOARD) {
                            if (isAdmin) {
                                val adminViewModel: AdminViewModel = viewModel(
                                    key = "admin_$currentUserId",
                                    factory = viewModelFactory {
                                        initializer {
                                            val app = checkNotNull(this[APPLICATION_KEY])
                                            val dbId = app.getString(R.string.firestore_database_id)
                                            val db = FirebaseFirestore.getInstance(dbId)
                                            AdminViewModel(AdminRepository(db), currentUserId)
                                        }
                                    },
                                )
                                AdminDashboardScreen(
                                    adminViewModel = adminViewModel,
                                    isAdmin = isAdmin,
                                    onExitAdmin = { navController.popBackStack() },
                                    onShowMessage = { msg ->
                                        snackbarScope.launch {
                                            snackbarHostState.showSnackbar(msg)
                                        }
                                    },
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
