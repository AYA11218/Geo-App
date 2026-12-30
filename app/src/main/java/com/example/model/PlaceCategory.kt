package com.example.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.CategoryCarParkingColor
import com.example.ui.theme.CategoryDeliveryColor
import com.example.ui.theme.CategoryFavoriteColor
import com.example.ui.theme.CategoryFoodColor
import com.example.ui.theme.CategoryGasStationColor
import com.example.ui.theme.CategoryLandmarkColor
import com.example.ui.theme.CategoryNatureColor
import com.example.ui.theme.CategoryRideGuideColor
import com.example.ui.theme.CategoryShoppingColor
import com.example.ui.theme.CategoryTransitColor

enum class PlaceCategory(
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    val accentColor: Color,
    val isLocalService: Boolean = false
) {
    RIDE_GUIDE(
        labelRes = R.string.category_ride_guide,
        icon = Icons.Rounded.LocalTaxi,
        accentColor = CategoryRideGuideColor,
        isLocalService = true
    ),
    GAS_STATION(
        labelRes = R.string.category_gas_station,
        icon = Icons.Rounded.LocalGasStation,
        accentColor = CategoryGasStationColor,
        isLocalService = true
    ),
    CAR_PARKING(
        labelRes = R.string.category_car_parking,
        icon = Icons.Rounded.LocalParking,
        accentColor = CategoryCarParkingColor,
        isLocalService = true
    ),
    DELIVERY(
        labelRes = R.string.category_delivery,
        icon = Icons.Rounded.LocalShipping,
        accentColor = CategoryDeliveryColor,
        isLocalService = true
    ),
    LANDMARK(
        labelRes = R.string.category_landmark,
        icon = Icons.Rounded.AccountBalance,
        accentColor = CategoryLandmarkColor
    ),
    FOOD(
        labelRes = R.string.category_food,
        icon = Icons.Rounded.Restaurant,
        accentColor = CategoryFoodColor
    ),
    NATURE(
        labelRes = R.string.category_nature,
        icon = Icons.Rounded.Park,
        accentColor = CategoryNatureColor
    ),
    SHOPPING(
        labelRes = R.string.category_shopping,
        icon = Icons.Rounded.ShoppingBag,
        accentColor = CategoryShoppingColor
    ),
    TRANSIT(
        labelRes = R.string.category_transit,
        icon = Icons.Rounded.DirectionsTransit,
        accentColor = CategoryTransitColor
    ),
    FAVORITE(
        labelRes = R.string.category_favorite,
        icon = Icons.Rounded.Star,
        accentColor = CategoryFavoriteColor
    );

    companion object {
        val localServices: List<PlaceCategory> = entries.filter { it.isLocalService }

        fun fromName(raw: String): PlaceCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: LANDMARK
    }
}

enum class MapTileStyle(@param:StringRes val labelRes: Int) {
    VOYAGER(R.string.map_style_voyager),
    TOPO(R.string.map_style_topo),
    DARK(R.string.map_style_dark)
}
