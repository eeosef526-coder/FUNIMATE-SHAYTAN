package com.funlmate.shaytan

import kotlinx.coroutines.delay
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private val Red = Color(0xFFE53935)
private val Dark = Color(0xFF202020)
private val Light = Color(0xFFF7F7F7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Light
                ) {
                    FunimateApp()
                }
            }
        }
    }
}

@Composable
fun FunimateApp() {
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        selectedVideo = uri
    }

    if (selectedVideo == null) {
        HomeScreen(
            onSelectVideo = {
                videoPicker.launch(arrayOf("video/*"))
            }
        )
    } else {
        EditorScreen(
            videoUri = selectedVideo!!,
            onBack = {
                selectedVideo = null
            }
        )
    }
}

@Composable
fun HomeScreen(onSelectVideo: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Light)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Funlmate",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Dark
                )

                Text(
                    text = "SHAYTAN EDITION",
                    fontSize = 12.sp,
                    color = Red,
                    fontWeight = FontWeight.Bold
                )
            }

            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                tint = Red,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(35.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .border(
                    2.dp,
                    Red,
                    RoundedCornerShape(28.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.VideoLibrary,
                    contentDescription = null,
                    tint = Red,
                    modifier = Modifier.size(65.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "ابدأ صناعة الفيديو",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark
                )

                Text(
                    "اختر فيديو من هاتفك وابدأ التعديل",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = onSelectVideo,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Red
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                "إنشاء مشروع جديد",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            "أدوات التحرير",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Spacer(modifier = Modifier.height(15.dp))

        val tools = listOf(
            "قص الفيديو",
            "المؤثرات",
            "الموسيقى",
            "النصوص",
            "السرعة"
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(tools) { tool ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Text(
                        text = tool,
                        modifier = Modifier.padding(
                            horizontal = 18.dp,
                            vertical = 20.dp
                        ),
                        color = Dark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            "Funlmateشيطان",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = Red,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun EditorScreen(
    videoUri: Uri,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    var isPlaying by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    var volume by remember { mutableFloatStateOf(1f) }
    var duration by remember { mutableLongStateOf(0L) }
    var position by remember { mutableLongStateOf(0L) }
    var splitPoints by remember(videoUri) { mutableStateOf(listOf<Long>()) }

    val exoPlayer = remember(videoUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
            playWhenReady = false
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object :
            androidx.media3.common.Player.Listener {

            override fun onPlaybackStateChanged(
                playbackState: Int
            ) {
                duration = exoPlayer.duration.coerceAtLeast(0L)
            }

            override fun onIsPlayingChanged(
                playing: Boolean
            ) {
                isPlaying = playing
            }
        }

        exoPlayer.addListener(listener)

        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            position = exoPlayer.currentPosition
            duration = exoPlayer.duration.coerceAtLeast(0L)
            delay(500)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Light)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "رجوع",
                    tint = Red
                )
            }

            Text(
                "محرر الفيديو",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Dark
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        AndroidView(
            factory = { viewContext ->
                PlayerView(viewContext).apply {
                    player = exoPlayer
                    useController = false
                }
            },
            update = { playerView ->
                playerView.player = exoPlayer
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black)
        )

        Spacer(modifier = Modifier.height(15.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    exoPlayer.seekTo(
                        (exoPlayer.currentPosition - 5000)
                            .coerceAtLeast(0)
                    )
                }
            ) {
                Icon(
                    Icons.Default.FastRewind,
                    contentDescription = "رجوع 5 ثوان",
                    tint = Dark
                )
            }

            IconButton(
                onClick = {
                    if (exoPlayer.isPlaying) {
                        exoPlayer.pause()
                    } else {
                        exoPlayer.play()
                    }
                }
            ) {
                Icon(
                    if (isPlaying)
                        Icons.Default.Pause
                    else
                        Icons.Default.PlayArrow,
                    contentDescription = "تشغيل",
                    tint = Red,
                    modifier = Modifier.size(48.dp)
                )
            }

            IconButton(
                onClick = {
                    exoPlayer.seekTo(
                        exoPlayer.currentPosition + 5000
                    )
                }
            ) {
                Icon(
                    Icons.Default.FastForward,
                    contentDescription = "تقديم 5 ثوان",
                    tint = Dark
                )
            }
        }

        Text(
            "${formatTime(position)} / ${formatTime(duration)}",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = Dark
        )

        Slider(
            value = if (duration > 0)
                position.toFloat().coerceIn(0f, duration.toFloat())
            else 0f,
            onValueChange = {
                exoPlayer.seekTo(it.toLong())
            },
            valueRange = 0f..(duration.coerceAtLeast(1L).toFloat()),
            colors = SliderDefaults.colors(
                thumbColor = Red,
                activeTrackColor = Red
            )
        )

        Button(
            onClick = {
                if (
                    duration > 0L &&
                    position > 0L &&
                    position < duration &&
                    splitPoints.none {
                        kotlin.math.abs(it - position) < 250L
                    }
                ) {
                    splitPoints = (splitPoints + position).sorted()
                }
            },
            enabled = duration > 0L && position > 0L && position < duration,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Red),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.ContentCut, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("تقسيم الفيديو عند المؤشر")
        }

        Text(
            "المقاطع: ${splitPoints.size + 1}",
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        if (splitPoints.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(splitPoints) { splitPoint ->
                    Card(
                        modifier = Modifier.clickable {
                            exoPlayer.seekTo(splitPoint)
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            "حد فاصل ${formatTime(splitPoint)}",
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 10.dp
                            ),
                            color = Red,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Text(
            "سرعة الفيديو",
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Slider(
            value = speed,
            onValueChange = {
                speed = it
                exoPlayer.setPlaybackSpeed(it)
            },
            valueRange = 0.25f..2f,
            colors = SliderDefaults.colors(
                thumbColor = Red,
                activeTrackColor = Red
            )
        )

        Text(
            "الصوت",
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Slider(
            value = volume,
            onValueChange = {
                volume = it
                exoPlayer.volume = it
            },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = Red,
                activeTrackColor = Red
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                exoPlayer.pause()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Red
            ),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text(
                "إيقاف المعاينة",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatTime(milliseconds: Long): String {
    val totalSeconds = milliseconds / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return "%02d:%02d".format(minutes, seconds)
}
