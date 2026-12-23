package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutUser
import com.example.data.FutsalGoRepository
import com.example.firebase.configureAppCheck
import com.example.ui.AppMode
import com.example.ui.AppRoute
import com.example.ui.DataUiState
import com.example.ui.FutsalGoViewModel
import com.example.ui.components.CoachBottomBar
import com.example.ui.components.MemberBottomBar
import com.example.ui.components.OwnerBottomBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.CoachDashboardScreen
import com.example.ui.screens.CourtInfoScreen
import com.example.ui.screens.HistoryAndNotifScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OwnerDashboardScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QrTicketScreen
import com.example.ui.screens.SplashPreviewScreen
import com.example.ui.screens.TrainingLogScreen
import com.example.ui.screens.TrainingScreen
import com.example.ui.theme.FutsalGoTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureAppCheck(this, intent)

        setContent {
            FutsalGoTheme {
                FutsalGoRootApp()
            }
        }
    }
}

@Composable
private fun FutsalGoRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    var isCheckingSession by rememberSaveable { mutableStateOf(Firebase.auth.currentUser == null) }
    var isAuthLoading by rememberSaveable { mutableStateOf(false) }
    var authError by rememberSaveable { mutableStateOf<String?>(null) }
    var initialRequestedRole by rememberSaveable { mutableStateOf("Member") }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isCheckingSession = false
                isAuthLoading = false
                authError = null
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    isCheckingSession = false
                },
                onUnauthenticated = {
                    isCheckingSession = false
                },
            )
        } else {
            isCheckingSession = false
        }
    }

    val user = currentUser
    when {
        isCheckingSession && user == null -> {
            SplashPreviewScreen(statusText = "Memeriksa sesi Google Anda...")
        }
        user == null -> {
            AuthScreen(
                isLoading = isAuthLoading,
                errorMessage = authError,
                onGoogleSignIn = { roleLabel ->
                    initialRequestedRole = roleLabel
                    isAuthLoading = true
                    authError = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {
                            currentUser = Firebase.auth.currentUser
                            isAuthLoading = false
                            authError = null
                        },
                        onAuthError = { message ->
                            isAuthLoading = false
                            authError = message
                        },
                        onAuthCancelled = {
                            isAuthLoading = false
                        },
                    )
                },
            )
        }
        else -> {
            key(user.uid) {
                val repository = remember(context) { FutsalGoRepository(context) }
                val vm: FutsalGoViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            FutsalGoViewModel(
                                uid = user.uid,
                                displayNameFallback = user.displayName.orEmpty(),
                                emailFallback = user.email.orEmpty(),
                                repository = repository,
                            )
                        }
                    },
                )
                LaunchedEffect(initialRequestedRole, user.email) {
                    if (vm.isOwnerAccount) {
                        when (initialRequestedRole) {
                            "Coach" -> vm.switchMode(AppMode.COACH)
                            "Member" -> vm.switchMode(AppMode.MEMBER)
                            else -> vm.switchMode(AppMode.OWNER)
                        }
                    } else if (initialRequestedRole == "Owner") {
                        vm.showFeedback("Akses Owner khusus untuk akun gitinggamer345@gmail.com. Anda masuk sesuai peran akun Anda.")
                    }
                }
                AuthenticatedFutsalGoShell(
                    viewModel = vm,
                    onSignOut = {
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = {
                                initialRequestedRole = "Member"
                                currentUser = null
                            },
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedFutsalGoShell(
    viewModel: FutsalGoViewModel,
    onSignOut: () -> Unit,
) {
    var currentRoute by rememberSaveable { mutableStateOf(AppRoute.HOME) }
    var coachTab by rememberSaveable { mutableIntStateOf(0) }
    var ownerTab by rememberSaveable { mutableIntStateOf(0) }
    var logInitialSkill by rememberSaveable { mutableStateOf("Shooting") }

    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val effectiveRole by viewModel.effectiveRole.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val cachedTickets by viewModel.cachedTickets.collectAsStateWithLifecycle()
    val trainingLogsState by viewModel.trainingLogsState.collectAsStateWithLifecycle()
    val cachedTrainingLogs by viewModel.cachedTrainingLogs.collectAsStateWithLifecycle()
    val aiProgramsState by viewModel.aiProgramsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val evaluationsState by viewModel.evaluationsState.collectAsStateWithLifecycle()
    val coachAppsState by viewModel.coachApplicationsState.collectAsStateWithLifecycle()
    val selectedCourtId by viewModel.selectedCourtId.collectAsStateWithLifecycle()
    val activeBooking by viewModel.activeBooking.collectAsStateWithLifecycle()
    val aiProgramResult by viewModel.aiProgramResult.collectAsStateWithLifecycle()
    val aiAdviceResult by viewModel.aiAdviceResult.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    LaunchedEffect(effectiveRole) {
        viewModel.syncModeForRole(effectiveRole)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val userProfile = (userProfileState as? DataUiState.Success)?.data
    val displayName = userProfile?.displayName?.takeIf { it.isNotBlank() } ?: viewModel.currentDisplayName()
    val email = userProfile?.email?.takeIf { it.isNotBlank() } ?: viewModel.currentEmail()
    val bookingsList = (bookingsState as? DataUiState.Success)?.data.orEmpty()
    val notificationsList = (notificationsState as? DataUiState.Success)?.data.orEmpty()
    val unreadNotifCount = notificationsList.count { !it.read }

    val navigateTo: (AppRoute) -> Unit = { route ->
        currentRoute = route
    }

    val isOwner = viewModel.isOwnerAccount

    val goBackToHome: () -> Unit = {
        when (selectedMode) {
            AppMode.COACH -> {
                if (coachTab != 0) coachTab = 0 else if (isOwner) viewModel.switchMode(AppMode.OWNER)
            }
            AppMode.OWNER -> {
                if (ownerTab != 0) ownerTab = 0
            }
            AppMode.MEMBER -> {
                currentRoute = when (currentRoute) {
                    AppRoute.PAYMENT -> AppRoute.BOOKING
                    AppRoute.TRAINING_LOG -> AppRoute.TRAINING
                    AppRoute.HISTORY_NOTIF -> AppRoute.PROFILE
                    else -> AppRoute.HOME
                }
            }
        }
    }

    BackHandler(
        enabled = when (selectedMode) {
            AppMode.COACH -> coachTab != 0 || isOwner
            AppMode.OWNER -> ownerTab != 0
            AppMode.MEMBER -> currentRoute != AppRoute.HOME
        },
        onBack = goBackToHome,
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            when (selectedMode) {
                AppMode.COACH -> CoachBottomBar(
                    selectedTab = coachTab,
                    onSelectTab = { coachTab = it },
                )
                AppMode.OWNER -> OwnerBottomBar(
                    selectedTab = ownerTab,
                    onSelectTab = { ownerTab = it },
                )
                AppMode.MEMBER -> MemberBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = navigateTo,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            when (selectedMode) {
                AppMode.COACH -> CoachDashboardScreen(
                    selectedTab = coachTab,
                    coachName = displayName,
                    coachEmail = email,
                    evaluationsState = evaluationsState,
                    isBusy = isBusy,
                    canSwitchModes = isOwner,
                    onSubmitReview = { evalId, score, notes, suggestion ->
                        viewModel.submitCoachReview(
                            evalId = evalId,
                            coachName = displayName,
                            coachScore = score,
                            coachNotes = notes,
                            coachSuggestion = suggestion,
                        )
                    },
                    onSwitchToOwner = {
                        viewModel.switchMode(AppMode.OWNER)
                        ownerTab = 0
                    },
                    onSwitchToMember = {
                        viewModel.switchMode(AppMode.MEMBER)
                        currentRoute = AppRoute.HOME
                    },
                    onSignOut = onSignOut,
                )
                AppMode.OWNER -> OwnerDashboardScreen(
                    selectedTab = ownerTab,
                    bookingsState = bookingsState,
                    coachAppsState = coachAppsState,
                    isBusy = isBusy,
                    onUpdateBookingStatus = { booking, status ->
                        viewModel.updateBookingStatus(booking, status)
                    },
                    onUpdateCoachAppStatus = { appId, applicantUid, status ->
                        viewModel.updateCoachApplicationStatus(appId, applicantUid, status)
                    },
                    onSwitchToCoach = {
                        viewModel.switchMode(AppMode.COACH)
                        coachTab = 0
                    },
                    onSwitchToMember = {
                        viewModel.switchMode(AppMode.MEMBER)
                        currentRoute = AppRoute.HOME
                    },
                )
                AppMode.MEMBER -> when (currentRoute) {
                    AppRoute.HOME -> HomeScreen(
                        displayName = displayName,
                        unreadNotifCount = unreadNotifCount,
                        onNavigate = navigateTo,
                        onOpenCourt = { courtId ->
                            viewModel.selectCourt(courtId)
                            currentRoute = AppRoute.COURT_INFO
                        },
                        onBookCourt = { courtId ->
                            viewModel.selectCourt(courtId)
                            currentRoute = AppRoute.BOOKING
                        },
                    )
                    AppRoute.COURT_INFO -> CourtInfoScreen(
                        selectedCourtId = selectedCourtId,
                        onSelectCourt = { viewModel.selectCourt(it) },
                        onBack = { currentRoute = AppRoute.HOME },
                        onProceedBooking = { currentRoute = AppRoute.BOOKING },
                    )
                    AppRoute.BOOKING -> BookingScreen(
                        selectedCourtId = selectedCourtId,
                        isBusy = isBusy,
                        onSelectCourt = { viewModel.selectCourt(it) },
                        onBack = { currentRoute = AppRoute.HOME },
                        onConfirmBooking = { court, dateLabel, slots ->
                            viewModel.createBooking(court, dateLabel, slots) {
                                currentRoute = AppRoute.PAYMENT
                            }
                        },
                    )
                    AppRoute.PAYMENT -> PaymentScreen(
                        booking = activeBooking ?: bookingsList.firstOrNull(),
                        isBusy = isBusy,
                        onBack = { currentRoute = AppRoute.BOOKING },
                        onCopiedAccount = { viewModel.showFeedback("Nomor rekening BCA disalin.") },
                        onSubmitProof = { bookingId, proofName ->
                            viewModel.submitPaymentProof(bookingId, proofName) {
                                currentRoute = AppRoute.QR_TICKET
                            }
                        },
                        onOpenDedicatedQr = { currentRoute = AppRoute.QR_TICKET },
                    )
                    AppRoute.QR_TICKET -> QrTicketScreen(
                        activeBooking = activeBooking ?: bookingsList.firstOrNull(),
                        cachedTickets = cachedTickets,
                        onBack = { currentRoute = AppRoute.HOME },
                        onBookNow = { currentRoute = AppRoute.BOOKING },
                    )
                    AppRoute.HISTORY_NOTIF -> HistoryAndNotifScreen(
                        bookingsState = bookingsState,
                        notificationsState = notificationsState,
                        onBack = { currentRoute = AppRoute.PROFILE },
                        onOpenBookingPayment = { booking ->
                            viewModel.selectActiveBooking(booking)
                            currentRoute = AppRoute.PAYMENT
                        },
                        onOpenBookingQr = { booking ->
                            viewModel.selectActiveBooking(booking)
                            currentRoute = AppRoute.QR_TICKET
                        },
                        onMarkNotificationRead = { viewModel.markNotificationRead(it) },
                    )
                    AppRoute.TRAINING -> TrainingScreen(
                        aiProgramResult = aiProgramResult,
                        aiProgramsState = aiProgramsState,
                        onBack = { currentRoute = AppRoute.HOME },
                        onGenerateProgram = { goal, level, freq, dur ->
                            viewModel.generatePersonalProgram(goal, level, freq, dur)
                        },
                        onOpenTrainingLog = { skill ->
                            logInitialSkill = skill
                            currentRoute = AppRoute.TRAINING_LOG
                        },
                    )
                    AppRoute.TRAINING_LOG -> TrainingLogScreen(
                        initialSkill = logInitialSkill,
                        logsState = trainingLogsState,
                        cachedLogs = cachedTrainingLogs,
                        isBusy = isBusy,
                        onBack = { currentRoute = AppRoute.TRAINING },
                        onSaveLog = { skill, score, dur, notes ->
                            viewModel.saveTrainingLog(skill, score, dur, notes)
                        },
                    )
                    AppRoute.PROGRESS -> ProgressScreen(
                        logsState = trainingLogsState,
                        aiAdviceResult = aiAdviceResult,
                        isBusy = isBusy,
                        onBack = { currentRoute = AppRoute.HOME },
                        onAskAiAdvice = { skill, scores ->
                            viewModel.generateProgressRecommendation(skill, scores)
                        },
                        onRequestCoachEvaluation = { skill, score, dur ->
                            viewModel.requestEvaluation(skill, score, dur)
                        },
                        onOpenLogForm = { skill ->
                            logInitialSkill = skill
                            currentRoute = AppRoute.TRAINING_LOG
                        },
                    )
                    AppRoute.PROFILE -> ProfileScreen(
                        displayName = displayName,
                        email = email,
                        userProfile = userProfile,
                        isOwnerAccount = isOwner,
                        currentMode = selectedMode,
                        bookingCount = bookingsList.size,
                        unreadNotifCount = unreadNotifCount,
                        onBack = { currentRoute = AppRoute.HOME },
                        onOpenHistory = { currentRoute = AppRoute.HISTORY_NOTIF },
                        onUpdateProfile = { name, pos -> viewModel.updateProfile(name, pos) },
                        onSubmitCoachApplication = { name, spec -> viewModel.submitCoachApplication(name, spec) },
                        onSwitchMode = { mode ->
                            viewModel.switchMode(mode)
                            if (mode == AppMode.COACH) coachTab = 0
                            if (mode == AppMode.OWNER) ownerTab = 0
                        },
                        onSignOut = onSignOut,
                    )
                    AppRoute.COACH_DASHBOARD, AppRoute.OWNER_DASHBOARD -> Unit
                }
            }
        }
    }
}
