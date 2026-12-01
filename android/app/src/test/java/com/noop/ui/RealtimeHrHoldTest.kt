package com.noop.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * When a screen that shows live heart rate holds the strap's stream ([HoldRealtimeHrWhileVisible],
 * Not-Noop battery work): while visible always; once the app is hidden, only if something running (a
 * workout started from Live) still needs it; and never taken while hidden.
 */
class RealtimeHrHoldTest {

    @Test fun aVisibleScreenHoldsTheStream() {
        assertTrue(realtimeHoldWanted(visible = true, held = false, keepWhileHidden = false))
        assertTrue(realtimeHoldWanted(visible = true, held = true, keepWhileHidden = false))
    }

    @Test fun pressingHomeReleasesItWhenNothingNeedsIt() {
        assertFalse(realtimeHoldWanted(visible = false, held = true, keepWhileHidden = false))
    }

    @Test fun aWorkoutInProgressKeepsItWhileHidden() {
        assertTrue(realtimeHoldWanted(visible = false, held = true, keepWhileHidden = true))
    }

    @Test fun itIsNeverTakenWhileHidden() {
        assertFalse(realtimeHoldWanted(visible = false, held = false, keepWhileHidden = true))
    }
}
