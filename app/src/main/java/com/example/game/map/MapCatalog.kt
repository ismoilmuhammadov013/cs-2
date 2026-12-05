package com.example.game.map

import com.example.data.MapId
import com.example.game.math.Vec3

object MapCatalog {

    fun getMap(id: MapId): GameMapData = when (id) {
        MapId.DESERT_FORTRESS -> buildDesertFortress()
        MapId.INDUSTRIAL_PLANT -> buildIndustrialPlant()
        MapId.ANCIENT_CITY -> buildAncientCity()
    }

    private fun buildDesertFortress(): GameMapData {
        val boxes = mutableListOf<MapBox>()
        val w = 32f
        val l = 34f

        // Perimeter outer walls
        boxes += MapBox(-w, 0f, -l, w, 7.5f, -l + 1.5f, SurfaceMaterial.SANDSTONE, uvScale = 0.25f)
        boxes += MapBox(-w, 0f, l - 1.5f, w, 7.5f, l, SurfaceMaterial.SANDSTONE, uvScale = 0.25f)
        boxes += MapBox(-w, 0f, -l, -w + 1.5f, 7.5f, l, SurfaceMaterial.SANDSTONE, uvScale = 0.25f)
        boxes += MapBox(w - 1.5f, 0f, -l, w, 7.5f, l, SurfaceMaterial.SANDSTONE, uvScale = 0.25f)

        // Site A Floor Marker (-19, -15) & Site B Floor Marker (+19, -15)
        boxes += MapBox(-23f, 0f, -19f, -15f, 0.08f, -11f, SurfaceMaterial.HAZARD_SITE_A, uvScale = 0.5f, solid = false)
        boxes += MapBox(15f, 0f, -19f, 23f, 0.08f, -11f, SurfaceMaterial.HAZARD_SITE_B, uvScale = 0.5f, solid = false)

        // Mid separating fortress walls (creating Left A Lane, Mid Doorway, Right B Lane)
        // Left A divider
        boxes += MapBox(-11f, 0f, -20f, -9f, 5.2f, -6f, SurfaceMaterial.SANDSTONE, uvScale = 0.35f)
        boxes += MapBox(-11f, 0f, 3f, -9f, 5.2f, 16f, SurfaceMaterial.SANDSTONE, uvScale = 0.35f)
        // Right B divider
        boxes += MapBox(9f, 0f, -20f, 11f, 5.2f, -6f, SurfaceMaterial.SANDSTONE, uvScale = 0.35f)
        boxes += MapBox(9f, 0f, 3f, 11f, 5.2f, 16f, SurfaceMaterial.SANDSTONE, uvScale = 0.35f)

        // Mid Double Doors (with tactical gap in center z = -1)
        boxes += MapBox(-9f, 0f, -2f, -1.6f, 4.4f, -0.8f, SurfaceMaterial.DARK_METAL, uvScale = 0.5f)
        boxes += MapBox(1.6f, 0f, -2f, 9f, 4.4f, -0.8f, SurfaceMaterial.DARK_METAL, uvScale = 0.5f)
        // Overhead lintel above mid doors
        boxes += MapBox(-2.2f, 3.3f, -2.1f, 2.2f, 4.6f, -0.7f, SurfaceMaterial.SANDSTONE, uvScale = 0.4f)

        // Mid sniper crate & cover
        boxes += MapBox(-1.4f, 0f, 5.5f, 1.4f, 1.55f, 8.2f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(-4.5f, 0f, -10.5f, -2.0f, 1.4f, -8.5f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(2.0f, 0f, -10.5f, 4.5f, 1.4f, -8.5f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)

        // Site A Platform & Ramps & Crates
        boxes += MapBox(-29f, 0f, -22f, -24f, 0.8f, -14f, SurfaceMaterial.CONCRETE, uvScale = 0.5f)
        boxes += MapBox(-24f, 0f, -18f, -22.5f, 0.4f, -14f, SurfaceMaterial.CONCRETE, uvScale = 0.5f) // Step up
        boxes += MapBox(-21f, 0f, -18f, -18.5f, 1.9f, -15.5f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(-18.5f, 0f, -17f, -17f, 1.1f, -15.5f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(-28f, 0f, -6f, -22f, 3.8f, -4f, SurfaceMaterial.SANDSTONE, uvScale = 0.35f)
        // A Long cover boxes
        boxes += MapBox(-22f, 0f, 5f, -19.5f, 1.6f, 7.5f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(-17f, 0f, 11f, -14.5f, 1.5f, 13.5f, SurfaceMaterial.STEEL_CONTAINER_ORANGE, uvScale = 0.5f)

        // Site B Tunnel & Cover Crates
        boxes += MapBox(22f, 0f, -6f, 28f, 3.8f, -4f, SurfaceMaterial.SANDSTONE, uvScale = 0.35f)
        boxes += MapBox(17.5f, 0f, -17.5f, 20.5f, 2.0f, -14.5f, SurfaceMaterial.STEEL_CONTAINER_BLUE, uvScale = 0.5f)
        boxes += MapBox(23.5f, 0f, -14f, 26f, 1.5f, -11.5f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(16f, 0f, 6f, 19f, 1.6f, 9f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(23f, 0f, 12f, 26.5f, 2.2f, 15f, SurfaceMaterial.STEEL_CONTAINER_ORANGE, uvScale = 0.5f)

        // Attacker & Defender spawn cover
        boxes += MapBox(-6f, 0f, 19f, -2.5f, 1.5f, 21f, SurfaceMaterial.SANDSTONE, uvScale = 0.5f)
        boxes += MapBox(2.5f, 0f, 19f, 6f, 1.5f, 21f, SurfaceMaterial.SANDSTONE, uvScale = 0.5f)
        boxes += MapBox(-7f, 0f, -25f, -3f, 1.6f, -23f, SurfaceMaterial.CONCRETE, uvScale = 0.5f)
        boxes += MapBox(3f, 0f, -25f, 7f, 1.6f, -23f, SurfaceMaterial.CONCRETE, uvScale = 0.5f)

        val waypoints = listOf(
            Waypoint(0, Vec3(0f, 0f, 26f), listOf(1, 2, 3), "T_SPAWN"),
            Waypoint(1, Vec3(-18f, 0f, 20f), listOf(0, 4, 2), "A_ENTRY"),
            Waypoint(2, Vec3(0f, 0f, 13f), listOf(0, 1, 3, 5), "MID_SOUTH"),
            Waypoint(3, Vec3(18f, 0f, 20f), listOf(0, 2, 6), "B_ENTRY"),
            Waypoint(4, Vec3(-18f, 0f, 2f), listOf(1, 7, 5), "A_LONG"),
            Waypoint(5, Vec3(0f, 0f, -1.5f), listOf(2, 4, 6, 8), "MID_DOORS"),
            Waypoint(6, Vec3(18f, 0f, 2f), listOf(3, 5, 9), "B_LONG"),
            Waypoint(7, Vec3(-19f, 0f, -13f), listOf(4, 10, 8), "SITE_A"),
            Waypoint(8, Vec3(0f, 0f, -15f), listOf(5, 7, 9, 11), "CT_MID"),
            Waypoint(9, Vec3(19f, 0f, -13f), listOf(6, 8, 12), "SITE_B"),
            Waypoint(10, Vec3(-16f, 0f, -25f), listOf(7, 11), "CT_LEFT"),
            Waypoint(11, Vec3(0f, 0f, -28f), listOf(8, 10, 12), "CT_SPAWN"),
            Waypoint(12, Vec3(16f, 0f, -25f), listOf(9, 11), "CT_RIGHT")
        )

        return GameMapData(
            id = MapId.DESERT_FORTRESS,
            halfWidth = w,
            halfLength = l,
            skyTopColor = Vec3(0.18f, 0.42f, 0.72f),
            skyBottomColor = Vec3(0.86f, 0.72f, 0.52f),
            sunDirection = Vec3(0.55f, 0.72f, 0.42f).normalized(),
            sunColor = Vec3(1.05f, 0.94f, 0.78f),
            ambientColor = Vec3(0.36f, 0.34f, 0.32f),
            fogColor = Vec3(0.78f, 0.69f, 0.55f),
            fogDensity = 0.0085f,
            boxes = boxes,
            bombSites = listOf(
                BombSite("A", Vec3(-19f, 0f, -15f), 4.6f),
                BombSite("B", Vec3(19f, 0f, -15f), 4.6f)
            ),
            attackerSpawns = listOf(
                Vec3(0f, 0f, 27.5f),
                Vec3(-4.5f, 0f, 28f),
                Vec3(4.5f, 0f, 28f),
                Vec3(-8.5f, 0f, 26.5f),
                Vec3(8.5f, 0f, 26.5f)
            ),
            defenderSpawns = listOf(
                Vec3(0f, 0f, -28.5f),
                Vec3(-4.5f, 0f, -29f),
                Vec3(4.5f, 0f, -29f),
                Vec3(-9f, 0f, -27.5f),
                Vec3(9f, 0f, -27.5f)
            ),
            waypoints = waypoints
        )
    }

    private fun buildIndustrialPlant(): GameMapData {
        val boxes = mutableListOf<MapBox>()
        val w = 30f
        val l = 32f

        // Perimeter concrete warehouse walls
        boxes += MapBox(-w, 0f, -l, w, 8.0f, -l + 1.5f, SurfaceMaterial.CONCRETE, uvScale = 0.3f)
        boxes += MapBox(-w, 0f, l - 1.5f, w, 8.0f, l, SurfaceMaterial.CONCRETE, uvScale = 0.3f)
        boxes += MapBox(-w, 0f, -l, -w + 1.5f, 8.0f, l, SurfaceMaterial.CONCRETE, uvScale = 0.3f)
        boxes += MapBox(w - 1.5f, 0f, -l, w, 8.0f, l, SurfaceMaterial.CONCRETE, uvScale = 0.3f)

        // Site A (-18, -14) and Site B (+18, -14)
        boxes += MapBox(-22f, 0f, -18f, -14f, 0.08f, -10f, SurfaceMaterial.HAZARD_SITE_A, uvScale = 0.5f, solid = false)
        boxes += MapBox(14f, 0f, -18f, 22f, 0.08f, -10f, SurfaceMaterial.HAZARD_SITE_B, uvScale = 0.5f, solid = false)

        // Central Reactor Core Building with walkthrough corridor
        boxes += MapBox(-7f, 0f, -9f, -2.5f, 5.5f, 7f, SurfaceMaterial.CONCRETE, uvScale = 0.35f)
        boxes += MapBox(2.5f, 0f, -9f, 7f, 5.5f, 7f, SurfaceMaterial.CONCRETE, uvScale = 0.35f)
        boxes += MapBox(-7f, 3.6f, -9f, 7f, 5.5f, 7f, SurfaceMaterial.DARK_METAL, uvScale = 0.4f) // Overhead catwalk bridge

        // Shipping containers across yard
        boxes += MapBox(-20f, 0f, -2f, -14f, 2.8f, 4f, SurfaceMaterial.STEEL_CONTAINER_BLUE, uvScale = 0.4f)
        boxes += MapBox(-18f, 0f, -16f, -15f, 2.6f, -12.5f, SurfaceMaterial.STEEL_CONTAINER_ORANGE, uvScale = 0.4f)
        boxes += MapBox(-25f, 0f, 8f, -18f, 2.8f, 11.5f, SurfaceMaterial.STEEL_CONTAINER_ORANGE, uvScale = 0.4f)

        boxes += MapBox(14f, 0f, -2f, 20f, 2.8f, 4f, SurfaceMaterial.STEEL_CONTAINER_ORANGE, uvScale = 0.4f)
        boxes += MapBox(15f, 0f, -16f, 18f, 2.6f, -12.5f, SurfaceMaterial.STEEL_CONTAINER_BLUE, uvScale = 0.4f)
        boxes += MapBox(18f, 0f, 8f, 25f, 2.8f, 11.5f, SurfaceMaterial.STEEL_CONTAINER_BLUE, uvScale = 0.4f)

        // Tactical crate clusters
        boxes += MapBox(-11.5f, 0f, -14f, -9.5f, 1.5f, -11.5f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(9.5f, 0f, -14f, 11.5f, 1.5f, -11.5f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(-2f, 0f, 13f, 2f, 1.6f, 16f, SurfaceMaterial.DARK_METAL, uvScale = 0.5f)
        boxes += MapBox(-13f, 0f, 16f, -10f, 1.8f, 19f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(10f, 0f, 16f, 13f, 1.8f, 19f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)

        // Spawn pillars
        boxes += MapBox(-10f, 0f, -22f, -7.5f, 3.2f, -19.5f, SurfaceMaterial.CONCRETE, uvScale = 0.5f)
        boxes += MapBox(7.5f, 0f, -22f, 10f, 3.2f, -19.5f, SurfaceMaterial.CONCRETE, uvScale = 0.5f)

        val waypoints = listOf(
            Waypoint(0, Vec3(0f, 0f, 25f), listOf(1, 2, 3), "T_SPAWN"),
            Waypoint(1, Vec3(-15f, 0f, 18f), listOf(0, 4, 2), "A_YARD"),
            Waypoint(2, Vec3(0f, 0f, 10f), listOf(0, 1, 3, 5), "MID_SOUTH"),
            Waypoint(3, Vec3(15f, 0f, 18f), listOf(0, 2, 6), "B_YARD"),
            Waypoint(4, Vec3(-22.5f, 0f, 1f), listOf(1, 7), "A_FLANK"),
            Waypoint(5, Vec3(0f, 0f, -1f), listOf(2, 8, 7, 9), "CORE_HALL"),
            Waypoint(6, Vec3(22.5f, 0f, 1f), listOf(3, 9), "B_FLANK"),
            Waypoint(7, Vec3(-19.5f, 0f, -12f), listOf(4, 5, 10, 8), "SITE_A"),
            Waypoint(8, Vec3(0f, 0f, -14f), listOf(5, 7, 9, 11), "CT_MID"),
            Waypoint(9, Vec3(19.5f, 0f, -12f), listOf(6, 5, 8, 12), "SITE_B"),
            Waypoint(10, Vec3(-15f, 0f, -23f), listOf(7, 11), "CT_LEFT"),
            Waypoint(11, Vec3(0f, 0f, -26f), listOf(8, 10, 12), "CT_SPAWN"),
            Waypoint(12, Vec3(15f, 0f, -23f), listOf(9, 11), "CT_RIGHT")
        )

        return GameMapData(
            id = MapId.INDUSTRIAL_PLANT,
            halfWidth = w,
            halfLength = l,
            skyTopColor = Vec3(0.10f, 0.16f, 0.24f),
            skyBottomColor = Vec3(0.35f, 0.43f, 0.52f),
            sunDirection = Vec3(-0.45f, 0.78f, 0.42f).normalized(),
            sunColor = Vec3(0.95f, 0.98f, 1.05f),
            ambientColor = Vec3(0.32f, 0.35f, 0.40f),
            fogColor = Vec3(0.28f, 0.34f, 0.42f),
            fogDensity = 0.009f,
            boxes = boxes,
            bombSites = listOf(
                BombSite("A", Vec3(-18f, 0f, -14f), 4.6f),
                BombSite("B", Vec3(18f, 0f, -14f), 4.6f)
            ),
            attackerSpawns = listOf(
                Vec3(0f, 0f, 26f),
                Vec3(-4.5f, 0f, 26.5f),
                Vec3(4.5f, 0f, 26.5f),
                Vec3(-8.5f, 0f, 25f),
                Vec3(8.5f, 0f, 25f)
            ),
            defenderSpawns = listOf(
                Vec3(0f, 0f, -26.5f),
                Vec3(-4.5f, 0f, -27f),
                Vec3(4.5f, 0f, -27f),
                Vec3(-8.5f, 0f, -25.5f),
                Vec3(8.5f, 0f, -25.5f)
            ),
            waypoints = waypoints
        )
    }

    private fun buildAncientCity(): GameMapData {
        val boxes = mutableListOf<MapBox>()
        val w = 31f
        val l = 33f

        // Perimeter stone fortress walls
        boxes += MapBox(-w, 0f, -l, w, 7.8f, -l + 1.5f, SurfaceMaterial.BRICK_STONE, uvScale = 0.3f)
        boxes += MapBox(-w, 0f, l - 1.5f, w, 7.8f, l, SurfaceMaterial.BRICK_STONE, uvScale = 0.3f)
        boxes += MapBox(-w, 0f, -l, -w + 1.5f, 7.8f, l, SurfaceMaterial.BRICK_STONE, uvScale = 0.3f)
        boxes += MapBox(w - 1.5f, 0f, -l, w, 7.8f, l, SurfaceMaterial.BRICK_STONE, uvScale = 0.3f)

        // Site A (-18, -14) & Site B (+18, -14)
        boxes += MapBox(-22f, 0f, -18f, -14f, 0.08f, -10f, SurfaceMaterial.HAZARD_SITE_A, uvScale = 0.5f, solid = false)
        boxes += MapBox(14f, 0f, -18f, 22f, 0.08f, -10f, SurfaceMaterial.HAZARD_SITE_B, uvScale = 0.5f, solid = false)

        // Central Courtyard Monument (walkable low platform + central pillar)
        boxes += MapBox(-4f, 0f, -4f, 4f, 0.45f, 4f, SurfaceMaterial.BRICK_STONE, uvScale = 0.45f)
        boxes += MapBox(-1.6f, 0.45f, -1.6f, 1.6f, 4.8f, 1.6f, SurfaceMaterial.SANDSTONE, uvScale = 0.45f)

        // Colonnade Archways separating lanes
        boxes += MapBox(-12f, 0f, -12f, -9.5f, 4.6f, -5f, SurfaceMaterial.BRICK_STONE, uvScale = 0.4f)
        boxes += MapBox(-12f, 0f, 3f, -9.5f, 4.6f, 12f, SurfaceMaterial.BRICK_STONE, uvScale = 0.4f)
        boxes += MapBox(9.5f, 0f, -12f, 12f, 4.6f, -5f, SurfaceMaterial.BRICK_STONE, uvScale = 0.4f)
        boxes += MapBox(9.5f, 0f, 3f, 12f, 4.6f, 12f, SurfaceMaterial.BRICK_STONE, uvScale = 0.4f)

        // Site A Palace Balcony & Cover
        boxes += MapBox(-27f, 0f, -18f, -24f, 2.5f, -10f, SurfaceMaterial.BRICK_STONE, uvScale = 0.4f)
        boxes += MapBox(-18f, 0f, -16f, -15.5f, 1.6f, -13.5f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(-21f, 0f, 6f, -17.5f, 1.8f, 9f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)

        // Site B Market Pillars & Cover
        boxes += MapBox(16f, 0f, -16.5f, 18.5f, 1.7f, -14f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)
        boxes += MapBox(22f, 0f, -12f, 25.5f, 3.0f, -9f, SurfaceMaterial.BRICK_STONE, uvScale = 0.4f)
        boxes += MapBox(17.5f, 0f, 6f, 21f, 1.8f, 9f, SurfaceMaterial.WOOD_CRATE, uvScale = 0.6f)

        // Mid & Spawn tactical blocks
        boxes += MapBox(-6f, 0f, 14f, -3f, 1.7f, 17f, SurfaceMaterial.SANDSTONE, uvScale = 0.5f)
        boxes += MapBox(3f, 0f, 14f, 6f, 1.7f, 17f, SurfaceMaterial.SANDSTONE, uvScale = 0.5f)
        boxes += MapBox(-6f, 0f, -22f, -3f, 1.8f, -19f, SurfaceMaterial.SANDSTONE, uvScale = 0.5f)
        boxes += MapBox(3f, 0f, -22f, 6f, 1.8f, -19f, SurfaceMaterial.SANDSTONE, uvScale = 0.5f)

        val waypoints = listOf(
            Waypoint(0, Vec3(0f, 0f, 26f), listOf(1, 2, 3), "T_SPAWN"),
            Waypoint(1, Vec3(-17f, 0f, 18f), listOf(0, 4, 2), "A_ALLEY"),
            Waypoint(2, Vec3(0f, 0f, 10f), listOf(0, 1, 3, 5), "PLAZA_SOUTH"),
            Waypoint(3, Vec3(17f, 0f, 18f), listOf(0, 2, 6), "B_ALLEY"),
            Waypoint(4, Vec3(-18f, 0f, 0f), listOf(1, 5, 7), "A_ARCH"),
            Waypoint(5, Vec3(-6.5f, 0f, 0f), listOf(2, 4, 8, 6), "PLAZA_MID"),
            Waypoint(6, Vec3(18f, 0f, 0f), listOf(3, 5, 9), "B_ARCH"),
            Waypoint(7, Vec3(-19f, 0f, -12f), listOf(4, 8, 10), "SITE_A"),
            Waypoint(8, Vec3(0f, 0f, -13f), listOf(5, 7, 9, 11), "CT_MID"),
            Waypoint(9, Vec3(19f, 0f, -12f), listOf(6, 8, 12), "SITE_B"),
            Waypoint(10, Vec3(-16f, 0f, -24f), listOf(7, 11), "CT_LEFT"),
            Waypoint(11, Vec3(0f, 0f, -27f), listOf(8, 10, 12), "CT_SPAWN"),
            Waypoint(12, Vec3(16f, 0f, -24f), listOf(9, 11), "CT_RIGHT")
        )

        return GameMapData(
            id = MapId.ANCIENT_CITY,
            halfWidth = w,
            halfLength = l,
            skyTopColor = Vec3(0.22f, 0.30f, 0.55f),
            skyBottomColor = Vec3(0.92f, 0.60f, 0.38f),
            sunDirection = Vec3(0.65f, 0.55f, -0.52f).normalized(),
            sunColor = Vec3(1.05f, 0.85f, 0.68f),
            ambientColor = Vec3(0.35f, 0.31f, 0.34f),
            fogColor = Vec3(0.76f, 0.58f, 0.45f),
            fogDensity = 0.008f,
            boxes = boxes,
            bombSites = listOf(
                BombSite("A", Vec3(-18f, 0f, -14f), 4.6f),
                BombSite("B", Vec3(18f, 0f, -14f), 4.6f)
            ),
            attackerSpawns = listOf(
                Vec3(0f, 0f, 27f),
                Vec3(-4.5f, 0f, 27.5f),
                Vec3(4.5f, 0f, 27.5f),
                Vec3(-8.5f, 0f, 26f),
                Vec3(8.5f, 0f, 26f)
            ),
            defenderSpawns = listOf(
                Vec3(0f, 0f, -27.5f),
                Vec3(-4.5f, 0f, -28f),
                Vec3(4.5f, 0f, -28f),
                Vec3(-8.5f, 0f, -26.5f),
                Vec3(8.5f, 0f, -26.5f)
            ),
            waypoints = waypoints
        )
    }
}
