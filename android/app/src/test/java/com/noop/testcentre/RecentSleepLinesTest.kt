package com.noop.testcentre

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

/** The export's per-session line ([AndroidDiagnostics.sleepSessionLine], Not-Noop): local start and end,
 *  length, storage id and whether it was hand-edited, so a night ending early can be checked by its times. */
class RecentSleepLinesTest {

    @Test fun aNightReadsInLocalTimeWithItsLength() {
        val saved = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
            // 2026-12-08 23:10 EST to 2026-12-09 05:58 EST.
            val start = 1796789400L
            val end = start + 6 * 3600 + 48 * 60
            assertEquals(
                "Tue 08 Dec 23:10 -> Wed 09 Dec 05:58  (6h48m)  id=my-whoop-noop  edited=no",
                AndroidDiagnostics.sleepSessionLine(start, end, "my-whoop-noop", userEdited = false),
            )
        } finally {
            TimeZone.setDefault(saved)
        }
    }
}
