package com.example.i18n

import com.example.model.MapTileStyle
import com.example.model.PlaceCategory

data class ServiceGuideStrings(
    val title: String,
    val description: String,
    val phrase: String,
    val mapSearchQuery: String
)

data class AppStrings(
    // Brand & General
    val appName: String,
    val servicesButtonLabel: String,
    val languageSectionTitle: String,
    val servicesModalTitle: String,
    val servicesModalSubtitle: String,
    val servicePhraseLabel: String,
    val actionCopy: String,
    val actionSpeak: String,
    val actionPinHere: String,
    val actionFilterMap: String,
    val actionFindNearby: String,
    val phraseCopiedToast: String,
    val ttsUnavailableToast: String,
    val noSavedPinsYet: String,
    val pinsCountShort: (Int) -> String,

    // Categories
    val categoryAll: String,
    val categories: Map<PlaceCategory, String>,
    val serviceGuides: Map<PlaceCategory, ServiceGuideStrings>,

    // GPS & Map
    val gpsLive: String,
    val gpsLiveAccuracy: (Int) -> String,
    val gpsSearching: String,
    val gpsPaused: String,
    val gpsPermissionNeeded: String,
    val gpsPermissionDeniedMessage: String,
    val mapTapHint: String,
    val mapStyles: Map<MapTileStyle, String>,

    // Marker Form & Detail
    val modalAddTitle: String,
    val modalEditTitle: String,
    val fieldTitleLabel: String,
    val fieldTitlePlaceholder: String,
    val fieldTitleRequired: String,
    val fieldDescriptionLabel: String,
    val fieldDescriptionPlaceholder: String,
    val fieldCategoryLabel: String,
    val actionSaveMarker: String,
    val actionUpdateMarker: String,
    val actionCancel: String,
    val actionClose: String,
    val actionEdit: String,
    val actionDelete: String,
    val actionUndo: String,
    val noDescription: String,
    val savedOnFormat: (String) -> String,
    val distanceMeters: (Int) -> String,
    val distanceKm: (Double) -> String,
    val markerSavedToast: (String) -> String,
    val markerUpdatedToast: (String) -> String,
    val markerDeletedToast: (String) -> String,

    // Saved Places
    val savedPlacesTitle: String,
    val savedPlacesCountZero: String,
    val savedPlacesCountOne: String,
    val savedPlacesCountMany: (Int) -> String,
    val searchPlacesPlaceholder: String,
    val emptyPlacesTitle: String,
    val emptyPlacesBody: String,
    val emptyFilterTitle: String,
    val emptyFilterBody: String,
    val actionClearFilters: String
) {
    fun categoryLabel(category: PlaceCategory): String =
        categories[category] ?: category.name

    fun mapStyleLabel(style: MapTileStyle): String =
        mapStyles[style] ?: style.name
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.SPANISH -> SpanishStrings
    AppLanguage.FRENCH -> FrenchStrings
    AppLanguage.ARABIC -> ArabicStrings
    AppLanguage.AMHARIC -> AmharicStrings
    AppLanguage.CHINESE -> ChineseStrings
}

