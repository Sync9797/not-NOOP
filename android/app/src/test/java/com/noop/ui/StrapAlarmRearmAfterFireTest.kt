package com.noop.ui

import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Not-Noop: when the strap reports its alarm fired (event 57), the next morning must be armed. The strap's
 * alarm is a single time that clears itself on firing, and the handler only posted a notification, so a strap
 * that stayed connected kept no alarm for the next day. The handler lives in the view model's init, which a
 * JVM test cannot construct (it needs the process-wide app), so this audits the source.
 */
class StrapAlarmRearmAfterFireTest {

    @Test fun theFiredHandlerReArmsTheStrap() {
        val userDir = File(System.getProperty("user.dir") ?: ".")
        val src = listOf(
            "src/main/java/com/noop/ui/AppViewModel.kt",
            "app/src/main/java/com/noop/ui/AppViewModel.kt",
            "android/app/src/main/java/com/noop/ui/AppViewModel.kt",
        ).map { File(userDir, it) }.firstOrNull { it.isFile }
        assumeTrue("AppViewModel.kt not locatable from $userDir", src != null)
        val handler = src!!.readText().substringAfter("ble.onSmartAlarmFired = {").substringBefore("\n        }")
        assertTrue("the fired handler must re-arm the strap alarm", handler.contains("reconcileStrapAlarm()"))
        assertTrue("and still post the notification", handler.contains("SmartAlarmNotifier.onFired"))
    }

    @Test fun theReArmWaitsAMinuteSoTheNextOccurrenceIsPicked() {
        val userDir = File(System.getProperty("user.dir") ?: ".")
        val src = listOf(
            "src/main/java/com/noop/ui/AppViewModel.kt",
            "app/src/main/java/com/noop/ui/AppViewModel.kt",
            "android/app/src/main/java/com/noop/ui/AppViewModel.kt",
        ).map { File(userDir, it) }.firstOrNull { it.isFile }
        assumeTrue("AppViewModel.kt not locatable from $userDir", src != null)
        assertTrue(src!!.readText().contains("STRAP_ALARM_REARM_AFTER_FIRE_MS = 60_000L"))
    }
}
