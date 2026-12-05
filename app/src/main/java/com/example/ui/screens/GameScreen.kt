package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.GameSettings
import com.example.data.Team
import com.example.data.WeaponId
import com.example.data.WeaponSlot
import com.example.game.render.FpsGlRenderer
import com.example.game.render.FpsGlSurfaceView
import com.example.game.simulation.BombState
import com.example.game.simulation.HudState
import com.example.game.simulation.MatchEngine
import com.example.game.simulation.RoundPhase
import com.example.ui.theme.AttackerAmber
import com.example.ui.theme.DefenderCyan
import com.example.ui.theme.TacticalBgDark
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCrimson
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TacticalTextSecondary
import java.util.Locale
import kotlin.math.sqrt

@Composable
fun GameScreen(
    engine: MatchEngine,
    hud: HudState,
    settings: GameSettings,
    isPaused: Boolean,
    isBuyMenuOpen: Boolean,
    isScoreboardOpen: Boolean,
    onRefreshHud: () -> Unit,
    onPauseToggle: (Boolean) -> Unit,
    onOpenBuyMenu: () -> Unit,
    onToggleScoreboard: (Boolean) -> Unit,
    onBuyWeapon: (WeaponId) -> Unit,
    onBuyArmor: (Boolean) -> Unit,
    onSkipFreeze: () -> Unit,
    onSwitchSlot: (WeaponSlot) -> Unit,
    onReload: () -> Unit,
    onJump: () -> Unit,
    onToggleCrouch: () -> Unit,
    onToggleScope: () -> Unit,
    onCycleSpectator: () -> Unit,
    onToggleFastForward: () -> Unit,
    onRestartMatch: () -> Unit,
    onOpenSettingsFromPause: () -> Unit,
    onExitToMenu: () -> Unit
) {
    BackHandler {
        when {
            isBuyMenuOpen -> onOpenBuyMenu()
            isScoreboardOpen -> onToggleScoreboard(false)
            hud.phase != RoundPhase.MATCH_END -> onPauseToggle(!isPaused)
            else -> onExitToMenu()
        }
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val glRenderer = remember(engine) {
        FpsGlRenderer(engine = engine, onHudTick = onRefreshHud)
    }
    val glSurfaceView = remember {
        FpsGlSurfaceView(context).apply {
            setRenderer(glRenderer)
        }
    }

    LaunchedEffect(engine) {
        glRenderer.engine = engine
    }

    LaunchedEffect(settings.graphicsQuality) {
        glSurfaceView.setGraphicsQuality(settings.graphicsQuality)
    }

    LaunchedEffect(isPaused, hud.phase) {
        glRenderer.paused = isPaused || hud.phase == RoundPhase.MATCH_END
    }

    DisposableEffect(lifecycleOwner, glSurfaceView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glSurfaceView.onResume()
                Lifecycle.Event.ON_PAUSE -> {
                    glSurfaceView.onPause()
                    if (hud.phase != RoundPhase.MATCH_END) onPauseToggle(true)
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glSurfaceView.onPause()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // 1. 3D OpenGL Viewport
        AndroidView(
            factory = { glSurfaceView },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Sniper Scope Vignette Overlay
        if (hud.isScoped) {
            SniperScopeOverlay()
        }

        // 3. Damage Directional Flash
        if (hud.damageFlashTimer > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TacticalCrimson.copy(alpha = (hud.damageFlashTimer / 0.35f) * 0.35f))
            )
        }

        // 4. Right-Side Aim Touch Pad (Full right half behind buttons)
        if (!isPaused && !isBuyMenuOpen && !isScoreboardOpen && hud.phase != RoundPhase.MATCH_END && hud.playerAlive) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(0.58f)
                    .fillMaxSize()
                    .pointerInput(engine) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var prev = down.position
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                val dx = change.position.x - prev.x
                                val dy = change.position.y - prev.y
                                prev = change.position
                                if (dx != 0f || dy != 0f) {
                                    engine.addLookDelta(dx * 0.16f, -dy * 0.14f)
                                    change.consume()
                                }
                            }
                        }
                    }
            )
        }

        // 5. Center Crosshair & Hitmarker
        if (hud.playerAlive && !hud.isScoped && hud.phase != RoundPhase.MATCH_END) {
            DynamicCrosshair(
                spreadPx = hud.crosshairSpreadPx,
                hitMarkerTimer = hud.hitMarkerTimer,
                hitHeadshot = hud.hitMarkerHeadshot,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 6. Main Tactical HUD
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Top-Left: Radar + FPS
            Column(
                modifier = Modifier.align(Alignment.TopStart),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TacticalRadar(
                    map = engine.map,
                    blips = hud.radarBlips,
                    bombWorldPos = hud.bombWorldPos
                )
                if (settings.showFps) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0x990A0F1A)
                    ) {
                        Text(
                            text = "${hud.fps} FPS • ${settings.graphicsQuality.labelUz}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TacticalEmerald,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Top-Center: Scoreboard & Round Timer & Bomb Indicator
            Column(
                modifier = Modifier.align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TopMatchBar(
                    hud = hud,
                    onClickScoreboard = { onToggleScoreboard(!isScoreboardOpen) }
                )

                if (hud.bombState == BombState.PLANTED) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TacticalCrimson.copy(alpha = 0.88f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "C4 ${hud.plantedSiteLabel} NUQTADA • ${String.format(Locale.US, "%.1f", hud.bombTimerSec)}s",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                } else if (hud.inBombSiteLabel != null && hud.playerAlive) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xB0111827),
                        border = BorderStroke(1.dp, AttackerAmber.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "${hud.inBombSiteLabel} BOMBA ZONASI",
                            style = MaterialTheme.typography.labelSmall,
                            color = AttackerAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Top-Right: Pause, Buy Menu, Kill Feed
            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (hud.canBuy) {
                        Button(
                            onClick = onOpenBuyMenu,
                            modifier = Modifier.height(40.dp).testTag("buy_menu_button"),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AttackerAmber,
                                contentColor = TacticalBgDark
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DO'KON ($${hud.money})", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xB0111827),
                        border = BorderStroke(1.dp, TacticalBorder)
                    ) {
                        IconButton(
                            onClick = { onPauseToggle(true) },
                            modifier = Modifier.size(40.dp).testTag("pause_button")
                        ) {
                            Icon(Icons.Filled.Pause, contentDescription = "Pauza", tint = Color.White)
                        }
                    }
                }

                // Kill Feed
                hud.killFeed.forEach { kf ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xA60A0F1A),
                        border = BorderStroke(0.5.dp, TacticalBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = kf.killerName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (kf.killerTeam == Team.ATTACKERS) AttackerAmber else DefenderCyan
                            )
                            Text(
                                text = if (kf.isHeadshot) " [HS ${kf.weaponName}] " else " [${kf.weaponName}] ",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (kf.isHeadshot) TacticalCrimson else TacticalTextSecondary
                            )
                            Text(
                                text = kf.victimName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (kf.victimTeam == Team.ATTACKERS) AttackerAmber else DefenderCyan
                            )
                        }
                    }
                }
            }

            // Round Banner (Center-Top)
            if (hud.roundBannerUz != null && hud.phase != RoundPhase.MATCH_END) {
                Surface(
                    modifier = Modifier.align(Alignment.Center).padding(bottom = 110.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCC0A0F1A),
                    border = BorderStroke(1.5.dp, AttackerAmber)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(hud.roundBannerUz, style = MaterialTheme.typography.headlineMedium, color = AttackerAmber)
                        if (hud.roundSubBannerUz != null) {
                            Text(hud.roundSubBannerUz, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                    }
                }
            }

            // Reload / Bomb Action Progress Bar
            if (hud.isReloading || hud.actionProgress > 0f) {
                val progress = if (hud.actionProgress > 0f) hud.actionProgress else hud.reloadProgress
                val label = if (hud.actionProgress > 0f) (hud.actionLabelUz ?: "Bajarilmoqda...") else "Qayta o'qlanmoqda..."
                Surface(
                    modifier = Modifier.align(Alignment.Center).padding(top = 95.dp).width(210.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xC80A0F1A)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = if (hud.actionProgress > 0f) TacticalCrimson else AttackerAmber,
                            trackColor = TacticalSurface
                        )
                    }
                }
            }

            // Bottom-Center: Health, Armor, Weapon Switcher, Ammo
            Column(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!hud.playerAlive) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xCC0A0F1A),
                        border = BorderStroke(1.dp, DefenderCyan)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Kuzatilmoqda: ${hud.spectatingName ?: "Jamoa"}",
                                style = MaterialTheme.typography.labelLarge,
                                color = DefenderCyan
                            )
                            Surface(
                                modifier = Modifier.clickable(onClick = onCycleSpectator),
                                shape = RoundedCornerShape(6.dp),
                                color = TacticalSurface
                            ) {
                                Text("Keyingi", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                            Surface(
                                modifier = Modifier.clickable(onClick = onToggleFastForward),
                                shape = RoundedCornerShape(6.dp),
                                color = if (engine.fastForwardSpectate) AttackerAmber else TacticalSurface
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.FastForward,
                                        contentDescription = "Tezlashtirish",
                                        tint = if (engine.fastForwardSpectate) TacticalBgDark else Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "2x",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (engine.fastForwardSpectate) TacticalBgDark else Color.White
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Weapon switcher strip
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (hud.primaryWeapon != null) {
                            WeaponSlotChip(
                                label = hud.primaryWeapon.displayNameUz,
                                selected = hud.activeSlot == WeaponSlot.PRIMARY,
                                onClick = { onSwitchSlot(WeaponSlot.PRIMARY) }
                            )
                        }
                        WeaponSlotChip(
                            label = hud.secondaryWeapon.displayNameUz,
                            selected = hud.activeSlot == WeaponSlot.SECONDARY,
                            onClick = { onSwitchSlot(WeaponSlot.SECONDARY) }
                        )
                        WeaponSlotChip(
                            label = "Pichoq",
                            selected = hud.activeSlot == WeaponSlot.MELEE,
                            onClick = { onSwitchSlot(WeaponSlot.MELEE) }
                        )
                    }
                }

                // Vitals & Ammo Bar
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xB80A0F1A),
                    border = BorderStroke(1.dp, TacticalBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "+ ${hud.health}",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (hud.health <= 30) TacticalCrimson else TacticalEmerald
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = DefenderCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${hud.armor}", style = MaterialTheme.typography.titleLarge, color = DefenderCyan)
                        }
                        if (hud.hasBomb) {
                            Surface(shape = RoundedCornerShape(4.dp), color = AttackerAmber) {
                                Text(
                                    text = "C4",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TacticalBgDark,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        val ammoText = if (hud.activeWeapon == WeaponId.KNIFE) "∞" else "${hud.magAmmo} / ${hud.reserveAmmo}"
                        Text(
                            text = ammoText,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (hud.activeWeapon != WeaponId.KNIFE && hud.magAmmo <= 5) AttackerAmber else Color.White
                        )
                    }
                }
            }

            // Bottom-Left: Virtual Movement Joystick
            if (hud.playerAlive && !isPaused && !isBuyMenuOpen && hud.phase != RoundPhase.MATCH_END) {
                VirtualJoystick(
                    modifier = Modifier.align(Alignment.BottomStart).padding(start = 8.dp, bottom = 6.dp),
                    onMove = { mx, my ->
                        engine.moveInputX = mx
                        engine.moveInputY = my
                    }
                )
            }

            // Bottom-Right: Fire, Reload, Jump, Crouch, Scope, Plant/Defuse
            if (hud.playerAlive && !isPaused && !isBuyMenuOpen && hud.phase != RoundPhase.MATCH_END) {
                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(end = 6.dp, bottom = 6.dp)) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Contextual Plant / Defuse Hold Button
                        if (hud.canPlantBomb || hud.canDefuseBomb) {
                            HoldActionButton(
                                label = if (hud.canPlantBomb) "C4 O'RNATISH" else "ZARARSIZLANTIRISH",
                                color = if (hud.canPlantBomb) AttackerAmber else DefenderCyan,
                                onHoldChange = { held -> engine.isPlantDefuseHeld = held }
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Utility cluster: Scope, Reload, Crouch, Jump
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (hud.activeWeapon.hasScope) {
                                        HudCircleButton(
                                            label = "2.5x",
                                            active = hud.isScoped,
                                            testTag = "scope_button",
                                            onClick = onToggleScope
                                        ) {
                                            Icon(Icons.Filled.CenterFocusStrong, contentDescription = "Durbin", tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    HudCircleButton(
                                        label = "O'q",
                                        active = hud.isReloading,
                                        testTag = "reload_button",
                                        onClick = onReload
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = "Qayta o'qlash", tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    HudCircleButton(
                                        label = if (hud.isCrouching) "Turish" else "O'tirish",
                                        active = hud.isCrouching,
                                        testTag = "crouch_button",
                                        onClick = onToggleCrouch
                                    ) {
                                        Text(
                                            text = if (hud.isCrouching) "▼" else "▬",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (hud.isCrouching) AttackerAmber else Color.White
                                        )
                                    }
                                    HudCircleButton(
                                        label = "Sakrash",
                                        active = false,
                                        testTag = "jump_button",
                                        onClick = onJump
                                    ) {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = "Sakrash", tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }

                            // Primary Fire Button (Hold to spray + allows aim drag while firing!)
                            Surface(
                                modifier = Modifier
                                    .size(84.dp)
                                    .testTag("fire_button")
                                    .pointerInput(engine) {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            engine.isFiringHeld = true
                                            engine.queueSingleFire()
                                            var prev = down.position
                                            while (true) {
                                                val event = awaitPointerEvent()
                                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                                if (!change.pressed) break
                                                val dx = change.position.x - prev.x
                                                val dy = change.position.y - prev.y
                                                prev = change.position
                                                if (dx != 0f || dy != 0f) {
                                                    engine.addLookDelta(dx * 0.14f, -dy * 0.12f)
                                                }
                                                change.consume()
                                            }
                                            engine.isFiringHeld = false
                                        }
                                    },
                                shape = CircleShape,
                                color = TacticalCrimson.copy(alpha = 0.78f),
                                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.GpsFixed,
                                        contentDescription = "Otish",
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Modals: Scoreboard, Buy Menu, Pause, Match Results
        if (isScoreboardOpen) {
            ScoreboardOverlay(hud = hud, onClose = { onToggleScoreboard(false) })
        }
        if (isBuyMenuOpen) {
            BuyMenuOverlay(
                hud = hud,
                onBuyWeapon = onBuyWeapon,
                onBuyArmor = onBuyArmor,
                onSkipFreeze = onSkipFreeze,
                onClose = onOpenBuyMenu
            )
        }
        if (isPaused) {
            PauseOverlay(
                onResume = { onPauseToggle(false) },
                onRestart = onRestartMatch,
                onSettings = onOpenSettingsFromPause,
                onExitMenu = onExitToMenu
            )
        }
        if (hud.phase == RoundPhase.MATCH_END) {
            MatchResultOverlay(
                hud = hud,
                onPlayAgain = onRestartMatch,
                onExitMenu = onExitToMenu
            )
        }
    }
}

@Composable
private fun TopMatchBar(hud: HudState, onClickScoreboard: () -> Unit) {
    val totalSec = hud.phaseTimerSec.toInt().coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    val timeText = String.format(Locale.US, "%d:%02d", min, sec)

    Surface(
        modifier = Modifier.clickable(onClick = onClickScoreboard).testTag("scoreboard_bar"),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xC20A0F1A),
        border = BorderStroke(1.dp, TacticalBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "HUJ ${hud.aliveAttackers}",
                style = MaterialTheme.typography.labelSmall,
                color = AttackerAmber
            )
            Text(
                text = "${hud.attackerScore}",
                style = MaterialTheme.typography.headlineMedium,
                color = AttackerAmber
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (hud.bombState == BombState.PLANTED) "C4" else timeText,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (hud.bombState == BombState.PLANTED) TacticalCrimson else Color.White
                )
                Text(
                    text = "${hud.roundNumber}-raund",
                    style = MaterialTheme.typography.labelSmall,
                    color = TacticalTextSecondary
                )
            }
            Text(
                text = "${hud.defenderScore}",
                style = MaterialTheme.typography.headlineMedium,
                color = DefenderCyan
            )
            Text(
                text = "${hud.aliveDefenders} HIM",
                style = MaterialTheme.typography.labelSmall,
                color = DefenderCyan
            )
        }
    }
}

@Composable
private fun WeaponSlotChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) AttackerAmber.copy(alpha = 0.25f) else Color(0x990A0F1A),
        border = BorderStroke(1.dp, if (selected) AttackerAmber else TacticalBorder)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) AttackerAmber else Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun HudCircleButton(
    label: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(50.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (active) AttackerAmber.copy(alpha = 0.35f) else Color(0xA6111827),
        border = BorderStroke(1.2.dp, if (active) AttackerAmber else TacticalBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            icon()
        }
    }
}

