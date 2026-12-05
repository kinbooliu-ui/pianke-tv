// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

import android.app.Activity
import android.graphics.*
import android.graphics.drawable.Drawable
import android.view.View
import android.view.ViewGroup
import android.view.TextureView
import kotlin.math.roundToInt

/** Locally blurred app content: works even when TV firmware disables window blur. */
internal class DialogGlass(private val activity:Activity,private val host:View,private val tintAlpha:Int=125,private val snapshotAlpha:Int=225):Drawable(){
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
 private val lens=DesignGlass(activity,radius=20f)
 private val d=activity.resources.displayMetrics.density
 private val snapshot:Bitmap?=runCatching {
  val root=activity.window.decorView
  val bitmap=Bitmap.createBitmap((root.width/8).coerceAtLeast(1),(root.height/8).coerceAtLeast(1),Bitmap.Config.ARGB_8888)
  val capture=Canvas(bitmap).apply{scale(1f/8,1f/8)}
  root.draw(capture)
  // Software View.draw omits TextureView video. Sample the visible frame locally,
  // so playback overlays use the same frosted material as catalog overlays.
  val rootLocation=IntArray(2);root.getLocationOnScreen(rootLocation)
  fun sampleVideo(view:View){
   if(view.visibility!=View.VISIBLE)return
   if(view is TextureView&&view.isAvailable&&view.width>0&&view.height>0){
    runCatching{view.getBitmap((view.width/8).coerceAtLeast(1),(view.height/8).coerceAtLeast(1))}.getOrNull()?.let{frame->
     val location=IntArray(2);view.getLocationOnScreen(location)
     val x=(location[0]-rootLocation[0]).toFloat();val y=(location[1]-rootLocation[1]).toFloat()
     capture.drawBitmap(frame,null,RectF(x,y,x+view.width,y+view.height),null);frame.recycle()
    }
   }else if(view is ViewGroup)for(i in 0 until view.childCount)sampleVideo(view.getChildAt(i))
  }
  sampleVideo(root)
  val w=bitmap.width;val h=bitmap.height;var a=IntArray(w*h);bitmap.getPixels(a,0,w,0,0,w,h)
  repeat(3){
   for(horizontal in listOf(true,false)){
    val out=IntArray(a.size)
    for(y in 0 until h)for(x in 0 until w){var r=0;var g=0;var b=0
     for(k in -6..6){val c=a[(if(horizontal)y else (y+k).coerceIn(0,h-1))*w+(if(horizontal)(x+k).coerceIn(0,w-1) else x)];r+=(c ushr 16) and 255;g+=(c ushr 8) and 255;b+=c and 255}
     out[y*w+x]=Color.rgb(r/13,g/13,b/13)
    };a=out
   }
  }
  bitmap.setPixels(a,0,w,0,0,w,h);bitmap
 }.getOrNull()
 override fun draw(canvas:Canvas){
  val b=RectF(bounds);val save=canvas.save();val path=Path().apply{addRoundRect(b,20*d,20*d,Path.Direction.CW)};canvas.clipPath(path)
  paint.color=Color.rgb(27,27,30);canvas.drawRect(b,paint)
  snapshot?.let{bitmap->val loc=IntArray(2);host.getLocationOnScreen(loc);val src=Rect((loc[0]/8f).roundToInt(),(loc[1]/8f).roundToInt(),((loc[0]+bounds.width())/8f).roundToInt(),((loc[1]+bounds.height())/8f).roundToInt());paint.color=Color.WHITE;paint.alpha=snapshotAlpha;canvas.drawBitmap(bitmap,src,b,paint);paint.alpha=255}
  paint.color=Color.argb(tintAlpha,14,15,18);canvas.drawRect(b,paint)
  canvas.restoreToCount(save);lens.bounds=bounds;lens.draw(canvas)
 }
 override fun setAlpha(alpha:Int){};override fun setColorFilter(filter:ColorFilter?){}
 @Deprecated("Deprecated in Java")override fun getOpacity()=PixelFormat.TRANSLUCENT
}
