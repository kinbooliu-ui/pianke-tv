package com.hongguotv.nativeapp
import org.junit.Assert.*
import org.junit.Test
class EpisodeNavigationTest {
 @Test fun downAtBottomContinuesSameColumn(){
  for(col in 0..4)assertEquals(20+col,EpisodeNavigation.target(60,0,15+col,20))
 }
 @Test fun partialLastGroupClampsToExistingCell(){assertEquals(22,EpisodeNavigation.target(23,0,19,20))}
 @Test fun horizontalEdgesKeepRowAcrossGroups(){
  assertEquals(30,EpisodeNavigation.target(60,0,14,22))
  assertEquals(14,EpisodeNavigation.target(60,1,10,21))
 }
 @Test fun finalGroupAndOrdinaryMovesStayWithinGrid(){
  assertNull(EpisodeNavigation.target(23,1,2,20));assertNull(EpisodeNavigation.target(23,1,2,22))
  assertNull(EpisodeNavigation.target(60,0,6,20));assertNull(EpisodeNavigation.target(60,0,0,21))
 }
 @Test fun upwardRouteKeepsHeaderAccessible(){assertNull(EpisodeNavigation.target(60,1,0,19))}
 @Test fun emptyAndInvalidCellsNeverNavigate(){assertNull(EpisodeNavigation.target(0,0,0,20));assertNull(EpisodeNavigation.target(23,1,4,20))}
}
