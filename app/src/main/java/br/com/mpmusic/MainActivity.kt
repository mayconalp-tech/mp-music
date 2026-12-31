package br.com.mpmusic

import android.content.Context
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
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
private const val PREFS_NAME = "mp_music_library"
private const val PLAYLISTS_KEY = "playlists_json"

private data class VideoResult(
    val videoId: String,
    val title: String,
    val description: String,
    val channelTitle: String,
    val thumbnail: String
)

private fun loadPlaylists(context: Context): Map<String, List<VideoResult>> {
    return try {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(PLAYLISTS_KEY, "{}") ?: "{}"
        val root = JSONObject(raw)
        buildMap {
            val keys = root.keys()
            while (keys.hasNext()) {
                val name = keys.next()
                val array = root.optJSONArray(name) ?: JSONArray()
                val videos = (0 until array.length()).mapNotNull { i ->
                    val item = array.optJSONObject(i) ?: return@mapNotNull null
                    val id = item.optString("videoId")
                    if (id.isBlank()) null else VideoResult(
                        id, item.optString("title"), item.optString("description"),
                        item.optString("channelTitle"), item.optString("thumbnail")
                    )
                }
                put(name, videos)
            }
        }
    } catch (_: Exception) {
        emptyMap()
    }
}

private fun savePlaylists(context: Context, playlists: Map<String, List<VideoResult>>) {
    val root = JSONObject()
    playlists.forEach { (name, videos) ->
        val array = JSONArray()
        videos.forEach { video ->
            array.put(JSONObject().apply {
                put("videoId", video.videoId)
                put("title", video.title)
                put("description", video.description)
                put("channelTitle", video.channelTitle)
                put("thumbnail", video.thumbnail)
            })
        }
        root.put(name, array)
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString(PLAYLISTS_KEY, root.toString()).apply()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MpMusicApp() }
    }
}

@Composable
private fun MpMusicApp() {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var playlists by remember { mutableStateOf(loadPlaylists(context)) }
    var videoToAdd by remember { mutableStateOf<VideoResult?>(null) }
    var playingVideo by remember { mutableStateOf<VideoResult?>(null) }

    fun persist(updated: Map<String, List<VideoResult>>) {
        playlists = updated
        savePlaylists(context, updated)
    }

    fun addToPlaylist(name: String, video: VideoResult) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val current = playlists[cleanName].orEmpty()
        if (current.none { it.videoId == video.videoId }) {
            persist(playlists + (cleanName to (current + video)))
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink, surface = Panel, primary = Purple, secondary = Lavender
        )
    ) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF181321)) {
                    NavigationBarItem(
                        selected = selectedTab == 0, onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
                        label = { Text("Início") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1, onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                        label = { Text("Buscar") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2, onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.LibraryMusic, contentDescription = "Biblioteca") },
                        label = { Text("Biblioteca") }
                    )
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(42.dp).background(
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
                    0 -> HomeScreen(onSearch = { selectedTab = 1 }, playlistCount = playlists.size)
                    1 -> SearchScreen(
                        query = query,
                        onQueryChange = { query = it },
                        onPlay = { playingVideo = it },
                        onAdd = { videoToAdd = it }
                    )
                    else -> LibraryScreen(
                        playlists = playlists,
                        onPlay = { playingVideo = it },
                        onRemoveSong = { name, video ->
                            persist(playlists + (name to playlists[name].orEmpty().filterNot { it.videoId == video.videoId }))
                        },
                        onDeletePlaylist = { name -> persist(playlists - name) },
                        onCreatePlaylist = { name ->
                            val clean = name.trim()
                            if (clean.isNotEmpty() && !playlists.containsKey(clean)) persist(playlists + (clean to emptyList()))
                        }
                    )
                }
            }
        }
    }

    if (videoToAdd != null) {
        AddToPlaylistDialog(
            playlists = playlists.keys.toList(),
            onDismiss = { videoToAdd = null },
            onChoose = { name ->
                videoToAdd?.let { addToPlaylist(name, it) }
                videoToAdd = null
            }
        )
    }

    if (playingVideo != null) {
        YouTubePlayerDialog(video = playingVideo!!, onDismiss = { playingVideo = null })
    }
}

