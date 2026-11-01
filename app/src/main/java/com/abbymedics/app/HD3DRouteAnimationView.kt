package com.abbymedics.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.sin

@Composable
internal fun HD3DRouteAnimationView(
    administrationRoute: String,
    ageCategory: String
) {
    // 5-second high definition looping animation (5000ms)
    val infiniteTransition = rememberInfiniteTransition(label = "hd_3d_anim")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress_5s"
    )

    val normalizedRoute = when {
        administrationRoute.contains("sublingual", ignoreCase = true) -> "Sublingual"
        administrationRoute.contains("buccal", ignoreCase = true) -> "Buccal"
        administrationRoute.contains("vaginal", ignoreCase = true) ||
            administrationRoute.contains("pessary", ignoreCase = true) -> "Per Vaginal"
        administrationRoute.contains("iv", ignoreCase = true) ||
            administrationRoute.contains("im", ignoreCase = true) ||
            administrationRoute.contains("inject", ignoreCase = true) ||
            administrationRoute.contains("infusion", ignoreCase = true) -> "Injection"
        else -> "Oral"
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        // Draw 3D Studio Background Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0F172A))
            )
        )

        // Draw 3D Grid / Studio Stage Floor
        draw3DGrid()

        when (normalizedRoute) {
            "Oral" -> draw3DOralRoute(progress, ageCategory)
            "Injection" -> draw3DInjectionRoute(progress)
            "Sublingual" -> draw3DSublingualRoute(progress)
            "Buccal" -> draw3DBuccalRoute(progress)
            "Per Vaginal" -> draw3DVaginalRoute(progress)
        }
    }
}

private fun DrawScope.draw3DGrid() {
    val width = size.width
    val height = size.height
    val horizonY = height * 0.75f

    for (i in -5..5) {
        val startX = width / 2f + i * 80f
        val endX = width / 2f + i * 220f
        drawLine(
            color = Color(0xFF334155).copy(alpha = 0.4f),
            start = Offset(startX, horizonY),
            end = Offset(endX, height),
            strokeWidth = 1.5f
        )
    }
    for (j in 0..4) {
        val y = horizonY + j * ((height - horizonY) / 4f)
        drawLine(
            color = Color(0xFF334155).copy(alpha = 0.3f),
            start = Offset(0f, y),
            end = Offset(width, y),
            strokeWidth = 1f
        )
    }
}

private fun DrawScope.draw3DOralRoute(progress: Float, ageCategory: String) {
    val cx = size.width / 2f
    val cy = size.height / 2f

    val headColor = when (ageCategory) {
        "Child" -> Color(0xFF60A5FA)
        "Teenager" -> Color(0xFF34D399)
        else -> Color(0xFFF472B6)
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(headColor.copy(alpha = 0.35f), headColor.copy(alpha = 0.05f)),
            center = Offset(cx - 40f, cy - 20f),
            radius = 90f
        ),
        radius = 85f,
        center = Offset(cx - 40f, cy - 20f)
    )

    drawArc(
        color = Color(0xFFEF4444),
        startAngle = 10f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(cx - 20f, cy + 10f),
        size = Size(40f, 20f),
        style = Stroke(width = 4f)
    )

    val pillProgress = (progress * 1.6f).coerceIn(0f, 1f)
    val startX = cx - 160f
    val endX = cx - 15f
    val currentX = startX + (endX - startX) * pillProgress
    val currentY = cy - 40f + (cy + 15f - (cy - 40f)) * pillProgress * pillProgress

    val pillAlpha = if (progress > 0.65f) (1f - (progress - 0.65f) * 3f).coerceIn(0f, 1f) else 1f
    val rotationAngle = progress * 720f

    if (pillAlpha > 0f) {
        rotate(rotationAngle, pivot = Offset(currentX, currentY)) {
            val capsuleWidth = 36f
            val capsuleHeight = 16f
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7)),
                    startX = currentX - capsuleWidth / 2f,
                    endX = currentX
                ),
                topLeft = Offset(currentX - capsuleWidth / 2f, currentY - capsuleHeight / 2f),
                size = Size(capsuleWidth / 2f, capsuleHeight),
                alpha = pillAlpha
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFFB7185), Color(0xFFE11D48)),
                    startX = currentX,
                    endX = currentX + capsuleWidth / 2f
                ),
                topLeft = Offset(currentX, currentY - capsuleHeight / 2f),
                size = Size(capsuleWidth / 2f, capsuleHeight),
                alpha = pillAlpha
            )
        }
    }
}

