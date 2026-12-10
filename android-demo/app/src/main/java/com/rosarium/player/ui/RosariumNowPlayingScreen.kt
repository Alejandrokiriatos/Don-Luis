package com.rosarium.player.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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

private val Ink = Color(0xFF090C14)
private val Paper = Color(0xFFF1EEF6)
private val Muted = Color(0xFF9BA1B3)
private val Accent = Color(0xFFAA91D8)
private val SurfaceLow = Color(0xFF171D2A)
private val OutlineSoft = Color(0xFF30384B)

/**
 * ROSARIUM — revised visual-only now-playing screen.
 *
 * Supply the real album cover as [artwork] and the sampled cover colour as
 * [accentColor]. There is deliberately no playback, Media3, MediaSession,
 * queue, device routing, or click handling in this presentation component.
 */
@Composable
fun RosariumNowPlayingScreen(
    modifier: Modifier = Modifier,
    songTitle: String = "After the lights",
    artistName: String = "The Midnight",
    albumName: String = "Endless Summer",
    artwork: Painter? = null,
    accentColor: Color = Accent,
    currentTime: String = "2:18",
    duration: String = "4:32",
    progress: Float = 0.51f,
    isPlaying: Boolean = true,
) {
    Surface(modifier = modifier.fillMaxSize(), color = Ink) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF151829), Color(0xFF0B0F19), Ink)
                    )
                )
        ) {
            val coverSize = minOf(maxWidth - 48.dp, maxHeight * 0.405f)
                .coerceAtLeast(218.dp)
            val safeProgress = progress.coerceIn(0f, 1f)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Header()

                Spacer(Modifier.height(18.dp))

                AlbumArtwork(
                    modifier = Modifier.size(coverSize),
                    artwork = artwork,
                    accentColor = accentColor,
                    albumName = albumName,
                )

                Spacer(Modifier.height(22.dp))

                TrackDetails(
                    songTitle = songTitle,
                    artistName = artistName,
                    albumName = albumName,
                )

                Spacer(Modifier.height(20.dp))

                TrackProgress(
                    progress = safeProgress,
                    currentTime = currentTime,
                    duration = duration,
                    accentColor = accentColor,
                )

                Spacer(Modifier.height(24.dp))

                PlaybackControls(
                    isPlaying = isPlaying,
                    accentColor = accentColor,
                )

                Spacer(Modifier.height(24.dp))

                SecondaryActions()

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(Modifier.size(36.dp), contentAlignment = Alignment.CenterStart) {
            Glyph("back", Muted, Modifier.size(18.dp))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "R O S A R I U M",
                color = Paper,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "LISTENING ROOM",
                color = Muted.copy(alpha = 0.82f),
                fontSize = 8.sp,
                letterSpacing = 1.5.sp,
            )
        }
        Box(Modifier.size(36.dp), contentAlignment = Alignment.CenterEnd) {
            Glyph("more", Muted, Modifier.size(19.dp))
        }
    }
}

