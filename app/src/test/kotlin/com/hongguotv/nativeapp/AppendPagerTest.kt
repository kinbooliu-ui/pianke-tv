package com.hongguotv.nativeapp
import org.junit.Assert.*
import org.junit.Test
class AppendPagerTest {
 private fun pager()=AppendPager<String>({it})
 @Test fun continuesBeyondOldLimitWithoutDuplicates(){
  val p=pager();p.reset(1,(0 until 20).map{it.toString()},true)
  repeat(24){batch->val t=p.begin()!!;assertNull(p.begin());val start=(batch+1)*20
   val a=p.complete(t,(start-2 until start+20).map{it.toString()},true)!!
   assertEquals(20,a.fresh.size);assertEquals((batch+2)*20,a.all.size)
  };assertEquals(25,p.page)
 }
 @Test fun retryRetainsPageAndIgnoresStaleResponses(){
  val p=pager();p.reset(1,listOf("a"),true);val old=p.begin()!!;p.reset(1,listOf("b"),true)
  assertNull(p.complete(old,listOf("old"),false));val t=p.begin()!!;assertTrue(p.fail(t));assertNull(p.begin())
  val retry=p.begin(true)!!;assertEquals(2,retry.page);assertEquals(listOf("b","c"),p.complete(retry,listOf("c","c"),true)!!.all)
 }
 @Test fun emptyAndSourceLimitAreNotFalseEnd(){
  val p=pager();p.reset(1,listOf("a"),true);p.complete(p.begin()!!,listOf("a"),true)
  assertEquals(AppendPager.Phase.PAUSED,p.phase);assertTrue(p.hasMore);assertNull(p.begin());assertNotNull(p.begin(true))
  p.reset(99,listOf("a"),true);p.complete(p.begin()!!,listOf("b"),true)
  assertEquals(AppendPager.Phase.LIMIT,p.phase);assertNull(p.begin(true))
  p.reset(1,listOf("a"),false);assertEquals(AppendPager.Phase.END,p.phase)
 }
}
