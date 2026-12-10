package com.rosarium.player.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RosariumInk = Color(0xFF0B0D12)
private val RosariumPaper = Color(0xFFF1EEE8)
private val RosariumMuted = Color(0xFF9295A0)
private val RosariumSubtle = Color(0xFF555A66)

/**
 * ROSARIUM — visual-only now-playing concept.
 *
 * This screen intentionally has no Media3, MediaSession, or click handlers.
 * The host app can pass the real album-art Painter and the artwork's sampled
 * accent colour when the visual direction is approved.
 */
@Composable
fun RosariumNowPlayingScreen(
    modifier: Modifier = Modifier,
    songTitle: String = "After the lights",
    artistName: String = "The Midnight",
    albumName: String = "Endless Summer",
    artwork: Painter? = null,
    accentColor: Color = Color(0xFF8D83C7),
    currentTime: String = "2:18",
    duration: String = "4:32",
    progress: Float = 0.51f,
    isPlaying: Boolean = true,
) {
    Surface(modifier = modifier.fillMaxSize(), color = RosariumInk) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF171923),
                            RosariumInk.copy(alpha = 0.98f),
                            RosariumInk,
                        )
                    )
                )
        ) {
            val coverSize = minOf(maxWidth - 48.dp, maxHeight * 0.39f)
            val safeProgress = progress.coerceIn(0f, 1f)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.CenterStart) {
                        RosariumGlyph("back", RosariumMuted, Modifier.size(21.dp))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "R O S A R I U M",
                            color = RosariumPaper.copy(alpha = 0.94f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.7.sp,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "NOW PLAYING",
                            color = RosariumMuted,
                            fontSize = 8.sp,
                            letterSpacing = 1.8.sp,
                        )
                    }
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.CenterEnd) {
                        RosariumGlyph("share", RosariumMuted, Modifier.size(20.dp))
                    }
                }

                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .size(coverSize)
                        .shadow(22.dp, RoundedCornerShape(26.dp))
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.76f),
                                    Color(0xFF292B3C),
                                    Color(0xFF171923),
                                )
                            )
                        ),
                ) {
                    if (artwork != null) {
                        Image(
                            painter = artwork,
                            contentDescription = "Album artwork for $songTitle",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        ArtworkFallback(accentColor = accentColor)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(coverSize * 0.22f)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.24f))
                                )
                            )
                    )
                }

                Spacer(Modifier.height(25.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = songTitle,
                            color = RosariumPaper,
                            fontSize = 24.sp,
                            lineHeight = 29.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = "$artistName  ·  $albumName",
                            color = RosariumMuted,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.CenterEnd) {
                        RosariumGlyph("heart", RosariumMuted, Modifier.size(22.dp))
                    }
                }

                Spacer(Modifier.height(22.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.13f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(safeProgress)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(accentColor, RosariumPaper.copy(alpha = 0.92f))
                                    )
                                ),
                        )
                    }
                    Spacer(Modifier.height(9.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(currentTime, color = RosariumMuted, fontSize = 10.sp)
                        Text(duration, color = RosariumMuted, fontSize = 10.sp)
                    }
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ControlGlyph("shuffle", RosariumMuted, 48.dp)
                    ControlGlyph("previous", RosariumPaper, 48.dp)
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .shadow(10.dp, CircleShape)
                            .clip(CircleShape)
                            .background(RosariumPaper),
                        contentAlignment = Alignment.Center,
                    ) {
                        RosariumGlyph(
                            if (isPlaying) "pause" else "play",
                            RosariumInk,
                            Modifier.size(23.dp),
                        )
                    }
                    ControlGlyph("next", RosariumPaper, 48.dp)
                    ControlGlyph("repeat", RosariumMuted, 48.dp)
                }

                Spacer(Modifier.height(19.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SecondaryAction("lyrics", "LYRICS")
                    SecondaryAction("queue", "QUEUE")
                    SecondaryAction("device", "OUTPUT")
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(RosariumSubtle.copy(alpha = 0.48f))
                    )
                    Text(
                        text = "A QUIETER WAY TO LISTEN",
                        modifier = Modifier.padding(horizontal = 13.dp),
                        color = RosariumMuted.copy(alpha = 0.78f),
                        fontSize = 8.sp,
                        letterSpacing = 1.6.sp,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(RosariumSubtle.copy(alpha = 0.48f))
                    )
                }
            }
        }
    }
}

