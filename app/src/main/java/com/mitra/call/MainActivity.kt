package com.mitra.call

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
private val SoftGreen = Color(0xFFE7F7EF)

private enum class CallTab(val title: String, val symbol: String) {
    Home("Home", "⌂"),
    Recents("Recents", "◷"),
    Contacts("Contacts", "♙"),
    Keypad("Keypad", "▦")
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
                NavigationBar(
                    containerColor = SurfaceWhite,
                    tonalElevation = 10.dp
                ) {
                    CallTab.values().forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {
                                Text(
                                    tab.symbol,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            },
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(AppBackground)
                    .statusBarsPadding()
            ) {
                Header()
                when (selectedTab) {
                    CallTab.Home -> HomeScreen(
                        onOpenKeypad = { selectedTab = CallTab.Keypad },
                        onOpenRecents = { selectedTab = CallTab.Recents },
                        onOpenContacts = { selectedTab = CallTab.Contacts }
                    )
                    CallTab.Recents -> EmptyListScreen(
                        symbol = "◷",
                        title = "No recent calls",
                        message = "Your recent incoming, outgoing and missed calls will appear here."
                    )
                    CallTab.Contacts -> EmptyListScreen(
                        symbol = "♙",
                        title = "Your contacts",
                        message = "Contacts from your phone will appear here after contact access is added."
                    )
                    CallTab.Keypad -> KeypadScreen(
                        number = dialNumber,
                        onNumberChange = { dialNumber = it },
                        onCall = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Calling will be enabled in the next phase."
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Mitra Call",
                color = PrimaryInk,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.7).sp
            )
            Text(
                "A simpler way to stay connected",
                color = SecondaryInk,
                fontSize = 13.sp
            )
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(SurfaceWhite, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("M", color = AccentBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeScreen(
    onOpenKeypad: () -> Unit,
    onOpenRecents: () -> Unit,
    onOpenContacts: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF1E3158),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text("YOUR CALLING SPACE", color = Color(0xFFB8C9EB), fontSize = 10.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Make every
conversation count.",
                    color = Color.White,
                    fontSize = 25.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.SemiBold
                )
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
            QuickActionCard(
                symbol = "▦",
                title = "Keypad",
                subtitle = "Dial a number",
                modifier = Modifier.weight(1f),
                onClick = onOpenKeypad
            )
            QuickActionCard(
                symbol = "◷",
                title = "Recents",
                subtitle = "View call activity",
                modifier = Modifier.weight(1f),
                onClick = onOpenRecents
            )
        }
        Spacer(Modifier.height(12.dp))
        QuickActionCard(
            symbol = "♙",
            title = "Contacts",
            subtitle = "Find people you know",
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenContacts
        )

        Spacer(Modifier.height(24.dp))
        SectionHeading("Favourites", "Your most important people")
        Spacer(Modifier.height(12.dp))
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("☆", color = AccentBlue, fontSize = 28.sp)
                Spacer(Modifier.height(6.dp))
                Text("No favourites yet", color = PrimaryInk, fontWeight = FontWeight.SemiBold)
                Text(
                    "Your starred contacts will be shown here.",
                    color = SecondaryInk,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(22.dp))
    }
}

@Composable
private fun QuickActionCard(
    symbol: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = SurfaceWhite,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(SoftBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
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
private fun KeypadScreen(
    number: String,
    onNumberChange: (String) -> Unit,
    onCall: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { (digit, letters) ->
                    Surface(
                        modifier = Modifier
                            .size(76.dp)
                            .clickable { onNumberChange(number + digit) },
                        shape = CircleShape,
                        color = SurfaceWhite
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(digit, color = PrimaryInk, fontSize = 25.sp, fontWeight = FontWeight.Medium)
                            if (letters.isNotEmpty()) {
                                Text(letters, color = SecondaryInk, fontSize = 9.sp, letterSpacing = 1.sp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(11.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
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
            TextButton(
                onClick = {
                    if (number.isNotEmpty()) onNumberChange(number.dropLast(1))
                },
                modifier = Modifier.size(48.dp)
            ) {
                Text("⌫", fontSize = 24.sp, color = SecondaryInk)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Calling service will be connected in Phase 3",
            color = SecondaryInk,
            fontSize = 11.sp
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun EmptyListScreen(
    symbol: String,
    title: String,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(82.dp)
                .background(SoftBlue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(symbol, color = AccentBlue, fontSize = 34.sp)
        }
        Spacer(Modifier.height(18.dp))
        Text(title, color = PrimaryInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        Text(
            message,
            color = SecondaryInk,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )
    }
}
