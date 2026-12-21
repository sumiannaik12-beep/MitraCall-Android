package com.mitra.call

import android.telecom.Call
import android.telecom.InCallService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveCallUiState(
    val number: String = "",
    val state: Int = Call.STATE_NEW,
    val muted: Boolean = false,
    val speaker: Boolean = false
)

object CallSession {
    private val mutableState = MutableStateFlow<ActiveCallUiState?>(null)
    val state = mutableState.asStateFlow()
    @Volatile var activeCall: Call? = null
        private set
    @Volatile var service: MitraInCallService? = null
        private set

    fun attach(owner: MitraInCallService, call: Call) {
        service = owner
        activeCall = call
        publish(call)
    }

    fun publish(call: Call) {
        val details = call.details
        mutableState.value = ActiveCallUiState(
            number = details.handle?.schemeSpecificPart.orEmpty(),
            state = call.state,
            muted = service?.isMuted ?: false,
            speaker = service?.callAudioState?.route == android.telecom.CallAudioState.ROUTE_SPEAKER
        )
    }

    fun detach(call: Call) {
        if (activeCall === call) {
            activeCall = null
            mutableState.value = null
        }
    }

    fun clearService(owner: MitraInCallService) {
        if (service === owner) service = null
    }
}

class MitraInCallService : InCallService() {
    private val callbacks = mutableMapOf<Call, Call.Callback>()

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallSession.attach(this, call)
        val callback = object : Call.Callback() {
            override fun onStateChanged(call: Call, state: Int) {
                CallSession.publish(call)
            }
            override fun onDetailsChanged(call: Call, details: Call.Details) {
                CallSession.publish(call)
            }
        }
        callbacks[call] = callback
        call.registerCallback(callback)
        CallSession.publish(call)
        // The system binds this service for the default dialer; show the app's call surface.
        try {
            startActivity(android.content.Intent(this, InCallActivity::class.java).apply {
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
        } catch (_: Exception) {
            // The call remains manageable from the app's in-call screen if background launch is restricted.
        }
    }

    override fun onCallRemoved(call: Call) {
        callbacks.remove(call)?.let { call.unregisterCallback(it) }
        CallSession.detach(call)
        super.onCallRemoved(call)
    }

    fun toggleMute(muted: Boolean) {
        setMuted(muted)
        CallSession.activeCall?.let(CallSession::publish)
    }

    fun toggleSpeaker(enabled: Boolean) {
        setAudioRoute(if (enabled) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_EARPIECE)
        CallSession.activeCall?.let(CallSession::publish)
    }

    override fun onDestroy() {
        CallSession.clearService(this)
        super.onDestroy()
    }
}
