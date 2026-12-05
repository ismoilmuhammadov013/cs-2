package com.example.game.render

import com.example.game.map.GameMapData
import com.example.game.map.SurfaceMaterial
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

class MeshBatch(
    val material: SurfaceMaterial?,
    val vertexCount: Int,
    val buffer: FloatBuffer
)

object MeshBuilder {
    const val FLOATS_PER_VERTEX = 11 // x, y, z, nx, ny, nz, u, v, r, g, b

    fun toFloatBuffer(data: FloatArray): FloatBuffer {
        val bb = ByteBuffer.allocateDirect(data.size * 4)
        bb.order(ByteOrder.nativeOrder())
        return bb.asFloatBuffer().apply {
            put(data)
            position(0)
        }
    }

    fun buildMapBatches(map: GameMapData): List<MeshBatch> {
        val lists = mutableMapOf<SurfaceMaterial, MutableList<Float>>()
        fun listFor(mat: SurfaceMaterial): MutableList<Float> =
            lists.getOrPut(mat) { mutableListOf() }

        // Ground floor
        val hw = map.halfWidth
        val hl = map.halfLength
        val floorMat = when (map.id) {
            com.example.data.MapId.DESERT_FORTRESS -> SurfaceMaterial.SANDSTONE
            com.example.data.MapId.INDUSTRIAL_PLANT -> SurfaceMaterial.ASPHALT
            com.example.data.MapId.ANCIENT_CITY -> SurfaceMaterial.BRICK_STONE
        }
        val floorTint = when (map.id) {
            com.example.data.MapId.DESERT_FORTRESS -> Triple(0.88f, 0.85f, 0.78f)
            com.example.data.MapId.INDUSTRIAL_PLANT -> Triple(0.85f, 0.88f, 0.92f)
            com.example.data.MapId.ANCIENT_CITY -> Triple(0.82f, 0.78f, 0.75f)
        }
        addQuad(
            listFor(floorMat),
            -hw, 0f, -hl,
            -hw, 0f, hl,
            hw, 0f, hl,
            hw, 0f, -hl,
            0f, 1f, 0f,
            0f, 0f, hw * 0.45f, hl * 0.45f,
            floorTint.first, floorTint.second, floorTint.third
        )

        // All map boxes
        for (box in map.boxes) {
            val x1 = box.aabb.minX
            val y1 = box.aabb.minY
            val z1 = box.aabb.minZ
            val x2 = box.aabb.maxX
            val y2 = box.aabb.maxY
            val z2 = box.aabb.maxZ
            val sx = x2 - x1
            val sy = y2 - y1
            val sz = z2 - z1
            val s = box.uvScale

            val topList = listFor(box.topMaterial)
            val sideList = listFor(box.sideMaterial)

            val isSiteTile = box.topMaterial == SurfaceMaterial.HAZARD_SITE_A ||
                box.topMaterial == SurfaceMaterial.HAZARD_SITE_B

            // Top (+Y)
            addQuad(
                topList,
                x1, y2, z1,
                x1, y2, z2,
                x2, y2, z2,
                x2, y2, z1,
                0f, 1f, 0f,
                0f, 0f, if (isSiteTile) 1f else sx * s, if (isSiteTile) 1f else sz * s,
                1f, 1f, 1f
            )

            if (sy > 0.1f) {
                // Front (+Z)
                addQuad(
                    sideList,
                    x1, y1, z2,
                    x2, y1, z2,
                    x2, y2, z2,
                    x1, y2, z2,
                    0f, 0f, 1f,
                    0f, 0f, sx * s, sy * s,
                    0.96f, 0.96f, 0.96f
                )
                // Back (-Z)
                addQuad(
                    sideList,
                    x2, y1, z1,
                    x1, y1, z1,
                    x1, y2, z1,
                    x2, y2, z1,
                    0f, 0f, -1f,
                    0f, 0f, sx * s, sy * s,
                    0.90f, 0.90f, 0.92f
                )
                // Right (+X)
                addQuad(
                    sideList,
                    x2, y1, z2,
                    x2, y1, z1,
                    x2, y2, z1,
                    x2, y2, z2,
                    1f, 0f, 0f,
                    0f, 0f, sz * s, sy * s,
                    0.94f, 0.94f, 0.94f
                )
                // Left (-X)
                addQuad(
                    sideList,
                    x1, y1, z1,
                    x1, y1, z2,
                    x1, y2, z2,
                    x1, y2, z1,
                    -1f, 0f, 0f,
                    0f, 0f, sz * s, sy * s,
                    0.88f, 0.88f, 0.90f
                )
            }
        }

        return lists.map { (mat, verts) ->
            val arr = verts.toFloatArray()
            MeshBatch(mat, arr.size / FLOATS_PER_VERTEX, toFloatBuffer(arr))
        }
    }

