package com.noop.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Holds the strap's live heart-rate stream for a screen that only SHOWS it (Not-Noop, battery).
 *
 * The screens used to request the stream in a plain DisposableEffect, which lasts as long as the
 * composition, and the composition outlives the app going to the background: open Live or Health
 * Monitor, press Home, and the strap kept streaming once a second (strap radio and phone CPU) until the
 * screen was navigated away from or the process died. This holds it while the screen is at least
 * STARTED and releases it on ON_STOP, unless [keepWhileHidden] says something running needs it, such as
 * a workout started from Live, which gets its heart rate through this same request.
 *
 * Coming back takes the stream again, and the view model's 0→1 request blanks the smoothing window, so
 * the screen shows "—" for a moment and then a fresh reading, exactly as when it is first opened.
 */
@Composable
fun HoldRealtimeHrWhileVisible(
    request: () -> Unit,
    release: () -> Unit,
    keepWhileHidden: () -> Boolean = { false },
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val keep = rememberUpdatedState(keepWhileHidden)
    DisposableEffect(lifecycleOwner) {
        var held = false
        fun hold(want: Boolean) {
            if (want && !held) {
                request(); held = true
            } else if (!want && held) {
                release(); held = false
            }
        }
        val observer = LifecycleEventObserver { owner, _ ->
            val visible = owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
            hold(realtimeHoldWanted(visible = visible, held = held, keepWhileHidden = keep.value()))
        }
        // addObserver replays the current state, so a screen composed while STARTED takes the stream at once.
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            hold(false)
        }
    }
}

/** Whether the stream should be held: always while visible; once hidden, only if already held AND
 *  something running still needs it. Never TAKEN while hidden. Pure. */
internal fun realtimeHoldWanted(visible: Boolean, held: Boolean, keepWhileHidden: Boolean): Boolean =
    visible || (held && keepWhileHidden)
