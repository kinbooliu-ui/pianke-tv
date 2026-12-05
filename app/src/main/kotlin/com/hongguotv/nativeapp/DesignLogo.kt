// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp
import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
/** Clean vector of the approved camera mark, shared with the launcher. */
internal class DesignLogo(context:Context):Drawable(){
 private val mark=context.getDrawable(R.drawable.design_logo_mark)!!.mutate()
 override fun draw(c:Canvas){mark.bounds=bounds;mark.draw(c)}
 override fun getIntrinsicWidth()=96
 override fun getIntrinsicHeight()=60
 override fun setAlpha(alpha:Int){mark.alpha=alpha}
 override fun setColorFilter(filter:ColorFilter?){mark.colorFilter=filter}
 @Deprecated("Deprecated in Java") override fun getOpacity()=PixelFormat.TRANSLUCENT
}
