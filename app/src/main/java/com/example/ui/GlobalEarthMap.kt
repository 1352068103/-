package com.example.ui

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.example.game.survival.WorldGeoPoint
import com.example.game.survival.GlobalMapProjection
import com.example.game.survival.WorldChunkAddress
import com.example.game.survival.GlobalWorldGeometry
import com.example.game.survival.GlobalCountryGeometry
import com.example.game.survival.GlobalExploration
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalContext
import org.json.JSONObject

private data class EarthRing(val points: List<Pair<Double, Double>>)
private data class EarthPolygon(val outer: EarthRing, val holes: List<EarthRing>) {
    // GeoJSON geometry is immutable after loading, so unwrap once and reuse on every frame.
    val unwrappedOuter: List<Pair<Double, Double>> by lazy {
        GlobalCountryGeometry.unwrapRing(outer.points)
    }
    val alignedHoles: List<List<Pair<Double, Double>>> by lazy {
        holes.map { hole ->
            GlobalCountryGeometry.alignRingTo(
                unwrappedOuter,
                GlobalCountryGeometry.unwrapRing(hole.points)
            )
        }
    }
}
private data class EarthCountry(val name: String, val iso3: String, val polygons: List<EarthPolygon>) {
    val rings: List<EarthRing> get() = polygons.flatMap { listOf(it.outer) + it.holes }
}
private data class EarthMapData(val countries: List<EarthCountry>) {
    val rings: List<EarthRing> get() = countries.flatMap { it.rings }

    fun countryAt(point: WorldGeoPoint): EarthCountry? =
        countries.firstOrNull { country ->
            country.polygons.any { polygon ->
                GlobalCountryGeometry.containsPolygon(
                    point,
                    polygon.outer.points,
                    polygon.holes.map { it.points }
                )
            }
        }

    companion object {
        fun load(context: Context): EarthMapData {
            val json = context.assets.open("world/earth/countries-110m.geojson")
                .bufferedReader().use { it.readText() }
            val features = JSONObject(json).getJSONArray("features")
            val countries = ArrayList<EarthCountry>()
            for (featureIndex in 0 until features.length()) {
                val feature = features.getJSONObject(featureIndex)
                val properties = feature.optJSONObject("properties") ?: continue
                val name = properties.optString("name").takeIf { it.isNotBlank() } ?: continue
                val iso3 = properties.optString("ISO3166-1-Alpha-3")
                val geometry = feature.optJSONObject("geometry") ?: continue
                val type = geometry.optString("type")
                val polygons = when (type) {
                    "Polygon" -> listOf(geometry.getJSONArray("coordinates"))
                    "MultiPolygon" -> {
                        val multi = geometry.getJSONArray("coordinates")
                        (0 until multi.length()).map { multi.getJSONArray(it) }
                    }
                    else -> emptyList()
                }
                val parsedPolygons = ArrayList<EarthPolygon>()
                for (polygon in polygons) {
                    if (polygon.length() == 0) continue
                    val parsedRings = ArrayList<EarthRing>()
                    for (ringIndex in 0 until polygon.length()) {
                        val coordinates = polygon.getJSONArray(ringIndex)
                        val points = ArrayList<Pair<Double, Double>>(coordinates.length())
                        for (pointIndex in 0 until coordinates.length()) {
                            val point = coordinates.getJSONArray(pointIndex)
                            if (point.length() >= 2) points += point.getDouble(0) to point.getDouble(1)
                        }
                        if (points.size >= 3) parsedRings += EarthRing(points)
                    }
                    val outer = parsedRings.firstOrNull() ?: continue
                    parsedPolygons += EarthPolygon(outer, parsedRings.drop(1))
                }
                if (parsedPolygons.isNotEmpty()) countries += EarthCountry(name, iso3, parsedPolygons)
            }
            return EarthMapData(countries)
        }
    }
}

/**
 * Global Natural Earth overview. Coordinates remain longitude/latitude; this
 * equirectangular overview is for navigation only, not a distance ruler.
 */
