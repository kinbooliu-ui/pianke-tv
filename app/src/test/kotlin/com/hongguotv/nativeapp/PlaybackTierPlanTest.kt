package com.hongguotv.nativeapp
import com.hongguotv.core.StreamInfo
import org.junit.Assert.*
import org.junit.Test
class PlaybackTierPlanTest {
 private fun t(q:Int,codec:String="h264")=StreamInfo("https://example.com/$q",null,"${q}P",codec,q)
 @Test fun selected1080DoesNotReuseAnOld360Preview(){
  assertFalse(PlaybackTierPlan.reusable(t(360),listOf(t(360),t(1080)),1080,360))
  assertTrue(PlaybackTierPlan.reusable(t(1080),listOf(t(1080),t(360)),1080,360))
 }
 @Test fun noKnownLadderCannotPromoteAnUnknownOrLowPreview(){
  assertFalse(PlaybackTierPlan.reusable(t(360),null,1080,360))
  assertFalse(PlaybackTierPlan.reusable(t(0),null,1080,360))
 }
 @Test fun trueLowOnlySourceIsRetainedWithoutPretendingItIs1080(){
  val low=t(360);assertTrue(PlaybackTierPlan.reusable(low,listOf(low),1080,360))
  assertEquals(360,PlaybackTierPlan.candidates(listOf(low),1080,360).first().qNum)
 }
 @Test fun keepsOriginalNormalFirstAndIndependentSoftPreference(){
  assertEquals(listOf(1080,720,360),PlaybackTierPlan.candidates(listOf(t(360,"bytevc2"),t(720),t(1080),t(1080,"bytevc2")),1080,360).map{it.qNum})
 }
 @Test fun explicit720CannotReuse1080CachedStream(){
  assertFalse(PlaybackTierPlan.reusable(t(1080),listOf(t(1080),t(720)),720,360))
 }
 @Test fun failedDecoderMovesToNextTierWithoutRetryingDeadSoftTier(){
  val high=t(1080);val mid=t(720);val soft=t(360,"bytevc2")
  assertEquals(720,PlaybackTierPlan.next(listOf(high,mid,soft),high,setOf(PlaybackTierPlan.key(high)),1080))
  assertNull(PlaybackTierPlan.next(listOf(high,mid,soft),mid,setOf(PlaybackTierPlan.key(high),PlaybackTierPlan.key(soft)),1080))
 }
 @Test fun newEpisodePlanCannotInheritPreviousEpisodeLadder(){
  val selected=t(720);val fresh=PlaybackTierPlan.forSelected(selected,listOf(selected,t(480)),1080,360)
  assertEquals(listOf(720,480),fresh.map{it.qNum});assertFalse(fresh.any{it.qNum==1080})
 }
 @Test fun originalPreferencesRemainUnchanged(){
  assertEquals(listOf(480,720,1080),com.hongguotv.core.PlaybackQuality.options)
 }
}
