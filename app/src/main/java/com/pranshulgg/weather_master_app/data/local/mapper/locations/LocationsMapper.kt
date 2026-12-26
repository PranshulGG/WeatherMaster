package com.pranshulgg.weather_master_app.data.local.mapper.locations

import com.pranshulgg.weather_master_app.core.model.domain.location.Location
import com.pranshulgg.weather_master_app.core.network.sources.search.accu.json.AccuSearchJson
import com.pranshulgg.weather_master_app.core.network.sources.search.geonames.json.GeoNamesSearchJson
import com.pranshulgg.weather_master_app.core.network.sources.search.openmeteo.json.OpenMeteoSearchJson
import com.pranshulgg.weather_master_app.core.utils.ids.UuidGenerator
import com.pranshulgg.weather_master_app.data.local.entity.location.WeatherLocationEntity
import java.util.Locale

fun OpenMeteoSearchJson.toDomain(): List<Location> {

    if (results.isNullOrEmpty()) {
        return emptyList()
    }

    // Open-Meteo leaves "country" out for some territories (Hong Kong, Macao, Puerto Rico,
    // Gibraltar, ...) even though country_code is there - fall back to the name for that code
    // rather than dropping the result.
    val filtered = results.mapNotNull { result ->
        val country = result.country
            ?: Locale("", result.countryCode.orEmpty()).getDisplayCountry(Locale.ENGLISH)
                .takeIf { it.isNotBlank() && it != result.countryCode }
        country?.let { result to it }
    }

    return List(filtered.size) {
        val (result, country) = filtered[it]
        Location(
            id = UuidGenerator.generateId(),
            name = result.name,
            latitude = result.latitude,
            longitude = result.longitude,
            country = country,
            timezone = result.timezone,
            countryCode = result.countryCode,
            state = result.state ?: result.state2 ?: "",
            isDefault = false
        )
    }
}


fun GeoNamesSearchJson.toDomain(): List<Location> {
    if (geonames.isNullOrEmpty()) {
        return emptyList()
    }

    val filtered = geonames.filter { it.countryName != null }

    return List(filtered.size) {
        Location(
            id = UuidGenerator.generateId(),
            name = filtered[it].name,
            latitude = filtered[it].latitude,
            longitude = filtered[it].longitude,
            country = filtered[it].countryName!!,
            timezone = "",
            countryCode = filtered[it].countryCode,
            state = filtered[it].state ?: "",
            isDefault = false
        )
    }
}


@JvmName("accuSearchListToDomain")
fun List<AccuSearchJson>.toDomain(): List<Location> {
    if (this.isEmpty()) {
        return emptyList()
    }

    return List(this.size) {
        Location(
            id = UuidGenerator.generateId(),
            name = this[it].name,
            latitude = this[it].geoPosition.latitude,
            longitude = this[it].geoPosition.longitude,
            country = this[it].country.name,
            timezone = this[it].timezone.name,
            countryCode = this[it].country.countryCode,
            state = this[it].administrativeArea.name ?: "",
            isDefault = false
        )
    }

}

fun Location.toEntity(): WeatherLocationEntity =
    WeatherLocationEntity(
        id = id,
        name = name,
        country = country,
        lat = latitude,
        lon = longitude,
        timezone = timezone,
        source = source,
        state = state,
        countryCode = countryCode,
        isPinned = false,
        isFavorite = false,
        isDefault = isDefault,
        isDeviceLocation = isDeviceLocation,
        alertSource = alertSource,
        airQualitySource = airQualitySource,
        customName = customName,
        openMeteoModel = openMeteoModel,
        alertsLastFetchedAt = alertsLastFetchedAt
    )

fun List<WeatherLocationEntity>.toDomain(): List<Location> =
    map { item ->
        item.toDomain()
    }

fun WeatherLocationEntity.toDomain(): Location =
    Location(
        id = id,
        name = name,
        latitude = lat,
        longitude = lon,
        country = country,
        timezone = timezone,
        countryCode = countryCode,
        state = state ?: "",
        source = source,
        isFavorite = isFavorite,
        isPinned = isPinned,
        isDefault = isDefault,
        isDeviceLocation = isDeviceLocation,
        alertSource = alertSource,
        airQualitySource = airQualitySource,
        customName = customName,
        openMeteoModel = openMeteoModel,
        alertsLastFetchedAt = alertsLastFetchedAt
    )
