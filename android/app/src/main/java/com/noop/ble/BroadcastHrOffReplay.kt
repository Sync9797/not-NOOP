package com.noop.ble

/**
 * When a "Broadcast heart rate" OFF has to be remembered and sent later (Not-Noop, after noop_forge
 * 4de01a4b5).
 *
 * On a WHOOP 5/MG the broadcast is a setting stored ON the strap (`whoop_live_hr_in_adv_ind_pkt`), and
 * a strap that keeps it on advertises its heart rate around the clock, which costs a lot of battery. The
 * switch's stored value flips the moment it is tapped, but the write can only go out while that strap is
 * connected, bonded and its family known. The connect path only ever re-sent an ON, so an OFF chosen
 * while the strap was out of reach was lost: the switch read off and the strap broadcast for good.
 *
 * The unsent OFF is now kept against the strap it was meant for (the registry device id, never a raw BLE
 * address) and sent on that strap's next connect. Nothing goes to a strap that was never asked. A later
 * ON supersedes it. WHOOP 4 needs none of this: its broadcast is link state that a disconnect clears.
 */
internal object BroadcastHrOffReplay {

    /** The pending-OFF device after a switch change: [on] cancels any pending OFF; an OFF that went out
     *  needs nothing; an OFF that could not be sent is kept for [deviceId]. */
    fun pendingAfterRequest(on: Boolean, sent: Boolean, deviceId: String, pending: String?): String? = when {
        on -> null
        sent -> if (pending == deviceId) null else pending
        else -> deviceId
    }

    /** Whether this connect should send the remembered OFF: the user still wants it off, and the OFF was
     *  meant for this very strap. */
    fun shouldReplayOff(optedIn: Boolean, pending: String?, deviceId: String): Boolean =
        !optedIn && pending != null && pending == deviceId
}
