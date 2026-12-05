package com.hongguotv.nativeapp

import com.hongguotv.core.StreamInfo

/** 原有普通档优先、兼容档兜底的顺序；正式播放和预加载共用同一个计划。 */
object PlaybackTierPlan {
    fun key(tier:StreamInfo)="${tier.codec}|${tier.qNum}"
    fun candidates(tiers:List<StreamInfo>,cap:Int,softCap:Int,failed:Set<String> = emptySet()):List<StreamInfo> {
        val normal=tiers.filter { it.codec!="bytevc2" && key(it) !in failed }.sortedByDescending { it.qNum }
        val ordinary=normal.filter { it.qNum in 1..cap }.ifEmpty { normal.take(1) }
        val soft=tiers.filter { it.codec=="bytevc2" && key(it) !in failed }.sortedByDescending { it.qNum }
        return ordinary+soft.filter { it.qNum in 1..softCap }.ifEmpty { soft.takeLast(1) }
    }
    fun reusable(stream:StreamInfo,available:List<StreamInfo>?,cap:Int,softCap:Int,failed:Set<String> = emptySet()):Boolean {
        if(key(stream) in failed) return false
        val expected=available?.let { candidates(it,cap,softCap,failed).firstOrNull() }
        // 未知档位仅在拿到同一片源计划后复用，不能让旧的低档缓存冒充当前设置。
        return if(expected!=null) key(expected)==key(stream)
            else stream.codec!="bytevc2" && stream.qNum==cap && stream.qNum>0
    }
    fun forSelected(selected:StreamInfo,available:List<StreamInfo>?,cap:Int,softCap:Int):List<StreamInfo> {
        val plan=candidates(available.orEmpty(),cap,softCap)
        return if(plan.any { key(it)==key(selected) }) plan else listOf(selected)+plan
    }
    fun next(plan:List<StreamInfo>,active:StreamInfo?,failed:Set<String>,ceiling:Int):Int? {
        val index=plan.indexOfFirst { active!=null && key(it)==key(active) }
        if(index<0) return null
        for(i in index+1 until plan.size) {
            val tier=plan[i]
            if(key(tier) in failed) continue
            return if(tier.codec=="bytevc2") 0 else tier.qNum
        }
        for(i in index-1 downTo 0) {
            val tier=plan[i]
            if(key(tier) !in failed && tier.codec!="bytevc2" && tier.qNum<=ceiling) return tier.qNum
        }
        return null
    }
}