@Composable
private fun ArtworkFallback(accentColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.92f),
                        Color(0xFF41445A),
                        Color(0xFF161923),
                    ),
                    start = Offset.Zero,
                    end = Offset(900f, 1100f),
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.53f, h * 0.43f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFE8D9CC).copy(alpha = 0.76f),
                        accentColor.copy(alpha = 0.42f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = w * 0.57f,
                ),
                radius = w * 0.57f,
                center = center,
            )
            drawCircle(
                color = Color(0xFF10131D).copy(alpha = 0.57f),
                radius = w * 0.31f,
                center = Offset(w * 0.56f, h * 0.46f),
            )
            drawArc(
                color = Color.White.copy(alpha = 0.40f),
                startAngle = 202f,
                sweepAngle = 255f,
                useCenter = false,
                topLeft = Offset(w * 0.15f, h * 0.10f),
                size = Size(w * 0.76f, w * 0.76f),
                style = Stroke(width = w * 0.0035f),
            )
            drawLine(
                color = Color.White.copy(alpha = 0.24f),
                start = Offset(w * 0.10f, h * 0.78f),
                end = Offset(w * 0.90f, h * 0.78f),
                strokeWidth = w * 0.003f,
            )
            val wave = Path().apply {
                moveTo(w * 0.08f, h * 0.84f)
                cubicTo(w * 0.31f, h * 0.69f, w * 0.61f, h * 0.98f, w * 0.93f, h * 0.76f)
            }
            drawPath(
                path = wave,
                color = Color.White.copy(alpha = 0.30f),
                style = Stroke(width = w * 0.006f, cap = StrokeCap.Round),
            )
        }
        Text(
            text = "R O S A R I U M",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(20.dp),
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 9.sp,
            letterSpacing = 1.8.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun ControlGlyph(name: String, color: Color, size: Dp) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        RosariumGlyph(name = name, color = color, modifier = Modifier.size(21.dp))
    }
}

