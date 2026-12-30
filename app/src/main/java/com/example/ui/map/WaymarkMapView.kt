package com.example.ui.map

import android.annotation.SuppressLint
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.graphics.Rect
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.GeoPointData
import com.example.model.GpsLocation
import com.example.model.MapTileStyle
import com.example.model.SavedPlace
import com.example.ui.CameraTargetEvent
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Overlay
import java.io.File
import kotlin.math.hypot

private val CartoVoyagerSource: OnlineTileSourceBase = XYTileSource(
    "CartoVoyager",
    0,
    19,
    256,
    ".png",
    arrayOf(
        "https://a.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://b.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://c.basemaps.cartocdn.com/rastertiles/voyager/"
    ),
    "© OpenStreetMap contributors © CARTO"
)

private val CartoDarkMatterSource: OnlineTileSourceBase = XYTileSource(
    "CartoDarkMatter",
    0,
    19,
    256,
    ".png",
    arrayOf(
        "https://a.basemaps.cartocdn.com/dark_all/",
        "https://b.basemaps.cartocdn.com/dark_all/",
        "https://c.basemaps.cartocdn.com/dark_all/"
    ),
    "© OpenStreetMap contributors © CARTO"
)

private val OpenTopoSource: OnlineTileSourceBase = XYTileSource(
    "OpenTopoMap",
    0,
    17,
    256,
    ".png",
    arrayOf(
        "https://a.tile.opentopomap.org/",
        "https://b.tile.opentopomap.org/",
        "https://c.tile.opentopomap.org/"
    ),
    "© OpenStreetMap contributors, SRTM | Map style: © OpenTopoMap"
)

private fun tileSourceFor(style: MapTileStyle): OnlineTileSourceBase = when (style) {
    MapTileStyle.VOYAGER -> CartoVoyagerSource
    MapTileStyle.TOPO -> OpenTopoSource
    MapTileStyle.DARK -> CartoDarkMatterSource
}

/**
 * Lightweight custom osmdroid [Overlay] that renders the live GPS accuracy halo,
 * live user location dot, saved category pins, and pending dropped pin directly
 * on the [Canvas] without touching `Marker`/`Polygon` `InfoWindow` repositories.
 * This eliminates `MapViewRepository.getDefault*InfoWindow()` NullPointerExceptions
 * across recompositions and lifecycle changes.
 */
