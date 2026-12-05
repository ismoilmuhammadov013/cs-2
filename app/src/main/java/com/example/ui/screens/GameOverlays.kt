package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Team
import com.example.data.WeaponId
import com.example.game.map.GameMapData
import com.example.game.math.Math3D
import com.example.game.simulation.CombatantSnapshot
import com.example.game.simulation.HudState
import com.example.game.simulation.RadarBlip
import com.example.ui.theme.AttackerAmber
import com.example.ui.theme.DefenderCyan
import com.example.ui.theme.TacticalBgDark
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCrimson
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TacticalSurfaceVariant
import com.example.ui.theme.TacticalTextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TacticalRadar(
    map: GameMapData,
    blips: List<RadarBlip>,
    bombWorldPos: com.example.game.math.Vec3?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(116.dp),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xB80A0F1A),
        border = BorderStroke(1.2.dp, TacticalBorder)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = size.width
            val h = size.height
            val scaleX = w / (map.halfWidth * 2f)
            val scaleZ = h / (map.halfLength * 2f)

            fun toRadar(wx: Float, wz: Float): Offset {
                val px = (wx + map.halfWidth) * scaleX
                val py = (wz + map.halfLength) * scaleZ
                return Offset(px, py)
            }

            // Draw walls/boxes
            for (box in map.boxes) {
                if (!box.solid) continue
                val tl = toRadar(box.aabb.minX, box.aabb.minZ)
                val br = toRadar(box.aabb.maxX, box.aabb.maxZ)
                drawRect(
                    color = Color(0xFF475569),
                    topLeft = tl,
                    size = Size((br.x - tl.x).coerceAtLeast(1.5f), (br.y - tl.y).coerceAtLeast(1.5f))
                )
            }

            // Draw Bomb Sites A and B
            for (site in map.bombSites) {
                val c = toRadar(site.center.x, site.center.z)
                val siteColor = if (site.label == "A") AttackerAmber else TacticalCrimson
                drawCircle(
                    color = siteColor.copy(alpha = 0.25f),
                    radius = site.radius * scaleX,
                    center = c
                )
                drawCircle(
                    color = siteColor,
                    radius = site.radius * scaleX,
                    center = c,
                    style = Stroke(width = 1.5f)
                )
            }

            // Bomb marker
            if (bombWorldPos != null) {
                val bp = toRadar(bombWorldPos.x, bombWorldPos.z)
                drawCircle(color = TacticalCrimson, radius = 4.5f, center = bp)
            }

            // Combatant blips
            for (b in blips) {
                val p = toRadar(b.x, b.z)
                val color = when {
                    b.isPlayer -> Color.White
                    b.team == Team.ATTACKERS -> AttackerAmber
                    else -> DefenderCyan
                }
                if (b.isPlayer) {
                    val rad = b.yawDeg * Math3D.DEG_TO_RAD
                    val fx = sin(rad)
                    val fz = -cos(rad)
                    val path = Path().apply {
                        moveTo(p.x + fx * 7f, p.y + fz * 7f)
                        lineTo(p.x - fz * 4f - fx * 3f, p.y + fx * 4f - fz * 3f)
                        lineTo(p.x + fz * 4f - fx * 3f, p.y - fx * 4f - fz * 3f)
                        close()
                    }
                    drawPath(path, color = TacticalEmerald)
                } else {
                    drawCircle(color = color, radius = 3.5f, center = p)
                }
            }
        }
    }
}

