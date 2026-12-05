package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MatchSetupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TutorialScreen
import com.example.ui.theme.QalqonStrikeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        setContent {
            QalqonStrikeTheme {
                QalqonStrikeApp()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
fun QalqonStrikeApp(viewModel: MainViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val selectedMap by viewModel.selectedMap.collectAsStateWithLifecycle()
    val selectedTeam by viewModel.selectedTeam.collectAsStateWithLifecycle()
    val hudState by viewModel.hudState.collectAsStateWithLifecycle()
    val isPaused by viewModel.isPaused.collectAsStateWithLifecycle()
    val isBuyMenuOpen by viewModel.isBuyMenuOpen.collectAsStateWithLifecycle()
    val isScoreboardOpen by viewModel.isScoreboardOpen.collectAsStateWithLifecycle()
    val activeEngine by viewModel.activeEngine.collectAsStateWithLifecycle()

    var returnToGameAfterSettings by remember { mutableStateOf(false) }

    when (currentScreen) {
        Screen.MainMenu -> {
            MainMenuScreen(
                selectedMap = selectedMap,
                selectedTeam = selectedTeam,
                settings = settings,
                stats = stats,
                onQuickPlay = { viewModel.startMatch() },
                onOpenSetup = { viewModel.navigateTo(Screen.MatchSetup) },
                onOpenSettings = {
                    returnToGameAfterSettings = false
                    viewModel.navigateTo(Screen.Settings)
                },
                onOpenTutorial = { viewModel.navigateTo(Screen.Tutorial) },
                onOpenStats = { viewModel.navigateTo(Screen.Stats) }
            )
        }

        Screen.MatchSetup -> {
            MatchSetupScreen(
                selectedMap = selectedMap,
                selectedTeam = selectedTeam,
                settings = settings,
                onSelectMap = viewModel::selectMap,
                onSelectTeam = viewModel::selectTeam,
                onSelectDifficulty = viewModel::setBotDifficulty,
                onSelectRounds = viewModel::setRoundsToWin,
                onStartMatch = { viewModel.startMatch() },
                onBack = { viewModel.navigateTo(Screen.MainMenu) }
            )
        }

        Screen.Settings -> {
            SettingsScreen(
                settings = settings,
                onUpdateSettings = viewModel::updateSettings,
                onBack = {
                    if (returnToGameAfterSettings && activeEngine != null) {
                        returnToGameAfterSettings = false
                        viewModel.navigateTo(Screen.Game)
                    } else {
                        viewModel.navigateTo(Screen.MainMenu)
                    }
                }
            )
        }

        Screen.Tutorial -> {
            TutorialScreen(onBack = { viewModel.navigateTo(Screen.MainMenu) })
        }

        Screen.Stats -> {
            StatsScreen(
                stats = stats,
                onResetStats = viewModel::resetPlayerStats,
                onBack = { viewModel.navigateTo(Screen.MainMenu) }
            )
        }

        Screen.Game -> {
            val engine = activeEngine
            if (engine != null) {
                GameScreen(
                    engine = engine,
                    hud = hudState,
                    settings = settings,
                    isPaused = isPaused,
                    isBuyMenuOpen = isBuyMenuOpen,
                    isScoreboardOpen = isScoreboardOpen,
                    onRefreshHud = viewModel::refreshHudFromRenderer,
                    onPauseToggle = viewModel::setPaused,
                    onOpenBuyMenu = viewModel::toggleBuyMenu,
                    onToggleScoreboard = viewModel::setScoreboardOpen,
                    onBuyWeapon = viewModel::buyWeapon,
                    onBuyArmor = viewModel::buyArmor,
                    onSkipFreeze = viewModel::skipBuyPhase,
                    onSwitchSlot = viewModel::switchSlot,
                    onReload = viewModel::reload,
                    onJump = viewModel::jump,
                    onToggleCrouch = viewModel::toggleCrouch,
                    onToggleScope = viewModel::toggleScope,
                    onCycleSpectator = viewModel::cycleSpectator,
                    onToggleFastForward = viewModel::toggleFastForward,
                    onRestartMatch = viewModel::restartMatch,
                    onOpenSettingsFromPause = {
                        returnToGameAfterSettings = true
                        viewModel.navigateTo(Screen.Settings)
                    },
                    onExitToMenu = viewModel::exitMatchToMenu
                )
            }
        }
    }
}