private class WaymarkDataOverlay(
    private val onMarkerClicked: (SavedPlace) -> Unit
) : Overlay() {

    var currentLocation: GpsLocation? = null
    var savedPlaces: List<SavedPlace> = emptyList()
    var selectedPlaceId: Long? = null
    var pendingDropPoint: GeoPointData? = null

    private val screenPoint = Point()
    private val edgePoint = Point()
    private val drawBounds = Rect()

    private val accuracyFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(34, 12, 103, 160)
        style = Paint.Style.FILL
    }
    private val accuracyStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(120, 12, 103, 160)
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }

    override fun draw(canvas: Canvas, mapView: MapView, shadow: Boolean) {
        if (shadow) return
        val projection = mapView.projection ?: return
        val context = mapView.context

        // 1. Live GPS accuracy circle + user location marker
        currentLocation?.let { loc ->
            val userGeo = GeoPoint(loc.latitude, loc.longitude)
            projection.toPixels(userGeo, screenPoint)

            val clampedAccuracy = loc.accuracyMeters.toDouble().coerceIn(5.0, 2000.0)
            val eastEdge = userGeo.destinationPoint(clampedAccuracy, 90.0)
            projection.toPixels(eastEdge, edgePoint)
            val radiusPx = hypot(
                (edgePoint.x - screenPoint.x).toDouble(),
                (edgePoint.y - screenPoint.y).toDouble()
            ).toFloat().coerceAtLeast(18f)

            canvas.drawCircle(screenPoint.x.toFloat(), screenPoint.y.toFloat(), radiusPx, accuracyFillPaint)
            canvas.drawCircle(screenPoint.x.toFloat(), screenPoint.y.toFloat(), radiusPx, accuracyStrokePaint)

            val userDrawable = MarkerDrawables.getUserGpsMarker(context)
            val halfW = userDrawable.intrinsicWidth / 2
            val halfH = userDrawable.intrinsicHeight / 2
            drawBounds.set(
                screenPoint.x - halfW,
                screenPoint.y - halfH,
                screenPoint.x + halfW,
                screenPoint.y + halfH
            )
            userDrawable.bounds = drawBounds
            userDrawable.draw(canvas)
        }

        // 2. Non-selected saved custom markers first, selected marker on top
        var selectedPlace: SavedPlace? = null
        savedPlaces.forEach { place ->
            if (place.id == selectedPlaceId) {
                selectedPlace = place
            } else {
                drawPin(canvas, mapView, place, selected = false)
            }
        }
        selectedPlace?.let { drawPin(canvas, mapView, it, selected = true) }

        // 3. Pending dropped pin while create modal is open
        pendingDropPoint?.let { pending ->
            projection.toPixels(GeoPoint(pending.latitude, pending.longitude), screenPoint)
            val pendingDrawable = MarkerDrawables.getPendingDropPin(context)
            val halfW = pendingDrawable.intrinsicWidth / 2
            val h = pendingDrawable.intrinsicHeight
            drawBounds.set(
                screenPoint.x - halfW,
                screenPoint.y - h,
                screenPoint.x + halfW,
                screenPoint.y
            )
            pendingDrawable.bounds = drawBounds
            pendingDrawable.draw(canvas)
        }
    }

    private fun drawPin(
        canvas: Canvas,
        mapView: MapView,
        place: SavedPlace,
        selected: Boolean
    ) {
        val projection = mapView.projection ?: return
        projection.toPixels(GeoPoint(place.latitude, place.longitude), screenPoint)
        val drawable = MarkerDrawables.getCategoryPin(
            mapView.context,
            place.category,
            selected = selected
        )
        val halfW = drawable.intrinsicWidth / 2
        val h = drawable.intrinsicHeight
        drawBounds.set(
            screenPoint.x - halfW,
            screenPoint.y - h,
            screenPoint.x + halfW,
            screenPoint.y
        )
        drawable.bounds = drawBounds
        drawable.draw(canvas)
    }

    override fun onSingleTapConfirmed(e: MotionEvent, mapView: MapView): Boolean {
        val projection = mapView.projection ?: return false
        val density = mapView.context.resources.displayMetrics.density
        val minHitRadiusPx = 24f * density // 48dp minimum interactive touch target
        val tapX = e.x
        val tapY = e.y

        // Check selected marker first, then reverse z-order so topmost pin wins
        val ordered = buildList {
            savedPlaces.firstOrNull { it.id == selectedPlaceId }?.let { add(it) }
            savedPlaces.asReversed().forEach { place ->
                if (place.id != selectedPlaceId) add(place)
            }
        }

        for (place in ordered) {
            projection.toPixels(GeoPoint(place.latitude, place.longitude), screenPoint)
            val isSelected = place.id == selectedPlaceId
            val pinDrawable = MarkerDrawables.getCategoryPin(
                mapView.context,
                place.category,
                selected = isSelected
            )
            val halfW = maxOf(pinDrawable.intrinsicWidth / 2f, minHitRadiusPx)
            val pinHeight = maxOf(pinDrawable.intrinsicHeight.toFloat(), minHitRadiusPx * 2f)
            val left = screenPoint.x - halfW
            val right = screenPoint.x + halfW
            val top = screenPoint.y - pinHeight
            val bottom = screenPoint.y + (8f * density)

            if (tapX in left..right && tapY in top..bottom) {
                onMarkerClicked(place)
                return true
            }
        }
        return false
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
fun WaymarkMapView(
    mapStyle: MapTileStyle,
    savedPlaces: List<SavedPlace>,
    selectedPlaceId: Long?,
    pendingDropPoint: GeoPointData?,
    currentLocation: GpsLocation?,
    cameraTargetEvent: CameraTargetEvent?,
    onMapTapped: (Double, Double) -> Unit,
    onMarkerClicked: (SavedPlace) -> Unit,
    onUserDraggedMap: () -> Unit,
    onCameraTargetConsumed: (Long) -> Unit,
    onMapReady: (MapView) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentOnMapTapped by rememberUpdatedState(onMapTapped)
    val currentOnMarkerClicked by rememberUpdatedState(onMarkerClicked)
    val currentOnUserDraggedMap by rememberUpdatedState(onUserDraggedMap)
    val currentOnCameraTargetConsumed by rememberUpdatedState(onCameraTargetConsumed)

    // Ensure osmdroid uses app-private cache directory (zero storage permissions)
    remember(context) {
        val cfg = Configuration.getInstance()
        cfg.userAgentValue = "WaymarkAndroidApp/1.0 (${context.packageName})"
        val osmdroidBase = File(context.cacheDir, "osmdroid").apply { mkdirs() }
        val osmdroidTiles = File(osmdroidBase, "tiles").apply { mkdirs() }
        cfg.osmdroidBasePath = osmdroidBase
        cfg.osmdroidTileCache = osmdroidTiles
        cfg.isMapViewHardwareAccelerated = true
        true
    }

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var lastAppliedStyle by remember { mutableStateOf<MapTileStyle?>(null) }

    val mapEventsOverlay = remember {
        MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                if (p != null) {
                    currentOnMapTapped(p.latitude, p.longitude)
                    return true
                }
                return false
            }

            override fun longPressHelper(p: GeoPoint?): Boolean {
                if (p != null) {
                    currentOnMapTapped(p.latitude, p.longitude)
                    return true
                }
                return false
            }
        })
    }

    val dataOverlay = remember {
        WaymarkDataOverlay(onMarkerClicked = { place -> currentOnMarkerClicked(place) })
    }

    DisposableEffect(lifecycleOwner, mapViewRef) {
        val mapView = mapViewRef ?: return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(cameraTargetEvent, mapViewRef) {
        val event = cameraTargetEvent ?: return@LaunchedEffect
        val mapView = mapViewRef ?: return@LaunchedEffect
        val target = GeoPoint(event.latitude, event.longitude)
        if (event.zoom > 0.0) {
            mapView.controller.animateTo(target, event.zoom, 600L)
        } else {
            mapView.controller.animateTo(target, mapView.zoomLevelDouble, 450L)
        }
        currentOnCameraTargetConsumed(event.id)
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(tileSourceFor(mapStyle))
                lastAppliedStyle = mapStyle
                setMultiTouchControls(true)
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                minZoomLevel = 2.5
                maxZoomLevel = 19.5
                isTilesScaledToDpi = true
                isHorizontalMapRepetitionEnabled = true
                isVerticalMapRepetitionEnabled = false

                // Default readable city-scale center before first GPS fix arrives
                controller.setZoom(13.5)
                controller.setCenter(GeoPoint(37.7749, -122.4194))

                // Detect user pan gestures so GPS auto-centering pauses politely
                var downX = 0f
                var downY = 0f
                setOnTouchListener { _, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            downX = event.x
                            downY = event.y
                        }
                        MotionEvent.ACTION_MOVE -> {
                            val dx = event.x - downX
                            val dy = event.y - downY
                            if (dx * dx + dy * dy > 196f) {
                                currentOnUserDraggedMap()
                            }
                        }
                    }
                    false
                }

                // Order: events overlay underneath, data overlay on top so marker taps win
                overlays.add(mapEventsOverlay)
                overlays.add(dataOverlay)
                onResume()
                mapViewRef = this
                onMapReady(this)
            }
        },
        update = { mapView ->
            // Switch tile style only when changed
            if (lastAppliedStyle != mapStyle) {
                val source = runCatching { tileSourceFor(mapStyle) }
                    .getOrDefault(TileSourceFactory.MAPNIK)
                mapView.setTileSource(source)
                lastAppliedStyle = mapStyle
            }

            // Update overlay state in place without clearing/detaching overlays
            dataOverlay.currentLocation = currentLocation
            dataOverlay.savedPlaces = savedPlaces
            dataOverlay.selectedPlaceId = selectedPlaceId
            dataOverlay.pendingDropPoint = pendingDropPoint
            mapView.invalidate()
        },
        onRelease = { mapView ->
            mapView.onPause()
            mapView.onDetach()
            if (mapViewRef === mapView) {
                mapViewRef = null
            }
        }
    )
}
