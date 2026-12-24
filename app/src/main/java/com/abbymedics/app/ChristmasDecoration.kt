package com.abbymedics.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import java.util.Calendar
import java.util.Date

/**
 * Utility function to check whether the current date (or specified date) falls
 * within the Christmas season window: December 16th to December 25th (inclusive).
 * Outside of this date range, this returns false so the app returns to its original state.
 */
fun isChristmasSeason(date: Date = Date()): Boolean {
    val cal = Calendar.getInstance().apply { time = date }
    val month = cal.get(Calendar.MONTH) // Calendar.DECEMBER is 11
    val day = cal.get(Calendar.DAY_OF_MONTH)
    return month == Calendar.DECEMBER && day in 16..25
}

/**
 * A custom Canvas-drawn Santa Hat component that can be placed on top of
 * avatars or logos during the Christmas season.
 */
@Composable
fun SantaHat(
    modifier: Modifier = Modifier,
    hatColor: Color = Color(0xFFD32F2F), // Festive Red
    brimColor: Color = Color.White
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Main red hat cone (drooping slightly right)
        val hatPath = Path().apply {
            moveTo(w * 0.15f, h * 0.75f)
            cubicTo(
                w * 0.25f, h * 0.30f,
                w * 0.60f, h * 0.08f,
                w * 0.78f, h * 0.22f
            )
            cubicTo(
                w * 0.75f, h * 0.40f,
                w * 0.82f, h * 0.65f,
                w * 0.85f, h * 0.75f
            )
            close()
        }
        drawPath(path = hatPath, color = hatColor)

        // 2. White fluffy brim
        val brimY = h * 0.68f
        val brimHeight = h * 0.24f
        drawRoundRect(
            color = brimColor,
            topLeft = Offset(w * 0.08f, brimY),
            size = Size(w * 0.84f, brimHeight),
            cornerRadius = CornerRadius(brimHeight / 2, brimHeight / 2)
        )
        // Subtle dark outline for high contrast on light backgrounds
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.12f),
            topLeft = Offset(w * 0.08f, brimY),
            size = Size(w * 0.84f, brimHeight),
            cornerRadius = CornerRadius(brimHeight / 2, brimHeight / 2),
            style = Stroke(width = 1.dp.toPx())
        )

        // 3. White fluffy pom-pom ball at top tip
        drawCircle(
            color = brimColor,
            radius = w * 0.13f,
            center = Offset(w * 0.78f, h * 0.22f)
        )
        drawCircle(
            color = Color.Black.copy(alpha = 0.10f),
            radius = w * 0.13f,
            center = Offset(w * 0.78f, h * 0.22f),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Subtle snowflake pattern background rendered on Canvas for the hero card.
 */
@Composable
fun SnowflakesBackground(
    modifier: Modifier = Modifier,
    snowflakeColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val flakes = listOf(
            Offset(w * 0.08f, h * 0.18f) to 4.dp.toPx(),
            Offset(w * 0.32f, h * 0.12f) to 3.dp.toPx(),
            Offset(w * 0.52f, h * 0.28f) to 4.5.dp.toPx(),
            Offset(w * 0.18f, h * 0.78f) to 3.5.dp.toPx(),
            Offset(w * 0.42f, h * 0.82f) to 4.dp.toPx(),
            Offset(w * 0.04f, h * 0.52f) to 3.dp.toPx(),
            Offset(w * 0.62f, h * 0.72f) to 2.5.dp.toPx(),
        )

        flakes.forEach { (center, radius) ->
            val r = radius * 1.5f
            drawLine(snowflakeColor, Offset(center.x - r, center.y), Offset(center.x + r, center.y), strokeWidth = 1.2.dp.toPx())
            drawLine(snowflakeColor, Offset(center.x, center.y - r), Offset(center.x, center.y + r), strokeWidth = 1.2.dp.toPx())
            drawLine(snowflakeColor, Offset(center.x - r * 0.7f, center.y - r * 0.7f), Offset(center.x + r * 0.7f, center.y + r * 0.7f), strokeWidth = 1.dp.toPx())
            drawLine(snowflakeColor, Offset(center.x - r * 0.7f, center.y + r * 0.7f), Offset(center.x + r * 0.7f, center.y - r * 0.7f), strokeWidth = 1.dp.toPx())
            drawCircle(snowflakeColor, radius = radius * 0.4f, center = center)
        }
    }
}

/**
 * Festive mini ornament light bar drawn at the bottom of the top app bar.
 */
@Composable
fun ChristmasGarlandHeader(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val colors = listOf(
            Color(0xFFD32F2F), // Festive Red
            Color(0xFF388E3C), // Christmas Green
            Color(0xFFFBC02D), // Gold
            Color(0xFF1976D2), // Festive Blue
        )
        val bulbCount = (w / 18.dp.toPx()).toInt().coerceAtLeast(6)
        val spacing = w / bulbCount

        for (i in 0..bulbCount) {
            val cx = i * spacing
            val color = colors[i % colors.size]
            drawCircle(
                color = color,
                radius = 2.5.dp.toPx(),
                center = Offset(cx, h / 2)
            )
            drawCircle(
                color = color.copy(alpha = 0.35f),
                radius = 4.5.dp.toPx(),
                center = Offset(cx, h / 2)
            )
        }
    }
}

/**
 * High-definition vector-drawn Abby Medics heart logo with pulse line.
 * Completely crisp on transparent background without any blurry box artifacts.
 */
@Composable
fun AbbyHeartLogo(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Vibrant Teal Heart Base
        val heartPath = Path().apply {
            moveTo(w * 0.5f, h * 0.85f)
            // Left lobe curve
            cubicTo(
                w * 0.10f, h * 0.56f,
                w * 0.04f, h * 0.20f,
                w * 0.28f, h * 0.14f
            )
            cubicTo(
                w * 0.40f, h * 0.14f,
                w * 0.48f, h * 0.24f,
                w * 0.50f, h * 0.32f
            )
            // Right lobe curve
            cubicTo(
                w * 0.52f, h * 0.24f,
                w * 0.60f, h * 0.14f,
                w * 0.72f, h * 0.14f
            )
            cubicTo(
                w * 0.96f, h * 0.20f,
                w * 0.90f, h * 0.56f,
                w * 0.50f, h * 0.85f
            )
            close()
        }
        drawPath(path = heartPath, color = Color(0xFF009688))

        // 2. Pure White Heartbeat ECG Pulse Line
        val pulsePath = Path().apply {
            moveTo(w * 0.18f, h * 0.48f)
            lineTo(w * 0.36f, h * 0.48f)
            lineTo(w * 0.43f, h * 0.61f)
            lineTo(w * 0.50f, h * 0.34f)
            lineTo(w * 0.57f, h * 0.57f)
            lineTo(w * 0.64f, h * 0.48f)
            lineTo(w * 0.82f, h * 0.48f)
        }
        drawPath(
            path = pulsePath,
            color = Color.White,
            style = Stroke(
                width = (w * 0.065f).coerceAtLeast(2.dp.toPx()),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * Renders the official Abby Medics round launcher app icon (dark blue/teal circular background,
 * 3D medical cross, pill, and green heartbeat pulse).
 */
@Composable
fun AbbyAppIcon(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "Abby Medics app icon",
            modifier = Modifier.fillMaxSize()
        )
    }
}
