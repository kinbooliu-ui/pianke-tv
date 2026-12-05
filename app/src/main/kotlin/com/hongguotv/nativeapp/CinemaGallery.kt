// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.os.SystemClock
import android.view.*
import android.widget.ImageView
import com.hongguotv.core.Series
import kotlin.math.*

/** Native, continuously projected posters. Real artwork uses the app's existing loader. */
internal class CinemaGallery(
    context: Context, private val items: List<Series>, private val ranked: Boolean,
    load: (ImageView,String)->Unit, private val select: (Series)->Unit,
    private val open: (Series)->Unit, private val manage: (Series,View)->Unit,
    private val artwork: (Bitmap)->Unit
): ViewGroup(context) {
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val matrix=Matrix(); private val path=Path()
    private val images=items.mapIndexed { i,s -> object: ImageView(context) {
        override fun setImageDrawable(drawable: Drawable?) { super.setImageDrawable(drawable); post { this@CinemaGallery.invalidate(); if(i==index) publishArtwork() } }
    }.apply { scaleType=ImageView.ScaleType.FIT_XY; isFocusable=false; addView(this); load(this,s.cover) } }
    var index=0; private set
    private var position=0f;private var target=0f;private var velocity=0f;private var lastTime=0L;private var sweeping=0L;private var lastStepAt=0L
    private var touchX=0f;private var touchPosition=0f;private var moved=false;private var held=false
    var up: View?=null;var down: View?=null
    var onDown:(()->Unit)?=null
    private val longPress=Runnable { held=true; if(items.isNotEmpty()) manage(items[index],this) }
    private val frame=object: Runnable { override fun run(){
        if(!isAttachedToWindow)return
        val now=SystemClock.uptimeMillis();val dt=if(lastTime==0L) 1f/60 else ((now-lastTime)/1000f).coerceIn(.001f,.025f);lastTime=now
        velocity=(velocity+((target-position)*256-velocity*32)*dt).coerceIn(-10f,10f);position+=velocity*dt
        if(abs(target-position)<.001 && abs(velocity)<.015){position=target;velocity=0f;lastTime=0; sweeping=now;publishArtwork()}else postOnAnimation(this)
        invalidate()
    } }
    init { id=View.generateViewId();isFocusable=true;isFocusableInTouchMode=true;descendantFocusability=FOCUS_BLOCK_DESCENDANTS;setWillNotDraw(false)
        setOnFocusChangeListener { _,f -> if(f && items.isNotEmpty()){select(items[index]);publishArtwork()};invalidate() }
    }
    fun choose(value: Int,animate: Boolean=true){if(items.isEmpty())return
        index=value.coerceIn(0,items.lastIndex);var delta=index-target
        if(items.size>=5)delta-=round(delta/items.size)*items.size
        target+=delta;tag="hot:${items[index].id}";contentDescription="${index+1} / ${items.size}，${items[index].title}，确认查看，长按管理";select(items[index]);publishArtwork()
        removeCallbacks(frame);if(animate){lastTime=0;postOnAnimation(frame)}else{position=target;velocity=0f;invalidate()}
    }
    fun moveBy(delta:Int){if(items.isNotEmpty())choose((index+delta+items.size)%items.size)}
    fun remoteKey(key:String):Boolean = when(key){
        "left"->{moveBy(-1);true};"right"->{moveBy(1);true}
        "up"->up?.requestFocus()==true;"down"->{onDown?.invoke()?:down?.requestFocus();true}
        "center"->{if(items.isNotEmpty())open(items[index]);true}
        "menu"->{if(items.isNotEmpty())manage(items[index],this);true}
        else->false
    }
    private fun publishArtwork(){(images.getOrNull(index)?.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap?.let(artwork)}
    private fun relative(i: Int):Float {var d=i-position;if(items.size>=5)d-=round(d/items.size)*items.size;return d}
    override fun onMeasure(w: Int,h: Int){setMeasuredDimension(MeasureSpec.getSize(w),MeasureSpec.getSize(h));images.forEach{it.measure(MeasureSpec.makeMeasureSpec(268,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(383,MeasureSpec.EXACTLY))}}
    override fun onLayout(changed:Boolean,l:Int,t:Int,r:Int,b:Int){images.forEach{it.layout(0,0,268,383)}}
    private fun drawingScale()=minOf((if(ranked)resources.displayMetrics.widthPixels else width)/1920f,height/(if(ranked)660f else 548f)).coerceAtLeast(.01f)
    override fun dispatchDraw(canvas: Canvas){if(items.isEmpty())return
        val layer=canvas.saveLayer(0f,0f,width.toFloat(),height.toFloat(),null)
        val scale=drawingScale();val source=floatArrayOf(0f,0f,268f,0f,268f,383f,0f,383f)
        val slots=mutableListOf<Pair<Int,Float>>()
        images.indices.forEach { i -> val d=relative(i);slots+=i to d;if(items.size>=5){if(d<0)slots+=i to d+items.size else slots+=i to d-items.size} }
        slots.filter{abs(it.second)<if(ranked)2.6f else 3.65f}.sortedByDescending{abs(it.second)}.forEach { (i,d) ->
            val dst=if(ranked){
                val factor=max(.55f,1-.045f*d*d);val tx=930*sin(d*.34f);val ty=22*(1-cos(d*.34f));val tz=-95*d*d
                val angle=-d*12*(Math.PI.toFloat()/180);val cx=cos(angle);val sx=sin(angle)
                fun point(x:Float,y:Float):Pair<Float,Float>{val xx=x*factor;val yy=y*factor;val z=tz-xx*sx;val perspective=1800/(1800-z);return Pair((width/scale/2+(tx+xx*cx)*perspective)*scale,(327+(ty+yy)*perspective)*scale)}
                val points=listOf(point(-195f,-295f),point(195f,-295f),point(195f,295f),point(-195f,295f))
                points.flatMap{listOf(it.first,it.second)}.toFloatArray()
            }else{
                fun x(v:Float)=292*v+8*v*v*v
                val left=x(d-.46f);val right=x(d+.46f)
                floatArrayOf(width/2f+left*scale,(116-.00019f*left*left)*scale,width/2f+right*scale,(116-.00019f*right*right)*scale,width/2f+right*scale,(499+.000085f*right*right)*scale,width/2f+left*scale,(499+.000085f*left*left)*scale)
            }
            matrix.setPolyToPoly(source,0,dst,0,4);val save=canvas.save();canvas.concat(matrix)
            path.reset();path.addRoundRect(RectF(0f,0f,268f,383f),16f,16f,Path.Direction.CW);canvas.clipPath(path)
            paint.color=Color.rgb(22,21,23);canvas.drawRect(0f,0f,268f,383f,paint);drawChild(canvas,images[i],drawingTime)
            if(i!=index){paint.color=Color.argb(24,0,0,0);canvas.drawRect(0f,0f,268f,383f,paint)}
            if(ranked){
                paint.color=Color.WHITE;paint.shader=LinearGradient(0f,248f,0f,340f,intArrayOf(Color.TRANSPARENT,0xF51A1B20.toInt()),null,Shader.TileMode.CLAMP);canvas.drawRect(0f,244f,268f,383f,paint);paint.shader=null
                paint.typeface=DesignTypography.regular(context);paint.textSize=18f
                val title=items[i].title;val count=paint.breakText(title,true,236f,null)
                canvas.drawText(title.take(count),16f,if(count<title.length)320f else 341f,paint)
                if(count<title.length){val rest=title.drop(count);canvas.drawText(rest.take(paint.breakText(rest,true,232f,null)),16f,344f,paint)}
                paint.textSize=13f;paint.color=Color.rgb(185,180,176);canvas.drawText(items[i].badge,16f,368f,paint)
                paint.color=Color.WHITE;paint.textSize=38f;canvas.drawText("${i+1}",18f,44f,paint)
            }
            val phase=(SystemClock.uptimeMillis()-sweeping)/720f
            if(i==index && phase in 0f..1f){val x=-180+phase*620;paint.color=Color.WHITE;paint.shader=LinearGradient(x-90,0f,x+90,170f,intArrayOf(Color.TRANSPARENT,0x30FFFFFF,Color.TRANSPARENT),null,Shader.TileMode.CLAMP);canvas.drawRect(0f,0f,268f,383f,paint);paint.shader=null;postInvalidateOnAnimation()}
            canvas.restoreToCount(save)
            if(i==index && hasFocus()){val saved=canvas.save();canvas.concat(matrix);paint.style=Paint.Style.STROKE;paint.strokeWidth=1.25f;paint.color=Color.argb(115,255,244,232);canvas.drawRoundRect(RectF(-2f,-2f,270f,385f),18f,18f,paint);paint.style=Paint.Style.FILL;canvas.restoreToCount(saved)}
        }
        // Blend the artwork into the viewport instead of exposing a rectangular cut.
        paint.color=Color.WHITE;paint.xfermode=PorterDuffXfermode(PorterDuff.Mode.DST_IN)
        paint.shader=LinearGradient(0f,0f,width.toFloat(),0f,intArrayOf(Color.TRANSPARENT,Color.WHITE,Color.WHITE,Color.TRANSPARENT),floatArrayOf(0f,.045f,.955f,1f),Shader.TileMode.CLAMP)
        canvas.drawRect(0f,0f,width.toFloat(),height.toFloat(),paint)
        paint.shader=LinearGradient(0f,0f,0f,height.toFloat(),intArrayOf(Color.TRANSPARENT,Color.WHITE,Color.WHITE,Color.TRANSPARENT),floatArrayOf(0f,.085f,.96f,1f),Shader.TileMode.CLAMP)
        canvas.drawRect(0f,0f,width.toFloat(),height.toFloat(),paint)
        paint.shader=null;paint.xfermode=null;canvas.restoreToCount(layer)
    }
    override fun onKeyDown(code:Int,event:KeyEvent):Boolean {if(items.isEmpty())return super.onKeyDown(code,event)
        when(code){KeyEvent.KEYCODE_DPAD_LEFT,KeyEvent.KEYCODE_DPAD_RIGHT->{val now=SystemClock.uptimeMillis();if(event.repeatCount>0 && now-lastStepAt<110)return true;lastStepAt=now;removeCallbacks(longPress);val delta=if(code==KeyEvent.KEYCODE_DPAD_LEFT)-1 else 1;val next=if(items.size>=5)(index+delta+items.size)%items.size else (index+delta).coerceIn(0,items.lastIndex);choose(next);return true}
            KeyEvent.KEYCODE_DPAD_UP->{up?.requestFocus();return true};KeyEvent.KEYCODE_DPAD_DOWN->{onDown?.invoke()?:down?.requestFocus();return true}
            KeyEvent.KEYCODE_DPAD_CENTER,KeyEvent.KEYCODE_ENTER->{if(event.flags and KeyEvent.FLAG_LONG_PRESS!=0){removeCallbacks(longPress);if(!held){held=true;manage(items[index],this)}}else if(event.repeatCount==0){held=false;postDelayed(longPress,550)};return true}
        };return super.onKeyDown(code,event)
    }
    override fun onKeyUp(code:Int,event:KeyEvent):Boolean {when(code){KeyEvent.KEYCODE_DPAD_CENTER,KeyEvent.KEYCODE_ENTER->{removeCallbacks(longPress);if(!held&&items.isNotEmpty())open(items[index]);held=false;return true};KeyEvent.KEYCODE_MENU->{if(items.isNotEmpty())manage(items[index],this);return true}};return super.onKeyUp(code,event)}
    override fun onTouchEvent(event:MotionEvent):Boolean{when(event.actionMasked){MotionEvent.ACTION_DOWN->{requestFocus();touchX=event.x;touchPosition=position;moved=false;held=false;postDelayed(longPress,550);return true};MotionEvent.ACTION_MOVE->{val dx=event.x-touchX;if(abs(dx)>12){moved=true;removeCallbacks(longPress);parent?.requestDisallowInterceptTouchEvent(true);removeCallbacks(frame);position=touchPosition-dx/drawingScale()/292;target=position;invalidate()};return true};MotionEvent.ACTION_UP->{removeCallbacks(longPress);if(moved){val i=((round(position).toInt()%items.size)+items.size)%items.size;choose(i)}else if(!held&&items.isNotEmpty()){val offset=(event.x-width/2f)/drawingScale()/292;val tapped=((index+round(offset).toInt())%items.size+items.size)%items.size;if(tapped==index)open(items[index])else choose(tapped)};return true};MotionEvent.ACTION_CANCEL->{removeCallbacks(longPress);choose(index);return true}};return true}
    override fun onDetachedFromWindow(){removeCallbacks(frame);removeCallbacks(longPress);super.onDetachedFromWindow()}
}
