package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GameSettings
import com.example.data.GraphicsQuality
import com.example.ui.theme.AttackerAmber
import com.example.ui.theme.DefenderCyan
import com.example.ui.theme.TacticalBgDark
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TacticalTextSecondary
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalBgDark)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SOZLAMALAR",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left: Graphics & Performance
            Surface(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                shape = RoundedCornerShape(14.dp),
                color = TacticalSurface,
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "GRAFIKA VA TEZLIK",
                        style = MaterialTheme.typography.labelLarge,
                        color = AttackerAmber
                    )
                    GraphicsQuality.entries.forEach { q ->
                        val selected = settings.graphicsQuality == q
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateSettings { it.copy(graphicsQuality = q) } }
                                .testTag("quality_${q.name}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) AttackerAmber.copy(alpha = 0.16f) else TacticalBgDark,
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) AttackerAmber else TacticalBorder
                            )
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                Text(
                                    text = q.labelUz,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) AttackerAmber else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = q.descriptionUz,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TacticalTextSecondary
                                )
                            }
                        }
                    }

                    SettingToggleRow(
                        title = "FPS ko'rsatkichi",
                        subtitle = "Ekranda soniyadagi kadrlarni ko'rsatish",
                        checked = settings.showFps,
                        testTag = "toggle_fps",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showFps = v) } }
                    )
                }
            }

            // Right: Controls & Audio
            Surface(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                shape = RoundedCornerShape(14.dp),
                color = TacticalSurface,
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "BOSHQARUV VA OVOZ",
                            style = MaterialTheme.typography.labelLarge,
                            color = DefenderCyan
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Nishon sezgirligi", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = String.format(Locale.US, "%.2fx", settings.touchSensitivity),
                                style = MaterialTheme.typography.labelLarge,
                                color = AttackerAmber
                            )
                        }
                        Slider(
                            value = settings.touchSensitivity,
                            onValueChange = { v -> onUpdateSettings { it.copy(touchSensitivity = v) } },
                            valueRange = 0.35f..2.2f,
                            colors = SliderDefaults.colors(
                                thumbColor = AttackerAmber,
                                activeTrackColor = AttackerAmber
                            )
                        )

                        SettingToggleRow(
                            title = "Avto-otish yordamchisi",
                            subtitle = "Nishon dushmanga tushganda avtomatik otish",
                            checked = settings.autoFireAssist,
                            testTag = "toggle_autofire",
                            onCheckedChange = { v -> onUpdateSettings { it.copy(autoFireAssist = v) } }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SettingToggleRow(
                            title = "O'yin ovozlari",
                            subtitle = "Qurol, qadam va bomba signallari",
                            checked = settings.soundEnabled,
                            testTag = "toggle_sound",
                            onCheckedChange = { v -> onUpdateSettings { it.copy(soundEnabled = v) } }
                        )
                        if (settings.soundEnabled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Ovoz balandligi", style = MaterialTheme.typography.bodyMedium, color = TacticalTextSecondary)
                                Text(
                                    text = "${(settings.soundVolume * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DefenderCyan
                                )
                            }
                            Slider(
                                value = settings.soundVolume,
                                onValueChange = { v -> onUpdateSettings { it.copy(soundVolume = v) } },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = DefenderCyan,
                                    activeTrackColor = DefenderCyan
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = TacticalBgDark,
                checkedTrackColor = AttackerAmber
            )
        )
    }
}