    /**
     * Builds a unit cube centered at (0,0,0) with side length 1, usable for scaled dynamic props,
     * character limbs, viewmodel weapon parts, bullets, and C4.
     */
    fun buildUnitCube(): MeshBatch {
        val verts = mutableListOf<Float>()
        addBox(verts, -0.5f, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 1f, 1f, 1f)
        val arr = verts.toFloatArray()
        return MeshBatch(null, arr.size / FLOATS_PER_VERTEX, toFloatBuffer(arr))
    }

    fun addBox(
        out: MutableList<Float>,
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        r: Float, g: Float, b: Float
    ) {
        // Top (+Y)
        addQuad(out, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, 0f, 1f, 0f, 0f, 0f, 1f, 1f, r, g, b)
        // Bottom (-Y)
        addQuad(out, x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2, 0f, -1f, 0f, 0f, 0f, 1f, 1f, r * 0.7f, g * 0.7f, b * 0.7f)
        // Front (+Z)
        addQuad(out, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, 0f, 0f, 1f, 0f, 0f, 1f, 1f, r * 0.95f, g * 0.95f, b * 0.95f)
        // Back (-Z)
        addQuad(out, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, 0f, 0f, -1f, 0f, 0f, 1f, 1f, r * 0.85f, g * 0.85f, b * 0.85f)
        // Right (+X)
        addQuad(out, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, 1f, 0f, 0f, 0f, 0f, 1f, 1f, r * 0.90f, g * 0.90f, b * 0.90f)
        // Left (-X)
        addQuad(out, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, -1f, 0f, 0f, 0f, 0f, 1f, 1f, r * 0.82f, g * 0.82f, b * 0.82f)
    }

    private fun addQuad(
        out: MutableList<Float>,
        ax: Float, ay: Float, az: Float,
        bx: Float, by: Float, bz: Float,
        cx: Float, cy: Float, cz: Float,
        dx: Float, dy: Float, dz: Float,
        nx: Float, ny: Float, nz: Float,
        u0: Float, v0: Float, u1: Float, v1: Float,
        r: Float, g: Float, b: Float
    ) {
        // Triangle 1: A, B, C
        pushVert(out, ax, ay, az, nx, ny, nz, u0, v1, r, g, b)
        pushVert(out, bx, by, bz, nx, ny, nz, u0, v0, r, g, b)
        pushVert(out, cx, cy, cz, nx, ny, nz, u1, v0, r, g, b)
        // Triangle 2: A, C, D
        pushVert(out, ax, ay, az, nx, ny, nz, u0, v1, r, g, b)
        pushVert(out, cx, cy, cz, nx, ny, nz, u1, v0, r, g, b)
        pushVert(out, dx, dy, dz, nx, ny, nz, u1, v1, r, g, b)
    }

    private fun pushVert(
        out: MutableList<Float>,
        x: Float, y: Float, z: Float,
        nx: Float, ny: Float, nz: Float,
        u: Float, v: Float,
        r: Float, g: Float, b: Float
    ) {
        out.add(x); out.add(y); out.add(z)
        out.add(nx); out.add(ny); out.add(nz)
        out.add(u); out.add(v)
        out.add(r); out.add(g); out.add(b)
    }
}
