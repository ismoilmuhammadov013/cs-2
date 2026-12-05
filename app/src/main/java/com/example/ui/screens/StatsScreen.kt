package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.PlayerStats
import com.example.ui.theme.AttackerAmber
import com.example.ui.theme.DefenderCyan
import com.example.ui.theme.TacticalBgDark
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCrimson
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TacticalTextSecondary
import java.util.Locale

@Composable
fun StatsScreen(
    stats: PlayerStats,
    onResetStats: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showConfirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalBgDark)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("stats_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ASKAR STATISTIKASI",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            OutlinedButton(
                onClick = { showConfirmReset = true },
                modifier = Modifier.height(48.dp).testTag("reset_stats_button"),
                border = BorderStroke(1.dp, TacticalCrimson.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TacticalCrimson)
            ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tozalash", style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Rank Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = TacticalSurface,
            border = BorderStroke(1.dp, AttackerAmber.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("HARBIY UNVON", style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary)
                    Text(stats.rankTitleUz, style = MaterialTheme.typography.headlineMedium, color = AttackerAmber)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("G'ALABA KO'RSATKICHI", style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary)
                    Text("${stats.winRatePercent}%", style = MaterialTheme.typography.headlineMedium, color = TacticalEmerald)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile("O'tkazilgan o'yinlar", "${stats.matchesPlayed}", DefenderCyan, Modifier.weight(1f))
                StatTile("G'alabalar", "${stats.matchesWon}", TacticalEmerald, Modifier.weight(1f))
                StatTile("Jami yo'qotishlar", "${stats.totalKills}", AttackerAmber, Modifier.weight(1f))
                StatTile("O'limlar", "${stats.totalDeaths}", TacticalCrimson, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile("K/D Nisbat", String.format(Locale.US, "%.2f", stats.kdRatio), AttackerAmber, Modifier.weight(1f))
                StatTile("Boshga zarba (HS)", "${stats.headshotPercent}%", DefenderCyan, Modifier.weight(1f))
                StatTile("O'rnatilgan C4", "${stats.bombsPlanted}", AttackerAmber, Modifier.weight(1f))
                StatTile("Zararsizlantirilgan C4", "${stats.bombsDefused}", TacticalEmerald, Modifier.weight(1f))
            }
        }
    }

    if (showConfirmReset) {
        AlertDialog(
            onDismissRequest = { showConfirmReset = false },
            containerColor = TacticalSurface,
            title = { Text("Statistikani tozalash?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Barcha saqlangan o'yin natijalari va unvoningiz nolga tushiriladi.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TacticalTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetStats()
                        showConfirmReset = false
                    }
                ) {
                    Text("Ha, tozalash", color = TacticalCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmReset = false }) {
                    Text("Bekor qilish", color = DefenderCyan)
                }
            }
        )
    }
}

@Composable
private fun StatTile(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(12.dp),
        color = TacticalSurface,
        border = BorderStroke(1.dp, TacticalBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary)
            Text(text = value, style = MaterialTheme.typography.headlineLarge, color = accent)
        }
    }
}
