package com.mitra.call

import android.content.Context
import android.telecom.Call
import android.telecom.CallScreeningService

object BlockedNumbersStore {
    private const val PREFS = "mitra_call_blocklist"
    private const val KEY = "numbers"
    fun get(context: Context): List<String> = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(KEY, emptySet()).orEmpty().toList().sorted()
    fun set(context: Context, numbers: List<String>) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(KEY, numbers.toSet()).apply() }
    fun contains(context: Context, number: String): Boolean {
        val normalized = number.filter { it.isDigit() }
        return get(context).any { it.filter { ch -> ch.isDigit() } == normalized }
    }
}

class MitraCallScreeningService : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart.orEmpty()
        val incoming = callDetails.callDirection == Call.Details.DIRECTION_INCOMING
        val block = incoming && number.isNotBlank() && BlockedNumbersStore.contains(this, number)
        respondToCall(callDetails, CallResponse.Builder().setDisallowCall(block).setRejectCall(block).setSkipCallLog(false).setSkipNotification(false).build())
    }
}
