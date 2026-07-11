package com.example.ui.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.AuthManager
import com.example.ui.theme.CyberPink
import com.example.ui.theme.DeepSpaceBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NebulaPurple
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarSilver
import com.example.ui.theme.StarWhite
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    val authState by AuthManager.authState.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showArchitectureGuide by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Profile Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0x0DFFFFFF)), // glass bg white/5
            border = BorderStroke(1.dp, Color(0x1AFFFFFF)) // glass border white/10
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Outer space themed avatar ring
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(
                            Brush.linearGradient(listOf(CyberPink, ElectricCyan)),
                            CircleShape
                        )
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MidnightBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "♞",
                            color = ElectricCyan,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = authState.localUsername,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = StarWhite
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (authState.isLocalSimulation) "Offline Space Cadet" else authState.user?.email ?: "Cadet Explorer",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarSilver
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Sign in / Sign out action
                if (authState.isLocalSimulation && authState.user == null) {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                AuthManager.signInWithGoogle(context)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_signin_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPink),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Login, contentDescription = null, tint = StarWhite)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("INITIALIZE GOOGLE SIGN-IN", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Button(
                        onClick = { AuthManager.signOut() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("signout_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x1AFFFFFF)), // frosted button
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0x33FFFFFF))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Logout, contentDescription = null, tint = StarWhite)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("DISCONNECT SATELLITE (LOGOUT)", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Toggle simulator mode
                Button(
                    onClick = { AuthManager.toggleOfflineMode() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("toggle_offline_simulator"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0x1AFFFFFF))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.OfflineBolt, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (authState.isLocalSimulation) "DISABLE LOCAL SIMULATOR" else "FORCE LOCAL SIMULATOR",
                            fontSize = 12.sp,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Error message display
                authState.error?.let { errMsg ->
                    Spacer(modifier = Modifier.height(14.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0x33FF5252)),
                        border = BorderStroke(1.dp, Color(0xFFFF5252))
                    ) {
                        Text(
                            text = errMsg,
                            color = Color(0xFFFF8A80),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Student's Astronomy & Chess Codex
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0x0DFFFFFF)), // glass bg white/5
            border = BorderStroke(1.dp, Color(0x1AFFFFFF)) // glass border white/10
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = StarGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ASTRONOMICAL CODEX",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                CodexStatRow(title = "Primary Focus", value = "Java Data Structures & Algorithms")
                CodexStatRow(title = "Target Sheet", value = "Apna College DSA Hub (32 curated problems)")
                CodexStatRow(title = "AI Mentor", value = "Socratic Gambit (Gemini 1.5 Flash)")
                CodexStatRow(title = "Competitive ELO", value = "Candidate Master (Stellar 2000 ELO)")
                CodexStatRow(title = "Constellations", value = "8 Celestial Ranks (Arrays to Dynamic Programming)")
            }
        }

        // Architectural Production Guidelines Toggle
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showArchitectureGuide = !showArchitectureGuide },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0x1AFFFFFF)), // slightly heavier glass
            border = BorderStroke(1.dp, Color(0x1AFFFFFF))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = ElectricCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FIREBASE & APP CHECK SECURE PATH",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        )
                    }
                    Icon(
                        imageVector = if (showArchitectureGuide) Icons.Default.Info else Icons.Default.RocketLaunch,
                        contentDescription = null,
                        tint = CyberPink
                    )
                }

                AnimatedVisibility(visible = showArchitectureGuide) {
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                        Text(
                            text = "To deploy Cosmic Gambit with real-time Firebase syncing, complete these secure integration steps:\n",
                            color = StarWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        ArchitectureStep(1, "Configure Firebase Console", "Register 'com.aistudio.cosmicgambit.axwqy' in the Firebase Console (Android Application). Add Google Sign-In and Cloud Firestore.")
                        ArchitectureStep(2, "Secure Gemini with App Check", "Register your app with Play Integrity or reCAPTCHA in Firebase App Check. This authenticates your calls directly to Firebase AI Logic SDK, securing your Gemini key from reverse-engineering leaks!")
                        ArchitectureStep(3, "Upload google-services.json", "Download google-services.json from Firebase Console, and put it inside your `/app/` directory. AI Studio's pre-configured build system will compile the real authentication pipelines automatically!")
                    }
                }
            }
        }
    }
}

@Composable
fun CodexStatRow(title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = StarSilver, fontSize = 13.sp)
        Text(text = value, color = StarWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ArchitectureStep(index: Int, title: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 8.dp)) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(CyberPink, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "$index", color = StarWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = title, color = ElectricCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = description, color = StarSilver, fontSize = 11.sp)
        }
    }
}

