package com.example.game.math

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float = 0f, val y: Float = 0f, val z: Float = 0f) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)

    fun lengthSq(): Float = x * x + y * y + z * z
    fun length(): Float = sqrt(lengthSq())
    fun horizontalDist(o: Vec3): Float {
        val dx = x - o.x
        val dz = z - o.z
        return sqrt(dx * dx + dz * dz)
    }

    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-6f) Vec3(x / len, y / len, z / len) else Vec3(0f, 0f, 1f)
    }

    fun dot(o: Vec3): Float = x * o.x + y * o.y + z * o.z

    fun cross(o: Vec3) = Vec3(
        y * o.z - z * o.y,
        z * o.x - x * o.z,
        x * o.y - y * o.x
    )

    companion object {
        val ZERO = Vec3(0f, 0f, 0f)
    }
}

data class Aabb(
    val minX: Float,
    val minY: Float,
    val minZ: Float,
    val maxX: Float,
    val maxY: Float,
    val maxZ: Float
) {
    fun containsXZ(x: Float, z: Float, margin: Float = 0f): Boolean =
        x >= minX - margin && x <= maxX + margin && z >= minZ - margin && z <= maxZ + margin

    fun overlapsVertical(yBottom: Float, yTop: Float): Boolean =
        yTop > minY + 0.02f && yBottom < maxY - 0.02f
}

object Math3D {
    const val DEG_TO_RAD = (PI / 180.0).toFloat()
    const val RAD_TO_DEG = (180.0 / PI).toFloat()

    /**
     * Forward vector where yaw = 0 looks along -Z, yaw = 90 looks along +X.
     */
    fun forwardFromAngles(yawDeg: Float, pitchDeg: Float): Vec3 {
        val yawRad = yawDeg * DEG_TO_RAD
        val pitchRad = pitchDeg * DEG_TO_RAD
        val cosP = cos(pitchRad)
        return Vec3(
            x = sin(yawRad) * cosP,
            y = sin(pitchRad),
            z = -cos(yawRad) * cosP
        ).normalized()
    }

    fun rightFromYaw(yawDeg: Float): Vec3 {
        val yawRad = yawDeg * DEG_TO_RAD
        return Vec3(cos(yawRad), 0f, sin(yawRad))
    }

    fun forwardFlatFromYaw(yawDeg: Float): Vec3 {
        val yawRad = yawDeg * DEG_TO_RAD
        return Vec3(sin(yawRad), 0f, -cos(yawRad))
    }

