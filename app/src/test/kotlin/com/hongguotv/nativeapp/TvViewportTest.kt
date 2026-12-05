package com.hongguotv.nativeapp
import org.junit.Assert.*
import org.junit.Test
class TvViewportTest {
 @Test fun standard7201080And4kKeepTheSameDesignCanvas(){
  for((w,h) in listOf(1280 to 720,1920 to 1080,3840 to 2160)){
   val d=TvViewport.densityDpi(w,h,1f)/160f
   assertEquals(960f,w/d,2f);assertEquals(540f,h/d,2f);assertEquals(6,TvViewport.columns(w/d))
  }
 }
 @Test fun ultrawideKeepsEnoughVerticalSpaceAndPosterHeight(){
  val d=TvViewport.densityDpi(2560,1080,1f)/160f
  assertTrue(1080/d>=540f);assertTrue(TvViewport.galleryHeight(2560,1080,false)<=551)
 }
 @Test fun largerTextUsesFewerColumnsInsteadOfTinyOrOverlappingCards(){
  val d=TvViewport.densityDpi(1920,1080,1.45f)/160f
  assertEquals(4,TvViewport.columns(1920/d));assertEquals(3,TvViewport.columns(400f))
 }
 @Test fun originalGalleryGeometryIsRetainedOn169(){
  assertEquals(548,TvViewport.galleryHeight(1920,1080,false));assertEquals(660,TvViewport.galleryHeight(1920,1080,true))
 }
 @Test fun enlargedHomeLeavesRoomForTheTitleAndDownHint(){
  assertTrue(TvViewport.galleryHeight(1920,1080,false,2.9f)<=326)
 }
 @Test fun emptyIllustrationRespectsCompactWindowWithoutGrowingTheScreen(){
  assertEquals(160,TvViewport.emptyArtHeight(540f));assertEquals(48,TvViewport.emptyArtHeight(372f));assertTrue(TvViewport.emptyArtHeight(469f) in 48..160)
 }
 @Test fun lowMemoryChangesBuffersNotQualityChoices(){
  val low=PlaybackBuffers.forMemory(true,256);val normal=PlaybackBuffers.forMemory(false,256)
  assertTrue(low.bytes<normal.bytes);assertTrue(low.minMs>=low.rebufferMs)
  assertEquals(32*1024*1024,normal.bytes);assertEquals(listOf(480,720,1080),com.hongguotv.core.PlaybackQuality.options)
 }
}
