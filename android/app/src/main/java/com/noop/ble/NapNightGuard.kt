package com.noop.ble

/**
 * Keeps nap detection away from sleep that is already recorded (Not-Noop).
 *
 * The detector judges the last four hours after a sync and offers the longest still stretch of 20-90
 * minutes. It never looked at recorded sleep, so the end of a night (lying still between turns) could be
 * offered as a "nap". That was harmless while the stored night was already whole, but with hourly sync
 * a night can be scored from a sync made while the wearer is still asleep, and the stretch after it is
 * exactly what gets offered. Keeping it saved a hand-edited session, and the re-score refuses to grow a
 * night over a hand-edited session, so the night stayed cut short, about an hour early.
 *
 * A still stretch is part of a recorded sleep when it overlaps one, or starts within [GRACE_S] of one
 * ending (the tail of a night scored before the wearer woke). Such a stretch is never offered, and an
 * already-queued one is not saved when kept.
 */
internal object NapNightGuard {
    /** One sync interval at its longest (hourly sync): a night cut at a sync can be this much short. */
    const val GRACE_S: Long = 60 * 60L

    /** Whether `[start, end)` belongs to one of the recorded [sleeps] (`start` to `end` pairs). Pure. */
    fun belongsToSleep(start: Long, end: Long, sleeps: List<Pair<Long, Long>>): Boolean =
        sleeps.any { (sleepStart, sleepEnd) ->
            val overlaps = start < sleepEnd && end > sleepStart
            val justAfter = start >= sleepEnd && start - sleepEnd <= GRACE_S
            overlaps || justAfter
        }

    /** How far back to read recorded sleep for a stretch starting at `start`: a whole night before it. */
    const val LOOKBACK_S: Long = 36 * 3600L

    /**
     * The recorded sleep (imported nights, the app's own nights, and naps already kept) that could
     * overlap or have just ended before `[start, end)`, as effective `start` to `end` pairs. The read is
     * by session START, so it reaches back [LOOKBACK_S] to catch a night that began the evening before.
     */
    suspend fun recordedSleepNear(
        repo: com.noop.data.WhoopRepository,
        deviceId: String,
        start: Long,
        end: Long,
    ): List<Pair<Long, Long>> {
        val from = start - LOOKBACK_S
        return (repo.sleepSessionsUnion(deviceId, from, end) + repo.computedSleepSessionsUnion(deviceId, from, end))
            .map { it.effectiveStartTs to it.endTs }
    }
}
