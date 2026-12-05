package com.hongguotv.nativeapp

/** 依据窗口和用户字号档位适配，不按品牌或电视英寸数降画质。 */
object TvViewport {
    fun densityDpi(width:Int,height:Int,factor:Float):Int {
        val f=factor.takeIf { it.isFinite() && it>0 } ?: 1f
        return (minOf(width.coerceAtLeast(1)/960f,height.coerceAtLeast(1)/540f)*160f*f).toInt().coerceAtLeast(1)
    }
    fun emptyArtHeight(heightDp:Float)=(heightDp-360f).toInt().coerceIn(48,160)
    fun columns(widthDp:Float)=((widthDp*11f/12f+14f)/134f).toInt().coerceIn(3,6)
    fun galleryHeight(width:Int,height:Int,ranked:Boolean,density:Float=minOf(width/960f,height/540f))=minOf((width*(if(ranked)660f else 548f)/1920f).toInt(),(height*(if(ranked).62f else .51f)).toInt(),height-((if(ranked)200f else 260f)*density).toInt()).coerceAtLeast(1)
}

data class PlaybackBuffers(val minMs:Int,val maxMs:Int,val readyMs:Int,val rebufferMs:Int,val bytes:Int) {
    companion object {
        fun forMemory(lowRam:Boolean,memoryClassMb:Int):PlaybackBuffers = when {
            lowRam || memoryClassMb<=128 -> PlaybackBuffers(5000,15000,1000,3000,8*1024*1024)
            memoryClassMb<=192 -> PlaybackBuffers(10000,30000,1000,4000,16*1024*1024)
            else -> PlaybackBuffers(20000,50000,1000,5000,32*1024*1024)
        }
    }
}
