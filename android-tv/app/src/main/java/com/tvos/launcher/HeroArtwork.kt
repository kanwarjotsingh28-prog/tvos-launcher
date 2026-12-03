package com.tvos.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HeroCardPoster(item: HeroCardItem, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        when (item.artVariant) {
            HeroArtVariant.SMOKE -> SmokePosterArt()
            HeroArtVariant.BUCCANEERS -> BuccaneersPosterArt()
            HeroArtVariant.FASTWAY_LIVE -> FastwayLivePosterArt(item)
            else -> GenericCinematicPosterArt(item)
        }

        // Top-right tv / badge pill matching the reel
        item.badge?.let { badgeText ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 14.dp, end = 16.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.Black.copy(alpha = 0.28f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                if (badgeText == "tv") {
                    AppleGlyph(color = Color.White, modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Text(
                    text = badgeText,
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Bottom dark vignette + bottom-left crisp title
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 14.dp, end = 18.dp),
        ) {
            Text(
                text = item.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SmokePosterArt() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF333930), Color(0xFF1E1F1A), Color(0xFF10110E)),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x70F59E0B), Color(0x2878350F), Color.Transparent),
                    center = Offset(size.width * 0.72f, size.height * 0.40f),
                    radius = size.width * 0.45f,
                ),
                center = Offset(size.width * 0.72f, size.height * 0.40f),
                radius = size.width * 0.45f,
            )
            // Dual character silhouettes matching Smoke card in reel
            drawOval(
                color = Color(0x55D6A575),
                topLeft = Offset(size.width * 0.67f, size.height * 0.16f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.17f, size.height * 0.34f),
            )
            val bodyRight = Path().apply {
                moveTo(size.width * 0.56f, size.height)
                cubicTo(
                    size.width * 0.59f,
                    size.height * 0.52f,
                    size.width * 0.90f,
                    size.height * 0.50f,
                    size.width * 0.94f,
                    size.height,
                )
                close()
            }
            drawPath(bodyRight, color = Color(0xFF171613))

            drawOval(
                color = Color(0x55C9966B),
                topLeft = Offset(size.width * 0.47f, size.height * 0.31f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.15f, size.height * 0.29f),
            )
            val bodyLeft = Path().apply {
                moveTo(size.width * 0.38f, size.height)
                cubicTo(
                    size.width * 0.40f,
                    size.height * 0.60f,
                    size.width * 0.68f,
                    size.height * 0.58f,
                    size.width * 0.72f,
                    size.height,
                )
                close()
            }
            drawPath(bodyLeft, color = Color(0xFF0E0F0D))
        }

        Text(
            text = "SMOKE",
            style = TextStyle(
                color = Color(0xFFEDE8DE),
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 5.sp,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.8f),
                    offset = Offset(0f, 4f),
                    blurRadius = 16f,
                ),
            ),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 26.dp),
        )
    }
}

@Composable
private fun BuccaneersPosterArt() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFE5C5DF), Color(0xFF9C78A0), Color(0xFF2D1C36)),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Three editorial silhouettes matching The Buccaneers card in reel
            val figures = listOf(
                Triple(0.30f, 0.22f, Color(0xCC2C1626)),
                Triple(0.71f, 0.20f, Color(0xCC1E1022)),
                Triple(0.51f, 0.24f, Color(0xEE5E1B37)),
            )
            for ((cxFrac, topFrac, col) in figures) {
                val headW = size.width * 0.13f
                val headH = size.height * 0.26f
                drawOval(
                    color = col,
                    topLeft = Offset(size.width * cxFrac - headW / 2f, size.height * topFrac),
                    size = androidx.compose.ui.geometry.Size(headW, headH),
                )
                val body = Path().apply {
                    moveTo(size.width * (cxFrac - 0.16f), size.height)
                    cubicTo(
                        size.width * (cxFrac - 0.12f),
                        size.height * (topFrac + 0.26f),
                        size.width * (cxFrac + 0.12f),
                        size.height * (topFrac + 0.26f),
                        size.width * (cxFrac + 0.16f),
                        size.height,
                    )
                    close()
                }
                drawPath(body, color = col)
            }
        }

        Text(
            text = "THE BUCCANEERS",
            style = TextStyle(
                color = Color(0xFF67E8F9),
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.8.sp,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.85f),
                    offset = Offset(0f, 4f),
                    blurRadius = 14f,
                ),
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 38.dp),
        )
    }
}

@Composable
private fun FastwayLivePosterArt(item: HeroCardItem) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF9A3412), Color(0xFF312E81), Color(0xFF090D16)),
                ),
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = "FASTWAY IPTV",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.subtitle,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun GenericCinematicPosterArt(item: HeroCardItem) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        item.accentColor.copy(alpha = 0.45f),
                        item.secondaryColor,
                        Color(0xFF090B10),
                    ),
                ),
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = item.title.uppercase(),
                color = Color.White.copy(alpha = 0.94f),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 3.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.subtitle,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
