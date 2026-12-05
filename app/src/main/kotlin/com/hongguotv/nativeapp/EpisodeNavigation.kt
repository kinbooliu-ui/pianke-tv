// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

/** Cross-group focus only; confirming a cell remains the only way to play it. */
internal object EpisodeNavigation {
    fun target(count:Int,group:Int,cell:Int,key:Int):Int? {
        val start=group*20
        val size=minOf(20,count-start)
        if(size<=0 || cell !in 0 until size)return null
        return when {
            key==20 && cell+5>=size && start+20<count -> minOf(start+20+cell%5,count-1)
            key==22 && (cell%5==4 || cell==size-1) && start+20<count -> minOf(start+20+(cell/5)*5,count-1)
            key==21 && cell%5==0 && group>0 -> start-20+(cell/5)*5+4
            else -> null
        }
    }
}
