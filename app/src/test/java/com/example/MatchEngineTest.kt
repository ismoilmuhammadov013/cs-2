package com.example

import com.example.data.BotDifficulty
import com.example.data.GameSettings
import com.example.data.MapId
import com.example.data.Team
import com.example.data.WeaponId
import com.example.data.WeaponSlot
import com.example.game.audio.NoOpSoundPlayer
import com.example.game.map.MapCatalog
import com.example.game.simulation.BombState
import com.example.game.simulation.MatchEngine
import com.example.game.simulation.RoundPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MatchEngineTest {

    @Test
    fun `5v5 initialization spawns 5 attackers and 5 defenders on all maps`() {
        for (mapId in MapId.entries) {
            val engine = MatchEngine(
                mapId = mapId,
                playerTeam = Team.ATTACKERS,
                settings = GameSettings(botDifficulty = BotDifficulty.NORMAL),
                soundPlayer = NoOpSoundPlayer,
                rng = Random(123)
            )
            assertEquals(10, engine.combatants.size)
            assertEquals(5, engine.combatants.count { it.team == Team.ATTACKERS })
            assertEquals(5, engine.combatants.count { it.team == Team.DEFENDERS })
            assertTrue(engine.player.alive)
            assertEquals(100, engine.player.health)
            assertEquals(800, engine.player.money)
            assertNotNull(MapCatalog.getMap(mapId).bombSites.firstOrNull { it.label == "A" })
            assertNotNull(MapCatalog.getMap(mapId).bombSites.firstOrNull { it.label == "B" })
        }
    }

    @Test
    fun `buying weapons and armor deducts money and equips correctly`() {
        val engine = MatchEngine(
            mapId = MapId.DESERT_FORTRESS,
            playerTeam = Team.ATTACKERS,
            settings = GameSettings(),
            soundPlayer = NoOpSoundPlayer,
            rng = Random(42)
        )
        assertTrue(engine.buyWeapon(WeaponId.PISTOL_BURGUT))
        assertEquals(100, engine.player.money)
        assertEquals(WeaponId.PISTOL_BURGUT, engine.player.secondaryWeapon)
        assertFalse(engine.buyWeapon(WeaponId.RIFLE_AK74)) // Not enough money

        // Give player cash and buy AK-74M + armor
        engine.player.money = 5000
        assertTrue(engine.buyWeapon(WeaponId.RIFLE_AK74))
        assertEquals(WeaponSlot.PRIMARY, engine.player.activeSlot)
        assertEquals(WeaponId.RIFLE_AK74, engine.player.activeWeapon)
        assertTrue(engine.buyArmor(true))
        assertEquals(100, engine.player.armor)
        assertTrue(engine.player.hasHelmet)
    }

    @Test
    fun `firing weapon reduces magazine and reload restores from reserve`() {
        val engine = MatchEngine(
            mapId = MapId.INDUSTRIAL_PLANT,
            playerTeam = Team.DEFENDERS,
            settings = GameSettings(),
            soundPlayer = NoOpSoundPlayer,
            rng = Random(9)
        )
        engine.skipFreezePhase()
        repeat(5) { engine.tick(0.03f) }
        assertEquals(RoundPhase.LIVE, engine.phase)

        val initialMag = engine.player.currentMag()
        engine.queueSingleFire()
        engine.tick(0.02f)
        assertEquals(initialMag - 1, engine.player.currentMag())

        engine.triggerReload()
        assertTrue(engine.player.isReloading)
        // Advance past pistol reload time
        repeat(60) { engine.tick(0.03f) }
        assertFalse(engine.player.isReloading)
        assertEquals(initialMag, engine.player.currentMag())
    }

    @Test
    fun `planting and defusing C4 transitions bomb state and awards round victory`() {
        val engine = MatchEngine(
            mapId = MapId.DESERT_FORTRESS,
            playerTeam = Team.ATTACKERS,
            settings = GameSettings(roundsToWin = 5),
            soundPlayer = NoOpSoundPlayer,
            rng = Random(7)
        )
        engine.skipFreezePhase()
        repeat(4) { engine.tick(0.03f) }

        // Place player on Site A with C4
        val siteA = engine.map.bombSites.first { it.label == "A" }
        engine.player.hasBomb = true
        engine.player.pos = siteA.center
        engine.isPlantDefuseHeld = true

        // Hold for plant duration (~2.8s)
        repeat(100) { engine.tick(0.035f) }
        engine.isPlantDefuseHeld = false
        assertEquals(BombState.PLANTED, engine.bombState)
        assertEquals(1, engine.playerPlants)

        // Advance 40 seconds without defuse -> Attackers win round by explosion
        for (i in 0 until 1000) {
            // Keep defenders away from bomb for explosion test
            engine.combatants.filter { it.team == Team.DEFENDERS }.forEach {
                it.pos = engine.map.defenderSpawns.first()
            }
            engine.tick(0.045f)
            if (engine.phase == RoundPhase.ROUND_END) break
        }
        assertEquals(1, engine.attackerScore)
        assertEquals(BombState.EXPLODED, engine.bombState)
    }

    @Test
    fun `bot combat simulation progresses without crashes across full ticks`() {
        val engine = MatchEngine(
            mapId = MapId.ANCIENT_CITY,
            playerTeam = Team.DEFENDERS,
            settings = GameSettings(botDifficulty = BotDifficulty.HARD),
            soundPlayer = NoOpSoundPlayer,
            rng = Random(99)
        )
        engine.skipFreezePhase()
        repeat(300) {
            engine.tick(0.04f)
        }
        val hud = engine.buildHudState()
        assertEquals(10, hud.combatants.size)
        assertTrue(hud.radarBlips.isNotEmpty())
    }

    @Test
    fun `defender defusing planted C4 wins round and full match can reach MATCH_END`() {
        val engine = MatchEngine(
            mapId = MapId.INDUSTRIAL_PLANT,
            playerTeam = Team.DEFENDERS,
            settings = GameSettings(roundsToWin = 1),
            soundPlayer = NoOpSoundPlayer,
            rng = Random(15)
        )
        engine.skipFreezePhase()
        repeat(4) { engine.tick(0.03f) }

        // Have an attacker plant C4 on Site A
        val siteA = engine.map.bombSites.first { it.label == "A" }
        val attacker = engine.combatants.first { it.team == Team.ATTACKERS }
        engine.combatants.filter { it.team == Team.ATTACKERS }.forEach { it.hasBomb = false }
        attacker.hasBomb = true
        attacker.pos = siteA.center
        for (i in 0 until 100) {
            attacker.pos = siteA.center
            attacker.aiEnemyId = -1
            engine.combatants.filter { it.team == Team.DEFENDERS }.forEach {
                it.pos = engine.map.defenderSpawns.first()
            }
            engine.tick(0.035f)
            if (engine.bombState == BombState.PLANTED) break
        }
        assertEquals(BombState.PLANTED, engine.bombState)

        // Now place defending player on bomb and hold defuse (~4.6s)
        engine.player.pos = engine.bombPos
        engine.isPlantDefuseHeld = true
        for (i in 0 until 150) {
            // Keep attackers away during defuse
            engine.combatants.filter { it.team == Team.ATTACKERS }.forEach {
                it.pos = engine.map.attackerSpawns.first()
            }
            engine.tick(0.035f)
            if (engine.bombState == BombState.DEFUSED) break
        }
        engine.isPlantDefuseHeld = false
        assertEquals(BombState.DEFUSED, engine.bombState)
        assertEquals(1, engine.defenderScore)
        assertEquals(1, engine.playerDefuses)

        // Advance round end banner -> MATCH_END
        repeat(100) { engine.tick(0.04f) }
        assertEquals(RoundPhase.MATCH_END, engine.phase)
        assertEquals(Team.DEFENDERS, engine.winnerTeam)
    }
}
