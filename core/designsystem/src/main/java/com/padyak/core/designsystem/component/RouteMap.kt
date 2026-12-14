package com.padyak.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.padyak.core.designsystem.theme.PadyakColors

/**
 * A simple drawn map preview with a route on top.
 *
 * [points] are normalized: x and y go from 0f (left/top) to 1f (right/bottom).
 * This keeps v1 free of map SDKs. Swap it for MapLibre + OpenStreetMap later.
 */
@Composable
fun RouteMap(
    points: List<Offset>,
    modifier: Modifier = Modifier,
    routeColor: Color = PadyakColors.Emerald,
    showRoads: Boolean = false,
    showCurrentPosition: Boolean = false,
) {
    Canvas(modifier = modifier.background(PadyakColors.MapGround)) {
        drawWater()
        if (showRoads) drawRoads()
        if (points.size < 2) return@Canvas

        val screenPoints = points.map { Offset(it.x * size.width, it.y * size.height) }
        val routePath = Path().apply {
            moveTo(screenPoints.first().x, screenPoints.first().y)
            screenPoints.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(
            path = routePath,
            color = routeColor,
            style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Start = green dot, end = dark dot (or a pulsing "you are here" while recording)
        drawCircle(PadyakColors.Forest, radius = 14f, center = screenPoints.first())
        if (showCurrentPosition) {
            drawCircle(routeColor.copy(alpha = 0.25f), radius = 40f, center = screenPoints.last())
            drawCircle(Color.White, radius = 22f, center = screenPoints.last())
            drawCircle(routeColor, radius = 15f, center = screenPoints.last())
        } else {
            drawCircle(PadyakColors.Ink, radius = 14f, center = screenPoints.last())
        }
    }
}

private fun DrawScope.drawWater() {
    val water = Path().apply {
        moveTo(0f, size.height * 0.68f)
        cubicTo(
            size.width * 0.3f, size.height * 0.60f,
            size.width * 0.6f, size.height * 0.85f,
            size.width, size.height * 0.62f,
        )
    }
    drawPath(water, PadyakColors.MapWater, style = Stroke(width = size.height * 0.12f))
}

private fun DrawScope.drawRoads() {
    val roadStroke = 18f
    drawLine(PadyakColors.MapRoad, Offset(0f, size.height * 0.2f), Offset(size.width, size.height * 0.2f), roadStroke)
    drawLine(PadyakColors.MapRoad, Offset(size.width * 0.3f, 0f), Offset(size.width * 0.3f, size.height), roadStroke)
    drawLine(PadyakColors.MapRoad, Offset(0f, size.height * 0.45f), Offset(size.width, size.height * 0.35f), roadStroke)
    drawLine(PadyakColors.MapRoad, Offset(size.width * 0.66f, 0f), Offset(size.width * 0.77f, size.height), roadStroke)
}
