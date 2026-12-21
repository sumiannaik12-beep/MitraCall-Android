package com.mitra.call

import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.VideoProfile
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class InCallActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { InCallScreen { finish() } } }
    override fun onNewIntent(intent: android.content.Intent) { super.onNewIntent(intent); setIntent(intent) }
}

@Composable
private fun InCallScreen(onClose: () -> Unit) {
    val state by CallSession.state.collectAsState()
    var keypadVisible by remember { mutableStateOf(false) }
    var enteredDigits by remember { mutableStateOf("") }
    var hasSeenCall by remember { mutableStateOf(false) }
    val call = CallSession.activeCall
    val service = CallSession.service
    val context = LocalContext.current
    val rawNumber = state?.number.orEmpty()
    var contactName by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(rawNumber) {
        contactName = if (rawNumber.isBlank() ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) null
        else withContext(Dispatchers.IO) {
            val uri = android.net.Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, android.net.Uri.encode(rawNumber))
            context.contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }
    }
    val number = state?.number?.ifBlank { "Unknown number" } ?: "Call ended"
    val status = when (state?.state) {
        Call.STATE_RINGING -> "Incoming call"
        Call.STATE_DIALING -> "Calling…"
        Call.STATE_CONNECTING -> "Connecting…"
        Call.STATE_ACTIVE -> "Connected"
        Call.STATE_HOLDING -> "On hold"
        Call.STATE_DISCONNECTED -> "Call ended"
        else -> "Call"
    }
    LaunchedEffect(state) {
        if (state != null) hasSeenCall = true
        else if (hasSeenCall) onClose()
        if (state?.state == Call.STATE_DISCONNECTED) onClose()
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF76A7FF), background = Color(0xFF101522), surface = Color(0xFF1B2435))) {
        Column(Modifier.fillMaxSize().background(Color(0xFF101522)).padding(horizontal = 26.dp, vertical = 38.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("MITRA CALL", color = Color(0xFF91A2C1), fontSize = 11.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(46.dp))
                Box(Modifier.size(100.dp).background(Color(0xFF263A5C), CircleShape), contentAlignment = Alignment.Center) {
                    Text(number.take(1).uppercase(), color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Light)
                }
                Spacer(Modifier.height(20.dp))
                Text(contactName ?: number, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                if (!contactName.isNullOrBlank() && number != "Unknown number") {
                    Spacer(Modifier.height(4.dp))
                    Text(number, color = Color(0xFFB8C3D6), fontSize = 14.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(status, color = Color(0xFF9EABC1), fontSize = 14.sp)
                if (!state?.simLabel.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("SIM · ${state?.simLabel}", color = Color(0xFF91A2C1), fontSize = 12.sp)
                }
            }
            if (keypadVisible) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(enteredDigits, color = Color.White, fontSize = 20.sp)
                    listOf("123", "456", "789", "*0#").forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.padding(vertical = 5.dp)) {
                            row.forEach { digit ->
                                FilledTonalButton(onClick = {
                                    enteredDigits += digit
                                    call?.playDtmfTone(digit); call?.stopDtmfTone()
                                }, modifier = Modifier.size(58.dp), shape = CircleShape) { Text(digit.toString(), fontSize = 19.sp) }
                            }
                        }
                    }
                    TextButton(onClick = { keypadVisible = false }) { Text("Hide keypad") }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        CallControl("Mute", state?.muted == true) { service?.toggleMute(state?.muted != true) }
                        CallControl("Keypad", false) { keypadVisible = true }
                        CallControl("Speaker", state?.speaker == true) { service?.toggleSpeaker(state?.speaker != true) }
                    }
                    Spacer(Modifier.height(34.dp))
                    if (state?.state == Call.STATE_RINGING) {
                        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                            ActionCircle("Decline", Color(0xFFE34D59)) { call?.reject(false, null) }
                            ActionCircle("Answer", Color(0xFF27B66B)) { call?.answer(VideoProfile.STATE_AUDIO_ONLY) }
                        }
                    } else ActionCircle("End call", Color(0xFFE34D59)) { call?.disconnect() }
                }
            }
        }
    }
}

@Composable
private fun CallControl(label: String, active: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledTonalButton(onClick = onClick, modifier = Modifier.size(64.dp), shape = CircleShape,
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = if (active) Color(0xFF385A91) else Color(0xFF273449))) {
            Text(if (active) "✓" else label.take(1), color = Color.White, fontSize = 19.sp)
        }
        Spacer(Modifier.height(7.dp)); Text(label, color = Color(0xFFB8C3D6), fontSize = 11.sp)
    }
}
@Composable
private fun ActionCircle(label: String, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(onClick = onClick, modifier = Modifier.size(72.dp), shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = color), contentPadding = PaddingValues(0.dp)) {
            Text(if (label == "Answer") "✓" else "×", color = Color.White, fontSize = 29.sp)
        }
        Spacer(Modifier.height(8.dp)); Text(label, color = Color.White, fontSize = 12.sp)
    }
}
