package com.example.riffcache

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.riffcache.data.model.CachedTrack
import com.example.riffcache.ui.theme.RiffCacheTheme
import com.example.riffcache.ui.track.TrackEvent
import com.example.riffcache.ui.track.TrackViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RiffCacheTheme {
                val nav = rememberNavController()
                NavHost(navController = nav, startDestination = "home") {
                    composable("home") { HomeScreen(nav) }
                    composable("favorites") { FavoritesScreen(nav) }
                    composable(
                        route = "detail/{trackId}",
                        arguments = listOf(navArgument("trackId") { type = NavType.LongType })
                    ) { backStack ->
                        DetailScreen(nav, backStack.arguments?.getLong("trackId") ?: 0L)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(nav: NavHostController) {
    val vm: TrackViewModel = viewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = { nav.navigate("favorites") }) {
            Text("★ Избранное")
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("поиск") },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        Button(
            onClick = {
                vm.onEvent(TrackEvent.QueryChanged(query))
                vm.onEvent(TrackEvent.Refresh)
            },
            modifier = Modifier.padding(horizontal = 16.dp)
        ) { Text("Найти") }

        if (state.isLoading) {
            CircularProgressIndicator(Modifier.padding(16.dp))
        }
        state.errorMessage?.let {
            Text("Ошибка: $it", color = Color.Red, modifier = Modifier.padding(16.dp))
        }
        if (!state.isLoading && state.tracks.isEmpty()) {
            Text("Пусто. Введите запрос.", modifier = Modifier.padding(16.dp))
        }
        LazyColumn {
            items(state.tracks, key = { it.id }) { track ->
                TrackCard(track) { nav.navigate("detail/${track.id}") }
            }
        }
    }
}

@Composable
fun FavoritesScreen(nav: NavHostController) {
    val vm: TrackViewModel = viewModel()
    val favs by vm.favorites.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = { nav.popBackStack() }) { Text("← Назад") }
        if (favs.isEmpty()) {
            Text("Нет избранного", modifier = Modifier.padding(16.dp))
        }
        LazyColumn {
            items(favs, key = { it.id }) { track ->
                TrackCard(track) { nav.navigate("detail/${track.id}") }
            }
        }
    }
}

@Composable
fun DetailScreen(nav: NavHostController, id: Long) {
    val vm: TrackViewModel = viewModel()
    val track: CachedTrack? = vm.getTrackById(id).collectAsStateWithLifecycle(initialValue = null).value
    var isPlaying by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = { nav.popBackStack() }) { Text("← Назад") }
        if (track == null) {
            Text("Загрузка...")
            return@Column
        }
        AsyncImage(model = track.coverUrl, contentDescription = null, modifier = Modifier.size(200.dp))
        Spacer(Modifier.height(12.dp))
        Text(track.title, style = MaterialTheme.typography.headlineSmall)
        Text(track.artistName)
        Text(track.albumTitle)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { vm.onEvent(TrackEvent.ToggleFavorite(track.id, !track.isFavorite)) }) {
            Text(if (track.isFavorite) "★ В избранном" else "☆ В избранное")
        }
        Spacer(Modifier.height(12.dp))
        track.previewUrl?.let { url ->
            Button(
                onClick = {
                    if (isPlaying) {
                        mediaPlayer?.pause()
                        isPlaying = false
                    } else {
                        if (mediaPlayer == null) {
                            mediaPlayer = MediaPlayer().apply {
                                setDataSource(url)
                                prepareAsync()
                                setOnPreparedListener {
                                    start()
                                    isPlaying = true
                                }
                                setOnCompletionListener {
                                    isPlaying = false
                                }
                            }
                        } else {
                            mediaPlayer?.start()
                            isPlaying = true
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isPlaying) "⏸ Пауза" else "▶ Слушать превью")
            }
        }
    }
}

@Composable
fun TrackCard(track: CachedTrack, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = track.coverUrl, contentDescription = null, modifier = Modifier.size(56.dp))
            Column(Modifier.padding(start = 12.dp)) {
                Text(track.title, style = MaterialTheme.typography.titleMedium)
                Text(track.artistName, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}