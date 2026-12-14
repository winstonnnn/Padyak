package com.padyak.core.domain.route

import com.padyak.core.domain.model.GeoPoint
import com.padyak.core.domain.model.RoutePoint
import kotlin.math.cos
import kotlin.math.max

/**
 * Turns real GPS points into [RoutePoint]s (0f..1f) so the route fits inside a map preview.
 *
 * - North is up, so y is flipped.
 * - The route keeps its shape (same scale on x and y).
 * - [padding] leaves some empty space around the route.
 */
object RouteProjection {

    fun toRoutePoints(points: List<GeoPoint>, padding: Float = 0.1f): List<RoutePoint> {
        if (points.isEmpty()) return emptyList()

        // Longitude lines get closer near the poles, so scale x by cos(latitude).
        val middleLatitude = (points.minOf { it.latitude } + points.maxOf { it.latitude }) / 2
        val xScale = cos(Math.toRadians(middleLatitude))

        val xs = points.map { it.longitude * xScale }
        val ys = points.map { it.latitude }

        val minX = xs.min()
        val maxY = ys.max()
        val width = xs.max() - minX
        val height = maxY - ys.min()
        val size = max(width, height)
        if (size == 0.0) return points.map { RoutePoint(0.5f, 0.5f) } // rider has not moved yet

        val usable = 1f - 2 * padding
        // Center the route along its shorter side
        val offsetX = padding + ((1 - width / size) * usable / 2).toFloat()
        val offsetY = padding + ((1 - height / size) * usable / 2).toFloat()

        return points.indices.map { i ->
            val normalizedX = (xs[i] - minX) / size
            val normalizedY = (maxY - ys[i]) / size // flipped: north is up
            RoutePoint(
                x = offsetX + normalizedX.toFloat() * usable,
                y = offsetY + normalizedY.toFloat() * usable,
            )
        }
    }
}
