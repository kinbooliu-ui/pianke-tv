// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp
import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.TextView

internal object HomeCinemaStyle {
 val background get()=Color.rgb(12,13,16)
 val muted get()=Color.rgb(185,180,176)
 fun surface(context:Context,focused:Boolean,selected:Boolean=false):Drawable=DesignGlass(context,focused,selected)
 fun centerIconLabel(view:TextView){
  view.addOnLayoutChangeListener{_,left,_,right,_,_,_,_,_->
   val icon=view.compoundDrawables[0]
   if(icon!=null&&right>left){
    val total=icon.bounds.width()+view.compoundDrawablePadding+view.paint.measureText(view.text.toString())
    val inset=((right-left-total)/2).toInt().coerceAtLeast((4*view.resources.displayMetrics.density).toInt())
    if(view.paddingLeft!=inset||view.paddingRight!=inset)view.setPadding(inset,view.paddingTop,inset,view.paddingBottom)
   }
  }
 }
 fun control(view:TextView,selected:Boolean=false,navigation:Boolean=false,segmented:Boolean=false){
  val previous=view.onFocusChangeListener
  if(navigation){
   val label=view.text.toString();view.contentDescription=label;view.tag="navigation:$label"
   val icon=view.compoundDrawables.firstOrNull{it!=null};val d=view.resources.displayMetrics.density
   icon?.setBounds(0,0,(23*d).toInt(),(23*d).toInt());view.text="";view.setCompoundDrawables(icon,null,null,null)
   val side=(48*d).toInt();val iconSize=(23*d).toInt();val inset=(side-iconSize)/2
   view.compoundDrawablePadding=0;view.setPadding(inset,0,side-iconSize-inset,0)
   view.minWidth=0;view.minHeight=0;view.minimumWidth=0;view.minimumHeight=0;view.textSize=1f
  }
  fun paint(f:Boolean){view.background=if(navigation&&selected){if(f)DesignGlass(view.context,true,radius=if(navigation||segmented)1000f else 10f)else android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)}else if(f||selected) DesignGlass(view.context,f,selected,if(navigation||segmented)1000f else 10f) else android.graphics.drawable.ColorDrawable(Color.TRANSPARENT);view.setTextColor(if(f||selected)TvStyle.text else muted);view.typeface=DesignTypography.regular(view.context);view.compoundDrawables.filterNotNull().forEach{it.setTint(if(f||selected)TvStyle.text else muted)}}
  paint(view.hasFocus());view.setOnFocusChangeListener{v,f->previous?.onFocusChange(v,f);paint(f)}
 }
}
