// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.view.*
import android.widget.LinearLayout
import android.widget.TextView
import com.hongguotv.core.L10n
import kotlin.math.ceil

/** Anchored dropdown in a real dialog window so TV and phone remotes share the same focus route. */
internal class HeaderToolsMenu(
 private val activity:Activity,private val anchor:View,
 private val actions:List<Pair<String,()->Unit>>,private val closed:()->Unit
){
 private val dialog=Dialog(activity)
 private fun dp(n:Int)=(n*activity.resources.displayMetrics.density).toInt()
 fun dismiss()=dialog.dismiss()
 fun show(){
  if(actions.isEmpty())return
  dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
  val content=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_HORIZONTAL;setPadding(dp(8),dp(8),dp(8),dp(8));background=DialogGlass(activity,this,tintAlpha=51,snapshotAlpha=255)}
  val buttons=actions.map{(label,action)->TextView(activity).apply{
   id=View.generateViewId();text=L10n.tr(label);contentDescription=text;gravity=Gravity.CENTER;textSize=13f
   typeface=DesignTypography.regular(activity);includeFontPadding=false;maxLines=1;setTextColor(TvStyle.text)
   isFocusable=true;isFocusableInTouchMode=true;setPadding(0,0,0,0)
   setOnFocusChangeListener{_,focused->background=if(focused)DesignGlass(activity,true,radius=10f)else android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)}
   setOnClickListener{dialog.dismiss();anchor.post{if(anchor.isAttachedToWindow&&!activity.isFinishing)action()}}
  }}
  val rowWidth=maxOf(dp(120),buttons.maxOf{ceil(it.paint.measureText(it.text.toString())).toInt()+dp(32)})
  buttons.forEachIndexed{index,v->
   content.addView(v,LinearLayout.LayoutParams(rowWidth,dp(36)).apply{topMargin=if(index==0)0 else dp(4)})
   v.nextFocusUpId=buttons[(index-1).coerceAtLeast(0)].id;v.nextFocusDownId=buttons[(index+1).coerceAtMost(buttons.lastIndex)].id
   v.nextFocusLeftId=v.id;v.nextFocusRightId=v.id
   v.setOnKeyListener{_,key,event->if(event.action==KeyEvent.ACTION_DOWN&&(key==KeyEvent.KEYCODE_DPAD_LEFT||(key==KeyEvent.KEYCODE_DPAD_UP&&index==0))){dismiss();true}else false}
  }
  dialog.setContentView(content);dialog.setCanceledOnTouchOutside(true)
  dialog.setOnDismissListener{closed();if(anchor.isAttachedToWindow)anchor.requestFocus()}
  dialog.show();TvDialog.register(dialog)
  val width=rowWidth+dp(16);val position=IntArray(2);anchor.getLocationOnScreen(position)
  dialog.window?.apply{
   setBackgroundDrawableResource(android.R.color.transparent);clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
   setGravity(Gravity.TOP or Gravity.LEFT);setLayout(width,WindowManager.LayoutParams.WRAP_CONTENT)
   attributes=attributes.apply{x=(position[0]+anchor.width+dp(4)-width).coerceIn(dp(16),(activity.resources.displayMetrics.widthPixels-width-dp(16)).coerceAtLeast(dp(16)));y=position[1]+anchor.height+dp(8);dimAmount=0f}
  }
  buttons.first().requestFocus()
 }
}
