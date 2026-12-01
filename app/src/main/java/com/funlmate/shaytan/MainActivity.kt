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

import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import java.io.File
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.Composition
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ExportException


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


@OptIn(UnstableApi::class)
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
        onDispose { player.release() }
    }

    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var trimStart by remember { mutableLongStateOf(0L) }
    var trimEnd by remember { mutableLongStateOf(0L) }
    var trimInitialized by remember { mutableStateOf(false) }

    var selectedTool by remember { mutableStateOf("قص") }
    var speed by remember { mutableFloatStateOf(1f) }
    var volume by remember { mutableFloatStateOf(1f) }
    var overlayText by remember { mutableStateOf("") }

    var exporting by remember { mutableStateOf(false) }
    var exportStatus by remember { mutableStateOf("") }

    LaunchedEffect(player) {
        while (true) {
            position = player.currentPosition.coerceAtLeast(0L)
            val actualDuration = player.duration

            if (actualDuration > 0) {
                duration = actualDuration
                if (!trimInitialized) {
                    trimEnd = actualDuration
                    trimInitialized = true
                }
            }

            playing = player.isPlaying
            delay(300)
        }
    }

    fun exportVideo() {
        if (exporting) return

        if (duration <= 0 || trimEnd <= trimStart) {
            exportStatus = "مدة الفيديو غير صالحة"
            return
        }

        player.pause()
        playing = false
        exporting = true
        exportStatus = "جارٍ تجهيز الفيديو..."

        val outputDirectory =
            context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                ?: context.cacheDir

        outputDirectory.mkdirs()

        val outputFile = File(
            outputDirectory,
            "Funlmate_${System.currentTimeMillis()}.mp4"
        )

        val clippedItem = MediaItem.Builder()
            .setUri(videoUri)
            .setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(trimStart)
                    .setEndPositionMs(trimEnd)
                    .build()
            )
            .build()

        try {
            val transformer = Transformer.Builder(context)
                .addListener(object : Transformer.Listener {

                    override fun onCompleted(
                        composition: Composition,
                        exportResult: ExportResult
                    ) {
                        exporting = false

                        try {
                            if (android.os.Build.VERSION.SDK_INT >= 29) {
                                val values = ContentValues().apply {
                                    put(
                                        MediaStore.Video.Media.DISPLAY_NAME,
                                        outputFile.name
                                    )
                                    put(
                                        MediaStore.Video.Media.MIME_TYPE,
                                        "video/mp4"
                                    )
                                    put(
                                        MediaStore.Video.Media.RELATIVE_PATH,
                                        Environment.DIRECTORY_MOVIES +
                                            "/FunlmateShaytan"
                                    )
                                    put(
                                        MediaStore.Video.Media.IS_PENDING,
                                        1
                                    )
                                }

                                val resolver = context.contentResolver
                                val savedUri = resolver.insert(
                                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                                    values
                                )

                                if (savedUri != null) {
                                    try {
                                        outputFile.inputStream().use { input ->
                                            resolver.openOutputStream(savedUri)
                                                ?.use { output ->
                                                    input.copyTo(output)
                                                } ?: error("تعذر فتح ملف الحفظ")
                                        }

                                        val finished = ContentValues().apply {
                                            put(
                                                MediaStore.Video.Media.IS_PENDING,
                                                0
                                            )
                                        }

                                        resolver.update(
                                            savedUri,
                                            finished,
                                            null,
                                            null
                                        )

                                        exportStatus =
                                            "تم حفظ الفيديو في Movies/FunlmateShaytan"

                                        Toast.makeText(
                                            context,
                                            "تم تصدير الفيديو بنجاح",
                                            Toast.LENGTH_LONG
                                        ).show()

                                    } catch (e: Exception) {
                                        resolver.delete(savedUri, null, null)
                                        exportStatus =
                                            "اكتمل التصدير، لكن تعذر نسخه إلى المعرض: ${e.message}"
                                    }
                                } else {
                                    exportStatus =
                                        "اكتمل التصدير، لكن تعذر إنشاء ملف في المعرض"
                                }
                            } else {
                                exportStatus =
                                    "اكتمل التصدير: ${outputFile.absolutePath}"
                            }

                        } catch (e: Exception) {
                            exportStatus = "خطأ أثناء حفظ الفيديو: ${e.message}"
                        }
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        exporting = false
                        exportStatus =
                            "فشل التصدير: ${exportException.message}"
                    }
                })
                .build()

            transformer.start(clippedItem, outputFile.absolutePath)

        } catch (e: Exception) {
            exporting = false
            exportStatus = "تعذر بدء التصدير: ${e.message}"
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

            TextButton(
                onClick = { exportVideo() },
                enabled = !exporting
            ) {
                Text("تصدير", color = Red, fontWeight = FontWeight.Bold)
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
                        player = this@EditorScreen.let { player }
                        useController = false
                        setShowBuffering(
                            PlayerView.SHOW_BUFFERING_WHEN_PLAYING
                        )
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
        }

        Column(
            Modifier
                .fillMaxWidth()
                .background(White)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatTime(position), color = Red)
                Text("معاينة الفيديو", color = Dark, fontWeight = FontWeight.Bold)
                Text(formatTime(duration), color = Color.Gray)
            }

            Slider(
                value = position.toFloat().coerceIn(
                    0f,
                    duration.coerceAtLeast(1L).toFloat()
                ),
                onValueChange = {
                    position = it.toLong()
                    player.seekTo(position)
                },
                valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = Red,
                    activeTrackColor = Red
                )
            )

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    player.seekTo((position - 5000).coerceAtLeast(0))
                }) {
                    Icon(Icons.Default.FastRewind, null)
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
                        if (playing) Icons.Default.Pause
                        else Icons.Default.PlayArrow,
                        null,
                        tint = White
                    )
                }

                IconButton(onClick = {
                    player.seekTo(
                        (position + 5000).coerceAtMost(duration)
                    )
                }) {
                    Icon(Icons.Default.FastForward, null)
                }
            }

            Spacer(Modifier.height(15.dp))

            Text(
                "تحديد المقطع المراد قصه",
                color = Dark,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            if (duration > 1000) {
                Text(
                    "بداية القص: ${formatTime(trimStart)}",
                    color = Red,
                    fontSize = 13.sp
                )

                Slider(
                    value = trimStart.toFloat(),
                    onValueChange = {
                        trimStart = it.toLong().coerceIn(
                            0L,
                            (trimEnd - 1000).coerceAtLeast(0L)
                        )
                        player.seekTo(trimStart)
                    },
                    valueRange = 0f..(trimEnd - 1000)
                        .coerceAtLeast(0L).toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Red,
                        activeTrackColor = Red
                    )
                )

                Text(
                    "نهاية القص: ${formatTime(trimEnd)}",
                    color = Red,
                    fontSize = 13.sp
                )

                Slider(
                    value = trimEnd.toFloat(),
                    onValueChange = {
                        trimEnd = it.toLong().coerceIn(
                            trimStart + 1000,
                            duration
                        )
                        player.seekTo(trimEnd)
                    },
                    valueRange = (trimStart + 1000).toFloat()..duration.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Red,
                        activeTrackColor = Red
                    )
                )

                Text(
                    "مدة المقطع الناتج: ${formatTime(trimEnd - trimStart)}",
                    color = Dark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            } else {
                Text(
                    "بانتظار تحميل مدة الفيديو...",
                    color = Color.Gray
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = { exportVideo() },
                enabled = !exporting && duration > 1000,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Red
                )
            ) {
                Icon(Icons.Default.FileDownload, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (exporting) "جارٍ التصدير..."
                    else "قص وتصدير الفيديو MP4",
                    fontWeight = FontWeight.Bold
                )
            }

            if (exporting) {
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = Red
                )
            }

            if (exportStatus.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    exportStatus,
                    color = if (exportStatus.startsWith("تم"))
                        Color(0xFF168348) else Dark,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                "أدوات التحرير",
                color = Dark,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(Modifier.height(10.dp))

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

            Spacer(Modifier.height(12.dp))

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
