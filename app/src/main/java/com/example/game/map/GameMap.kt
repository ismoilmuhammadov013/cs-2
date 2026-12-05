package com.example.game.map

import com.example.data.MapId
import com.example.game.math.Aabb
import com.example.game.math.Math3D
import com.example.game.math.Vec3

enum class SurfaceMaterial {
    SANDSTONE,
    ASPHALT,
    CONCRETE,
    WOOD_CRATE,
    STEEL_CONTAINER_BLUE,
    STEEL_CONTAINER_ORANGE,
    BRICK_STONE,
    HAZARD_SITE_A,
    HAZARD_SITE_B,
    DARK_METAL
}

data class MapBox(
    val x1: Float,
    val y1: Float,
    val z1: Float,
    val x2: Float,
    val y2: Float,
    val z2: Float,
    val sideMaterial: SurfaceMaterial,
    val topMaterial: SurfaceMaterial = sideMaterial,
    val uvScale: Float = 0.5f,
    val solid: Boolean = true
) {
    val aabb: Aabb = Aabb(
        minOf(x1, x2),
        minOf(y1, y2),
        minOf(z1, z2),
        maxOf(x1, x2),
        maxOf(y1, y2),
        maxOf(z1, z2)
    )
}

data class BombSite(
    val label: String, // "A" or "B"
    val center: Vec3,
    val radius: Float
)

data class Waypoint(
    val id: Int,
    val pos: Vec3,
    val neighbors: List<Int>,
    val tag: String = ""
)

data class GameMapData(
    val id: MapId,
    val halfWidth: Float,
    val halfLength: Float,
    val skyTopColor: Vec3,
    val skyBottomColor: Vec3,
    val sunDirection: Vec3,
    val sunColor: Vec3,
    val ambientColor: Vec3,
    val fogColor: Vec3,
    val fogDensity: Float,
    val boxes: List<MapBox>,
    val bombSites: List<BombSite>,
    val attackerSpawns: List<Vec3>,
    val defenderSpawns: List<Vec3>,
    val waypoints: List<Waypoint>
) {
    val solidColliders: List<Aabb> = boxes.filter { it.solid }.map { it.aabb }

    fun raycastWorld(origin: Vec3, dir: Vec3, maxDist: Float): Float {
        var best = maxDist
        for (box in solidColliders) {
            val hit = Math3D.intersectRayAabb(origin, dir, box, best)
            if (hit != null && hit < best) {
                best = hit
            }
        }
        // Floor plane y = 0
        if (dir.y < -1e-5f && origin.y > 0f) {
            val tFloor = -origin.y / dir.y
            if (tFloor in 0f..best) best = tFloor
        }
        return best
    }

    fun hasLineOfSight(from: Vec3, to: Vec3): Boolean {
        val delta = to - from
        val dist = delta.length()
        if (dist < 0.05f) return true
        val dir = delta * (1f / dist)
        val hitDist = raycastWorld(from, dir, dist)
        return hitDist >= dist - 0.15f
    }
}