val EnglishStrings = AppStrings(
    appName = "Waymark",
    servicesButtonLabel = "Services",
    languageSectionTitle = "Display language",
    servicesModalTitle = "Local Services Guide",
    servicesModalSubtitle = "Quick phrases, map pins & nearby search in your language",
    servicePhraseLabel = "Show or speak to a local",
    actionCopy = "Copy",
    actionSpeak = "Speak",
    actionPinHere = "Pin Here",
    actionFilterMap = "Filter",
    actionFindNearby = "Nearby",
    phraseCopiedToast = "Phrase copied to clipboard",
    ttsUnavailableToast = "Voice playback unavailable for this language",
    noSavedPinsYet = "No saved pins",
    pinsCountShort = { n -> if (n == 1) "1 saved" else "$n saved" },
    categoryAll = "All",
    categories = mapOf(
        PlaceCategory.RIDE_GUIDE to "Ride Guide",
        PlaceCategory.GAS_STATION to "Gas Station",
        PlaceCategory.CAR_PARKING to "Car Parking",
        PlaceCategory.DELIVERY to "Delivery",
        PlaceCategory.LANDMARK to "Landmark",
        PlaceCategory.FOOD to "Food & Drink",
        PlaceCategory.NATURE to "Nature",
        PlaceCategory.SHOPPING to "Shopping",
        PlaceCategory.TRANSIT to "Transit",
        PlaceCategory.FAVORITE to "Favorite"
    ),
    serviceGuides = mapOf(
        PlaceCategory.RIDE_GUIDE to ServiceGuideStrings(
            title = "Ride Guide",
            description = "Taxi stands, pickup spots, and local ride assistance.",
            phrase = "Hello, please take me to this pinned location.",
            mapSearchQuery = "taxi stand"
        ),
        PlaceCategory.GAS_STATION to ServiceGuideStrings(
            title = "Gas Station",
            description = "Fuel pumps, diesel, tire air, and EV charging stops.",
            phrase = "Excuse me, where is the nearest gas station?",
            mapSearchQuery = "gas station"
        ),
        PlaceCategory.CAR_PARKING to ServiceGuideStrings(
            title = "Car Parking",
            description = "Safe parking lots, garages, and street parking zones.",
            phrase = "Is car parking available near this address?",
            mapSearchQuery = "parking"
        ),
        PlaceCategory.DELIVERY to ServiceGuideStrings(
            title = "Delivery",
            description = "Courier drop-offs, parcel lockers, and pickup hubs.",
            phrase = "I have a delivery for this location. Please meet at the pin.",
            mapSearchQuery = "package delivery"
        )
    ),
    gpsLive = "GPS Live",
    gpsLiveAccuracy = { m -> "GPS Live · ±${m}m" },
    gpsSearching = "Locating…",
    gpsPaused = "Auto-center off",
    gpsPermissionNeeded = "Enable GPS",
    gpsPermissionDeniedMessage = "Location access is off. Allow location to track your live position.",
    mapTapHint = "Tap anywhere on the map to drop a pin",
    mapStyles = mapOf(
        MapTileStyle.VOYAGER to "Street",
        MapTileStyle.TOPO to "Topo",
        MapTileStyle.DARK to "Night"
    ),
    modalAddTitle = "Save Location",
    modalEditTitle = "Edit Location",
    fieldTitleLabel = "Title",
    fieldTitlePlaceholder = "e.g. Harbor Overlook",
    fieldTitleRequired = "Please enter a title",
    fieldDescriptionLabel = "Description",
    fieldDescriptionPlaceholder = "Add notes, hours, or tips…",
    fieldCategoryLabel = "Category",
    actionSaveMarker = "Save Pin",
    actionUpdateMarker = "Update Pin",
    actionCancel = "Cancel",
    actionClose = "Close",
    actionEdit = "Edit",
    actionDelete = "Delete",
    actionUndo = "Undo",
    noDescription = "No description added yet.",
    savedOnFormat = { d -> "Saved $d" },
    distanceMeters = { m -> "${m}m away" },
    distanceKm = { km -> String.format("%.1f km away", km) },
    markerSavedToast = { t -> "Saved “$t”" },
    markerUpdatedToast = { t -> "Updated “$t”" },
    markerDeletedToast = { t -> "Removed “$t”" },
    savedPlacesTitle = "Saved Places",
    savedPlacesCountZero = "No pins",
    savedPlacesCountOne = "1 pin",
    savedPlacesCountMany = { n -> "$n pins" },
    searchPlacesPlaceholder = "Search saved places…",
    emptyPlacesTitle = "No saved places yet",
    emptyPlacesBody = "Tap anywhere on the map to drop your first custom marker and save it on this device.",
    emptyFilterTitle = "No matches in this filter",
    emptyFilterBody = "Try another category or clear your search query.",
    actionClearFilters = "Reset filters"
)

