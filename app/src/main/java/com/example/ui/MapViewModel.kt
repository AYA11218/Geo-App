package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiGuideUiState
import com.example.ai.LocalGuideAiService
import com.example.data.SavedPlaceRepository
import com.example.data.WaymarkDatabase
import com.example.i18n.AppLanguage
import com.example.i18n.LanguagePreferences
import com.example.location.LocationTracker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import com.example.model.GeoPointData
import com.example.model.GpsLocation
import com.example.model.MapTileStyle
import com.example.model.PlaceCategory
import com.example.model.SavedPlace
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface MarkerFormState {
    data object Hidden : MarkerFormState

    data class Create(
        val latitude: Double,
        val longitude: Double,
        val initialCategory: PlaceCategory = PlaceCategory.LANDMARK
    ) : MarkerFormState

    data class Edit(
        val existing: SavedPlace
    ) : MarkerFormState
}

enum class GpsTrackingStatus {
    PERMISSION_REQUIRED,
    SEARCHING,
    TRACKING_LIVE,
    PERMISSION_DENIED
}

data class CameraTargetEvent(
    val id: Long,
    val latitude: Double,
    val longitude: Double,
    val zoom: Double
)

data class MapUiState(
    val savedPlaces: List<SavedPlace> = emptyList(),
    val filteredPlaces: List<SavedPlace> = emptyList(),
    val selectedCategoryFilter: PlaceCategory? = null,
    val searchQuery: String = "",
    val currentLocation: GpsLocation? = null,
    val gpsStatus: GpsTrackingStatus = GpsTrackingStatus.PERMISSION_REQUIRED,
    val autoCenterOnGps: Boolean = true,
    val mapStyle: MapTileStyle = MapTileStyle.VOYAGER,
    val pendingDropPoint: GeoPointData? = null,
    val markerForm: MarkerFormState = MarkerFormState.Hidden,
    val selectedPlace: SavedPlace? = null,
    val showSavedPlacesSheet: Boolean = false,
    val showLocalServicesSheet: Boolean = false,
    val selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    val cameraTargetEvent: CameraTargetEvent? = null,
    val snackbarEvent: SnackbarEvent? = null
)

data class SnackbarEvent(
    val id: Long,
    val messageType: SnackbarMessageType,
    val placeTitle: String,
    val deletedPlace: SavedPlace? = null,
    val customMessage: String? = null
)

enum class SnackbarMessageType {
    SAVED,
    UPDATED,
    DELETED,
    INFO
}

