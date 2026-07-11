package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.apna.ApnaWebViewScreen
import com.example.ui.dashboard.ChessboardScreen
import com.example.ui.dashboard.CosmicGambitViewModel
import com.example.ui.notes.ConstellationNotesScreen
import com.example.ui.topics.TopicListStatusScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.theme.CosmicGambitTheme
import com.example.ui.theme.CyberPink
import com.example.ui.theme.DeepSpaceBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.FrostedCosmicBackground
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NebulaPurple
import com.example.ui.theme.StarWhite

class MainActivity : ComponentActivity() {

    private val viewModel: CosmicGambitViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Pre-create WebView Code Cache directories to prevent internal Chromium warning/error logs
        try {
            val cacheDir = applicationContext.cacheDir
            if (cacheDir != null) {
                val jsCache = java.io.File(cacheDir, "WebView/Default/HTTP Cache/Code Cache/js")
                if (!jsCache.exists()) {
                    jsCache.mkdirs()
                }
                val wasmCache = java.io.File(cacheDir, "WebView/Default/HTTP Cache/Code Cache/wasm")
                if (!wasmCache.exists()) {
                    wasmCache.mkdirs()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        setContent {
            CosmicGambitTheme {
                val currentTab by viewModel.currentTab.collectAsState()
                val activeProblem by viewModel.activeProblem.collectAsState()

                FrostedCosmicBackground {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent, // Transparent so the Frosted Background stars and blurs show through
                        bottomBar = {
                            CosmicNavigationBar(
                                selectedTab = currentTab,
                                onTabSelected = { viewModel.setTab(it) }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            when (currentTab) {
                                0 -> ChessboardScreen(viewModel = viewModel)
                                1 -> ApnaWebViewScreen()
                                2 -> ConstellationNotesScreen(viewModel = viewModel)
                                3 -> TopicListStatusScreen(viewModel = viewModel)
                                4 -> ProfileScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CosmicNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    // Floating Frosted Capsule design
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0x0DFFFFFF)) // bg-white/5
            .border(BorderStroke(1.dp, Color(0x1AFFFFFF)), RoundedCornerShape(32.dp)) // border-white/10
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .testTag("cosmic_bottom_nav")
        ) {
            NavigationBarItem(
                selected = selectedTab == 0,
                onClick = { onTabSelected(0) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = "Chessboard"
                    )
                },
                label = {
                    Text(
                        text = "Orbit",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ElectricCyan,
                    selectedTextColor = ElectricCyan,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0x1AFFFFFF)
                ),
                modifier = Modifier.testTag("nav_tab_chessboard")
            )

            NavigationBarItem(
                selected = selectedTab == 1,
                onClick = { onTabSelected(1) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.OpenInBrowser,
                        contentDescription = "Apna College"
                    )
                },
                label = {
                    Text(
                        text = "Archive",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ElectricCyan,
                    selectedTextColor = ElectricCyan,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0x1AFFFFFF)
                ),
                modifier = Modifier.testTag("nav_tab_apna")
            )

            NavigationBarItem(
                selected = selectedTab == 2,
                onClick = { onTabSelected(2) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "Cosmic Codex"
                    )
                },
                label = {
                    Text(
                        text = "Codex",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ElectricCyan,
                    selectedTextColor = ElectricCyan,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0x1AFFFFFF)
                ),
                modifier = Modifier.testTag("nav_tab_notes")
            )

            NavigationBarItem(
                selected = selectedTab == 3,
                onClick = { onTabSelected(3) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.FormatListBulleted,
                        contentDescription = "Topics Checklist"
                    )
                },
                label = {
                    Text(
                        text = "Topics",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ElectricCyan,
                    selectedTextColor = ElectricCyan,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0x1AFFFFFF)
                ),
                modifier = Modifier.testTag("nav_tab_topics")
            )

            NavigationBarItem(
                selected = selectedTab == 4,
                onClick = { onTabSelected(4) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.RocketLaunch,
                        contentDescription = "Profile Codex"
                    )
                },
                label = {
                    Text(
                        text = "Profile",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ElectricCyan,
                    selectedTextColor = ElectricCyan,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0x1AFFFFFF)
                ),
                modifier = Modifier.testTag("nav_tab_codex")
            )
        }
    }
}

