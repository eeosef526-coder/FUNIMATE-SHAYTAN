package com.funlmate.shaytan

import kotlinx.coroutines.delay
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Transformer
import androidx.media3.common.util.UnstableApi
import kotlin.concurrent.thread
import java.io.File
import android.provider.MediaStore
import android.os.Looper
import android.os.Handler
import android.os.Environment
import android.os.Build
import android.content.ContentValues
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Effect
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.RgbAdjustment
import androidx.media3.transformer.Effects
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
    val tools = listOf(
        Triple("المؤثرات", Icons.Default.AutoAwesome, "تأثيرات ولمسات"),
        Triple("الموسيقى", Icons.Default.MusicNote, "أضف صوتك"),
        Triple("النصوص", Icons.Default.TextFields, "عناوين وكتابة"),
        Triple("السرعة", Icons.Default.Speed, "تحكم بالحركة")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Funlmate", fontSize = 30.sp,
                    fontWeight = FontWeight.Black, color = Dark)
                Text("شيطان • استوديو الإبداع", fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, color = Red)
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, null, tint = Red,
                    modifier = Modifier.size(27.dp))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFFF625D),
                            Color(0xFFD71920),
                            Color(0xFF941018)
                        )
                    )
                )
                .clickable { onSelectVideo() }
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("SHAYTAN EDITION", color = Color.White,
                    fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    "خلّي فيديوهاتك\nتحكي قصتك",
                    color = Color.White,
                    fontSize = 28.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.Black
                )
                Text("ابدأ مشروع جديد وأطلق إبداعك",
                    color = Color(0xFFFFE8E7), fontSize = 13.sp)

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, null, tint = Red)
                    Spacer(Modifier.width(7.dp))
                    Text("اختار فيديو", color = Red,
                        fontWeight = FontWeight.Bold)
                }
            }
            Icon(
                Icons.Default.Movie,
                null,
                tint = Color(0x44FFFFFF),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(105.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 27.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("أدوات الإبداع", color = Dark,
                fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("SHAYTAN TOOLS", color = Red,
                fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            tools.chunked(2).forEach { group ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    group.forEach { item ->
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(Color(0xFFFFEEEE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(item.second, null, tint = Red,
                                        modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(9.dp))
                                Column {
                                    Text(item.first, color = Dark,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold)
                                    Text(item.third, color = Color.Gray,
                                        fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable { onSelectVideo() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.VideoLibrary, null, tint = Red,
                    modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(13.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("مشاريعك تبدأ من هون", color = Dark,
                        fontWeight = FontWeight.Bold)
                    Text("افتح فيديو وبلّش التعديل",
                        color = Color.Gray, fontSize = 11.sp)
                }
                Icon(Icons.Default.ArrowForward, null, tint = Red)
            }
        }

        Text(
            "FUNLMATE SHAYTAN",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 22.dp),
            textAlign = TextAlign.Center,
            color = Color.LightGray,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )
    }
}

private data class FilterFamily(
    val title: String,
    val hue: Float,
    val saturation: Float,
    val lightness: Float,
    val red: Float,
    val green: Float,
    val blue: Float,
    val contrast: Float
)

private data class FilterPreset(
    val id: Int,
    val name: String,
    val hue: Float,
    val saturation: Float,
    val lightness: Float,
    val red: Float,
    val green: Float,
    val blue: Float,
    val contrast: Float
)

private val filterFamilies = listOf(
    FilterFamily("سينمائي", -8f, 8f, -3f, 1.04f, 1f, .96f, .15f),
    FilterFamily("دافئ", 8f, 12f, 3f, 1.08f, 1.02f, .92f, .08f),
    FilterFamily("بارد", -12f, 8f, 1f, .94f, 1f, 1.10f, .10f),
    FilterFamily("قديم", 15f, -12f, 4f, 1.05f, .98f, .90f, -.05f),
    FilterFamily("حيوي", 0f, 25f, 0f, 1.05f, 1.03f, 1.02f, .18f),
    FilterFamily("ناعم", 20f, -25f, 10f, 1.03f, 1.03f, 1.05f, -.12f),
    FilterFamily("غروب", 18f, 20f, -2f, 1.10f, .98f, .88f, .12f),
    FilterFamily("فيروزي", -20f, 15f, -2f, .90f, 1.05f, 1.10f, .15f),
    FilterFamily("غامق", -5f, -8f, -10f, 1f, .98f, 1.04f, .25f),
    FilterFamily("هادئ", 5f, -18f, 8f, 1.02f, 1.02f, 1.02f, -.15f)
)

private val videoFilterPresets = filterFamilies.flatMapIndexed { familyIndex, family ->
    (1..10).map { level ->
        val amount = level / 10f
        FilterPreset(
            id = familyIndex * 10 + level - 1,
            name = "${family.title} $level",
            hue = family.hue * amount,
            saturation = family.saturation * amount,
            lightness = family.lightness * amount,
            red = 1f + (family.red - 1f) * amount,
            green = 1f + (family.green - 1f) * amount,
            blue = 1f + (family.blue - 1f) * amount,
            contrast = family.contrast * amount
        )
    }
}

@OptIn(UnstableApi::class)
private fun createFilterEffects(filterId: Int): List<Effect> {
    val preset = videoFilterPresets.getOrNull(filterId) ?: return emptyList()

    return listOf(
        HslAdjustment.Builder()
            .adjustHue(preset.hue)
            .adjustSaturation(preset.saturation)
            .adjustLightness(preset.lightness)
            .build(),

        RgbAdjustment.Builder()
            .setRedScale(preset.red)
            .setGreenScale(preset.green)
            .setBlueScale(preset.blue)
            .build(),

        Contrast(preset.contrast)
    )
}

@Composable
@OptIn(UnstableApi::class)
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
    var trimRange by remember(videoUri) { mutableStateOf(0f..0f) }
    var isExporting by remember { mutableStateOf(false) }
    var exportMessage by remember { mutableStateOf("") }
    var selectedFilterId by remember(videoUri) { mutableIntStateOf(-1) }

    LaunchedEffect(duration) {
        if (duration > 0L && trimRange.endInclusive <= 0f) {
            trimRange = 0f..duration.toFloat()
        }
    }

    val exoPlayer = remember(videoUri) {
        ExoPlayer.Builder(context).build().apply {
            setVideoEffects(emptyList())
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
            "الفلاتر الجاهزة (100)",
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Text(
            if (selectedFilterId < 0) "الألوان الأصلية"
            else videoFilterPresets[selectedFilterId].name,
            color = Red,
            fontWeight = FontWeight.Bold
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                Card(
                    modifier = Modifier.clickable {
                        selectedFilterId = -1
                        exoPlayer.setVideoEffects(emptyList())
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedFilterId == -1) Red else Color.White
                    )
                ) {
                    Text(
                        "الأصلي",
                        modifier = Modifier.padding(14.dp),
                        color = if (selectedFilterId == -1) Color.White else Dark
                    )
                }
            }

            items(videoFilterPresets) { preset ->
                Card(
                    modifier = Modifier.clickable {
                        selectedFilterId = preset.id
                        exoPlayer.setVideoEffects(
                            createFilterEffects(preset.id)
                        )
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedFilterId == preset.id)
                            Red else Color.White
                    )
                ) {
                    Text(
                        preset.name,
                        modifier = Modifier.padding(14.dp),
                        color = if (selectedFilterId == preset.id)
                            Color.White else Dark
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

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

        Text(
            "قص الفيديو",
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        if (duration > 0L) {
            RangeSlider(
                value = trimRange,
                onValueChange = { trimRange = it },
                valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
                colors = SliderDefaults.colors(
                    thumbColor = Red,
                    activeTrackColor = Red
                )
            )

            Text(
                "البداية: ${formatTime(trimRange.start.toLong())}   " +
                    "النهاية: ${formatTime(trimRange.endInclusive.toLong())}",
                color = Dark
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val end = trimRange.endInclusive
                        val start = position.toFloat().coerceAtMost(end - 1f)
                        trimRange = start.coerceAtLeast(0f)..end
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Red)
                ) {
                    Text("تحديد البداية")
                }

                Button(
                    onClick = {
                        val start = trimRange.start
                        val end = position.toFloat()
                            .coerceAtLeast(start + 1f)
                            .coerceAtMost(duration.toFloat())
                        trimRange = start..end
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Red)
                ) {
                    Text("تحديد النهاية")
                }
            }
        }

        Button(
            onClick = {
                if (
                    !isExporting &&
                    trimRange.endInclusive > trimRange.start &&
                    trimRange.endInclusive <= duration.toFloat()
                ) {
                    exoPlayer.pause()
                    isExporting = true
                    exportMessage = "جارٍ تجهيز الفيديو..."
                    exportTrimmedVideo(
                        context,
                        videoUri,
                        trimRange.start.toLong(),
                        trimRange.endInclusive.toLong(),
                        selectedFilterId
                    ) { message ->
                        isExporting = false
                        exportMessage = message
                    }
                } else {
                    exportMessage = "حدد بداية ونهاية صحيحتين."
                }
            },
            enabled = !isExporting && duration > 0L,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Red),
            shape = RoundedCornerShape(15.dp)
        ) {
            if (isExporting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(if (isExporting) "جارٍ التصدير..." else "تصدير الفيديو MP4")
        }

        if (exportMessage.isNotBlank()) {
            Text(
                exportMessage,
                color = Dark,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }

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


@OptIn(UnstableApi::class)
fun exportTrimmedVideo(
    context: android.content.Context,
    videoUri: Uri,
    startMs: Long,
    endMs: Long,
    filterId: Int,
    onStatus: (String) -> Unit
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        onStatus("التصدير إلى المعرض يحتاج Android 10 أو أحدث.")
        return
    }

    if (endMs <= startMs) {
        onStatus("مدة القص غير صحيحة.")
        return
    }

    val outputFile = File(
        context.cacheDir,
        "funlmate_${System.currentTimeMillis()}.mp4"
    )
    val mainHandler = Handler(Looper.getMainLooper())

    try {
        val clippedItem = MediaItem.Builder()
            .setUri(videoUri)
            .setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(startMs)
                    .setEndPositionMs(endMs)
                    .build()
            )
            .build()

        val editedItem = EditedMediaItem.Builder(clippedItem)
            .setEffects(Effects(emptyList(), createFilterEffects(filterId)))
            .build()

        val transformer = Transformer.Builder(context)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(
                    composition: Composition,
                    exportResult: ExportResult
                ) {
                    thread {
                        var savedUri: Uri? = null
                        try {
                            val values = ContentValues().apply {
                                put(
                                    MediaStore.MediaColumns.DISPLAY_NAME,
                                    "Funlmate_${System.currentTimeMillis()}.mp4"
                                )
                                put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
                                put(
                                    MediaStore.MediaColumns.RELATIVE_PATH,
                                    Environment.DIRECTORY_MOVIES + "/FunlmateShaytan"
                                )
                                put(MediaStore.MediaColumns.IS_PENDING, 1)
                            }

                            savedUri = context.contentResolver.insert(
                                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                                values
                            ) ?: error("تعذر إنشاء ملف في المعرض")

                            val output = context.contentResolver
                                .openOutputStream(savedUri!!)
                                ?: error("تعذر فتح ملف الحفظ")

                            output.use { stream ->
                                outputFile.inputStream().use { input ->
                                    input.copyTo(stream)
                                }
                            }

                            val finishedValues = ContentValues().apply {
                                put(MediaStore.MediaColumns.IS_PENDING, 0)
                            }
                            context.contentResolver.update(
                                savedUri!!,
                                finishedValues,
                                null,
                                null
                            )

                            mainHandler.post {
                                onStatus("تم حفظ الفيديو في Movies/FunlmateShaytan")
                            }
                        } catch (error: Exception) {
                            savedUri?.let {
                                context.contentResolver.delete(it, null, null)
                            }
                            mainHandler.post {
                                onStatus("فشل حفظ الفيديو: ${error.message}")
                            }
                        } finally {
                            outputFile.delete()
                        }
                    }
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    outputFile.delete()
                    mainHandler.post {
                        onStatus("فشل التصدير: ${exportException.message}")
                    }
                }
            })
            .build()

        transformer.start(editedItem, outputFile.absolutePath)
    } catch (error: Exception) {
        outputFile.delete()
        onStatus("تعذر بدء التصدير: ${error.message}")
    }
}

fun formatTime(milliseconds: Long): String {
    val totalSeconds = milliseconds / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return "%02d:%02d".format(minutes, seconds)
}
