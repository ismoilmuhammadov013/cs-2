package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.qalqonDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "qalqon_strike_prefs"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val TOUCH_SENSITIVITY = floatPreferencesKey("touch_sensitivity")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val SHOW_FPS = booleanPreferencesKey("show_fps")
        val AUTO_FIRE_ASSIST = booleanPreferencesKey("auto_fire_assist")
        val BOT_DIFFICULTY = stringPreferencesKey("bot_difficulty")
        val ROUNDS_TO_WIN = intPreferencesKey("rounds_to_win")

        val MATCHES_PLAYED = intPreferencesKey("matches_played")
        val MATCHES_WON = intPreferencesKey("matches_won")
        val TOTAL_KILLS = intPreferencesKey("total_kills")
        val TOTAL_DEATHS = intPreferencesKey("total_deaths")
        val TOTAL_HEADSHOTS = intPreferencesKey("total_headshots")
        val BOMBS_PLANTED = intPreferencesKey("bombs_planted")
        val BOMBS_DEFUSED = intPreferencesKey("bombs_defused")
    }

    val settingsFlow: Flow<GameSettings> = context.qalqonDataStore.data.map { prefs ->
        val quality = prefs[Keys.GRAPHICS_QUALITY]?.let { name ->
            GraphicsQuality.entries.firstOrNull { it.name == name }
        } ?: GraphicsQuality.MEDIUM
        val difficulty = prefs[Keys.BOT_DIFFICULTY]?.let { name ->
            BotDifficulty.entries.firstOrNull { it.name == name }
        } ?: BotDifficulty.NORMAL

        GameSettings(
            graphicsQuality = quality,
            touchSensitivity = prefs[Keys.TOUCH_SENSITIVITY] ?: 1.0f,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.85f,
            showFps = prefs[Keys.SHOW_FPS] ?: true,
            autoFireAssist = prefs[Keys.AUTO_FIRE_ASSIST] ?: false,
            botDifficulty = difficulty,
            roundsToWin = prefs[Keys.ROUNDS_TO_WIN] ?: 7
        )
    }

    val statsFlow: Flow<PlayerStats> = context.qalqonDataStore.data.map { prefs ->
        PlayerStats(
            matchesPlayed = prefs[Keys.MATCHES_PLAYED] ?: 0,
            matchesWon = prefs[Keys.MATCHES_WON] ?: 0,
            totalKills = prefs[Keys.TOTAL_KILLS] ?: 0,
            totalDeaths = prefs[Keys.TOTAL_DEATHS] ?: 0,
            totalHeadshots = prefs[Keys.TOTAL_HEADSHOTS] ?: 0,
            bombsPlanted = prefs[Keys.BOMBS_PLANTED] ?: 0,
            bombsDefused = prefs[Keys.BOMBS_DEFUSED] ?: 0
        )
    }

    suspend fun updateSettings(settings: GameSettings) {
        context.qalqonDataStore.edit { prefs ->
            prefs[Keys.GRAPHICS_QUALITY] = settings.graphicsQuality.name
            prefs[Keys.TOUCH_SENSITIVITY] = settings.touchSensitivity.coerceIn(0.3f, 2.5f)
            prefs[Keys.SOUND_ENABLED] = settings.soundEnabled
            prefs[Keys.SOUND_VOLUME] = settings.soundVolume.coerceIn(0f, 1f)
            prefs[Keys.SHOW_FPS] = settings.showFps
            prefs[Keys.AUTO_FIRE_ASSIST] = settings.autoFireAssist
            prefs[Keys.BOT_DIFFICULTY] = settings.botDifficulty.name
            prefs[Keys.ROUNDS_TO_WIN] = settings.roundsToWin.coerceIn(3, 13)
        }
    }

    suspend fun recordMatchResult(
        won: Boolean,
        kills: Int,
        deaths: Int,
        headshots: Int,
        planted: Int,
        defused: Int
    ) {
        context.qalqonDataStore.edit { prefs ->
            prefs[Keys.MATCHES_PLAYED] = (prefs[Keys.MATCHES_PLAYED] ?: 0) + 1
            if (won) {
                prefs[Keys.MATCHES_WON] = (prefs[Keys.MATCHES_WON] ?: 0) + 1
            }
            prefs[Keys.TOTAL_KILLS] = (prefs[Keys.TOTAL_KILLS] ?: 0) + kills
            prefs[Keys.TOTAL_DEATHS] = (prefs[Keys.TOTAL_DEATHS] ?: 0) + deaths
            prefs[Keys.TOTAL_HEADSHOTS] = (prefs[Keys.TOTAL_HEADSHOTS] ?: 0) + headshots
            prefs[Keys.BOMBS_PLANTED] = (prefs[Keys.BOMBS_PLANTED] ?: 0) + planted
            prefs[Keys.BOMBS_DEFUSED] = (prefs[Keys.BOMBS_DEFUSED] ?: 0) + defused
        }
    }

    suspend fun resetStats() {
        context.qalqonDataStore.edit { prefs ->
            prefs[Keys.MATCHES_PLAYED] = 0
            prefs[Keys.MATCHES_WON] = 0
            prefs[Keys.TOTAL_KILLS] = 0
            prefs[Keys.TOTAL_DEATHS] = 0
            prefs[Keys.TOTAL_HEADSHOTS] = 0
            prefs[Keys.BOMBS_PLANTED] = 0
            prefs[Keys.BOMBS_DEFUSED] = 0
        }
    }
}
