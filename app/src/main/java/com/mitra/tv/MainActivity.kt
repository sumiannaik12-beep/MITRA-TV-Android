package com.mitra.tv

import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.res.painterResource

private const val PRASAR_BHARATI_LIVE = "https://prasarbharati.gov.in/en/live-tv/"
private const val WAVES_HOME = "https://www.wavespb.com/"
private const val DD_ODIA_OFFICIAL = "https://www.youtube.com/@DoordarshanOdia"

private data class TvChannel(val name: String, val language: String, val category: String, val url: String = PRASAR_BHARATI_LIVE)

private val channels = listOf(
    TvChannel("DD Odia", "Odia", "Regional", DD_ODIA_OFFICIAL),
    TvChannel("DD National", "Hindi", "Entertainment"),
    TvChannel("DD News", "Hindi", "News"),
    TvChannel("DD Sports", "Hindi", "Sports"),
    TvChannel("DD Bharati", "Hindi", "Culture"),
    TvChannel("DD Kisan", "Hindi", "Education"),
    TvChannel("DD Bangla", "Bengali", "Regional"),
    TvChannel("DD Bihar", "Hindi", "Regional"),
    TvChannel("DD Jharkhand", "Hindi", "Regional"),
    TvChannel("DD Chhattisgarh", "Hindi", "Regional"),
    TvChannel("DD Assam", "Assamese", "Regional"),
    TvChannel("DD Saptagiri", "Telugu", "Regional"),
    TvChannel("DD Yadagiri", "Telugu", "Regional"),
    TvChannel("DD Sahyadri", "Marathi", "Regional"),
    TvChannel("DD Girnar", "Gujarati", "Regional"),
    TvChannel("DD Punjabi", "Punjabi", "Regional"),
    TvChannel("DD Urdu", "Urdu", "Regional"),
    TvChannel("DD India", "English", "News")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MitraTvApp() }
    }
}

@Composable
private fun MitraTvApp() {
    var page by remember { mutableStateOf<String?>(null) }
    var pageTitle by remember { mutableStateOf("MITRA TV • LIVE") }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    var showFavorites by remember { mutableStateOf(false) }
    val favorites = remember { mutableStateListOf<String>() }
    BackHandler(enabled = page != null) { page = null }

    val filtered = channels.filter {
        (category == "All" || it.category == category || it.language == category) &&
        (!showFavorites || favorites.contains(it.name)) &&
        (query.isBlank() || it.name.contains(query, true) || it.language.contains(query, true))
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF07111F), Color(0xFF172B46), Color(0xFF090D18))))) {
            if (page != null) {
                Column(Modifier.fillMaxSize().statusBarsPadding()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { page = null }) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }
                        Text(pageTitle, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    OfficialWebPlayer(url = page!!, modifier = Modifier.fillMaxSize())
                }
            } else {
                Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_mitra_tv),
                            contentDescription = "MITRA TV logo",
                            modifier = Modifier.size(58.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("MITRA TV", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                            Text("Live TV • Official channels", color = Color(0xFFB8C9DD), fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search channels or language…") },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF8CB8F5), unfocusedBorderColor = Color.White.copy(alpha = .2f),
                            focusedContainerColor = Color.White.copy(alpha = .06f), unfocusedContainerColor = Color.White.copy(alpha = .06f),
                            focusedPlaceholderColor = Color(0xFF91A4BB), unfocusedPlaceholderColor = Color(0xFF91A4BB)
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Odia", "Hindi", "Regional", "News").forEach { item ->
                            FilterChip(selected = category == item && !showFavorites, onClick = { category = item; showFavorites = false }, label = { Text(item) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text(if (showFavorites) "FAVOURITES" else "CHANNEL GUIDE", color = Color(0xFF91A4BB), fontSize = 11.sp, letterSpacing = 2.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showFavorites = !showFavorites }) {
                            Icon(if (showFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = Color(0xFFFF8FA3), modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (showFavorites) "All channels" else "Favourites")
                        }
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 16.dp), modifier = Modifier.weight(1f)) {
                        items(filtered, key = { it.name }) { channel ->
                            ChannelCard(channel, favorites.contains(channel.name),
                                onFavorite = { if (favorites.contains(channel.name)) favorites.remove(channel.name) else favorites.add(channel.name) },
                                onOpen = { pageTitle = channel.name; page = channel.url })
                        }
                        item {
                            Spacer(Modifier.height(6.dp))
                            ProviderCard("WAVES by Prasar Bharati", "Official live TV, radio and regional content", { Icon(Icons.Default.Public, null, tint = Color.White) }) {
                                pageTitle = "WAVES • OFFICIAL"; page = WAVES_HOME
                            }
                            Text("Channel availability and playback are controlled by each official broadcaster. Direct in-app streams are not yet available for every channel.", color = Color(0xFF8296AE), fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(vertical = 12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelCard(channel: TvChannel, favorite: Boolean, onFavorite: () -> Unit, onOpen: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = .08f), RoundedCornerShape(18.dp)).border(1.dp, Color.White.copy(alpha = .13f), RoundedCornerShape(18.dp)).clickable(onClick = onOpen).padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Color(0xFF7898C5).copy(alpha = .24f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.LiveTv, null, tint = Color(0xFFD7E7FF))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(channel.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text("${channel.language} • ${channel.category}", color = Color(0xFF9FB0C4), fontSize = 11.sp)
        }
        IconButton(onClick = onFavorite) { Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Favourite", tint = if (favorite) Color(0xFFFF8FA3) else Color(0xFFB8C9DD)) }
        Text("OPEN", color = Color(0xFFB8D5FF), fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProviderCard(title: String, subtitle: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = .09f), RoundedCornerShape(20.dp)).border(1.dp, Color.White.copy(alpha = .16f), RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).background(Color(0xFF7898C5).copy(alpha = .25f), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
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