@Composable
private fun HoldActionButton(
    label: String,
    color: Color,
    onHoldChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .testTag("plant_defuse_button")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    onHoldChange(true)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        change.consume()
                    }
                    onHoldChange(false)
                }
            },
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.88f),
        border = BorderStroke(1.5.dp, Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = TacticalBgDark, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = TacticalBgDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val outerRadiusPx = 110f

    Box(
        modifier = modifier
            .size(144.dp)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    fun updatePos(pos: Offset) {
                        val delta = pos - center
                        val dist = sqrt(delta.x * delta.x + delta.y * delta.y)
                        val clamped = if (dist > outerRadiusPx) {
                            delta * (outerRadiusPx / dist)
                        } else delta
                        knobOffset = clamped
                        onMove(clamped.x / outerRadiusPx, -clamped.y / outerRadiusPx)
                    }
                    updatePos(down.position)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        updatePos(change.position)
                        change.consume()
                    }
                    knobOffset = Offset.Zero
                    onMove(0f, 0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = Color(0x4D111827),
                radius = size.minDimension * 0.44f,
                center = center
            )
            drawCircle(
                color = Color(0x9994A3B8),
                radius = size.minDimension * 0.44f,
                center = center,
                style = Stroke(width = 3f)
            )
            drawCircle(
                color = Color(0xCCE2E8F0),
                radius = size.minDimension * 0.17f,
                center = center + knobOffset
            )
        }
    }
}

