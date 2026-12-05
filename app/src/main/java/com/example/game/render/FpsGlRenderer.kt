package com.example.game.render

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.Team
import com.example.data.WeaponId
import com.example.game.map.SurfaceMaterial
import com.example.game.math.Math3D
import com.example.game.math.Vec3
import com.example.game.simulation.BombState
import com.example.game.simulation.Combatant
import com.example.game.simulation.MatchEngine
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class FpsGlRenderer(
    @Volatile var engine: MatchEngine,
    private val onHudTick: () -> Unit
) : GLSurfaceView.Renderer {

    private var programId = 0
    private var aPos = 0
    private var aNormal = 0
    private var aUv = 0
    private var aColor = 0

    private var uMvpMatrix = 0
    private var uModelMatrix = 0
    private var uTex = 0
    private var uColorTint = 0
    private var uSunDir = 0
    private var uSunColor = 0
    private var uAmbientColor = 0
    private var uFogColor = 0
    private var uFogDensity = 0
    private var uCamPos = 0
    private var uFlashPos = 0
    private var uFlashIntensity = 0
    private var uIsUnlit = 0

    private var textures: Map<SurfaceMaterial, Int> = emptyMap()
    private var whiteTextureId = 0
    private var mapBatches: List<MeshBatch> = emptyList()
    private var loadedMapId: com.example.data.MapId? = null
    private var unitCube: MeshBatch? = null
    private var skyQuad: FloatBuffer? = null

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val identityMatrix = FloatArray(16).apply { Matrix.setIdentityM(this, 0) }

    private var viewportWidth = 1280
    private var viewportHeight = 720
    private var lastFrameNanos = System.nanoTime()
    private var hudAccumSec = 0f
    private var fpsAccumSec = 0f
    private var fpsFrameCount = 0
    private var smoothEyeY = 1.58f

    @Volatile var paused: Boolean = false

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        programId = createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        aPos = GLES20.glGetAttribLocation(programId, "aPos")
        aNormal = GLES20.glGetAttribLocation(programId, "aNormal")
        aUv = GLES20.glGetAttribLocation(programId, "aUv")
        aColor = GLES20.glGetAttribLocation(programId, "aColor")

        uMvpMatrix = GLES20.glGetUniformLocation(programId, "uMvpMatrix")
        uModelMatrix = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uTex = GLES20.glGetUniformLocation(programId, "uTex")
        uColorTint = GLES20.glGetUniformLocation(programId, "uColorTint")
        uSunDir = GLES20.glGetUniformLocation(programId, "uSunDir")
        uSunColor = GLES20.glGetUniformLocation(programId, "uSunColor")
        uAmbientColor = GLES20.glGetUniformLocation(programId, "uAmbientColor")
        uFogColor = GLES20.glGetUniformLocation(programId, "uFogColor")
        uFogDensity = GLES20.glGetUniformLocation(programId, "uFogDensity")
        uCamPos = GLES20.glGetUniformLocation(programId, "uCamPos")
        uFlashPos = GLES20.glGetUniformLocation(programId, "uFlashPos")
        uFlashIntensity = GLES20.glGetUniformLocation(programId, "uFlashIntensity")
        uIsUnlit = GLES20.glGetUniformLocation(programId, "uIsUnlit")

        textures = ProceduralTextures.createAllMaterialTextures()
        whiteTextureId = ProceduralTextures.createSolidWhiteTexture()
        unitCube = MeshBuilder.buildUnitCube()
        loadedMapId = null
        lastFrameNanos = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = width.coerceAtLeast(1)
        viewportHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewportWidth, viewportHeight)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val rawDt = ((now - lastFrameNanos) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
        lastFrameNanos = now

        val eng = engine
        fpsAccumSec += rawDt
        fpsFrameCount++
        if (fpsAccumSec >= 0.5f) {
            eng.currentFps = (fpsFrameCount / fpsAccumSec).toInt().coerceIn(1, 240)
            fpsAccumSec = 0f
            fpsFrameCount = 0
        }

        if (!paused) {
            eng.tick(rawDt)
        }

        hudAccumSec += rawDt
        if (hudAccumSec >= 0.04f) { // ~25 Hz Compose HUD refresh
            hudAccumSec = 0f
            onHudTick()
        }

        ensureMapLoaded(eng)
        renderScene(eng, rawDt)
    }

    private fun ensureMapLoaded(eng: MatchEngine) {
        if (loadedMapId != eng.mapId) {
            mapBatches = MeshBuilder.buildMapBatches(eng.map)
            loadedMapId = eng.mapId
            skyQuad = buildSkyBuffer(eng.map.skyTopColor, eng.map.skyBottomColor)
        }
    }

    private fun renderScene(eng: MatchEngine, dt: Float) {
        val map = eng.map
        GLES20.glClearColor(map.fogColor.x, map.fogColor.y, map.fogColor.z, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        GLES20.glUseProgram(programId)

        // Draw gradient sky background quad in clip space
        drawSkyQuad()

        synchronized(eng.lock) {
            val camTarget = eng.getCameraTarget()
            val targetEyeY = camTarget.pos.y + camTarget.eyeHeight
            smoothEyeY = Math3D.lerp(smoothEyeY, targetEyeY, dt * 16f)

            val bobOffset = if (camTarget.grounded) {
                sin(camTarget.walkPhase) * 0.032f
            } else 0f

            val camPos = Vec3(camTarget.pos.x, smoothEyeY + bobOffset, camTarget.pos.z)
            val (recoilYaw, recoilPitch) = if (camTarget.isPlayer) eng.getRecoilCameraOffsets() else 0f to 0f
            val lookDir = Math3D.forwardFromAngles(
                camTarget.yawDeg + recoilYaw,
                (camTarget.pitchDeg + recoilPitch * 0.35f).coerceIn(-85f, 85f)
            )
            val lookAt = camPos + lookDir

            val fov = if (camTarget.isPlayer && eng.isScoped && camTarget.activeWeapon.hasScope) 24f else 72f
            val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
            Matrix.perspectiveM(projMatrix, 0, fov, aspect, 0.08f, 190f)
            Matrix.setLookAtM(
                viewMatrix, 0,
                camPos.x, camPos.y, camPos.z,
                lookAt.x, lookAt.y, lookAt.z,
                0f, 1f, 0f
            )
            Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

            // Lighting & fog uniforms
            GLES20.glUniform3f(uSunDir, map.sunDirection.x, map.sunDirection.y, map.sunDirection.z)
            GLES20.glUniform3f(uSunColor, map.sunColor.x, map.sunColor.y, map.sunColor.z)
            GLES20.glUniform3f(uAmbientColor, map.ambientColor.x, map.ambientColor.y, map.ambientColor.z)
            GLES20.glUniform3f(uFogColor, map.fogColor.x, map.fogColor.y, map.fogColor.z)
            GLES20.glUniform1f(uFogDensity, map.fogDensity)
            GLES20.glUniform3f(uCamPos, camPos.x, camPos.y, camPos.z)

            // Dynamic muzzle flash light
            val flashPower = if (eng.settings.graphicsQuality.dynamicFlashEnabled && camTarget.muzzleFlashTimer > 0f) {
                (camTarget.muzzleFlashTimer / 0.065f) * 1.4f
            } else 0f
            val flashPos = camPos + lookDir * 0.8f
            GLES20.glUniform3f(uFlashPos, flashPos.x, flashPos.y, flashPos.z)
            GLES20.glUniform1f(uFlashIntensity, flashPower)
            GLES20.glUniform1f(uIsUnlit, 0f)

            // 1. Draw static map geometry
            GLES20.glUniformMatrix4fv(uModelMatrix, 1, false, identityMatrix, 0)
            GLES20.glUniformMatrix4fv(uMvpMatrix, 1, false, vpMatrix, 0)
            GLES20.glUniform4f(uColorTint, 1f, 1f, 1f, 1f)

            for (batch in mapBatches) {
                val texId = textures[batch.material] ?: whiteTextureId
                GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
                GLES20.glUniform1i(uTex, 0)
                drawBatch(batch)
            }

            // 2. Bind white texture for characters, C4, tracers, particles, and viewmodel
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, whiteTextureId)
            GLES20.glUniform1i(uTex, 0)

            // Draw all other alive combatants
            for (c in eng.combatants) {
                if (!c.alive || c.id == camTarget.id) continue
                drawCharacter(c)
            }

            // Draw C4 if planted or dropped
            if (eng.bombState == BombState.PLANTED || eng.bombState == BombState.DROPPED) {
                drawBombProp(eng.bombPos, eng.bombState == BombState.PLANTED, eng.bombTimer)
            }

            // Draw tracers & particles (unlit bright)
            GLES20.glUniform1f(uIsUnlit, 1f)
            for (tracer in eng.tracers) {
                drawTracer(tracer.start, tracer.end)
            }
            for (pt in eng.particles) {
                drawCube(pt.pos.x, pt.pos.y, pt.pos.z, pt.size, pt.size, pt.size, 0f, pt.r, pt.g, pt.b)
            }
            GLES20.glUniform1f(uIsUnlit, 0f)

            // 3. Draw 3D First-Person Weapon Viewmodel (unless scoped in with sniper)
            if (camTarget.alive && !(camTarget.isPlayer && eng.isScoped && camTarget.activeWeapon.hasScope)) {
                drawViewModel(eng, camTarget)
            }
        }
    }

    private fun drawSkyQuad() {
        val sq = skyQuad ?: return
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(false)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, whiteTextureId)
        GLES20.glUniform1i(uTex, 0)
        GLES20.glUniform1f(uIsUnlit, 1f)
        GLES20.glUniform1f(uFogDensity, 0f)
        GLES20.glUniformMatrix4fv(uModelMatrix, 1, false, identityMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvpMatrix, 1, false, identityMatrix, 0)
        GLES20.glUniform4f(uColorTint, 1f, 1f, 1f, 1f)

        bindVertexAttributes(sq)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6)
        disableVertexAttributes()

        GLES20.glDepthMask(true)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun drawCharacter(c: Combatant) {
        val isAttacker = c.team == Team.ATTACKERS
        val vestR = if (isAttacker) 0.78f else 0.16f
        val vestG = if (isAttacker) 0.44f else 0.48f
        val vestB = if (isAttacker) 0.14f else 0.66f

        val clothR = if (isAttacker) 0.38f else 0.14f
        val clothG = if (isAttacker) 0.34f else 0.20f
        val clothB = if (isAttacker) 0.26f else 0.28f

        val crouchScale = if (c.crouching) 0.72f else 1.0f
        val legSwing = sin(c.walkPhase) * 0.18f
        val yaw = -c.yawDeg // Rotate local -Z forward to match world yaw

        val rad = c.yawDeg * Math3D.DEG_TO_RAD
        val rightX = cos(rad)
        val rightZ = sin(rad)
        val fwdX = sin(rad)
        val fwdZ = -cos(rad)

        // Legs
        val legH = 0.72f * crouchScale
        drawCube(
            c.pos.x - rightX * 0.14f + fwdX * legSwing,
            c.pos.y + legH * 0.5f,
            c.pos.z - rightZ * 0.14f + fwdZ * legSwing,
            0.20f, legH, 0.22f, yaw, clothR * 0.8f, clothG * 0.8f, clothB * 0.8f
        )
        drawCube(
            c.pos.x + rightX * 0.14f - fwdX * legSwing,
            c.pos.y + legH * 0.5f,
            c.pos.z + rightZ * 0.14f - fwdZ * legSwing,
            0.20f, legH, 0.22f, yaw, clothR * 0.8f, clothG * 0.8f, clothB * 0.8f
        )

        // Torso / Tactical Vest
        val torsoH = 0.62f * crouchScale
        val torsoY = c.pos.y + legH + torsoH * 0.5f
        drawCube(c.pos.x, torsoY, c.pos.z, 0.48f, torsoH, 0.28f, yaw, vestR, vestG, vestB)

        // Arms
        drawCube(
            c.pos.x - rightX * 0.31f,
            torsoY + 0.04f,
            c.pos.z - rightZ * 0.31f,
            0.14f, torsoH * 0.85f, 0.16f, yaw, clothR, clothG, clothB
        )
        drawCube(
            c.pos.x + rightX * 0.31f + fwdX * 0.12f,
            torsoY + 0.06f,
            c.pos.z + rightZ * 0.31f + fwdZ * 0.12f,
            0.14f, 0.16f, 0.42f, yaw, clothR, clothG, clothB
        )

        // Head + Helmet
        val headY = c.pos.y + legH + torsoH + 0.17f
        drawCube(c.pos.x, headY, c.pos.z, 0.26f, 0.28f, 0.26f, yaw, 0.86f, 0.72f, 0.60f)
        drawCube(
            c.pos.x, headY + 0.08f, c.pos.z,
            0.29f, 0.16f, 0.29f, yaw,
            if (isAttacker) 0.26f else 0.15f,
            if (isAttacker) 0.24f else 0.24f,
            if (isAttacker) 0.20f else 0.32f
        )

        // Held Weapon barrel
        val gunLen = if (c.activeWeapon == WeaponId.SNIPER_MERGAN) 0.85f else 0.56f
        drawCube(
            c.pos.x + rightX * 0.24f + fwdX * 0.42f,
            torsoY + 0.12f,
            c.pos.z + rightZ * 0.24f + fwdZ * 0.42f,
            0.07f, 0.10f, gunLen, yaw, 0.18f, 0.19f, 0.22f
        )

        // C4 backpack if carrying bomb
        if (c.hasBomb) {
            drawCube(
                c.pos.x - fwdX * 0.20f,
                torsoY,
                c.pos.z - fwdZ * 0.20f,
                0.28f, 0.34f, 0.14f, yaw, 0.88f, 0.18f, 0.15f
            )
        }
    }

    private fun drawBombProp(pos: Vec3, planted: Boolean, timer: Float) {
        drawCube(pos.x, pos.y + 0.08f, pos.z, 0.36f, 0.14f, 0.24f, 22f, 0.22f, 0.24f, 0.22f)
        val blink = if (planted) ((sin(timer * 14f) + 1f) * 0.5f > 0.4f) else true
        if (blink) {
            GLES20.glUniform1f(uIsUnlit, 1f)
            drawCube(pos.x, pos.y + 0.17f, pos.z, 0.09f, 0.05f, 0.09f, 22f, 1.0f, 0.15f, 0.12f)
            GLES20.glUniform1f(uIsUnlit, 0f)
        }
    }

    private fun drawTracer(start: Vec3, end: Vec3) {
        val mid = (start + end) * 0.5f
        val delta = end - start
        val len = delta.length().coerceAtMost(40f)
        val yaw = kotlin.math.atan2(delta.x, -delta.z) * Math3D.RAD_TO_DEG
        drawCube(mid.x, mid.y, mid.z, 0.025f, 0.025f, len, -yaw, 1.0f, 0.88f, 0.45f)
    }

    private fun drawCube(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        yawDeg: Float,
        r: Float, g: Float, b: Float
    ) {
        val cube = unitCube ?: return
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniform4f(uColorTint, r, g, b, 1f)
        drawBatch(cube)
    }

    private fun drawViewModel(eng: MatchEngine, camTarget: Combatant) {
        val cube = unitCube ?: return
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT)

        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 56f, aspect, 0.02f, 10f)
        Matrix.setIdentityM(viewMatrix, 0)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        GLES20.glUniform1f(uFogDensity, 0f)
        GLES20.glUniform3f(uCamPos, 0f, 0f, 0f)

        val kick = if (camTarget.isPlayer) eng.getWeaponKickBack() else 0f
        val switchDrop = if (camTarget.isPlayer) eng.getWeaponSwitchAnim() * 0.25f else 0f
        val reloadTilt = if (camTarget.isReloading) -32f else 0f
        val walkBobX = sin(camTarget.walkPhase * 0.5f) * 0.015f
        val walkBobY = kotlin.math.abs(cos(camTarget.walkPhase * 0.5f)) * 0.014f

        val baseX = 0.24f + walkBobX
        val baseY = -0.22f - walkBobY - switchDrop - (if (camTarget.isReloading) 0.08f else 0f)
        val baseZ = -0.45f + kick * 0.09f
        val pitchKick = kick * 6.5f + reloadTilt

        fun drawPart(
            ox: Float, oy: Float, oz: Float,
            sx: Float, sy: Float, sz: Float,
            r: Float, g: Float, b: Float
        ) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, baseX, baseY, baseZ)
            Matrix.rotateM(modelMatrix, 0, pitchKick, 1f, 0f, 0f)
            Matrix.rotateM(modelMatrix, 0, -4f, 0f, 1f, 0f)
            Matrix.translateM(modelMatrix, 0, ox, oy, oz)
            Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
            Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
            GLES20.glUniformMatrix4fv(uModelMatrix, 1, false, modelMatrix, 0)
            GLES20.glUniformMatrix4fv(uMvpMatrix, 1, false, mvpMatrix, 0)
            GLES20.glUniform4f(uColorTint, r, g, b, 1f)
            drawBatch(cube)
        }

        // Gloved right hand / forearm
        drawPart(0.03f, -0.07f, 0.22f, 0.08f, 0.08f, 0.30f, 0.22f, 0.24f, 0.27f)

        when (camTarget.activeWeapon) {
            WeaponId.KNIFE -> {
                drawPart(0f, 0f, 0.02f, 0.035f, 0.045f, 0.14f, 0.20f, 0.20f, 0.22f) // Handle
                drawPart(0f, 0.01f, -0.14f, 0.016f, 0.042f, 0.22f, 0.78f, 0.82f, 0.86f) // Blade
            }
            WeaponId.PISTOL_G18, WeaponId.PISTOL_BURGUT -> {
                val isDeagle = camTarget.activeWeapon == WeaponId.PISTOL_BURGUT
                val slideR = if (isDeagle) 0.72f else 0.22f
                val slideG = if (isDeagle) 0.74f else 0.24f
                val slideB = if (isDeagle) 0.78f else 0.27f
                drawPart(0f, 0.03f, -0.04f, 0.042f, 0.052f, if (isDeagle) 0.28f else 0.22f, slideR, slideG, slideB)
                drawPart(0f, -0.04f, 0.05f, 0.038f, 0.11f, 0.055f, 0.14f, 0.14f, 0.16f)
            }
            WeaponId.SHOTGUN_KOBRA -> {
                drawPart(0f, 0.02f, -0.05f, 0.06f, 0.075f, 0.34f, 0.24f, 0.26f, 0.29f)
                drawPart(0f, 0.04f, -0.34f, 0.032f, 0.032f, 0.36f, 0.18f, 0.19f, 0.22f)
                drawPart(0f, -0.01f, -0.25f, 0.048f, 0.045f, 0.18f, 0.56f, 0.34f, 0.18f) // Wood pump
            }
            WeaponId.RIFLE_AK74 -> {
                drawPart(0f, 0.02f, -0.04f, 0.055f, 0.075f, 0.36f, 0.20f, 0.21f, 0.24f) // Receiver
                drawPart(0f, 0.035f, -0.34f, 0.026f, 0.026f, 0.32f, 0.16f, 0.17f, 0.19f) // Barrel
                drawPart(0f, 0.01f, -0.20f, 0.052f, 0.058f, 0.18f, 0.58f, 0.34f, 0.16f) // Wood handguard
                drawPart(0f, -0.09f, -0.06f, 0.038f, 0.14f, 0.06f, 0.68f, 0.38f, 0.15f) // Bakelite mag
            }
            WeaponId.RIFLE_M4 -> {
                drawPart(0f, 0.02f, -0.04f, 0.055f, 0.075f, 0.38f, 0.20f, 0.24f, 0.29f) // Receiver
                drawPart(0f, 0.035f, -0.35f, 0.026f, 0.026f, 0.32f, 0.14f, 0.16f, 0.20f) // Barrel
                drawPart(0f, 0.078f, -0.04f, 0.036f, 0.042f, 0.12f, 0.12f, 0.15f, 0.18f) // Holo sight
                drawPart(0f, -0.085f, -0.06f, 0.036f, 0.13f, 0.055f, 0.18f, 0.20f, 0.24f) // Mag
            }
            WeaponId.SNIPER_MERGAN -> {
                drawPart(0f, 0.01f, -0.05f, 0.058f, 0.078f, 0.42f, 0.22f, 0.32f, 0.24f) // Olive chassis
                drawPart(0f, 0.035f, -0.44f, 0.024f, 0.024f, 0.48f, 0.15f, 0.16f, 0.18f) // Long barrel
                drawPart(0f, 0.088f, -0.08f, 0.046f, 0.046f, 0.26f, 0.12f, 0.13f, 0.15f) // Scope tube
            }
        }

        // Muzzle flash burst
        if (camTarget.muzzleFlashTimer > 0f && camTarget.activeWeapon != WeaponId.KNIFE) {
            GLES20.glUniform1f(uIsUnlit, 1f)
            drawPart(0f, 0.04f, -0.52f, 0.12f, 0.12f, 0.12f, 1.0f, 0.85f, 0.32f)
            GLES20.glUniform1f(uIsUnlit, 0f)
        }
    }

    private fun drawBatch(batch: MeshBatch) {
        bindVertexAttributes(batch.buffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, batch.vertexCount)
        disableVertexAttributes()
    }

    private fun bindVertexAttributes(buf: FloatBuffer) {
        val stride = MeshBuilder.FLOATS_PER_VERTEX * 4
        buf.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, stride, buf)

        buf.position(3)
        GLES20.glEnableVertexAttribArray(aNormal)
        GLES20.glVertexAttribPointer(aNormal, 3, GLES20.GL_FLOAT, false, stride, buf)

        buf.position(6)
        GLES20.glEnableVertexAttribArray(aUv)
        GLES20.glVertexAttribPointer(aUv, 2, GLES20.GL_FLOAT, false, stride, buf)

        buf.position(8)
        GLES20.glEnableVertexAttribArray(aColor)
        GLES20.glVertexAttribPointer(aColor, 3, GLES20.GL_FLOAT, false, stride, buf)
    }

    private fun disableVertexAttributes() {
        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aNormal)
        GLES20.glDisableVertexAttribArray(aUv)
        GLES20.glDisableVertexAttribArray(aColor)
    }

    private fun buildSkyBuffer(top: Vec3, bottom: Vec3): FloatBuffer {
        val data = floatArrayOf(
            // Tri 1
            -1f, -1f, 0.999f, 0f, 0f, 1f, 0f, 0f, bottom.x, bottom.y, bottom.z,
            1f, -1f, 0.999f, 0f, 0f, 1f, 1f, 0f, bottom.x, bottom.y, bottom.z,
            1f, 1f, 0.999f, 0f, 0f, 1f, 1f, 1f, top.x, top.y, top.z,
            // Tri 2
            -1f, -1f, 0.999f, 0f, 0f, 1f, 0f, 0f, bottom.x, bottom.y, bottom.z,
            1f, 1f, 0.999f, 0f, 0f, 1f, 1f, 1f, top.x, top.y, top.z,
            -1f, 1f, 0.999f, 0f, 0f, 1f, 0f, 1f, top.x, top.y, top.z
        )
        val bb = ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder())
        return bb.asFloatBuffer().apply {
            put(data)
            position(0)
        }
    }

    private fun createProgram(vsSource: String, fsSource: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSource)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSource)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)
        return prog
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPos;
            attribute vec3 aNormal;
            attribute vec2 aUv;
            attribute vec3 aColor;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            varying vec2 vUv;
            varying vec3 vColor;
            void main() {
                vec4 wp = uModelMatrix * vec4(aPos, 1.0);
                vWorldPos = wp.xyz;
                vNormal = normalize(mat3(uModelMatrix) * aNormal);
                vUv = aUv;
                vColor = aColor;
                gl_Position = uMvpMatrix * vec4(aPos, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform sampler2D uTex;
            uniform vec4 uColorTint;
            uniform vec3 uSunDir;
            uniform vec3 uSunColor;
            uniform vec3 uAmbientColor;
            uniform vec3 uFogColor;
            uniform float uFogDensity;
            uniform vec3 uCamPos;
            uniform vec3 uFlashPos;
            uniform float uFlashIntensity;
            uniform float uIsUnlit;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            varying vec2 vUv;
            varying vec3 vColor;
            void main() {
                vec4 texel = texture2D(uTex, vUv);
                vec3 base = texel.rgb * vColor * uColorTint.rgb;
                if (uIsUnlit > 0.5) {
                    gl_FragColor = vec4(base, uColorTint.a);
                    return;
                }
                vec3 n = normalize(vNormal);
                float ndl = max(dot(n, normalize(uSunDir)), 0.0);
                float hemi = 0.5 + 0.5 * n.y;
                vec3 light = uAmbientColor * (0.75 + 0.35 * hemi) + uSunColor * ndl;
                if (uFlashIntensity > 0.01) {
                    float dFlash = length(uFlashPos - vWorldPos);
                    float att = 1.0 / (1.0 + 0.14 * dFlash * dFlash);
                    light += vec3(1.0, 0.78, 0.35) * (uFlashIntensity * att);
                }
                vec3 lit = base * light;
                float dist = length(uCamPos - vWorldPos);
                float fogFactor = 1.0 - exp(-pow(dist * uFogDensity, 1.6));
                vec3 finalColor = mix(lit, uFogColor, clamp(fogFactor, 0.0, 0.92));
                gl_FragColor = vec4(finalColor, uColorTint.a);
            }
        """
    }
}