@Composable
private fun AlbumArtwork(
    modifier: Modifier,
    artwork: Painter?,
    accentColor: Color,
    albumName: String,
) {
    Box(
        modifier = modifier
            .shadow(20.dp, RoundedCornerShape(27.dp), clip = false)
            .clip(RoundedCornerShape(27.dp))
            .background(
                Brush.linearGradient(
                    listOf(accentColor.copy(alpha = 0.92f), Color(0xFF30334A), Color(0xFF101522))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(27.dp)),
    ) {
        if (artwork != null) {
            Image(
                painter = artwork,
                contentDescription = "Portada de $albumName",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            ArtworkFallback(accentColor)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f))
                    )
                )
        )
        Text(
            text = albumName.uppercase(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 17.dp, bottom = 14.dp),
            color = Paper.copy(alpha = 0.94f),
            fontSize = 8.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ArtworkFallback(accentColor: Color) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.linearGradient(
                listOf(accentColor, Color(0xFF252B48), Color(0xFF101522)),
                start = Offset.Zero,
                end = Offset(w, h),
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFD9C5).copy(alpha = 0.92f), accentColor.copy(alpha = 0.30f), Color.Transparent),
                center = Offset(w * 0.70f, h * 0.30f),
                radius = w * 0.28f,
            ),
            radius = w * 0.28f,
            center = Offset(w * 0.70f, h * 0.30f),
        )

        val skyline = listOf(
            floatArrayOf(0.00f, 0.55f, 0.13f, 0.45f),
            floatArrayOf(0.13f, 0.61f, 0.12f, 0.39f),
            floatArrayOf(0.25f, 0.51f, 0.15f, 0.49f),
            floatArrayOf(0.40f, 0.58f, 0.13f, 0.42f),
            floatArrayOf(0.55f, 0.47f, 0.12f, 0.53f),
            floatArrayOf(0.70f, 0.58f, 0.14f, 0.42f),
            floatArrayOf(0.84f, 0.51f, 0.16f, 0.49f),
        )
        skyline.forEachIndexed { index, b ->
            drawRect(
                color = Color(0xFF101525).copy(alpha = 0.72f),
                topLeft = Offset(w * b[0], h * b[1]),
                size = Size(w * b[2], h * b[3]),
            )
            for (row in 0..3) {
                for (col in 0..1) {
                    drawCircle(
                        color = Color(0xFFFFC98C).copy(alpha = if ((row + col + index) % 3 == 0) 0.7f else 0.25f),
                        radius = w * 0.004f,
                        center = Offset(w * (b[0] + 0.035f + col * 0.052f), h * (b[1] + 0.055f + row * 0.065f)),
                    )
                }
            }
        }
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.84f)
                cubicTo(w * 0.24f, h * 0.74f, w * 0.55f, h * 0.96f, w, h * 0.78f)
            },
            color = Color(0xFFE2C4FC).copy(alpha = 0.42f),
            style = Stroke(width = w * 0.006f, cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun TrackDetails(
    songTitle: String,
    artistName: String,
    albumName: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = songTitle,
                color = Paper,
                fontSize = 25.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = artistName,
                color = Color(0xFFC4C6D0),
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = albumName.uppercase(),
                color = Muted.copy(alpha = 0.85f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .size(42.dp)
                .shadow(5.dp, CircleShape)
                .clip(CircleShape)
                .background(SurfaceLow)
                .border(1.dp, OutlineSoft, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Glyph("heart", Color(0xFFD9D5E4), Modifier.size(20.dp))
        }
    }
}

@Composable
private fun TrackProgress(
    progress: Float,
    currentTime: String,
    duration: String,
    accentColor: Color,
) {
    Column(Modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            val played = maxWidth * progress
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF353C4D))
            )
            Box(
                Modifier
                    .size(width = played, height = 3.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(accentColor, Paper.copy(alpha = 0.92f))))
            )
            Box(
                Modifier
                    .offset(x = played - 4.dp)
                    .size(8.dp)
                    .shadow(4.dp, CircleShape)
                    .background(Paper, CircleShape)
            )
        }
        Spacer(Modifier.height(5.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(currentTime, color = Muted, fontSize = 10.sp)
            Text(duration, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun PlaybackControls(
    isPlaying: Boolean,
    accentColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SmallControl("shuffle")
        Glyph("previous", Paper, Modifier.size(22.dp))
        Box(
            modifier = Modifier
                .size(72.dp)
                .shadow(13.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFF8F5FC), Color(0xFFDCD4E9))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.82f), CircleShape)
                .padding(5.dp)
                .border(1.dp, accentColor.copy(alpha = 0.74f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Glyph(
                if (isPlaying) "pause" else "play",
                Ink,
                Modifier.size(23.dp),
            )
        }
        Glyph("next", Paper, Modifier.size(22.dp))
        SmallControl("repeat")
    }
}

@Composable
private fun SmallControl(name: String) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF252C3D), Color(0xFF171C29)))
            )
            .border(1.dp, OutlineSoft, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Glyph(name, Muted, Modifier.size(19.dp))
    }
}

@Composable
private fun SecondaryActions() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        SecondaryAction("lyrics", "LYRICS", Modifier.weight(1f))
        SecondaryAction("queue", "QUEUE", Modifier.weight(1f))
        SecondaryAction("device", "DEVICE", Modifier.weight(1f))
    }
}

@Composable
private fun SecondaryAction(
    icon: String,
    label: String,
    modifier: Modifier,
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceLow)
            .border(1.dp, OutlineSoft, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Glyph(icon, Color(0xFFC2B7DD), Modifier.size(17.dp))
        Spacer(Modifier.size(7.dp))
        Text(
            label,
            color = Color(0xFFB7BBC9),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
        )
    }
}

