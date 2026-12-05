// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

/** Monotonic 30-minute cadence; delayed foreground eligibility never loses a due refresh. */
internal class HomeRefreshPolicy(private val intervalMs:Long=30*60_000L,private val retryMs:Long=60_000L){
 private var nextAttemptAt=0L
 fun due(now:Long,eligible:Boolean)=eligible&&now>=nextAttemptAt
 fun succeeded(now:Long){nextAttemptAt=now+intervalMs}
 fun failed(now:Long){nextAttemptAt=now+retryMs}
}
