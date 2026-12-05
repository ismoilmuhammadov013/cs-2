package com.example.game.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.opengl.GLES20
import android.opengl.GLUtils
import com.example.game.map.SurfaceMaterial
import kotlin.random.Random

object ProceduralTextures {

    fun createAllMaterialTextures(): Map<SurfaceMaterial, Int> {
        val result = mutableMapOf<SurfaceMaterial, Int>()
        for (mat in SurfaceMaterial.entries) {
            val bmp = generateMaterialBitmap(mat)
            result[mat] = uploadTexture(bmp)
            bmp.recycle()
        }
        return result
    }

    fun createSolidWhiteTexture(): Int {
        val bmp = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.WHITE)
        val id = uploadTexture(bmp)
        bmp.recycle()
        return id
    }

    private fun uploadTexture(bitmap: Bitmap): Int {
        val texIds = IntArray(1)
        GLES20.glGenTextures(1, texIds, 0)
        val id = texIds[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
        return id
    }

    private fun generateMaterialBitmap(mat: SurfaceMaterial): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint()
        val rng = Random(mat.ordinal * 997 + 42)

        when (mat) {
            SurfaceMaterial.SANDSTONE -> {
                canvas.drawColor(Color.rgb(206, 178, 132))
                addNoise(bmp, rng, 14)
                paint.color = Color.rgb(168, 140, 98)
                paint.strokeWidth = 3f
                for (y in 0 until size step 32) {
                    canvas.drawLine(0f, y.toFloat(), size.toFloat(), y.toFloat(), paint)
                    val offset = if ((y / 32) % 2 == 0) 0 else 32
                    for (x in offset until size step 64) {
                        canvas.drawLine(x.toFloat(), y.toFloat(), x.toFloat(), (y + 32).toFloat(), paint)
                    }
                }
            }
            SurfaceMaterial.ASPHALT -> {
                canvas.drawColor(Color.rgb(74, 78, 84))
                addNoise(bmp, rng, 16)
                paint.color = Color.rgb(92, 96, 102)
                paint.strokeWidth = 2f
                canvas.drawRect(2f, 2f, size - 2f, size - 2f, paint.apply { style = Paint.Style.STROKE })
            }
            SurfaceMaterial.CONCRETE -> {
                canvas.drawColor(Color.rgb(138, 144, 150))
                addNoise(bmp, rng, 11)
                paint.color = Color.rgb(104, 110, 116)
                paint.strokeWidth = 3f
                canvas.drawLine(0f, 64f, size.toFloat(), 64f, paint)
                canvas.drawLine(64f, 0f, 64f, size.toFloat(), paint)
                paint.color = Color.rgb(86, 92, 98)
                canvas.drawCircle(12f, 12f, 3f, paint)
                canvas.drawCircle(116f, 12f, 3f, paint)
                canvas.drawCircle(12f, 116f, 3f, paint)
                canvas.drawCircle(116f, 116f, 3f, paint)
            }
            SurfaceMaterial.WOOD_CRATE -> {
                canvas.drawColor(Color.rgb(164, 122, 74))
                addNoise(bmp, rng, 12)
                paint.color = Color.rgb(112, 78, 42)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 10f
                canvas.drawRect(5f, 5f, size - 5f, size - 5f, paint)
                paint.strokeWidth = 6f
                canvas.drawLine(10f, 10f, size - 10f, size - 10f, paint)
                canvas.drawLine(size - 10f, 10f, 10f, size - 10f, paint)
                paint.strokeWidth = 2f
                for (y in 20 until size - 15 step 16) {
                    canvas.drawLine(10f, y.toFloat(), size - 10f, y.toFloat(), paint)
                }
            }
            SurfaceMaterial.STEEL_CONTAINER_BLUE -> {
                drawCorrugatedContainer(canvas, bmp, rng, Color.rgb(42, 92, 138), Color.rgb(28, 64, 98), Color.rgb(66, 124, 174))
            }
            SurfaceMaterial.STEEL_CONTAINER_ORANGE -> {
                drawCorrugatedContainer(canvas, bmp, rng, Color.rgb(192, 96, 38), Color.rgb(138, 64, 20), Color.rgb(220, 128, 64))
            }
            SurfaceMaterial.BRICK_STONE -> {
                canvas.drawColor(Color.rgb(154, 132, 112))
                addNoise(bmp, rng, 15)
                paint.color = Color.rgb(108, 90, 74)
                paint.strokeWidth = 3f
                for (y in 0 until size step 24) {
                    canvas.drawLine(0f, y.toFloat(), size.toFloat(), y.toFloat(), paint)
                    val off = if ((y / 24) % 2 == 0) 0 else 24
                    for (x in off until size step 48) {
                        canvas.drawLine(x.toFloat(), y.toFloat(), x.toFloat(), (y + 24).toFloat(), paint)
                    }
                }
            }
            SurfaceMaterial.HAZARD_SITE_A -> {
                drawBombSiteTile(canvas, "A", Color.rgb(245, 158, 11))
            }
            SurfaceMaterial.HAZARD_SITE_B -> {
                drawBombSiteTile(canvas, "B", Color.rgb(239, 68, 68))
            }
            SurfaceMaterial.DARK_METAL -> {
                canvas.drawColor(Color.rgb(54, 60, 68))
                addNoise(bmp, rng, 9)
                paint.color = Color.rgb(34, 38, 44)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 4f
                canvas.drawRect(4f, 4f, size - 4f, size - 4f, paint)
            }
        }
        return bmp
    }

    private fun drawCorrugatedContainer(
        canvas: Canvas,
        bmp: Bitmap,
        rng: Random,
        base: Int,
        dark: Int,
        light: Int
    ) {
        canvas.drawColor(base)
        val p = Paint()
        for (x in 0 until bmp.width step 16) {
            p.color = dark
            canvas.drawRect(x.toFloat(), 0f, (x + 5).toFloat(), bmp.height.toFloat(), p)
            p.color = light
            canvas.drawRect((x + 6).toFloat(), 0f, (x + 9).toFloat(), bmp.height.toFloat(), p)
        }
        addNoise(bmp, rng, 8)
    }

    private fun drawBombSiteTile(canvas: Canvas, letter: String, accentColor: Int) {
        canvas.drawColor(Color.rgb(42, 46, 52))
        val p = Paint()
        p.color = accentColor
        p.strokeWidth = 10f
        for (i in -128..256 step 28) {
            canvas.drawLine(i.toFloat(), 0f, (i + 32).toFloat(), 32f, p)
            canvas.drawLine(i.toFloat(), 96f, (i + 32).toFloat(), 128f, p)
        }
        p.style = Paint.Style.STROKE
        p.strokeWidth = 6f
        canvas.drawRect(6f, 6f, 122f, 122f, p)

        p.style = Paint.Style.FILL
        p.textSize = 58f
        p.isFakeBoldText = true
        p.textAlign = Paint.Align.CENTER
        canvas.drawText(letter, 64f, 84f, p)
    }

    private fun addNoise(bmp: Bitmap, rng: Random, amplitude: Int) {
        val w = bmp.width
        val h = bmp.height
        val pixels = IntArray(w * h)
        bmp.getPixels(pixels, 0, w, 0, 0, w, h)
        for (i in pixels.indices) {
            val c = pixels[i]
            val delta = rng.nextInt(-amplitude, amplitude + 1)
            val r = (Color.red(c) + delta).coerceIn(0, 255)
            val g = (Color.green(c) + delta).coerceIn(0, 255)
            val b = (Color.blue(c) + delta).coerceIn(0, 255)
            pixels[i] = Color.rgb(r, g, b)
        }
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
    }
}
