// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.SystemClock
import android.widget.EditText

/** Short neutral caret, including older TV systems that cannot theme the platform cursor. */
internal class SearchField(context:Context):EditText(context){
 private val caretPaint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=Color.argb(205,255,255,255)}
 init{isCursorVisible=false}
 override fun onDraw(canvas:Canvas){
  super.onDraw(canvas)
  if(!hasFocus()||!isEnabled||selectionStart<0||selectionStart!=selectionEnd)return
  val d=resources.displayMetrics.density
  if(SystemClock.uptimeMillis()/550%2==0L){
   val line=layout?.getLineForOffset(selectionStart)?:0
   val x=compoundPaddingLeft+(layout?.getPrimaryHorizontal(selectionStart)?:0f)-scrollX
   val baseline=extendedPaddingTop+(layout?.getLineBaseline(line)?:0)-scrollY
   val h=minOf(14*d,textSize*.95f);val cy=baseline+(paint.fontMetrics.ascent+paint.fontMetrics.descent)/2
   canvas.drawRoundRect(x,cy-h/2,x+d,cy+h/2,d/2,d/2,caretPaint)
  }
  postInvalidateDelayed(550)
 }
}
