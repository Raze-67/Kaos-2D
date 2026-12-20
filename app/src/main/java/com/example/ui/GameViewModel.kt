package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudUiState
import com.example.data.LeaderboardEntry
import com.example.data.LobbyRoom
import com.example.data.OnlineRepository
import com.example.data.OperationType
import com.example.data.PlayerRepository
import com.example.data.handleFirestoreError
import com.example.engine.GameEngine
import com.example.model.AppScreen
import com.example.model.BackAccessory
import com.example.model.Difficulty
import com.example.model.GameHudState
import com.example.model.HeroClass
import com.example.model.MatchResult
import com.example.model.PlayerProfile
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
) : ViewModel() {
    val engine = GameEngine()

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
            flowOf(CloudUiState.Error("سجّل دخولك بحساب Google للانضمام للغرف الأونلاين"))
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    CloudUiState.Error("سجّل دخولك بحساب Google للانضمام للغرف الأونلاين"),
                )
        }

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
    private var lastSemester = Semester.FIRST
    private var lastEquipGolden = false
    private var lastDifficulty = Difficulty.EASY

    init {
        if (repository != null && isCloudSignedIn) {
            viewModelScope.launch {
                repository.ensureProfileInitialized(currentUid)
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
    }

    fun createOnlineLobby(subject: Subject, semester: Semester) {
        val repo = repository ?: run {
            _onlineError.value = "سجّل دخولك بحساب Google لإنشاء غرفة"
            return
        }
        if (!isCloudSignedIn) {
            _onlineError.value = "سجّل دخولك بحساب Google لإنشاء غرفة"
            return
        }
        viewModelScope.launch {
            _onlineBusy.value = true
            _onlineError.value = null
            repo.createLobby(subject, semester)
                .onSuccess { room -> watchLobby(room.id, room) }
                .onFailure { _onlineError.value = "تعذر إنشاء الغرفة، حاول مرة أخرى" }
            _onlineBusy.value = false
        }
    }

    fun joinOnlineLobbyByCode(code: String) {
        val repo = repository ?: run {
            _onlineError.value = "سجّل دخولك بحساب Google للانضمام"
            return
        }
        if (!isCloudSignedIn) {
            _onlineError.value = "سجّل دخولك بحساب Google للانضمام"
            return
        }
        viewModelScope.launch {
            _onlineBusy.value = true
            _onlineError.value = null
            repo.joinLobbyByCode(code)
                .onSuccess { room -> watchLobby(room.id, room) }
                .onFailure { err ->
                    _onlineError.value = err.message ?: "تعذر الانضمام للغرفة"
                }
            _onlineBusy.value = false
        }
    }

    fun joinOnlineLobby(lobbyId: String) {
        val repo = repository ?: run {
            _onlineError.value = "سجّل دخولك بحساب Google للانضمام"
            return
        }
        if (!isCloudSignedIn) {
            _onlineError.value = "سجّل دخولك بحساب Google للانضمام"
            return
        }
        viewModelScope.launch {
            _onlineBusy.value = true
            _onlineError.value = null
            repo.joinLobby(lobbyId)
                .onSuccess { room -> watchLobby(room.id, room) }
                .onFailure { err ->
                    _onlineError.value = err.message ?: "تعذر الانضمام للغرفة"
                }
            _onlineBusy.value = false
        }
    }

    fun leaveOnlineLobby() {
        val repo = repository ?: return
        val roomId = _activeLobby.value?.id ?: return
        viewModelScope.launch {
            _onlineBusy.value = true
            repo.leaveLobby(roomId)
            activeLobbyJob?.cancel()
            activeLobbyJob = null
            _activeLobby.value = null
            _onlineBusy.value = false
        }
    }

    fun startOnlineLobbyMatch() {
        val repo = repository ?: return
        val room = _activeLobby.value ?: return
        viewModelScope.launch {
            _onlineBusy.value = true
            repo.startLobbyMatch(room.id)
                .onFailure { _onlineError.value = "تعذر بدء المعركة" }
            _onlineBusy.value = false
        }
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
                    if (room.status == "started" && _screen.value == AppScreen.LOBBY) {
                        val roomSubject = Subject.entries.firstOrNull { it.name == room.subject }
                            ?: profile.value.selectedSubject
                        val roomSemester = Semester.entries.firstOrNull { it.name == room.semester }
                            ?: profile.value.selectedSemester
                        startBattle(
                            hero = profile.value.selectedHero,
                            subject = roomSubject,
                            semester = roomSemester,
                            equipGolden = profile.value.unlockedGoldenSkin && profile.value.equipGoldenSkin,
                        )
                        activeLobbyJob?.cancel()
                        _activeLobby.value = null
                    }
                }
        }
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
    ) {
        lastHero = hero
        lastSubject = subject
        lastSemester = semester
        lastEquipGolden = equipGolden
        lastDifficulty = difficulty
        if (repository != null && isCloudSignedIn) {
            viewModelScope.launch {
                repository.saveLobbySelections(hero, subject, semester, equipGolden)
            }
        } else if (localRepository != null) {
            viewModelScope.launch {
                localRepository.saveLobbySelections(hero, subject, semester, equipGolden)
            }
        } else {
            fallbackProfile.value = fallbackProfile.value.copy(
                selectedHero = hero,
                selectedSubject = subject,
                selectedSemester = semester,
                equipGoldenSkin = equipGolden,
            )
        }
        val playerName = profile.value.name.ifBlank { "البطل" }
        engine.startMatch(
            playerName = playerName,
            hero = hero,
            subject = subject,
            semester = semester,
            equipGoldenSkin = equipGolden,
            difficulty = difficulty,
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
    fun applyLookDelta(deltaRadians: Float) = engine.applyLookDelta(deltaRadians)
    fun setBackAccessory(accessory: BackAccessory) = engine.setBackAccessory(accessory)
    fun toggleFocusCharge() = engine.triggerFocusActivateOrChargeToggle()
    fun useSupportCard(type: SupportCardType) = engine.useSupportCard(type)
    fun submitQuizAnswer(index: Int) = engine.submitQuizAnswer(index)
    fun confirmWeaponSwap(slotIndex: Int) = engine.confirmWeaponSwap(slotIndex)
    fun cancelWeaponSwap() = engine.cancelWeaponSwap()
    fun acceptLootOffer() = engine.acceptLootOffer()
    fun declineLootOffer() = engine.declineLootOffer()
}
