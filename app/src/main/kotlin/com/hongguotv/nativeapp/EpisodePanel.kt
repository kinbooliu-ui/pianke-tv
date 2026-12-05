// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

import android.app.Activity
import android.app.Dialog
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.Window
import android.widget.*
import com.hongguotv.core.L10n

/** One aligned sheet for episodes and playback preferences. */
class EpisodePanel(
    private val activity: Activity,private val count: Int,private val current: Int,
    private val locate: (Int,View,(Int)->Unit)->Unit,
    private val select: (Int)->Unit,private val closed: ()->Unit,
    private val settings: ()->List<Pair<String,String>> = { emptyList() },
    private val settingSelected: (Int,View)->Unit = { _,_ -> }
) {
    private val dialog=Dialog(activity)
    private var group=current/20
    private var focused=current
    private var settingsTab=false
    private var refreshSettings: ()->Unit = {}
    private fun dp(n: Int)=(n*activity.resources.displayMetrics.density).toInt()
    private fun panelHeight()=minOf(dp(420),(activity.resources.displayMetrics.heightPixels*.86f).toInt())
    private fun row()=LinearLayout(activity).apply { isBaselineAligned=false;gravity=Gravity.CENTER_VERTICAL }
    private fun label(value:String,size:Float)=TextView(activity).apply {
        text=L10n.tr(value);textSize=size;setTextColor(TvStyle.text)
        typeface=DesignTypography.regular(activity);includeFontPadding=false
        gravity=Gravity.CENTER_VERTICAL;setPadding(0,0,0,0)
    }
    private fun paint(view:View,focus:Boolean,active:Boolean=false) {
        view.background=if(focus||active)DesignGlass(activity,focus,active,10f)else ColorDrawable(Color.TRANSPARENT)
    }
    private fun button(value:String,active:Boolean=false,action:()->Unit)=label(value,14f).apply {
        id=View.generateViewId();gravity=Gravity.CENTER
        minHeight=0;minimumHeight=0;isFocusable=true;isFocusableInTouchMode=true
        paint(this,false,active);setOnFocusChangeListener{v,f->paint(v,f,active)}
        setOnClickListener{action()}
    }
    private fun icon(view:TextView,res:Int,description:String) {
        view.text="";view.contentDescription=description;view.setPadding(dp(9),0,dp(9),0)
        val image=activity.getDrawable(res)?.mutate();image?.setTint(TvStyle.text)
        image?.setBounds(0,0,dp(18),dp(18));view.setCompoundDrawables(image,null,null,null)
    }
    fun show() {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setOnDismissListener{closed()};render();dialog.show()
        dialog.window?.decorView?.viewTreeObserver?.addOnWindowFocusChangeListener{focus->if(focus)refreshSettings()}
        TvDialog.register(dialog)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setGravity(Gravity.END or Gravity.CENTER_VERTICAL)
            attributes=attributes.apply{x=(activity.resources.displayMetrics.widthPixels*.05f).toInt()}
            setLayout(minOf(dp(360),(activity.resources.displayMetrics.widthPixels*.8f).toInt()),
                panelHeight())
        }
    }
    fun dismiss()=dialog.dismiss()
    private fun render() {
        val content=LinearLayout(activity).apply {
            orientation=LinearLayout.VERTICAL;setPadding(dp(20),dp(20),dp(20),dp(20))
            background=DialogGlass(activity,this)
        }
        val heading=row()
        heading.addView(label("选集与播放",20f),LinearLayout.LayoutParams(0,dp(36),1f))
        val close=button(""){dismiss()}.apply{icon(this,R.drawable.action_x_mark,"关闭播放面板")}
        heading.addView(close,LinearLayout.LayoutParams(dp(36),dp(36)))
        content.addView(heading,LinearLayout.LayoutParams(-1,dp(36)).apply{bottomMargin=dp(12)})

        val tabs=row().apply{setPadding(dp(4),dp(4),dp(4),dp(4));background=DesignGlass(activity)}
        val episodesTab=button("选集",!settingsTab){settingsTab=false;render()}
        val playbackTab=button("播放设置",settingsTab){settingsTab=true;render()}
        listOf(episodesTab,playbackTab).forEach{tab->
            HomeCinemaStyle.control(tab,selected=if(tab===episodesTab)!settingsTab else settingsTab,segmented=true)
            tab.setPadding(0,0,0,0);tab.gravity=Gravity.CENTER;tab.nextFocusUpId=close.id
            tabs.addView(tab,LinearLayout.LayoutParams(0,dp(36),1f))
        }
        episodesTab.nextFocusRightId=playbackTab.id;playbackTab.nextFocusLeftId=episodesTab.id
        close.nextFocusDownId=if(settingsTab)playbackTab.id else episodesTab.id;close.nextFocusUpId=close.id
        content.addView(tabs,LinearLayout.LayoutParams(-1,dp(44)).apply{bottomMargin=dp(12)})
        if(settingsTab){
            val scroll=ScrollView(activity).apply{isVerticalScrollBarEnabled=false}
            val rows=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL}
            val targets=mutableListOf<View>();val refresh=mutableListOf<()->Unit>()
            // Fit complete rows between the fixed header and the bottom inset.
            val viewport=(panelHeight()-dp(144)).coerceAtLeast(dp(46))
            val visibleRows=(viewport/dp(46)).coerceIn(1,6)
            val rowHeight=viewport/visibleRows-dp(6)
            settings().forEachIndexed{index,entry->
                val item=row().apply{
                    id=View.generateViewId();isFocusable=true;isFocusableInTouchMode=true
                    setPadding(dp(12),0,dp(12),0)
                }
                item.addView(label(entry.first,14f),LinearLayout.LayoutParams(0,-1,1f))
                val value=label(entry.second,12f).apply{setTextColor(TvStyle.muted);setPadding(dp(16),0,0,0)}
                item.addView(value,LinearLayout.LayoutParams(-2,-1))
                refresh+={value.text=settings().getOrNull(index)?.second.orEmpty()}
                item.setOnFocusChangeListener{v,f->paint(v,f);value.text=settings().getOrNull(index)?.second.orEmpty()}
                item.setOnClickListener{settingSelected(index,item);value.text=settings().getOrNull(index)?.second.orEmpty()}
                rows.addView(item,LinearLayout.LayoutParams(-1,rowHeight).apply{bottomMargin=dp(6)})
                targets+=item
            }
            refreshSettings={refresh.forEach{it()}}
            targets.forEachIndexed{index,item->
                item.nextFocusUpId=if(index==0)playbackTab.id else targets[index-1].id
                item.nextFocusDownId=targets[(index+1).coerceAtMost(targets.lastIndex)].id
            }
            targets.firstOrNull()?.let{episodesTab.nextFocusDownId=it.id;playbackTab.nextFocusDownId=it.id}
            scroll.addView(rows);content.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
            dialog.setContentView(content);playbackTab.requestFocus();return
        }
        refreshSettings={}
        val tools=row()
        tools.addView(label("${group*20+1}—${minOf((group+1)*20,count)} / $count 集",12f).apply{
            setTextColor(TvStyle.muted);maxLines=1;ellipsize=android.text.TextUtils.TruncateAt.END
        },LinearLayout.LayoutParams(0,dp(36),1f))
        lateinit var jump:TextView
        jump=button("跳转"){locate(focused,jump){target->focused=target;group=target/20;render()}}.apply{
            contentDescription="跳转集数";textSize=13f
        }
        val jumpImage=activity.getDrawable(R.drawable.action_queue_list)?.mutate()
        jumpImage?.setTint(TvStyle.text);jumpImage?.setBounds(0,0,dp(14),dp(14))
        jump.setCompoundDrawables(jumpImage,null,null,null);jump.compoundDrawablePadding=dp(6)
        HomeCinemaStyle.centerIconLabel(jump)
        val previous=button(""){group--;focused=group*20;render()}.apply{
            icon(this,R.drawable.action_chevron_left,"上一组");isEnabled=group>0;isFocusable=isEnabled;alpha=if(isEnabled)1f else .3f
        }
        val next=button(""){group++;focused=group*20;render()}.apply{
            icon(this,R.drawable.action_chevron_right,"下一组");isEnabled=(group+1)*20<count;isFocusable=isEnabled;alpha=if(isEnabled)1f else .3f
        }
        tools.addView(jump,LinearLayout.LayoutParams(dp(72),dp(36)).apply{leftMargin=dp(8)})
        listOf(previous,next).forEach{tools.addView(it,LinearLayout.LayoutParams(dp(36),dp(36)).apply{leftMargin=dp(6)})}
        content.addView(tools,LinearLayout.LayoutParams(-1,dp(36)).apply{bottomMargin=dp(8)})

        val scroll=ScrollView(activity).apply{isVerticalScrollBarEnabled=false}
        val grid=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL}
        scroll.addView(grid);content.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val cells=mutableListOf<TextView>()
        (group*20 until minOf((group+1)*20,count)).toList().chunked(5).forEachIndexed{rowIndex,indexes->
            val line=row()
            indexes.forEachIndexed{column,index->
                val cell=object:TextView(activity){
                    private val marker=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=TvStyle.text}
                    override fun onDraw(canvas:Canvas){
                        super.onDraw(canvas)
                        if(index==current)canvas.drawRoundRect(width/2f-dp(5),height-dp(6).toFloat(),width/2f+dp(5),height-dp(4).toFloat(),dp(1).toFloat(),dp(1).toFloat(),marker)
                    }
                }.apply{
                    id=View.generateViewId();text="${index+1}";textSize=14f;typeface=DesignTypography.regular(activity)
                    includeFontPadding=false;gravity=Gravity.CENTER;setPadding(0,0,0,0)
                    minHeight=0;minimumHeight=0;isFocusable=true;isFocusableInTouchMode=true
                    paint(this,false,index==current)
                    setOnFocusChangeListener{v,f->paint(v,f,index==current);if(f)focused=index}
                    setOnClickListener{select(index)}
                    contentDescription="第 ${index+1} 集"+(if(index==current)"，当前播放" else "")
                }
                line.addView(cell,LinearLayout.LayoutParams(0,dp(44),1f).apply{rightMargin=if(column==4)0 else dp(8)})
                cells+=cell
            }
            repeat(5-indexes.size){column->line.addView(Space(activity),LinearLayout.LayoutParams(0,dp(44),1f).apply{rightMargin=if(indexes.size+column==4)0 else dp(8)})}
            grid.addView(line,LinearLayout.LayoutParams(-1,dp(44)).apply{bottomMargin=if(rowIndex==3)0 else dp(8)})
        }
        val headers=listOf(jump,previous,next).filter{it.isEnabled}
        cells.forEachIndexed{i,cell->
            cell.nextFocusLeftId=cells[if(i%5==0)i else i-1].id
            cell.nextFocusRightId=cells[if(i%5==4||i==cells.lastIndex)i else i+1].id
            cell.nextFocusDownId=cells[if(i+5<cells.size)i+5 else if(i/5<cells.lastIndex/5)cells.lastIndex else i].id
            cell.nextFocusUpId=if(i>=5)cells[i-5].id else headers[(i*headers.size/5).coerceAtMost(headers.lastIndex)].id
            cell.setOnKeyListener{_,key,event->
                if(event.action!=KeyEvent.ACTION_DOWN)false else{
                    val target=EpisodeNavigation.target(count,group,i,key)
                    if(target!=null){if(event.repeatCount==0){focused=target;group=target/20;render()};true}else false
                }
            }
        }
        headers.forEachIndexed{i,item->
            item.nextFocusLeftId=headers[(i-1).coerceAtLeast(0)].id
            item.nextFocusRightId=headers[(i+1).coerceAtMost(headers.lastIndex)].id
            item.nextFocusUpId=episodesTab.id
            item.nextFocusDownId=cells[(i*5/headers.size).coerceAtMost(cells.lastIndex)].id
        }
        episodesTab.nextFocusDownId=jump.id;playbackTab.nextFocusDownId=jump.id
        dialog.setContentView(content)
        cells[(focused-group*20).coerceIn(0,cells.lastIndex)].requestFocus()
    }
}
