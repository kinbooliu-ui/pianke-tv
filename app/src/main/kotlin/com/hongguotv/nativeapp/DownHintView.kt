// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.sin

/** Decorative hint only: never a focus target or clickable action. */
internal class DownHintView(context:Context):View(context){
 private val d=resources.displayMetrics.density
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{style=Paint.Style.STROKE;strokeWidth=1.6f*d;strokeCap=Paint.Cap.ROUND;strokeJoin=Paint.Join.ROUND}
 private val path=Path();private var phase=0f
 private val motion=ValueAnimator.ofFloat(0f,1f).apply{
  duration=1800;repeatCount=ValueAnimator.INFINITE;interpolator=LinearInterpolator()
  addUpdateListener{phase=it.animatedValue as Float;invalidate()}
 }
 init{isClickable=false;isLongClickable=false;isFocusable=false;isFocusableInTouchMode=false;contentDescription="按遥控器下键继续浏览"}
 override fun onAttachedToWindow(){super.onAttachedToWindow();if(windowVisibility==VISIBLE)motion.start()}
 override fun onDetachedFromWindow(){motion.cancel();super.onDetachedFromWindow()}
 override fun onWindowVisibilityChanged(visibility:Int){super.onWindowVisibilityChanged(visibility);if(isAttachedToWindow){if(visibility==VISIBLE&&!motion.isStarted)motion.start()else if(visibility!=VISIBLE)motion.cancel()}}
 override fun onDraw(canvas:Canvas){
  super.onDraw(canvas);val pulse=sin(Math.PI*phase).toFloat();val x=width/2f;val y=height/2f-3*d+pulse*5*d
  paint.color=TvStyle.text;paint.alpha=((.4f+.45f*pulse)*255).toInt()
  path.reset();path.moveTo(x-8*d,y-3*d);path.lineTo(x,y+4*d);path.lineTo(x+8*d,y-3*d);canvas.drawPath(path,paint)
 }
}
