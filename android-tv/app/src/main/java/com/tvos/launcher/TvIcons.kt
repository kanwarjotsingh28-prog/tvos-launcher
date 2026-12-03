package com.tvos.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TvAppTileArt(app: TvAppEntry, modifier: Modifier = Modifier) {
    when (app.id) {
        "youtube" -> YouTubeTileArt(modifier)
        "media" -> MediaPlayerTileArt(modifier)
        "appletv" -> AppleTvTileArt(modifier)
        "prime" -> PrimeVideoTileArt(modifier)
        "playstore" -> PlayStoreTileArt(modifier)
        "settings" -> SettingsTileArt(modifier)
        "fastway" -> FastwayTileArt(modifier)
        else -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF232836), Color(0xFF10131C)),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (app.iconBitmap != null) {
                    Image(
                        bitmap = app.iconBitmap,
                        contentDescription = app.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                } else {
                    Text(
                        text = app.name.take(2).uppercase(),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun YouTubeTileArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE6EAF0)))),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(width = 62.dp, height = 42.dp)) {
            drawRoundRect(
                color = Color(0xFFFF0000),
                cornerRadius = CornerRadius(size.height * 0.28f, size.height * 0.28f),
            )
            val tri = Path().apply {
                moveTo(size.width * 0.41f, size.height * 0.27f)
                lineTo(size.width * 0.41f, size.height * 0.73f)
                lineTo(size.width * 0.68f, size.height * 0.50f)
                close()
            }
            drawPath(tri, color = Color.White)
        }
    }
}

@Composable
private fun MediaPlayerTileArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1D243B), Color(0xFF111524), Color(0xFF0A0C14)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(48.dp)) {
            val outer = Path().apply {
                moveTo(size.width * 0.22f, size.height * 0.14f)
                lineTo(size.width * 0.22f, size.height * 0.86f)
                lineTo(size.width * 0.86f, size.height * 0.50f)
                close()
            }
            drawPath(
                path = outer,
                brush = Brush.linearGradient(
                    listOf(Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFFEC4899)),
                ),
            )
            val inner = Path().apply {
                moveTo(size.width * 0.34f, size.height * 0.33f)
                lineTo(size.width * 0.34f, size.height * 0.67f)
                lineTo(size.width * 0.65f, size.height * 0.50f)
                close()
            }
            drawPath(inner, color = Color.White.copy(alpha = 0.92f))
        }
    }
}

@Composable
private fun AppleTvTileArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF23252A), Color(0xFF121317), Color(0xFF050507)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            AppleGlyph(color = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "tv",
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp,
            )
        }
    }
}

@Composable
fun AppleGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val leaf = Path().apply {
            moveTo(w * 0.54f, h * 0.24f)
            cubicTo(w * 0.54f, h * 0.10f, w * 0.67f, h * 0.04f, w * 0.72f, h * 0.04f)
            cubicTo(w * 0.72f, h * 0.16f, w * 0.62f, h * 0.24f, w * 0.54f, h * 0.24f)
            close()
        }
        drawPath(leaf, color = color)

        val body = Path().apply {
            moveTo(w * 0.50f, h * 0.30f)
            cubicTo(w * 0.64f, h * 0.25f, w * 0.80f, h * 0.30f, w * 0.85f, h * 0.42f)
            cubicTo(w * 0.74f, h * 0.48f, w * 0.74f, h * 0.63f, w * 0.87f, h * 0.69f)
            cubicTo(w * 0.82f, h * 0.84f, w * 0.70f, h * 0.95f, w * 0.60f, h * 0.95f)
            cubicTo(w * 0.54f, h * 0.95f, w * 0.52f, h * 0.91f, w * 0.47f, h * 0.91f)
            cubicTo(w * 0.42f, h * 0.91f, w * 0.39f, h * 0.95f, w * 0.33f, h * 0.95f)
            cubicTo(w * 0.22f, h * 0.95f, w * 0.11f, h * 0.78f, w * 0.11f, h * 0.57f)
            cubicTo(w * 0.11f, h * 0.38f, w * 0.24f, h * 0.26f, w * 0.37f, h * 0.26f)
            cubicTo(w * 0.43f, h * 0.26f, w * 0.46f, h * 0.30f, w * 0.50f, h * 0.30f)
            close()
        }
        drawPath(body, color = color)
    }
}

