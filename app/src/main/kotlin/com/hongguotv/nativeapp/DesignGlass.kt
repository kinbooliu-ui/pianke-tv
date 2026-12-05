// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp
import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable

/** Neutral lens approximation: 10% white fill, directional edge, independent focus. */
internal class DesignGlass(context:Context,private val focused:Boolean=false,private val selected:Boolean=false,private val radius:Float=1000f):Drawable(){
 private val density=context.resources.displayMetrics.density;private val p=Paint(Paint.ANTI_ALIAS_FLAG)
 override fun draw(c:Canvas){val b=RectF(bounds).apply{inset(2*density,2*density)};val r=if(radius>999) b.height()/2 else radius*density
  p.style=Paint.Style.FILL;p.color=Color.argb(if(focused)36 else if(selected)26 else 15,255,255,255);c.drawRoundRect(b,r,r,p)
  p.color=Color.WHITE;p.shader=LinearGradient(0f,b.top,0f,b.bottom,intArrayOf(0x08FFFFFF,0x00FFFFFF,0x12FFFFFF),floatArrayOf(0f,.55f,1f),Shader.TileMode.CLAMP);c.drawRoundRect(b,r,r,p);p.shader=null
  p.style=Paint.Style.STROKE;p.strokeWidth=density*.65f;p.shader=LinearGradient(b.left,b.top,b.right,b.bottom,intArrayOf(0x30FFF5E8,0x08FFFFFF,0x65FFF8EE),floatArrayOf(0f,.5f,1f),Shader.TileMode.CLAMP);c.drawRoundRect(b,r,r,p);p.shader=null
  if(focused){
   p.strokeWidth=density*.65f
   p.shader=LinearGradient(b.left,b.top,b.right,b.bottom,intArrayOf(0x78FFF8EF,0x14FFFFFF,0x48FFF8EF),floatArrayOf(0f,.48f,1f),Shader.TileMode.CLAMP)
   c.drawRoundRect(b,r,r,p);p.shader=null
  };p.style=Paint.Style.FILL
 }
 override fun setAlpha(a:Int){p.alpha=a};override fun setColorFilter(f:ColorFilter?){p.colorFilter=f}
 @Deprecated("Deprecated in Java") override fun getOpacity()=PixelFormat.TRANSLUCENT
}
