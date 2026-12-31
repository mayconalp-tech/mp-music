package br.com.mpmusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF100D18)
private val Panel = Color(0xFF1D1728)
private val Purple = Color(0xFF9B5CFF)
private val Lavender = Color(0xFFD8BFFF)
private val Muted = Color(0xFFAAA1B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MpMusicApp() }
    }
}

@Composable
private fun MpMusicApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var playing by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink,
            surface = Panel,
            primary = Purple,
            secondary = Lavender
        )
    ) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF181321)) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
                        label = { Text("Início") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                        label = { Text("Buscar") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.LibraryMusic, contentDescription = "Biblioteca") },
                        label = { Text("Biblioteca") }
                    )
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 22.dp, bottom = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                Brush.linearGradient(listOf(Purple, Color(0xFF5B2CA5))),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("MP MUSIC", color = Color.White, fontWeight = FontWeight.Black, fontSize = 19.sp)
                        Text("Sua música, seu ritmo", color = Muted, fontSize = 11.sp)
                    }
                }

                when (selectedTab) {
                    0 -> HomeScreen(onSearch = { selectedTab = 1 })
                    1 -> SearchScreen(query = query, onQueryChange = { query = it })
                    else -> LibraryScreen()
                }

                Spacer(Modifier.weight(1f))
                MiniPlayer(playing = playing, onToggle = { playing = !playing })
            }
        }
    }
}

@Composable
private fun HomeScreen(onSearch: () -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Column {
                Text("Boa música começa aqui", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(7.dp))
                Text("Encontre, explore e organize o que você gosta.", color = Muted, fontSize = 14.sp)
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Panel, RoundedCornerShape(18.dp))
                    .clickable { onSearch() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = Lavender)
                Spacer(Modifier.width(10.dp))
                Text("Buscar músicas e artistas", color = Muted)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Explore", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExploreCard("Lançamentos", "Descubra novidades", Modifier.weight(1f))
                    ExploreCard("Para você", "Sua próxima favorita", Modifier.weight(1f))
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sua biblioteca", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(
                    "As músicas e playlists que você salvar aparecerão aqui.",
                    color = Muted,
                    fontSize = 14.sp
                )
            }
        }
        item {
            Text(
                "A pesquisa e a reprodução do YouTube serão conectadas usando os recursos oficiais da plataforma.",
                color = Muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun ExploreCard(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(126.dp)
            .background(
                Brush.linearGradient(listOf(Color(0xFF42236B), Color(0xFF21172F))),
                RoundedCornerShape(18.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Lavender, fontSize = 11.sp)
    }
}

@Composable
private fun SearchScreen(query: String, onQueryChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Buscar", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Nome da música ou artista") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Purple,
                unfocusedBorderColor = Color(0xFF51465E),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Lavender
            )
        )
        Text(
            if (query.isBlank()) "Digite para procurar músicas e artistas no YouTube."
            else "Pesquisa pronta para conectar ao YouTube: “$query”",
            color = Muted,
            fontSize = 13.sp
        )
        Text(
            "A reprodução será feita pelo player permitido pelo YouTube. O app não extrairá áudio protegido.",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun LibraryScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Biblioteca", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(18.dp))
                .padding(22.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = Lavender, modifier = Modifier.size(34.dp))
                Spacer(Modifier.height(10.dp))
                Text("Sua coleção começa aqui", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text("Salve músicas e crie suas playlists.", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MiniPlayer(playing: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .background(Color(0xFF2A2038), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(Purple.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.MusicNote, contentDescription = null, tint = Lavender)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("MP Music", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text("Escolha uma música para começar", color = Muted, fontSize = 10.sp)
        }
        IconButton(onClick = onToggle) {
            Icon(
                Icons.Default.PlayArrow,
                contentDescription = if (playing) "Pausar" else "Reproduzir",
                tint = Color.White
            )
        }
    }
}
