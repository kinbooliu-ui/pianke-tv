package com.hongguotv.nativeapp
import org.junit.Assert.assertEquals
import org.junit.Test
class PlaybackResolutionTest {
    @Test fun actualSizeOverridesIncorrectSourceLabel() { assertEquals("1080P",PlaybackResolution.label(1920,1080,"360P")) }
    @Test fun realLowResolutionIsNeverAdvertisedAsRequested1080() { assertEquals("360P",PlaybackResolution.label(640,360,"1080P")) }
    @Test fun portraitUsesShortEdge() { assertEquals("1080P",PlaybackResolution.label(1080,1920,"自动")) }
    @Test fun unknownSourceWaitsForVideoFormat() { assertEquals("检测中",PlaybackResolution.label(-1,-1,"自动")) }
}
