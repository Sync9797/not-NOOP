package com.noop.ble

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Nap detection must not offer part of a recorded sleep ([NapNightGuard], Not-Noop). The case that
 * caused it: hourly sync scored a night from a sync made while the wearer was still asleep (stored night
 * 23:00 to 07:10), the next sync offered the still stretch after it as a nap, and keeping that nap froze
 * the night at 07:10 instead of the real 07:30 wake.
 */
class NapNightGuardTest {

    private val h = 3600L
    private val m = 60L

    /** A stored night 23:00 to 07:10, in seconds from an arbitrary midnight-aligned origin. */
    private val night = listOf((23 * h) to (31 * h + 10 * m))

    @Test fun aStretchOverlappingTheNightIsPartOfIt() {
        // 06:40 to 07:30: the last still stretch, overlapping the stored night's end.
        assertTrue(NapNightGuard.belongsToSleep(30 * h + 40 * m, 31 * h + 30 * m, night))
    }

    @Test fun aStretchStartingRightAfterACutShortNightIsItsTail() {
        // 07:12 to 07:40: starts two minutes after the stored (cut-short) end.
        assertTrue(NapNightGuard.belongsToSleep(31 * h + 12 * m, 31 * h + 40 * m, night))
    }

    @Test fun aStretchWithinTheHourAfterWakingIsStillTreatedAsTheNight() {
        // 08:05 to 08:30: 55 minutes after the stored end, inside one hourly-sync interval.
        assertTrue(NapNightGuard.belongsToSleep(32 * h + 5 * m, 32 * h + 30 * m, night))
    }

    @Test fun anAfternoonNapIsStillOffered() {
        // 14:00 to 14:40, hours after the night.
        assertFalse(NapNightGuard.belongsToSleep(38 * h, 38 * h + 40 * m, night))
    }

    @Test fun aStretchOneHourAndABitAfterWakingIsANap() {
        // 08:11 to 08:40: just past the one-hour grace.
        assertFalse(NapNightGuard.belongsToSleep(32 * h + 11 * m, 32 * h + 40 * m, night))
    }

    @Test fun aStretchBeforeTheNightIsNotBlockedByIt() {
        // 21:00 to 21:40, ending before the night begins.
        assertFalse(NapNightGuard.belongsToSleep(21 * h, 21 * h + 40 * m, night))
    }

    @Test fun noRecordedSleepMeansNothingToBelongTo() {
        assertFalse(NapNightGuard.belongsToSleep(30 * h, 31 * h, emptyList()))
    }
}
