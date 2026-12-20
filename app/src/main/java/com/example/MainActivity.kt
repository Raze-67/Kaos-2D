package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AuthHelper
import com.example.data.GoogleAuthOutcome
import com.example.data.OnlineRepository
import com.example.data.PlayerRepository
import com.example.model.AppScreen
import com.example.model.AuthResult
import com.example.model.CameraMode
import com.example.model.PlayerProfile
import com.example.model.SupportCardType
import com.example.ui.GameViewModel
import com.example.ui.components.ArenaCanvas
import com.example.ui.components.FirstPersonArenaCanvas
import com.example.ui.components.GameHudOverlay
import com.example.ui.components.LootOfferBanner
import com.example.ui.components.QuizOverlay
import com.example.ui.components.TouchControlsOverlay
import com.example.ui.components.WeaponSwapOverlay
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    KaosAuthGate()
                }
            }
        }
    }
}

@Composable
private fun KaosAuthGate() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localRepo = remember { PlayerRepository(context.applicationContext) }
    val savedLocalProfile by localRepo.profileFlow.collectAsStateWithLifecycle(initialValue = PlayerProfile())
    val firebaseAuth = remember { runCatching { Firebase.auth }.getOrNull() }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(firebaseAuth?.currentUser) }
    var localSessionActive by remember { mutableStateOf(false) }
    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(firebaseAuth) {
        if (firebaseAuth == null) return@DisposableEffect onDispose {}
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                localSessionActive = false
            }
        }
        firebaseAuth.addAuthStateListener(listener)
        onDispose { firebaseAuth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    when {
        user != null -> {
            key(user.uid) {
                val appContext = context.applicationContext
                val vm: GameViewModel = viewModel(
                    key = "cloud_${user.uid}",
                    factory = viewModelFactory {
                        initializer {
                            GameViewModel(
                                repository = runCatching { OnlineRepository(appContext) }.getOrNull(),
                                currentUid = user.uid,
                                isCloudSignedIn = true,
                            )
                        }
                    },
                )
                AuthenticatedKaosApp(
                    vm = vm,
                    onLogout = {
                        scope.launch {
                            AuthHelper.signOut(context)
                        }
                    },
                )
            }
        }

        localSessionActive -> {
            key("local_${savedLocalProfile.identifier}") {
                val vm: GameViewModel = viewModel(
                    key = "local_${savedLocalProfile.identifier.ifBlank { "player" }}",
                    factory = viewModelFactory {
                        initializer {
                            GameViewModel(
                                repository = null,
                                currentUid = savedLocalProfile.identifier.ifBlank { "local_player" },
                                isCloudSignedIn = false,
                                localRepository = localRepo,
                            )
                        }
                    },
                )
                AuthenticatedKaosApp(
                    vm = vm,
                    onLogout = {
                        scope.launch {
                            localRepo.logout()
                            localSessionActive = false
                        }
                    },
                )
            }
        }

        else -> {
            LoginScreen(
                savedLocalProfile = savedLocalProfile,
                isLoading = authLoading,
                authError = authError,
                onClearError = { authError = null },
                onResumeLocal = {
                    authError = null
                    localSessionActive = true
                },
                onLocalLogin = { name, code ->
                    scope.launch {
                        when (val res = localRepo.loginAccount(name, code)) {
                            is AuthResult.Success -> {
                                authError = null
                                localSessionActive = true
                            }
                            is AuthResult.Error -> authError = res.messageAr
                        }
                    }
                },
                onLocalRegister = { name, code ->
                    scope.launch {
                        when (val res = localRepo.registerAccount(name, name, code)) {
                            is AuthResult.Success -> {
                                authError = null
                                localSessionActive = true
                            }
                            is AuthResult.Error -> authError = res.messageAr
                        }
                    }
                },
                onGoogleSignIn = {
                    scope.launch {
                        authLoading = true
                        authError = null
                        when (val res = AuthHelper.signInWithGoogle(context)) {
                            is GoogleAuthOutcome.SignedIn -> currentUser = res.user
                            GoogleAuthOutcome.Cancelled -> Unit
                            GoogleAuthOutcome.NoAuthorizedAccount ->
                                authError = "اختر حساب Google للمتابعة أو استخدم خيار اسم ورمز"
                            is GoogleAuthOutcome.Error -> authError = res.messageAr
                        }
                        authLoading = false
                    }
                },
            )
        }
    }
}