@Composable
private fun DynamicCrosshair(
    spreadPx: Float,
    hitMarkerTimer: Float,
    hitHeadshot: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(72.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val gap = spreadPx.coerceIn(6f, 36f)
        val lineLen = 10f
        val color = Color(0xFF22C55E)

        drawLine(color, Offset(c.x - gap - lineLen, c.y), Offset(c.x - gap, c.y), strokeWidth = 2.6f)
        drawLine(color, Offset(c.x + gap, c.y), Offset(c.x + gap + lineLen, c.y), strokeWidth = 2.6f)
        drawLine(color, Offset(c.x, c.y - gap - lineLen), Offset(c.x, c.y - gap), strokeWidth = 2.6f)
        drawLine(color, Offset(c.x, c.y + gap), Offset(c.x, c.y + gap + lineLen), strokeWidth = 2.6f)
        drawCircle(color, radius = 2f, center = c)

        if (hitMarkerTimer > 0f) {
            val hmColor = if (hitHeadshot) TacticalCrimson else Color.White
            val d1 = 7f
            val d2 = 16f
            drawLine(hmColor, Offset(c.x - d2, c.y - d2), Offset(c.x - d1, c.y - d1), strokeWidth = 3f)
            drawLine(hmColor, Offset(c.x + d1, c.y - d1), Offset(c.x + d2, c.y - d2), strokeWidth = 3f)
            drawLine(hmColor, Offset(c.x - d2, c.y + d2), Offset(c.x - d1, c.y + d1), strokeWidth = 3f)
            drawLine(hmColor, Offset(c.x + d1, c.y + d1), Offset(c.x + d2, c.y + d2), strokeWidth = 3f)
        }
    }
}

@Composable
private fun SniperScopeOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.44f

        // Outer black mask ring via thick stroke
        drawCircle(
            color = Color.Black,
            radius = radius + size.maxDimension * 0.5f,
            center = Offset(cx, cy),
            style = Stroke(width = size.maxDimension)
        )
        drawCircle(
            color = Color(0xFF0F172A),
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 6f)
        )
        // Crosshair lines
        drawLine(Color.Black, Offset(cx - radius, cy), Offset(cx + radius, cy), strokeWidth = 2.2f)
        drawLine(Color.Black, Offset(cx, cy - radius), Offset(cx, cy + radius), strokeWidth = 2.2f)
        drawCircle(TacticalCrimson, radius = 4f, center = Offset(cx, cy))
    }
}
