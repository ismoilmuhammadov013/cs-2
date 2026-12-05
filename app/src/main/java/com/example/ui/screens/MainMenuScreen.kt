package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameSettings
import com.example.data.MapId
import com.example.data.PlayerStats
import com.example.data.Team
import com.example.ui.theme.AttackerAmber
import com.example.ui.theme.DefenderCyan
import com.example.ui.theme.TacticalBgDark
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TacticalTextSecondary
import java.util.Locale

@Composable
fun MainMenuScreen(
    selectedMap: MapId,
    selectedTeam: Team,
    settings: GameSettings,
    stats: PlayerStats,
    onQuickPlay: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenStats: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(TacticalBgDark)) {
        Image(
            painter = painterResource(id = R.drawable.img_menu_backdrop_1796450258186),
            contentDescription = "Qalqon Strike fon rasmi",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Tactical gradient overlay for crisp legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xF00A0F1A),
                            Color(0xD80A0F1A),
                            Color(0x700A0F1A)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Tactical Navigation Column
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = AttackerAmber,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "QALQON STRIKE",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = "5v5 TAKTIK OTISHMA • BOMBA ZARARSIZLANTIRISH",
                        style = MaterialTheme.typography.labelLarge,
                        color = AttackerAmber
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(0.88f)
                ) {
                    Button(
                        onClick = onQuickPlay,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quick_play_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AttackerAmber,
                            contentColor = TacticalBgDark
                        )
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TEZKOR 5v5 O'YIN",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenSetup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("match_setup_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.5.dp, DefenderCyan),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0x88111827),
                            contentColor = MaterialTheme.colorScheme.onBackground
                        )
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = DefenderCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "XARITA VA JAMOA TANLASH",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryMenuButton(
                            label = "SOZLAMALAR",
                            icon = Icons.Filled.Settings,
                            modifier = Modifier.weight(1f).testTag("settings_button"),
                            onClick = onOpenSettings
                        )
                        SecondaryMenuButton(
                            label = "QO'LLANMA",
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            modifier = Modifier.weight(1f).testTag("tutorial_button"),
                            onClick = onOpenTutorial
                        )
                        SecondaryMenuButton(
                            label = "STATISTIKA",
                            icon = Icons.Filled.BarChart,
                            modifier = Modifier.weight(1f).testTag("stats_button"),
                            onClick = onOpenStats
                        )
                    }
                }

                Text(
                    text = "Oflayn 3D FPS • ${settings.graphicsQuality.labelUz} grafika • ${settings.botDifficulty.labelUz} botlar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TacticalTextSecondary
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            // Right Tactical Briefing Card
            Surface(
                modifier = Modifier
                    .weight(0.85f)
                    .fillMaxHeight(0.86f),
                shape = RoundedCornerShape(14.dp),
                color = TacticalSurface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "JORIY MISSYA",
                            style = MaterialTheme.typography.labelLarge,
                            color = DefenderCyan
                        )
                        Text(
                            text = selectedMap.titleUz,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = selectedMap.descriptionUz,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TacticalTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            InfoPill(
                                label = selectedTeam.labelUz,
                                color = if (selectedTeam == Team.ATTACKERS) AttackerAmber else DefenderCyan
                            )
                            InfoPill(
                                label = "${settings.roundsToWin} raundgacha",
                                color = TacticalTextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(TacticalBorder)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ASKAR PROFILI",
                                style = MaterialTheme.typography.labelLarge,
                                color = AttackerAmber
                            )
                            Text(
                                text = stats.rankTitleUz,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniStat("O'yinlar", "${stats.matchesPlayed}")
                            MiniStat("G'alaba", "${stats.winRatePercent}%")
                            MiniStat("K/D", String.format(Locale.US, "%.2f", stats.kdRatio))
                            MiniStat("O'ldirish", "${stats.totalKills}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SecondaryMenuButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, TacticalBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color(0x99111827),
            contentColor = MaterialTheme.colorScheme.onBackground
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = AttackerAmber)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

@Composable
private fun InfoPill(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun MiniStat(title: String, value: String) {
    Column {
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary)
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}