class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SavedPlaceRepository(
        WaymarkDatabase.getInstance(application).savedPlaceDao()
    )
    private val locationTracker = LocationTracker(application)
    private val languagePreferences = LanguagePreferences(application)
    private val aiService = LocalGuideAiService()

    private val _aiGuideState = MutableStateFlow<AiGuideUiState>(AiGuideUiState.Idle)
    val aiGuideState: StateFlow<AiGuideUiState> = _aiGuideState.asStateFlow()

    private val _showAiGuideSheet = MutableStateFlow(false)
    val showAiGuideSheet: StateFlow<Boolean> = _showAiGuideSheet.asStateFlow()

    private var aiJob: Job? = null

    private val _selectedCategoryFilter = MutableStateFlow<PlaceCategory?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _currentLocation = MutableStateFlow<GpsLocation?>(null)
    private val _gpsStatus = MutableStateFlow(
        if (locationTracker.hasLocationPermission()) {
            GpsTrackingStatus.SEARCHING
        } else {
            GpsTrackingStatus.PERMISSION_REQUIRED
        }
    )
    private val _autoCenterOnGps = MutableStateFlow(true)
    private val _mapStyle = MutableStateFlow(MapTileStyle.VOYAGER)
    private val _pendingDropPoint = MutableStateFlow<GeoPointData?>(null)
    private val _markerForm = MutableStateFlow<MarkerFormState>(MarkerFormState.Hidden)
    private val _selectedPlace = MutableStateFlow<SavedPlace?>(null)
    private val _showSavedPlacesSheet = MutableStateFlow(false)
    private val _showLocalServicesSheet = MutableStateFlow(false)
    private val _selectedLanguage = MutableStateFlow(languagePreferences.loadLanguage())
    private val _cameraTargetEvent = MutableStateFlow<CameraTargetEvent?>(null)
    private val _snackbarEvent = MutableStateFlow<SnackbarEvent?>(null)

    private var locationJob: Job? = null
    private var hasAutoCenteredOnce = false
    private var eventCounter = 0L

    private val savedPlacesFlow = repository.savedPlaces

    private data class OverlayState(
        val currentLocation: GpsLocation?,
        val gpsStatus: GpsTrackingStatus,
        val autoCenterOnGps: Boolean,
        val mapStyle: MapTileStyle,
        val pendingDropPoint: GeoPointData?,
        val markerForm: MarkerFormState,
        val selectedPlace: SavedPlace?,
        val showSavedPlacesSheet: Boolean,
        val cameraTargetEvent: CameraTargetEvent?,
        val snackbarEvent: SnackbarEvent?
    )

    private val overlayFlow = combine(
        combine(_currentLocation, _gpsStatus, _autoCenterOnGps, _mapStyle, _pendingDropPoint) { a, b, c, d, e ->
            arrayOf<Any?>(a, b, c, d, e)
        },
        combine(_markerForm, _selectedPlace, _showSavedPlacesSheet, _cameraTargetEvent, _snackbarEvent) { f, g, h, i, j ->
            arrayOf<Any?>(f, g, h, i, j)
        }
    ) { first, second ->
        OverlayState(
            currentLocation = first[0] as GpsLocation?,
            gpsStatus = first[1] as GpsTrackingStatus,
            autoCenterOnGps = first[2] as Boolean,
            mapStyle = first[3] as MapTileStyle,
            pendingDropPoint = first[4] as GeoPointData?,
            markerForm = second[0] as MarkerFormState,
            selectedPlace = second[1] as SavedPlace?,
            showSavedPlacesSheet = second[2] as Boolean,
            cameraTargetEvent = second[3] as CameraTargetEvent?,
            snackbarEvent = second[4] as SnackbarEvent?
        )
    }

    private val modalVisibilityFlow = combine(
        _showSavedPlacesSheet,
        _showLocalServicesSheet,
        _selectedLanguage
    ) { savedSheet, servicesSheet, lang ->
        Triple(savedSheet, servicesSheet, lang)
    }

    val uiState: StateFlow<MapUiState> = combine(
        savedPlacesFlow,
        _selectedCategoryFilter,
        _searchQuery,
        overlayFlow,
        modalVisibilityFlow
    ) { places, categoryFilter, query, overlay, modalState ->
        val trimmedQuery = query.trim()
        val filtered = places.filter { place ->
            val matchesCategory = categoryFilter == null || place.category == categoryFilter
            val matchesQuery = trimmedQuery.isEmpty() ||
                place.title.contains(trimmedQuery, ignoreCase = true) ||
                place.description.contains(trimmedQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }
        MapUiState(
            savedPlaces = places,
            filteredPlaces = filtered,
            selectedCategoryFilter = categoryFilter,
            searchQuery = query,
            currentLocation = overlay.currentLocation,
            gpsStatus = overlay.gpsStatus,
            autoCenterOnGps = overlay.autoCenterOnGps,
            mapStyle = overlay.mapStyle,
            pendingDropPoint = overlay.pendingDropPoint,
            markerForm = overlay.markerForm,
            selectedPlace = overlay.selectedPlace,
            showSavedPlacesSheet = modalState.first,
            showLocalServicesSheet = modalState.second,
            selectedLanguage = modalState.third,
            cameraTargetEvent = overlay.cameraTargetEvent,
            snackbarEvent = overlay.snackbarEvent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MapUiState(selectedLanguage = _selectedLanguage.value)
    )

    init {
        if (locationTracker.hasLocationPermission()) {
            startLocationTracking()
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted || locationTracker.hasLocationPermission()) {
            startLocationTracking()
        } else {
            locationJob?.cancel()
            _gpsStatus.value = GpsTrackingStatus.PERMISSION_DENIED
        }
    }

    fun startLocationTracking() {
        if (!locationTracker.hasLocationPermission()) {
            _gpsStatus.value = GpsTrackingStatus.PERMISSION_REQUIRED
            return
        }
        if (locationJob?.isActive == true) {
            _currentLocation.value?.let { loc ->
                _autoCenterOnGps.value = true
                emitCameraTarget(loc.latitude, loc.longitude, zoom = 16.0)
            }
            return
        }
        _gpsStatus.value = GpsTrackingStatus.SEARCHING
        locationJob = viewModelScope.launch {
            locationTracker.observeLocationUpdates().collect { location ->
                _currentLocation.value = location
                _gpsStatus.value = GpsTrackingStatus.TRACKING_LIVE
                if (_autoCenterOnGps.value || !hasAutoCenteredOnce) {
                    val zoom = if (!hasAutoCenteredOnce) 15.8 else 0.0
                    hasAutoCenteredOnce = true
                    emitCameraTarget(location.latitude, location.longitude, zoom = zoom)
                }
            }
        }
    }

    fun onUserDraggedMap() {
        if (_autoCenterOnGps.value) {
            _autoCenterOnGps.value = false
        }
    }

    fun recenterOnCurrentLocation() {
        if (!locationTracker.hasLocationPermission()) {
            _gpsStatus.value = GpsTrackingStatus.PERMISSION_REQUIRED
            return
        }
        _autoCenterOnGps.value = true
        val loc = _currentLocation.value
        if (loc != null) {
            emitCameraTarget(loc.latitude, loc.longitude, zoom = 16.0)
        } else {
            startLocationTracking()
        }
    }

    fun onMapTapped(
        latitude: Double,
        longitude: Double,
        initialCategory: PlaceCategory = PlaceCategory.LANDMARK
    ) {
        _selectedPlace.value = null
        _showSavedPlacesSheet.value = false
        _showLocalServicesSheet.value = false
        _pendingDropPoint.value = GeoPointData(latitude, longitude)
        _markerForm.value = MarkerFormState.Create(latitude, longitude, initialCategory)
    }

    fun dropPinAtCurrentLocation() {
        val loc = _currentLocation.value ?: return
        onMapTapped(loc.latitude, loc.longitude)
    }

    fun pinServiceAt(category: PlaceCategory, latitude: Double, longitude: Double) {
        onMapTapped(latitude, longitude, initialCategory = category)
    }

    fun filterToCategory(category: PlaceCategory) {
        _showLocalServicesSheet.value = false
        _selectedCategoryFilter.value = category
    }

    fun setLocalServicesSheetVisible(visible: Boolean) {
        _showLocalServicesSheet.value = visible
    }

    fun setAiGuideSheetVisible(visible: Boolean) {
        if (visible) {
            _showLocalServicesSheet.value = false
            _showSavedPlacesSheet.value = false
        }
        _showAiGuideSheet.value = visible
    }

    fun clearAiGuide() {
        aiJob?.cancel()
        _aiGuideState.value = AiGuideUiState.Idle
    }

    fun askAiLocalGuide(question: String, referencePoint: GeoPointData?) {
        val clean = question.trim()
        if (clean.isEmpty()) return
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _aiGuideState.value = AiGuideUiState.Loading
            try {
                val finalText = aiService.streamLocalGuideAnswer(
                    question = clean,
                    language = _selectedLanguage.value,
                    referencePoint = referencePoint,
                    savedPlacesCount = uiState.value.savedPlaces.size,
                    onChunk = { accumulated ->
                        _aiGuideState.value = AiGuideUiState.Streaming(accumulated)
                    }
                )
                if (finalText.isNotBlank()) {
                    _aiGuideState.value = AiGuideUiState.Success(finalText)
                } else {
                    _aiGuideState.value = AiGuideUiState.Error("Gemini returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("MapViewModel", "Gemini request timed out", e)
                _aiGuideState.value = AiGuideUiState.Error("Request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MapViewModel", "Gemini local guide request failed", e)
                _aiGuideState.value = AiGuideUiState.Error(
                    e.localizedMessage ?: "Failed to generate response."
                )
            }
        }
    }

    fun draftMarkerDescription(
        title: String,
        category: PlaceCategory,
        latitude: Double,
        longitude: Double,
        onDraftReady: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        viewModelScope.launch {
            try {
                val draft = aiService.draftMarkerDescription(
                    title = cleanTitle,
                    category = category,
                    latitude = latitude,
                    longitude = longitude,
                    language = _selectedLanguage.value
                )
                if (draft.isNotBlank()) {
                    onDraftReady(draft)
                } else {
                    onError("Gemini returned an empty note.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("MapViewModel", "Gemini draft timed out", e)
                onError("Draft timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MapViewModel", "Gemini draft failed", e)
                onError(e.localizedMessage ?: "Failed to draft note.")
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        _selectedLanguage.value = language
        languagePreferences.saveLanguage(language)
    }

    fun showInfoMessage(message: String) {
        eventCounter += 1L
        _snackbarEvent.value = SnackbarEvent(
            id = eventCounter,
            messageType = SnackbarMessageType.INFO,
            placeTitle = "",
            customMessage = message
        )
    }

    fun dismissMarkerForm() {
        _markerForm.value = MarkerFormState.Hidden
        _pendingDropPoint.value = null
    }

    fun saveNewMarker(title: String, description: String, category: PlaceCategory) {
        val form = _markerForm.value as? MarkerFormState.Create ?: return
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        val place = SavedPlace(
            title = cleanTitle,
            description = description.trim(),
            category = category,
            latitude = form.latitude,
            longitude = form.longitude,
            createdAtMillis = System.currentTimeMillis()
        )
        _markerForm.value = MarkerFormState.Hidden
        _pendingDropPoint.value = null

        viewModelScope.launch {
            repository.savePlace(place)
            emitSnackbar(SnackbarMessageType.SAVED, cleanTitle)
        }
    }

    fun openEditMarker(place: SavedPlace) {
        _selectedPlace.value = null
        _showSavedPlacesSheet.value = false
        _pendingDropPoint.value = null
        _markerForm.value = MarkerFormState.Edit(place)
    }

    fun updateExistingMarker(title: String, description: String, category: PlaceCategory) {
        val form = _markerForm.value as? MarkerFormState.Edit ?: return
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        val updated = form.existing.copy(
            title = cleanTitle,
            description = description.trim(),
            category = category
        )
        _markerForm.value = MarkerFormState.Hidden

        viewModelScope.launch {
            repository.updatePlace(updated)
            emitSnackbar(SnackbarMessageType.UPDATED, cleanTitle)
        }
    }

    fun deletePlace(place: SavedPlace) {
        _selectedPlace.value = null
        viewModelScope.launch {
            repository.deletePlace(place.id)
            emitSnackbar(SnackbarMessageType.DELETED, place.title, deletedPlace = place)
        }
    }

    fun undoDelete(place: SavedPlace) {
        viewModelScope.launch {
            repository.savePlace(place.copy(id = 0L))
        }
    }

    fun onMarkerSelected(place: SavedPlace) {
        _pendingDropPoint.value = null
        _markerForm.value = MarkerFormState.Hidden
        _selectedPlace.value = place
    }

    fun dismissSelectedPlace() {
        _selectedPlace.value = null
    }

    fun focusOnPlace(place: SavedPlace) {
        _showSavedPlacesSheet.value = false
        _autoCenterOnGps.value = false
        emitCameraTarget(place.latitude, place.longitude, zoom = 16.5)
        _selectedPlace.value = place
    }

    fun selectCategoryFilter(category: PlaceCategory?) {
        _selectedCategoryFilter.update { current ->
            if (current == category) null else category
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearFilters() {
        _selectedCategoryFilter.value = null
        _searchQuery.value = ""
    }

    fun setSavedPlacesSheetVisible(visible: Boolean) {
        _showSavedPlacesSheet.value = visible
    }

    fun cycleMapStyle() {
        _mapStyle.update { current ->
            val styles = MapTileStyle.entries
            styles[(styles.indexOf(current) + 1) % styles.size]
        }
    }

    fun setMapStyle(style: MapTileStyle) {
        _mapStyle.value = style
    }

    fun consumeCameraTargetEvent(eventId: Long) {
        if (_cameraTargetEvent.value?.id == eventId) {
            _cameraTargetEvent.value = null
        }
    }

    fun consumeSnackbarEvent(eventId: Long) {
        if (_snackbarEvent.value?.id == eventId) {
            _snackbarEvent.value = null
        }
    }

    private fun emitCameraTarget(latitude: Double, longitude: Double, zoom: Double) {
        eventCounter += 1L
        _cameraTargetEvent.value = CameraTargetEvent(
            id = eventCounter,
            latitude = latitude,
            longitude = longitude,
            zoom = zoom
        )
    }

    private fun emitSnackbar(
        type: SnackbarMessageType,
        title: String,
        deletedPlace: SavedPlace? = null
    ) {
        eventCounter += 1L
        _snackbarEvent.value = SnackbarEvent(
            id = eventCounter,
            messageType = type,
            placeTitle = title,
            deletedPlace = deletedPlace
        )
    }

    override fun onCleared() {
        locationJob?.cancel()
        super.onCleared()
    }
}
