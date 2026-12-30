package com.example.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.model.GeoPointData
import com.example.ui.components.AiGuideModal
import com.example.ui.components.LocalServicesSheet
import com.example.ui.components.MapBottomControls
import com.example.ui.components.MapTopOverlay
import com.example.ui.components.MarkerFormSheet
import com.example.ui.components.PlaceDetailSheet
import com.example.ui.components.SavedPlacesSheet
import com.example.ui.map.WaymarkMapView
import org.osmdroid.views.MapView

@Composable
fun MapScreen(
    viewModel: MapViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aiGuideState by viewModel.aiGuideState.collectAsStateWithLifecycle()
    val showAiGuideSheet by viewModel.showAiGuideSheet.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var requestedInitialPermission by remember { mutableStateOf(false) }

    val activeStrings = remember(uiState.selectedLanguage) {
        stringsFor(uiState.selectedLanguage)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    fun requestLocationPermissions() {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    fun handleGpsAction() {
        when (uiState.gpsStatus) {
            GpsTrackingStatus.PERMISSION_REQUIRED -> requestLocationPermissions()
            GpsTrackingStatus.PERMISSION_DENIED -> {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                runCatching { context.startActivity(intent) }
                    .onFailure { requestLocationPermissions() }
            }
            GpsTrackingStatus.SEARCHING,
            GpsTrackingStatus.TRACKING_LIVE -> viewModel.recenterOnCurrentLocation()
        }
    }

    fun currentReferencePoint(): GeoPointData {
        uiState.currentLocation?.let { loc ->
            return GeoPointData(loc.latitude, loc.longitude)
        }
        val center = mapViewRef?.mapCenter
        return if (center != null) {
            GeoPointData(center.latitude, center.longitude)
        } else {
            GeoPointData(37.7749, -122.4194)
        }
    }

    LaunchedEffect(uiState.gpsStatus) {
        if (uiState.gpsStatus == GpsTrackingStatus.PERMISSION_REQUIRED && !requestedInitialPermission) {
            requestedInitialPermission = true
            requestLocationPermissions()
        }
    }

    LaunchedEffect(uiState.snackbarEvent, activeStrings) {
        val event = uiState.snackbarEvent ?: return@LaunchedEffect
        val message = when (event.messageType) {
            SnackbarMessageType.SAVED -> activeStrings.markerSavedToast(event.placeTitle)
            SnackbarMessageType.UPDATED -> activeStrings.markerUpdatedToast(event.placeTitle)
            SnackbarMessageType.DELETED -> activeStrings.markerDeletedToast(event.placeTitle)
            SnackbarMessageType.INFO -> event.customMessage.orEmpty()
        }
        if (message.isNotEmpty()) {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = if (event.deletedPlace != null) activeStrings.actionUndo else null,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed && event.deletedPlace != null) {
                viewModel.undoDelete(event.deletedPlace)
            }
        }
        viewModel.consumeSnackbarEvent(event.id)
    }

    CompositionLocalProvider(
        LocalAppStrings provides activeStrings,
        LocalAppLanguage provides uiState.selectedLanguage,
        LocalLayoutDirection provides uiState.selectedLanguage.layoutDirection
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 72.dp, start = 12.dp, end = 12.dp)
                )
            }
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                // Full-bleed interactive map canvas
                WaymarkMapView(
                    mapStyle = uiState.mapStyle,
                    savedPlaces = uiState.filteredPlaces,
                    selectedPlaceId = uiState.selectedPlace?.id,
                    pendingDropPoint = uiState.pendingDropPoint,
                    currentLocation = uiState.currentLocation,
                    cameraTargetEvent = uiState.cameraTargetEvent,
                    onMapTapped = { lat, lon -> viewModel.onMapTapped(lat, lon) },
                    onMarkerClicked = { place -> viewModel.onMarkerSelected(place) },
                    onUserDraggedMap = { viewModel.onUserDraggedMap() },
                    onCameraTargetConsumed = { id -> viewModel.consumeCameraTargetEvent(id) },
                    onMapReady = { mapViewRef = it },
                    modifier = Modifier.fillMaxSize()
                )

                // Top floating header + category filters
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MapTopOverlay(
                        gpsStatus = uiState.gpsStatus,
                        currentLocation = uiState.currentLocation,
                        autoCenterOnGps = uiState.autoCenterOnGps,
                        mapStyle = uiState.mapStyle,
                        selectedCategory = uiState.selectedCategoryFilter,
                        onGpsPillClick = { handleGpsAction() },
                        onOpenLocalServices = { viewModel.setLocalServicesSheetVisible(true) },
                        onSelectMapStyle = { viewModel.setMapStyle(it) },
                        onSelectCategory = { viewModel.selectCategoryFilter(it) }
                    )

                    AnimatedVisibility(
                        visible = uiState.savedPlaces.isEmpty() &&
                            uiState.markerForm is MarkerFormState.Hidden &&
                            !uiState.showLocalServicesSheet,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(18.dp),
                            shadowElevation = 4.dp,
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.inverseOnSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = activeStrings.mapTapHint,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.inverseOnSurface
                                )
                            }
                        }
                    }
                }

                // Bottom floating map tools, Saved Places & Local Services dock
                MapBottomControls(
                    savedCount = uiState.savedPlaces.size,
                    gpsStatus = uiState.gpsStatus,
                    autoCenterOnGps = uiState.autoCenterOnGps,
                    hasGpsFix = uiState.currentLocation != null,
                    onOpenSavedPlaces = { viewModel.setSavedPlacesSheetVisible(true) },
                    onOpenLocalServices = { viewModel.setLocalServicesSheetVisible(true) },
                    onOpenAiGuide = { viewModel.setAiGuideSheetVisible(true) },
                    onZoomIn = { mapViewRef?.controller?.zoomIn() },
                    onZoomOut = { mapViewRef?.controller?.zoomOut() },
                    onRecenterGps = { handleGpsAction() },
                    onDropAtCurrentGps = { viewModel.dropPinAtCurrentLocation() },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = 720.dp)
                        .navigationBarsPadding()
                )
            }
        }

        // Multi-language Local Services Modal (Ride Guide, Gas Station, Car Parking, Delivery)
        if (uiState.showLocalServicesSheet) {
            val refPoint = currentReferencePoint()
            LocalServicesSheet(
                savedPlaces = uiState.savedPlaces,
                referenceLocation = refPoint,
                hasGpsFix = uiState.currentLocation != null,
                onLanguageSelected = { viewModel.setLanguage(it) },
                onPinServiceHere = { category ->
                    viewModel.pinServiceAt(category, refPoint.latitude, refPoint.longitude)
                },
                onFilterServiceOnMap = { category ->
                    viewModel.filterToCategory(category)
                },
                onOpenAiGuide = { viewModel.setAiGuideSheetVisible(true) },
                onShowMessage = { message -> viewModel.showInfoMessage(message) },
                onDismiss = { viewModel.setLocalServicesSheetVisible(false) }
            )
        }

        // Gemini AI Local Assistant Modal
        if (showAiGuideSheet) {
            AiGuideModal(
                aiState = aiGuideState,
                onAskQuestion = { question ->
                    viewModel.askAiLocalGuide(question, currentReferencePoint())
                },
                onLanguageSelected = { viewModel.setLanguage(it) },
                onClearResponse = { viewModel.clearAiGuide() },
                onDismiss = { viewModel.setAiGuideSheetVisible(false) }
            )
        }

        // Create / Edit Marker Modal Form
        if (uiState.markerForm !is MarkerFormState.Hidden) {
            MarkerFormSheet(
                formState = uiState.markerForm,
                onLanguageSelected = { viewModel.setLanguage(it) },
                onDraftDescription = { title, category, lat, lon, onReady, onError ->
                    viewModel.draftMarkerDescription(title, category, lat, lon, onReady, onError)
                },
                onDismiss = { viewModel.dismissMarkerForm() },
                onSaveNew = { title, description, category ->
                    viewModel.saveNewMarker(title, description, category)
                },
                onUpdateExisting = { title, description, category ->
                    viewModel.updateExistingMarker(title, description, category)
                }
            )
        }

        // Marker Detail Modal Sheet
        uiState.selectedPlace?.let { place ->
            PlaceDetailSheet(
                place = place,
                currentLocation = uiState.currentLocation,
                onDismiss = { viewModel.dismissSelectedPlace() },
                onEdit = { viewModel.openEditMarker(it) },
                onDelete = { viewModel.deletePlace(it) }
            )
        }

        // Saved Places List Modal Sheet
        if (uiState.showSavedPlacesSheet) {
            SavedPlacesSheet(
                allPlacesCount = uiState.savedPlaces.size,
                places = uiState.filteredPlaces,
                searchQuery = uiState.searchQuery,
                selectedCategory = uiState.selectedCategoryFilter,
                currentLocation = uiState.currentLocation,
                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                onClearFilters = { viewModel.clearFilters() },
                onSelectPlace = { viewModel.focusOnPlace(it) },
                onEditPlace = { viewModel.openEditMarker(it) },
                onDeletePlace = { viewModel.deletePlace(it) },
                onDismiss = { viewModel.setSavedPlacesSheetVisible(false) }
            )
        }
    }
}