val SpanishStrings = AppStrings(
    appName = "Waymark",
    servicesButtonLabel = "Servicios",
    languageSectionTitle = "Idioma",
    servicesModalTitle = "Guía de Servicios Locales",
    servicesModalSubtitle = "Frases rápidas, pines y búsqueda cercana en tu idioma",
    servicePhraseLabel = "Muestra o lee al local",
    actionCopy = "Copiar",
    actionSpeak = "Hablar",
    actionPinHere = "Marcar aquí",
    actionFilterMap = "Filtrar",
    actionFindNearby = "Cerca",
    phraseCopiedToast = "Frase copiada al portapapeles",
    ttsUnavailableToast = "Voz no disponible para este idioma",
    noSavedPinsYet = "Sin pines",
    pinsCountShort = { n -> "$n guard." },
    categoryAll = "Todo",
    categories = mapOf(
        PlaceCategory.RIDE_GUIDE to "Transporte",
        PlaceCategory.GAS_STATION to "Gasolinera",
        PlaceCategory.CAR_PARKING to "Estacionamiento",
        PlaceCategory.DELIVERY to "Entregas",
        PlaceCategory.LANDMARK to "Monumento",
        PlaceCategory.FOOD to "Comida",
        PlaceCategory.NATURE to "Naturaleza",
        PlaceCategory.SHOPPING to "Compras",
        PlaceCategory.TRANSIT to "Tránsito",
        PlaceCategory.FAVORITE to "Favorito"
    ),
    serviceGuides = mapOf(
        PlaceCategory.RIDE_GUIDE to ServiceGuideStrings(
            title = "Guía de Viajes",
            description = "Paradas de taxi, recogida y transporte local.",
            phrase = "Hola, por favor lléveme a esta ubicación marcada.",
            mapSearchQuery = "parada de taxi"
        ),
        PlaceCategory.GAS_STATION to ServiceGuideStrings(
            title = "Gasolinera",
            description = "Combustible, diésel, aire y carga eléctrica.",
            phrase = "Disculpe, ¿dónde está la gasolinera más cercana?",
            mapSearchQuery = "gasolinera"
        ),
        PlaceCategory.CAR_PARKING to ServiceGuideStrings(
            title = "Estacionamiento",
            description = "Estacionamientos seguros, garajes y zonas viales.",
            phrase = "¿Hay estacionamiento disponible cerca de esta dirección?",
            mapSearchQuery = "estacionamiento"
        ),
        PlaceCategory.DELIVERY to ServiceGuideStrings(
            title = "Entregas",
            description = "Puntos de envío, casilleros y mensajería.",
            phrase = "Tengo una entrega para esta ubicación. Nos vemos en el pin.",
            mapSearchQuery = "paqueteria"
        )
    ),
    gpsLive = "GPS Activo",
    gpsLiveAccuracy = { m -> "GPS Activo · ±${m}m" },
    gpsSearching = "Buscando…",
    gpsPaused = "Centrado en pausa",
    gpsPermissionNeeded = "Activar GPS",
    gpsPermissionDeniedMessage = "Ubicación desactivada. Permite el acceso para rastrear tu posición.",
    mapTapHint = "Toca cualquier lugar del mapa para añadir un pin",
    mapStyles = mapOf(
        MapTileStyle.VOYAGER to "Calle",
        MapTileStyle.TOPO to "Topo",
        MapTileStyle.DARK to "Noche"
    ),
    modalAddTitle = "Guardar Ubicación",
    modalEditTitle = "Editar Ubicación",
    fieldTitleLabel = "Título",
    fieldTitlePlaceholder = "ej. Mirador del Puerto",
    fieldTitleRequired = "Introduce un título",
    fieldDescriptionLabel = "Descripción",
    fieldDescriptionPlaceholder = "Agrega notas, horarios o consejos…",
    fieldCategoryLabel = "Categoría",
    actionSaveMarker = "Guardar Pin",
    actionUpdateMarker = "Actualizar",
    actionCancel = "Cancelar",
    actionClose = "Cerrar",
    actionEdit = "Editar",
    actionDelete = "Eliminar",
    actionUndo = "Deshacer",
    noDescription = "Sin descripción todavía.",
    savedOnFormat = { d -> "Guardado $d" },
    distanceMeters = { m -> "a ${m}m" },
    distanceKm = { km -> String.format("a %.1f km", km) },
    markerSavedToast = { t -> "Guardado “$t”" },
    markerUpdatedToast = { t -> "Actualizado “$t”" },
    markerDeletedToast = { t -> "Eliminado “$t”" },
    savedPlacesTitle = "Lugares Guardados",
    savedPlacesCountZero = "Sin pines",
    savedPlacesCountOne = "1 pin",
    savedPlacesCountMany = { n -> "$n pines" },
    searchPlacesPlaceholder = "Buscar lugares guardados…",
    emptyPlacesTitle = "Aún no hay lugares guardados",
    emptyPlacesBody = "Toca cualquier punto del mapa para guardar tu primer marcador.",
    emptyFilterTitle = "Sin resultados",
    emptyFilterBody = "Prueba otra categoría o limpia tu búsqueda.",
    actionClearFilters = "Limpiar filtros"
)