@Composable
fun BuyMenuOverlay(
    hud: HudState,
    onBuyWeapon: (WeaponId) -> Unit,
    onBuyArmor: (Boolean) -> Unit,
    onSkipFreeze: () -> Unit,
    onClose: () -> Unit
) {
    val weaponsForSale = listOf(
        WeaponId.PISTOL_BURGUT,
        WeaponId.SHOTGUN_KOBRA,
        WeaponId.RIFLE_AK74,
        WeaponId.RIFLE_M4,
        WeaponId.SNIPER_MERGAN
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8050811))
            .clickable(enabled = true) {},
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.86f).fillMaxHeight(0.88f),
            shape = RoundedCornerShape(16.dp),
            color = TacticalSurface,
            border = BorderStroke(1.5.dp, AttackerAmber.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("QUROL DO'KONI", style = MaterialTheme.typography.headlineMedium, color = AttackerAmber)
                        Text(
                            text = if (hud.canBuy) "Sotib olish mumkin" else "Xarid vaqti tugagan",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hud.canBuy) TacticalEmerald else TacticalCrimson
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Mablag': $${hud.money}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TacticalEmerald
                        )
                        if (hud.phase == com.example.game.simulation.RoundPhase.BUY_FREEZE) {
                            OutlinedButton(onClick = onSkipFreeze, border = BorderStroke(1.dp, DefenderCyan)) {
                                Text("Jangni boshlash", color = DefenderCyan)
                            }
                        }
                        IconButton(onClick = onClose, modifier = Modifier.testTag("close_buy_menu")) {
                            Icon(Icons.Filled.Close, contentDescription = "Yopish")
                        }
                    }
                }

                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Weapons grid
                    Column(
                        modifier = Modifier.weight(1.4f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("QUROLLAR", style = MaterialTheme.typography.labelLarge, color = DefenderCyan)
                        weaponsForSale.forEach { w ->
                            val owned = hud.primaryWeapon == w || hud.secondaryWeapon == w
                            val affordable = hud.money >= w.price && hud.canBuy && !owned
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clickable(enabled = affordable) { onBuyWeapon(w) }
                                    .testTag("buy_${w.name}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (owned) TacticalEmerald.copy(alpha = 0.14f) else TacticalSurfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        owned -> TacticalEmerald
                                        affordable -> AttackerAmber.copy(alpha = 0.7f)
                                        else -> TacticalBorder
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = w.displayNameUz,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${w.categoryUz} • Zarar: ${w.damage} • O'q: ${w.magSize}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TacticalTextSecondary
                                        )
                                    }
                                    Text(
                                        text = if (owned) "OLINGAN" else "$${w.price}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = when {
                                            owned -> TacticalEmerald
                                            affordable -> AttackerAmber
                                            else -> TacticalCrimson
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Armor column
                    Column(
                        modifier = Modifier.weight(0.8f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("HIMOYA (ZIRH)", style = MaterialTheme.typography.labelLarge, color = DefenderCyan)
                        ArmorBuyCard(
                            title = "Kevlar Jilet",
                            subtitle = "100 Zirh • Tana zarbasini kamaytiradi",
                            price = 650,
                            owned = hud.armor >= 100,
                            canBuy = hud.canBuy && hud.money >= 650 && hud.armor < 100,
                            onClick = { onBuyArmor(false) },
                            modifier = Modifier.weight(1f)
                        )
                        ArmorBuyCard(
                            title = "Kevlar + Shlem",
                            subtitle = "100 Zirh + Bosh himoyasi",
                            price = 1000,
                            owned = false,
                            canBuy = hud.canBuy && hud.money >= 1000,
                            onClick = { onBuyArmor(true) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArmorBuyCard(
    title: String,
    subtitle: String,
    price: Int,
    owned: Boolean,
    canBuy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth().clickable(enabled = canBuy, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (owned) TacticalEmerald.copy(alpha = 0.14f) else TacticalSurfaceVariant,
        border = BorderStroke(1.dp, if (canBuy) DefenderCyan else TacticalBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = DefenderCyan, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary)
            }
            Text(
                text = if (owned) "MAVJUD" else "$$price",
                style = MaterialTheme.typography.headlineMedium,
                color = if (owned) TacticalEmerald else if (canBuy) AttackerAmber else TacticalCrimson
            )
        }
    }
}

@Composable
fun ScoreboardOverlay(
    hud: HudState,
    onClose: () -> Unit
) {
    val attackers = hud.combatants.filter { it.team == Team.ATTACKERS }.sortedByDescending { it.kills }
    val defenders = hud.combatants.filter { it.team == Team.DEFENDERS }.sortedByDescending { it.kills }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBD050811))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.84f).fillMaxHeight(0.82f),
            shape = RoundedCornerShape(14.dp),
            color = TacticalSurface,
            border = BorderStroke(1.dp, TacticalBorder)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${hud.mapId.titleUz} • ${hud.roundNumber}-raund",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${hud.attackerScore} : ${hud.defenderScore}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AttackerAmber
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TeamScoreTable(Team.ATTACKERS.labelUz, AttackerAmber, attackers, Modifier.weight(1f))
                    TeamScoreTable(Team.DEFENDERS.labelUz, DefenderCyan, defenders, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TeamScoreTable(
    title: String,
    accent: Color,
    players: List<CombatantSnapshot>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = accent)
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            Text("Askar", style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary, modifier = Modifier.weight(1.8f))
            Text("K", style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary, modifier = Modifier.weight(0.5f))
            Text("D", style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary, modifier = Modifier.weight(0.5f))
            Text("$", style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary, modifier = Modifier.weight(0.8f))
        }
        players.forEach { p ->
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(8.dp),
                color = if (p.isPlayer) accent.copy(alpha = 0.16f) else TacticalSurfaceVariant
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = (if (p.alive) "● " else "✕ ") + p.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (p.alive) MaterialTheme.colorScheme.onSurface else TacticalTextSecondary,
                        modifier = Modifier.weight(1.8f),
                        maxLines = 1
                    )
                    Text("${p.kills}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.5f))
                    Text("${p.deaths}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.5f))
                    Text("$${p.money}", style = MaterialTheme.typography.labelSmall, color = TacticalEmerald, modifier = Modifier.weight(0.8f))
                }
            }
        }
    }
}

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onExitMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCE050811))
            .clickable(enabled = true) {},
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.width(360.dp),
            shape = RoundedCornerShape(16.dp),
            color = TacticalSurface,
            border = BorderStroke(1.5.dp, TacticalBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("PAUZA", style = MaterialTheme.typography.headlineLarge, color = AttackerAmber)

                Button(
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AttackerAmber, contentColor = TacticalBgDark)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("DAVOM ETISH", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("restart_button"),
                    border = BorderStroke(1.dp, DefenderCyan)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = DefenderCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("QAYTA BOSHLASH", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                }

                OutlinedButton(
                    onClick = onSettings,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_settings_button"),
                    border = BorderStroke(1.dp, TacticalBorder)
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = null, tint = TacticalTextSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SOZLAMALAR", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                }

                OutlinedButton(
                    onClick = onExitMenu,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("exit_menu_button"),
                    border = BorderStroke(1.dp, TacticalCrimson.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = TacticalCrimson)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ASOSIY MENYU", style = MaterialTheme.typography.labelLarge, color = TacticalCrimson)
                }
            }
        }
    }
}

