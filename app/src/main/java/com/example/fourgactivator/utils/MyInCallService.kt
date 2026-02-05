package com.example.fourgactivator.utils

import android.telecom.Call
import android.telecom.InCallService

/**
 * A dummy InCallService to satisfy the Default Dialer requirement.
 * We don't need to implement complex logic here if we just want to be the default dialer
 * to facilitate placing calls without prompts.
 */
class MyInCallService : InCallService() {
    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        // We could listen to call state changes here if needed
        // call.registerCallback(...)
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
    }
}
