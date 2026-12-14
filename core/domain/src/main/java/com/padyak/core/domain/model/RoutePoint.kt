package com.padyak.core.domain.model

/**
 * A point of a ride route, normalized from 0f to 1f so it can be drawn on a map preview.
 *
 * v1 uses fake routes. When real GPS is added, keep latitude/longitude here and
 * convert them to screen positions in the UI layer.
 */
data class RoutePoint(
    val x: Float,
    val y: Float,
)
