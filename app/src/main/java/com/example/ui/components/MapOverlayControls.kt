package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.GpsLocation
import com.example.model.MapTileStyle
import com.example.model.PlaceCategory
import com.example.ui.GpsTrackingStatus
import kotlin.math.roundToInt

@Composable
fun MapTopOverlay(
    gpsStatus: GpsTrackingStatus,
    currentLocation: GpsLocation?,
    autoCenterOnGps: Boolean,
    mapStyle: MapTileStyle,
    selectedCategory: PlaceCategory?,
    onGpsPillClick: () -> Unit,
    onOpenLocalServices: () -> Unit,
    onSelectMapStyle: (MapTileStyle) -> Unit,
    onSelectCategory: (PlaceCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current
    var showStyleMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Floating brand + GPS status + language/services + map style card
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 6.dp,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    GpsStatusSubtitle(
                        gpsStatus = gpsStatus,
                        currentLocation = currentLocation,
                        autoCenterOnGps = autoCenterOnGps,
                        onClick = onGpsPillClick
                    )
                }

                // Quick Language & Local Services trigger
                IconButton(
                    onClick = onOpenLocalServices,
                    modifier = Modifier.testTag("open_language_services_top_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = "${strings.servicesModalTitle} (${currentLanguage.nativeLabel})",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Box {
                    IconButton(
                        onClick = { showStyleMenu = true },
                        modifier = Modifier.testTag("map_style_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = stringResource(R.string.map_style_cd),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    DropdownMenu(
                        expanded = showStyleMenu,
                        onDismissRequest = { showStyleMenu = false }
                    ) {
                        MapTileStyle.entries.forEach { style ->
                            val active = style == mapStyle
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = strings.mapStyleLabel(style),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (active) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                },
                                onClick = {
                                    showStyleMenu = false
                                    onSelectMapStyle(style)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Category filter chips (Local Services shown first!)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item(key = "ALL") {
                CategoryFilterPill(
                    label = strings.categoryAll,
                    selected = selectedCategory == null,
                    accentColor = MaterialTheme.colorScheme.primary,
                    icon = null,
                    onClick = { onSelectCategory(null) },
                    testTag = "filter_chip_all"
                )
            }
            items(PlaceCategory.entries, key = { it.name }) { category ->
                CategoryFilterPill(
                    label = strings.categoryLabel(category),
                    selected = selectedCategory == category,
                    accentColor = category.accentColor,
                    icon = category.icon,
                    onClick = { onSelectCategory(category) },
                    testTag = "filter_chip_${category.name.lowercase()}"
                )
            }
        }
    }
}

@Composable
private fun GpsStatusSubtitle(
    gpsStatus: GpsTrackingStatus,
    currentLocation: GpsLocation?,
    autoCenterOnGps: Boolean,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val infiniteTransition = rememberInfiniteTransition(label = "gps_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gps_pulse_alpha"
    )

    val (dotColor, label, shouldPulse) = when (gpsStatus) {
        GpsTrackingStatus.TRACKING_LIVE -> {
            val text = if (!autoCenterOnGps) {
                strings.gpsPaused
            } else if (currentLocation != null) {
                strings.gpsLiveAccuracy(currentLocation.accuracyMeters.roundToInt().coerceAtLeast(1))
            } else {
                strings.gpsLive
            }
            Triple(
                if (autoCenterOnGps) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                text,
                autoCenterOnGps
            )
        }
        GpsTrackingStatus.SEARCHING -> Triple(
            MaterialTheme.colorScheme.primary,
            strings.gpsSearching,
            true
        )
        GpsTrackingStatus.PERMISSION_REQUIRED,
        GpsTrackingStatus.PERMISSION_DENIED -> Triple(
            MaterialTheme.colorScheme.error,
            strings.gpsPermissionNeeded,
            false
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(end = 6.dp, top = 1.dp, bottom = 1.dp)
            .testTag("gps_status_pill")
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(if (shouldPulse) pulseAlpha else 1f)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CategoryFilterPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    icon: ImageVector?,
    onClick: () -> Unit,
    testTag: String
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) accentColor else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        label = "filter_pill_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        label = "filter_pill_fg"
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = containerColor,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = if (selected) 4.dp else 2.dp,
            border = if (selected) {
                null
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            },
            modifier = Modifier.height(36.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 13.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) Color.White else accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun MapBottomControls(
    savedCount: Int,
    gpsStatus: GpsTrackingStatus,
    autoCenterOnGps: Boolean,
    hasGpsFix: Boolean,
    onOpenSavedPlaces: () -> Unit,
    onOpenLocalServices: () -> Unit,
    onOpenAiGuide: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onRecenterGps: () -> Unit,
    onDropAtCurrentGps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Right-aligned vertical map tool stack
        Box(modifier = Modifier.fillMaxWidth()) {
            if (gpsStatus == GpsTrackingStatus.PERMISSION_DENIED) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(end = 68.dp)
                        .clickable(onClick = onRecenterGps)
                        .testTag("gps_denied_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.gpsPermissionDeniedMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.align(Alignment.BottomEnd),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Zoom controls cluster
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = onZoomIn,
                            modifier = Modifier.testTag("map_zoom_in_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.map_zoom_in_cd),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                        IconButton(
                            onClick = onZoomOut,
                            modifier = Modifier.testTag("map_zoom_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = stringResource(R.string.map_zoom_out_cd),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Quick drop pin at live GPS coordinate
                if (hasGpsFix) {
                    SmallFloatingActionButton(
                        onClick = onDropAtCurrentGps,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("drop_at_gps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddLocationAlt,
                            contentDescription = stringResource(R.string.action_drop_at_gps),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // GPS Recenter / Follow FAB
                FloatingActionButton(
                    onClick = onRecenterGps,
                    containerColor = if (gpsStatus == GpsTrackingStatus.TRACKING_LIVE && autoCenterOnGps) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    contentColor = if (gpsStatus == GpsTrackingStatus.TRACKING_LIVE && autoCenterOnGps) {
                        Color.White
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    shape = RoundedCornerShape(16.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 5.dp),
                    modifier = Modifier.testTag("gps_recenter_button")
                ) {
                    Icon(
                        imageVector = if (gpsStatus == GpsTrackingStatus.TRACKING_LIVE && autoCenterOnGps) {
                            Icons.Rounded.GpsFixed
                        } else {
                            Icons.Rounded.GpsNotFixed
                        },
                        contentDescription = stringResource(R.string.gps_recenter_cd)
                    )
                }
            }
        }

        // Bottom dock row: Saved Places + Local Services + attribution
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenSavedPlaces)
                    .testTag("open_saved_places_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bookmarks,
                        contentDescription = stringResource(R.string.saved_places_button_cd),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = when (savedCount) {
                            0 -> strings.savedPlacesCountZero
                            1 -> strings.savedPlacesCountOne
                            else -> strings.savedPlacesCountMany(savedCount)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.96f),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 5.dp,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenLocalServices)
                    .testTag("open_local_services_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = stringResource(R.string.services_button_cd),
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = strings.servicesButtonLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = CircleShape,
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenAiGuide)
                    .testTag("open_ai_guide_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Open AI Local Assistant",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "© OSM",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
    }
}
