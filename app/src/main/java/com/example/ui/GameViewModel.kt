package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudUiState
import com.example.data.GamePrefsStore
import com.example.data.LanLobbyManager
import com.example.data.LeaderboardEntry
import com.example.data.LobbyRoom
import com.example.data.OnlineRepository
import com.example.data.OperationType
import com.example.data.PlayerRepository
import com.example.data.handleFirestoreError
import com.example.engine.GameEngine
import com.example.model.AppScreen
import com.example.model.ArenaMap
import com.example.model.BackAccessory
import com.example.model.ContrailStyle
import com.example.model.Difficulty
import com.example.model.GameHudState
import com.example.model.GameMode
import com.example.model.GliderStyle
import com.example.model.HeroClass
import com.example.model.KaosSkin
import com.example.model.MatchResult
import com.example.model.OrbxEconomyState
import com.example.model.PickaxeStyle
import com.example.model.PlayerProfile
import com.example.model.PlayerSettings
import com.example.model.Semester
import com.example.model.Subject
import com.example.model.SupportCardType
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: OnlineRepository?,
    val currentUid: String,
    val isCloudSignedIn: Boolean,
    private val localRepository: PlayerRepository? = null,
    private val prefsStore: GamePrefsStore? = null,
) : ViewModel() {
    val engine = GameEngine()

    val settings: StateFlow<PlayerSettings> = prefsStore?.settingsFlow
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerSettings())
        ?: MutableStateFlow(PlayerSettings()).asStateFlow()

    val economy: StateFlow<OrbxEconomyState> = prefsStore?.economyFlow
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OrbxEconomyState())
        ?: MutableStateFlow(OrbxEconomyState()).asStateFlow()

    val selectedSubjects: StateFlow<Set<Subject>> = prefsStore?.selectedSubjectsFlow
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), setOf(Subject.SCIENCE))
        ?: MutableStateFlow(setOf(Subject.SCIENCE)).asStateFlow()

    val selectedSemester: StateFlow<Semester> = prefsStore?.selectedSemesterFlow
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Semester.FIRST)
        ?: MutableStateFlow(Semester.FIRST).asStateFlow()

    val pickaxeStyle: StateFlow<PickaxeStyle> = prefsStore?.pickaxeStyleFlow
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PickaxeStyle.DEFAULT_STEEL)
        ?: MutableStateFlow(PickaxeStyle.DEFAULT_STEEL).asStateFlow()

    val gliderStyle: StateFlow<GliderStyle> = prefsStore?.gliderStyleFlow
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GliderStyle.CLASSIC_BLUE)
        ?: MutableStateFlow(GliderStyle.CLASSIC_BLUE).asStateFlow()

    val contrailStyle: StateFlow<ContrailStyle> = prefsStore?.contrailStyleFlow
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ContrailStyle.LIGHTNING_TRAIL)
        ?: MutableStateFlow(ContrailStyle.LIGHTNING_TRAIL).asStateFlow()

    private val fallbackProfile = MutableStateFlow(
        PlayerProfile(
            identifier = currentUid,
            name = if (isCloudSignedIn) "البطل" else "اللاعب",
        )
    )

    val profile: StateFlow<PlayerProfile> = when {
        repository != null && isCloudSignedIn ->
            repository.observeUserProfile(currentUid)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), fallbackProfile.value)
        localRepository != null ->
            localRepository.profileFlow
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), fallbackProfile.value)
        else -> fallbackProfile.asStateFlow()
    }

    val leaderboardState: StateFlow<CloudUiState<List<LeaderboardEntry>>> =
        if (repository != null && isCloudSignedIn) {
            repository.observeLeaderboard()
                .map<List<LeaderboardEntry>, CloudUiState<List<LeaderboardEntry>>> { CloudUiState.Success(it) }
                .catch { error ->
                    handleFirestoreError(error, OperationType.LIST, "leaderboard")
                    emit(CloudUiState.Error("تعذر تحميل لوحة المتصدرين الآن"))
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CloudUiState.Loading)
        } else {
            flowOf(CloudUiState.Error("سجّل دخولك بحساب Google لعرض المتصدرين العالميين"))
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    CloudUiState.Error("سجّل دخولك بحساب Google لعرض المتصدرين العالميين"),
                )
        }

    val waitingLobbiesState: StateFlow<CloudUiState<List<LobbyRoom>>> =
        if (repository != null && isCloudSignedIn) {
            repository.observeWaitingLobbies()
                .map<List<LobbyRoom>, CloudUiState<List<LobbyRoom>>> { CloudUiState.Success(it) }
                .catch { error ->
                    handleFirestoreError(error, OperationType.LIST, "lobbies")
                    emit(CloudUiState.Error("تعذر تحميل الغرف المتاحة الآن"))
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CloudUiState.Loading)
        } else {
            flowOf(CloudUiState.Error("غرف Wi-Fi المحلية جاهزة بدون Google — أنشئ غرفة أو أدخل الرمز وعنوان IP"))
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    CloudUiState.Error("غرف Wi-Fi المحلية جاهزة بدون Google — أنشئ غرفة أو أدخل الرمز وعنوان IP"),
                )
        }

    private val lanLobby = LanLobbyManager(viewModelScope) { startedRoom ->
        launchFromLobbyRoom(startedRoom)
    }

    val lanHostIp: StateFlow<String?> = lanLobby.hostIp

    private val _activeLobby = MutableStateFlow<LobbyRoom?>(null)
    val activeLobby: StateFlow<LobbyRoom?> = _activeLobby.asStateFlow()

    private val _onlineBusy = MutableStateFlow(false)
    val onlineBusy: StateFlow<Boolean> = _onlineBusy.asStateFlow()

    private val _onlineError = MutableStateFlow<String?>(null)
    val onlineError: StateFlow<String?> = _onlineError.asStateFlow()

    private var activeLobbyJob: Job? = null

    private val _screen = MutableStateFlow(AppScreen.LOBBY)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _hudState = MutableStateFlow(GameHudState())
    val hudState: StateFlow<GameHudState> = _hudState.asStateFlow()

    private val _frameTick = MutableStateFlow(0L)
    val frameTick: StateFlow<Long> = _frameTick.asStateFlow()

    private val _matchResult = MutableStateFlow<MatchResult?>(null)
    val matchResult: StateFlow<MatchResult?> = _matchResult.asStateFlow()

    private var lastHero = HeroClass.SCIENTIST
    private var lastSubject = Subject.SCIENCE
    private var lastSubjects: Set<Subject> = setOf(Subject.SCIENCE)
    private var lastSemester = Semester.FIRST
    private var lastEquipGolden = false
    private var lastDifficulty = Difficulty.EASY
    private var lastGameMode = GameMode.BATTLE_ROYALE
    private var lastArenaMap = ArenaMap.SYMMETRIC_TOWN

    init {
        if (repository != null && isCloudSignedIn) {
            viewModelScope.launch {
                repository.ensureProfileInitialized(currentUid)
            }
        }
        viewModelScope.launch {
            settings.collect { s -> engine.updateSettings(s) }
        }
        viewModelScope.launch {
            economy.collect { econ ->
                engine.orbxBalance = econ.balance
                engine.setEquippedSkin(econ.equippedSkin)
                engine.xrayBonusSec = econ.xrayBonusSeconds
                engine.doubleFireBonusSec = econ.doubleFireBonusSeconds
            }
        }
        viewModelScope.launch {
            pickaxeStyle.collect { style -> engine.pickaxeStyle = style }
        }
        viewModelScope.launch {
            gliderStyle.collect { style -> engine.gliderStyle = style }
        }
        viewModelScope.launch {
            contrailStyle.collect { style -> engine.contrailStyle = style }
        }
        if (!isCloudSignedIn) {
            viewModelScope.launch {
                lanLobby.room.collect { room ->
                    _activeLobby.value = room
                }
            }
            viewModelScope.launch {
                lanLobby.error.collect { err ->
                    if (err != null) _onlineError.value = err
                }
            }
        }
        engine.onOrbxEarned = { amount ->
            if (prefsStore != null && amount > 0) {
                viewModelScope.launch { prefsStore.addOrbx(amount) }
            }
        }
        engine.onConsumeLuckBoost = {
            if (prefsStore != null) {
                viewModelScope.launch { prefsStore.consumeLuckBoost() }
            }
        }
        engine.onMatchEnded = { result ->
            _matchResult.value = result
            _screen.value = AppScreen.GAME_OVER
            if (repository != null && isCloudSignedIn) {
                viewModelScope.launch {
                    repository.recordMatchResult(
                        won = result.isVictory,
                        unlockedGoldenThisMatch = result.goldenSkinWonThisMatch,
                        hero = lastHero,
                    )
                }
            } else if (localRepository != null) {
                viewModelScope.launch {
                    localRepository.recordMatchResult(
                        won = result.isVictory,
                        unlockedGoldenThisMatch = result.goldenSkinWonThisMatch,
                    )
                }
            } else {
                val cur = fallbackProfile.value
                fallbackProfile.value = cur.copy(
                    wins = cur.wins + if (result.isVictory) 1 else 0,
                    matchesPlayed = cur.matchesPlayed + 1,
                    unlockedGoldenSkin = cur.unlockedGoldenSkin || result.goldenSkinWonThisMatch,
                    equipGoldenSkin = if (result.goldenSkinWonThisMatch) true else cur.equipGoldenSkin,
                )
            }
        }
    }

    fun clearOnlineError() {
        _onlineError.value = null
        lanLobby.clearError()
    }

    fun createOnlineLobby(subject: Subject, semester: Semester) {
        if (!isCloudSignedIn || repository == null) {
            viewModelScope.launch {
                _onlineBusy.value = true
                _onlineError.value = null
                lanLobby.createHostLobby(
                    hostUid = currentUid,
                    hostName = profile.value.name.ifBlank { "المضيف" },
                    subject = subject,
                    semester = semester,
                )
                _onlineBusy.value = false
            }
            return
        }
        viewModelScope.launch {
            _onlineBusy.value = true
            _onlineError.value = null
            repository.createLobby(subject, semester)
                .onSuccess { room -> watchLobby(room.id, room) }
                .onFailure { _onlineError.value = "تعذر إنشاء الغرفة، حاول مرة أخرى" }
            _onlineBusy.value = false
        }
    }

    fun joinOnlineLobbyByCode(code: String) {
        joinLanLobby(code, "")
    }

    fun joinLanLobby(code: String, hostIp: String) {
        if (!isCloudSignedIn || repository == null) {
            viewModelScope.launch {
                _onlineBusy.value = true
                _onlineError.value = null
                lanLobby.joinHostLobby(
                    uid = currentUid,
                    name = profile.value.name.ifBlank { "لاعب" },
                    rawCode = code,
                    rawHostIp = hostIp,
                ).onFailure { err ->
                    _onlineError.value = err.message ?: "تعذر الانضمام للغرفة المحلية"
                }
                _onlineBusy.value = false
            }
            return
        }
        viewModelScope.launch {
            _onlineBusy.value = true
            _onlineError.value = null
            repository.joinLobbyByCode(code)
                .onSuccess { room -> watchLobby(room.id, room) }
                .onFailure { err ->
                    _onlineError.value = err.message ?: "تعذر الانضمام للغرفة"
                }
            _onlineBusy.value = false
        }
    }

    fun joinOnlineLobby(lobbyId: String, enteredCode: String) {
        val repo = repository ?: run {
            _onlineError.value = "استخدم حقل الرمز وعنوان IP للانضمام لغرفة Wi-Fi"
            return
        }
        if (!isCloudSignedIn) {
            _onlineError.value = "استخدم حقل الرمز وعنوان IP للانضمام لغرفة Wi-Fi"
            return
        }
        viewModelScope.launch {
            _onlineBusy.value = true
            _onlineError.value = null
            repo.joinLobby(lobbyId, enteredCode)
                .onSuccess { room -> watchLobby(room.id, room) }
                .onFailure { err ->
                    _onlineError.value = err.message ?: "تعذر الانضمام للغرفة"
                }
            _onlineBusy.value = false
        }
    }

    fun leaveOnlineLobby() {
        if (!isCloudSignedIn || repository == null) {
            lanLobby.leaveLobby()
            _activeLobby.value = null
            return
        }
        val roomId = _activeLobby.value?.id ?: return
        viewModelScope.launch {
            _onlineBusy.value = true
            repository.leaveLobby(roomId)
            activeLobbyJob?.cancel()
            activeLobbyJob = null
            _activeLobby.value = null
            _onlineBusy.value = false
        }
    }

    fun startOnlineLobbyMatch() {
        if (!isCloudSignedIn || repository == null) {
            viewModelScope.launch {
                _onlineBusy.value = true
                lanLobby.startHostMatch()
                    .onFailure { err -> _onlineError.value = err.message ?: "تعذر بدء المعركة" }
                _onlineBusy.value = false
            }
            return
        }
        val room = _activeLobby.value ?: return
        viewModelScope.launch {
            _onlineBusy.value = true
            repository.startLobbyMatch(room.id)
                .onFailure { _onlineError.value = "تعذر بدء المعركة" }
            _onlineBusy.value = false
        }
    }

    private fun launchFromLobbyRoom(room: LobbyRoom) {
        if (_screen.value != AppScreen.LOBBY) return
        val roomSubject = Subject.fromStorage(room.subject)
        val roomSemester = Semester.fromStorage(room.semester)
        startBattle(
            hero = profile.value.selectedHero,
            subject = roomSubject,
            semester = roomSemester,
            equipGolden = profile.value.unlockedGoldenSkin && profile.value.equipGoldenSkin,
            subjects = selectedSubjects.value.ifEmpty { setOf(roomSubject) },
            gameMode = GameMode.BATTLE_ROYALE,
        )
        activeLobbyJob?.cancel()
        _activeLobby.value = null
    }

    private fun watchLobby(lobbyId: String, initial: LobbyRoom) {
        val repo = repository ?: return
        activeLobbyJob?.cancel()
        _activeLobby.value = initial
        activeLobbyJob = viewModelScope.launch {
            repo.observeLobby(lobbyId)
                .catch { error ->
                    handleFirestoreError(error, OperationType.GET, "lobbies/$lobbyId")
                    _onlineError.value = "انقطع الاتصال بالغرفة"
                    _activeLobby.value = null
                }
                .collect { room ->
                    if (room == null) {
                        _activeLobby.value = null
                        return@collect
                    }
                    _activeLobby.value = room
                    if (room.status == "started") {
                        launchFromLobbyRoom(room)
                    }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        lanLobby.stop()
    }

    fun goToLobby() {
        engine.matchActive = false
        _screen.value = AppScreen.LOBBY
    }

    fun startBattle(
        hero: HeroClass,
        subject: Subject,
        semester: Semester,
        equipGolden: Boolean,
        difficulty: Difficulty = Difficulty.EASY,
        subjects: Set<Subject> = setOf(subject),
        gameMode: GameMode = GameMode.BATTLE_ROYALE,
        arenaMap: ArenaMap = ArenaMap.SYMMETRIC_TOWN,
    ) {
        val safeSubjects = subjects.ifEmpty { setOf(subject) }
        val primarySubject = safeSubjects.first()
        lastHero = hero
        lastSubject = primarySubject
        lastSubjects = safeSubjects
        lastSemester = semester
        lastEquipGolden = equipGolden
        lastDifficulty = difficulty
        lastGameMode = gameMode
        lastArenaMap = arenaMap
        if (prefsStore != null) {
            viewModelScope.launch {
                prefsStore.saveStudySelection(safeSubjects, semester)
            }
        }
        if (repository != null && isCloudSignedIn) {
            viewModelScope.launch {
                repository.saveLobbySelections(hero, primarySubject, semester, equipGolden)
            }
        } else if (localRepository != null) {
            viewModelScope.launch {
                localRepository.saveLobbySelections(hero, primarySubject, semester, equipGolden, safeSubjects)
            }
        } else {
            fallbackProfile.value = fallbackProfile.value.copy(
                selectedHero = hero,
                selectedSubject = primarySubject,
                selectedSubjects = safeSubjects,
                selectedSemester = semester,
                equipGoldenSkin = equipGolden,
            )
        }
        val playerName = profile.value.name.ifBlank { "البطل" }
        val econ = economy.value
        engine.startMatch(
            playerName = playerName,
            hero = hero,
            subject = primarySubject,
            semester = semester,
            equipGoldenSkin = equipGolden,
            difficulty = difficulty,
            equippedSkin = econ.equippedSkin,
            luckBoostActive = econ.luckBoostCharges > 0,
            xrayBonusSec = econ.xrayBonusSeconds,
            doubleFireBonusSec = econ.doubleFireBonusSeconds,
            settings = settings.value,
            currentOrbxBalance = econ.balance,
            subjects = safeSubjects,
            gameMode = gameMode,
            arenaMap = arenaMap,
        )
        _hudState.value = engine.buildHudSnapshot()
        _screen.value = AppScreen.PLAYING
    }

    fun rematch() {
        startBattle(
            hero = lastHero,
            subject = lastSubject,
            semester = lastSemester,
            equipGolden = lastEquipGolden || profile.value.unlockedGoldenSkin,
            difficulty = lastDifficulty,
            subjects = lastSubjects,
            gameMode = lastGameMode,
            arenaMap = lastArenaMap,
        )
    }

    fun stepFrame(deltaSeconds: Float) {
        if (_screen.value != AppScreen.PLAYING) return
        engine.update(deltaSeconds)
        _frameTick.value = engine.renderVersion
        _hudState.value = engine.buildHudSnapshot()
    }

    fun setMoveInput(x: Float, y: Float) {
        engine.moveInputX = x
        engine.moveInputY = y
    }

    fun setAimFireInput(x: Float, y: Float, firing: Boolean, manualAim: Boolean) {
        engine.aimInputX = x
        engine.aimInputY = y
        engine.isFiring = firing
        engine.manualAimActive = manualAim
    }

    fun openNearestChest() = engine.tryOpenNearestChest()
    fun useNearestUpgradeBench() = engine.tryUseNearestUpgradeBench()
    fun pickupNearbyHammer() = engine.tryPickupNearbyHammer()
    fun startMythicFusion() = engine.tryStartMythicFusion()
    fun cycleWeapon() = engine.cycleWeapon()
    fun selectWeaponSlot(index: Int) = engine.selectWeaponSlot(index)
    fun jump() = engine.triggerPlayerJump()
    fun dash() = engine.triggerPlayerDash()
    fun pickupCenterMinigun() = engine.tryPickupCenterMinigun()
    fun toggleCrouch() = engine.togglePlayerCrouch()
    fun toggleCameraMode() = engine.toggleCameraMode()
    fun applyLookDelta(deltaYawRadians: Float, deltaPitchRadians: Float = 0f) =
        engine.applyLookDelta(deltaYawRadians, deltaPitchRadians)
    fun setBackAccessory(accessory: BackAccessory) = engine.setBackAccessory(accessory)
    fun toggleFocusCharge() = engine.triggerFocusActivateOrChargeToggle()
    fun useSupportCard(type: SupportCardType) = engine.useSupportCard(type)
    fun submitQuizAnswer(index: Int) = engine.submitQuizAnswer(index)
    fun confirmWeaponSwap(slotIndex: Int) = engine.confirmWeaponSwap(slotIndex)
    fun cancelWeaponSwap() = engine.cancelWeaponSwap()
    fun acceptLootOffer() = engine.acceptLootOffer()
    fun declineLootOffer() = engine.declineLootOffer()

    // New controls: Reload, Warm-Up Lobby, Sibertron Plane, Parachute
    fun reloadWeapon() = engine.reloadPlayerWeapon()
    fun startWarmupQuiz() = engine.startWarmupQuiz()
    fun launchAircraftNow() = engine.launchAircraftNow()
    fun jumpFromAircraft() = engine.jumpFromAircraft()
    fun toggleParachute() = engine.toggleParachute()
    fun toggleSkydivingView() = engine.toggleSkydivingView()
    fun startTeamArenaQuiz() = engine.startTeamArenaQuiz()
    fun swingPickaxe() = engine.swingPickaxe()

    fun selectPickaxeStyle(style: PickaxeStyle) {
        engine.pickaxeStyle = style
        if (prefsStore != null) {
            viewModelScope.launch { prefsStore.savePickaxeStyle(style) }
        }
    }

    fun selectGliderStyle(style: GliderStyle) {
        engine.gliderStyle = style
        if (prefsStore != null) {
            viewModelScope.launch { prefsStore.saveGliderStyle(style) }
        }
    }

    fun selectContrailStyle(style: ContrailStyle) {
        engine.contrailStyle = style
        if (prefsStore != null) {
            viewModelScope.launch { prefsStore.saveContrailStyle(style) }
        }
    }

    // Settings & ORBX Shop actions
    fun updateSettings(newSettings: PlayerSettings) {
        engine.updateSettings(newSettings)
        if (prefsStore != null) {
            viewModelScope.launch { prefsStore.saveSettings(newSettings) }
        }
    }

    fun buyLuckBoost() {
        if (prefsStore != null) {
            viewModelScope.launch { prefsStore.buyLuckBoost(3) }
        }
    }

    fun buyOrEquipSkin(skin: KaosSkin) {
        if (prefsStore != null) {
            viewModelScope.launch {
                val ok = prefsStore.buyOrEquipSkin(skin)
                if (ok) engine.setEquippedSkin(skin)
            }
        } else {
            engine.setEquippedSkin(skin)
        }
    }

    fun upgradeXrayFocus() {
        if (prefsStore != null) {
            viewModelScope.launch { prefsStore.upgradeXrayFocus(5) }
        }
    }

    fun upgradeDoubleFireFocus() {
        if (prefsStore != null) {
            viewModelScope.launch { prefsStore.upgradeDoubleFireFocus(6) }
        }
    }
}
