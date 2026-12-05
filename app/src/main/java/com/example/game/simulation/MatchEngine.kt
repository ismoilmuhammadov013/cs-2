package com.example.game.simulation

import com.example.data.BotDifficulty
import com.example.data.GameSettings
import com.example.data.MapId
import com.example.data.Team
import com.example.data.WeaponId
import com.example.data.WeaponSlot
import com.example.game.audio.SoundEffect
import com.example.game.audio.SoundPlayer
import com.example.game.map.BombSite
import com.example.game.map.GameMapData
import com.example.game.map.MapCatalog
import com.example.game.math.Math3D
import com.example.game.math.Vec3
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class RoundPhase(val labelUz: String) {
    BUY_FREEZE("Tayyorgarlik"),
    LIVE("Jang davom etmoqda"),
    ROUND_END("Raund yakunlandi"),
    MATCH_END("O'yin yakunlandi")
}

enum class BombState {
    CARRIED,
    DROPPED,
    PLANTING,
    PLANTED,
    DEFUSED,
    EXPLODED
}

data class KillFeedEntry(
    val id: Long,
    val killerName: String,
    val killerTeam: Team,
    val victimName: String,
    val victimTeam: Team,
    val weaponName: String,
    val isHeadshot: Boolean,
    val ttl: Float
)

data class BulletTracer(
    val start: Vec3,
    val end: Vec3,
    val age: Float,
    val duration: Float
)

data class ImpactParticle(
    val pos: Vec3,
    val vel: Vec3,
    val r: Float,
    val g: Float,
    val b: Float,
    val age: Float,
    val duration: Float,
    val size: Float
)

data class Combatant(
    val id: Int,
    val name: String,
    val team: Team,
    val isPlayer: Boolean,
    var pos: Vec3 = Vec3.ZERO,
    var vel: Vec3 = Vec3.ZERO,
    var yawDeg: Float = 0f,
    var pitchDeg: Float = 0f,
    var health: Int = 100,
    var armor: Int = 0,
    var hasHelmet: Boolean = false,
    var money: Int = 800,
    var kills: Int = 0,
    var deaths: Int = 0,
    var headshots: Int = 0,
    var alive: Boolean = true,
    var grounded: Boolean = true,
    var crouching: Boolean = false,
    var primaryWeapon: WeaponId? = null,
    var secondaryWeapon: WeaponId = WeaponId.PISTOL_G18,
    var activeSlot: WeaponSlot = WeaponSlot.SECONDARY,
    var primaryMag: Int = 0,
    var primaryReserve: Int = 0,
    var secondaryMag: Int = WeaponId.PISTOL_G18.magSize,
    var secondaryReserve: Int = WeaponId.PISTOL_G18.reserveMax,
    var fireCooldown: Float = 0f,
    var reloadTimer: Float = 0f,
    var isReloading: Boolean = false,
    var hasBomb: Boolean = false,
    var walkPhase: Float = 0f,
    var muzzleFlashTimer: Float = 0f,
    // AI-specific state
    var aiTargetWaypointId: Int = -1,
    var aiFinalGoalWaypointId: Int = -1,
    var aiReactionTimer: Float = 0f,
    var aiEnemyId: Int = -1,
    var aiStrafeDir: Float = 1f,
    var aiStrafeTimer: Float = 0f,
    var aiBurstRemaining: Int = 0,
    var aiRepathTimer: Float = 0f
) {
    val activeWeapon: WeaponId
        get() = when (activeSlot) {
            WeaponSlot.PRIMARY -> primaryWeapon ?: secondaryWeapon
            WeaponSlot.SECONDARY -> secondaryWeapon
            WeaponSlot.MELEE -> WeaponId.KNIFE
            WeaponSlot.BOMB -> WeaponId.KNIFE
        }

    val eyeHeight: Float
        get() = if (crouching) 1.12f else 1.58f

    val eyePos: Vec3
        get() = Vec3(pos.x, pos.y + eyeHeight, pos.z)

    fun currentMag(): Int = when (activeSlot) {
        WeaponSlot.PRIMARY -> if (primaryWeapon != null) primaryMag else secondaryMag
        WeaponSlot.SECONDARY -> secondaryMag
        else -> 0
    }

    fun currentReserve(): Int = when (activeSlot) {
        WeaponSlot.PRIMARY -> if (primaryWeapon != null) primaryReserve else secondaryReserve
        WeaponSlot.SECONDARY -> secondaryReserve
        else -> 0
    }

    fun setCurrentMag(value: Int) {
        when (activeSlot) {
            WeaponSlot.PRIMARY -> if (primaryWeapon != null) primaryMag = value else secondaryMag = value
            WeaponSlot.SECONDARY -> secondaryMag = value
            else -> {}
        }
    }

    fun setCurrentReserve(value: Int) {
        when (activeSlot) {
            WeaponSlot.PRIMARY -> if (primaryWeapon != null) primaryReserve = value else secondaryReserve = value
            WeaponSlot.SECONDARY -> secondaryReserve = value
            else -> {}
        }
    }
}

data class RadarBlip(
    val x: Float,
    val z: Float,
    val team: Team,
    val isPlayer: Boolean,
    val yawDeg: Float,
    val hasBomb: Boolean
)

data class HudState(
    val mapId: MapId = MapId.DESERT_FORTRESS,
    val playerTeam: Team = Team.ATTACKERS,
    val roundNumber: Int = 1,
    val roundsToWin: Int = 7,
    val attackerScore: Int = 0,
    val defenderScore: Int = 0,
    val phase: RoundPhase = RoundPhase.BUY_FREEZE,
    val phaseTimerSec: Float = 5f,
    val bombState: BombState = BombState.CARRIED,
    val bombTimerSec: Float = 40f,
    val plantedSiteLabel: String = "",
    val bombWorldPos: Vec3? = null,
    val playerAlive: Boolean = true,
    val spectatingName: String? = null,
    val health: Int = 100,
    val armor: Int = 0,
    val money: Int = 800,
    val activeSlot: WeaponSlot = WeaponSlot.SECONDARY,
    val activeWeapon: WeaponId = WeaponId.PISTOL_G18,
    val primaryWeapon: WeaponId? = null,
    val secondaryWeapon: WeaponId = WeaponId.PISTOL_G18,
    val magAmmo: Int = 18,
    val reserveAmmo: Int = 90,
    val isReloading: Boolean = false,
    val reloadProgress: Float = 0f,
    val isCrouching: Boolean = false,
    val isScoped: Boolean = false,
    val hasBomb: Boolean = false,
    val inBombSiteLabel: String? = null,
    val canPlantBomb: Boolean = false,
    val canDefuseBomb: Boolean = false,
    val actionProgress: Float = 0f,
    val actionLabelUz: String? = null,
    val crosshairSpreadPx: Float = 10f,
    val hitMarkerTimer: Float = 0f,
    val hitMarkerHeadshot: Boolean = false,
    val damageFlashTimer: Float = 0f,
    val killFeed: List<KillFeedEntry> = emptyList(),
    val roundBannerUz: String? = null,
    val roundSubBannerUz: String? = null,
    val winnerTeam: Team? = null,
    val combatants: List<CombatantSnapshot> = emptyList(),
    val radarBlips: List<RadarBlip> = emptyList(),
    val aliveAttackers: Int = 5,
    val aliveDefenders: Int = 5,
    val canBuy: Boolean = true,
    val playerKills: Int = 0,
    val playerDeaths: Int = 0,
    val playerHeadshots: Int = 0,
    val playerPlants: Int = 0,
    val playerDefuses: Int = 0,
    val fps: Int = 60
)

