package com.rosarium.preview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rosarium.player.ui.RosariumNowPlayingScreen

private val Ink = Color(0xFF0B0D12)
private val Ivory = Color(0xFFF1EEE8)
private val Muted = Color(0xFF9A9BA5)
private val Violet = Color(0xFF9386CC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(11, 13, 18)
        window.navigationBarColor = android.graphics.Color.rgb(11, 13, 18)
        setContent {
            MaterialTheme {
                RosariumPreviewApp()
            }
        }
    }
}

@Composable
private fun RosariumPreviewApp() {
    var showStory by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                if (showStory) {
                    StoryPreviewScreen()
                } else {
                    RosariumNowPlayingScreen(
                        modifier = Modifier.fillMaxSize(),
                        songTitle = "After the lights",
                        artistName = "The Midnight",
                        albumName = "Endless Summer",
                        accentColor = Violet,
                        currentTime = "2:18",
                        duration = "4:32",
                        progress = 0.51f,
                        isPlaying = true,
                    )
                }
            }
            PreviewNavigation(
                showStory = showStory,
                onSelectPlayer = { showStory = false },
                onSelectStory = { showStory = true },
            )
        }
    }
}

@Composable
private fun PreviewNavigation(
    showStory: Boolean,
    onSelectPlayer: () -> Unit,
    onSelectStory: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF101219))
            .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PreviewTab(
            title = "REPRODUCTOR",
            selected = !showStory,
            modifier = Modifier.weight(1f),
            onClick = onSelectPlayer,
        )
        PreviewTab(
            title = "ESTADO",
            selected = showStory,
            modifier = Modifier.weight(1f),
            onClick = onSelectStory,
        )
    }
}

@Composable
private fun PreviewTab(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xFF282638) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            color = if (selected) Ivory else Muted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
        )
    }
}

@Composable
private fun StoryPreviewScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF171522), Ink, Color(0xFF08090D))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "SHARE YOUR SOUND",
            color = Muted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.2.sp,
        )
        Spacer(Modifier.height(12.dp))

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            val cardWidth = minOf(maxWidth - 30.dp, (maxHeight - 28.dp) * 0.5625f)
            Box(
                modifier = Modifier
                    .width(cardWidth)
                    .aspectRatio(9f / 16f)
                    .clip(RoundedCornerShape(25.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF3B3557),
                                Color(0xFF1C1C2A),
                                Color(0xFF090B11),
                            )
                        )
                    )
            ) {
                StoryArtwork()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "R O S A R I U M",
                        color = Ivory.copy(alpha = 0.88f),
                        fontSize = 10.sp,
                        letterSpacing = 2.4.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.80f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF9D91D0), Color(0xFF38364E), Color(0xFF121723))
                                )
                            )
                    ) {
                        StoryArtwork(isCover = true)
                    }
                    Spacer(Modifier.height(25.dp))
                    Text(
                        text = "A SONG FOR\nTHE IN-BETWEEN",
                        color = Ivory.copy(alpha = 0.77f),
                        fontSize = 8.sp,
                        letterSpacing = 2.3.sp,
                        lineHeight = 15.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(11.dp))
                    Text(
                        text = "After the lights",
                        color = Ivory,
                        fontSize = 23.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "The Midnight",
                        color = Muted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.weight(1f))
                    Canvas(modifier = Modifier.fillMaxWidth().height(28.dp)) {
                        val mid = size.height / 2f
                        val path = Path().apply {
                            moveTo(0f, mid)
                            for (i in 0..30) {
                                val x = size.width * i / 30f
                                val y = mid + kotlin.math.sin(i * 0.72f).toFloat() * (if (i % 3 == 0) 8f else 4f)
                                lineTo(x, y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = Violet.copy(alpha = 0.72f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = 1.5f,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                            ),
                        )
                    }
                    Spacer(Modifier.height(17.dp))
                    Text(
                        text = "YOUR MOMENT. YOUR MUSIC.",
                        color = Ivory.copy(alpha = 0.72f),
                        fontSize = 8.sp,
                        letterSpacing = 1.7.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "VISTA PREVIA PARA ESTADO DE WHATSAPP",
            color = Ivory.copy(alpha = 0.88f),
            fontSize = 9.sp,
            letterSpacing = 1.3.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Diseño conceptual · sin compartir ni reproducir audio",
            color = Muted,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StoryArtwork(isCover: Boolean = false) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * if (isCover) 0.54f else 0.72f
        val cy = h * if (isCover) 0.47f else 0.35f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE4D6D4).copy(alpha = 0.76f),
                    Violet.copy(alpha = 0.56f),
                    Color.Transparent,
                ),
                center = androidx.compose.ui.geometry.Offset(cx, cy),
                radius = w * 0.58f,
            ),
            radius = w * 0.58f,
            center = androidx.compose.ui.geometry.Offset(cx, cy),
        )
        drawCircle(
            color = Color(0xFF0B0D12).copy(alpha = 0.62f),
            radius = w * 0.28f,
            center = androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.43f),
        )
        val arcRect = androidx.compose.ui.geometry.Offset(w * 0.13f, h * 0.15f)
        drawArc(
            color = Ivory.copy(alpha = 0.35f),
            startAngle = 195f,
            sweepAngle = 255f,
            useCenter = false,
            topLeft = arcRect,
            size = androidx.compose.ui.geometry.Size(w * 0.76f, w * 0.76f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.004f),
        )
    }
}
