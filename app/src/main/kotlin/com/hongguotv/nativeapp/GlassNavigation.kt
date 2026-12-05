// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView

/** The selected lens slides independently of remote-control focus. */
internal class GlassNavigation(context:Context,private val selectedTitle:String,private val previousTitle:String?):LinearLayout(context){
 private val lens=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=Color.argb(26,255,255,255)}
 private val current=RectF();private var animator:ValueAnimator?=null;private var laidOut=false
 init{background=DesignGlass(context);val p=(4*resources.displayMetrics.density).toInt();setPadding(p,p,p,p);clipChildren=false}
 override fun onLayout(changed:Boolean,l:Int,t:Int,r:Int,b:Int){
  super.onLayout(changed,l,t,r,b)
  val children=(0 until childCount).map{getChildAt(it)}.filter{it.visibility==View.VISIBLE}
  val selected=children.firstOrNull{it.contentDescription?.toString()==selectedTitle}?:return
  fun lensBounds(v:View)=RectF(v.left.toFloat(),v.top.toFloat(),v.right.toFloat(),v.bottom.toFloat()).apply{val edge=2*resources.displayMetrics.density;inset(edge,edge)}
  val target=lensBounds(selected)
  if(laidOut){if(animator?.isRunning!=true)current.set(target);return};laidOut=true
  val old=children.firstOrNull{it.contentDescription?.toString()==previousTitle}
  val animate=old!=null&&old!==selected&&(Build.VERSION.SDK_INT<26||ValueAnimator.areAnimatorsEnabled())
  if(!animate){current.set(target);return}
  val from=lensBounds(old!!);current.set(from)
  animator=ValueAnimator.ofFloat(0f,1f).apply{duration=260;interpolator=DecelerateInterpolator();addUpdateListener{val x=it.animatedValue as Float;current.set(from.left+(target.left-from.left)*x,from.top+(target.top-from.top)*x,from.right+(target.right-from.right)*x,from.bottom+(target.bottom-from.bottom)*x);invalidate()};start()}
 }
 override fun dispatchDraw(canvas:Canvas){if(!current.isEmpty)canvas.drawRoundRect(current,current.height()/2,current.height()/2,lens);super.dispatchDraw(canvas)}
 override fun onDetachedFromWindow(){animator?.cancel();super.onDetachedFromWindow()}
}