@Composable
fun MatchResultOverlay(
    hud: HudState,
    onPlayAgain: () -> Unit,
    onExitMenu: () -> Unit
) {
    val playerWon = hud.winnerTeam == hud.playerTeam
    val accent = if (playerWon) TacticalEmerald else TacticalCrimson

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDB050811))
            .clickable(enabled = true) {},
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.width(520.dp),
            shape = RoundedCornerShape(18.dp),
            color = TacticalSurface,
            border = BorderStroke(2.dp, accent)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = accent, modifier = Modifier.size(34.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (playerWon) "G'ALABA!" else "MAG'LUBIYAT",
                        style = MaterialTheme.typography.displayLarge,
                        color = accent
                    )
                }

                Text(
                    text = "${hud.attackerScore} : ${hud.defenderScore}  •  ${hud.mapId.titleUz}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ResultStat("Yo'qotishlar", "${hud.playerKills}", AttackerAmber)
                    ResultStat("O'limlar", "${hud.playerDeaths}", TacticalCrimson)
                    ResultStat("Boshga (HS)", "${hud.playerHeadshots}", DefenderCyan)
                    ResultStat("C4 O'rnatish", "${hud.playerPlants}", AttackerAmber)
                    ResultStat("Zararsizlantirish", "${hud.playerDefuses}", TacticalEmerald)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier.weight(1f).height(50.dp).testTag("play_again_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = AttackerAmber, contentColor = TacticalBgDark)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("YANA O'YNASH", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onExitMenu,
                        modifier = Modifier.weight(1f).height(50.dp).testTag("result_menu_button"),
                        border = BorderStroke(1.dp, TacticalBorder)
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ASOSIY MENYU", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TacticalTextSecondary)
    }
}
