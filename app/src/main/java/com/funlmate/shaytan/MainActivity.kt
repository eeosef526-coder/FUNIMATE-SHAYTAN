package com.funlmate.shaytan

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.MediaItem
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

private val Red = Color(0xFFE50920)
private val Dark = Color(0xFF171717)
private val White = Color.White
private val SoftGray = Color(0xFFF5F5F5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.WHITE
        window.navigationBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Red,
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
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            selectedVideo = uri
        }
    }

    BackHandler(enabled = selectedVideo != null) {
        selectedVideo = null
    }

    if (selectedVideo != null) {
        EditorScreen(
            videoUri = selectedVideo!!,
            onBack = { selectedVideo = null }
        )
    } else {
        HomeScreen(
            selectedTab = selectedTab,
            onTabChange = { selectedTab = it },
            onCreate = {
                picker.launch(arrayOf("video/*"))
            }
        )
    }
}

@Composable
fun HomeScreen(
    selectedTab: Int,
    onTabChange: (Int) -> Unit,
    onCreate: () -> Unit
) {
    Scaffold(
        containerColor = White,
        bottomBar = {
            NavigationBar(containerColor = White) {
                val items = listOf(
                    Triple("الرئيسية", Icons.Default.Home, 0),
                    Triple("مشاريعي", Icons.Default.VideoLibrary, 1),
                    Triple("التأثيرات", Icons.Default.AutoAwesome, 2),
                    Triple("حسابي", Icons.Default.Person, 3)
                )

                items.forEach { item ->
                    NavigationBarItem(
                        selected = selectedTab == item.third,
                        onClick = { onTabChange(item.third) },
                        icon = {
                            Icon(item.second, null)
                        },
                        label = {
                            Text(item.first, fontSize = 10.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Red,
                            selectedTextColor = Red,
                            indicatorColor = Color(0xFFFFE5E8)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Header()

            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(
                    when (selectedTab) {
                        1 -> "مشاريعك"
                        2 -> "اكتشف التأثيرات"
                        3 -> "حسابك"
                        else -> "ابدأ الإبداع"
                    },
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Dark
                )

                Text(
                    "حوّل أفكارك إلى فيديوهات مميزة",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(22.dp))

                Button(
                    onClick = onCreate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red
                    )
                ) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(9.dp))
                    Text(
                        "إنشاء مشروع جديد",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    "مشاريعك الأخيرة",
                    color = Dark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )

                Spacer(Modifier.height(14.dp))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(SoftGray, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Movie,
                            null,
                            tint = Red,
                            modifier = Modifier.size(45.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("ابدأ مشروعك الأول", fontWeight = FontWeight.Bold)
                        Text(
                            "اختر فيديو من هاتفك",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(25.dp))

                Text(
                    "أدوات الإبداع",
                    color = Dark,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeatureCard("تأثيرات", "لمسات إبداعية", Modifier.weight(1f))
                    FeatureCard("انتقالات", "حركة سلسة", Modifier.weight(1f))
                }

                Spacer(Modifier.height(25.dp))
            }
        }
    }
}

@Composable
fun Header() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        CanvasCracks()

        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "♛ Funlmateشيطان",
                color = Dark,
                fontSize = 27.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "PRO VIDEO EDITOR",
                color = Red,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )
        }
    }
}

@Composable
fun CanvasCracks() {
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width * .12f, size.height * .35f)
            lineTo(size.width * .07f, size.height * .55f)
            lineTo(size.width * .19f, size.height * .8f)
        }
        drawPath(path, Red.copy(alpha = .7f), style =
            androidx.compose.ui.graphics.drawscope.Stroke(3f))

        val second = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width, 0f)
            lineTo(size.width * .88f, size.height * .35f)
            lineTo(size.width * .94f, size.height * .6f)
            lineTo(size.width * .82f, size.height * .82f)
        }
        drawPath(second, Red.copy(alpha = .7f), style =
            androidx.compose.ui.graphics.drawscope.Stroke(3f))
    }
}

