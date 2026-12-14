package com.padyak.core.domain.model

/** The numbers we show for any ride. */
data class RideStats(
    val distanceKm: Double,
    val movingTimeSeconds: Long,
    val averageSpeedKmh: Double,
    val maxSpeedKmh: Double,
    val elevationGainMeters: Int,
)
