package com.funlmate.shaytan

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.TextureView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

private val Red = Color(0xFFE52335)
private val DarkRed = Color(0xFFB90020)
private val White = Color(0xFFFFFFFF)
private val SoftGray = Color(0xFFF5F5F7)
private val Dark = Color(0xFF202027)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Red,
                    secondary = DarkRed,
                    background = White,
                    surface = White
                )
            ) {
                FunimateApp()
            }
        }
    }
}

@Composable
fun FunimateApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            selectedVideo = uri
        }
    }

    if (selectedVideo == null) {
        HomeScreen(
            onSelectVideo = {
                picker.launch(arrayOf("video/*"))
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
fun RedWaves(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val path1 = Path().apply {
            moveTo(0f, h * 0.65f)
            cubicTo(w * 0.25f, h * 0.1f, w * 0.55f, h * 1.1f, w, h * 0.25f)
        }

        val path2 = Path().apply {
            moveTo(0f, h * 0.85f)
            cubicTo(w * 0.3f, h * 0.3f, w * 0.6f, h * 1.2f, w, h * 0.45f)
        }

        drawPath(
            path = path1,
            color = Red.copy(alpha = 0.85f),
            style = Stroke(width = 7f)
        )

        drawPath(
            path = path2,
            color = DarkRed.copy(alpha = 0.35f),
            style = Stroke(width = 4f)
        )
    }
}

@Composable
fun HomeScreen(onSelectVideo: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(18.dp))

        Text(
            text = "Funlmateشيطان",
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            color = Red
        )

        Text(
            text = "اصنع فيديوهاتك بإبداع",
            fontSize = 15.sp,
            color = Dark
        )

        Spacer(Modifier.height(25.dp))

        RedWaves(
            Modifier
                .fillMaxWidth()
                .height(120.dp)
        )

        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(SoftGray),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("▶", fontSize = 58.sp, color = Red)
                Spacer(Modifier.height(10.dp))
                Text(
                    "استوديو تحرير الفيديو",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark
                )
                Text(
                    "اختر فيديو وابدأ التعديل",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        Button(
            onClick = onSelectVideo,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Red)
        ) {
            Text(
                "＋  اختيار فيديو",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(30.dp))

        Text(
            "أدوات الاستوديو",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeTool("✂", "قص الفيديو", Modifier.weight(1f))
            HomeTool("♫", "الصوت", Modifier.weight(1f))
            HomeTool("✦", "التأثيرات", Modifier.weight(1f))
        }

        Spacer(Modifier.height(30.dp))

        Text(
            "FUNIMATE SHAYTAN",
            color = Red,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun HomeTool(
    symbol: String,
    title: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(SoftGray)
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(symbol, color = Red, fontSize = 28.sp)
        Text(title, color = Dark, fontSize = 12.sp)
    }
}

@Composable
fun EditorScreen(
    videoUri: Uri,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    var isPlaying by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var speed by remember { mutableFloatStateOf(1f) }
    var volume by remember { mutableFloatStateOf(1f) }
    var trimStart by remember(videoUri) { mutableFloatStateOf(0f) }
    var trimEnd by remember(videoUri) { mutableFloatStateOf(0f) }
    var selectedFilter by remember { mutableIntStateOf(0) }

    val player = remember(videoUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
            playWhenReady = false
        }
    }

    DisposableEffect(player) {
        onDispose {
            player.release()
        }
    }

    LaunchedEffect(player) {
        while (true) {
            position = player.currentPosition.coerceAtLeast(0L)
            val newDuration = player.duration
            duration = if (newDuration > 0) newDuration else 0L

            if (duration > 0 && trimEnd == 0f) {
                trimEnd = duration.toFloat()
            }

            isPlaying = player.isPlaying
            delay(300)
        }
    }

    LaunchedEffect(speed) {
        player.setPlaybackParameters(PlaybackParameters(speed))
    }

    LaunchedEffect(volume) {
        player.volume = volume
    }

    val maxDuration = duration.coerceAtLeast(1L).toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onBack) {
                Text("رجوع", color = Red, fontSize = 16.sp)
            }

            Text(
                "محرر الفيديو",
                color = Dark,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "SHAYTAN",
                color = Red,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { viewContext ->
                    TextureView(viewContext).apply {
                        player.setVideoTextureView(this)
                    }
                },
                update = { textureView ->
                    player.setVideoTextureView(textureView)
                },
                modifier = Modifier.fillMaxSize()
            )

            if (!isPlaying && position == 0L) {
                Text(
                    "معاينة الفيديو",
                    color = White.copy(alpha = 0.65f),
                    fontSize = 14.sp
                )
            }
        }

        Spacer(Modifier.height(15.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatTime(position), color = Dark, fontSize = 13.sp)
            Text(formatTime(duration), color = Dark, fontSize = 13.sp)
        }

        Slider(
            value = position.toFloat().coerceIn(0f, maxDuration),
            onValueChange = {
                player.seekTo(it.toLong())
                position = it.toLong()
            },
            valueRange = 0f..maxDuration,
            colors = SliderDefaults.colors(
                thumbColor = Red,
                activeTrackColor = Red,
                inactiveTrackColor = SoftGray
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorButton("↺", "إعادة") {
                player.seekTo(0)
            }

            EditorButton(
                if (isPlaying) "Ⅱ" else "▶",
                if (isPlaying) "إيقاف" else "تشغيل"
            ) {
                if (player.isPlaying) {
                    player.pause()
                } else {
                    player.play()
                }
            }

            EditorButton("↻", "تقديم") {
                player.seekTo((player.currentPosition + 5000L).coerceAtMost(duration))
            }
        }

        Spacer(Modifier.height(20.dp))

        EditorSectionTitle("✂  قص وتحديد المقطع")

        Text("بداية المقطع: ${formatTime(trimStart.toLong())}")
        Slider(
            value = trimStart.coerceIn(0f, maxDuration),
            onValueChange = {
                trimStart = it.coerceAtMost(trimEnd.takeIf { end -> end > 0f } ?: maxDuration)
            },
            valueRange = 0f..maxDuration,
            colors = SliderDefaults.colors(thumbColor = Red, activeTrackColor = Red)
        )

        Text("نهاية المقطع: ${formatTime(trimEnd.toLong())}")
        Slider(
            value = trimEnd.coerceIn(0f, maxDuration),
            onValueChange = {
                trimEnd = it.coerceAtLeast(trimStart).coerceAtMost(maxDuration)
            },
            valueRange = 0f..maxDuration,
            colors = SliderDefaults.colors(thumbColor = Red, activeTrackColor = Red)
        )

        OutlinedButton(
            onClick = {
                player.seekTo(trimStart.toLong())
                Toast.makeText(
                    context,
                    "تم الانتقال إلى بداية التحديد",
                    Toast.LENGTH_SHORT
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("الانتقال إلى بداية المقطع", color = Red)
        }

        Spacer(Modifier.height(20.dp))

        EditorSectionTitle("⚡  سرعة الفيديو")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf(0.5f, 1f, 1.5f, 2f).forEach { value ->
                FilterChip(
                    selected = speed == value,
                    onClick = { speed = value },
                    label = { Text("${value}x") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Red,
                        selectedLabelColor = White
                    )
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        EditorSectionTitle("♫  مستوى الصوت")

        Slider(
            value = volume,
            onValueChange = { volume = it },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = Red,
                activeTrackColor = Red
            )
        )

        Text(
            "${(volume * 100).toInt()}%",
            color = Red,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        EditorSectionTitle("✦  الفلاتر")

        val filters = listOf("عادي", "سينمائي", "أبيض وأسود", "دافئ")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEachIndexed { index, name ->
                FilterChip(
                    selected = selectedFilter == index,
                    onClick = { selectedFilter = index },
                    label = { Text(name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Red,
                        selectedLabelColor = White
                    )
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = {
                Toast.makeText(
                    context,
                    "تم حفظ إعدادات التحرير. تصدير الفيديو سيُضاف في المرحلة التالية.",
                    Toast.LENGTH_LONG
                ).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Red)
        ) {
            Text(
                "حفظ إعدادات التحرير",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(25.dp))
    }
}

@Composable
fun EditorSectionTitle(title: String) {
    Text(
        title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Red
    )
    Spacer(Modifier.height(8.dp))
}

@Composable
fun EditorButton(
    symbol: String,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Text(symbol, color = Red, fontSize = 27.sp)
        Text(label, color = Dark, fontSize = 12.sp)
    }
}

fun formatTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
