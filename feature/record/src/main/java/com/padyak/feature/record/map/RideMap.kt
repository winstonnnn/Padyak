package com.padyak.feature.record.map

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.domain.model.GeoPoint
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

/** Free OpenStreetMap tiles, no API key. Change this one line to switch map providers. */
const val MAP_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"

// Where the map starts before the first GPS fix: Pangasinan.
private val DEFAULT_CENTER = LatLng(15.95, 120.45)
private const val DEFAULT_ZOOM = 9.0
private const val FOLLOW_ZOOM = 16.0

/**
 * A real map (MapLibre) with the ride drawn on top.
 *
 * @param path GPS points of the ride, oldest first.
 * @param followRider true while recording: the camera follows the last point.
 *                    false: the camera zooms to fit the whole ride.
 * @param interactive false inside scrolling screens, so the map doesn't steal the scroll.
 */
@Composable
fun RideMap(
    path: List<GeoPoint>,
    modifier: Modifier = Modifier,
    followRider: Boolean = true,
    interactive: Boolean = true,
    routeColor: Color = PadyakColors.Emerald,
) {
    // Android Studio previews can't draw MapLibre, so show a plain box there.
    if (LocalInspectionMode.current) {
        Box(modifier.background(PadyakColors.MapGround))
        return
    }

    val mapView = rememberMapViewWithLifecycle()

    AndroidView(
        factory = {
            mapView.getMapAsync { map ->
                map.uiSettings.setAllGesturesEnabled(interactive)
                map.cameraPosition = CameraPosition.Builder()
                    .target(DEFAULT_CENTER)
                    .zoom(DEFAULT_ZOOM)
                    .build()
                map.setStyle(Style.Builder().fromUri(MAP_STYLE_URL)) { style ->
                    addRouteLayers(style, routeColor)
                    drawRide(map, style, path, followRider)
                }
            }
            mapView
        },
        // Called again every time [path] changes.
        update = {
            mapView.getMapAsync { map ->
                map.style?.takeIf { it.isFullyLoaded }?.let { style -> drawRide(map, style, path, followRider) }
            }
        },
        modifier = modifier,
    )
}

/** Creates the MapView once and forwards the screen's lifecycle to it (MapLibre needs this). */
@Composable
private fun rememberMapViewWithLifecycle(): MapView {
    val context = LocalContext.current
    val mapView = remember { createMapView(context) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    DisposableEffect(lifecycle, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }
    return mapView
}

private fun createMapView(context: Context): MapView {
    MapLibre.getInstance(context) // must be called before creating a MapView
    return MapView(context).apply { onCreate(null) }
}

// ---------- Drawing ----------

private const val ROUTE_SOURCE = "route-source"
private const val ROUTE_LAYER = "route-layer"
private const val RIDER_SOURCE = "rider-source"
private const val RIDER_LAYER = "rider-layer"

/** Adds an empty route line and rider dot. [drawRide] fills them with data. */
private fun addRouteLayers(style: Style, routeColor: Color) {
    style.addSource(GeoJsonSource(ROUTE_SOURCE, FeatureCollection.fromFeatures(emptyList<Feature>())))
    style.addLayer(
        LineLayer(ROUTE_LAYER, ROUTE_SOURCE).withProperties(
            PropertyFactory.lineColor(routeColor.toArgb()),
            PropertyFactory.lineWidth(5f),
            PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
            PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
        ),
    )

    style.addSource(GeoJsonSource(RIDER_SOURCE, FeatureCollection.fromFeatures(emptyList<Feature>())))
    style.addLayer(
        CircleLayer(RIDER_LAYER, RIDER_SOURCE).withProperties(
            PropertyFactory.circleRadius(7f),
            PropertyFactory.circleColor(routeColor.toArgb()),
            PropertyFactory.circleStrokeColor(Color.White.toArgb()),
            PropertyFactory.circleStrokeWidth(3f),
        ),
    )
}

private fun drawRide(map: MapLibreMap, style: Style, path: List<GeoPoint>, followRider: Boolean) {
    if (path.isEmpty()) return

    // GeoJSON uses (longitude, latitude) order.
    val points = path.map { Point.fromLngLat(it.longitude, it.latitude) }
    if (points.size >= 2) { // a line needs at least 2 points
        style.getSourceAs<GeoJsonSource>(ROUTE_SOURCE)?.setGeoJson(LineString.fromLngLats(points))
    }
    style.getSourceAs<GeoJsonSource>(RIDER_SOURCE)?.setGeoJson(points.last())

    val last = path.last()
    when {
        followRider || path.size < 2 ->
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(last.latitude, last.longitude), FOLLOW_ZOOM))
        else -> runCatching {
            // Zoom out to show the whole ride (fails only if all points are the same spot)
            val bounds = LatLngBounds.Builder()
                .includes(path.map { LatLng(it.latitude, it.longitude) })
                .build()
            map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 60))
        }
    }
}