@Composable
private fun AuthenticatedKaosApp(
    vm: GameViewModel,
    onLogout: () -> Unit,
) {
    val screen by vm.screen.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val leaderboardState by vm.leaderboardState.collectAsStateWithLifecycle()
    val waitingLobbiesState by vm.waitingLobbiesState.collectAsStateWithLifecycle()
    val activeLobby by vm.activeLobby.collectAsStateWithLifecycle()
    val onlineBusy by vm.onlineBusy.collectAsStateWithLifecycle()
    val onlineError by vm.onlineError.collectAsStateWithLifecycle()
    val hud by vm.hudState.collectAsStateWithLifecycle()
    val frameTick by vm.frameTick.collectAsStateWithLifecycle()
    val matchResult by vm.matchResult.collectAsStateWithLifecycle()

    LaunchedEffect(screen) {
        if (screen == AppScreen.PLAYING) {
            var lastNanos = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                vm.stepFrame(dt)
            }
        }
    }

    when (screen) {
        AppScreen.LOGIN, AppScreen.LOBBY -> {
            LobbyScreen(
                profile = profile,
                currentUid = vm.currentUid,
                leaderboardState = leaderboardState,
                waitingLobbiesState = waitingLobbiesState,
                activeLobby = activeLobby,
                onlineBusy = onlineBusy,
                onlineError = onlineError,
                onCreateLobby = vm::createOnlineLobby,
                onJoinLobbyByCode = vm::joinOnlineLobbyByCode,
                onJoinLobby = vm::joinOnlineLobby,
                onLeaveLobby = vm::leaveOnlineLobby,
                onStartLobbyMatch = vm::startOnlineLobbyMatch,
                onClearOnlineError = vm::clearOnlineError,
                onLogout = onLogout,
                onStartBattle = vm::startBattle,
                selectedBackAccessory = vm.engine.playerBackAccessory,
                onSelectBackAccessory = vm::setBackAccessory,
            )
        }

        AppScreen.PLAYING -> {
            BackHandler { vm.goToLobby() }
            Box(modifier = Modifier.fillMaxSize()) {
                if (hud.cameraMode == CameraMode.FIRST_PERSON) {
                    FirstPersonArenaCanvas(
                        engine = vm.engine,
                        frameTick = frameTick,
                        onLookDelta = vm::applyLookDelta,
                    )
                } else {
                    ArenaCanvas(
                        engine = vm.engine,
                        frameTick = frameTick,
                    )
                }
                GameHudOverlay(
                    engine = vm.engine,
                    hud = hud,
                    frameTick = frameTick,
                    onSelectWeapon = vm::selectWeaponSlot,
                    onJump = vm::jump,
                    onToggleCrouch = vm::toggleCrouch,
                    onToggleCamera = vm::toggleCameraMode,
                    onExitToLobby = vm::goToLobby,
                )
                TouchControlsOverlay(
                    hud = hud,
                    onMoveChange = vm::setMoveInput,
                    onAimFireChange = vm::setAimFireInput,
                    onOpenChest = vm::openNearestChest,
                    onUseBench = vm::useNearestUpgradeBench,
                    onPickupHammer = vm::pickupNearbyHammer,
                    onStartFusion = vm::startMythicFusion,
                    onCycleWeapon = vm::cycleWeapon,
                    onToggleFocusCharge = vm::toggleFocusCharge,
                    onUseCard = vm::useSupportCard,
                )
                if (hud.activeQuiz == null && hud.pendingWeaponSwap == null) {
                    hud.pendingLootOffer?.let { offer ->
                        LootOfferBanner(
                            offer = offer,
                            slotsUsed = hud.weaponSlots.size,
                            maxSlots = com.example.engine.GameEngine.MAX_WEAPON_SLOTS,
                            onAccept = vm::acceptLootOffer,
                            onDecline = vm::declineLootOffer,
                        )
                    }
                }
                hud.activeQuiz?.let { quiz ->
                    QuizOverlay(
                        quiz = quiz,
                        eliminateCardCount = hud.cards[SupportCardType.ELIMINATE_TWO] ?: 0,
                        onAnswer = vm::submitQuizAnswer,
                        onUseEliminateTwo = { vm.useSupportCard(SupportCardType.ELIMINATE_TWO) },
                    )
                }
                hud.pendingWeaponSwap?.let { incoming ->
                    WeaponSwapOverlay(
                        incomingWeapon = incoming,
                        currentSlots = hud.weaponSlots,
                        onSwapSlot = vm::confirmWeaponSwap,
                        onCancel = vm::cancelWeaponSwap,
                    )
                }
            }
        }

        AppScreen.GAME_OVER -> {
            matchResult?.let { res ->
                GameOverScreen(
                    result = res,
                    totalWins = profile.wins,
                    onRematch = vm::rematch,
                    onReturnLobby = vm::goToLobby,
                )
            } ?: LobbyScreen(
                profile = profile,
                currentUid = vm.currentUid,
                leaderboardState = leaderboardState,
                waitingLobbiesState = waitingLobbiesState,
                activeLobby = activeLobby,
                onlineBusy = onlineBusy,
                onlineError = onlineError,
                onCreateLobby = vm::createOnlineLobby,
                onJoinLobbyByCode = vm::joinOnlineLobbyByCode,
                onJoinLobby = vm::joinOnlineLobby,
                onLeaveLobby = vm::leaveOnlineLobby,
                onStartLobbyMatch = vm::startOnlineLobbyMatch,
                onClearOnlineError = vm::clearOnlineError,
                onLogout = onLogout,
                onStartBattle = vm::startBattle,
                selectedBackAccessory = vm.engine.playerBackAccessory,
                onSelectBackAccessory = vm::setBackAccessory,
            )
        }
    }
}
