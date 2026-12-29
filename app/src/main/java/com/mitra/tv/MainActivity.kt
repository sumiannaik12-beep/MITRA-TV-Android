package com.mitra.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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

private data class Channel(val name: String, val language: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MitraTvApp() }
    }
}

@Composable
private fun MitraTvApp() {
    val channels = remember {
        listOf(Channel("Odia channels", "Odia"), Channel("Hindi channels", "Hindi"))
    }
    var selected by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    var favourites by remember { mutableStateOf(setOf<String>()) }
    val visible = channels.filter {
        (selected == "All" || it.language == selected) && it.name.contains(query, ignoreCase = true)
    }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Box(Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF07111F), Color(0xFF172B46), Color(0xFF090D18)))
        )) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(18.dp))
                Text("MITRA", color = Color.White, fontSize = 13.sp, letterSpacing = 5.sp)
                Text("TV", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                Text("Your screen. Your languages.", color = Color(0xFFB8C9DD), fontSize = 14.sp)
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = .09f), RoundedCornerShape(22.dp))
                    .border(1.dp, Color.White.copy(alpha = .16f), RoundedCornerShape(22.dp)).padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint = Color(0xFFB8C9DD))
                    TextField(value = query, onValueChange = { query = it },
                        placeholder = { Text("Search channels", color = Color(0xFF91A4BB)) },
                        modifier = Modifier.weight(1f), singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
                        ))
                }
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("All", "Odia", "Hindi").forEach { item ->
                        FilterChip(selected = selected == item, onClick = { selected = item }, label = { Text(item) })
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text("EXPLORE CHANNELS", color = Color(0xFF91A4BB), fontSize = 11.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(visible) { channel ->
                        Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = .08f), RoundedCornerShape(20.dp))
                            .border(1.dp, Color.White.copy(alpha = .13f), RoundedCornerShape(20.dp)).padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(48.dp).background(Color(0xFF7898C5).copy(alpha = .25f), RoundedCornerShape(15.dp)),
                                contentAlignment = Alignment.Center) {
                                Text(channel.language.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(channel.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("Official free streams will appear here", color = Color(0xFF9FB0C4), fontSize = 11.sp)
                            }
                            Icon(if (channel.name in favourites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favourite",
                                tint = if (channel.name in favourites) Color(0xFFFF8DA1) else Color.White,
                                modifier = Modifier.clickable {
                                    favourites = if (channel.name in favourites) favourites - channel.name else favourites + channel.name
                                }.padding(8.dp))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Only authorised, free-to-watch streams will be added.",
                    color = Color(0xFF8296AE), fontSize = 11.sp, modifier = Modifier.padding(bottom = 16.dp))
            }
        }
    }
}
