package com.example.game.render

import android.content.Context
import android.opengl.GLSurfaceView
import com.example.data.GraphicsQuality

class FpsGlSurfaceView(context: Context) : GLSurfaceView(context) {
    private var currentQuality: GraphicsQuality = GraphicsQuality.MEDIUM
    private var nativeW: Int = 0
    private var nativeH: Int = 0

    init {
        setEGLContextClientVersion(2)
        preserveEGLContextOnPause = true
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0 && nativeW == 0) {
            nativeW = w
            nativeH = h
            applyRenderScale(currentQuality)
        }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        if (currentQuality != quality) {
            currentQuality = quality
            applyRenderScale(quality)
        }
    }

    private fun applyRenderScale(quality: GraphicsQuality) {
        if (nativeW <= 0 || nativeH <= 0) return
        val scaledW = (nativeW * quality.renderScale).toInt().coerceAtLeast(480)
        val scaledH = (nativeH * quality.renderScale).toInt().coerceAtLeast(270)
        holder.setFixedSize(scaledW, scaledH)
    }
}