@Composable
internal fun GlobalEarthMap(
    modifier: Modifier = Modifier,
    playerLocation: WorldGeoPoint? = null,
    exploredChunks: Set<WorldChunkAddress> = emptySet(),
    travelTarget: WorldGeoPoint? = null,
    onPlayerLocationSelected: (WorldGeoPoint) -> Unit = {},
    onTravelTargetSelected: (WorldGeoPoint) -> Unit = {},
    onAdvanceTravel: (Double) -> Unit = {}
) {
    val context = LocalContext.current
    val map = remember(context) { runCatching { EarthMapData.load(context) }.getOrNull() }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var selectedPoint by remember { mutableStateOf<WorldGeoPoint?>(null) }
    val exploredFogRuns = remember(exploredChunks) { GlobalExploration.fogRuns(exploredChunks) }

    Box(modifier) {
        Canvas(
            Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.pointerInput(Unit) {
                detectTransformGestures { centroid, panChange, zoomChange, _ ->
                    val nextZoom = (zoom * zoomChange).coerceIn(1f, 12f)
                    val ratio = nextZoom / zoom
                    val proposed = (pan - centroid) * ratio + centroid + panChange
                    val clamped = GlobalMapProjection.clampPan(
                        size.width.toDouble(), size.height.toDouble(), nextZoom.toDouble(),
                        proposed.x.toDouble(), proposed.y.toDouble()
                    )
                    pan = Offset(clamped.first.toFloat(), clamped.second.toFloat())
                    zoom = nextZoom
                }
            }.pointerInput(zoom, pan) {
                detectTapGestures { tap ->
                    selectedPoint = GlobalMapProjection.screenToGeo(
                        tap.x.toDouble(), tap.y.toDouble(),
                        size.width.toDouble(), size.height.toDouble(),
                        zoom.toDouble(), pan.x.toDouble(), pan.y.toDouble()
                    )
                }
            }
        ) {
            drawRect(Color(0xFF173B55))
            val data = map ?: return@Canvas
            val mapWidth = size.width
            val mapHeight = size.height
            val worldWidth = minOf(mapWidth, mapHeight * 2f)
            val worldHeight = worldWidth / 2f
            val worldLeft = (mapWidth - worldWidth) / 2f
            val worldTop = (mapHeight - worldHeight) / 2f
            withTransform({
                translate(left = worldLeft + pan.x, top = worldTop + pan.y)
                scale(scaleX = zoom, scaleY = zoom, pivot = Offset.Zero)
            }) {
                // Subtle graticule, drawn in geographic coordinates.
                for (longitude in -180..180 step 30) {
                    val x = (longitude + 180.0).toFloat() / 360f * worldWidth
                    drawLine(Color(0x334D91A5), Offset(x, 0f), Offset(x, worldHeight), 1f)
                }
                for (latitude in -60..60 step 30) {
                    val y = (90.0 - latitude).toFloat() / 180f * worldHeight
                    drawLine(Color(0x334D91A5), Offset(0f, y), Offset(worldWidth, y), 1f)
                }
                // Keep each polygon intact across the antimeridian. Rings are unwrapped
                // before projection, holes use even-odd filling, and shifted copies let
                // seam-crossing islands appear at both edges of the world map.
                clipRect(0f, 0f, worldWidth, worldHeight) {
                    data.countries.forEach { country ->
                        country.polygons.forEach { polygon ->
                            val path = Path().apply { fillType = PathFillType.EvenOdd }
                            (listOf(polygon.unwrappedOuter) + polygon.alignedHoles).forEach { points ->
                                points.forEachIndexed { index, point ->
                                    val x = ((point.first + 180.0) / 360.0 * worldWidth).toFloat()
                                    val y = ((90.0 - point.second) / 180.0 * worldHeight).toFloat()
                                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                path.close()
                            }
                            listOf(-worldWidth, 0f, worldWidth).forEach { offset ->
                                withTransform({ translate(left = offset, top = 0f) }) {
                                    drawPath(path, Color(0xFF78966A))
                                    drawPath(path, Color(0xFFB6C69A), style = Stroke(width = 0.65f))
                                }
                            }
                        }
                    }
                }
                // The global fog is a true geographic overlay. Clear only explored
                // chunk runs from an offscreen layer, keeping the mask aligned at every zoom.
                if (playerLocation != null) {
                    drawRect(Color(0xE6000812))
                    // Convert the screen viewport back to geographic chunk bands.
                    // Only runs intersecting this rectangle are visited at this zoom/pan.
                    val viewportLeft = ((-worldLeft - pan.x) / zoom / worldWidth).coerceIn(0f, 1f)
                    val viewportRight = ((size.width - worldLeft - pan.x) / zoom / worldWidth).coerceIn(0f, 1f)
                    val viewportTop = ((-worldTop - pan.y) / zoom / worldHeight).coerceIn(0f, 1f)
                    val viewportBottom = ((size.height - worldTop - pan.y) / zoom / worldHeight).coerceIn(0f, 1f)
                    val minLongitudeBand = (viewportLeft * WorldChunkAddress.LONGITUDE_BANDS)
                        .toInt().coerceIn(0, WorldChunkAddress.LONGITUDE_BANDS - 1)
                    val maxLongitudeBand = (viewportRight * WorldChunkAddress.LONGITUDE_BANDS)
                        .toInt().coerceIn(0, WorldChunkAddress.LONGITUDE_BANDS - 1)
                    val minLatitudeBand = (WorldChunkAddress.LATITUDE_BANDS -
                        (viewportBottom * WorldChunkAddress.LATITUDE_BANDS).toInt() - 1)
                        .coerceIn(0, WorldChunkAddress.LATITUDE_BANDS - 1)
                    val maxLatitudeBand = (WorldChunkAddress.LATITUDE_BANDS -
                        (viewportTop * WorldChunkAddress.LATITUDE_BANDS).toInt() - 1)
                        .coerceIn(0, WorldChunkAddress.LATITUDE_BANDS - 1)
                    val visibleFogRuns = GlobalExploration.visibleFogRuns(
                        exploredFogRuns,
                        minLatitudeBand,
                        maxLatitudeBand,
                        minLongitudeBand,
                        maxLongitudeBand
                    )
                    visibleFogRuns.forEach { run ->
                        val left = worldWidth * run.startLongitudeBand / WorldChunkAddress.LONGITUDE_BANDS
                        val right = worldWidth * (run.endLongitudeBand + 1) / WorldChunkAddress.LONGITUDE_BANDS
                        val top = worldHeight * (WorldChunkAddress.LATITUDE_BANDS - run.latitudeBand - 1) /
                            WorldChunkAddress.LATITUDE_BANDS
                        val bottom = worldHeight * (WorldChunkAddress.LATITUDE_BANDS - run.latitudeBand) /
                            WorldChunkAddress.LATITUDE_BANDS
                        drawRect(
                            color = Color.Transparent,
                            topLeft = Offset(left, top),
                            size = androidx.compose.ui.geometry.Size(right - left, bottom - top),
                            blendMode = BlendMode.Clear
                        )
                    }
                }
            }
            if (playerLocation != null && travelTarget != null) {
                val distance = GlobalWorldGeometry.distanceMeters(playerLocation, travelTarget)
                val routePath = Path()
                for (step in 0..48) {
                    val point = GlobalWorldGeometry.moveToward(playerLocation, travelTarget, distance * step / 48.0)
                    val screen = GlobalMapProjection.geoToScreen(
                        point, size.width.toDouble(), size.height.toDouble(),
                        zoom.toDouble(), pan.x.toDouble(), pan.y.toDouble()
                    ) ?: continue
                    if (step == 0) routePath.moveTo(screen.first.toFloat(), screen.second.toFloat())
                    else routePath.lineTo(screen.first.toFloat(), screen.second.toFloat())
                }
                drawPath(routePath, Color(0xFFFFC857), style = Stroke(width = 2.5f))
                GlobalMapProjection.geoToScreen(
                    travelTarget, size.width.toDouble(), size.height.toDouble(),
                    zoom.toDouble(), pan.x.toDouble(), pan.y.toDouble()
                )?.let { position ->
                    drawCircle(Color(0xFFFF7043), radius = 8f, center = Offset(position.first.toFloat(), position.second.toFloat()))
                    drawCircle(Color.White, radius = 8f, center = Offset(position.first.toFloat(), position.second.toFloat()), style = Stroke(width = 2f))
                }
            }
            playerLocation?.let { point ->
                GlobalMapProjection.geoToScreen(
                    point, size.width.toDouble(), size.height.toDouble(),
                    zoom.toDouble(), pan.x.toDouble(), pan.y.toDouble()
                )?.let { position ->
                    drawCircle(Color(0xFFFFD54F), radius = 7f, center = Offset(position.first.toFloat(), position.second.toFloat()))
                    drawCircle(Color(0xFF352719), radius = 7f, center = Offset(position.first.toFloat(), position.second.toFloat()), style = Stroke(width = 2f))
                }
            }
            selectedPoint?.let { point ->
                GlobalMapProjection.geoToScreen(
                    point, size.width.toDouble(), size.height.toDouble(),
                    zoom.toDouble(), pan.x.toDouble(), pan.y.toDouble()
                )?.let { position ->
                    drawCircle(Color(0xFF80DEEA), radius = 6f, center = Offset(position.first.toFloat(), position.second.toFloat()))
                    drawCircle(Color.White, radius = 6f, center = Offset(position.first.toFloat(), position.second.toFloat()), style = Stroke(width = 2f))
                }
            }
        }
        Row(
            modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).padding(8.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
        ) {
            if (playerLocation != null) {
                val currentCountry = map?.countryAt(playerLocation)
                Text(
                    text = "当前位置：" + (currentCountry?.name ?: "海域 / 未识别区域"),
                    color = Color(0xFFE2F0F2)
                )
            }
            if (playerLocation != null && travelTarget != null) {
                val remainingKm = GlobalWorldGeometry.distanceMeters(playerLocation, travelTarget) / 1_000.0
                Text("剩余 %.1f km".format(remainingKm), color = Color.White)
                Button(
                    onClick = { onAdvanceTravel(1_000.0) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xCC526B45))
                ) { Text("徒步 1 km") }
            }
            Button(
                onClick = { zoom = 1f; pan = Offset.Zero },
                shape = RoundedCornerShape(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xCC243C43))
            ) { Text("重置视角") }
        }
        selectedPoint?.let { point ->
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter).padding(8.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
            ) {
                val country = map?.countryAt(point)
                Text(
                    text = "经度 " + "%.4f".format(point.longitude) + "°  纬度 " + "%.4f".format(point.latitude) + "°",
                    color = Color.White
                )
                Text(
                    text = country?.let { "所在国家/地区：${it.name} (${it.iso3})" } ?: "所在区域：海洋 / 未识别区域",
                    color = Color(0xFFD8E8E8)
                )
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { onPlayerLocationSelected(point); selectedPoint = null }) {
                        Text("设为玩家位置")
                    }
                    Button(
                        onClick = { onTravelTargetSelected(point); selectedPoint = null },
                        enabled = playerLocation != null
                    ) { Text("设为旅行目的地") }
                }
            }
        }
    }
}
