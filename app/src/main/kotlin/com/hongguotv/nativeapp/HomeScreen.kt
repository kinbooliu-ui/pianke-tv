// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

import android.content.Context
import android.graphics.*
import android.text.TextUtils
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.GridLayoutManager
import com.hongguotv.core.L10n
import com.hongguotv.core.Series

class SeriesPreview(context:Context):LinearLayout(context){
 private val title=TextView(context).apply{textSize=30f;setTextColor(TvStyle.text);gravity=Gravity.CENTER;maxLines=1;ellipsize=TextUtils.TruncateAt.END;typeface=android.graphics.Typeface.create(DesignTypography.regular(context),android.graphics.Typeface.BOLD);includeFontPadding=false}
 private val meta=TextView(context).apply{textSize=12f;setTextColor(TvStyle.muted);gravity=Gravity.CENTER;maxLines=1;includeFontPadding=false}
 init{orientation=VERTICAL;val d=resources.displayMetrics.density;setPadding(0,(2*d).toInt(),0,(4*d).toInt());addView(title,LayoutParams(-1,(44*d).toInt()));title.translationY=0f;addView(meta,LayoutParams(-1,(16*d).toInt()).apply{topMargin=(5*d).toInt()});show(null,"")}
 fun show(series:Series?,status:String){title.text=series?.title?:"下一段好故事，从这里开始";meta.text=if(series==null)"浏览片库，选择你想看的剧" else listOf(series.badge,status).filter{it.isNotBlank()}.distinct().joinToString("    ")}
}

