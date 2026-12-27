package com.example

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AuthHelper
import com.example.data.GamePrefsStore
import com.example.data.GoogleAuthOutcome
import com.example.data.OnlineRepository
import com.example.data.PlayerRepository
import com.example.model.AppScreen
import com.example.model.AuthResult
import com.example.model.CameraMode
import com.example.model.MatchPhase
import com.example.model.PlayerProfile
import com.example.model.SupportCardType
import com.example.ui.GameViewModel
import com.example.ui.components.ArenaCanvas
import com.example.ui.components.FirstPersonArenaCanvas
import com.example.ui.components.GameHudOverlay
import com.example.ui.components.LootOfferBanner
import com.example.ui.components.OrbxShopModal
import com.example.ui.components.ParachuteOverlay
import com.example.ui.components.QuizOverlay
import com.example.ui.components.SettingsModal
import com.example.ui.components.SibertronAircraftOverlay
import com.example.ui.components.TouchControlsOverlay
import com.example.ui.components.WarmupLobbyOverlay
import com.example.ui.components.WeaponSwapOverlay
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosNavyDeep
import com.example.ui.theme.KaosSlateText
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )

        setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    KaosRootHost()
                }
            }
        }
        window.decorView.post { hideSystemBars() }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun hideSystemBars() {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun KaosRootHost() {
    var splashDismissRequested by remember { mutableStateOf(false) }
    var splashRemoved by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(850L)
        splashDismissRequested = true
    }

    val splashAlpha by animateFloatAsState(
        targetValue = if (splashDismissRequested) 0f else 1f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        finishedListener = { finalValue ->
            if (finalValue == 0f) {
                splashRemoved = true
            }
        },
        label = "kaos_splash_alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KaosNavyDeep),
    ) {
        KaosAuthGate()
        if (!splashRemoved) {
            KaosSplashOverlay(
                alpha = splashAlpha,
                onSkip = { splashDismissRequested = true },
            )
        }
    }
}