@Composable
private fun HomeScreen(onSearch: () -> Unit, playlistCount: Int) {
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
                modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp))
                    .clickable { onSearch() }.padding(16.dp),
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
                Text("$playlistCount playlist(s) criada(s). Suas músicas salvas ficam no aparelho.", color = Muted, fontSize = 14.sp)
            }
        }
        item {
            Text("As músicas do YouTube são reproduzidas pelo player oficial incorporado.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ExploreCard(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.height(126.dp).background(
            Brush.linearGradient(listOf(Color(0xFF42236B), Color(0xFF21172F))),
            RoundedCornerShape(18.dp)
        ).padding(14.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Lavender, fontSize = 11.sp)
    }
}

@Composable
private fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onPlay: (VideoResult) -> Unit,
    onAdd: (VideoResult) -> Unit
) {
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
            } catch (_: Exception) {
                error = "Não foi possível pesquisar agora. Verifique sua internet e tente novamente."
            } finally {
                loading = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Buscar", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = query, onValueChange = onQueryChange, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Nome da música ou artista") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true, shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Purple, unfocusedBorderColor = Color(0xFF51465E),
                focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = Lavender
            )
        )
        Button(
            onClick = { searchYouTube() }, modifier = Modifier.fillMaxWidth(),
            enabled = query.isNotBlank() && !loading,
            colors = ButtonDefaults.buttonColors(containerColor = Purple),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text(if (loading) "Pesquisando..." else "Pesquisar no YouTube")
        }
        if (!searched) Text("Digite o nome de uma música ou artista para começar.", color = Muted, fontSize = 13.sp)
        error?.let { Text(it, color = Lavender, fontSize = 13.sp) }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(results, key = { it.videoId }) { video ->
                VideoResultCard(video = video, onPlay = { onPlay(video) }, onAdd = { onAdd(video) })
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
        val array = JSONObject(body).optJSONArray("items") ?: return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            val id = item.optString("videoId")
            if (id.isBlank() || id == "null") return@mapNotNull null
            VideoResult(
                id, item.optString("title", "Vídeo sem título"),
                item.optString("description", ""), item.optString("channelTitle", ""),
                item.optString("thumbnail", "")
            )
        }
    } finally {
        connection.disconnect()
    }
}

@Composable
private fun VideoResultCard(video: VideoResult, onPlay: () -> Unit, onAdd: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = video.thumbnail, contentDescription = "Miniatura de ${video.title}",
                modifier = Modifier.size(width = 112.dp, height = 72.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(video.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 2)
                Text(video.channelTitle, color = Lavender, fontSize = 11.sp, maxLines = 1)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onPlay, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Purple),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Reproduzir")
            }
            OutlinedButton(
                onClick = onAdd, modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp)
            ) {
                Icon(Icons.Default.PlaylistAdd, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Playlist")
            }
        }
    }
}

@Composable
private fun AddToPlaylistDialog(
    playlists: List<String>,
    onDismiss: () -> Unit,
    onChoose: (String) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar à playlist") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (playlists.isNotEmpty()) {
                    Text("Suas playlists", fontWeight = FontWeight.Bold)
                    playlists.forEach { name ->
                        TextButton(onClick = { onChoose(name) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.LibraryMusic, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(name)
                        }
                    }
                } else {
                    Text("Você ainda não criou uma playlist.")
                }
                HorizontalDivider()
                OutlinedTextField(
                    value = newName, onValueChange = { newName = it },
                    label = { Text("Nome da nova playlist") }, singleLine = true
                )
                Button(
                    onClick = { onChoose(newName) },
                    enabled = newName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Criar e adicionar")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } }
    )
}

