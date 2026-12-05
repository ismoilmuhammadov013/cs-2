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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BotDifficulty
import com.example.data.GameSettings
import com.example.data.MapId
import com.example.data.Team
import com.example.ui.theme.AttackerAmber
import com.example.ui.theme.DefenderCyan
import com.example.ui.theme.TacticalBgDark
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TacticalSurfaceVariant
import com.example.ui.theme.TacticalTextSecondary

@Composable
fun MatchSetupScreen(
    selectedMap: MapId,
    selectedTeam: Team,
    settings: GameSettings,
    onSelectMap: (MapId) -> Unit,
    onSelectTeam: (Team) -> Unit,
    onSelectDifficulty: (BotDifficulty) -> Unit,
    onSelectRounds: (Int) -> Unit,
    onStartMatch: () -> Unit,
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
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("setup_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "JANGNI SOZLASH (5v5)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Button(
                onClick = onStartMatch,
                modifier = Modifier.height(48.dp).testTag("launch_battle_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AttackerAmber,
                    contentColor = TacticalBgDark
                )
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("MAYDONGA TUSHISH", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left: Maps
            Column(
                modifier = Modifier.weight(1.1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "XARITANI TANLANG",
                    style = MaterialTheme.typography.labelLarge,
                    color = AttackerAmber
                )
                MapId.entries.forEach { map ->
                    val isSelected = map == selectedMap
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clickable { onSelectMap(map) }
                            .testTag("map_card_${map.name}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) TacticalSurfaceVariant else TacticalSurface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) AttackerAmber else TacticalBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = map.titleUz,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (isSelected) AttackerAmber else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = map.subtitleUz,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TacticalTextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = map.descriptionUz,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TacticalTextSecondary,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // Right: Team, Difficulty, Rounds
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "JAMOANI TANLANG",
                    style = MaterialTheme.typography.labelLarge,
                    color = DefenderCyan
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TeamChoiceCard(
                        title = Team.ATTACKERS.labelUz,
                        subtitle = "C4 bombani A/B ga o'rnating",
                        accent = AttackerAmber,
                        selected = selectedTeam == Team.ATTACKERS,
                        modifier = Modifier.weight(1f).testTag("team_attackers"),
                        onClick = { onSelectTeam(Team.ATTACKERS) }
                    )
                    TeamChoiceCard(
                        title = Team.DEFENDERS.labelUz,
                        subtitle = "Nuqtalarni himoya qiling",
                        accent = DefenderCyan,
                        selected = selectedTeam == Team.DEFENDERS,
                        modifier = Modifier.weight(1f).testTag("team_defenders"),
                        onClick = { onSelectTeam(Team.DEFENDERS) }
                    )
                }

                Text(
                    text = "BOTLAR DARAJASI",
                    style = MaterialTheme.typography.labelLarge,
                    color = TacticalTextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BotDifficulty.entries.forEach { diff ->
                        SelectableChip(
                            label = diff.labelUz,
                            selected = settings.botDifficulty == diff,
                            modifier = Modifier.weight(1f).testTag("diff_${diff.name}"),
                            onClick = { onSelectDifficulty(diff) }
                        )
                    }
                }

                Text(
                    text = "G'ALABA UCHUN RAUNDLAR",
                    style = MaterialTheme.typography.labelLarge,
                    color = TacticalTextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 7, 9).forEach { count ->
                        SelectableChip(
                            label = "$count raund",
                            selected = settings.roundsToWin == count,
                            modifier = Modifier.weight(1f).testTag("rounds_$count"),
                            onClick = { onSelectRounds(count) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamChoiceCard(
    title: String,
    subtitle: String,
    accent: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(82.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else TacticalSurface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else TacticalBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TacticalTextSecondary
            )
        }
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(48.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AttackerAmber.copy(alpha = 0.18f) else TacticalSurface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) AttackerAmber else TacticalBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) AttackerAmber else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
