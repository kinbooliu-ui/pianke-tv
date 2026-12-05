// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import androidx.recyclerview.widget.RecyclerView

/** Fade only scrolling content; the ambient background and fixed navigation stay crisp. */
class FadingRecyclerView(context: Context) : RecyclerView(context) {
    private val fadeHeight = 32f * resources.displayMetrics.density
    private val mask = Paint().apply {
        shader = LinearGradient(0f, 0f, 0f, fadeHeight,
            intArrayOf(Color.TRANSPARENT, 0x70000000, Color.BLACK),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    }

    init {
        addOnScrollListener(object : OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy != 0) invalidate()
            }
        })
    }

    override fun dispatchDraw(canvas: Canvas) {
        if (!canScrollVertically(-1) || width == 0 || height == 0) {
            super.dispatchDraw(canvas)
            return
        }
        val layer = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
        super.dispatchDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), mask)
        canvas.restoreToCount(layer)
    }
}
