package com.noop.ble

/**
 * What the strap said it has stored, for the strap-alarm card's "Check what the strap has stored" button
 * (Not-Noop). The answer used to go only to the strap log, so the button looked like it did nothing.
 */
sealed class StrapAlarmReadback {
    /** The question has been sent; no answer yet. */
    object Asking : StrapAlarmReadback()

    /** The strap holds an alarm for [epochSec] (absolute seconds). */
    data class Stored(val epochSec: Long) : StrapAlarmReadback()

    /** The strap says it holds no alarm. */
    object NoAlarm : StrapAlarmReadback()

    /** The strap answered in a form NOOP cannot decode (the raw bytes are in the strap log). */
    object Unreadable : StrapAlarmReadback()

    /** No answer arrived in time. */
    object NoAnswer : StrapAlarmReadback()

    /** Nothing was sent: the strap is not connected. */
    object NotConnected : StrapAlarmReadback()

    companion object {
        /** How long to wait for the strap's answer before saying it did not reply. */
        const val ANSWER_TIMEOUT_MS = 8_000L
    }
}
