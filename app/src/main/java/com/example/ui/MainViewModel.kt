package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BotDifficulty
import com.example.data.GameSettings
import com.example.data.MapId
import com.example.data.PlayerStats
import com.example.data.SettingsRepository
import com.example.data.Team
import com.example.data.WeaponId
import com.example.data.WeaponSlot
import com.example.game.audio.SoundEngine
import com.example.game.simulation.HudState
import com.example.game.simulation.MatchEngine
import com.example.game.simulation.RoundPhase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class Screen {
    data object MainMenu : Screen()
    data object MatchSetup : Screen()
    data object Settings : Screen()
    data object Tutorial : Screen()
    data object Stats : Screen()
    data object Game : Screen()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SettingsRepository(application)
    val soundEngine = SoundEngine(application).apply { init() }

    val settings: StateFlow<GameSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, GameSettings())

    val stats: StateFlow<PlayerStats> = repository.statsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerStats())

    private val _currentScreen = MutableStateFlow<Screen>(Screen.MainMenu)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _selectedMap = MutableStateFlow(MapId.DESERT_FORTRESS)
    val selectedMap: StateFlow<MapId> = _selectedMap.asStateFlow()

    private val _selectedTeam = MutableStateFlow(Team.ATTACKERS)
    val selectedTeam: StateFlow<Team> = _selectedTeam.asStateFlow()

    private val _hudState = MutableStateFlow(HudState())
    val hudState: StateFlow<HudState> = _hudState.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _isBuyMenuOpen = MutableStateFlow(false)
    val isBuyMenuOpen: StateFlow<Boolean> = _isBuyMenuOpen.asStateFlow()

    private val _isScoreboardOpen = MutableStateFlow(false)
    val isScoreboardOpen: StateFlow<Boolean> = _isScoreboardOpen.asStateFlow()

    private val _activeEngine = MutableStateFlow<MatchEngine?>(null)
    val activeEngine: StateFlow<MatchEngine?> = _activeEngine.asStateFlow()

    init {
        viewModelScope.launch {
            settings.collect { s ->
                soundEngine.updateSettings(s.soundEnabled, s.soundVolume)
                _activeEngine.value?.settings = s
            }
        }
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun selectMap(mapId: MapId) {
        _selectedMap.value = mapId
    }

    fun selectTeam(team: Team) {
        _selectedTeam.value = team
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val updated = transform(settings.value)
        viewModelScope.launch {
            repository.updateSettings(updated)
        }
    }

    fun setBotDifficulty(difficulty: BotDifficulty) {
        updateSettings { it.copy(botDifficulty = difficulty) }
    }

    fun setRoundsToWin(rounds: Int) {
        updateSettings { it.copy(roundsToWin = rounds) }
    }

    fun startMatch(mapId: MapId = _selectedMap.value, team: Team = _selectedTeam.value) {
        _selectedMap.value = mapId
        _selectedTeam.value = team
        val eng = MatchEngine(
            mapId = mapId,
            playerTeam = team,
            settings = settings.value,
            soundPlayer = soundEngine
        )
        _activeEngine.value = eng
        _isPaused.value = false
        _isBuyMenuOpen.value = false
        _isScoreboardOpen.value = false
        _hudState.value = eng.buildHudState()
        _currentScreen.value = Screen.Game
    }

    fun restartMatch() {
        startMatch(_selectedMap.value, _selectedTeam.value)
    }

    fun exitMatchToMenu() {
        _isPaused.value = false
        _isBuyMenuOpen.value = false
        _isScoreboardOpen.value = false
        _activeEngine.value = null
        _currentScreen.value = Screen.MainMenu
    }

    fun setPaused(paused: Boolean) {
        _isPaused.value = paused
        if (paused) {
            _activeEngine.value?.isFiringHeld = false
            _activeEngine.value?.isPlantDefuseHeld = false
            _activeEngine.value?.moveInputX = 0f
            _activeEngine.value?.moveInputY = 0f
        }
    }

    fun toggleBuyMenu() {
        val next = !_isBuyMenuOpen.value
        _isBuyMenuOpen.value = next
        if (next) {
            _activeEngine.value?.isFiringHeld = false
        }
    }

    fun setScoreboardOpen(open: Boolean) {
        _isScoreboardOpen.value = open
    }

    fun refreshHudFromRenderer() {
        val eng = _activeEngine.value ?: return
        val hud = eng.buildHudState()
        _hudState.value = hud
        if (hud.phase == RoundPhase.MATCH_END && !eng.matchResultRecorded) {
            eng.matchResultRecorded = true
            viewModelScope.launch {
                repository.recordMatchResult(
                    won = hud.winnerTeam == hud.playerTeam,
                    kills = hud.playerKills,
                    deaths = hud.playerDeaths,
                    headshots = hud.playerHeadshots,
                    planted = hud.playerPlants,
                    defused = hud.playerDefuses
                )
            }
        }
    }

    fun buyWeapon(weapon: WeaponId) {
        _activeEngine.value?.buyWeapon(weapon)
        _activeEngine.value?.let { _hudState.value = it.buildHudState() }
    }

    fun buyArmor(withHelmet: Boolean) {
        _activeEngine.value?.buyArmor(withHelmet)
        _activeEngine.value?.let { _hudState.value = it.buildHudState() }
    }

    fun switchSlot(slot: WeaponSlot) {
        _activeEngine.value?.switchSlot(slot)
    }

    fun toggleCrouch() {
        _activeEngine.value?.toggleCrouch()
    }

    fun jump() {
        _activeEngine.value?.jump()
    }

    fun reload() {
        _activeEngine.value?.triggerReload()
    }

    fun toggleScope() {
        _activeEngine.value?.toggleScope()
    }

    fun cycleSpectator() {
        _activeEngine.value?.cycleSpectator()
    }

    fun toggleFastForward() {
        _activeEngine.value?.let { it.fastForwardSpectate = !it.fastForwardSpectate }
    }

    fun skipBuyPhase() {
        _activeEngine.value?.skipFreezePhase()
        _isBuyMenuOpen.value = false
    }

    fun resetPlayerStats() {
        viewModelScope.launch {
            repository.resetStats()
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
