package com.hongguotv.nativeapp

/** 视频实际尺寸优先于片源标签；竖屏视频以短边标示清晰度。 */
object PlaybackResolution {
    fun label(width:Int,height:Int,fallback:String):String =
        if(width>0 && height>0) "${minOf(width,height)}P"
        else fallback.takeIf { it.isNotBlank() && it!="自动" } ?: "检测中"
}