@Composable
private fun PrimeVideoTileArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1891FF), Color(0xFF0066CC), Color(0xFF00428C)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "prime",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 16.sp,
            )
            Text(
                text = "video",
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 13.sp,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Canvas(modifier = Modifier.size(width = 48.dp, height = 10.dp)) {
                val smile = Path().apply {
                    moveTo(size.width * 0.08f, size.height * 0.2f)
                    quadraticBezierTo(size.width * 0.5f, size.height * 1.05f, size.width * 0.9f, size.height * 0.25f)
                }
                drawPath(
                    smile,
                    color = Color(0xFF7DD3FC),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }
    }
}

@Composable
private fun PlayStoreTileArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE7ECF2)))),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(44.dp)) {
            val w = size.width
            val h = size.height
            val blue = Path().apply {
                moveTo(w * 0.16f, h * 0.12f)
                lineTo(w * 0.16f, h * 0.88f)
                lineTo(w * 0.54f, h * 0.50f)
                close()
            }
            val green = Path().apply {
                moveTo(w * 0.16f, h * 0.12f)
                lineTo(w * 0.70f, h * 0.34f)
                lineTo(w * 0.54f, h * 0.50f)
                close()
            }
            val red = Path().apply {
                moveTo(w * 0.16f, h * 0.88f)
                lineTo(w * 0.54f, h * 0.50f)
                lineTo(w * 0.70f, h * 0.66f)
                close()
            }
            val yellow = Path().apply {
                moveTo(w * 0.54f, h * 0.50f)
                lineTo(w * 0.70f, h * 0.34f)
                lineTo(w * 0.89f, h * 0.45f)
                lineTo(w * 0.89f, h * 0.55f)
                lineTo(w * 0.70f, h * 0.66f)
                close()
            }
            drawPath(blue, Color(0xFF00D2FF))
            drawPath(green, Color(0xFF00E676))
            drawPath(red, Color(0xFFFF3D00))
            drawPath(yellow, Color(0xFFFFC400))
        }
    }
}

@Composable
private fun SettingsTileArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF8C949F), Color(0xFF5A616B), Color(0xFF363B43)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(54.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val rOuter = size.minDimension * 0.41f
            drawCircle(color = Color(0xFF262A30), radius = rOuter, center = center)
            drawCircle(
                color = Color(0xFFCBD5E1),
                radius = rOuter,
                center = center,
                style = Stroke(width = 2.4.dp.toPx()),
            )
            // Gear teeth ring
            for (i in 0 until 12) {
                val angle = Math.toRadians(i * 30.0)
                val x1 = center.x + kotlin.math.cos(angle).toFloat() * (rOuter * 0.62f)
                val y1 = center.y + kotlin.math.sin(angle).toFloat() * (rOuter * 0.62f)
                val x2 = center.x + kotlin.math.cos(angle).toFloat() * (rOuter * 0.84f)
                val y2 = center.y + kotlin.math.sin(angle).toFloat() * (rOuter * 0.84f)
                drawLine(
                    color = Color(0xFF94A3B8),
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(color = Color(0xFF475569), radius = rOuter * 0.45f, center = center)
            drawCircle(
                color = Color(0xFFE2E8F0),
                radius = rOuter * 0.45f,
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(color = Color(0xFF1E293B), radius = rOuter * 0.18f, center = center)
        }
    }
}

@Composable
private fun FastwayTileArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFEA580C), Color(0xFFC2410C), Color(0xFF1E1B4B)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "FASTWAY",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "IPTV LIVE",
                    color = Color.White,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }
        }
    }
}