    fun normalizeAngleDeg(deg: Float): Float {
        var a = deg % 360f
        if (a > 180f) a -= 360f
        if (a < -180f) a += 360f
        return a
    }

    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)

    fun lerpAngleDeg(from: Float, to: Float, t: Float): Float {
        val diff = normalizeAngleDeg(to - from)
        return from + diff * t.coerceIn(0f, 1f)
    }

    /**
     * Slab method ray-AABB intersection. Returns distance t >= 0 or null if missed.
     */
    fun intersectRayAabb(
        origin: Vec3,
        dir: Vec3,
        box: Aabb,
        maxDist: Float
    ): Float? {
        var tMin = 0f
        var tMax = maxDist

        // X slab
        if (abs(dir.x) < 1e-6f) {
            if (origin.x < box.minX || origin.x > box.maxX) return null
        } else {
            val invD = 1f / dir.x
            var t1 = (box.minX - origin.x) * invD
            var t2 = (box.maxX - origin.x) * invD
            if (t1 > t2) {
                val tmp = t1; t1 = t2; t2 = tmp
            }
            tMin = max(tMin, t1)
            tMax = min(tMax, t2)
            if (tMin > tMax) return null
        }

        // Y slab
        if (abs(dir.y) < 1e-6f) {
            if (origin.y < box.minY || origin.y > box.maxY) return null
        } else {
            val invD = 1f / dir.y
            var t1 = (box.minY - origin.y) * invD
            var t2 = (box.maxY - origin.y) * invD
            if (t1 > t2) {
                val tmp = t1; t1 = t2; t2 = tmp
            }
            tMin = max(tMin, t1)
            tMax = min(tMax, t2)
            if (tMin > tMax) return null
        }

        // Z slab
        if (abs(dir.z) < 1e-6f) {
            if (origin.z < box.minZ || origin.z > box.maxZ) return null
        } else {
            val invD = 1f / dir.z
            var t1 = (box.minZ - origin.z) * invD
            var t2 = (box.maxZ - origin.z) * invD
            if (t1 > t2) {
                val tmp = t1; t1 = t2; t2 = tmp
            }
            tMin = max(tMin, t1)
            tMax = min(tMax, t2)
            if (tMin > tMax) return null
        }

        return if (tMin in 0f..maxDist) tMin else null
    }

    /**
     * Intersects ray against an axis-aligned vertical character hitbox (body + head).
     * Returns Pair(distance, isHeadshot) or null.
     */
    fun intersectRayCharacter(
        origin: Vec3,
        dir: Vec3,
        charPos: Vec3,
        crouching: Boolean,
        maxDist: Float
    ): Pair<Float, Boolean>? {
        val totalHeight = if (crouching) 1.30f else 1.78f
        val headHeight = 0.28f
        val headRadius = 0.22f
        val bodyRadius = 0.34f

        val headBox = Aabb(
            minX = charPos.x - headRadius,
            minY = charPos.y + totalHeight - headHeight,
            minZ = charPos.z - headRadius,
            maxX = charPos.x + headRadius,
            maxY = charPos.y + totalHeight + 0.04f,
            maxZ = charPos.z + headRadius
        )
        val headHit = intersectRayAabb(origin, dir, headBox, maxDist)
        if (headHit != null) return headHit to true

        val bodyBox = Aabb(
            minX = charPos.x - bodyRadius,
            minY = charPos.y,
            minZ = charPos.z - bodyRadius,
            maxX = charPos.x + bodyRadius,
            maxY = charPos.y + totalHeight - headHeight,
            maxZ = charPos.z + bodyRadius
        )
        val bodyHit = intersectRayAabb(origin, dir, bodyBox, maxDist)
        return if (bodyHit != null) bodyHit to false else null
    }

    /**
     * Resolves circle vs AABB collisions in XZ plane for smooth wall sliding and step-ups.
     */
    fun resolveHorizontalCollision(
        xIn: Float,
        yIn: Float,
        zIn: Float,
        radius: Float,
        height: Float,
        colliders: List<Aabb>
    ): Pair<Float, Float> {
        var x = xIn
        var z = zIn
        val stepTolerance = 0.46f

        for (pass in 0 until 2) {
            for (box in colliders) {
                if (box.maxY <= yIn + stepTolerance || box.minY >= yIn + height - 0.05f) continue

                val closestX = x.coerceIn(box.minX, box.maxX)
                val closestZ = z.coerceIn(box.minZ, box.maxZ)
                val dx = x - closestX
                val dz = z - closestZ
                val distSq = dx * dx + dz * dz

                if (distSq < radius * radius) {
                    if (distSq > 1e-6f) {
                        val dist = sqrt(distSq)
                        val push = radius - dist
                        x += (dx / dist) * push
                        z += (dz / dist) * push
                    } else {
                        // Inside box: push out via nearest edge
                        val left = x - box.minX
                        val right = box.maxX - x
                        val back = z - box.minZ
                        val front = box.maxZ - z
                        val m = min(min(left, right), min(back, front))
                        when (m) {
                            left -> x = box.minX - radius
                            right -> x = box.maxX + radius
                            back -> z = box.minZ - radius
                            else -> z = box.maxZ + radius
                        }
                    }
                }
            }
        }
        return x to z
    }

    fun findFloorHeight(
        x: Float,
        currentY: Float,
        z: Float,
        radius: Float,
        colliders: List<Aabb>
    ): Float {
        var floorY = 0f
        val maxStepUp = currentY + 0.48f
        val checkRadius = radius * 0.72f
        for (box in colliders) {
            if (box.maxY <= maxStepUp && box.containsXZ(x, z, checkRadius)) {
                if (box.maxY > floorY) {
                    floorY = box.maxY
                }
            }
        }
        return floorY
    }
}
