package br.com.mpmusic

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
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
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private val Ink = Color(0xFF100D18)
private val Panel = Color(0xFF1D1728)
private val Purple = Color(0xFF9B5CFF)
private val Lavender = Color(0xFFD8BFFF)
private val Muted = Color(0xFFAAA1B8)
private const val API_BASE = "https://mp-music-api.onrender.com"

private data class VideoResult(
    val videoId: String,
    val title: String,
    val description: String,
    val channelTitle: String,
    val thumbnail: String
)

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
                Text("As músicas e playlists que você salvar aparecerão aqui.", color = Muted, fontSize = 14.sp)
            }
        }
        item {
            Text(
                "Encontre vídeos no YouTube e abra-os no aplicativo ou site oficial.",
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var results by remember { mutableStateOf<List<VideoResult>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun searchYouTube() {
        val term = query.trim()
        if (term.isEmpty() || loading) return
        scope.launch {
            loading = true
            searched = true
            error = null
            results = emptyList()
            try {
                results = withContext(Dispatchers.IO) { fetchVideos(term) }
                if (results.isEmpty()) error = "Nenhum resultado encontrado. Tente outro nome."
            } catch (e: Exception) {
                error = "Não foi possível pesquisar agora. Verifique sua internet e tente novamente."
            } finally {
                loading = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
        Button(
            onClick = { searchYouTube() },
            modifier = Modifier.fillMaxWidth(),
            enabled = query.isNotBlank() && !loading,
            colors = ButtonDefaults.buttonColors(containerColor = Purple),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(if (loading) "Pesquisando..." else "Pesquisar no YouTube")
        }
        if (!searched) {
            Text("Digite o nome de uma música ou artista para começar.", color = Muted, fontSize = 13.sp)
        }
        error?.let { Text(it, color = Lavender, fontSize = 13.sp) }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(results, key = { it.videoId }) { video ->
                VideoResultCard(video = video, onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${video.videoId}"))
                    context.startActivity(intent)
                })
            }
        }
    }
}

private fun fetchVideos(term: String): List<VideoResult> {
    val encoded = URLEncoder.encode(term, "UTF-8")
    val connection = (URL("$API_BASE/api/search?q=$encoded").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 15000
        readTimeout = 20000
        setRequestProperty("Accept", "application/json")
    }
    try {
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        if (code !in 200..299) throw IllegalStateException("HTTP $code")
        val array = JSONObject(body).optJSONArray("results") ?: return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            val id = item.optString("videoId")
            if (id.isBlank() || id == "null") return@mapNotNull null
            VideoResult(
                videoId = id,
                title = item.optString("title", "Vídeo sem título"),
                description = item.optString("description", ""),
                channelTitle = item.optString("channelTitle", ""),
                thumbnail = item.optString("thumbnail", "")
            )
        }
    } finally {
        connection.disconnect()
    }
}

@Composable
private fun VideoResultCard(video: VideoResult, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = video.thumbnail,
            contentDescription = "Miniatura de ${video.title}",
            modifier = Modifier.size(width = 112.dp, height = 72.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(video.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 2)
            Text(video.channelTitle, color = Lavender, fontSize = 11.sp, maxLines = 1)
            Text("Abrir no YouTube  ›", color = Muted, fontSize = 10.sp)
        }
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
