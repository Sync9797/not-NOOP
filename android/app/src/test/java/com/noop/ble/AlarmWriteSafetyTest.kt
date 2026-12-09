package com.noop.ble

import com.noop.protocol.CommandNumber
import com.noop.ble.WhoopBleClient.Companion.AlarmVerify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A changed strap alarm must actually reach the strap (Not-Noop). From a strap log on 2026-12-08: the arm's
 * SET_CLOCK frames (sent without response) were still going out when SET_ALARM_TIME came back BUSY; a
 * SET_CLOCK completion then arrived, #791 took it for the held frame's and dropped the retry, so the strap
 * kept the previous 06:00 alarm and buzzed at 06:00. The readback right after showed 06:00, and nothing
 * acted on it.
 */
class AlarmWriteSafetyTest {

    @Test fun alarmAndClockWritesAreNeverDroppedAsDelivered() {
        for (cmd in listOf(CommandNumber.SET_ALARM_TIME, CommandNumber.DISABLE_ALARM,
            CommandNumber.SET_CLOCK, CommandNumber.TOGGLE_REALTIME_HR)) {
            assertTrue(cmd.name, WhoopBleClient.neverDropBusyRetry(cmd))
        }
    }

    @Test fun commandsWhereADuplicateHarmsKeepTheDuplicateGuard() {
        // #791's reported case: one GET_DATA_RANGE produced three responses after busy-retries.
        assertFalse(WhoopBleClient.neverDropBusyRetry(CommandNumber.GET_DATA_RANGE))
        assertFalse(WhoopBleClient.neverDropBusyRetry(null))
    }

    @Test fun theLoggedCaseResendsTheNewAlarm() {
        // NOOP set 06:40 (1796816400); the strap still reported 06:00 (1796814000).
        assertEquals(AlarmVerify.RESEND,
            WhoopBleClient.alarmVerifyAction(1796816400L, 1796814000L, resends = 0))
    }

    @Test fun aMatchingReadbackConfirms() {
        assertEquals(AlarmVerify.MATCH,
            WhoopBleClient.alarmVerifyAction(1796816400L, 1796816400L, resends = 0))
    }

    @Test fun aDisarmIsConfirmedByNoAlarmAndResentOtherwise() {
        assertEquals(AlarmVerify.MATCH, WhoopBleClient.alarmVerifyAction(0L, 0L, resends = 0))
        assertEquals(AlarmVerify.RESEND,
            WhoopBleClient.alarmVerifyAction(0L, 1796814000L, resends = 0))
    }

    @Test fun anArmThatDidNotPersistIsResent() {
        assertEquals(AlarmVerify.RESEND,
            WhoopBleClient.alarmVerifyAction(1796816400L, 0L, resends = 1))
    }

    @Test fun reSendingIsBoundedThenGivesUpLoudly() {
        assertEquals(AlarmVerify.GIVE_UP,
            WhoopBleClient.alarmVerifyAction(1796816400L, 1796814000L, resends = WhoopBleClient.MAX_ALARM_RESENDS))
    }

    @Test fun nothingPendingOrAnUnreadableReplyChangesNothing() {
        // The user's own "Check what the strap has stored", with no arm waiting to be confirmed.
        assertEquals(AlarmVerify.NOTHING_PENDING,
            WhoopBleClient.alarmVerifyAction(null, 1796814000L, resends = 0))
        assertEquals(AlarmVerify.NOTHING_PENDING,
            WhoopBleClient.alarmVerifyAction(1796816400L, null, resends = 0))
    }
}