/** A single recycled grid owns the hero, local shelves and every appended page. */
class HomeScreen(
 context:Context,private val top:View,private val loadCover:(ImageView,String)->Unit,
 private val selected:(Series,String)->Unit,private val open:(Series,Boolean)->Unit,
 private val actions:(Series,View)->Unit,private val remember:(String)->Unit,
 private val preview:SeriesPreview?=null,private val artwork:(Bitmap)->Unit={},private val rankMode:Boolean=false,
 private val isFavorite:((Series)->Boolean)?=null,private val toggleFavorite:((Series)->Unit)?=null,
 private val typeSwitch:View?=null
):LinearLayout(context){
 data class Entry(val series:Series,val label:String,val resume:Boolean=false,val progress:Int?=null)
 data class Shelf(val key:String,val title:String,val entries:List<Entry>,val more:(()->Unit)?=null)
 data class Position(val focus:String,val shelf:String?,val column:Int,val row:Int,val vertical:Int,val horizontal:Map<String,Int>)
 private val edge get()=if(rankMode)0 else (resources.displayMetrics.widthPixels/24f).toInt()
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 private fun label(t:String,size:Float,color:Int=TvStyle.text)=TextView(context).apply{text=L10n.tr(t);textSize=size;setTextColor(color);includeFontPadding=false;typeface=DesignTypography.regular(context)}
 private val header=LinearLayout(context).apply{orientation=VERTICAL;clipChildren=false;clipToPadding=false}
 private val targets=linkedMapOf<String,View>()
 private val lines=mutableListOf<List<View>>()
 private val horizontal=linkedMapOf<String,HorizontalScrollView>()
 private val entries=mutableListOf<Entry>()
 private val columns=TvViewport.columns(resources.displayMetrics.widthPixels/resources.displayMetrics.density)
 private val grid=object:GridLayoutManager(context,columns){
  override fun onRequestChildFocus(parent:RecyclerView,state:RecyclerView.State,child:View,focused:View?):Boolean {
   return if(parent.getChildAdapterPosition(child)==0)true else super.onRequestChildFocus(parent,state,child,focused)
  }
 }
 private val cards=Cards()
 private val recycler=FadingRecyclerView(context).apply{
  id=View.generateViewId();layoutManager=grid;adapter=cards;itemAnimator=null
  isVerticalScrollBarEnabled=false;clipToPadding=false;setPadding(edge,0,edge,0);isFocusable=true;isFocusableInTouchMode=true
  setOnFocusChangeListener{_,f->if(f)post{focusGrid(0)}}
  addOnScrollListener(object:RecyclerView.OnScrollListener(){override fun onScrolled(rv:RecyclerView,dx:Int,dy:Int){if(dy>=0)checkMore()}})
 }
 private var gallery:CinemaGallery?=null
 private var emptyState:TextView?=null
 private var lastFocus=""
 private var pendingGridIndex:Int?=null
 private var footerOriginIndex=0
 private var shelves=emptyList<Shelf>()
 private var moreAction:(()->Unit)?=null
 private var loading=false
 private var canMore=false
 private var problem:String?=null
 private var endLabel="当前来源内容已显示完"
 var onRetry:(()->Unit)?=null
 val refresh=label("刷新热门",12f).apply{
  id=View.generateViewId();isFocusable=true;isFocusableInTouchMode=true;tag="home:refresh";gravity=Gravity.CENTER
  minHeight=dp(38);minWidth=dp(92);maxLines=1;setPadding(dp(16),dp(6),dp(16),dp(6))
  setOnFocusChangeListener{_,f->background=if(f)DesignGlass(context,true)else null;if(f)lastFocus="home:refresh"}
 }
 init{orientation=VERTICAL;grid.spanSizeLookup=object:GridLayoutManager.SpanSizeLookup(){override fun getSpanSize(position:Int)=if(position==0||position==cards.itemCount-1)columns else 1};addView(recycler,LayoutParams(-1,-1))}
 fun capturePosition():Position{
  val first=grid.findFirstVisibleItemPosition().coerceAtLeast(0)
  return Position(if(gallery?.hasFocus()==true)gallery?.tag.toString()else findFocus()?.tag?.toString()?:lastFocus,null,gallery?.index?:0,first,grid.findViewByPosition(first)?.top?:0,horizontal.mapValues{it.value.scrollX})
 }
 fun restorePosition(p:Position,requestFocus:Boolean=true){
  grid.scrollToPositionWithOffset(p.row.coerceIn(0,(cards.itemCount-1).coerceAtLeast(0)),p.vertical)
  post{
   horizontal.forEach{(key,v)->v.scrollTo(p.horizontal[key]?:0,0)}
   if(requestFocus){val index=entries.indexOfFirst{"waterfall:${it.series.id}"==p.focus};if(index>=0)focusGrid(index,false)else targets[p.focus]?.requestFocus()?:gallery?.requestFocus()}
  }
 }
 fun updateShelves(next:List<Shelf>,requestFocus:Boolean=hasFocus()){val pos=capturePosition();render(next,pos.focus,requestFocus,moreAction,pos)}
 fun updateEntry(shelfKey:String,entry:Entry):Boolean{
  if(shelves.none{it.key==shelfKey&&it.entries.any{e->e.series.id==entry.series.id}})return false
  updateShelves(shelves.map{if(it.key==shelfKey)it.copy(entries=it.entries.map{e->if(e.series.id==entry.series.id)entry else e})else it});return true
 }
 fun refreshSelection(){val id=lastFocus.substringAfter(':');shelves.flatMap{it.entries}.firstOrNull{it.series.id==id}?.let{selected(it.series,it.label)}}
 fun reloadArtwork(){cards.notifyItemRangeChanged(1,entries.size)}
 fun appendEntries(next:List<Entry>){
  val known=entries.mapTo(HashSet()){it.series.id};val fresh=next.filter{known.add(it.series.id)}
  if(fresh.isEmpty())return
  val follow=hasFocus() && (pendingGridIndex!=null || findFocus()?.tag=="home:more");val oldCount=entries.size
  val at=entries.size+1;entries+=fresh
  shelves=shelves.map{if(it.key=="hot")it.copy(entries=entries.toList())else it}
  cards.notifyItemRangeInserted(at,fresh.size)
  if(follow){val target=pendingGridIndex?:oldCount;pendingGridIndex=null;recycler.post{focusGrid(target)}}
 }
 fun pagination(isLoading:Boolean,more:Boolean,error:String?=null,end:String="当前来源内容已显示完"){
  loading=isLoading;canMore=more;problem=error;endLabel=end
  recycler.post{if(!recycler.isComputingLayout)cards.notifyItemChanged(cards.itemCount-1)else recycler.post{cards.notifyItemChanged(cards.itemCount-1)}}
  if(problem!=null && pendingGridIndex!=null && hasFocus())recycler.post{grid.scrollToPositionWithOffset(cards.itemCount-1,dp(20));recycler.post{recycler.findViewHolderForAdapterPosition(cards.itemCount-1)?.itemView?.requestFocus()}}
 }
 private fun checkMore(){
  if(loading||!canMore||problem!=null||entries.isEmpty()||moreAction==null)return
  if(grid.findLastVisibleItemPosition()>=entries.size-12)recycler.post{if(!loading&&canMore&&problem==null)moreAction?.invoke()}
 }
 fun render(next:List<Shelf>,focus:String,requestFocus:Boolean,more:(()->Unit)?,position:Position?=null){
  shelves=next;moreAction=more;loading=false;canMore=more!=null;problem=null
  entries.clear();entries+=next.firstOrNull{it.key=="hot"}?.entries.orEmpty().distinctBy{it.series.id}
  targets.clear();lines.clear();horizontal.clear();header.removeAllViews();buildHeader(next)
  cards.notifyDataSetChanged()
  val wanted=position?.column?:entries.take(10).indexOfFirst{focus=="hot:${it.series.id}"}.coerceAtLeast(0)
  gallery?.choose(wanted.coerceAtMost((minOf(10,entries.size)-1).coerceAtLeast(0)),false)
  top.nextFocusDownId=firstId()
  post{
   if(position!=null)restorePosition(position,requestFocus)
   else if(requestFocus){(targets[focus]?:gallery?:refresh).requestFocus();grid.scrollToPositionWithOffset(0,0)}
  }
 }
 private fun buildHeader(next:List<Shelf>){
  val hot=next.firstOrNull{it.key=="hot"};val entries=hot?.entries.orEmpty();val hero=LinearLayout(context).apply{orientation=VERTICAL;clipChildren=false;clipToPadding=false}
  var rankCount:TextView?=null;var rankFavorite:TextView?=null;var chosenSeries:Series?=null
  (preview?.parent as? android.view.ViewGroup)?.removeView(preview);preview?.let{if(!rankMode){it.setPadding(0,dp(48),0,dp(8));it.translationY=0f;hero.addView(it,LayoutParams(-1,-2))}}
  typeSwitch?.let{switch->switch.translationY=dp(14).toFloat();(switch.parent as? ViewGroup)?.removeView(switch);hero.addView(switch,LayoutParams(-2,-2).apply{gravity=Gravity.CENTER_HORIZONTAL;bottomMargin=dp(4)})}
  gallery=if(entries.isNotEmpty()) CinemaGallery(context,entries.take(10).map{it.series},rankMode,loadCover,{s->lastFocus="hot:${s.id}";remember(s.id);selected(s,s.badge);if(gallery?.hasFocus()==true)grid.scrollToPositionWithOffset(0,0);chosenSeries=s;rankCount?.text="${entries.indexOfFirst{it.series.id==s.id}+1} / ${entries.take(10).size}";rankFavorite?.text=if(isFavorite?.invoke(s)==true)"已收藏"else"收藏"}, {s->open(s,false)},actions,artwork).also{g->
   g.up=top;val h=TvViewport.galleryHeight(resources.displayMetrics.widthPixels,resources.displayMetrics.heightPixels,rankMode,resources.displayMetrics.density);hero.addView(g,LayoutParams(-1,h).apply{topMargin=if(rankMode)0 else dp(8)});entries.take(10).forEach{targets["hot:${it.series.id}"]=g}
  }else null
  emptyState=null
  if(entries.isEmpty())hero.addView(label("正在加载热门…",16f,TvStyle.muted).apply{id=View.generateViewId();gravity=Gravity.CENTER;minHeight=dp(200);emptyState=this},LayoutParams(-1,-2))
  val tools=LinearLayout(context).apply{orientation=HORIZONTAL;gravity=Gravity.CENTER;setPadding(0,0,0,0)};(refresh.parent as? ViewGroup)?.removeView(refresh);val dockTargets=mutableListOf<View>()
  if(rankMode){
   fun dock(text:String,action:()->Unit)=label(text,13f).apply{id=View.generateViewId();isFocusable=true;isFocusableInTouchMode=true;gravity=Gravity.CENTER;minHeight=dp(38);setPadding(dp(14),dp(6),dp(14),dp(6));background=null;setOnFocusChangeListener{_,f->background=if(f)DesignGlass(context,true)else null};setOnClickListener{action()};tools.addView(this,LayoutParams(-2,-2).apply{rightMargin=dp(6)});dockTargets+=this}
   dock("‹ 上一部"){gallery?.moveBy(-1)}
   rankCount=label("1 / ${entries.take(10).size}",13f,TvStyle.muted).also{tools.addView(it,LayoutParams(-2,-2).apply{leftMargin=dp(6);rightMargin=dp(10)})}
   rankFavorite=dock("收藏"){chosenSeries?.let{toggleFavorite?.invoke(it);rankFavorite?.text=if(isFavorite?.invoke(it)==true)"已收藏"else"收藏"}}
   dock("下一部 ›"){gallery?.moveBy(1)}
  }
  fun dockIcon(view:TextView,res:Int){
   val icon=context.getDrawable(res)?.mutate();icon?.setTint(TvStyle.text);icon?.setBounds(0,0,dp(14),dp(14))
   view.setCompoundDrawables(icon,null,null,null);view.compoundDrawablePadding=dp(6)
   HomeCinemaStyle.centerIconLabel(view)
  }
  if(rankMode){rankFavorite?.let{dockIcon(it,R.drawable.action_heart)};dockIcon(refresh,R.drawable.action_arrow_path)}
  if(rankMode){tools.background=DesignGlass(context);tools.setPadding(dp(4),dp(4),dp(4),dp(4))}
  if(rankMode){tools.addView(refresh,LayoutParams(-2,dp(38)));dockTargets+=refresh;targets["home:refresh"]=refresh}
  val all=label(if(rankMode)"完整榜单" else "全部剧集",12f).apply{id=View.generateViewId();tag="home:all";isFocusable=true;isFocusableInTouchMode=true;gravity=Gravity.CENTER;minHeight=dp(38);minWidth=dp(92);maxLines=1;setPadding(dp(16),dp(6),dp(16),dp(6));background=null;setOnFocusChangeListener{_,f->background=if(f)DesignGlass(context,true)else null};setOnClickListener{focusGrid(0)}}
  if(rankMode){dockIcon(all,R.drawable.action_queue_list);tools.addView(all,LayoutParams(-2,dp(38)).apply{leftMargin=dp(12)});targets["home:all"]=all};hero.background=null
  if(rankMode)hero.addView(tools,LayoutParams(-2,-2).apply{gravity=Gravity.CENTER_HORIZONTAL;topMargin=-dp(10)})
  else if(entries.isNotEmpty())hero.addView(DownHintView(context),LayoutParams(dp(40),dp(38)).apply{gravity=Gravity.CENTER_HORIZONTAL;topMargin=-dp(24)})
  if(!rankMode){
   val fadeHeight=(resources.displayMetrics.widthPixels*.020f).toInt()
   hero.addView(Space(context),LayoutParams(-1,fadeHeight))
  }
  header.addView(hero)
  val below=LinearLayout(context).apply{orientation=VERTICAL}
  header.addView(below)
  fun register(view:View,key:String,entry:Entry){view.id=View.generateViewId();view.tag=key;view.isFocusable=true;view.isFocusableInTouchMode=true;view.contentDescription="${entry.series.title}，${entry.label}";targets[key]=view
   view.setOnClickListener{lastFocus=key;remember(entry.series.id);open(entry.series,entry.resume)}
   view.setOnLongClickListener{lastFocus=key;actions(entry.series,view);true}
   view.setOnKeyListener{_,code,event->if(code==KeyEvent.KEYCODE_MENU){if(event.action==KeyEvent.ACTION_UP)actions(entry.series,view);true}else false}
   view.setOnFocusChangeListener{_,f->view.background=DesignGlass(context,f,false,12f);if(f){lastFocus=key;remember(entry.series.id);selected(entry.series,entry.label);revealHeader(view)}}
  }
  fun heading(value:String){below.addView(label(value,18f).apply{setPadding(edge+dp(2),dp(20),edge,dp(12))},LayoutParams(-1,-2))}
  if(!rankMode){
   val locals=next.filter{it.key!="hot"}
   if(locals.none{it.key=="resume"&&it.entries.isNotEmpty()}){heading("接着看");below.addView(label("看过的剧集会保存在这里",13f,TvStyle.muted).apply{setPadding(edge+dp(2),dp(10),edge,dp(18))})}
   locals.filter{it.entries.isNotEmpty()}.forEach{shelf->heading(shelf.title);val sc=object:HorizontalScrollView(context){
     override fun computeScrollDeltaToGetChildRectOnScreen(rect:Rect):Int=super.computeScrollDeltaToGetChildRectOnScreen(Rect(rect).apply{left=(left-edge).coerceAtLeast(0);right+=edge})
    }.apply{isHorizontalScrollBarEnabled=false;clipToPadding=true;setPadding(edge,0,edge,0)};val row=LinearLayout(context).apply{orientation=HORIZONTAL;setPadding(dp(4),dp(4),dp(4),dp(4))};val rowTargets=mutableListOf<View>()
    shelf.entries.forEach{entry->val card=LinearLayout(context).apply{orientation=HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(8),dp(8),dp(10),dp(8));background=DesignGlass(context,false,false,12f)}
     val img=ImageView(context).apply{scaleType=ImageView.ScaleType.FIT_CENTER};card.addView(img,LayoutParams(dp(51),dp(73)));loadCover(img,entry.series.cover)
     val copy=LinearLayout(context).apply{orientation=VERTICAL;setPadding(dp(12),0,0,0)};copy.addView(label(entry.series.title,14f).apply{minLines=2;maxLines=2;ellipsize=TextUtils.TruncateAt.END});copy.addView(label(entry.label,12f,TvStyle.muted).apply{maxLines=1;ellipsize=TextUtils.TruncateAt.END},LayoutParams(-1,-2).apply{topMargin=dp(8)});entry.progress?.let{copy.addView(ProgressBar(context,null,android.R.attr.progressBarStyleHorizontal).apply{max=100;progress=it;progressTintList=android.content.res.ColorStateList.valueOf(TvStyle.accent)},LayoutParams(-1,dp(2)).apply{topMargin=dp(8)})};card.addView(copy,LayoutParams(0,-2,1f));register(card,"${shelf.key}:${entry.series.id}",entry);row.addView(card,LayoutParams(dp(268),dp(94)).apply{rightMargin=dp(12)});rowTargets+=card}
    shelf.more?.let{action->val b=label("查看全部  ›",14f).apply{id=View.generateViewId();tag="${shelf.key}:more";contentDescription="查看全部${shelf.title}";isFocusable=true;isFocusableInTouchMode=true;isClickable=true;gravity=Gravity.CENTER
     background=DesignGlass(context,false,false,12f)
     setOnFocusChangeListener{_,f->background=DesignGlass(context,f,false,12f);if(f){lastFocus=tag.toString();revealHeader(this);sc.smoothScrollTo((left-edge).coerceAtLeast(0),0)}}
     setOnClickListener{action()}};row.addView(b,LayoutParams(dp(100),dp(94)));targets["${shelf.key}:more"]=b;rowTargets+=b}
    sc.addView(row);below.addView(sc);horizontal[shelf.key]=sc;lines+=rowTargets
   }
  }
  heading(if(rankMode)"完整榜单" else "全部剧集")

  val firstLocal=lines.firstOrNull()?.firstOrNull()
  gallery?.down=if(rankMode)dockTargets.firstOrNull()?:all else firstLocal?:recycler
  gallery?.onDown={if(rankMode)(dockTargets.firstOrNull()?:all).requestFocus()else if(firstLocal!=null)focusLocal(firstLocal)else focusGrid(0)}
  (dockTargets+all).forEach{v->
   v.nextFocusUpId=gallery?.id?:top.id;v.nextFocusDownId=firstLocal?.id?:recycler.id
   v.setOnKeyListener{_,key,event->when{
    event.action!=KeyEvent.ACTION_DOWN->false
    key==KeyEvent.KEYCODE_DPAD_UP->{focusHero();true}
    key==KeyEvent.KEYCODE_DPAD_DOWN->{if(firstLocal!=null)focusLocal(firstLocal)else focusGrid(0);true}
    else->false
   }}
  }
  dockTargets.zipWithNext().forEach{(a,b)->a.nextFocusRightId=b.id;b.nextFocusLeftId=a.id}
  dockTargets.lastOrNull()?.nextFocusRightId=all.id;all.nextFocusLeftId=dockTargets.lastOrNull()?.id?:all.id
  lines.forEachIndexed{row,views->views.forEachIndexed{column,v->
   v.nextFocusLeftId=views[(column-1).coerceAtLeast(0)].id;v.nextFocusRightId=views[(column+1).coerceAtMost(views.lastIndex)].id
   v.nextFocusUpId=if(row==0){if(rankMode)all.id else gallery?.id?:top.id}else lines[row-1][column.coerceAtMost(lines[row-1].lastIndex)].id
   v.nextFocusDownId=lines.getOrNull(row+1)?.let{it[column.coerceAtMost(it.lastIndex)].id}?:recycler.id
   v.setOnKeyListener{_,key,event->when{
    key==KeyEvent.KEYCODE_MENU->{if(event.action==KeyEvent.ACTION_UP)shelves.flatMap{it.entries}.firstOrNull{e->e.series.id==v.tag?.toString()?.substringAfter(':')}?.let{actions(it.series,v)};true}
    event.action!=KeyEvent.ACTION_DOWN->false
    key==KeyEvent.KEYCODE_DPAD_LEFT->{views[(column-1).coerceAtLeast(0)].requestFocus();true}
    key==KeyEvent.KEYCODE_DPAD_RIGHT->{views[(column+1).coerceAtMost(views.lastIndex)].requestFocus();true}
    key==KeyEvent.KEYCODE_DPAD_UP->{if(row==0){if(rankMode){grid.scrollToPositionWithOffset(0,0);recycler.post{all.requestFocus()}}else focusHero()}else focusLocal(lines[row-1][column.coerceAtMost(lines[row-1].lastIndex)]);true}
    key==KeyEvent.KEYCODE_DPAD_DOWN->{val next=lines.getOrNull(row+1);if(next==null)focusGrid(0)else focusLocal(next[column.coerceAtMost(next.lastIndex)]);true}
    else->false
   }}
  }}
 }
 private fun focusLocal(view:View){
  val rect=Rect(0,0,view.width,view.height);header.offsetDescendantRectToMyCoords(view,rect)
  grid.scrollToPositionWithOffset(0,-(rect.top-dp(60)).coerceAtLeast(0));recycler.post{view.requestFocus()}
 }
 private fun revealHeader(view:View){val rect=Rect(0,0,view.width,view.height);recycler.offsetDescendantRectToMyCoords(view,rect);val shift=when{rect.top<dp(20)->rect.top-dp(20);rect.bottom>recycler.height-dp(24)->rect.bottom-recycler.height+dp(24);else->0};if(shift!=0)recycler.smoothScrollBy(0,shift)}
 private fun focusGrid(index:Int,scroll:Boolean=true){
  if(entries.isEmpty())return
  val at=index.coerceIn(0,entries.lastIndex)+1
  fun seek(attempt:Int){
   val v=recycler.findViewHolderForAdapterPosition(at)?.itemView
   if(v!=null)v.requestFocus()
   else if(attempt<5){if(scroll)grid.scrollToPositionWithOffset(at,dp(12));recycler.post{seek(attempt+1)}}
  };seek(0)
 }
 private fun focusHero(){grid.scrollToPositionWithOffset(0,0);recycler.post{gallery?.requestFocus()?:top.requestFocus()}}
 fun focusFeatured(){focusHero()}
 fun focusTypes(){grid.scrollToPositionWithOffset(0,0);recycler.post{top.requestFocus()}}
 fun remoteDirection(key:String):Boolean{
  val code=when(key){"up"->KeyEvent.KEYCODE_DPAD_UP;"down"->KeyEvent.KEYCODE_DPAD_DOWN;"left"->KeyEvent.KEYCODE_DPAD_LEFT;"right"->KeyEvent.KEYCODE_DPAD_RIGHT;else->return false}
  val focused=findFocus()?:return false
  val took=focused.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN,code));focused.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP,code));return took
 }
 fun continueCatalog(){focusGrid(entries.lastIndex)}
 fun isFeaturedFocused()=gallery?.hasFocus()==true||entries.isEmpty()
 fun showInitialError(message:String,retry:()->Unit){emptyState?.apply{text="$message\n按确认重试";isFocusable=true;isFocusableInTouchMode=true;setOnClickListener{retry()};setOnFocusChangeListener{_,f->background=if(f)DesignGlass(context,true,false,12f)else null};requestFocus()}}
 fun firstId()=gallery?.id?:(if(rankMode)refresh.id else emptyState?.id?:top.id)
 private inner class Holder(val card:LinearLayout,val image:ImageView,val title:TextView,val meta:TextView):RecyclerView.ViewHolder(card)
 private inner class Cards:RecyclerView.Adapter<RecyclerView.ViewHolder>(){
  override fun getItemCount()=entries.size+2
  override fun getItemViewType(position:Int)=when(position){0->0;itemCount-1->2;else->1}
  override fun onCreateViewHolder(parent:ViewGroup,type:Int):RecyclerView.ViewHolder{
   if(type==0)return object:RecyclerView.ViewHolder(FrameLayout(context).apply{layoutParams=RecyclerView.LayoutParams(-1,-2).apply{leftMargin=-edge;rightMargin=-edge}}){}
   if(type==2)return object:RecyclerView.ViewHolder(label("",12f,TvStyle.muted).apply{id=View.generateViewId();tag="home:more";gravity=Gravity.CENTER;minHeight=dp(70);setPadding(dp(20),dp(16),dp(20),dp(24));isFocusable=true;isFocusableInTouchMode=true;setOnFocusChangeListener{_,f->background=if(f)DesignGlass(context,true)else null}}){}
   val card=LinearLayout(context).apply{orientation=VERTICAL;id=View.generateViewId();isFocusable=true;isFocusableInTouchMode=true;setPadding(0,0,0,dp(8))}
   val image=object:ImageView(context){override fun onMeasure(w:Int,h:Int){val width=MeasureSpec.getSize(w);super.onMeasure(w,MeasureSpec.makeMeasureSpec((width/.7f).toInt(),MeasureSpec.EXACTLY))}}.apply{scaleType=ImageView.ScaleType.FIT_CENTER;clipToOutline=true;outlineProvider=object:ViewOutlineProvider(){override fun getOutline(view:View,outline:Outline){outline.setRoundRect(0,0,view.width,view.height,8*resources.displayMetrics.density)}}}
   val title=label("",13.5f).apply{minLines=2;maxLines=2;ellipsize=TextUtils.TruncateAt.END;setPadding(0,dp(8),0,0)}
   val meta=label("",11f,TvStyle.muted).apply{maxLines=1;ellipsize=TextUtils.TruncateAt.END;setPadding(0,dp(5),0,0)}
   card.addView(image,LayoutParams(-1,-2));card.addView(title,LayoutParams(-1,-2));card.addView(meta,LayoutParams(-1,-2));return Holder(card,image,title,meta)
  }
  override fun onBindViewHolder(holder:RecyclerView.ViewHolder,position:Int){
   if(position==0){val frame=holder.itemView as FrameLayout;if(header.parent!==frame){(header.parent as?ViewGroup)?.removeView(header);frame.removeAllViews();frame.addView(header,FrameLayout.LayoutParams(-1,-2))};return}
   if(position==itemCount-1){val v=holder.itemView as TextView;val actionable=problem!=null;if(!actionable&&v.hasFocus())focusGrid(footerOriginIndex);v.isFocusable=actionable;v.isFocusableInTouchMode=actionable;v.isClickable=actionable;v.background=if(actionable&&v.hasFocus())DesignGlass(context,true)else null;v.text=when{loading->"正在加载更多…";problem!=null->problem;canMore->"已显示 ${entries.size} 部 · 继续向下浏览";else->endLabel};v.setOnClickListener{if(problem!=null)(onRetry?:moreAction)?.invoke()else if(canMore)moreAction?.invoke()};v.setOnKeyListener{_,key,event->if(key==KeyEvent.KEYCODE_DPAD_UP&&event.action==KeyEvent.ACTION_DOWN){pendingGridIndex=null;focusGrid(footerOriginIndex.coerceIn(0,entries.lastIndex));true}else key==KeyEvent.KEYCODE_DPAD_DOWN};return}
   holder as Holder;val index=position-1;val entry=entries[index];val card=holder.card
   card.layoutParams=RecyclerView.LayoutParams(-1,-2).apply{val col=index%columns;val gap=dp(15);leftMargin=col*gap/columns;rightMargin=gap-(col+1)*gap/columns;bottomMargin=dp(18)}
   card.tag="waterfall:${entry.series.id}";card.contentDescription="第 ${index+1} 部，${entry.series.title}，${entry.label}";holder.title.text=entry.series.title;holder.meta.text=entry.label;loadCover(holder.image,entry.series.cover)
   card.background=null;if(android.os.Build.VERSION.SDK_INT>=23)holder.image.foreground=if(card.hasFocus())PosterFocus(resources.displayMetrics.density)else null
   card.setOnClickListener{lastFocus=card.tag.toString();remember(entry.series.id);open(entry.series,entry.resume)}
   card.setOnLongClickListener{lastFocus=card.tag.toString();actions(entry.series,card);true}
   card.setOnFocusChangeListener{_,f->card.background=null;if(android.os.Build.VERSION.SDK_INT>=23)holder.image.foreground=if(f)PosterFocus(resources.displayMetrics.density)else null;if(f){lastFocus=card.tag.toString();remember(entry.series.id);selected(entry.series,entry.label);checkMore()}}
   card.setOnKeyListener{_,key,event->
    if(key==KeyEvent.KEYCODE_MENU){if(event.action==KeyEvent.ACTION_UP)actions(entry.series,card);true}
    else if(event.action!=KeyEvent.ACTION_DOWN)false
    else{val current=holder.bindingAdapterPosition-1
     if(key!=KeyEvent.KEYCODE_DPAD_DOWN)pendingGridIndex=null
     when(key){
      KeyEvent.KEYCODE_DPAD_UP->{if(current<columns)focusHero()else focusGrid(current-columns);true}
      KeyEvent.KEYCODE_DPAD_DOWN->{if(current+columns<entries.size)focusGrid(current+columns)else{footerOriginIndex=current;pendingGridIndex=if(canMore)current+columns else null;checkMore();grid.scrollToPositionWithOffset(current/columns*columns+1,dp(12));if(problem!=null)recycler.post{recycler.findViewHolderForAdapterPosition(itemCount-1)?.itemView?.requestFocus()}};true}
      KeyEvent.KEYCODE_DPAD_LEFT->{if(current%columns>0)focusGrid(current-1);true}
      KeyEvent.KEYCODE_DPAD_RIGHT->{if(current%columns<columns-1&&current<entries.lastIndex)focusGrid(current+1);true}
      else->false
     }
    }
   }
  }
 }
}
