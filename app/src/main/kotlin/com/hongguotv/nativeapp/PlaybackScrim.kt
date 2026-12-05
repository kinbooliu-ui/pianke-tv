// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

import android.graphics.*
import android.graphics.drawable.Drawable

/** Fade into the video without a hard top edge; hold enough darkness behind the controls. */
internal class PlaybackScrim:Drawable(){
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 override fun onBoundsChange(bounds:Rect){
  paint.shader=LinearGradient(0f,bounds.top.toFloat(),0f,bounds.bottom.toFloat(),
   intArrayOf(Color.TRANSPARENT,Color.argb(185,11,15,21),Color.argb(245,11,15,21)),floatArrayOf(0f,.24f,1f),Shader.TileMode.CLAMP)
 }
 override fun draw(canvas:Canvas){canvas.drawRect(bounds,paint)}
 override fun setAlpha(alpha:Int){paint.alpha=alpha;invalidateSelf()}
 override fun setColorFilter(filter:ColorFilter?){paint.colorFilter=filter;invalidateSelf()}
 @Deprecated("Deprecated in Java") override fun getOpacity()=PixelFormat.TRANSLUCENT
}