private fun DrawScope.draw3DInjectionRoute(progress: Float) {
    val cx = size.width / 2f
    val cy = size.height / 2f

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF94A3B8), Color(0xFF475569)),
            startY = cy + 20f,
            endY = cy + 70f
        ),
        topLeft = Offset(cx - 120f, cy + 20f),
        size = Size(240f, 50f)
    )

    drawRect(
        color = Color(0xFF3B82F6),
        topLeft = Offset(cx - 100f, cy + 35f),
        size = Size(200f, 15f)
    )

    val syringeAnim = when {
        progress < 0.5f -> progress * 2f
        progress < 0.9f -> 1f
        else -> 1f - (progress - 0.9f) * 2.5f
    }

    val syringeX = cx + 20f
    val syringeY = cy - 80f + (85f * syringeAnim)
    val plungeOffset = if (progress in 0.5f..0.85f) ((progress - 0.5f) / 0.35f) * 15f else 0f

    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFE2E8F0).copy(alpha = 0.8f), Color(0xFF64748B).copy(alpha = 0.8f))
        ),
        topLeft = Offset(syringeX - 8f, syringeY),
        size = Size(16f, 60f)
    )

    drawRect(
        color = Color(0xFFEF4444),
        topLeft = Offset(syringeX - 5f, syringeY + 5f + plungeOffset),
        size = Size(10f, 25f)
    )

    drawLine(
        color = Color(0xFFCBD5E1),
        start = Offset(syringeX, syringeY + 60f),
        end = Offset(syringeX, syringeY + 75f),
        strokeWidth = 2.5f
    )
}

private fun DrawScope.draw3DSublingualRoute(progress: Float) {
    val cx = size.width / 2f
    val cy = size.height / 2f

    drawArc(
        color = Color(0xFFCBD5E1),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - 80f, cy),
        size = Size(160f, 60f),
        style = Stroke(width = 4f)
    )

    val path = Path().apply {
        moveTo(cx - 60f, cy + 30f)
        quadraticTo(cx, cy + 10f, cx + 60f, cy + 30f)
        quadraticTo(cx, cy + 50f, cx - 60f, cy + 30f)
    }
    drawPath(path, color = Color(0xFFFDA4AF))

    val slideAnim = (progress * 1.5f).coerceIn(0f, 1f)
    val tabletX = cx - 70f + (55f * slideAnim)
    val tabletY = cy + 32f + (12f * slideAnim)
    val tabletAlpha = if (progress > 0.6f) (1f - (progress - 0.6f) * 2.5f).coerceIn(0f, 1f) else 1f

    if (tabletAlpha > 0f) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFDE047), Color(0xFFCA8A04)),
                center = Offset(tabletX, tabletY),
                radius = 12f
            ),
            topLeft = Offset(tabletX - 10f, tabletY - 5f),
            size = Size(20f, 10f),
            alpha = tabletAlpha
        )
    }
}

private fun DrawScope.draw3DBuccalRoute(progress: Float) {
    val cx = size.width / 2f
    val cy = size.height / 2f

    drawArc(
        color = Color(0xFF94A3B8),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - 80f, cy - 40f),
        size = Size(160f, 80f),
        style = Stroke(width = 5f)
    )

    val moveAnim = (progress * 1.5f).coerceIn(0f, 1f)
    val tabX = cx - 90f + (35f * moveAnim)
    val tabY = cy - 5f

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF38BDF8), Color(0xFF0369A1)),
            center = Offset(tabX, tabY),
            radius = 10f
        ),
        topLeft = Offset(tabX - 8f, tabY - 6f),
        size = Size(16f, 12f)
    )
}

private fun DrawScope.draw3DVaginalRoute(progress: Float) {
    val cx = size.width / 2f
    val cy = size.height / 2f

    val canalPath = Path().apply {
        moveTo(cx, cy - 60f)
        quadraticTo(cx - 20f, cy, cx, cy + 60f)
        quadraticTo(cx + 20f, cy, cx, cy - 60f)
    }
    drawPath(canalPath, color = Color(0xFF475569), style = Stroke(width = 3f))

    val insertAnim = (progress * 1.25f).coerceIn(0f, 1f)
    val capY = cy - 50f + (75f * insertAnim)
    val capX = cx - (10f * sin(insertAnim * 3.14159f))

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF472B6), Color(0xFFBE185D)),
            center = Offset(capX, capY),
            radius = 12f
        ),
        topLeft = Offset(capX - 9f, capY - 6f),
        size = Size(18f, 12f)
    )
}
