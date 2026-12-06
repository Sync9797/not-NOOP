package com.noop.data

import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * What [WhoopRepository.addManualNap] reports (Not-Noop): the detected-nap review drops its card only when
 * the nap is really in the store. True for a fresh nap and for one already saved by an earlier tap; false
 * only for a window the edit guard refuses. Driven against a real Room database.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class AddManualNapResultTest {

    private val app get() = RuntimeEnvironment.getApplication()

    @Before fun freshDatabase() = WhoopDatabase.close()

    @After fun releaseDatabase() = WhoopDatabase.close()

    /** Room refuses main-thread access. */
    private fun <T> offMain(block: () -> T): T {
        var out: Result<T>? = null
        val t = Thread { out = runCatching(block) }
        t.start()
        t.join()
        return out!!.getOrThrow()
    }

    private fun repo() = WhoopRepository(WhoopDatabase.get(app).whoopDao())

    private fun napRows(): Int = offMain {
        WhoopDatabase.get(app).openHelper.readableDatabase
            .query("SELECT COUNT(*) FROM sleepSession WHERE userEdited = 1").use { c -> c.moveToFirst(); c.getInt(0) }
    }

    private val now get() = System.currentTimeMillis() / 1000L

    @Test fun aValidNapIsSavedAndReported() {
        val start = now - 3 * 3600
        assertTrue(offMain { runBlocking { repo().addManualNap("my-whoop", start, start + 25 * 60) } })
        assertEquals(1, napRows())
    }

    @Test fun theSameNapTwiceIsStillReportedAsSavedAndStoredOnce() {
        val start = now - 3 * 3600
        assertTrue(offMain { runBlocking { repo().addManualNap("my-whoop", start, start + 25 * 60) } })
        assertTrue(offMain { runBlocking { repo().addManualNap("my-whoop", start, start + 25 * 60) } })
        assertEquals(1, napRows())
    }

    @Test fun aRefusedWindowIsReportedAndNothingIsSaved() {
        val start = now - 3 * 3600
        assertFalse("inverted", offMain { runBlocking { repo().addManualNap("my-whoop", start, start - 60) } })
        assertFalse("in the future", offMain { runBlocking { repo().addManualNap("my-whoop", now + 3600, now + 5400) } })
        assertEquals(0, napRows())
    }
}
