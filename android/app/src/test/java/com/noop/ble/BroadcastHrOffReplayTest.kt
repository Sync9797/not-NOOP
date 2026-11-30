package com.noop.ble

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The "Broadcast heart rate" OFF that could not reach a WHOOP 5/MG is kept for that strap and sent on its
 * next connect ([BroadcastHrOffReplay]). Before this, the connect path re-sent only an ON, so an OFF
 * chosen out of range left the strap advertising its heart rate for good while the switch read off.
 */
class BroadcastHrOffReplayTest {

    private val strap = "my-whoop"
    private val other = "whoop-2"

    @Test fun anOffThatCouldNotBeSentIsKeptForThatStrap() {
        assertEquals(strap, BroadcastHrOffReplay.pendingAfterRequest(on = false, sent = false, deviceId = strap, pending = null))
    }

    @Test fun anOffThatWentOutNeedsNothingKept() {
        assertNull(BroadcastHrOffReplay.pendingAfterRequest(on = false, sent = true, deviceId = strap, pending = null))
        // ...and it settles one kept for this same strap.
        assertNull(BroadcastHrOffReplay.pendingAfterRequest(on = false, sent = true, deviceId = strap, pending = strap))
    }

    @Test fun anOffSentToOneStrapLeavesAnotherStrapsKeptOff() {
        assertEquals(other, BroadcastHrOffReplay.pendingAfterRequest(on = false, sent = true, deviceId = strap, pending = other))
    }

    @Test fun turningItBackOnCancelsAKeptOffWhetherOrNotTheOnWentOut() {
        assertNull(BroadcastHrOffReplay.pendingAfterRequest(on = true, sent = true, deviceId = strap, pending = strap))
        assertNull(BroadcastHrOffReplay.pendingAfterRequest(on = true, sent = false, deviceId = strap, pending = strap))
    }

    @Test fun aKeptOffIsSentOnlyToTheStrapItWasMeantFor() {
        assertTrue(BroadcastHrOffReplay.shouldReplayOff(optedIn = false, pending = strap, deviceId = strap))
        assertFalse(BroadcastHrOffReplay.shouldReplayOff(optedIn = false, pending = other, deviceId = strap))
        assertFalse(BroadcastHrOffReplay.shouldReplayOff(optedIn = false, pending = null, deviceId = strap))
    }

    @Test fun aKeptOffIsNotSentOnceTheUserWantsBroadcastAgain() {
        assertFalse(BroadcastHrOffReplay.shouldReplayOff(optedIn = true, pending = strap, deviceId = strap))
    }
}
