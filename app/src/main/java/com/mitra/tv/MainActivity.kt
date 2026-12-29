package com.mitra.tv

import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private const val PRASAR_BHARATI_LIVE = "https://prasarbharati.gov.in/en/live-tv/"
private const val WAVES_HOME = "https://www.wavespb.com/"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MitraTvApp() }
    }
}

@Composable
private fun MitraTvApp() {
    var page by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = page != null) { page = null }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(Color(0xFF07111F), Color(0xFF172B46), Color(0xFF090D18)))
            )
        ) {
            if (page != null) {
                Column(Modifier.fillMaxSize().statusBarsPadding()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { page = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text("MITRA TV • LIVE", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    OfficialWebPlayer(url = page!!, modifier = Modifier.fillMaxSize())
                }
            } else {
                Column(
                    Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(Modifier.height(22.dp))
                    Text("MITRA", color = Color.White, fontSize = 13.sp, letterSpacing = 5.sp)
                    Text("TV", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                    Text("Live television. Official sources.", color = Color(0xFFB8C9DD), fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("WATCH LIVE", color = Color(0xFF91A4BB), fontSize = 11.sp, letterSpacing = 2.sp)
                    ProviderCard(
                        title = "Prasar Bharati • Live TV",
                        subtitle = "DD News, DD Sports and regional channels",
                        icon = { Icon(Icons.Default.LiveTv, null, tint = Color.White) },
                        onClick = { page = PRASAR_BHARATI_LIVE }
                    )
                    ProviderCard(
                        title = "WAVES by Prasar Bharati",
                        subtitle = "Free live TV and regional entertainment",
                        icon = { Icon(Icons.Default.Public, null, tint = Color.White) },
                        onClick = { page = WAVES_HOME }
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Odia channels include DD Oriya. Channel availability and playback are provided by the official broadcaster.",
                        color = Color(0xFF9FB0C4), fontSize = 12.sp, lineHeight = 18.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "MITRA TV is an independent viewer app. Streams remain hosted by their official providers.",
                        color = Color(0xFF8296AE), fontSize = 10.sp,
                        modifier = Modifier.padding(bottom = 18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderCard(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth()
            .background(Color.White.copy(alpha = .09f), RoundedCornerShape(22.dp))
            .border(1.dp, Color.White.copy(alpha = .16f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(50.dp).background(Color(0xFF7898C5).copy(alpha = .25f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) { icon() }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Color(0xFF9FB0C4), fontSize = 11.sp)
        }
        Text("OPEN", color = Color(0xFFB8D5FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun OfficialWebPlayer(url: String, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val webView = remember(context) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            setBackgroundColor(android.graphics.Color.BLACK)
        }
    }
    LaunchedEffect(url) { webView.loadUrl(url) }
    AndroidView(factory = { webView }, modifier = modifier)
}
