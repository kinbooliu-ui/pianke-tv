package com.hongguotv.nativeapp
import org.junit.Assert.*
import org.junit.Test
class HomeRefreshPolicyTest {
 @Test fun refreshesAtThirtyMinutesNotBefore(){val p=HomeRefreshPolicy();p.succeeded(50);assertFalse(p.due(50+30*60_000L-1,true));assertTrue(p.due(50+30*60_000L,true))}
 @Test fun playingOrBackgroundDefersWithoutLosingDeadline(){val p=HomeRefreshPolicy();p.succeeded(0);assertFalse(p.due(40*60_000L,false));assertTrue(p.due(40*60_000L,true))}
 @Test fun failureBacksOffInsteadOfRetryingEveryTick(){val p=HomeRefreshPolicy();p.failed(100);assertFalse(p.due(60_099,true));assertTrue(p.due(60_100,true))}
 @Test fun successStartsANewFullInterval(){val p=HomeRefreshPolicy();p.succeeded(0);p.succeeded(30*60_000L);assertFalse(p.due(59*60_000L,true));assertTrue(p.due(60*60_000L,true))}
}