data class CombatantSnapshot(
    val id: Int,
    val name: String,
    val team: Team,
    val isPlayer: Boolean,
    val alive: Boolean,
    val kills: Int,
    val deaths: Int,
    val money: Int,
    val weaponName: String
)

class MatchEngine(
    val mapId: MapId,
    val playerTeam: Team,
    var settings: GameSettings,
    private val soundPlayer: SoundPlayer,
    private val rng: Random = Random.Default
) {
    val lock = Any()
    val map: GameMapData = MapCatalog.getMap(mapId)

    val combatants = mutableListOf<Combatant>()
    val tracers = mutableListOf<BulletTracer>()
    val particles = mutableListOf<ImpactParticle>()
    val killFeed = mutableListOf<KillFeedEntry>()

    var roundNumber: Int = 1
        private set
    var attackerScore: Int = 0
        private set
    var defenderScore: Int = 0
        private set
    var phase: RoundPhase = RoundPhase.BUY_FREEZE
        private set
    var phaseTimer: Float = BUY_FREEZE_DURATION
        private set

    var bombState: BombState = BombState.CARRIED
        private set
    var bombPos: Vec3 = Vec3.ZERO
        private set
    var bombTimer: Float = BOMB_EXPLODE_DURATION
        private set
    var bombActionProgress: Float = 0f
        private set
    var plantedSite: BombSite? = null
        private set
    private var bombBeepAccumulator: Float = 0f

    var roundBannerUz: String? = null
        private set
    var roundSubBannerUz: String? = null
        private set
    var winnerTeam: Team? = null
        private set

    // Player controls & camera feedback
    var moveInputX: Float = 0f
    var moveInputY: Float = 0f
    var isFiringHeld: Boolean = false
    var isPlantDefuseHeld: Boolean = false
    var isScoped: Boolean = false
    var fastForwardSpectate: Boolean = false

    private var fireTriggerQueued: Boolean = false
    private var lastAutoFireState: Boolean = false
    private var recoilPitchOffset: Float = 0f
    private var recoilYawOffset: Float = 0f
    private var weaponKickBack: Float = 0f
    private var weaponSwitchAnim: Float = 0f
    private var hitMarkerTimer: Float = 0f
    private var hitMarkerHeadshot: Boolean = false
    private var damageFlashTimer: Float = 0f
    private var footstepTimer: Float = 0f
    private var killFeedIdSeq: Long = 1L

    var spectateIndex: Int = 0
        private set

    // Match-wide player bomb stats
    var playerPlants: Int = 0
        private set
    var playerDefuses: Int = 0
        private set

    var matchResultRecorded: Boolean = false
    var currentFps: Int = 60

    val player: Combatant
        get() = combatants.first { it.isPlayer }

    init {
        initTeams()
        startRound(isFirstRound = true)
    }

    private fun initTeams() {
        combatants.clear()
        val attackerNames = listOf("Qalqon", "Burgut", "Lochin", "Bo'ri", "Qoplon")
        val defenderNames = listOf("Temur", "Arslon", "Shunqor", "Tulkiboy", "Yaguar")

        var nextId = 1
        for (i in 0 until 5) {
            val isPlayer = (playerTeam == Team.ATTACKERS && i == 0)
            combatants += Combatant(
                id = nextId++,
                name = if (isPlayer) "Siz ($playerTeamLabel)" else attackerNames[i],
                team = Team.ATTACKERS,
                isPlayer = isPlayer
            )
        }
        for (i in 0 until 5) {
            val isPlayer = (playerTeam == Team.DEFENDERS && i == 0)
            combatants += Combatant(
                id = nextId++,
                name = if (isPlayer) "Siz ($playerTeamLabel)" else defenderNames[i],
                team = Team.DEFENDERS,
                isPlayer = isPlayer
            )
        }
    }

    private val playerTeamLabel: String
        get() = playerTeam.shortLabelUz

    fun startRound(isFirstRound: Boolean) {
        phase = RoundPhase.BUY_FREEZE
        phaseTimer = BUY_FREEZE_DURATION
        bombState = BombState.CARRIED
        bombTimer = BOMB_EXPLODE_DURATION
        bombActionProgress = 0f
        bombBeepAccumulator = 0f
        plantedSite = null
        roundBannerUz = "${roundNumber}-RAUND"
        roundSubBannerUz = "Tayyorlaning va qurol sotib oling"
        isScoped = false
        fastForwardSpectate = false
        tracers.clear()
        particles.clear()

        val attackers = combatants.filter { it.team == Team.ATTACKERS }
        val defenders = combatants.filter { it.team == Team.DEFENDERS }

        // Give C4 to player on first round if Attacker, or random alive attacker
        val bombCarrierIdx = if (playerTeam == Team.ATTACKERS && (roundNumber == 1 || rng.nextFloat() < 0.65f)) {
            0
        } else {
            rng.nextInt(attackers.size)
        }

        attackers.forEachIndexed { idx, c ->
            val sp = map.attackerSpawns[idx % map.attackerSpawns.size]
            resetCombatantForRound(c, sp, yaw = 0f, isFirstRound = isFirstRound)
            c.hasBomb = (idx == bombCarrierIdx)
            if (!c.isPlayer) aiBuyGear(c)
        }
        defenders.forEachIndexed { idx, c ->
            val sp = map.defenderSpawns[idx % map.defenderSpawns.size]
            resetCombatantForRound(c, sp, yaw = 180f, isFirstRound = isFirstRound)
            c.hasBomb = false
            if (!c.isPlayer) aiBuyGear(c)
        }
    }

    private fun resetCombatantForRound(c: Combatant, spawn: Vec3, yaw: Float, isFirstRound: Boolean) {
        if (isFirstRound) {
            c.money = 800
            c.primaryWeapon = null
            c.secondaryWeapon = WeaponId.PISTOL_G18
            c.armor = 0
            c.hasHelmet = false
        } else if (!c.alive) {
            // Died last round: reset primary weapon
            c.primaryWeapon = null
            c.secondaryWeapon = WeaponId.PISTOL_G18
            c.armor = 0
            c.hasHelmet = false
        }
        c.pos = spawn
        c.vel = Vec3.ZERO
        c.yawDeg = yaw
        c.pitchDeg = 0f
        c.health = 100
        c.alive = true
        c.grounded = true
        c.crouching = false
        c.isReloading = false
        c.reloadTimer = 0f
        c.fireCooldown = 0f
        c.muzzleFlashTimer = 0f
        c.activeSlot = if (c.primaryWeapon != null) WeaponSlot.PRIMARY else WeaponSlot.SECONDARY
        c.primaryWeapon?.let { w ->
            c.primaryMag = w.magSize
            c.primaryReserve = w.reserveMax
        }
        c.secondaryMag = c.secondaryWeapon.magSize
        c.secondaryReserve = c.secondaryWeapon.reserveMax
        c.aiTargetWaypointId = -1
        c.aiFinalGoalWaypointId = -1
        c.aiEnemyId = -1
        c.aiReactionTimer = 0f
        c.aiBurstRemaining = 0
    }

    private fun aiBuyGear(bot: Combatant) {
        if (roundNumber == 1 && bot.money <= 900) {
            if (bot.money >= 650 && rng.nextFloat() < 0.5f) {
                bot.money -= 650
                bot.armor = 100
            }
            return
        }
        if (bot.primaryWeapon == null) {
            val rifle = if (bot.team == Team.ATTACKERS) WeaponId.RIFLE_AK74 else WeaponId.RIFLE_M4
            when {
                bot.money >= WeaponId.SNIPER_MERGAN.price + 650 && rng.nextFloat() < 0.18f -> {
                    bot.money -= WeaponId.SNIPER_MERGAN.price
                    equipWeapon(bot, WeaponId.SNIPER_MERGAN)
                }
                bot.money >= rifle.price -> {
                    bot.money -= rifle.price
                    equipWeapon(bot, rifle)
                }
                bot.money >= WeaponId.SHOTGUN_KOBRA.price -> {
                    bot.money -= WeaponId.SHOTGUN_KOBRA.price
                    equipWeapon(bot, WeaponId.SHOTGUN_KOBRA)
                }
                bot.money >= WeaponId.PISTOL_BURGUT.price -> {
                    bot.money -= WeaponId.PISTOL_BURGUT.price
                    equipWeapon(bot, WeaponId.PISTOL_BURGUT)
                }
            }
        }
        if (bot.armor < 100 && bot.money >= 650) {
            bot.money -= 650
            bot.armor = 100
            if (bot.money >= 350) {
                bot.money -= 350
                bot.hasHelmet = true
            }
        }
    }

    fun buyWeapon(weapon: WeaponId): Boolean = synchronized(lock) {
        val p = player
        if (!canPlayerBuy()) return false
        if (weapon.price > p.money) return false
        if (weapon.slot == WeaponSlot.PRIMARY && p.primaryWeapon == weapon) return false
        if (weapon.slot == WeaponSlot.SECONDARY && p.secondaryWeapon == weapon) return false

        p.money -= weapon.price
        equipWeapon(p, weapon)
        soundPlayer.play(SoundEffect.RELOAD, 0.9f)
        return true
    }

    fun buyArmor(withHelmet: Boolean): Boolean = synchronized(lock) {
        val p = player
        if (!canPlayerBuy()) return false
        val cost = if (withHelmet) 1000 else 650
        if (p.armor >= 100 && (!withHelmet || p.hasHelmet)) return false
        if (p.money < cost) return false
        p.money -= cost
        p.armor = 100
        if (withHelmet) p.hasHelmet = true
        soundPlayer.play(SoundEffect.RELOAD, 0.8f)
        return true
    }

    fun canPlayerBuy(): Boolean {
        val p = player
        return p.alive && (phase == RoundPhase.BUY_FREEZE || (phase == RoundPhase.LIVE && phaseTimer > LIVE_ROUND_DURATION - 15f))
    }

    private fun equipWeapon(c: Combatant, w: WeaponId) {
        when (w.slot) {
            WeaponSlot.PRIMARY -> {
                c.primaryWeapon = w
                c.primaryMag = w.magSize
                c.primaryReserve = w.reserveMax
                c.activeSlot = WeaponSlot.PRIMARY
            }
            WeaponSlot.SECONDARY -> {
                c.secondaryWeapon = w
                c.secondaryMag = w.magSize
                c.secondaryReserve = w.reserveMax
                c.activeSlot = WeaponSlot.SECONDARY
            }
            else -> {}
        }
        c.isReloading = false
        c.reloadTimer = 0f
        if (c.isPlayer) {
            isScoped = false
            weaponSwitchAnim = 1f
        }
    }

    fun switchSlot(slot: WeaponSlot) = synchronized(lock) {
        val p = player
        if (!p.alive) return
        if (slot == WeaponSlot.PRIMARY && p.primaryWeapon == null) return
        if (slot == WeaponSlot.BOMB) return
        if (p.activeSlot == slot) return
        p.activeSlot = slot
        p.isReloading = false
        p.reloadTimer = 0f
        isScoped = false
        weaponSwitchAnim = 1f
    }

    fun toggleCrouch() = synchronized(lock) {
        val p = player
        if (!p.alive) return
        p.crouching = !p.crouching
    }

    fun jump() = synchronized(lock) {
        val p = player
        if (!p.alive || phase == RoundPhase.BUY_FREEZE) return
        if (p.grounded) {
            p.vel = Vec3(p.vel.x, JUMP_VELOCITY, p.vel.z)
            p.grounded = false
        }
    }

    fun triggerReload() = synchronized(lock) {
        startReload(player)
    }

    fun toggleScope() = synchronized(lock) {
        val p = player
        if (!p.alive || !p.activeWeapon.hasScope || p.isReloading) {
            isScoped = false
            return
        }
        isScoped = !isScoped
    }

    fun queueSingleFire() = synchronized(lock) {
        fireTriggerQueued = true
    }

    fun addLookDelta(deltaYawDeg: Float, deltaPitchDeg: Float) = synchronized(lock) {
        val p = player
        if (!p.alive) return
        val zoomFactor = if (isScoped) 0.42f else 1.0f
        val sens = settings.touchSensitivity * zoomFactor
        p.yawDeg = Math3D.normalizeAngleDeg(p.yawDeg + deltaYawDeg * sens)
        p.pitchDeg = (p.pitchDeg + deltaPitchDeg * sens).coerceIn(-82f, 82f)
    }

    fun cycleSpectator() = synchronized(lock) {
        val aliveTeam = combatants.filter { it.team == playerTeam && it.alive }
        if (aliveTeam.isNotEmpty()) {
            spectateIndex = (spectateIndex + 1) % aliveTeam.size
        }
    }

    fun skipFreezePhase() = synchronized(lock) {
        if (phase == RoundPhase.BUY_FREEZE) {
            phaseTimer = 0.05f
        }
    }

    fun tick(rawDt: Float) = synchronized(lock) {
        val dtScale = if (!player.alive && fastForwardSpectate && phase == RoundPhase.LIVE) 2.0f else 1.0f
        val dt = rawDt.coerceIn(0.001f, 0.05f) * dtScale

        hitMarkerTimer = max(0f, hitMarkerTimer - rawDt)
        damageFlashTimer = max(0f, damageFlashTimer - rawDt)
        weaponKickBack = max(0f, weaponKickBack - rawDt * 5.5f)
        weaponSwitchAnim = max(0f, weaponSwitchAnim - rawDt * 4.2f)

        // Smooth recoil recovery
        recoilPitchOffset = Math3D.lerp(recoilPitchOffset, 0f, rawDt * 8.5f)
        recoilYawOffset = Math3D.lerp(recoilYawOffset, 0f, rawDt * 8.5f)

        // Decay tracers & particles
        updateEffects(dt)

        // Decay kill feed
        val kfIter = killFeed.iterator()
        while (kfIter.hasNext()) {
            val item = kfIter.next()
            val nextTtl = item.ttl - rawDt
            if (nextTtl <= 0f) kfIter.remove()
        }
        for (i in killFeed.indices) {
            killFeed[i] = killFeed[i].copy(ttl = killFeed[i].ttl - rawDt)
        }

        // Phase state machine
        phaseTimer -= dt
        when (phase) {
            RoundPhase.BUY_FREEZE -> {
                if (phaseTimer <= 0f) {
                    phase = RoundPhase.LIVE
                    phaseTimer = LIVE_ROUND_DURATION
                    roundBannerUz = null
                    roundSubBannerUz = null
                }
            }
            RoundPhase.LIVE -> {
                updatePlayer(dt)
                updateBots(dt)
                updateBomb(dt)
                checkRoundWinConditions()
            }
            RoundPhase.ROUND_END -> {
                updatePlayer(dt)
                updateBots(dt)
                if (phaseTimer <= 0f) {
                    if (attackerScore >= settings.roundsToWin || defenderScore >= settings.roundsToWin) {
                        phase = RoundPhase.MATCH_END
                        winnerTeam = if (attackerScore > defenderScore) Team.ATTACKERS else Team.DEFENDERS
                        roundBannerUz = if (winnerTeam == playerTeam) "G'ALABA!" else "MAG'LUBIYAT"
                        roundSubBannerUz = "${winnerTeam?.labelUz} g'olib chiqdi"
                    } else {
                        roundNumber++
                        startRound(isFirstRound = false)
                    }
                }
            }
            RoundPhase.MATCH_END -> {
                // Idle on results screen
            }
        }
    }

    private fun updatePlayer(dt: Float) {
        val p = player
        if (!p.alive) return

        p.fireCooldown = max(0f, p.fireCooldown - dt)
        p.muzzleFlashTimer = max(0f, p.muzzleFlashTimer - dt)
        updateReload(p, dt)

        // Movement
        if (phase != RoundPhase.BUY_FREEZE) {
            val baseSpeed = 5.4f * p.activeWeapon.moveSpeedMul * (if (p.crouching) 0.62f else 1.0f)
            val fwd = Math3D.forwardFlatFromYaw(p.yawDeg)
            val right = Math3D.rightFromYaw(p.yawDeg)
            var wishX = fwd.x * moveInputY + right.x * moveInputX
            var wishZ = fwd.z * moveInputY + right.z * moveInputX
            val len = sqrt(wishX * wishX + wishZ * wishZ)
            if (len > 1f) {
                wishX /= len
                wishZ /= len
            }
            p.vel = Vec3(wishX * baseSpeed, p.vel.y, wishZ * baseSpeed)
            stepPhysics(p, dt)

            val horizSpeed = sqrt(p.vel.x * p.vel.x + p.vel.z * p.vel.z)
            if (horizSpeed > 0.6f && p.grounded) {
                p.walkPhase += dt * horizSpeed * 1.9f
                footstepTimer -= dt
                if (footstepTimer <= 0f) {
                    soundPlayer.play(SoundEffect.FOOTSTEP, 0.35f)
                    footstepTimer = if (p.crouching) 0.52f else 0.36f
                }
            } else {
                footstepTimer = 0.08f
            }

            // Pick up dropped C4
            if (p.team == Team.ATTACKERS && bombState == BombState.DROPPED) {
                if (p.pos.horizontalDist(bombPos) < 1.8f) {
                    bombState = BombState.CARRIED
                    p.hasBomb = true
                    roundSubBannerUz = "Siz C4 bombani oldingiz!"
                }
            }
        }

        // Firing (manual or auto-fire assist)
        if (phase == RoundPhase.LIVE) {
            val autoAssistFire = if (settings.autoFireAssist) isCrosshairOnEnemy(p) else false
            val weapon = p.activeWeapon
            val wantsFire = if (weapon.isAutomatic) {
                isFiringHeld || autoAssistFire
            } else {
                val triggered = fireTriggerQueued || (isFiringHeld && !lastAutoFireState) || autoAssistFire
                fireTriggerQueued = false
                triggered
            }
            lastAutoFireState = isFiringHeld

            if (wantsFire && !isPlantDefuseHeld) {
                tryFireWeapon(p)
            }
        }
    }

    private fun isCrosshairOnEnemy(shooter: Combatant): Boolean {
        val dir = Math3D.forwardFromAngles(shooter.yawDeg, shooter.pitchDeg)
        val origin = shooter.eyePos
        val worldDist = map.raycastWorld(origin, dir, shooter.activeWeapon.rangeMeters)
        for (target in combatants) {
            if (!target.alive || target.team == shooter.team) continue
            val hit = Math3D.intersectRayCharacter(origin, dir, target.pos, target.crouching, worldDist)
            if (hit != null) return true
        }
        return false
    }

    private fun updateBots(dt: Float) {
        if (phase == RoundPhase.BUY_FREEZE) return

        for (bot in combatants) {
            if (bot.isPlayer || !bot.alive) continue
            bot.fireCooldown = max(0f, bot.fireCooldown - dt)
            bot.muzzleFlashTimer = max(0f, bot.muzzleFlashTimer - dt)
            updateReload(bot, dt)

            // Auto reload when empty
            if (!bot.isReloading && bot.activeSlot != WeaponSlot.MELEE && bot.currentMag() == 0) {
                if (bot.currentReserve() > 0) {
                    startReload(bot)
                } else if (bot.activeSlot == WeaponSlot.PRIMARY) {
                    bot.activeSlot = WeaponSlot.SECONDARY
                }
            }

            // Pick up dropped C4 if attacker bot
            if (bot.team == Team.ATTACKERS && bombState == BombState.DROPPED && bot.pos.horizontalDist(bombPos) < 1.8f) {
                bombState = BombState.CARRIED
                bot.hasBomb = true
            }

            // Find closest visible enemy
            var closestEnemy: Combatant? = null
            var closestDist = Float.MAX_VALUE
            val eye = bot.eyePos
            for (other in combatants) {
                if (!other.alive || other.team == bot.team) continue
                val d = eye.horizontalDist(other.eyePos)
                if (d < 52f && d < closestDist && map.hasLineOfSight(eye, other.eyePos)) {
                    closestDist = d
                    closestEnemy = other
                }
            }

            if (closestEnemy != null) {
                if (bot.aiEnemyId != closestEnemy.id) {
                    bot.aiEnemyId = closestEnemy.id
                    bot.aiReactionTimer = settings.botDifficulty.reactionSeconds
                } else {
                    bot.aiReactionTimer = max(0f, bot.aiReactionTimer - dt)
                }

                // Aim toward enemy chest/head
                val aimTarget = Vec3(
                    closestEnemy.pos.x,
                    closestEnemy.pos.y + (if (closestEnemy.crouching) 0.95f else 1.32f),
                    closestEnemy.pos.z
                )
                val toEnemy = aimTarget - eye
                val horiz = sqrt(toEnemy.x * toEnemy.x + toEnemy.z * toEnemy.z).coerceAtLeast(0.01f)
                val targetYaw = atan2(toEnemy.x, -toEnemy.z) * Math3D.RAD_TO_DEG
                val targetPitch = (atan2(toEnemy.y, horiz) * Math3D.RAD_TO_DEG).coerceIn(-65f, 65f)

                bot.yawDeg = Math3D.lerpAngleDeg(bot.yawDeg, targetYaw, dt * 11f)
                bot.pitchDeg = Math3D.lerp(bot.pitchDeg, targetPitch, dt * 11f)

                // Strafe combat movement
                bot.aiStrafeTimer -= dt
                if (bot.aiStrafeTimer <= 0f) {
                    bot.aiStrafeTimer = rng.nextFloat() * 1.1f + 0.5f
                    bot.aiStrafeDir = if (rng.nextBoolean()) 1f else -1f
                }
                val right = Math3D.rightFromYaw(bot.yawDeg)
                val fwd = Math3D.forwardFlatFromYaw(bot.yawDeg)
                val approach = if (closestDist > 16f) 0.65f else if (closestDist < 5.5f) -0.45f else 0f
                val speed = 3.6f * bot.activeWeapon.moveSpeedMul
                bot.vel = Vec3(
                    (right.x * bot.aiStrafeDir * 0.7f + fwd.x * approach) * speed,
                    bot.vel.y,
                    (right.z * bot.aiStrafeDir * 0.7f + fwd.z * approach) * speed
                )

                // Fire if reaction elapsed
                if (bot.aiReactionTimer <= 0f && !bot.isReloading && phase == RoundPhase.LIVE) {
                    tryFireWeapon(bot, isBot = true)
                }
            } else {
                bot.aiEnemyId = -1
                navigateBot(bot, dt)
            }

            stepPhysics(bot, dt)
            val hSpeed = sqrt(bot.vel.x * bot.vel.x + bot.vel.z * bot.vel.z)
            if (hSpeed > 0.4f) {
                bot.walkPhase += dt * hSpeed * 1.9f
            }
        }
    }

    private fun navigateBot(bot: Combatant, dt: Float) {
        // Choose strategic goal waypoint
        bot.aiRepathTimer -= dt
        val desiredGoalId = chooseBotGoalWaypoint(bot)

        if (bot.aiFinalGoalWaypointId != desiredGoalId || bot.aiTargetWaypointId == -1 || bot.aiRepathTimer <= 0f) {
            bot.aiFinalGoalWaypointId = desiredGoalId
            bot.aiRepathTimer = 1.8f
            val nearestId = nearestWaypointId(bot.pos)
            bot.aiTargetWaypointId = nextWaypointOnPath(nearestId, desiredGoalId)
        }

        val wp = map.waypoints.firstOrNull { it.id == bot.aiTargetWaypointId } ?: return
        val distToWp = bot.pos.horizontalDist(wp.pos)
        if (distToWp < 2.2f) {
            if (wp.id != bot.aiFinalGoalWaypointId) {
                bot.aiTargetWaypointId = nextWaypointOnPath(wp.id, bot.aiFinalGoalWaypointId)
            } else {
                // Reached tactical destination: hold/patrol around site
                bot.vel = Vec3(0f, bot.vel.y, 0f)
                bot.yawDeg = Math3D.normalizeAngleDeg(bot.yawDeg + dt * 35f)
                return
            }
        }

        val targetPos = map.waypoints.firstOrNull { it.id == bot.aiTargetWaypointId }?.pos ?: wp.pos
        val dx = targetPos.x - bot.pos.x
        val dz = targetPos.z - bot.pos.z
        val dist = sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
        val desiredYaw = atan2(dx, -dz) * Math3D.RAD_TO_DEG
        bot.yawDeg = Math3D.lerpAngleDeg(bot.yawDeg, desiredYaw, dt * 7.5f)
        bot.pitchDeg = Math3D.lerp(bot.pitchDeg, 0f, dt * 6f)

        val moveSpeed = 4.6f * bot.activeWeapon.moveSpeedMul
        bot.vel = Vec3((dx / dist) * moveSpeed, bot.vel.y, (dz / dist) * moveSpeed)
    }

    private fun chooseBotGoalWaypoint(bot: Combatant): Int {
        if (bombState == BombState.PLANTED && plantedSite != null) {
            return if (plantedSite?.label == "A") 7 else 9
        }
        if (bot.team == Team.ATTACKERS) {
            if (bombState == BombState.DROPPED) {
                return nearestWaypointId(bombPos)
            }
            if (bot.hasBomb) {
                return if (bot.id % 2 == 0) 7 else 9
            }
            return when (bot.id % 3) {
                0 -> 7 // Site A
                1 -> 5 // Mid
                else -> 9 // Site B
            }
        } else {
            // Defenders hold Site A, Mid, Site B
            return when (bot.id % 4) {
                0 -> 7 // Site A
                1 -> 9 // Site B
                2 -> 8 // CT Mid
                else -> if (bot.id % 2 == 0) 4 else 6
            }
        }
    }

    private fun nearestWaypointId(pos: Vec3): Int {
        var bestId = 0
        var bestDist = Float.MAX_VALUE
        for (wp in map.waypoints) {
            val d = pos.horizontalDist(wp.pos)
            if (d < bestDist) {
                bestDist = d
                bestId = wp.id
            }
        }
        return bestId
    }

    private fun nextWaypointOnPath(startId: Int, goalId: Int): Int {
        if (startId == goalId) return goalId
        val queue = ArrayDeque<Int>()
        val parent = mutableMapOf<Int, Int>()
        queue.add(startId)
        parent[startId] = -1

        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            if (cur == goalId) break
            val wp = map.waypoints.firstOrNull { it.id == cur } ?: continue
            for (nb in wp.neighbors) {
                if (!parent.containsKey(nb)) {
                    parent[nb] = cur
                    queue.add(nb)
                }
            }
        }

        if (!parent.containsKey(goalId)) return goalId
        var step = goalId
        while (parent[step] != null && parent[step] != startId && parent[step] != -1) {
            step = parent[step]!!
        }
        return step
    }

    private fun stepPhysics(c: Combatant, dt: Float) {
        val radius = 0.38f
        val height = if (c.crouching) 1.30f else 1.78f

        val nextX = c.pos.x + c.vel.x * dt
        val nextZ = c.pos.z + c.vel.z * dt

        val (resolvedX, resolvedZ) = Math3D.resolveHorizontalCollision(
            nextX, c.pos.y, nextZ, radius, height, map.solidColliders
        )

        var nextY = c.pos.y + c.vel.y * dt
        var velY = c.vel.y - GRAVITY * dt
        val floorY = Math3D.findFloorHeight(resolvedX, c.pos.y, resolvedZ, radius, map.solidColliders)

        if (nextY <= floorY) {
            nextY = floorY
            velY = 0f
            c.grounded = true
        } else {
            c.grounded = false
        }

        c.pos = Vec3(
            resolvedX.coerceIn(-map.halfWidth + 1.8f, map.halfWidth - 1.8f),
            nextY,
            resolvedZ.coerceIn(-map.halfLength + 1.8f, map.halfLength - 1.8f)
        )
        c.vel = Vec3(c.vel.x, velY, c.vel.z)
    }

    private fun startReload(c: Combatant) {
        if (!c.alive || c.isReloading) return
        val w = c.activeWeapon
        if (w.magSize == 0) return
        if (c.currentMag() >= w.magSize || c.currentReserve() <= 0) return
        c.isReloading = true
        c.reloadTimer = w.reloadSec
        if (c.isPlayer) {
            isScoped = false
            soundPlayer.play(SoundEffect.RELOAD, 0.85f)
        }
    }

    private fun updateReload(c: Combatant, dt: Float) {
        if (!c.isReloading) return
        c.reloadTimer -= dt
        if (c.reloadTimer <= 0f) {
            c.isReloading = false
            val w = c.activeWeapon
            val needed = w.magSize - c.currentMag()
            val take = min(needed, c.currentReserve())
            c.setCurrentMag(c.currentMag() + take)
            c.setCurrentReserve(c.currentReserve() - take)
        }
    }

    private fun tryFireWeapon(shooter: Combatant, isBot: Boolean = false) {
        if (shooter.fireCooldown > 0f || shooter.isReloading) return
        val weapon = shooter.activeWeapon

        if (weapon.slot != WeaponSlot.MELEE) {
            if (shooter.currentMag() <= 0) {
                if (shooter.isPlayer) {
                    soundPlayer.play(SoundEffect.EMPTY_CLICK, 0.7f)
                }
                startReload(shooter)
                return
            }
            shooter.setCurrentMag(shooter.currentMag() - 1)
        }

        shooter.fireCooldown = weapon.fireIntervalSec
        shooter.muzzleFlashTimer = 0.065f

        val distToPlayer = shooter.pos.horizontalDist(player.pos)
        val volScale = if (shooter.isPlayer) 1.0f else (1.0f - distToPlayer / 45f).coerceIn(0.12f, 0.75f)
        soundPlayer.play(soundForWeapon(weapon), volScale)

        val eye = shooter.eyePos
        val horizSpeed = sqrt(shooter.vel.x * shooter.vel.x + shooter.vel.z * shooter.vel.z)
        val moveSpread = (horizSpeed / 5.0f).coerceIn(0f, 1f) * weapon.moveSpreadDeg
        val botPenalty = if (isBot) settings.botDifficulty.aimSpreadDeg else 0f
        val crouchBonus = if (shooter.crouching) 0.65f else 1.0f
        val scopeBonus = if (shooter.isPlayer && isScoped && weapon.hasScope) 0.15f else 1.0f
        val totalSpread = (weapon.baseSpreadDeg + moveSpread + botPenalty) * crouchBonus * scopeBonus

        var hitAny = false
        var hitHead = false

        for (pellet in 0 until weapon.pellets) {
            val spreadYaw = (rng.nextFloat() * 2f - 1f) * totalSpread
            val spreadPitch = (rng.nextFloat() * 2f - 1f) * totalSpread
            val dir = Math3D.forwardFromAngles(
                shooter.yawDeg + spreadYaw,
                shooter.pitchDeg + spreadPitch
            )

            val worldDist = map.raycastWorld(eye, dir, weapon.rangeMeters)
            var bestTarget: Combatant? = null
            var bestDist = worldDist
            var bestHeadshot = false

            for (target in combatants) {
                if (!target.alive || target.team == shooter.team) continue
                val res = Math3D.intersectRayCharacter(eye, dir, target.pos, target.crouching, bestDist)
                if (res != null && res.first < bestDist) {
                    bestDist = res.first
                    bestTarget = target
                    bestHeadshot = res.second
                }
            }

            val endPoint = eye + dir * bestDist
            if (weapon.slot != WeaponSlot.MELEE) {
                val muzzleOrigin = eye + dir * 0.6f + Math3D.rightFromYaw(shooter.yawDeg) * 0.16f + Vec3(0f, -0.10f, 0f)
                tracers += BulletTracer(muzzleOrigin, endPoint, 0f, 0.08f)
            }

            if (bestTarget != null) {
                hitAny = true
                if (bestHeadshot) hitHead = true
                applyDamage(shooter, bestTarget, weapon, bestHeadshot, endPoint)
            } else if (bestDist < weapon.rangeMeters && weapon.slot != WeaponSlot.MELEE) {
                spawnImpactParticles(endPoint, isBlood = false)
            }
        }

        if (shooter.isPlayer) {
            weaponKickBack = 1.0f
            recoilPitchOffset = (recoilPitchOffset + weapon.recoilPitchDeg).coerceAtMost(9.5f)
            recoilYawOffset = (recoilYawOffset + (rng.nextFloat() * 2f - 1f) * weapon.recoilYawDeg).coerceIn(-5f, 5f)
            shooter.pitchDeg = (shooter.pitchDeg + weapon.recoilPitchDeg * 0.55f).coerceIn(-82f, 82f)
            if (hitAny) {
                hitMarkerTimer = 0.18f
                hitMarkerHeadshot = hitHead
                soundPlayer.play(if (hitHead) SoundEffect.HEADSHOT else SoundEffect.HIT_MARKER, 0.9f)
            }
        }

        // Auto-reload player if mag hits 0
        if (shooter.isPlayer && weapon.slot != WeaponSlot.MELEE && shooter.currentMag() == 0 && shooter.currentReserve() > 0) {
            startReload(shooter)
        }
    }

    private fun applyDamage(
        attacker: Combatant,
        victim: Combatant,
        weapon: WeaponId,
        isHeadshot: Boolean,
        hitPos: Vec3
    ) {
        if (!victim.alive) return
        val mult = if (isHeadshot) weapon.headshotMultiplier else 1.0f
        var dmg = (weapon.damage * mult).toInt()

        // Armor absorption
        if (victim.armor > 0 && (!isHeadshot || victim.hasHelmet)) {
            val absorbed = (dmg * 0.35f).toInt().coerceAtMost(victim.armor)
            victim.armor -= absorbed
            dmg = (dmg - absorbed).coerceAtLeast(1)
        }

        victim.health = (victim.health - dmg).coerceAtLeast(0)
        spawnImpactParticles(hitPos, isBlood = true)

        if (victim.isPlayer) {
            damageFlashTimer = 0.35f
        }

        if (victim.health <= 0) {
            victim.alive = false
            victim.deaths++
            attacker.kills++
            if (isHeadshot) attacker.headshots++
            attacker.money = (attacker.money + 300).coerceAtMost(16000)

            if (victim.isPlayer) {
                isScoped = false
            }

            if (victim.hasBomb && bombState == BombState.CARRIED) {
                victim.hasBomb = false
                bombState = BombState.DROPPED
                bombPos = victim.pos
            }

            killFeed.add(
                0,
                KillFeedEntry(
                    id = killFeedIdSeq++,
                    killerName = attacker.name,
                    killerTeam = attacker.team,
                    victimName = victim.name,
                    victimTeam = victim.team,
                    weaponName = weapon.displayNameUz,
                    isHeadshot = isHeadshot,
                    ttl = 5.5f
                )
            )
            if (killFeed.size > 4) {
                killFeed.removeAt(killFeed.lastIndex)
            }
        }
    }

    private fun spawnImpactParticles(pos: Vec3, isBlood: Boolean) {
        val maxP = settings.graphicsQuality.maxParticles
        if (particles.size >= maxP) return
        val count = if (settings.graphicsQuality == com.example.data.GraphicsQuality.LOW) 3 else 6
        for (i in 0 until count) {
            val vx = (rng.nextFloat() * 2f - 1f) * 2.4f
            val vy = rng.nextFloat() * 2.5f + 0.5f
            val vz = (rng.nextFloat() * 2f - 1f) * 2.4f
            particles += ImpactParticle(
                pos = pos,
                vel = Vec3(vx, vy, vz),
                r = if (isBlood) 0.85f else 0.95f,
                g = if (isBlood) 0.12f else 0.78f,
                b = if (isBlood) 0.12f else 0.42f,
                age = 0f,
                duration = 0.35f,
                size = if (isBlood) 0.08f else 0.06f
            )
        }
    }

    private fun updateEffects(dt: Float) {
        val tIter = tracers.iterator()
        while (tIter.hasNext()) {
            val idx = tracers.indexOf(tIter.next())
            if (idx >= 0) break
        }
        for (i in tracers.indices.reversed()) {
            val t = tracers[i]
            val nextAge = t.age + dt
            if (nextAge >= t.duration) tracers.removeAt(i) else tracers[i] = t.copy(age = nextAge)
        }
        for (i in particles.indices.reversed()) {
            val p = particles[i]
            val nextAge = p.age + dt
            if (nextAge >= p.duration) {
                particles.removeAt(i)
            } else {
                particles[i] = p.copy(
                    pos = p.pos + p.vel * dt,
                    vel = Vec3(p.vel.x, p.vel.y - 9.8f * dt, p.vel.z),
                    age = nextAge
                )
            }
        }
    }

    private fun updateBomb(dt: Float) {
        val p = player
        // Handle player planting or defusing
        if (p.alive && isPlantDefuseHeld) {
            val site = findBombSiteFor(p.pos)
            if (p.team == Team.ATTACKERS && p.hasBomb && (bombState == BombState.CARRIED || bombState == BombState.PLANTING) && site != null) {
                bombState = BombState.PLANTING
                bombActionProgress += dt / BOMB_PLANT_DURATION
                p.vel = Vec3(0f, p.vel.y, 0f)
                if (bombActionProgress >= 1f) {
                    completePlant(p, site)
                }
            } else if (p.team == Team.DEFENDERS && bombState == BombState.PLANTED && p.pos.horizontalDist(bombPos) <= 3.3f) {
                bombActionProgress += dt / BOMB_DEFUSE_DURATION
                p.vel = Vec3(0f, p.vel.y, 0f)
                if (bombActionProgress >= 1f) {
                    completeDefuse(p)
                }
            } else {
                bombActionProgress = 0f
                if (bombState == BombState.PLANTING) bombState = BombState.CARRIED
            }
        } else {
            // Check AI bots planting / defusing!
            var botActing = false
            if (bombState == BombState.CARRIED || bombState == BombState.PLANTING) {
                val carrier = combatants.firstOrNull { !it.isPlayer && it.alive && it.hasBomb }
                val site = carrier?.let { findBombSiteFor(it.pos) }
                if (carrier != null && site != null && carrier.aiEnemyId == -1) {
                    botActing = true
                    bombState = BombState.PLANTING
                    carrier.vel = Vec3(0f, carrier.vel.y, 0f)
                    bombActionProgress += dt / BOMB_PLANT_DURATION
                    if (bombActionProgress >= 1f) {
                        completePlant(carrier, site)
                    }
                } else if (bombState == BombState.PLANTING && (!p.alive || !isPlantDefuseHeld)) {
                    bombState = BombState.CARRIED
                }
            } else if (bombState == BombState.PLANTED) {
                val defuser = combatants.firstOrNull {
                    !it.isPlayer && it.alive && it.team == Team.DEFENDERS &&
                        it.pos.horizontalDist(bombPos) <= 3.1f && it.aiEnemyId == -1
                }
                if (defuser != null) {
                    botActing = true
                    defuser.vel = Vec3(0f, defuser.vel.y, 0f)
                    bombActionProgress += dt / BOMB_DEFUSE_DURATION
                    if (bombActionProgress >= 1f) {
                        completeDefuse(defuser)
                    }
                }
            }
            if (!botActing) {
                bombActionProgress = 0f
            }
        }

        // Planted C4 countdown & accelerating beeps
        if (bombState == BombState.PLANTED) {
            bombTimer -= dt
            val beepInterval = when {
                bombTimer > 20f -> 1.0f
                bombTimer > 10f -> 0.55f
                bombTimer > 4f -> 0.28f
                else -> 0.14f
            }
            bombBeepAccumulator += dt
            if (bombBeepAccumulator >= beepInterval) {
                bombBeepAccumulator = 0f
                soundPlayer.play(SoundEffect.BOMB_BEEP, 0.75f)
            }
            if (bombTimer <= 0f) {
                bombState = BombState.EXPLODED
                soundPlayer.play(SoundEffect.BOMB_EXPLODE, 1.0f)
                endRound(
                    winner = Team.ATTACKERS,
                    banner = "BOMBA PORTLADI!",
                    subBanner = "Hujumchilar raundni yutdi"
                )
            }
        }
    }

    private fun completePlant(planter: Combatant, site: BombSite) {
        planter.hasBomb = false
        bombState = BombState.PLANTED
        bombPos = Vec3(planter.pos.x, planter.pos.y + 0.08f, planter.pos.z)
        plantedSite = site
        bombTimer = BOMB_EXPLODE_DURATION
        bombActionProgress = 0f
        planter.money = (planter.money + 300).coerceAtMost(16000)
        if (planter.isPlayer) playerPlants++
        roundBannerUz = "C4 ${site.label} NUQTASIGA O'RNATILDI!"
        roundSubBannerUz = "40 soniya ichida zararsizlantiring"
        soundPlayer.play(SoundEffect.BOMB_PLANTED, 0.95f)
    }

    private fun completeDefuse(defuser: Combatant) {
        bombState = BombState.DEFUSED
        bombActionProgress = 0f
        defuser.money = (defuser.money + 300).coerceAtMost(16000)
        if (defuser.isPlayer) playerDefuses++
        soundPlayer.play(SoundEffect.BOMB_DEFUSED, 0.95f)
        endRound(
            winner = Team.DEFENDERS,
            banner = "BOMBA ZARARSIZLANTIRILDI!",
            subBanner = "Himoyachilar raundni yutdi"
        )
    }

    private fun checkRoundWinConditions() {
        if (phase != RoundPhase.LIVE) return
        val aliveAtt = combatants.count { it.team == Team.ATTACKERS && it.alive }
        val aliveDef = combatants.count { it.team == Team.DEFENDERS && it.alive }

        if (aliveDef == 0) {
            endRound(
                winner = Team.ATTACKERS,
                banner = "HUJUMCHILAR G'OLIB!",
                subBanner = "Barcha himoyachilar yo'q qilindi"
            )
            return
        }
        if (aliveAtt == 0 && bombState != BombState.PLANTED) {
            endRound(
                winner = Team.DEFENDERS,
                banner = "HIMOYACHILAR G'OLIB!",
                subBanner = "Barcha hujumchilar yo'q qilindi"
            )
            return
        }
        if (phaseTimer <= 0f && bombState != BombState.PLANTED) {
            endRound(
                winner = Team.DEFENDERS,
                banner = "VAQT TUGADI!",
                subBanner = "Himoyachilar nuqtalarni saqlab qoldi"
            )
        }
    }

    private fun endRound(winner: Team, banner: String, subBanner: String) {
        if (phase == RoundPhase.ROUND_END || phase == RoundPhase.MATCH_END) return
        phase = RoundPhase.ROUND_END
        phaseTimer = ROUND_END_DURATION
        roundBannerUz = banner
        roundSubBannerUz = subBanner

        if (winner == Team.ATTACKERS) attackerScore++ else defenderScore++

        for (c in combatants) {
            val bonus = if (c.team == winner) 3250 else 1900
            c.money = (c.money + bonus).coerceAtMost(16000)
        }

        soundPlayer.play(
            if (winner == playerTeam) SoundEffect.ROUND_WIN else SoundEffect.ROUND_LOSE,
            0.9f
        )
    }

    fun findBombSiteFor(pos: Vec3): BombSite? {
        for (site in map.bombSites) {
            if (pos.horizontalDist(site.center) <= site.radius) return site
        }
        return null
    }

    private fun soundForWeapon(weapon: WeaponId): SoundEffect = when (weapon) {
        WeaponId.KNIFE -> SoundEffect.KNIFE_SLASH
        WeaponId.PISTOL_G18, WeaponId.PISTOL_BURGUT -> SoundEffect.FIRE_PISTOL
        WeaponId.SHOTGUN_KOBRA -> SoundEffect.FIRE_SHOTGUN
        WeaponId.RIFLE_AK74, WeaponId.RIFLE_M4 -> SoundEffect.FIRE_RIFLE
        WeaponId.SNIPER_MERGAN -> SoundEffect.FIRE_SNIPER
    }

    /**
     * Returns the combatant currently observed by the first-person camera (player if alive,
     * otherwise an alive teammate).
     */
    fun getCameraTarget(): Combatant {
        val p = player
        if (p.alive) return p
        val aliveTeam = combatants.filter { it.team == playerTeam && it.alive }
        if (aliveTeam.isEmpty()) return p
        return aliveTeam[spectateIndex % aliveTeam.size]
    }

    fun getRecoilCameraOffsets(): Pair<Float, Float> = recoilYawOffset to recoilPitchOffset
    fun getWeaponKickBack(): Float = weaponKickBack
    fun getWeaponSwitchAnim(): Float = weaponSwitchAnim

    fun buildHudState(): HudState = synchronized(lock) {
        val p = player
        val camTarget = getCameraTarget()
        val site = findBombSiteFor(p.pos)
        val canPlant = p.alive && phase == RoundPhase.LIVE && p.team == Team.ATTACKERS &&
            p.hasBomb && (bombState == BombState.CARRIED || bombState == BombState.PLANTING) && site != null
        val canDefuse = p.alive && phase == RoundPhase.LIVE && p.team == Team.DEFENDERS &&
            bombState == BombState.PLANTED && p.pos.horizontalDist(bombPos) <= 3.3f

        val actionLabel = when {
            canPlant -> if (bombState == BombState.PLANTING) "O'rnatilmoqda..." else "${site?.label} ga C4 o'rnatish"
            canDefuse -> if (bombActionProgress > 0f) "Zararsizlantirilmoqda..." else "C4 zararsizlantirish"
            else -> null
        }

        val reloadProgress = if (p.isReloading && p.activeWeapon.reloadSec > 0f) {
            (1f - p.reloadTimer / p.activeWeapon.reloadSec).coerceIn(0f, 1f)
        } else 0f

        val speed = sqrt(p.vel.x * p.vel.x + p.vel.z * p.vel.z)
        val spreadPx = 8f + speed * 2.6f + recoilPitchOffset * 2.4f

        val blips = mutableListOf<RadarBlip>()
        for (c in combatants) {
            if (!c.alive) continue
            val visible = c.team == playerTeam || map.hasLineOfSight(camTarget.eyePos, c.eyePos)
            if (visible) {
                blips += RadarBlip(c.pos.x, c.pos.z, c.team, c.isPlayer, c.yawDeg, c.hasBomb)
            }
        }

        val snapshots = combatants.map {
            CombatantSnapshot(
                id = it.id,
                name = it.name,
                team = it.team,
                isPlayer = it.isPlayer,
                alive = it.alive,
                kills = it.kills,
                deaths = it.deaths,
                money = it.money,
                weaponName = it.activeWeapon.displayNameUz
            )
        }

        HudState(
            mapId = mapId,
            playerTeam = playerTeam,
            roundNumber = roundNumber,
            roundsToWin = settings.roundsToWin,
            attackerScore = attackerScore,
            defenderScore = defenderScore,
            phase = phase,
            phaseTimerSec = max(0f, phaseTimer),
            bombState = bombState,
            bombTimerSec = max(0f, bombTimer),
            plantedSiteLabel = plantedSite?.label ?: "",
            bombWorldPos = if (bombState == BombState.PLANTED || bombState == BombState.DROPPED) bombPos else null,
            playerAlive = p.alive,
            spectatingName = if (!p.alive && camTarget.id != p.id) camTarget.name else null,
            health = p.health,
            armor = p.armor,
            money = p.money,
            activeSlot = p.activeSlot,
            activeWeapon = p.activeWeapon,
            primaryWeapon = p.primaryWeapon,
            secondaryWeapon = p.secondaryWeapon,
            magAmmo = p.currentMag(),
            reserveAmmo = p.currentReserve(),
            isReloading = p.isReloading,
            reloadProgress = reloadProgress,
            isCrouching = p.crouching,
            isScoped = isScoped && p.activeWeapon.hasScope,
            hasBomb = p.hasBomb,
            inBombSiteLabel = site?.label,
            canPlantBomb = canPlant,
            canDefuseBomb = canDefuse,
            actionProgress = bombActionProgress,
            actionLabelUz = actionLabel,
            crosshairSpreadPx = spreadPx,
            hitMarkerTimer = hitMarkerTimer,
            hitMarkerHeadshot = hitMarkerHeadshot,
            damageFlashTimer = damageFlashTimer,
            killFeed = killFeed.toList(),
            roundBannerUz = roundBannerUz,
            roundSubBannerUz = roundSubBannerUz,
            winnerTeam = winnerTeam,
            combatants = snapshots,
            radarBlips = blips,
            aliveAttackers = combatants.count { it.team == Team.ATTACKERS && it.alive },
            aliveDefenders = combatants.count { it.team == Team.DEFENDERS && it.alive },
            canBuy = canPlayerBuy(),
            playerKills = p.kills,
            playerDeaths = p.deaths,
            playerHeadshots = p.headshots,
            playerPlants = playerPlants,
            playerDefuses = playerDefuses,
            fps = currentFps
        )
    }

    companion object {
        const val BUY_FREEZE_DURATION = 5.0f
        const val LIVE_ROUND_DURATION = 105.0f
        const val BOMB_PLANT_DURATION = 2.8f
        const val BOMB_DEFUSE_DURATION = 4.6f
        const val BOMB_EXPLODE_DURATION = 40.0f
        const val ROUND_END_DURATION = 3.2f
        const val GRAVITY = 21.0f
        const val JUMP_VELOCITY = 7.4f
    }
}
