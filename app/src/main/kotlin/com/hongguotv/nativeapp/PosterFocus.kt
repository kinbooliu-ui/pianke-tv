// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp
import android.graphics.*
import android.graphics.drawable.Drawable
/** A restrained edge around the artwork; the caption stays outside the focus lens. */
internal class PosterFocus(private val density:Float):Drawable(){
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{style=Paint.Style.STROKE}
 override fun draw(canvas:Canvas){val b=RectF(bounds).apply{inset(1.5f,1.5f)};paint.strokeWidth=1.25f*density;paint.shader=LinearGradient(b.left,b.top,b.right,b.bottom,intArrayOf(0x80FFF4E7.toInt(),0x24FFFFFF,0x66FFF7ED),null,Shader.TileMode.CLAMP);canvas.drawRoundRect(b,8*density,8*density,paint);paint.shader=null}
 override fun setAlpha(alpha:Int){paint.alpha=alpha}
 override fun setColorFilter(filter:ColorFilter?){paint.colorFilter=filter}
 @Deprecated("Deprecated in Java")override fun getOpacity()=PixelFormat.TRANSLUCENT
}
