package com.mitra.call

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.app.role.RoleManager
import android.provider.CallLog
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val AppBackground = Color(0xFFF4F6FA)
private val SurfaceWhite = Color(0xFFFFFFFF)
private val PrimaryInk = Color(0xFF171B2B)
private val SecondaryInk = Color(0xFF81899A)
private val AccentBlue = Color(0xFF3478F6)
private val SoftBlue = Color(0xFFEAF1FF)

private data class PhoneContact(val name: String, val number: String)
private data class RecentCall(val name: String, val number: String, val type: Int, val date: String)

private enum class CallTab(val title: String, val symbol: String) {
    Home("Home", "⌂"),
    Recents("Recents", "◷"),
    Contacts("Contacts", "♙"),
    Keypad("Keypad", "▦"),
    Blocked("Blocked", "⊘")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MitraCallApp() }
    }
}

@Composable
fun MitraCallApp() {
    var selectedTab by remember { mutableStateOf(CallTab.Keypad) }
    var dialNumber by remember { mutableStateOf("") }
    val context = LocalContext.current
    val roleManager = context.getSystemService(RoleManager::class.java)
    val dialerRoleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { }
    val screeningRoleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { }
    val requestScreeningRole = { if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) && !roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) screeningRoleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)) }
    val requestDefaultDialer = {
        if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_DIALER) &&
            !roleManager.isRoleHeld(RoleManager.ROLE_DIALER)) {
            dialerRoleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER))
        }
    }
    var contacts by remember { mutableStateOf<List<PhoneContact>>(emptyList()) }
    var recentCalls by remember { mutableStateOf<List<RecentCall>>(emptyList()) }
    var contactGranted by remember { mutableStateOf(context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) }
    var callLogGranted by remember { mutableStateOf(context.checkSelfPermission(Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED) }
    var permissionDenied by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        contactGranted = result[Manifest.permission.READ_CONTACTS] == true || context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        callLogGranted = result[Manifest.permission.READ_CALL_LOG] == true || context.checkSelfPermission(Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED
        permissionDenied = !(if (selectedTab == CallTab.Contacts) contactGranted else callLogGranted)
    }
    LaunchedEffect(selectedTab, contactGranted, callLogGranted) {
        when (selectedTab) {
            CallTab.Contacts -> if (contactGranted) contacts = withContext(Dispatchers.IO) { loadContacts(context) } else permissionLauncher.launch(arrayOf(Manifest.permission.READ_CONTACTS))
            CallTab.Recents -> if (callLogGranted) recentCalls = withContext(Dispatchers.IO) { loadRecentCalls(context) } else permissionLauncher.launch(arrayOf(Manifest.permission.READ_CALL_LOG))
            else -> Unit
        }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AccentBlue,
            onPrimary = Color.White,
            background = AppBackground,
            surface = SurfaceWhite,
            onSurface = PrimaryInk
        )
    ) {
        Scaffold(
            containerColor = AppBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NavigationBar(containerColor = SurfaceWhite, tonalElevation = 10.dp) {
                    CallTab.values().forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Text(tab.symbol, fontSize = 21.sp, fontWeight = FontWeight.Medium) },
                            label = { Text(tab.title, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentBlue,
                                selectedTextColor = AccentBlue,
                                indicatorColor = SoftBlue,
                                unselectedIconColor = SecondaryInk,
                                unselectedTextColor = SecondaryInk
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).background(AppBackground).statusBarsPadding()
            ) {
                Header()
                when (selectedTab) {
                    CallTab.Home -> HomeScreen(
                        onRequestDefaultDialer = requestDefaultDialer,
                        onOpenKeypad = { selectedTab = CallTab.Keypad },
                        onOpenRecents = { selectedTab = CallTab.Recents },
                        onOpenContacts = { selectedTab = CallTab.Contacts }
                    )
                    CallTab.Recents -> if (permissionDenied) PermissionScreen("Call history access is needed to show recent calls.") { permissionLauncher.launch(arrayOf(Manifest.permission.READ_CALL_LOG)) } else RecentCallsScreen(recentCalls) { openDialer(context, it) }
                    CallTab.Contacts -> if (permissionDenied) PermissionScreen("Contacts access is needed to show your phone contacts.") { permissionLauncher.launch(arrayOf(Manifest.permission.READ_CONTACTS)) } else ContactsScreen(contacts) { openDialer(context, it) }
                    CallTab.Blocked -> BlockedNumbersScreen(onRequestScreeningRole = requestScreeningRole)
                    CallTab.Keypad -> KeypadScreen(
                        number = dialNumber,
                        onNumberChange = { dialNumber = it },
                        onCall = {
                            if (dialNumber.isBlank()) scope.launch { snackbarHostState.showSnackbar("Please enter a phone number first.") } else openDialer(context, dialNumber)
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun BlockedNumbersScreen(onRequestScreeningRole: () -> Unit) {
    val context = LocalContext.current
    var number by remember { mutableStateOf("") }
    var blocked by remember { mutableStateOf(BlockedNumbersStore.get(context)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Text("CALL SCREENING", color = SecondaryInk, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text("Block numbers you add", color = PrimaryInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("Only numbers in your list are rejected. Android may ask you to assign Mitra Call as the call-screening app.", color = SecondaryInk, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(value = number, onValueChange = { number = it.filter { ch -> ch.isDigit() || ch == '+' }.take(20) }, label = { Text("Phone number") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { val clean = number.trim(); if (clean.isNotBlank()) { blocked = (blocked + clean).distinct(); BlockedNumbersStore.set(context, blocked); number = "" } }, modifier = Modifier.fillMaxWidth()) { Text("Add to block list") }
        OutlinedButton(onClick = onRequestScreeningRole, modifier = Modifier.fillMaxWidth()) { Text("Enable call screening") }
        Spacer(Modifier.height(12.dp))
        Text("Blocked numbers (${blocked.size})", color = PrimaryInk, fontWeight = FontWeight.SemiBold)
        if (blocked.isEmpty()) Text("No numbers blocked yet.", color = SecondaryInk, modifier = Modifier.padding(vertical = 16.dp))
        blocked.forEach { item ->
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(item, color = PrimaryInk, modifier = Modifier.weight(1f))
                TextButton(onClick = { blocked = blocked - item; BlockedNumbersStore.set(context, blocked) }) { Text("Remove") }
            }
            HorizontalDivider(color = Color(0xFFE9ECF2))
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Mitra Call", color = PrimaryInk, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.7).sp)
            Text("A simpler way to stay connected", color = SecondaryInk, fontSize = 13.sp)
        }
        Box(modifier = Modifier.size(44.dp).background(SurfaceWhite, CircleShape), contentAlignment = Alignment.Center) {
            Text("M", color = AccentBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeScreen(onRequestDefaultDialer: () -> Unit, onOpenKeypad: () -> Unit, onOpenRecents: () -> Unit, onOpenContacts: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Surface(shape = RoundedCornerShape(26.dp), color = Color(0xFF1E3158), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text("YOUR CALLING SPACE", color = Color(0xFFB8C9EB), fontSize = 10.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(10.dp))
                Text("Make every\nconversation count.", color = Color.White, fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onOpenKeypad,
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF1E3158))
                ) {
                    Text("Open keypad", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(8.dp))
                    Text("→")
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        SectionHeading("Quick access", "Your everyday calling tools")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionCard("▦", "Keypad", "Dial a number", Modifier.weight(1f), onOpenKeypad)
            QuickActionCard("◷", "Recents", "View call activity", Modifier.weight(1f), onOpenRecents)
        }
        Spacer(Modifier.height(12.dp))
        QuickActionCard("♙", "Contacts", "Find people you know", Modifier.fillMaxWidth(), onOpenContacts)
        Spacer(Modifier.height(14.dp))
        OutlinedButton(
            onClick = onRequestDefaultDialer,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Set Mitra Call as default dialer", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(24.dp))
        SectionHeading("Favourites", "Your most important people")
        Spacer(Modifier.height(12.dp))
        Surface(color = SurfaceWhite, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("☆", color = AccentBlue, fontSize = 28.sp)
                Spacer(Modifier.height(6.dp))
                Text("No favourites yet", color = PrimaryInk, fontWeight = FontWeight.SemiBold)
                Text("Your starred contacts will be shown here.", color = SecondaryInk, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(22.dp))
    }
}

@Composable
private fun QuickActionCard(symbol: String, title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.clickable(onClick = onClick), color = SurfaceWhite, shape = RoundedCornerShape(20.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(42.dp).background(SoftBlue, CircleShape), contentAlignment = Alignment.Center) {
                Text(symbol, color = AccentBlue, fontSize = 21.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = PrimaryInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = SecondaryInk, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column {
        Text(title, color = PrimaryInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = SecondaryInk, fontSize = 12.sp)
    }
}

@Composable
private fun KeypadScreen(number: String, onNumberChange: (String) -> Unit, onCall: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(10.dp))
        Text("KEYPAD", color = SecondaryInk, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Text(
            text = number.ifBlank { "Enter number" },
            color = if (number.isBlank()) Color(0xFFB4BAC6) else PrimaryInk,
            fontSize = if (number.length > 15) 23.sp else 29.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Spacer(Modifier.height(18.dp))
        val keys = listOf(
            listOf("1" to "", "2" to "ABC", "3" to "DEF"),
            listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
            listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
            listOf("*" to "", "0" to "+", "#" to "")
        )
        keys.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { (digit, letters) ->
                    Surface(modifier = Modifier.size(76.dp).clickable { onNumberChange(number + digit) }, shape = CircleShape, color = SurfaceWhite) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(digit, color = PrimaryInk, fontSize = 25.sp, fontWeight = FontWeight.Medium)
                            if (letters.isNotEmpty()) Text(letters, color = SecondaryInk, fontSize = 9.sp, letterSpacing = 1.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(11.dp))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(48.dp))
            Button(
                onClick = onCall,
                modifier = Modifier.size(width = 170.dp, height = 54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25B66A))
            ) {
                Text("☎", fontSize = 19.sp)
                Spacer(Modifier.width(9.dp))
                Text("Call", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = { if (number.isNotEmpty()) onNumberChange(number.dropLast(1)) }, modifier = Modifier.size(48.dp)) {
                Text("⌫", fontSize = 24.sp, color = SecondaryInk)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("Call opens your phone dialler for confirmation.", color = SecondaryInk, fontSize = 11.sp)
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun EmptyListScreen(symbol: String, title: String, message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(82.dp).background(SoftBlue, CircleShape), contentAlignment = Alignment.Center) {
            Text(symbol, color = AccentBlue, fontSize = 34.sp)
        }
        Spacer(Modifier.height(18.dp))
        Text(title, color = PrimaryInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        Text(message, color = SecondaryInk, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 19.sp)
    }
}

private fun openDialer(context: android.content.Context, number: String) {
    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)))
}

private fun loadContacts(context: android.content.Context): List<PhoneContact> {
    val items = mutableListOf<PhoneContact>()
    val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER)
    context.contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, projection, null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " COLLATE NOCASE ASC")?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
        while (cursor.moveToNext()) {
            val number = cursor.getString(numberIndex).orEmpty()
            if (number.isNotBlank()) items.add(PhoneContact(cursor.getString(nameIndex).orEmpty().ifBlank { "Unknown contact" }, number))
        }
    }
    return items.distinctBy { it.number }
}

private fun loadRecentCalls(context: android.content.Context): List<RecentCall> {
    val items = mutableListOf<RecentCall>()
    val projection = arrayOf(CallLog.Calls.CACHED_NAME, CallLog.Calls.NUMBER, CallLog.Calls.TYPE, CallLog.Calls.DATE)
    context.contentResolver.query(CallLog.Calls.CONTENT_URI, projection, null, null, CallLog.Calls.DATE + " DESC")?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME)
        val numberIndex = cursor.getColumnIndex(CallLog.Calls.NUMBER)
        val typeIndex = cursor.getColumnIndex(CallLog.Calls.TYPE)
        val dateIndex = cursor.getColumnIndex(CallLog.Calls.DATE)
        while (cursor.moveToNext() && items.size < 100) {
            val number = cursor.getString(numberIndex).orEmpty()
            val name = cursor.getString(nameIndex).orEmpty().ifBlank { number.ifBlank { "Unknown" } }
            val type = cursor.getInt(typeIndex)
            val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(cursor.getLong(dateIndex)))
            items.add(RecentCall(name, number, type, date))
        }
    }
    return items
}

@Composable
private fun PermissionScreen(message: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Permission needed", color = PrimaryInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(message, color = SecondaryInk, fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Button(onClick = onRetry) { Text("Allow access") }
    }
}

@Composable
private fun ContactsScreen(items: List<PhoneContact>, onCall: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Text("PHONE CONTACTS", color = SecondaryInk, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) EmptyListScreen("♙", "No contacts found", "Contacts with phone numbers will appear here.")
        else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            items.forEach { item -> ContactRow(item.name, item.number) { onCall(item.number) }; HorizontalDivider(color = Color(0xFFE9ECF2)) }
        }
    }
}

@Composable
private fun RecentCallsScreen(items: List<RecentCall>, onCall: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Text("RECENT ACTIVITY", color = SecondaryInk, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) EmptyListScreen("◷", "No recent calls", "Your incoming, outgoing and missed calls will appear here.")
        else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            items.forEach { item ->
                val kind = when (item.type) {
                    CallLog.Calls.INCOMING_TYPE -> "Incoming"
                    CallLog.Calls.OUTGOING_TYPE -> "Outgoing"
                    CallLog.Calls.MISSED_TYPE -> "Missed"
                    CallLog.Calls.REJECTED_TYPE -> "Rejected"
                    else -> "Call"
                }
                ContactRow(item.name, "$kind · ${item.date}") { if (item.number.isNotBlank()) onCall(item.number) }
                HorizontalDivider(color = Color(0xFFE9ECF2))
            }
        }
    }
}

@Composable
private fun ContactRow(name: String, detail: String, onCall: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onCall).padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).background(SoftBlue, CircleShape), contentAlignment = Alignment.Center) {
            Text(name.trim().take(1).uppercase().ifBlank { "?" }, color = AccentBlue, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = PrimaryInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(detail, color = SecondaryInk, fontSize = 12.sp)
        }
        Text("☎", color = AccentBlue, fontSize = 19.sp)
    }
}