@Composable
private fun SecondaryAction(name: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
            RosariumGlyph(name = name, color = RosariumMuted, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = RosariumMuted.copy(alpha = 0.88f),
            fontSize = 8.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun RosariumGlyph(name: String, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = size.minDimension * 0.085f
        val roundStroke = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (name) {
            "play" -> {
                val p = Path().apply {
                    moveTo(w * 0.30f, h * 0.18f)
                    lineTo(w * 0.79f, h * 0.50f)
                    lineTo(w * 0.30f, h * 0.82f)
                    close()
                }
                drawPath(p, color)
            }
            "pause" -> {
                drawRoundRect(color, Offset(w * 0.24f, h * 0.18f), Size(w * 0.18f, h * 0.64f), CornerRadius(s, s))
                drawRoundRect(color, Offset(w * 0.58f, h * 0.18f), Size(w * 0.18f, h * 0.64f), CornerRadius(s, s))
            }
            "previous", "next" -> {
                val isPrevious = name == "previous"
                val left = if (isPrevious) w * 0.18f else w * 0.82f
                drawLine(color, Offset(left, h * 0.20f), Offset(left, h * 0.80f), s, StrokeCap.Round)
                val p = Path().apply {
                    if (isPrevious) {
                        moveTo(w * 0.76f, h * 0.18f)
                        lineTo(w * 0.39f, h * 0.50f)
                        lineTo(w * 0.76f, h * 0.82f)
                    } else {
                        moveTo(w * 0.24f, h * 0.18f)
                        lineTo(w * 0.61f, h * 0.50f)
                        lineTo(w * 0.24f, h * 0.82f)
                    }
                }
                drawPath(p, color, style = roundStroke)
            }
            "back" -> {
                val p = Path().apply {
                    moveTo(w * 0.68f, h * 0.18f)
                    lineTo(w * 0.34f, h * 0.50f)
                    lineTo(w * 0.68f, h * 0.82f)
                }
                drawPath(p, color, style = roundStroke)
            }
            "shuffle" -> {
                val p = Path().apply {
                    moveTo(w * 0.15f, h * 0.27f)
                    cubicTo(w * 0.42f, h * 0.27f, w * 0.54f, h * 0.73f, w * 0.80f, h * 0.73f)
                    moveTo(w * 0.15f, h * 0.73f)
                    cubicTo(w * 0.42f, h * 0.73f, w * 0.54f, h * 0.27f, w * 0.80f, h * 0.27f)
                }
                drawPath(p, color, style = roundStroke)
                drawLine(color, Offset(w * 0.67f, h * 0.14f), Offset(w * 0.84f, h * 0.27f), s, StrokeCap.Round)
                drawLine(color, Offset(w * 0.67f, h * 0.40f), Offset(w * 0.84f, h * 0.27f), s, StrokeCap.Round)
                drawLine(color, Offset(w * 0.67f, h * 0.60f), Offset(w * 0.84f, h * 0.73f), s, StrokeCap.Round)
                drawLine(color, Offset(w * 0.67f, h * 0.86f), Offset(w * 0.84f, h * 0.73f), s, StrokeCap.Round)
            }
            "repeat" -> {
                drawArc(color, 190f, 160f, false, Offset(w * 0.16f, h * 0.21f), Size(w * 0.68f, h * 0.58f), style = roundStroke)
                drawLine(color, Offset(w * 0.18f, h * 0.28f), Offset(w * 0.18f, h * 0.08f), s, StrokeCap.Round)
                drawLine(color, Offset(w * 0.18f, h * 0.08f), Offset(w * 0.36f, h * 0.08f), s, StrokeCap.Round)
                drawLine(color, Offset(w * 0.82f, h * 0.72f), Offset(w * 0.82f, h * 0.92f), s, StrokeCap.Round)
                drawLine(color, Offset(w * 0.82f, h * 0.92f), Offset(w * 0.64f, h * 0.92f), s, StrokeCap.Round)
            }
            "heart" -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.82f)
                    cubicTo(w * 0.34f, h * 0.68f, w * 0.13f, h * 0.51f, w * 0.13f, h * 0.33f)
                    cubicTo(w * 0.13f, h * 0.10f, w * 0.42f, h * 0.08f, w * 0.50f, h * 0.30f)
                    cubicTo(w * 0.60f, h * 0.08f, w * 0.87f, h * 0.10f, w * 0.87f, h * 0.33f)
                    cubicTo(w * 0.87f, h * 0.51f, w * 0.66f, h * 0.68f, w * 0.50f, h * 0.82f)
                }
                drawPath(p, color, style = roundStroke)
            }
            "share" -> {
                drawLine(color, Offset(w * 0.29f, h * 0.50f), Offset(w * 0.70f, h * 0.27f), s, StrokeCap.Round)
                drawLine(color, Offset(w * 0.29f, h * 0.50f), Offset(w * 0.70f, h * 0.73f), s, StrokeCap.Round)
                drawCircle(color, w * 0.14f, Offset(w * 0.22f, h * 0.50f))
                drawCircle(color, w * 0.14f, Offset(w * 0.76f, h * 0.22f))
                drawCircle(color, w * 0.14f, Offset(w * 0.76f, h * 0.78f))
            }
            "lyrics" -> {
                drawRoundRect(color.copy(alpha = 0.85f), Offset(w * 0.12f, h * 0.20f), Size(w * 0.76f, h * 0.62f), CornerRadius(s * 1.8f, s * 1.8f), style = roundStroke)
                drawLine(color, Offset(w * 0.29f, h * 0.40f), Offset(w * 0.71f, h * 0.40f), s, StrokeCap.Round)
                drawLine(color, Offset(w * 0.29f, h * 0.60f), Offset(w * 0.62f, h * 0.60f), s, StrokeCap.Round)
            }
            "queue" -> {
                for (index in 0..2) {
                    val y = h * (0.25f + index * 0.25f)
                    drawCircle(color, s * 0.55f, Offset(w * 0.19f, y))
                    drawLine(color, Offset(w * 0.36f, y), Offset(w * 0.82f, y), s, StrokeCap.Round)
                }
            }
            "device" -> {
                drawRoundRect(color, Offset(w * 0.17f, h * 0.12f), Size(w * 0.66f, h * 0.62f), CornerRadius(s * 1.5f, s * 1.5f), style = roundStroke)
                drawLine(color, Offset(w * 0.40f, h * 0.87f), Offset(w * 0.60f, h * 0.87f), s, StrokeCap.Round)
                drawLine(color, Offset(w * 0.50f, h * 0.74f), Offset(w * 0.50f, h * 0.86f), s, StrokeCap.Round)
            }
        }
    }
}