@Composable
fun FeatureCard(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .height(105.dp)
            .background(SoftGray, RoundedCornerShape(17.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(9.dp).background(Red, CircleShape))
        Spacer(Modifier.height(9.dp))
        Text(title, color = Dark, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
fun EditorScreen(videoUri: Uri, onBack: () -> Unit) {
    val context = LocalContext.current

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

    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableFloatStateOf(0f) }
    var duration by remember { mutableFloatStateOf(1f) }
    var selectedTool by remember { mutableStateOf("قص") }
    var speed by remember { mutableFloatStateOf(1f) }
    var volume by remember { mutableFloatStateOf(1f) }
    var overlayText by remember { mutableStateOf("") }

    LaunchedEffect(player) {
        while (true) {
            position = player.currentPosition.toFloat()
            duration = player.duration
                .takeIf { it > 0 }
                ?.toFloat() ?: 1f
            playing = player.isPlaying
            delay(300)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(White)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = Dark)
            }

            Text(
                "استوديو التحرير",
                color = Dark,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            TextButton(onClick = {
                player.pause()
                playing = false
            }) {
                Text("تم", color = Red, fontWeight = FontWeight.Bold)
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF101010)),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = {
                    PlayerView(it).apply {
                        this.player = player
                        useController = false
                        setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                    }
                },
                update = { it.player = player }
            )

            if (overlayText.isNotBlank()) {
                Text(
                    overlayText,
                    color = White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .background(Color.Black.copy(alpha = .25f))
                        .padding(8.dp)
                )
            }

            Text(
                "FUNIMATE",
                color = White.copy(alpha = .35f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            )
        }

        Column(
            Modifier
                .fillMaxWidth()
                .background(White)
                .padding(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(formatTime(position.toLong()), color = Red, fontSize = 12.sp)
                Text("المعاينة", color = Dark, fontWeight = FontWeight.Bold)
                Text(formatTime(duration.toLong()), color = Color.Gray, fontSize = 12.sp)
            }

            Slider(
                value = position.coerceIn(0f, duration.coerceAtLeast(1f)),
                onValueChange = {
                    position = it
                    player.seekTo(it.toLong())
                },
                valueRange = 0f..duration.coerceAtLeast(1f),
                colors = SliderDefaults.colors(
                    thumbColor = Red,
                    activeTrackColor = Red,
                    inactiveTrackColor = Color.LightGray
                )
            )

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    player.seekTo((player.currentPosition - 5000).coerceAtLeast(0))
                }) {
                    Icon(Icons.Default.FastRewind, null, tint = Dark)
                }

                IconButton(
                    onClick = {
                        if (player.isPlaying) player.pause()
                        else player.play()
                        playing = player.isPlaying
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .background(Red, CircleShape)
                ) {
                    Icon(
                        if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                        null,
                        tint = White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                IconButton(onClick = {
                    player.seekTo(
                        (player.currentPosition + 5000)
                            .coerceAtMost(player.duration.coerceAtLeast(0))
                    )
                }) {
                    Icon(Icons.Default.FastForward, null, tint = Dark)
                }
            }

            Spacer(Modifier.height(15.dp))

            Text(
                "الخط الزمني",
                color = Dark,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(10.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(65.dp)
                    .background(Color(0xFFFFE9EC), RoundedCornerShape(12.dp))
                    .border(1.dp, Red.copy(alpha = .5f), RoundedCornerShape(12.dp))
                    .clickable {
                        player.seekTo(0)
                    }
                    .padding(10.dp)
            ) {
                Row(
                    Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Movie, null, tint = Red)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("مسار الفيديو", color = Dark, fontWeight = FontWeight.Bold)
                        Text("المقطع الرئيسي", color = Color.Gray, fontSize = 10.sp)
                    }
                    Icon(Icons.Default.GraphicEq, null, tint = Red)
                }
            }

            Spacer(Modifier.height(17.dp))

            Text(
                "أدوات التحرير",
                color = Dark,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(12.dp))

            val tools = listOf(
                Triple("قص", Icons.Default.ContentCut, "قص"),
                Triple("سرعة", Icons.Default.Speed, "سرعة"),
                Triple("صوت", Icons.Default.VolumeUp, "صوت"),
                Triple("نص", Icons.Default.TextFields, "نص"),
                Triple("تأثيرات", Icons.Default.AutoAwesome, "تأثيرات"),
                Triple("موسيقى", Icons.Default.MusicNote, "موسيقى")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tools.size) { index ->
                    val tool = tools[index]
                    Column(
                        Modifier
                            .width(70.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                if (selectedTool == tool.third)
                                    Color(0xFFFFE5E8) else SoftGray
                            )
                            .clickable { selectedTool = tool.third }
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            tool.second,
                            null,
                            tint = if (selectedTool == tool.third) Red else Dark
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(tool.first, fontSize = 11.sp, color = Dark)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            ToolPanel(
                tool = selectedTool,
                speed = speed,
                onSpeedChange = {
                    speed = it
                    player.setPlaybackSpeed(it)
                },
                volume = volume,
                onVolumeChange = {
                    volume = it
                    player.volume = it
                },
                text = overlayText,
                onTextChange = { overlayText = it }
            )
        }
    }
}

@Composable
fun ToolPanel(
    tool: String,
    speed: Float,
    onSpeedChange: (Float) -> Unit,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    text: String,
    onTextChange: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(SoftGray, RoundedCornerShape(15.dp))
            .padding(14.dp)
    ) {
        when (tool) {
            "سرعة" -> {
                Text("سرعة التشغيل", color = Dark, fontWeight = FontWeight.Bold)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf(.5f, 1f, 1.5f, 2f).forEach { value ->
                        TextButton(onClick = { onSpeedChange(value) }) {
                            Text(
                                "${value}x",
                                color = if (speed == value) Red else Dark
                            )
                        }
                    }
                }
            }

            "صوت" -> {
                Text("مستوى الصوت", color = Dark, fontWeight = FontWeight.Bold)
                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = Red, activeTrackColor = Red)
                )
            }

            "نص" -> {
                Text("النص على المعاينة", color = Dark, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = text,
                    onValueChange = onTextChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("اكتب النص هنا") },
                    singleLine = true
                )
            }

            "قص" -> {
                Text("أداة القص", color = Dark, fontWeight = FontWeight.Bold)
                Text(
                    "يمكنك تحريك مؤشر المعاينة لاختيار موضع الفيديو. سيُضاف القص الفعلي وحفظ المقطع في مرحلة محرك التصدير.",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            else -> {
                Text(tool, color = Dark, fontWeight = FontWeight.Bold)
                Text(
                    "سيتم بناء هذه الأداة وربطها بمحرك التحرير في المرحلة القادمة.",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

fun formatTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