@Composable
private fun KaosSplashOverlay(
    alpha: Float,
    onSkip: () -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "kaos_splash_pulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "kaos_emblem_scale",
    )
    var barStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { barStarted = true }
    val loadBarProgress by animateFloatAsState(
        targetValue = if (barStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
        label = "kaos_splash_progress",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(alpha)
            .background(KaosNavyDeep)
            .testTag("kaos_splash_overlay")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSkip,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_kaos_hero_1797731778964),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            KaosNavyDeep.copy(alpha = 0.88f),
                            KaosNavyDeep.copy(alpha = 0.68f),
                            KaosNavyDeep.copy(alpha = 0.94f),
                        ),
                    ),
                ),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                modifier = Modifier
                    .size(116.dp)
                    .scale(pulseScale),
                shape = CircleShape,
                color = KaosNavyDeep,
                border = BorderStroke(3.dp, KaosGold),
                shadowElevation = 12.dp,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_kaos_emblem_1797731777001),
                    contentDescription = stringResource(R.string.splash_emblem_desc),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.app_name),
                color = KaosGoldBright,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 6.sp,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.splash_tagline),
                color = KaosSlateText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .width(168.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(
                        width = 0.5.dp,
                        color = KaosGold.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(50),
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(loadBarProgress)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(KaosElectricCyan, KaosGoldBright),
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
private fun KaosAuthGate() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localRepo = remember { PlayerRepository(context.applicationContext) }
    val prefsStore = remember { GamePrefsStore(context.applicationContext) }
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
                                prefsStore = prefsStore,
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
                                prefsStore = prefsStore,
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
                onQuickGuestEnter = { name ->
                    scope.launch {
                        when (val res = localRepo.enterQuickGuest(name)) {
                            is AuthResult.Success -> {
                                authError = null
                                localSessionActive = true
                            }
                            is AuthResult.Error -> authError = res.messageAr
                        }
                    }
                },
                onLocalLogin = { email, code ->
                    scope.launch {
                        when (val res = localRepo.loginAccount(email, code)) {
                            is AuthResult.Success -> {
                                authError = null
                                localSessionActive = true
                            }
                            is AuthResult.Error -> authError = res.messageAr
                        }
                    }
                },
                onLocalRegister = { email, name, code ->
                    scope.launch {
                        when (val res = localRepo.registerAccount(email, name, code)) {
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
                                authError = "اختر حساب Google للأونلاين أو استخدم الدخول السريع بالاسم فقط"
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
    val settings by vm.settings.collectAsStateWithLifecycle()
    val economy by vm.economy.collectAsStateWithLifecycle()
    val savedSelectedSubjects by vm.selectedSubjects.collectAsStateWithLifecycle()
    val savedSemester by vm.selectedSemester.collectAsStateWithLifecycle()
    val lanHostIp by vm.lanHostIp.collectAsStateWithLifecycle()
    val pickaxeStyle by vm.pickaxeStyle.collectAsStateWithLifecycle()
    val gliderStyle by vm.gliderStyle.collectAsStateWithLifecycle()
    val contrailStyle by vm.contrailStyle.collectAsStateWithLifecycle()
    var showSettingsModal by remember { mutableStateOf(false) }
    var showOrbxShopModal by remember { mutableStateOf(false) }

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

    Box(modifier = Modifier.fillMaxSize()) {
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
                    orbxBalance = economy.balance,
                    onOpenOrbxShop = { showOrbxShopModal = true },
                    onOpenSettings = { showSettingsModal = true },
                    savedSelectedSubjects = savedSelectedSubjects,
                    savedSemester = savedSemester,
                    isCloudSignedIn = vm.isCloudSignedIn,
                    lanHostIp = lanHostIp,
                    onJoinLanByCodeAndIp = vm::joinLanLobby,
                    selectedPickaxe = pickaxeStyle,
                    selectedGlider = gliderStyle,
                    selectedContrail = contrailStyle,
                    onSelectPickaxe = vm::selectPickaxeStyle,
                    onSelectGlider = vm::selectGliderStyle,
                    onSelectContrail = vm::selectContrailStyle,
                )
            }

            AppScreen.PLAYING -> {
                BackHandler {
                    when {
                        showSettingsModal -> showSettingsModal = false
                        showOrbxShopModal -> showOrbxShopModal = false
                        else -> vm.goToLobby()
                    }
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    if (hud.cameraMode == CameraMode.FIRST_PERSON || hud.cameraMode == CameraMode.THIRD_PERSON) {
                        FirstPersonArenaCanvas(
                            engine = vm.engine,
                            frameTick = frameTick,
                            onLookDelta = vm::applyLookDelta,
                            isThirdPerson = hud.cameraMode == CameraMode.THIRD_PERSON,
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
                        onOpenSettings = { showSettingsModal = true },
                        onOpenOrbxShop = { showOrbxShopModal = true },
                        onStartTeamQuiz = vm::startTeamArenaQuiz,
                        onExitToLobby = vm::goToLobby,
                    )
                    TouchControlsOverlay(
                        hud = hud,
                        onMoveChange = vm::setMoveInput,
                        onAimFireChange = vm::setAimFireInput,
                        onOpenChest = vm::openNearestChest,
                        onUseBench = vm::useNearestUpgradeBench,
                        onPickupHammer = vm::pickupNearbyHammer,
                        onPickupMinigun = vm::pickupCenterMinigun,
                        onStartFusion = vm::startMythicFusion,
                        onCycleWeapon = vm::cycleWeapon,
                        onReload = vm::reloadWeapon,
                        onJump = vm::jump,
                        onDash = vm::dash,
                        onToggleFocusCharge = vm::toggleFocusCharge,
                        onUseCard = vm::useSupportCard,
                        onSwingPickaxe = vm::swingPickaxe,
                    )

                    // Match Phase Overlays: Warm-Up Lobby, Sibertron Plane, Parachute Skydiving
                    when (hud.matchPhase) {
                        MatchPhase.PRE_MATCH_LOBBY -> {
                            WarmupLobbyOverlay(
                                hud = hud,
                                onStartWarmupQuiz = vm::startWarmupQuiz,
                                onLaunchNow = vm::launchAircraftNow,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        }
                        MatchPhase.AIRCRAFT_DROP -> {
                            SibertronAircraftOverlay(
                                hud = hud,
                                onJump = vm::jumpFromAircraft,
                                onToggleView = vm::toggleSkydivingView,
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                        MatchPhase.SKYDIVING -> {
                            ParachuteOverlay(
                                hud = hud,
                                onToggleParachute = vm::toggleParachute,
                                onToggleView = vm::toggleSkydivingView,
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                        MatchPhase.PLAYING -> Unit
                    }

                    if (hud.activeQuiz == null && hud.pendingWeaponSwap == null && hud.matchPhase == MatchPhase.PLAYING) {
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
                    orbxBalance = economy.balance,
                    onOpenOrbxShop = { showOrbxShopModal = true },
                    onOpenSettings = { showSettingsModal = true },
                    savedSelectedSubjects = savedSelectedSubjects,
                    savedSemester = savedSemester,
                    isCloudSignedIn = vm.isCloudSignedIn,
                    lanHostIp = lanHostIp,
                    onJoinLanByCodeAndIp = vm::joinLanLobby,
                    selectedPickaxe = pickaxeStyle,
                    selectedGlider = gliderStyle,
                    selectedContrail = contrailStyle,
                    onSelectPickaxe = vm::selectPickaxeStyle,
                    onSelectGlider = vm::selectGliderStyle,
                    onSelectContrail = vm::selectContrailStyle,
                )
            }
        }

        if (showSettingsModal) {
            SettingsModal(
                settings = settings,
                onUpdateSettings = vm::updateSettings,
                onDismiss = { showSettingsModal = false },
            )
        }
        if (showOrbxShopModal) {
            OrbxShopModal(
                economy = economy,
                onBuyLuckBoost = vm::buyLuckBoost,
                onBuyOrEquipSkin = vm::buyOrEquipSkin,
                onUpgradeXray = vm::upgradeXrayFocus,
                onUpgradeDoubleFire = vm::upgradeDoubleFireFocus,
                onDismiss = { showOrbxShopModal = false },
            )
        }
    }
}
