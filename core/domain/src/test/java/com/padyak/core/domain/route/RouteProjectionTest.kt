package com.padyak.core.domain.route

import com.padyak.core.domain.model.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteProjectionTest {

    @Test
    fun `empty route gives empty list`() {
        assertTrue(RouteProjection.toRoutePoints(emptyList()).isEmpty())
    }

    @Test
    fun `single point is centered`() {
        val points = RouteProjection.toRoutePoints(listOf(GeoPoint(16.0, 120.5)))
        assertEquals(0.5f, points.first().x, 0.001f)
        assertEquals(0.5f, points.first().y, 0.001f)
    }

    @Test
    fun `route going north ends higher on the map`() {
        val points = RouteProjection.toRoutePoints(
            listOf(GeoPoint(16.00, 120.50), GeoPoint(16.01, 120.50)),
        )
        // North is up, so the second point has a smaller y.
        assertTrue(points[1].y < points[0].y)
    }

    @Test
    fun `all points stay inside the padding`() {
        val points = RouteProjection.toRoutePoints(
            listOf(GeoPoint(16.00, 120.50), GeoPoint(16.02, 120.53), GeoPoint(16.05, 120.51)),
            padding = 0.1f,
        )
        val inside = 0.099f..0.901f // small margin for float rounding
        points.forEach {
            assertTrue(it.x in inside)
            assertTrue(it.y in inside)
        }
    }
}
