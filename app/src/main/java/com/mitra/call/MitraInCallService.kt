package com.mitra.call

import android.telecom.Call
import android.telecom.InCallService

/** Telecom binding foundation; the full in-call UI is implemented in a later phase. */
class MitraInCallService : InCallService() {
    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        // Phase 5 will attach the in-call UI and observe call state here.
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        // Phase 5 will release call UI/state here.
    }
}