@Composable
private fun Glyph(
    name: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = size.minDimension * 0.085f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        when (name) {
            "play" -> {
                val path = Path().apply {
                    moveTo(w * 0.30f, h * 0.18f)
                    lineTo(w * 0.77f, h * 0.50f)
                    lineTo(w * 0.30f, h * 0.82f)
                    close()
                }
                drawPath(path, color)
            }
            "pause" -> {
                drawRoundRect(color, Offset(w * 0.27f, h * 0.18f), Size(w * 0.17f, h * 0.64f), androidx.compose.ui.geometry.CornerRadius(w * 0.04f))
                drawRoundRect(color, Offset(w * 0.57f, h * 0.18f), Size(w * 0.17f, h * 0.64f), androidx.compose.ui.geometry.CornerRadius(w * 0.04f))
            }
            "previous", "next" -> {
                val prev = name == "previous"
                val x = if (prev) w * 0.20f else w * 0.80f
                drawLine(color, Offset(x, h * 0.20f), Offset(x, h * 0.80f), stroke.width, StrokeCap.Round)
                val path = Path().apply {
                    if (prev) {
                        moveTo(w * 0.73f, h * 0.18f)
                        lineTo(w * 0.38f, h * 0.50f)
                        lineTo(w * 0.73f, h * 0.82f)
                    } else {
                        moveTo(w * 0.27f, h * 0.18f)
                        lineTo(w * 0.62f, h * 0.50f)
                        lineTo(w * 0.27f, h * 0.82f)
                    }
                }
                drawPath(path, color, style = stroke)
            }
            "back" -> {
                val path = Path().apply {
                    moveTo(w * 0.68f, h * 0.18f)
                    lineTo(w * 0.34f, h * 0.50f)
                    lineTo(w * 0.68f, h * 0.82f)
                }
                drawPath(path, color, style = stroke)
            }
            "more" -> {
                for (i in 0..2) drawCircle(color, w * 0.075f, Offset(w * (0.22f + i * 0.28f), h * 0.50f))
            }
            "shuffle" -> {
                val path = Path().apply {
                    moveTo(w * 0.16f, h * 0.25f)
                    cubicTo(w * 0.40f, h * 0.25f, w * 0.58f, h * 0.75f, w * 0.82f, h * 0.75f)
                    moveTo(w * 0.16f, h * 0.75f)
                    cubicTo(w * 0.40f, h * 0.75f, w * 0.58f, h * 0.25f, w * 0.82f, h * 0.25f)
                }
                drawPath(path, color, style = stroke)
                drawLine(color, Offset(w * 0.65f, h * 0.12f), Offset(w * 0.84f, h * 0.25f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.65f, h * 0.38f), Offset(w * 0.84f, h * 0.25f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.65f, h * 0.62f), Offset(w * 0.84f, h * 0.75f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.65f, h * 0.88f), Offset(w * 0.84f, h * 0.75f), stroke.width, StrokeCap.Round)
            }
            "repeat" -> {
                drawArc(color, 190f, 155f, false, Offset(w * 0.17f, h * 0.20f), Size(w * 0.66f, h * 0.60f), style = stroke)
                drawLine(color, Offset(w * 0.66f, h * 0.13f), Offset(w * 0.84f, h * 0.22f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.84f, h * 0.22f), Offset(w * 0.77f, h * 0.39f), stroke.width, StrokeCap.Round)
                drawArc(color, 10f, 155f, false, Offset(w * 0.17f, h * 0.20f), Size(w * 0.66f, h * 0.60f), style = stroke)
                drawLine(color, Offset(w * 0.34f, h * 0.87f), Offset(w * 0.16f, h * 0.78f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.16f, h * 0.78f), Offset(w * 0.23f, h * 0.61f), stroke.width, StrokeCap.Round)
            }
            "heart" -> {
                val path = Path().apply {
                    moveTo(w * 0.50f, h * 0.82f)
                    cubicTo(w * 0.36f, h * 0.70f, w * 0.13f, h * 0.51f, w * 0.13f, h * 0.33f)
                    cubicTo(w * 0.13f, h * 0.10f, w * 0.42f, h * 0.10f, w * 0.50f, h * 0.31f)
                    cubicTo(w * 0.59f, h * 0.10f, w * 0.87f, h * 0.10f, w * 0.87f, h * 0.33f)
                    cubicTo(w * 0.87f, h * 0.51f, w * 0.64f, h * 0.70f, w * 0.50f, h * 0.82f)
                }
                drawPath(path, color, style = stroke)
            }
            "lyrics" -> {
                drawRoundRect(color, Offset(w * 0.17f, h * 0.12f), Size(w * 0.66f, h * 0.76f), androidx.compose.ui.geometry.CornerRadius(w * 0.12f), style = stroke)
                drawLine(color, Offset(w * 0.31f, h * 0.40f), Offset(w * 0.69f, h * 0.40f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.31f, h * 0.60f), Offset(w * 0.69f, h * 0.60f), stroke.width, StrokeCap.Round)
            }
            "queue" -> {
                for (i in 0..2) {
                    val y = h * (0.24f + i * 0.26f)
                    drawCircle(color, stroke.width * 0.40f, Offset(w * 0.18f, y))
                    drawLine(color, Offset(w * 0.34f, y), Offset(w * 0.82f, y), stroke.width, StrokeCap.Round)
                }
            }
            "device" -> {
                drawRoundRect(color, Offset(w * 0.22f, h * 0.08f), Size(w * 0.56f, h * 0.68f), androidx.compose.ui.geometry.CornerRadius(w * 0.10f), style = stroke)
                drawLine(color, Offset(w * 0.40f, h * 0.89f), Offset(w * 0.60f, h * 0.89f), stroke.width, StrokeCap.Round)
            }
        }
    }
}
