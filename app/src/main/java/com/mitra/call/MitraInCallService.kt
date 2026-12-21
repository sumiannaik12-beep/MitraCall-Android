package com.mitra.call

import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.telecom.TelecomManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveCallUiState(val number: String = "", val state: Int = Call.STATE_NEW, val muted: Boolean = false, val speaker: Boolean = false, val simLabel: String = "")

object CallSession {
    private val mutableState = MutableStateFlow<ActiveCallUiState?>(null)
    val state = mutableState.asStateFlow()
    @Volatile var activeCall: Call? = null
        private set
    @Volatile var service: MitraInCallService? = null
        private set
    @Volatile private var muted: Boolean = false

    fun attach(owner: MitraInCallService, call: Call) { service = owner; activeCall = call; publish(call) }
    fun setMuted(value: Boolean) { muted = value }
    fun publish(call: Call) {
        mutableState.value = ActiveCallUiState(
            call.details.handle?.schemeSpecificPart.orEmpty(), call.state, muted,
            service?.callAudioState?.route == CallAudioState.ROUTE_SPEAKER,
            service?.phoneAccountLabel(call) ?: ""
        )
    }
    fun detach(call: Call) { if (activeCall === call) { activeCall = null; mutableState.value = null } }
    fun clearService(owner: MitraInCallService) { if (service === owner) service = null }
}

class MitraInCallService : InCallService() {
    private val callbacks = mutableMapOf<Call, Call.Callback>()
    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallSession.attach(this, call)
        val callback = object : Call.Callback() {
            override fun onStateChanged(call: Call, state: Int) = CallSession.publish(call)
            override fun onDetailsChanged(call: Call, details: Call.Details) = CallSession.publish(call)
        }
        callbacks[call] = callback
        call.registerCallback(callback)
        CallSession.publish(call)
        try {
            startActivity(android.content.Intent(this, InCallActivity::class.java).apply {
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
        } catch (_: Exception) { /* Android may restrict background activity launches. */ }
    }
    override fun onCallAudioStateChanged(audioState: CallAudioState) {
        super.onCallAudioStateChanged(audioState)
        CallSession.activeCall?.let(CallSession::publish)
    }
    fun phoneAccountLabel(call: Call): String {
        val handle = call.details.accountHandle ?: return ""
        val manager = getSystemService(TelecomManager::class.java) ?: return ""
        return manager.getPhoneAccount(handle)?.label?.toString().orEmpty()
    }
    override fun onCallRemoved(call: Call) {
        callbacks.remove(call)?.let { call.unregisterCallback(it) }
        CallSession.detach(call)
        super.onCallRemoved(call)
    }
    fun toggleMute(value: Boolean) {
        setMuted(value); CallSession.setMuted(value)
        CallSession.activeCall?.let(CallSession::publish)
    }
    fun toggleSpeaker(enabled: Boolean) {
        setAudioRoute(if (enabled) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_EARPIECE)
        CallSession.activeCall?.let(CallSession::publish)
    }
    override fun onDestroy() { CallSession.clearService(this); super.onDestroy() }
}
