// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp
import android.content.Context
import android.graphics.*
import android.os.Build
import android.widget.*

internal class CinemaBackdrop(context:Context):FrameLayout(context){
 private val images=Array(2){ImageView(context).apply{scaleType=ImageView.ScaleType.CENTER_CROP;alpha=0f;isFocusable=false;if(Build.VERSION.SDK_INT>=31)setRenderEffect(RenderEffect.createBlurEffect(100f,100f,Shader.TileMode.CLAMP));addView(this,LayoutParams(-1,-1))}}
 private var slot=0;private var last:Bitmap?=null
 init{isFocusable=false;importantForAccessibility=IMPORTANT_FOR_ACCESSIBILITY_NO;addView(android.view.View(context).apply{setBackgroundColor(Color.argb(51,0,0,0))},LayoutParams(-1,-1))}
 fun show(bitmap:Bitmap){if(last===bitmap)return;last=bitmap;slot=1-slot;val image=images[slot];image.setImageBitmap(if(Build.VERSION.SDK_INT>=31)bitmap else Bitmap.createScaledBitmap(bitmap,24,32,true));images.forEachIndexed{i,v->v.animate().cancel();v.animate().alpha(if(i==slot).40f else 0f).setDuration(400).start()}}
}
