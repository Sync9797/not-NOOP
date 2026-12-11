package com.noop.ble

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * "Sync normally while you sleep" (Not-Noop): with hourly sync on, a night that reaches the end of the data
 * just synced is still in progress, so the next sync comes after 15 minutes instead of an hour. Without it,
 * a night scored from a sync made while the wearer was asleep ended at that sync.
 */
class SleepFastSyncTest {

    private val synced = 1_800_000_000L

    @Test fun aNightReachingTheSyncedEdgeIsInProgress() {
        assertTrue(WhoopBleClient.nightStillInProgress(synced - 60, synced))   // ended a minute before the edge
        assertTrue(WhoopBleClient.nightStillInProgress(synced - 29 * 60, synced))
    }

    @Test fun aNightWithHalfAnHourOfAwakeDataAfterItIsOver() {
        assertFalse(WhoopBleClient.nightStillInProgress(synced - 31 * 60, synced))
        assertFalse(WhoopBleClient.nightStillInProgress(synced - 6 * 3600, synced))
    }

    @Test fun noRecordedSleepIsNoNight() {
        assertFalse(WhoopBleClient.nightStillInProgress(null, synced))
    }

    @Test fun hourlySyncStepsBackToNormalOnlyWhileANightIsInProgressAndTheOptionIsOn() {
        assertFalse(WhoopBleClient.effectiveLowRefresh(lowRefresh = true, sleepFastSync = true, nightInProgress = true))
        assertTrue(WhoopBleClient.effectiveLowRefresh(lowRefresh = true, sleepFastSync = true, nightInProgress = false))
        assertTrue(WhoopBleClient.effectiveLowRefresh(lowRefresh = true, sleepFastSync = false, nightInProgress = true))
        // 15-minute sync stays 15-minute whatever the night is doing.
        assertFalse(WhoopBleClient.effectiveLowRefresh(lowRefresh = false, sleepFastSync = true, nightInProgress = false))
    }

    @Test fun theCadencesAreFifteenMinutesAndAnHour() {
        assertEquals(15 * 60_000L, WhoopBleClient.baseBackfillIntervalMs(lowRefresh = false))
        assertEquals(60 * 60_000L, WhoopBleClient.baseBackfillIntervalMs(lowRefresh = true))
    }
}
