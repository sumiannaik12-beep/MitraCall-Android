package com.mitra.call

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Canvas = Color(0xFFF5F6FA)
private val Ink = Color(0xFF171923)
private val Accent = Color(0xFF2878F0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MitraCallApp() }
    }
}

@Composable
fun MitraCallApp() {
    var selectedTab by remember { mutableStateOf("Keypad") }
    var number by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = lightColorScheme(
            background = Canvas,
            surface = Color.White,
            primary = Accent
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Canvas)
                .statusBarsPadding()
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(18.dp))
            Text(
                "Mitra Call",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Text(
                "Your calls, beautifully organized",
                color = Color.Gray,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(26.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Favourites", "Recents", "Contacts", "Keypad").forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            when (selectedTab) {
                "Keypad" -> {
                    Text(
                        if (number.isBlank()) "Enter number" else number,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp),
                        fontSize = 28.sp,
                        color = Ink
                    )

                    val keys = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("*", "0", "#")
                    )

                    keys.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row.forEach { key ->
                                Button(
                                    onClick = { number += key },
                                    modifier = Modifier.size(76.dp),
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Ink
                                    )
                                ) {
                                    Text(key, fontSize = 25.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Button(
                            onClick = {
                                if (number.isNotEmpty()) number = number.dropLast(1)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.LightGray
                            )
                        ) {
                            Text("Delete", color = Ink)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { /* Telecom calling is added in a later phase. */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("Call", fontSize = 18.sp)
                    }
                }

                else -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Text(
                            "$selectedTab will be added in the next development phases.",
                            modifier = Modifier.padding(22.dp),
                            color = Ink
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Text(
                "MITRA CALL  •  PHASE 1 FOUNDATION",
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 18.dp),
                color = Color.Gray,
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
        }
    }
}