val FrenchStrings = AppStrings(
    appName = "Waymark",
    servicesButtonLabel = "Services",
    languageSectionTitle = "Langue",
    servicesModalTitle = "Guide des Services Locaux",
    servicesModalSubtitle = "Phrases utiles, repères et recherche locale dans votre langue",
    servicePhraseLabel = "Montrez ou lisez au chauffeur",
    actionCopy = "Copier",
    actionSpeak = "Écouter",
    actionPinHere = "Épingler",
    actionFilterMap = "Filtrer",
    actionFindNearby = "À proximité",
    phraseCopiedToast = "Phrase copiée dans le presse-papiers",
    ttsUnavailableToast = "Voix indisponible pour cette langue",
    noSavedPinsYet = "Aucun repère",
    pinsCountShort = { n -> "$n enregistrés" },
    categoryAll = "Tout",
    categories = mapOf(
        PlaceCategory.RIDE_GUIDE to "Transport",
        PlaceCategory.GAS_STATION to "Station-service",
        PlaceCategory.CAR_PARKING to "Parking",
        PlaceCategory.DELIVERY to "Livraison",
        PlaceCategory.LANDMARK to "Monument",
        PlaceCategory.FOOD to "Restauration",
        PlaceCategory.NATURE to "Nature",
        PlaceCategory.SHOPPING to "Boutiques",
        PlaceCategory.TRANSIT to "Transit",
        PlaceCategory.FAVORITE to "Favori"
    ),
    serviceGuides = mapOf(
        PlaceCategory.RIDE_GUIDE to ServiceGuideStrings(
            title = "Guide Trajet",
            description = "Stations de taxi, prise en charge et aide locale.",
            phrase = "Bonjour, emmenez-moi à cet endroit épinglé, s'il vous plaît.",
            mapSearchQuery = "station taxi"
        ),
        PlaceCategory.GAS_STATION to ServiceGuideStrings(
            title = "Station-service",
            description = "Essence, diesel, gonflage et bornes électriques.",
            phrase = "Excusez-moi, où est la station-service la plus proche ?",
            mapSearchQuery = "station service"
        ),
        PlaceCategory.CAR_PARKING to ServiceGuideStrings(
            title = "Parking",
            description = "Parkings sécurisés, garages et zones de stationnement.",
            phrase = "Y a-t-il un parking disponible près de cette adresse ?",
            mapSearchQuery = "parking"
        ),
        PlaceCategory.DELIVERY to ServiceGuideStrings(
            title = "Livraison",
            description = "Points relais, casiers et dépôts de colis.",
            phrase = "J'ai une livraison pour cet endroit. Retrouvons-nous au repère.",
            mapSearchQuery = "point relais colis"
        )
    ),
    gpsLive = "GPS Actif",
    gpsLiveAccuracy = { m -> "GPS Actif · ±${m}m" },
    gpsSearching = "Localisation…",
    gpsPaused = "Centrage en pause",
    gpsPermissionNeeded = "Activer GPS",
    gpsPermissionDeniedMessage = "Accès GPS désactivé. Autorisez la localisation pour suivre votre position.",
    mapTapHint = "Touchez la carte pour déposer un repère",
    mapStyles = mapOf(
        MapTileStyle.VOYAGER to "Rue",
        MapTileStyle.TOPO to "Topo",
        MapTileStyle.DARK to "Nuit"
    ),
    modalAddTitle = "Enregistrer le lieu",
    modalEditTitle = "Modifier le lieu",
    fieldTitleLabel = "Titre",
    fieldTitlePlaceholder = "ex. Belvédère du Port",
    fieldTitleRequired = "Veuillez saisir un titre",
    fieldDescriptionLabel = "Description",
    fieldDescriptionPlaceholder = "Notes, horaires ou conseils…",
    fieldCategoryLabel = "Catégorie",
    actionSaveMarker = "Enregistrer",
    actionUpdateMarker = "Mettre à jour",
    actionCancel = "Annuler",
    actionClose = "Fermer",
    actionEdit = "Modifier",
    actionDelete = "Supprimer",
    actionUndo = "Annuler",
    noDescription = "Aucune description ajoutée.",
    savedOnFormat = { d -> "Ajouté le $d" },
    distanceMeters = { m -> "à ${m}m" },
    distanceKm = { km -> String.format("à %.1f km", km) },
    markerSavedToast = { t -> "« $t » enregistré" },
    markerUpdatedToast = { t -> "« $t » mis à jour" },
    markerDeletedToast = { t -> "« $t » supprimé" },
    savedPlacesTitle = "Lieux enregistrés",
    savedPlacesCountZero = "0 repère",
    savedPlacesCountOne = "1 repère",
    savedPlacesCountMany = { n -> "$n repères" },
    searchPlacesPlaceholder = "Rechercher un lieu…",
    emptyPlacesTitle = "Aucun lieu enregistré",
    emptyPlacesBody = "Touchez la carte pour déposer et enregistrer votre premier repère.",
    emptyFilterTitle = "Aucun résultat",
    emptyFilterBody = "Essayez une autre catégorie ou effacez la recherche.",
    actionClearFilters = "Réinitialiser"
)
