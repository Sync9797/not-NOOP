package com.noop.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The frame-rate caps ([FrameCap], Not-Noop battery work): the Apple app's rates, and a publish rule
 * that keeps a 60 Hz panel at every frame under a 60 fps cap while thinning a 120 Hz one.
 */
class FrameCapTest {

    /** Frames published in [seconds] of panel time at [panelHz] under [maxFps], with the same
     *  accumulate-then-publish rule the clock uses. */
    private fun published(panelHz: Int, maxFps: Int, seconds: Int = 10): Int {
        val frame = 1.0 / panelHz
        var pending = 0.0
        var n = 0
        repeat(panelHz * seconds) {
            pending += frame
            if (FrameCap.shouldPublish(pending, maxFps)) { n++; pending = 0.0 }
        }
        return n
    }

    @Test fun theCapsAreTheAppleRates() {
        assertEquals(60, FrameCap.VESSEL_FPS)
        assertEquals(30, FrameCap.TUBE_FPS)
        assertEquals(20, FrameCap.SKY_FPS)
    }

    @Test fun aSixtyHertzPanelKeepsEveryFrameUnderTheVesselCap() {
        assertEquals(600, published(panelHz = 60, maxFps = 60))
    }

    @Test fun aHundredTwentyHertzPanelIsHalvedUnderTheVesselCap() {
        assertEquals(600, published(panelHz = 120, maxFps = 60))
    }

    @Test fun theSkyRedrawsTwentyTimesASecond() {
        assertEquals(200, published(panelHz = 60, maxFps = 20))
        assertEquals(200, published(panelHz = 120, maxFps = 20))
    }

    @Test fun theTubeRedrawsThirtyTimesASecond() {
        assertEquals(300, published(panelHz = 60, maxFps = 30))
        assertEquals(300, published(panelHz = 120, maxFps = 30))
    }

    @Test fun lessThanAFrameOfTimeIsNotPublished() {
        assertFalse(FrameCap.shouldPublish(0.010, 20))
        assertTrue(FrameCap.shouldPublish(0.049, 20))
    }

    @Test fun theAtmosphereLoopIsTheSameEightySecondLinearRestart() {
        assertEquals(0f, atmospherePhaseAt(0.0), 0f)
        assertEquals(0.5f, atmospherePhaseAt(40.0), 1e-6f)
        assertEquals(0.25f, atmospherePhaseAt(100.0), 1e-6f)   // restarts at 80 s
    }
}