@Composable
private fun LibraryScreen(
    playlists: Map<String, List<VideoResult>>,
    onPlay: (VideoResult) -> Unit,
    onRemoveSong: (String, VideoResult) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onCreatePlaylist: (String) -> Unit
) {
    var selectedName by remember { mutableStateOf<String?>(null) }
    var newName by remember { mutableStateOf("") }
    val selected = selectedName?.let { playlists[it] }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (selectedName != null && selected != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedName = null }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                }
                Text(selectedName!!, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
            if (selected.isEmpty()) {
                Text("Esta playlist ainda está vazia. Adicione músicas pela busca.", color = Muted)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(selected, key = { it.videoId }) { video ->
                        Row(
                            modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(video.thumbnail, contentDescription = null, modifier = Modifier.size(72.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(video.title, color = Color.White, maxLines = 2, fontSize = 12.sp)
                                Text(video.channelTitle, color = Lavender, fontSize = 10.sp)
                                TextButton(onClick = { onPlay(video) }) { Text("▶ Reproduzir") }
                            }
                            IconButton(onClick = { onRemoveSong(selectedName!!, video) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remover", tint = Lavender)
                            }
                        }
                    }
                }
            }
        } else {
            Text("Biblioteca", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newName, onValueChange = { newName = it },
                    modifier = Modifier.weight(1f), label = { Text("Nova playlist") }, singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        val name = newName.trim()
                        if (name.isNotEmpty() && !playlists.containsKey(name)) {
                            onCreatePlaylist(name)
                            newName = ""
                        }
                    },
                    enabled = newName.isNotBlank() && !playlists.containsKey(newName.trim()),
                    contentPadding = PaddingValues(12.dp)
                ) { Icon(Icons.Default.Add, contentDescription = "Criar playlist") }
            }
            if (playlists.isEmpty()) {
                Text("Crie sua primeira playlist ou adicione uma música pela busca.", color = Muted, fontSize = 13.sp)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(playlists.keys.sorted(), key = { it }) { name ->
                        Row(
                            modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp))
                                .clickable { selectedName = name }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = Lavender)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("${playlists[name].orEmpty().size} música(s)", color = Muted, fontSize = 11.sp)
                            }
                            IconButton(onClick = { onDeletePlaylist(name) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Excluir playlist", tint = Muted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YouTubePlayerDialog(video: VideoResult, onDismiss: () -> Unit) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().background(Ink, RoundedCornerShape(18.dp)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(video.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 2)
            AndroidView(
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                factory = { viewContext ->
                    WebView(viewContext).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.loadsImagesAutomatically = true
                        settings.javaScriptCanOpenWindowsAutomatically = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        webChromeClient = WebChromeClient()
                        webViewClient = WebViewClient()
                        val html = """
                            <!DOCTYPE html>
                            <html><head>
                            <meta name="viewport" content="width=device-width, initial-scale=1.0">
                            <style>
                              html,body,#player{margin:0;padding:0;width:100%;height:100%;background:#000;overflow:hidden}
                              iframe{width:100%;height:100%;border:0}
                            </style>
                            </head><body>
                            <div id="player">
                              <iframe
                                src="https://www.youtube.com/embed/${video.videoId}?playsinline=1&rel=0"
                                title="YouTube video player"
                                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                                referrerpolicy="strict-origin-when-cross-origin"
                                allowfullscreen>
                              </iframe>
                            </div>
                            </body></html>
                        """.trimIndent()
                        loadDataWithBaseURL("https://mp-music.onrender.com/", html, "text/html", "UTF-8", null)
                    }
                },
                update = {}
            )
            Text("Se o vídeo permitir reprodução incorporada, toque no botão de reprodução do próprio player.", color = Muted, fontSize = 11.sp)
            OutlinedButton(
                onClick = {
                    val intent = android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://www.youtube.com/watch?v=" + video.videoId)
                    )
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Abrir no YouTube") }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Fechar") }
        }
    }
}
