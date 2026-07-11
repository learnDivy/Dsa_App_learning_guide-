package com.example.ui.apna

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.CyberPink
import com.example.ui.theme.DeepSpaceBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.StarWhite

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ApnaWebViewScreen(modifier: Modifier = Modifier) {
    val dsaSheetUrl = "https://dsa.apnacollege.in/"
    
    var currentUrl by remember { mutableStateOf(dsaSheetUrl) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var showExplanation by remember { mutableStateOf(true) }
 
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(top = 8.dp)
    ) {
        // Web controls row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { webViewInstance?.goBack() },
                enabled = webViewInstance?.canGoBack() == true,
                modifier = Modifier.testTag("web_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (webViewInstance?.canGoBack() == true) ElectricCyan else Color.Gray
                )
            }
 
            IconButton(
                onClick = { webViewInstance?.goForward() },
                enabled = webViewInstance?.canGoForward() == true,
                modifier = Modifier.testTag("web_forward")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Forward",
                    tint = if (webViewInstance?.canGoForward() == true) ElectricCyan else Color.Gray
                )
            }
 
            IconButton(
                onClick = { webViewInstance?.reload() },
                modifier = Modifier.testTag("web_reload")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Reload",
                    tint = ElectricCyan
                )
            }
 
            Spacer(modifier = Modifier.weight(1f))
 
            IconButton(
                onClick = { showExplanation = !showExplanation },
                modifier = Modifier.testTag("web_info")
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Toggle Help",
                    tint = if (showExplanation) CyberPink else ElectricCyan
                )
            }
        }
 
        // Progress indicators
        if (isLoading) {
            LinearProgressIndicator(
                progress = { loadProgress / 100f },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = ElectricCyan,
                trackColor = Color(0x1AFFFFFF)
            )
        }
 
        AnimatedVisibility(
            visible = showExplanation,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x0DFFFFFF)), // glass bg white/5
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x1AFFFFFF)) // glass border white/10
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.OpenInBrowser, contentDescription = null, tint = ElectricCyan)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "APNA COLLEGE ENGINE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "This WebView directly connects your workspace to the Apna College Java DSA curriculum sheet and player path. Check off solved problems on your Cosmic Chessboard to unlock stellar chess pieces! ♟️🌌",
                        style = MaterialTheme.typography.bodySmall,
                        color = StarWhite
                    )
                }
            }
        }
 
        // Real WebView container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(androidx.compose.foundation.BorderStroke(1.dp, Color(0x1AFFFFFF)), RoundedCornerShape(24.dp))
                .background(Color.White)
        ) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            builtInZoomControls = true
                            displayZoomControls = false
                            cacheMode = WebSettings.LOAD_DEFAULT
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                            }
 
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                            }
                        }
                        loadUrl(currentUrl)
                        webViewInstance = this
                    }
                },
                update = { webView ->
                    webViewInstance = webView
                },
                modifier = Modifier.fillMaxSize()
            )
 
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp),
                    color = CyberPink
                )
            }
        }
    }
}
